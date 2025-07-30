package com.more.mes.base.wms.area;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsAreaLamp;
import moredev.common.cls.commonmode.CommonDao;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年8月25日 下午5:33:39
 */
public class BussArea {

	public static List<Map<String, Object>> getAreaTreeMap(String dataAuth) {
		List<Map<String, Object>> areaMapList = getAreaMapList(dataAuth);
		return areaMapList;
	}

	private static List<Map<String, Object>> getAreaMapList(String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT T.ID,T.AREA_SN,T.AREA_NAME,T.AREA_TYPE  FROM T_CO_AREA T WHERE DATA_AUTH = ? AND PARENT_SN = ?";
		List<Map<String, Object>> parentAreaList = daoSupport.queryForMapList(selectSql, dataAuth, "-1");
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		for (int i = 0; i < parentAreaList.size(); i++) {
			Map<String, Object> parentAreaMap = parentAreaList.get(i);
			List<Map<String, Object>> childrenMapList = daoSupport.queryForMapList(selectSql, dataAuth,
					parentAreaMap.get("area_sn"));
			parentAreaMap.put("children", childrenMapList);
			resultList.add(parentAreaMap);
		}

		return resultList;
	}

	/**
	 * 
	 * @Description: 是否存在相同编码的仓库
	 * @author hqj
	 * @date 2022年9月27日 上午11:48:30
	 * @param dataAuth
	 * @param areaSn
	 */
	public static void isExist(String dataAuth, String areaSn) {
		String selectSql = "SELECT COUNT(1) FROM T_WMS_AREA WHERE AREA_SN = ? AND DATA_AUTH=?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(selectSql, areaSn, dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("编码已存在:", "default_module")+areaSn);
		}
	}

	/**
	 * 
	 * @Description:删除工作站及工作站指令表信息
	 * @author hqj
	 * @date 2022年9月27日 上午11:49:49
	 * @param areaSn
	 * @param dataAuth
	 * @param daoSupport
	 */
	public static void deleteWorkStationInfo(String areaSn, String dataAuth, DaoSupport daoSupport) {
		String deleteSql = "DELETE FROM T_WORKSTATION WHERE TW_STATIONSN = ? AND DATA_AUTH =?";
		String deleteCmdSql = "DELETE FROM T_WORKSTATION_CMD WHERE TW_STATIONSN = ? AND DATA_AUTH =?";
		daoSupport.executeSQL(deleteSql, areaSn, dataAuth);
		daoSupport.executeSQL(deleteCmdSql, areaSn, dataAuth);
	}

	/**
	 * 
	 * @Description: 根据SN查询父编码为SN的数据，并对数据进行递归删除操作
	 * @author hqj
	 * @date 2022年9月27日 上午11:50:15
	 * @param id
	 * @param dataAuth
	 * @param daoSupport
	 */
	public static void deleteAreaTree(String areaSn, String dataAuth, DaoSupport daoSupport) {
		String selectSql = "SELECT * FROM T_WMS_AREA  WHERE SUPERIOR_SN = ? AND DATA_AUTH = ?";
		List<WmsArea> areaList = daoSupport.queryForBeanList(selectSql, new Object[] { areaSn, dataAuth },
				WmsArea.class);
		// 删除灯序列表中的数据
		deleteAreaLamp(areaSn, dataAuth);
		for (WmsArea wmsArea : areaList) {
			String childrenAreaSn = wmsArea.getAreaSn();
			deleteAreaTree(childrenAreaSn, dataAuth, daoSupport); // 删除下级数据
			deleteWorkStationInfo(childrenAreaSn, dataAuth, daoSupport); // 删除工作站及工作站指令信息
			daoSupport.delete(wmsArea); // 数据库删除数据
		}
	}

	/**
	 * 
	 * @Description:根据给定areaSn删除对应数据
	 * @author hqj
	 * @date 2022年10月18日 下午4:44:40
	 * @param areaSn
	 * @param dataAuth
	 * @param daoSupport
	 */
	public static void deleteAreaLamp(String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String delSql = "DELETE FROM T_WMS_AREA_LAMP WHERE AREA_SN = ? AND DATA_AUTH = ?";
		daoSupport.executeSQL(delSql, areaSn, dataAuth);
	}

	/**
	 * 
	 * @Description:校验货架硬体编码
	 * @author hqj
	 * @date 2022年9月28日 下午1:54:29
	 * @param dataAuth
	 * @param superiorSn
	 * @param shelfSn
	 */
	public static void validateShelfSn(String dataAuth, String superiorSn, String shelfSn) {
		String selectSql = "SELECT COUNT(1) FROM T_WMS_AREA WHERE SUPERIOR_SN=? AND SHELF_SN=? AND DATA_AUTH=?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(selectSql, superiorSn, shelfSn, dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("货架硬体编码已存在", "default_module"));
		}
	}

	/**
	 * 
	 * @Description:校验货架服务IP
	 * @author hqj
	 * @date 2022年9月28日 下午1:54:48
	 * @param shelfIp
	 * @param dataAuth
	 */
	public static void validateShelfIp(String shelfIp, String dataAuth) {
		String selectSql = "SELECT COUNT(1) FROM T_WMS_AREA WHERE SHELF_IP=? AND DATA_AUTH=?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(selectSql, shelfIp, dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("货架服务IP已存在", "default_module"));
		}
	}

	/**
	 * 
	 * @Description:添加灯数据
	 * @author hqj
	 * @date 2022年9月28日 下午1:55:09
	 * @param dataAuth
	 * @param userId
	 * @param areaSn
	 * @param shelfSn
	 * @param flowNums
	 * @param lampSeqs
	 * @throws IllegalAccessException
	 * @throws IllegalArgumentException
	 */
	public static void addLamps(String dataAuth, String userId, String areaSn, String shelfSn, String deptId,
			int lampSeqs) throws IllegalArgumentException, IllegalAccessException {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		if (lampSeqs == 1) {
			WmsAreaLamp areaLamp = new WmsAreaLamp();
			areaLamp.setDataAuth(dataAuth);
			areaLamp.setCreateTime(new Date());
			areaLamp.setCreateUser(userId);
			areaLamp.setDeptId(deptId);
			areaLamp.setIsLight("N");
			areaLamp.setAreaSn(areaSn);
			areaLamp.setShelfSn(shelfSn);
			areaLamp.setIsMultiLamp("N");
			daoSupport.insert(areaLamp);
		} else {
			List<WmsAreaLamp> areaLampList = new ArrayList<WmsAreaLamp>();
			for (int i = 0; i < lampSeqs; i++) {
				WmsAreaLamp areaLamp = new WmsAreaLamp();
				areaLamp.setDataAuth(dataAuth);
				areaLamp.setCreateTime(new Date());
				areaLamp.setCreateUser(userId);
				areaLamp.setDeptId(deptId);
				areaLamp.setIsLight("N");
				areaLamp.setAreaSn(areaSn);
				areaLamp.setShelfSn(shelfSn + (i + 1));
				areaLamp.setIsMultiLamp("Y");
				areaLampList.add(areaLamp);
//				daoSupport.insert(areaLamp);
			}
			CommonDao commonDao = new CommonDao();
			commonDao.saveBatch(areaLampList);
		}
	}

	/**
	 * 
	 * @Description:保存批量方式生成的仓库数据
	 * @author hqj
	 * @date 2022年9月28日 下午6:04:58
	 * @param data
	 * @param userPrincipal
	 * @return
	 * @throws IllegalAccessException
	 * @throws IllegalArgumentException
	 */
	public static String saveAreaBatch(JSONObject data, UserPrincipal userPrincipal)
			throws IllegalArgumentException, IllegalAccessException {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		AppToolService appToolsService = HttpRequestContextHolder.getHttpRequestContext().getAppToolService();
		List<WmsArea> list = new ArrayList<WmsArea>();
		String dataAuth = userPrincipal.getDataAuth(); // 组织机构
		String userId = userPrincipal.getUserId(); // 用户id
		String deptId = userPrincipal.getDeptId();
		String areaType = data.optString("wmsArea.areaType"); // 仓库类型 2：库区 3：库位
		int snNum = data.optInt("options.num"); // 批量数量
		int flowNum = data.optInt("wmsArea.flowNum"); // 流水位数
		String snPrefix = data.optString("options.codePrefix"); // 编码前缀
		int startCode = data.optInt("options.startCode");
		String storageType = data.optString("wmsArea.storageType");
		String hardWarePrefix = data.optString("options.hardWarePrefix"); // 硬体编码前缀
		int hardWareStartCode = data.optInt("options.hardWareStartCode"); // 硬体编码起始编码
		String superiorSn = getJSONData(data, "wmsArea.superiorSn");
		String wmsAreaName = getJSONData(data, "wmsArea.areaName"); // 仓库名称
		String tempStorageCapacity = getJSONData(data, "wmsArea.storageCapacity");
		BigDecimal storagetCapacity = StrKit.isNotBlank(tempStorageCapacity) ? new BigDecimal(tempStorageCapacity)
				: null;
		String relateOrderset = getJSONData(data, "wmsArea.relateOrderset");
		
		int lampSeq = data.optInt("wmsArea.lampSeq");
		int storeyNo = data.optInt("wmsArea.storeyNo");
		int areaVolume = data.optInt("wmsArea.areaVolume");
		String shelfIp = getJSONData(data, "wmsArea.shelfIp");
		String wareType = getJSONData(data, "options.wareType");
		String areaFace = getJSONData(data, "wmsArea.areaFace");
		String areaMemo = getJSONData(data, "wmsArea.areaMemo");

		for (int i = 0; i < snNum; i++) {
			int code = startCode + i;
			String areaSn = "";
			String areaName = "";
			// 添加默认字段
			WmsArea wmsArea = new WmsArea();
			appToolsService.addSysDefCol(wmsArea, userPrincipal);
			if ("2".equals(areaType)) { // 库区
				areaSn = snPrefix + fillStr(code + "", 3);
				areaName = wmsAreaName + fillStr(code + "", 3);
			} else { // 库位
				areaSn = snPrefix + fillStr(code + "", flowNum);
				areaName = wmsAreaName + fillStr(code + "", flowNum);
				if ("1".equals(storageType)) { // 电子货架 生成货架硬体编码
					int shelfCode = hardWareStartCode + snNum; // 60
					String shelfSn = hardWarePrefix + fillStr(shelfCode + "", flowNum);
					validateShelfSn(dataAuth, superiorSn, shelfSn);
					wmsArea.setShelfSn(shelfSn);
					wmsArea.setLampSeq(new BigDecimal(lampSeq));
				}
				wmsArea.setFlowNo(code + "");
				// 库位额外字段
				if (flowNum != 0) {
					wmsArea.setFlowNum(new BigDecimal(flowNum));
				}
				if (storeyNo != 0) {
					wmsArea.setStoreyNo(new BigDecimal(storeyNo));
				}
				if (areaVolume != 0) {
					wmsArea.setAreaVolume(new BigDecimal(areaVolume));
				}
			}

			// 唯一性校验
			isExist(dataAuth, areaSn);
			wmsArea.setAreaSn(areaSn);
			wmsArea.setAreaName(areaName);
			wmsArea.setAreaType(areaType);
			wmsArea.setSuperiorSn(superiorSn);
			if (null != storagetCapacity) {
				wmsArea.setStorageCapacity(storagetCapacity);
			}
			wmsArea.setRelateOrderset(relateOrderset);
			wmsArea.setShelfIp(shelfIp);
			wmsArea.setStorageType(storageType);
			wmsArea.setWarehouseType(wareType);
			wmsArea.setAreaFace(areaFace);
			wmsArea.setAreaMemo(areaMemo);
			list.add(wmsArea);
		}
		CommonDao commonDao = new CommonDao();
		commonDao.saveBatch(list);
//		daoSupport.insert(list.toArray());
		if ("3".equals(areaType) && "1".equals(storageType)) { // 库位 并且为电子货架时，添加灯序列
			for (WmsArea wmsArea : list) {
				addLamps(dataAuth, userId, wmsArea.getAreaSn(), wmsArea.getShelfSn(), deptId, lampSeq);
			}
		}

		return "";
	}

	/**
	 * 
	 * @Description:根据指定长度填充字符串（在字符串左侧填充0）
	 * @author hqj
	 * @date 2022年9月29日 上午9:11:23
	 * @param charData
	 * @param length
	 * @return
	 */
	public static String fillStr(String charData, int length) {
		String result = charData;
		int times = length - charData.length();
		for (int i = 0; i < times; i++) {
			result = "0" + result;
		}

		return result;
	}

	public static String getJSONData(JSONObject jsonObject, String key) {
		String result = jsonObject.optString(key);
		if (StrKit.isBlank(result)) {
			result = null;
		}
		return result;
	}

	
    /**
     *  执行亮灯/灭灯的存储过程
   * @param dataAuth 组织机构(M_DATA_AUTH)
   * @param docNo 单据号(M_DOC_NO)
   * @param whCode 仓库(M_WH_CODE)
   * @param storageSn 库位(M_STORAGE_SN)
   * @param sn 物料条码(M_SN)
   * @param mark 操作码(M_MARK)
   * @param sn 料号(M_ITEM_CODE)
   * @param sn 批次(M_LOT)
   * @param sn 客户(M_CUSTOMER)
   * 
         *     用户(M_EMP)
   * @author wangxiang
   * @return  res
   */
   @SuppressWarnings("unchecked")
   public String light(String dataAuth,String docNo, String whCode, String storageSn,
                    String sn,String mark,String itemCOde,String lot,String customer) {
//        ProFuncDto pf = new ProFuncDto();
//        int[] inPlace = { 1, 2, 3, 4, 5, 6, 7,8,9,10 ,11};
//        List<Object> list2 = new ArrayList<Object>();
//        List<Object> outType = new ArrayList<Object>();
//        list2.add(dataAuth);
//        list2.add(docNo);
//        list2.add(whCode);
//        list2.add(storageSn);
//        list2.add(sn);
//        list2.add(itemCOde);
//        list2.add(lot);
//        list2.add(customer);
//        list2.add(mark);
//        list2.add(CommMethod.getSessionUser().getLoginName());
//        list2.add(ServletActionContext.getRequest().getSession().getAttribute("WW_TRANS_I18N_LOCALE").toString());
//        int[] outplace = { 12 };
//        outType.add("String");
//        pf.setClassName("P_W_STOCK_LIGHT");// 货架亮灯
//        pf.setInPlace(inPlace);// 存储过程中in
//        pf.setOutPlace(outplace); // 存储过程中out
//        pf.setValArgs(list2);// 存储过程中输入的参数
//        pf.setTotalLen(list2.size() + outType.size());// 总个数
//        pf.setOutValType(outType);// 输出的参数
//        List<Object> relist = modelService.procComm(pf);// 接收返回值
//        String res = (String) relist.get(0); // 结果
	   
	   
		String dataSource = "P_W_STOCK_LIGHT";
		int[] outMap = new int[] {Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, 
				Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR,};
		Object[] paramArray = new Object[] { dataAuth,docNo,whCode,storageSn, sn,itemCOde,
				lot,customer,mark,"",""};
		
		Object[] executeProcedure = null;
		executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray, outMap);//接收返回值
		String res = executeProcedure[0].toString();//结果
		
        return res;
   }

	/**
	 * 
	 * 根据单号 执行亮灯/灭灯的存储过程
	 * 
	 * @param dataAuth    组织机构
	 * @param docNo       单据号
	 * @param whCode      仓库
	 * @param type        操作类型
	 * @param modelAction
	 * @return
	 */
	public String light(String dataAuth, String docNo, String whCode, String type) {
		return this.light(dataAuth, docNo, whCode, null, null, type);
	}

	/**
	 * 执行亮灯/灭灯的存储过程
	 * 
	 * @param dataAuth  组织机构(M_DATA_AUTH)
	 * @param docNo     单据号(M_DOC_NO)
	 * @param whCode    仓库(M_WH_CODE)
	 * @param storageSn 库位(M_STORAGE_SN)
	 * @param sn        物料条码(M_SN)
	 * @param mark      操作码(M_MARK) 用户(M_EMP)
	 * @return
	 */
	public String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark) {
		return this.light(dataAuth, docNo, whCode, storageSn, storageSn, mark, null, null, null);
	}

	/**
	 * 
	 * @Description:校验除自身外是否存在相同的货架硬体编码
	 * @author hqj
	 * @date 2022年10月18日 下午7:23:18
	 * @param dataAuth
	 * @param superiorSn
	 * @param shelfSn
	 * @param areaSn
	 */
	public static void validateShelfSnExcludeSelf(String dataAuth, String superiorSn, String shelfSn, String areaSn) {
		String selectSql = "SELECT COUNT(1) FROM T_WMS_AREA WHERE SUPERIOR_SN=? AND SHELF_SN=? AND DATA_AUTH=? AND AREA_SN != ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(selectSql, superiorSn, shelfSn, dataAuth, areaSn);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("货架硬体编码已存在", "default_module"));
		}
	}

	/**
	 * 
	 * @Description:重载 addLamps 通过userPrincipal 获取系统用户标准字段
	 * @author hqj
	 * @date 2022年10月18日 下午7:46:12
	 * @param areaSn
	 * @param shelfSn
	 * @param lampSeq
	 * @param userPrincipal
	 * @throws IllegalAccessException
	 * @throws IllegalArgumentException
	 */
	public static void addLamps(String areaSn, String shelfSn, BigDecimal lampSeq, UserPrincipal userPrincipal)
			throws IllegalArgumentException, IllegalAccessException {
		addLamps(userPrincipal.getDataAuth(), userPrincipal.getUserId(), areaSn, shelfSn, userPrincipal.getDeptId(),
				lampSeq.intValue());
	}

	/**
	 * 
	 * @Description:通过 T_WORKSTATION 表中 TW_STATIONID 字段为areaSn及dataAuth 更新
	 *                 对应数据的工作中心名称
	 * @author hqj
	 * @date 2022年10月18日 下午7:44:33
	 * @param areaSn
	 * @param areaName
	 * @param dataAuth
	 */
	public static void updateWorkStationNameByAreaSn(String areaSn,String areaName, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE T_WORKSTATION SET TW_STATIONNAME = ? WHERE TW_STATIONID = ? AND DATA_AUTH = ?";
		daoSupport.executeSQL(updateSql, areaName, areaSn, dataAuth);
	}

	public static void updateWorkStationCmdInfoByAreaSn(String relateOrderset, String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE T_WORKSTATION_CMD SET TCS_CODE = ? WHERE TW_STATIONSN = ? AND DATA_AUTH = ?";
		daoSupport.executeSQL(updateSql, relateOrderset, areaSn, dataAuth);
	}

	/**
	 * 
	 * @MethodName: getWmsAreaGroup
	 * @Description: 获取仓库数据
	 * @author wangxiang
	 * @param arenSn 仓库编码
	 * @param dataAuth	组织机构
	 * @param type 1.仓库 2.库区 3.库位
	 * @return List<Map<String,Object>> 获取编码，名称
	 * @date 2022-10-20 04:46:23
	 */
	public static List<Map<String, Object>> getWmsAreaGroup(String arenSn, String type, String dataAuth) {
		Map<String,Object> paramMap = new HashMap<String, Object>();
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT ID,AREA_NAME,SUPERIOR_ID,AREA_TYPE  FROM T_WMS_AREA WHERE 1 = 1 ");
		if(StrKit.isNotBlank(dataAuth)) {
			sb.append(" AND DATA_AUTH = :dataAuth  ");
			paramMap.put("dataAuth",dataAuth);
		}
		if(StrKit.isNotBlank(type)) {
			sb.append(" AND AREA_TYPE = :type  ");
			paramMap.put("type",type);
		}
		if (StrKit.isNotBlank(arenSn)) {
			sb.append(" AND AREN_SN = :arenSn  ");
			paramMap.put("arenSn", arenSn);
		}
		List<Map<String, Object>> resList = ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), paramMap);
		
		return resList;
	}
	
	/**
	 * 
	 * @MethodName: getWmsAreaGroupBySuperior
	 * @Description: 根据仓库SN,获取库区信息
	 * @author wangxiang
	 * @param superiorSn
	 * @param dataAuth
	 * @return List<Map<String,Object>>
	 * @date 2022-10-25 03:05:27
	 */
	public static List<Map<String, Object>>  getWmsAreaGroupBySuperior(String superiorSn,String dataAuth){
		Map<String,Object> paramMap = new HashMap<String, Object>();
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT AREA_SN,AREA_NAME,SUPERIOR_SN,AREA_TYPE  FROM T_WMS_AREA WHERE AREA_TYPE='2' ");
		if(StrKit.isNotBlank(dataAuth)) {
			sb.append(" AND DATA_AUTH = :dataAuth  ");
			paramMap.put("dataAuth",dataAuth);
		}
		if(StrKit.isNotBlank(superiorSn)) {
			sb.append(" AND SUPERIOR_SN = :superiorSn  ");
			paramMap.put("superiorSn",superiorSn);
		}
		List<Map<String, Object>> resList = ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), paramMap);
		
		return resList;
	}


}
