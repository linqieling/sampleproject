package moredev.productionctrl.packmanage.packoperation.dao;

import java.math.BigDecimal;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.common.utils.exception.N2MachineException;
import com.more.mes.common.utils.tools.DataUtils;
import com.more.mes.util.db.EnumDbType;

import moredev.common.cls.BussTemplate;
import moredev.common.cls.ScmTempPrint;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackContainerInfo;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackSnInfo;
import moredev.productionctrl.packmanage.packoperation.model.vo.PackContainerInfoTreeVo;
import moredev.productionctrl.packmanage.packoperation.model.vo.PackSnInfoVo;
import sync.SyncBase;

/**
 * @Title 包装dao类
 * @Description 包装dao类
 * @ClassName PackSnInfoDao
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-4-19 yuqian 创建类 
 */
public class PackSnInfoDao {
	
	private final Log log = LogFactory.getLog(PackSnInfoDao.class);
	private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	/**
	 * @Title  校验容器SN是否符合条码规则
	 * @param dataAuth 组织机构
	 * @param mPtiId 策略编码Id
	 * @param mBoxSn 容器SN
	 * @param mBoxLevel 容器层级
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<Object> checkRule(String dataAuth, String mPtiId, String mBoxSn, String mBoxLevel,
			UserDetail userDetails)  throws Exception {
		long startTime = System.currentTimeMillis();
		//输出参数 输出参数类型，有多少个输出参数对应多少个类型
		int[] outMap = new int[] {Types.VARCHAR };
		//输入参数
		Object[] paramArray = new Object[] { dataAuth, mPtiId, mBoxSn, mBoxLevel, "zh_CN"};
		Object[] executeProcedure = null;
		//存储过程名称
		String dataSource = "P_PACKING_CHECK_BOXSN_VALID";
		List<Object> relist = new ArrayList<Object>();
		try {
			//调用存储过程
			executeProcedure = daoSupport.executeProcedure(dataSource, paramArray, outMap);
			relist.add(executeProcedure[0]);
			return relist;
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			throw new N2MachineException("校验容器SN是否符合条码规则异常，异常原因：" + e.getMessage());
		}finally {
			long endTime = System.currentTimeMillis();
			String validResult = "NG";
			if(relist != null && relist.get(0) != null) {
				validResult = DataUtils.validOrderResultString(relist.get(0).toString());
			}
		}
	}

	/**
	 * @Title 创建容器sn
	 * @param dataAuth 组织机构
	 * @param mPtiId 策略编码Id
	 * @param mBoxSn 容器SN
	 * @param mPtdLevel 容器层级
	 * @param mFatherBoxSn 父级容器
	 * @param mMoNumber 制令单号
	 * @param mWorkstationSn 工作中心
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<Object> createBoxSn(String dataAuth, String mPtiSn, String mPtdLevel, String mBoxSn,
			String mFatherBoxSn, String mMoNumber, String mWorkstationSn,String docNo,String modelCodeId,
			String loginName,UserDetail userDetailsuserDetails) throws Exception {
		log.info("进入林茄玲包装临时旧接口");
		//输出参数 输出参数类型，有多少个输出参数对应多少个类型
		int[] outMap = new int[] {Types.VARCHAR, Types.VARCHAR};
		//输入参数
		Object[] paramArray = new Object[] { dataAuth, mPtiSn, mPtdLevel, mBoxSn == null ? "" : mBoxSn,mFatherBoxSn,mMoNumber,mWorkstationSn,docNo,modelCodeId,loginName, "zh_CN"};
		//存储过程名称
		String dataSource = "P_PACKING_CREATE_BOXSN";
		long startTime = System.currentTimeMillis();
		Object[] executeProcedure = null;
		List<Object> relist = new ArrayList<Object>();
		try {
			//调用存储过程
			executeProcedure = daoSupport.executeProcedure(dataSource, paramArray, outMap);
			relist.add(executeProcedure[0]);
			relist.add(executeProcedure[1]);
			return relist;
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			throw new N2MachineException("创建容器sn异常，异常原因：" + e.getMessage());
		}finally {
			long endTime = System.currentTimeMillis();
			String validResult = "NG";
			if(relist != null && relist.get(1) != null) {
				validResult = DataUtils.validOrderResultString(relist.get(1).toString());
			}
//			WipOperationLogOperation logOperation = new WipOperationLogOperation();
//			BigDecimal runTime = BigDecimal.valueOf(endTime - startTime);
//			WipOperationLog wipOperationLog = logOperation.initWipOperationLog(userDetails, dataAuth, null,
//					JsonKit.toJson(paramArray), dataSource, new BigDecimal(1), mBoxSn, validResult,
//					JsonKit.toJson(executeProcedure), null, null, runTime, ProductWorkTypeEnum.SN_CHECK);
//			logOperation.recodeWipOperationLog(wipOperationLog);
		}
	}

	/**
	 * 鉴于上个方法传不了变量到sn，重写
	 * @Title 创建容器sn (new)
	 * @param dataAuth 组织机构
	 * @param mPtiId 策略编码Id
	 * @param mBoxSn 容器SN
	 * @param mPtdLevel 容器层级
	 * @param mFatherBoxSn 父级容器
	 * @param mMoNumber 制令单号
	 * @param mWorkstationSn 工作中心
	 * @return
	 * @Author: 林茄玲
	 * @ChangeLog: 2025-9-22  创建方法
	 */
	public List<Object> createBoxSnNew(String dataAuth, String mPtiSn, String mPtdLevel, String mBoxSn,
									String mFatherBoxSn, String mMoNumber, String mWorkstationSn,String docNo,String modelCodeId,
									String loginName,UserDetail userDetailsuserDetails) throws Exception {

		log.info("进入林茄玲新接口");

		String dataSource = "P_C_GET_SN";
		long startTime = System.currentTimeMillis();
		Object[] executeProcedure = null;
		List<Object> relist = new ArrayList<Object>();
		try {
			String packTacticSql = "select a.*,b.SN_GEN_RULE,b.PACK_LEVEL,b.LEVEL_NAME,b.PACK_QTY from T_PACK_TACTICS_INFO a " +
					"left join T_PACK_TACTICS_DETAIL b on b.TACTICS_ID = a.id and b.PACK_LEVEL = ? " +
					" where a.ID = ?";
			List<Map<String, Object>> packTacticList =  ServiceFacade.getDaoSupport().queryForMapList(packTacticSql, new Object[] {mPtdLevel, mPtiSn});
			if (packTacticList == null || packTacticList.size() == 0) {
				return null;
			}
			String baseSql = " SELECT A.*,B.ITEM_CODE_ID from T_PM_MO_BASE A LEFT JOIN T_CO_BOM B ON B.ID = A.MODEL_CODE_ID where A.MO_NUMBER = ? ";
			List<Map<String, Object>> baseList =  ServiceFacade.getDaoSupport().queryForMapList(baseSql, new Object[] {mMoNumber});
			if (baseList == null || baseList.size() == 0) {
				return null;
			}

			String areaSql = "SELECT A.AREA_SN, A.ID  \n" +
					"        FROM T_CO_AREA A  \n" +
					"        WHERE A.AREA_SN = (SELECT B.PARENT_SN  \n" +
					"        FROM T_CO_AREA B  \n" +
					"        WHERE 1 = 1  \n" +
					"        AND B.AREA_SN = ?  \n" +
					"        AND B.AREA_TYPE = '2') ";
			List<Map<String, Object>> areaList =  ServiceFacade.getDaoSupport().queryForMapList(areaSql, new Object[] {mWorkstationSn});
			if (areaList == null || areaList.size() == 0) {
				return null;
			}

			String snGenRule = packTacticList.get(0).get("SN_GEN_RULE").toString();
			String packLevel = packTacticList.get(0).get("PACK_LEVEL").toString();
			String levelName = packTacticList.get(0).get("LEVEL_NAME").toString();
			BigDecimal packQty = (BigDecimal)packTacticList.get(0).get("PACK_QTY");
			String projectId = baseList.get(0).get("PROJECT_ID").toString();
			String deptId = baseList.get(0).get("DEPT_ID").toString();
			String aresSn = areaList.get(0).get("AREA_SN").toString();
			String aresId = areaList.get(0).get("ID").toString();
			String item_id = baseList.get(0).get("ITEM_CODE_ID").toString();

			//输出参数 输出参数类型，有多少个输出参数对应多少个类型 
			int[] outMap = new int[] { Types.VARCHAR, Types.VARCHAR };
			//输入参数
			String params = "M_PARAM:1;ITEM_ID:'d367a6040d614c4c8f6169c8c7edd53d'";
			List<Object> list = new ArrayList<Object>();
			list.add(dataAuth);//dataAuth
			list.add(snGenRule);// 条码生成配置ID
			list.add(params); // sql的参数
			list.add("1"); // 条码的数量
			list.add("lql");//用户ID
			list.add(HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale());

			//调用存储过程
			executeProcedure = daoSupport.executeProcedure(dataSource, list.toArray(),outMap);
			relist.add(executeProcedure[0]);
			relist.add(executeProcedure[1]);


			if ("OK".equals(executeProcedure[1])) {
				String boxSn = executeProcedure[0].toString();
				UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

				//生成容器 
				PackContainerInfo packContainerInfo = new PackContainerInfo();
				packContainerInfo.setId(SyncBase.GetUUid());
				packContainerInfo.setDeptId(userPrincipal.getDeptId());
				packContainerInfo.setCreateUser(userPrincipal.getUserId());
				packContainerInfo.setCreateTime(new Date());
				packContainerInfo.setDataAuth(userPrincipal.getDataAuth());
				packContainerInfo.setDataVersion(new Long("0"));

				packContainerInfo.setContainerSn(boxSn);
				packContainerInfo.setPackLevel(packLevel);
				packContainerInfo.setLevelName(levelName);
				packContainerInfo.setParentSn(mFatherBoxSn);
				packContainerInfo.setCapacity(packQty);
				packContainerInfo.setPackQty(new BigDecimal(0));
				packContainerInfo.setMoNumber(mMoNumber);
				packContainerInfo.setProjectId(projectId);
				packContainerInfo.setModelCodeId(modelCodeId);
				packContainerInfo.setAreaId(aresId);
				packContainerInfo.setContainerFlag("0");
				packContainerInfo.setWorkStationsn(mWorkstationSn);
				daoSupport.insert(packContainerInfo);

				if ("".equals(mFatherBoxSn)) {
					//父级容器包装数量+1
					String updateSql = "UPDATE T_PACK_CONTAINER_INFO  " +
							"         SET PACK_QTY = PACK_QTY + 1  " +
							"       WHERE CONTAINER_SN = ? ";
					ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[] { mFatherBoxSn });
				}

			}
			return relist;
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			throw new N2MachineException("创建容器sn异常，异常原因：" + e.getMessage());
		}finally {
			long endTime = System.currentTimeMillis();
			String validResult = "NG";
			if(relist != null && relist.get(1) != null) {
				validResult = DataUtils.validOrderResultString(relist.get(1).toString());
			}

		}
	}



	/**
	 *	获取打印信息
	 * @param dataAuth 组织机构
	 * @param labelId 模板ID
	 * @param itemSn 参数
	 * @param addType 打印类型
	 * @param lableInfo 数据
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public Map<String, Object> getPrintInfo(String labelId,String itemSn,String dataAuth,
			String addType,String lableInfo,ModelRequestContext context){
		BussTemplate bussTemplate = new BussTemplate();
		Map<String, Object> maps = bussTemplate.getLabelDetailInfo(labelId,itemSn, dataAuth, addType,context);
		if (addType.equals("3")) {// 自定义打印 
			JSONArray jsonArray = new JSONArray(lableInfo);
			maps.put("resultList", jsonArray);
		}
		if (null==maps || maps.isEmpty()) {
			return null;
		}
		//标签子集数据
		List<Map<String, Object>> subList = new ArrayList<Map<String,Object>>();
		List<Map<String, Object>> resultList = (List<Map<String, Object>>) maps.get("resultList");
		if (null == resultList || resultList.isEmpty()) {
			return null;
		}
		// 模板是否是清单打印
		Map<String, Object> temMap = (Map<String, Object>) maps.get("labelData");
		if (temMap.get("doc_flag").toString().equals("Y")) {
			// 数据项数据
			
			// 获取子集数据源
			List<Map<String, Object>> docList = bussTemplate.getMoreSourceByScm(labelId,dataAuth);
			String identicalKey;
			if (null != docList && docList.size() > 0) {
				// 获取自己数据源的sql语句
				String sqlText;// = StringUtils.toString(docList.get(0).get("SQL_TEXT"));
				for (Map<String, Object> map : resultList) {
					for (Entry<String, Object> entry : map.entrySet()) {
						//单个标签子集数据
						Map<String, Object> subMap = new HashMap<String, Object>();
						for (Map<String, Object> subsetMap : docList) {
							if (entry.getKey().equals(subsetMap.get("data_items_name").toString())) {
								sqlText = subsetMap.get("sql_text").toString();
								List<Map<String, Object>> subSetList = new BussTemplate().getSubLabelInfo(labelId, sqlText,
										entry.getValue().toString(),subsetMap.get("data_items_alias").toString(), dataAuth);
								subMap.put(entry.getKey(), subSetList);
								subMap.put("maxCount",subSetList.size());
								subMap.put("minCount",0);
								break;
							}
						}
						subList.add(subMap);
					}
					
				}

			}
		}
		  maps.put("subList", subList);
		  ScmTempPrint lsPrint = new ScmTempPrint(); 
		  return lsPrint.generateHtml(maps,0,0); 
	}
	
	/**
     *@Description: 自动打印
     * @return 
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
     */
	public Map<String, Object> isAutoprint(String autoprint, String dataAuth, ModelRequestContext context) {
		//返回格式需要改成map ，加入btw 打印，返回数据添加完毕，需要返回map 调整前端，和返回前端的代码   返回 resMap 数据
		List<Map<String, Object>> printList = new ArrayList<Map<String,Object>>();
		List<Map<String, Object>> btwList = new ArrayList<Map<String,Object>>(); //btw模板数据 
		Map<String, Object> infoMap = new HashMap<String, Object>();
		Map<String, Object> resMap = new HashMap<String, Object>();
		String labelName="";
		//String labelMd5="";
		String[] peintShare = autoprint.split(",");
		try {
			log.info("peintShare:::" + JsonKit.toJson(peintShare));
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		for (int i = 0; i < peintShare.length; i++) {
			String[] peintInfo = peintShare[i].split(":");
			try {
				log.info("peintInfo:::" + JsonKit.toJson(peintInfo));
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			String containerSn = peintInfo[0];
			String labelTemple = peintInfo[1];//标签模板
			String labelPrinter = peintInfo[2];//标签模板是否打印
			String listTemple = peintInfo[3];//单据模板
			String listPrinter = peintInfo.length > 4 ? peintInfo[4] : "";// 单据模板是否打印
			BussTemplate bussTemplate = new BussTemplate();
			log.info("labelPrinter:::" + labelPrinter);
			if (labelPrinter.equals("Y")) {
				Map<String, Object> tempMap = bussTemplate.getLabelType(labelTemple);
				//btw打印 数据格式
				//"[{"":"","SN":"2-20211109003","IMEI1":"寸","IMEI1_01":"显示屏"}]"
				if (null!=tempMap && tempMap.size()>0 && tempMap.get("label_type").toString().equals("2")) {
					infoMap = getPrintInfo(labelTemple, containerSn, dataAuth, "1", null,context);
					if (null==infoMap || infoMap.isEmpty()) {
						continue;
					}
					infoMap.put("packLevel", peintInfo[6]);
					infoMap.put("isLabel", "Y");
					printList.add(infoMap);
				}else {
					Map<String, Object> maps = bussTemplate.getLabelDetailInfo(labelTemple,containerSn, dataAuth, "1",context);
					//获取btw打印 数据格式
					List<Map<String, Object>> list =(List<Map<String, Object>>) maps.get("resultList");
					if (null==list || list.size()==0) {
						continue;
					}
					infoMap = ((List<Map<String, Object>>) maps.get("resultList")).get(0);
					//获取模板名称 和 Md5 担心当前电脑没有当前模板，需要通过当前两个字段 下载模板后在打印模板
					if (i==0) {
						Map<String, Object> labelData = (Map<String, Object>) maps.get("labelData");
						labelName = labelData.get("label_name").toString();
						//labelMd5 = labelData.get("label_md5").toString();
						resMap.put("templateId", labelTemple);
						resMap.put("packLevel", peintInfo[6]);
					}
					btwList.add(infoMap);
				
				}
				
			}
			log.info("listPrinter:::" + listPrinter);
			if (listPrinter.equals("Y")) {
				infoMap = getPrintInfo(listTemple, containerSn, dataAuth, "1", null,context);
				if (null==infoMap || infoMap.isEmpty()) {
					continue;
				}
				infoMap.put("packLevel", peintInfo[6]);
				infoMap.put("isLabel", "N");
				printList.add(infoMap);
			}
		}
		resMap.put("btwList", btwList);
		resMap.put("printList", printList);
		//resMap.put("labelMd5", labelMd5);
		resMap.put("labelName", labelName);
		return resMap;
		//return printList;
	}

	/**
	 *	通过指定容器获取父级容器
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<PackContainerInfo> getBoxSnBySub(String dataAuth, String boxSn) {
		//TODO需要的是层级展示，没有数据，暂时只能看看
//		String sql = "with recursive cte as(select t.CONTAINER_SN,t.PACK_LEVEL,t.CONTAINER_FLAG,t.PARENT_SN "
//				+ "from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = ? and t.data_auth = ? "
//				+ "union all select y.CONTAINER_SN,y.PACK_LEVEL,y.CONTAINER_FLAG,y.PARENT_SN "
//				+ "from T_PACK_CONTAINER_INFO y join cte c on c.PARENT_SN = y.CONTAINER_SN) select * from cte";
		String sql = " SELECT * FROM T_PACK_CONTAINER_INFO "
				+ " WHERE  DATA_AUTH = ? "
				+ " START WITH CONTAINER_SN = ?  CONNECT BY PRIOR  PARENT_SN = CONTAINER_SN  ";
//		String 
		log.info("EnumDbType.PG_DB_TYPE.getDbType()::" + EnumDbType.PG_DB_TYPE.getDbType());
		log.info("ServiceFacade.getDaoSupport().getDbType().getName()::"
				+ ServiceFacade.getDaoSupport().getDbType().getName());
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = " 	WITH RECURSIVE T   AS ( " + " SELECT A.* "
					+ " FROM T_PACK_CONTAINER_INFO A WHERE A.DATA_AUTH = ? AND  A.CONTAINER_SN = ?  " + " UNION ALL "
					+ " SELECT A.* " + " FROM T_PACK_CONTAINER_INFO A "
					+ " JOIN T ON A.CONTAINER_SN  = T.PARENT_SN AND A.DATA_AUTH = T.DATA_AUTH " + " ) "
					+ " SELECT * FROM T ";
		}
		return daoSupport.queryForBeanList(sql, new Object[] {dataAuth, boxSn }, PackContainerInfo.class);
	}

	/**
	 *	对容器sn的包装总数进行赋值
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public Integer setSumPackByBoxSn(String dataAuth,String boxSn,String userId){
		try {
			String sql= "  UPDATE T_PACK_CONTAINER_INFO SET   TOTAL_PACK =( SELECT coalesce(SUM(PRO_QTY),0) FROM T_PACK_SN_INFO WHERE CONTAINER_SN IN ( "
					+ " SELECT T.CONTAINER_SN  FROM T_PACK_CONTAINER_INFO T  WHERE  T.DATA_AUTH = ? "
					+ " START WITH CONTAINER_SN = ?  CONNECT BY PRIOR  PARENT_SN = CONTAINER_SN  )  "
					+ " AND DATA_AUTH = ?  ),EDIT_TIME = ?,EDIT_USER = ? WHERE CONTAINER_SN = ? AND DATA_AUTH = ? ";

			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				sql = "UPDATE T_PACK_CONTAINER_INFO SET "
						+ "TOTAL_PACK =(SELECT SUM(PRO_QTY) FROM T_PACK_SN_INFO WHERE CONTAINER_SN IN ("
						+ "with recursive cte as("
						+ "select t.CONTAINER_SN,t.PACK_LEVEL,t.CONTAINER_FLAG,t.PARENT_SN from T_PACK_CONTAINER_INFO t "
						+ "where t.data_auth = ?  and t.CONTAINER_SN = ? union all select y.CONTAINER_SN,y.PACK_LEVEL,"
						+ "y.CONTAINER_FLAG,y.PARENT_SN from T_PACK_CONTAINER_INFO y join cte c on c.PARENT_SN = y.CONTAINER_SN)"
						+ "select CONTAINER_SN from cte) AND DATA_AUTH = ? ),"
						+ "edit_time = ?,edit_user = ? WHERE CONTAINER_SN = ? AND DATA_AUTH = ?";

			}
			daoSupport.executeSQL(sql, new Object[] {dataAuth,boxSn,dataAuth,new Date(),userId,boxSn,dataAuth});
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return 0;
		}
		
	}

	/**
	 * @Description: 获取当前容器SN信息
	 * @param dataAuth      组织机构
	 * @param moNumber      制令单
	 * @param workStationSn 工作中心
	 * @param packLevel     层级
	 * @return boolean
	 */
	public boolean checkLevel(String dataAuth, String workStationSn, String packLevel, String moNumber) {
		String sql = "SELECT count(1) FROM T_PACK_CONTAINER_INFO WHERE DATA_AUTH = ? AND MO_NUMBER=? "
				+ "AND WORK_STATIONSN=?";
		int count = daoSupport.queryForInt(sql, new Object[] { dataAuth, moNumber, workStationSn });
		// count== 0 表示当前制令单下还未生成容器，就不校验层级是否一致
		if (count == 0) {
			return true;
		}
		sql = "SELECT count(1) FROM T_PACK_CONTAINER_INFO WHERE DATA_AUTH =? AND WORK_STATIONSN=? AND PACK_LEVEL=? "
				+ "AND MO_NUMBER=?";
		BigDecimal p = StringUtils.isBlank(packLevel) ? new BigDecimal(0) : new BigDecimal(packLevel);
		count = daoSupport.queryForInt(sql, new Object[] { dataAuth, workStationSn, packLevel, moNumber });
		return count == 0 ? false : true;
	}

	/**
	 * @Description: 校验产品SN 是否是不良和报废品
	 * @param dataAuth 组织机构
	 * @param moNumber 制令单
	 * @param proSn    产品SN
	 * @return boolean
	 */
	public boolean checkTracking(String dataAuth, String moNumber, String proSn) {
		String sql = "SELECT count(1) FROM T_WIP_TRACKING WHERE DATA_AUTH = ? AND MO_NUMBER = ? "
				+ "	 AND PRO_SN = ? ";
		int count = daoSupport.queryForInt(sql, new Object[] { dataAuth, moNumber, proSn });
		if (count == 0) {
			return true;
		}
		sql = " SELECT count(1) FROM T_WIP_TRACKING WHERE DATA_AUTH =? AND MO_NUMBER=? AND PRO_SN = ? "
				+ " AND ERROR_FLAG IN ('1','3') ";
		count = daoSupport.queryForInt(sql, new Object[] { dataAuth, moNumber, proSn });
		return count == 0 ? true : false;
	}

	/**
	 * @Description: 是否产品包装
	 * @Param: isContainer 是否容器包装 true -容器包装，false -否
	 * @param isCheckMinContiane 箱是否选择最上层容器
	 * @return boolean
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public boolean isProductPack(boolean isSelected, boolean isCheckMinContiane) {
		if (!isSelected || isCheckMinContiane) {
			return true;
		}
		return false;
	}
	/**
	 * 比较产品SN数量
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public int getContainerSnStatus(String dataAuth, String boxSn, String status) {
		String sql = "SELECT count(1) FROM T_PACK_CONTAINER_INFO WHERE DATA_AUTH = ? AND CONTAINER_SN = ?  AND CONTAINER_FLAG = ?";
		return daoSupport.queryForInt(sql, new Object[] { dataAuth, boxSn, status });
	}
	
	/**
	 * 校验sn 是否符合混单校验
	 * @param dataAuth 组织机构
	 * @param moNumber 制令单
	 * @param boxSn 容器sn
	 * @param workStationSn 工作中心
	 * @return
	 */
	public int checkProSnByIsMixPaxk(String dataAuth,String moNumber, String boxSn,String workStationSn) {
		String sql ="SELECT count(1) FROM T_WIP_TRACKING WHERE PRO_SN = ? AND DATA_AUTH = ?";
		 int count = daoSupport.queryForInt(sql, new Object[] {boxSn,dataAuth});
		 if (count==0) {
			return 1;
		}
		 sql = "SELECT 1 FROM T_WIP_TRACKING T LEFT JOIN T_PM_MO_BASE T1 ON T.MO_NUMBER = T1.MO_NUMBER "
		 		+ "AND T.DATA_AUTH =T1.DATA_AUTH WHERE EXISTS( SELECT 1 FROM T_PM_MO_BASE A "
		 		+ "LEFT JOIN T_PM_PROJECT_BASE B ON A.PROJECT_ID = B.ID WHERE A.MO_NUMBER = ? AND A.DATA_AUTH = ? "
		 		+ "AND A.MODEL_CODE =T.MODEL_CODE AND A.MODEL_VER =T1.MODEL_VER AND A.DATA_AUTH =T.DATA_AUTH and "
		 		+ "coalesce(B.CUST_CODE, '0') = coalesce(T.CUST_CODE, '0')";
				if (StringUtils.isNotBlank(workStationSn)) {
					sql+= " AND A.AREA_SN=T1.AREA_SN  ";
				}
				sql+= " ) AND  T.PRO_SN =? AND T.DATA_AUTH = ?  " ;
		return daoSupport.queryForInt(sql, new Object[] {moNumber,dataAuth,boxSn,dataAuth});
	}
	/**
	 * @Description: 若制令单有启用顺序包装，则判定该SN之前的SN是否已包装完成，若没有，则输出没完成包装的SN进行占位；
	 * @param dataAuth       组织机构
	 * @param packSn         箱SN
	 * @param mWorkStationSn 工作中心sn
	 * @param mWorkStationId 工作中心ID
	 * @param checkFlowCount 连续多少个SN需要提示
	 * @param isFalg         是否容器包装
	 * @param checkLevels    层级
	 * @param mIsInput       是否首次投入 Y是 N否
	 * @return
	 */
	public String[] checkSnOrder(String dataAuth, String moNumber, String packSn, String mWorkStationSn,
			String mWorkStationId, int checkFlowCount, String packtype, boolean isProductPack, String checkLevels,
			String mIsInput,UserDetail userDetails) throws Exception {
		long startTime = System.currentTimeMillis();
		String maxLevel = "";// 勾选最小层级index+1
		String minLevel = "";// 勾选最大层级index+1
		String checkLevelStrs[] = checkLevels.split(",");
		for (int i = 0; i < checkLevelStrs.length; i++) {
			if (i == 0) {
				minLevel = checkLevelStrs[i];
			}
			if (i == checkLevelStrs.length - 1) {
				maxLevel = checkLevelStrs[i];
			}
		}
		// 输出的参数
		int[] outMap = new int[] {Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR};
		//输入参数
		Object[] paramArray = new Object[] { dataAuth, moNumber, packSn,mWorkStationId,mWorkStationSn,checkFlowCount + "",packtype,isProductPack ? "Y" : "N",maxLevel,minLevel,mIsInput,"", "zh_CN"};
		//存储过程名称
		String dataSource = "P_PACKING_CHECKSN_ORDER";
		List<Object> relist = new ArrayList<Object>();
		Object[] executeProcedure = null;
		try {
			//调用存储过程
			executeProcedure = daoSupport.executeProcedure(dataSource, paramArray, outMap);
			relist.add(executeProcedure[0]);
			relist.add(executeProcedure[1]);
			relist.add(executeProcedure[2]);
			relist.add(executeProcedure[3]);
			relist.add(executeProcedure[4]);
			relist.add(executeProcedure[5]);
			if (null == relist || relist.isEmpty()) {
				return null;
			} else {
//	                若是箱包装
				if (!isProductPack) {
					return new String[] { relist.get(0) == null ? "" : relist.get(0).toString(), // 容器SN
							relist.get(1) == null ? "" : relist.get(1).toString(), // 容器层级
							relist.get(2) == null ? "" : Integer.toString(checkLevels.split(",").length), // 策略总层级数
							relist.get(5) == null ? "" : relist.get(5).toString(), // 输出消息
							relist.get(3) == null ? "" : relist.get(3).toString() // 是否需要手动添加容器Sn
					};
				} else {
					return new String[] { relist.get(0) == null ? "" : relist.get(0).toString(), // 容器SN
							relist.get(1) == null ? "" : relist.get(1).toString(), // 容器层级
							relist.get(2) == null ? "" : relist.get(2).toString(), // 策略总层级数
							relist.get(5) == null ? "" : relist.get(5).toString(), // 输出消息
							relist.get(3) == null ? "" : relist.get(3).toString() // 是否需要手动添加容器Sn
					};
				}

			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			throw new N2MachineException("创建容器sn异常，异常原因：" + e.getMessage());
		}finally {
			long endTime = System.currentTimeMillis();
			String validResult = "NG";
			if(relist != null && relist.get(5) != null) {
				validResult = DataUtils.validOrderResultString(relist.get(5).toString());
			}
//			WipOperationLogOperation logOperation = new WipOperationLogOperation();
//			BigDecimal runTime = BigDecimal.valueOf(endTime - startTime);
//			WipOperationLog wipOperationLog = logOperation.initWipOperationLog(userDetails, dataAuth, null,
//					JsonKit.toJson(paramArray), dataSource, new BigDecimal(1), packSn, validResult,
//					JsonKit.toJson(executeProcedure), mWorkStationId, mWorkStationSn, runTime, 
//					ProductWorkTypeEnum.SN_CHECK);
//			logOperation.recodeWipOperationLog(wipOperationLog);
		}
	}

	/**
	 * @Description: 获取容器目录
	 * @param dataAuth 组织机构
	 * @param moNumber 制令单号
	 * @return
	 */
	public List<Map<String, Object>> getContainerSn(String dataAuth, String containerSn) {
		String sql = "SELECT A.CONTAINER_FLAG AS FLAG,A.CAPACITY,A.PACK_QTY,A.PACK_LEVEL FROM T_PACK_CONTAINER_INFO A "
				+ "WHERE 1=1";
		Map<String, Object> whereMap = new HashMap<String, Object>();
		if (StringUtils.isNotBlank(dataAuth)) {
			sql += " AND A.DATA_AUTH =:dataAuth ";
			whereMap.put("dataAuth", dataAuth);
		}
		if (StringUtils.isNotBlank(containerSn)) {
			sql += " AND A.CONTAINER_SN =:containerSn ";
			whereMap.put("containerSn", containerSn);
		}
		sql += " ORDER BY A.CONTAINER_SN DESC";
		return daoSupport.queryForMapList(sql, whereMap);
	}

	/**
	 * @Description: 若制令单有启用顺序包装，则判定该SN之前的SN是否已包装完成，若没有，则输出没完成包装的SN进行占位；
	 * @param dataAuth       组织机构
	 * @param packSn         箱SN
	 * @param mWorkStationSn 工作中心sn
	 * @param mWorkStationId 工作中心ID
	 * @param checkFlowCount 连续多少个SN需要提示
	 * @param isFalg         是否容器包装
	 * @param checkLevels    层级
	 * @param mIsInput       是否首次投入 Y是 N否
	 * @return
	 */
	public String[] getAvailableBoxBySn(String dataAuth, String moNumber, String packSn, String mWorkStationSn,
			String mWorkStationId, int checkFlowCount, String packtype, boolean isProductPack, String checkLevels,
			String mIsInput,UserDetail userDetails) throws Exception {

		log.info("进入林茄玲1111111111111");
		long startTime = System.currentTimeMillis();
		String maxLevel = "";// 勾选最小层级index+1
		String minLevel = "";// 勾选最大层级index+1
		String checkLevelStrs[] = checkLevels.split(",");
		for (int i = 0; i < checkLevelStrs.length; i++) {
			if (i == 0) {
				minLevel = checkLevelStrs[i];
			}
			if (i == checkLevelStrs.length - 1) {
				maxLevel = checkLevelStrs[i];
			}
		}
		//输出参数 输出参数类型，有多少个输出参数对应多少个类型
		int[] outMap = new int[] {Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR };
		//输入参数
		Object[] paramArray = new Object[] { dataAuth, packSn, moNumber, mWorkStationId,mWorkStationSn,packtype,"",isProductPack ? "Y" : "N",maxLevel,minLevel, "zh_CN"};
		//存储过程名称
		String dataSource = "P_PACKING_GET_AVAILABLE_BOX_EX";
		List<Object> relist = new ArrayList<Object>();
		Object[] executeProcedure = null;
		try {
			//调用存储过程
			executeProcedure = daoSupport.executeProcedure(dataSource, paramArray, outMap);
			relist.add(executeProcedure[0]);
			relist.add(executeProcedure[1]);
			relist.add(executeProcedure[2]);
			relist.add(executeProcedure[3]);
			relist.add(executeProcedure[4]);
			relist.add(executeProcedure[5]);
			if (null == relist || relist.isEmpty()) {
				return null;
			} else {
				//	                若是箱包装
				if (!isProductPack) {
					return new String[] { relist.get(0) == null ? "" : relist.get(0).toString(), // 容器SN
							relist.get(1) == null ? "" : relist.get(1).toString(), // 容器层级
							relist.get(2) == null ? "" : Integer.toString(checkLevels.split(",").length), // 策略总层级数
							relist.get(5) == null ? "" : relist.get(5).toString(), // 输出消息
							relist.get(4) == null ? "" : relist.get(4).toString() // 是否需要手动添加容器Sn
					};
				} else {
					return new String[] { relist.get(0) == null ? "" : relist.get(0).toString(), // 容器SN
							relist.get(1) == null ? "" : relist.get(1).toString(), // 容器层级
							relist.get(2) == null ? "" : relist.get(2).toString(), // 策略总层级数
							relist.get(5) == null ? "" : relist.get(5).toString(), // 输出消息
							relist.get(4) == null ? "" : relist.get(4).toString() // 是否需要手动添加容器Sn
					};
				}

			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			throw new N2MachineException("校验容器SN是否符合条码规则异常，异常原因：" + e.getMessage());
		}finally {
			long endTime = System.currentTimeMillis();
			String validResult = "NG";
			if(relist != null && relist.get(5) != null) {
				validResult = DataUtils.validOrderResultString(relist.get(5).toString());
			}
//			WipOperationLogOperation logOperation = new WipOperationLogOperation();
//			BigDecimal runTime = BigDecimal.valueOf(endTime - startTime);
//			WipOperationLog wipOperationLog = logOperation.initWipOperationLog(userDetails, dataAuth, null,
//					JsonKit.toJson(paramArray), dataSource, new BigDecimal(1), packSn, validResult,
//					JsonKit.toJson(executeProcedure), null, null, runTime, ProductWorkTypeEnum.SN_CHECK);
//			logOperation.recodeWipOperationLog(wipOperationLog);
		}
	}

	/**
	 *	通过指定容器生成容器
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public Map<String, Object> getBoxSn(String dataAuth, String boxSn) {
		String sql = " SELECT CONTAINER_SN,PACK_LEVEL FROM ( "
				+ " SELECT T.CONTAINER_SN,T.PACK_LEVEL,T.CONTAINER_FLAG,T.PARENT_SN FROM T_PACK_CONTAINER_INFO T "
				+ " WHERE  DATA_AUTH = ?  START WITH CONTAINER_SN = ?  CONNECT BY PRIOR  PARENT_SN = CONTAINER_SN  ) where ROWNUM=1 ";
//		String 
//		String sql = " WITH CTE_NAME AS (   SELECT T.CONTAINER_SN,T.PACK_LEVEL,T.CONTAINER_FLAG,T.PARENT_SN  FROM "
//				+ " T_PACK_CONTAINER_INFO T WHERE T.CONTAINER_SN = ? AND T.DATA_AUTH = ? AND PACK_QTY < CAPACITY AND CONTAINER_FLAG='0' "
//				+ " UNION ALL  SELECT Y.CONTAINER_SN,Y.PACK_LEVEL,Y.CONTAINER_FLAG,Y.PARENT_SN "
//				+ " FROM T_PACK_CONTAINER_INFO Y JOIN T_PACK_CONTAINER_INFO  C ON C.PARENT_SN = Y.CONTAINER_SN  ) SELECT CONTAINER_SN,PACK_LEVEL FROM CTE_NAME where rownum = 1 ";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = "with recursive cte as(select t.CONTAINER_SN,t.PACK_LEVEL,t.CONTAINER_FLAG,t.PARENT_SN from "
					+ "T_PACK_CONTAINER_INFO t where t.data_auth = ?  and t.CONTAINER_SN = ? AND PACK_QTY < CAPACITY "
					+ "AND CONTAINER_FLAG='0' union all select y.CONTAINER_SN,y.PACK_LEVEL,y.CONTAINER_FLAG,y.PARENT_SN "
					+ "from T_PACK_CONTAINER_INFO y join cte c on c.PARENT_SN = y.CONTAINER_SN)select CONTAINER_SN,PACK_LEVEL "
					+ "from cte limit 1";
		}

		return daoSupport.queryForMap(sql, new Object[] { dataAuth,boxSn });
	}

	/**
	 * 获取在线打印标识
	 * @param dataAuth 组织机构
	 * @param tacticsvCode 策略编码
	 * @param packLevel 容器层级
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public Map<String, Object> getOnlinePrint(String dataAuth, String packLevel, String tacticsId) {
		String sql = "SELECT T.id,sn_gen_rule FROM T_PACK_TACTICS_DETAIL T LEFT JOIN T_PACK_TACTICS_INFO T1 "
				+ "ON T.TACTICS_ID = T1.ID WHERE T1.ID=? AND T.PACK_LEVEL =? AND T.DATA_AUTH=?";
		return daoSupport.queryForMap(sql, new Object[] { tacticsId, packLevel, dataAuth });
	}

	/**
	 *  修改容器信息
	 * @param dataAuth 组织机构
	 * @param proSn 产品SN
	 * @return
	 */
	public void updateBoxSnByBoxSn(String dataAuth, String docNo,int proQty,String boxSn,
			String modelCode) {
		String sql =  "UPDATE T_PACK_CONTAINER_INFO A SET A.PACK_QTY = A.PACK_QTY + ?,A.MODEL_CODE = ? "
				+ "WHERE A.CONTAINER_SN = ? AND A.DATA_AUTH = ? ";
		 daoSupport.executeSQL(sql, new Object[] { proQty,modelCode,boxSn,dataAuth });
	}

	/**
	 *	通过T_WIP_TRACKING 获取数量
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public Map<String, Object> getProNumByTrack(String dataAuth, String packSn) {

		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			sql = "SELECT coalesce(PRO_QTY,0) AS PRO_QTY FROM T_WIP_TRACKING WHERE PRO_SN = ? AND DATA_AUTH = ? LIMIT 1 ";
		}else {
			sql = "SELECT coalesce(PRO_QTY,0) AS PRO_QTY FROM T_WIP_TRACKING WHERE PRO_SN = ? AND DATA_AUTH = ? AND ROWNUM = 1";
		}
		return daoSupport.queryForMap(sql, new Object[] { packSn, dataAuth});
	}

	/**
	 * 获取容器和父级容器信息
	 * @param dataAuth 组织机构
	 * @param containerSn 容器SN
	 * @param flag 关结标识
	 * @return
	 */
	public List<Map<String, Object>> getAllBoxSnByBoxSn(String dataAuth, String containerSn, String flag) {
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			String sql = "SELECT T.CONTAINER_SN,PACK_LEVEL FROM (select A.CAPACITY,A.PACK_QTY,A.CONTAINER_FLAG,A.CONTAINER_SN,"
					+ "A.PACK_LEVEL from (with recursive cte as(select t.data_auth,t.CAPACITY,t.PACK_QTY,t.CONTAINER_FLAG,"
					+ "t.PARENT_SN,t.CONTAINER_SN,t.PACK_LEVEL from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = ? "
					+ "union all select y.data_auth,y.CAPACITY,y.PACK_QTY,y.CONTAINER_FLAG,y.PARENT_SN,y.CONTAINER_SN,"
					+ "y.PACK_LEVEL from T_PACK_CONTAINER_INFO y join cte c on c.PARENT_SN = y.CONTAINER_SN)select * from cte) A"
					+ " where A.DATA_AUTH = ?) T WHERE T.CAPACITY<=T.PACK_QTY AND T.CONTAINER_FLAG = ?";
			return daoSupport.queryForMapList(sql, new Object[] { containerSn, dataAuth, flag });
		} else {
			String sql = " select * from  T_PACK_CONTAINER_INFO where data_auth = ? and CONTAINER_FLAG = ? START WITH CONTAINER_SN = ?  CONNECT BY PRIOR  PARENT_SN  = CONTAINER_SN  ";
			return daoSupport.queryForMapList(sql, new Object[] { dataAuth, flag, containerSn });
		}
		
	}
	
	/**
	 * 判断容器/父级容器 是否关结
	 * @param dataAuth 组织机构
	 * @param containerSn 容器SN
	 * @param flag 关结标识
	 * @return
	 */
	public int checkBoxSnFlagBySn(String dataAuth, String containerSn, String flag) {
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			String sql = "SELECT 1 FROM (select A.CAPACITY,A.PACK_QTY,A.CONTAINER_FLAG from (with recursive cte as("
					+ "select t.data_auth,t.CAPACITY,t.PACK_QTY,t.CONTAINER_FLAG,t.PARENT_SN,t.CONTAINER_SN,t.PACK_LEVEL "
					+ "from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = ? union all select y.data_auth,y.CAPACITY,y.PACK_QTY,"
					+ "y.CONTAINER_FLAG,y.PARENT_SN,y.CONTAINER_SN,y.PACK_LEVEL from T_PACK_CONTAINER_INFO y join cte c on "
					+ "c.PARENT_SN = y.CONTAINER_SN)select * from cte) A where A.DATA_AUTH = ?) T "
					+ "WHERE T.CAPACITY > T.PACK_QTY AND T.CONTAINER_FLAG = ? limit 1";
			return daoSupport.queryForInt(sql, new Object[] { containerSn, dataAuth, flag });
		} else {
			String sql = " select count(1) from  T_PACK_CONTAINER_INFO where data_auth = ?  and CONTAINER_FLAG =?  and CAPACITY > PACK_QTY  START WITH CONTAINER_SN = ?  CONNECT BY PRIOR  PARENT_SN  = CONTAINER_SN  ";
			return daoSupport.queryForInt(sql, new Object[] { dataAuth, flag, containerSn });
		}
		
	}
	/**
     *@Description:获取打印数据
     * @param dataAuth       组织机构
	 * @param operaBoxSn      容器SN
	 * @param tacticsCode 	 策略编码
	 * @return 
	 */
	public Map<String, Object> getPrinterInfo(String dataAuth,String tacticsCode,String packLevel) {
		String sql = "SELECT A.LABEL_ID,COALESCE(A.PRINT_LABEL,'N') AS PRINT_LABEL,"
				+ "A.LIST_ID,coalesce(A.PRINT_LIST,'N') AS PRINT_LIST,A.PACK_LEVEL FROM T_PACK_TACTICS_DETAIL A "
				+ "LEFT JOIN T_PACK_TACTICS_INFO B ON A.TACTICS_ID = B.ID AND A.DATA_AUTH = B.DATA_AUTH "
				+ "WHERE B.TACTICS_CODE = ? AND A.DATA_AUTH = ? AND A.PACK_LEVEL = ? and rownum =  1";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = "SELECT A.LABEL_ID,COALESCE(A.PRINT_LABEL,'N') AS PRINT_LABEL,"
					+ "A.LIST_ID,coalesce(A.PRINT_LIST,'N') AS PRINT_LIST,A.PACK_LEVEL FROM T_PACK_TACTICS_DETAIL A "
					+ "LEFT JOIN T_PACK_TACTICS_INFO B ON A.TACTICS_ID = B.ID AND A.DATA_AUTH = B.DATA_AUTH "
					+ "WHERE B.TACTICS_CODE = ? AND A.DATA_AUTH = ? AND A.PACK_LEVEL = ? LIMIT 1";

		}

		return daoSupport.queryForMap(sql, new Object[] {tacticsCode,dataAuth,packLevel});
	}
	
	/**
	 * 修改容器状态
	 * @param dataAuth 组织机构
	 * @param containerSn 容器SN
	 * @param flag 关结标识
	 * @return
	 */
	public void updateBoxSnFlag(String dataAuth, String containerSn,String flag) {
		String sql = "UPDATE T_PACK_CONTAINER_INFO A SET A.CONTAINER_FLAG = ? "
				+ "WHERE A.CONTAINER_SN = ? AND A.DATA_AUTH = ? ";
		daoSupport.executeSQL(sql, new Object[] { flag,containerSn,dataAuth});
	}
	/**
     *@Description: 库内包装 -- 自动关结
     * @param dataAuth       组织机构(M_DATA_AUTH)
	 * @param operaBoxSn      容器SN
	 * @param tacticsCode 	 策略编码
	 * @return 
	 */
	public String updateFlag(String dataAuth,String operaBoxSn,String tacticsCode) {
		String autoprint="";
		//获取当前容器SN和父级容器SN
		List<Map<String, Object>> allSnList = getAllBoxSnByBoxSn(dataAuth, operaBoxSn, "0");
		for (Map<String, Object> map2 : allSnList) {
			//判定其所有子集是否有可包装容器
			int count = checkBoxSnFlagBySn(dataAuth, map2.get("container_sn").toString(), "0");
			if(count==0) {
				Map<String, Object> printerMap = getPrinterInfo(dataAuth, tacticsCode, map2.get("pack_level").toString());
				if (null!=printerMap && !printerMap.isEmpty()) {
					if (StringUtils.isBlank(autoprint)) {
						autoprint = map2.get("container_sn") +":"+printerMap.get("label_id")
						+":"+printerMap.get("print_label")+":"+printerMap.get("list_id")
						+":"+printerMap.get("print_list")+":"+""+":"+printerMap.get("pack_level");
					}else {
						autoprint+=","+ map2.get("container_sn") +":"+printerMap.get("label_id")
						+":"+printerMap.get("print_label")+":"+printerMap.get("list_id")
						+":"+printerMap.get("print_list")+":"+""+":"+printerMap.get("pack_level");
					}
				}
				//关结容器SN
				updateBoxSnFlag(dataAuth, map2.get("container_sn").toString(), "1");
			}
		}	
		return autoprint;
	}

	/**
	 *  修改容器信息
	 * @param dataAuth 组织机构
	 * @param proSn 产品SN
	 * @return
	 */
	public List<Map<String, Object>> getContainerInfo(String dataAuth,String boxSn) {
		String sql = "SELECT T.CONTAINER_SN FROM ( SELECT A.CONTAINER_SN from (with recursive cte as(select t.data_auth,"
				+ "t.CAPACITY,t.PACK_QTY,t.CONTAINER_FLAG,t.PARENT_SN,t.CONTAINER_SN,t.PACK_LEVEL "
				+ "from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = ? union all select y.data_auth,"
				+ "y.CAPACITY,y.PACK_QTY,y.CONTAINER_FLAG,y.PARENT_SN,y.CONTAINER_SN,y.PACK_LEVEL "
				+ "from T_PACK_CONTAINER_INFO y join cte c on c.PARENT_SN = y.CONTAINER_SN)select * from cte) A "
				+ "where A.DATA_AUTH = ?) T limit 5";
		return daoSupport.queryForMapList(sql, new Object[] { boxSn,dataAuth });
	}

	/**
	 * 比较产品SN数量
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public int getProSnNumByContainerSn(String dataAuth, String boxSn) {
		String sql = "SELECT 1 FROM T_PACK_SN_INFO WHERE CONTAINER_SN IN(with recursive cte as(select t.CONTAINER_SN,"
				+ "t.PACK_LEVEL,t.CONTAINER_FLAG,t.PARENT_SN from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = ? and "
				+ "t.data_auth = ? union all select y.CONTAINER_SN,y.PACK_LEVEL,y.CONTAINER_FLAG,y.PARENT_SN from "
				+ "T_PACK_CONTAINER_INFO y join cte c on c.PARENT_SN = y.CONTAINER_SN)select CONTAINER_SN from cte) AND "
				+ "DATA_AUTH = ?";
		return daoSupport.queryForInt(sql, new Object[] {boxSn, dataAuth , dataAuth });
	}

	/**
	 * 校验产品SN
	 * @param dataAuth 组织机构
	 * @param itemSn 产品SN
	 * @param docNo 单号
	 * @param mover 版本
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public List<Map<String, Object>> checkTrackingByControlType(String dataAuth, String itemSn,String docNo,String mover) {
		Map<String, Object> paraMap = new HashMap<String, Object>();
 		String sql = "SELECT 1 FROM T_WIP_TRACKING T LEFT JOIN T_PM_MO_BASE T1 ON T.MO_NUMBER = T1.MO_NUMBER "
 				+ "AND T.DATA_AUTH = T1.DATA_AUTH" ;
 		String sqlWhere=" WHERE 1=1 ";
 		if (StringUtils.isNotBlank(itemSn)) {
 			sqlWhere +=" AND T.PRO_SN =:itemSn " ;
			paraMap.put("itemSn", itemSn);
		}
 		if (StringUtils.isNotBlank(dataAuth)) {
 			sqlWhere +=" AND T.DATA_AUTH =:dataAuth " ;
			paraMap.put("dataAuth", dataAuth);
		}
		if (StringUtils.isNotBlank(docNo)) {
			sqlWhere +=" AND T1.PROJECT_NO =:docNo " ;
			paraMap.put("docNo", docNo);
		}
		if (StringUtils.isNotBlank(mover)) {
			sqlWhere +=" AND T1.MODEL_VER =:mover " ;
			paraMap.put("mover", mover);
		}
		return daoSupport.queryForMapList(sql+sqlWhere, paraMap);
	}

	/**
	 * 产品SN是否包装
	 * @param dataAuth 组织机构
	 * @param proSn 产品SN
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public int checkIsPack(String dataAuth, String proSn) {
		String sql = "SELECT 1 FROM T_PACK_SN_INFO A WHERE A.PRO_SN = ? AND A.DATA_AUTH = ?";
		return daoSupport.queryForInt(sql, new Object[] { proSn, dataAuth });
	}

	/**
	 * 获取包装数量总和
	 * @param dataAuth 组织机构
	 * @param docNo 单号
	 * @param modelCode 产品料号
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public Map<String, Object> getSumProQty(String dataAuth, String docNo, String modelCode) {
		String sql = "SELECT coalesce(SUM(A.PRO_QTY), 0) as sumPackQty FROM T_PACK_SN_INFO A "
				+ "WHERE A.pro_lot = ? AND MODEL_CODE = ? AND A.DATA_AUTH = ?";
		return daoSupport.queryForMap(sql, new Object[] { docNo, modelCode, dataAuth });
	}

	public Map<String, Object> getBoxSn(String dataAuth, String modelCode, String minLevel,String maxLevel, String docNo) {
		String sql = "SELECT T.CONTAINER_SN FROM (SELECT A.CONTAINER_SN FROM T_PACK_CONTAINER_INFO A "
				+ "WHERE A.CAPACITY>A.PACK_QTY AND A.PACK_LEVEL<=?";
		if (maxLevel.equals("1")) {
			sql += " AND (A.PARENT_SN IS NULL OR A.PARENT_SN = 'N/A') ";
		}
		sql += " AND A.MODEL_CODE=? AND A.CONTAINER_SN NOT IN(SELECT A.CONTAINER_SN "
				+ "  FROM T_PACK_CONTAINER_INFO A " + "  WHERE  A.DATA_AUTH=?"
				+ "  START WITH A.PARENT_SN='N/A' AND A.MODEL_CODE=? "
				+ "  CONNECT BY PRIOR A.CONTAINER_SN=A.PARENT_SN " + "  )  " + "  AND A.CONTAINER_SN NOT IN( "
				+ "  SELECT  A.CONTAINER_SN " + "  FROM T_PACK_CONTAINER_INFO A "
				+ "  WHERE A.CONTAINER_FLAG='1' AND A.DATA_AUTH=? AND A.MODEL_CODE=? AND ) "
				+ "  AND not exists( " + "  SELECT f.CONTAINER_SN " + "  FROM T_PACK_SN_INFO f "
				+ "  WHERE f.PRO_SN=A.CONTAINER_SN " + "  AND A.DATA_AUTH=?) "
				+ "  AND A.DATA_AUTH=? ORDER BY A.PACK_LEVEL ASC,A.CONTAINER_SN ASC  ) T "
				+ "  WHERE limit 1 ";
		return daoSupport.queryForMap(sql, new Object[] { maxLevel, modelCode, dataAuth, modelCode, dataAuth,
				modelCode, dataAuth, dataAuth });
	}

	/**
	 * 获取总容量
	 * @param dataAuth 组织机构
	 * @param containerSn R
	 * @param packLevel 容器层级
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public PackContainerInfo getBoxSnCapacity(String dataAuth, String containerSn,
			String shipmentNo) {
		String sql = "SELECT CONTAINER_SN,CAPACITY,PACK_QTY,PACK_LEVEL,PARENT_SN "
				+ "FROM T_PACK_CONTAINER_INFO T where T.DATA_AUTH =:dataAuth ";
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("dataAuth", dataAuth);
		if(StringUtils.isNotBlank(containerSn)) {
			sql += " and T.CONTAINER_SN =:containerSn";
			map.put("containerSn", containerSn);
		}
		if(StringUtils.isNotBlank(shipmentNo)) {
			sql += " and T.SHIPMENT_NO =:shipmentNo";
			map.put("shipmentNo", shipmentNo);
		}
		return daoSupport.queryForBean(sql, map, PackContainerInfo.class);
	}

	public Map<String, Object> generateBoxSn(String type,String dataAuth,String boxSn,
			String minLevel,String maxLevel,String tacticsId,String docNo,String modelCode,String packlevel,String userId) {
		
		Map<String, Object> resMap = new HashMap<String, Object>();
		//1.新增容器
		switch (type) {
		case "1":
			resMap=addBoxSn(type, dataAuth, boxSn, minLevel, maxLevel, tacticsId, docNo, modelCode , userId);
			break;
		default:
			break;
		}
		
		return resMap;
	}
	
	
	/**
	 * 校验产品SN 产品料号 是否和当前料号一致
	 * @param dataAuth 组织机构
	 * @param itemSn 产品SN
	 * @param itemCode 产品料号
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public List<Map<String, Object>> getTacticsDetail(String dataAuth, String tacticsCode) {
		
		return getTacticsDetail(dataAuth, tacticsCode, "1");
	}
	
	/**
	 * 获取策略明细
	 * @param dataAuth 组织机构
	 * @param tacticsCode 策略编码
	 * @param type 
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public List<Map<String, Object>> getTacticsDetail(String dataAuth, String tacticsCode,String type) {
		String sql = "SELECT A.PACK_LEVEL,A.LEVEL_NAME,A.PACK_QTY,A.SN_CHECK_RULE,A.SN_GEN_RULE,A.PRINT_LABEL,A.LABEL_ID,"
				+ "A.PRINT_LIST,A.LIST_ID,A.ONLINE_PRINT FROM T_PACK_TACTICS_DETAIL A "
				+ "LEFT JOIN T_PACK_TACTICS_INFO B ON B.ID = A.TACTICS_ID WHERE B.TACTICS_CODE = ? AND A.DATA_AUTH = ?";
		if (type.equals("1")) {
			sql+="  ORDER BY A.PACK_LEVEL DESC  ";
		}else {
			sql+="  ORDER BY A.PACK_LEVEL ASC  ";
		}
		return daoSupport.queryForMapList(sql, new Object[] { tacticsCode, dataAuth });
	}
	/**
	 * 校验产品SN 产品料号 是否和当前料号一致
	 * @param dataAuth 组织机构
	 * @param itemSn 产品SN
	 * @param itemCode 产品料号
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public Map<String, Object> getSnConfigure(String dataAuth, String isDeffault, String configureType) {
		String sql = "SELECT T.ID FROM T_CO_BARCODE_CONFIG T WHERE T.CONFIGURE_TYPE = ? AND T.DATA_AUTH = ? limit 1";
		if(StringUtils.isNotBlank(isDeffault)) {
			sql += " and T.default_flag = '"+isDeffault+"'";
		}
		return daoSupport.queryForMap(sql, new Object[] { configureType, dataAuth });
	}
	/**
	 * 判断容器/父级容器 是否关结
	 * @param dataAuth 组织机构
	 * @param containerSn 容器SN
	 * @param flag 关结标识
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public int checkContainerFlag(String dataAuth, String containerSn, String flag) {
		return checkContainerFlag(dataAuth, containerSn, flag,"2");
	}
	
	/**
	 * 判断容器/父级容器 是否关结
	 * @param dataAuth 组织机构
	 * @param containerSn 容器SN
	 * @param flag 关结标识
	 * @param filter 过滤当前容器sn
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
	 */
	public int checkContainerFlag(String dataAuth, String containerSn, String flag,String filter) {
				String sql = "select 1 from (with recursive cte as(select t.data_auth,t.CONTAINER_SN,t.PACK_LEVEL,t.CONTAINER_FLAG,"
						+ "t.PARENT_SN from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = ? union all "
						+ "select y.data_auth,y.CONTAINER_SN,y.PACK_LEVEL,y.CONTAINER_FLAG,y.PARENT_SN from "
						+ "T_PACK_CONTAINER_INFO y join cte c on c.PARENT_SN = y.CONTAINER_SN)select * from cte) s "
						+ "where s.data_auth = ? and t.CONTAINER_FLAG = ?";
				if (StringUtils.isNotBlank(filter)&& filter.equals("2")) {
					sql+=" and t.CONTAINER_SN<> ? ";
				}
				if (StringUtils.isNotBlank(filter)&& filter.equals("2")) {
					return daoSupport.queryForInt(sql, new Object[] { containerSn,dataAuth, flag, containerSn });
				}		
		return daoSupport.queryForInt(sql, new Object[] { containerSn,dataAuth, flag});
	}
	
	
	/**
	 * 修改目标容器数量+1
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public void updatePackQty(String dataAuth, String boxSn) {
		String sql = " UPDATE T_PACK_CONTAINER_INFO A SET A.PACK_QTY = A.PACK_QTY + 1 WHERE A.CONTAINER_SN = ? AND A.DATA_AUTH = ?";
		daoSupport.executeSQL(sql, new Object[] { boxSn, dataAuth });
	}
	
	/**
	 * 判断容器/父级容器 是否关结
	 * @param dataAuth 组织机构
	 * @param containerSn 容器SN
	 * @param flag 关结标识
	 * @return
	 */
	public int checkBoxSnFlag(String dataAuth, String containerSn, String flag) {
		String sql = "SELECT 1 FROM (select * from (with recursive cte as(select t.data_auth,t.CAPACITY,t.PACK_QTY,"
				+ "t.CONTAINER_FLAG,t.PARENT_SN from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = ? union all select "
				+ "y.data_auth,y.CAPACITY,y.PACK_QTY,y.CONTAINER_FLAG,y.PARENT_SN from T_PACK_CONTAINER_INFO y join cte c "
				+ "on c.PARENT_SN = y.CONTAINER_SN)select * from cte) s where s.DATA_AUTH = ?) T WHERE "
				+ "T.CAPACITY >= T.PACK_QTY AND T.CONTAINER_FLAG =? limit 1";
		return daoSupport.queryForInt(sql, new Object[] { containerSn,dataAuth, flag });
	}
	
	/**
	 * 关结容器
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public void updateContainerFlag(String dataAuth, String boxSn, String containerFlag) {
		String sql = "UPDATE T_PACK_CONTAINER_INFO A SET A.CONTAINER_FLAG =? WHERE A.CONTAINER_SN = ? "
				+ "AND A.DATA_AUTH = ?";
		daoSupport.executeSQL(sql, new Object[] { containerFlag, boxSn, dataAuth });
	}
	
	/**
	 * 获取策略明细
	 * @param dataAuth 组织机构
	 * @param tacticsCode 策略编码
	 * @param type 
	 * @return
	 */
	public List<Map<String, Object>>  getTacticsDetailByLevel(String dataAuth, String tacticsCode,String packlevel) {
		String sql = "SELECT A.PACK_LEVEL,A.LEVEL_NAME,A.PACK_QTY,A.SN_CHECK_RULE,A.SN_GEN_RULE,A.PRINT_LABEL,A.LABEL_ID,"
				+ "A.PRINT_LIST,A.LIST_ID,A.ONLINE_PRINT FROM T_PACK_TACTICS_DETAIL A "
				+ "LEFT JOIN T_PACK_TACTICS_INFO B ON B.ID = A.TACTICS_ID "
				+ "WHERE B.TACTICS_CODE = ? AND A.DATA_AUTH = ? AND A.PACK_LEVEL = ?";
		return daoSupport.queryForMapList(sql, new Object[] { tacticsCode, dataAuth,packlevel });
	}
	
	
	public Map<String, Object> addBoxSn(String type,String dataAuth,String boxSn,
			String minLevel,String maxLevel,String tacticsId,String docNo,String modelCode,String userId){
		Map<String, Object> resMap = new HashMap<String, Object>();
		
		String resMsg="OK";
		String newRuleFlag ="1";
		String newRuleId ="";
		boolean isFlag=true;
		String parentSn =null;
		String ruleSn = "";
		//获取参数配置，校验是否启用新条码	
		/*List<Map> paraList =bussParameter.getParameterInfo("PACK003", dataAuth);
		if (null!=paraList && !paraList.isEmpty()) {
			newRuleFlag=StringUtils.toString(paraList.get(0).get("VR_VALUE"));
		}*/
		//启用，则获取默认得包装规则
		if (newRuleFlag.equals("1")) {
			Map<String, Object> configureMap = getSnConfigure(dataAuth, "Y", "3");
			if (null!=configureMap && !configureMap.isEmpty()) {
				newRuleId = configureMap.get("ID").toString();
			}
		}
		//获取策略明细
		List<Map<String, Object>> detailList = getTacticsDetail(dataAuth, tacticsId); 
		int detailSize =detailList.size();
		//判定目标容器的父级容器（所有父级）是否存在已关结容器，若存在，则不允许新增 
		if (StringUtils.isNotBlank(boxSn)) {
			int count = checkContainerFlag(dataAuth, boxSn, "1");
			if (count>0) {
				resMsg = "NG:容器/父级容器中存在已关结记录";
				resMap.put("resMsg", resMsg);
				return resMap;
			}
			//判断容器是否为最小包装容器（若为最小包装则返回错误）
			PackContainerInfo packContainerInfo = getBoxSnCapacity(dataAuth, boxSn,null);
			String boxLevel = packContainerInfo.getPackLevel() + "";
			if (boxLevel.equals(minLevel)) {
				resMsg= "NG:目标容器为最小包装容器";
				resMap.put("resMsg", resMsg);
				return resMap;
			}else if (packContainerInfo.getCapacity().intValue()  <= packContainerInfo.getPackQty().intValue()) {
				resMsg= "NG:目标容器已满";
				resMap.put("resMsg", resMsg);
				return resMap;
			}
			//获取层级
			String level = getLevel(dataAuth, tacticsId, boxLevel, "2");
			parentSn = boxSn;
            boolean ignoreLevel =false;
            //循环策略明细生成容器sN
            for (int i = 0; i <detailSize; i++) {
            	//当策略都为自动生成条码时，若有勾选容器 V_INDEX <= 总层级-勾选最大层级index+1
            	/*if (StringUtils.isNotBlank(maxLevel) && 
						(i<= detailSize - StringUtils.toInteger(maxLevel) || 
						 i > detailSize - StringUtils.toInteger(minLevel) + 1)) {
					continue;
				}*/
            	
            	if (detailList.get(i).get("PACK_LEVEL").equals(level) || ignoreLevel) {
            		resMap= saveBoxSn(dataAuth,newRuleFlag,newRuleId,detailList.get(i).get("PACK_LEVEL").toString(),
            				ruleSn,parentSn,detailList.get(i).get("SN_GEN_RULE").toString(),docNo,modelCode,
            				detailList.get(i).get("LEVEL_NAME").toString(),
            				Integer.parseInt(detailList.get(i).get("PACK_QTY").toString()),
            				detailSize,(i+1),userId);
            		if (!resMap.get("isFlag").toString().equals("OK")) {
            			isFlag=false;
            			
						break;
					}else {
						parentSn = resMap.get("parentSn").toString();
						ruleSn = resMap.get("ruleSn").toString();
						ignoreLevel = Boolean.valueOf(resMap.get("ignoreLevel").toString());
					}
            	}
			}
            if (resMap.get("isFlag").toString().equals("OK")) {
            	updatePackQty(dataAuth, boxSn);
                //若容器已满自动关结------打印未处理
                count = checkBoxSnFlag(dataAuth, boxSn, "0");
                if (count==0) {
    				updateContainerFlag(dataAuth, boxSn, "1");
    			}
			}
		}else {
			detailSize= Integer.parseInt(maxLevel)- Integer.parseInt(minLevel) + 1;
			int count=0;
			//循环策略明细生成容器sN
			for (int i = detailSize; i >0; i--) {
				/*if (StringUtils.isNotBlank(maxLevel) && 
						(i<= detailSize - StringUtils.toInteger(maxLevel) || 
						 i > detailSize - StringUtils.toInteger(minLevel) + 1)) {
					continue;
				}*/
				if(i==1) {
					count=1;
				}
				List<Map<String, Object>> levelList = getTacticsDetailByLevel(dataAuth, tacticsId, i + "");
				resMap = saveBoxSn(dataAuth,newRuleFlag,newRuleId,levelList.get(0).get("PACK_LEVEL").toString(),
        				ruleSn,parentSn,levelList.get(0).get("SN_GEN_RULE").toString(),docNo,modelCode,
        				levelList.get(0).get("LEVEL_NAME").toString(),
        				Integer.parseInt(levelList.get(0).get("PACK_QTY").toString()),
        				count,i,userId);
				if (!resMap.get("isFlag").toString().equals("OK")) {
					break;
				}else {
					parentSn = resMap.get("parentSn").toString();
					ruleSn = resMap.get("ruleSn").toString();
				}
			}
		}
		
		return resMap;
		
	}
	
	
	
	/*	保存容器SN
     * @param dataAuth 组织机构
     * @param newRuleFlag 条码规则标识
     * @param newRuleId 条码规则id
     * @param packLevel 包装层级
     * @param ruleSn 容器SN
     * @param parentSn 父级容器SN
     * @param snGenRule 包装策略得条码规则id
     * @param docNo 单号
     * @param modelCode 产品料号
     * @param levelName 层级名称
     * @param capacity 包装容量
     * @param listSize 包装策略集合长度
     * @param currentCount 当前循环导得层级
     * @return
     */
	public Map<String, Object> saveBoxSn(String dataAuth,String newRuleFlag,String newRuleId,String packLevel,
			String ruleSn,String parentSn,String snGenRule,String docNo,String modelCode,
			String levelName,Integer capacity,Integer listSize,Integer currentCount,String userId){
		GetSnService getSnService = new GetSnService();
		Map<String, Object> resMap = new HashMap<String, Object>();
		try {
			Map<String, Object> map = new HashMap<String, Object>();
			if (newRuleFlag.equals("0")) {
				SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss");
				//获取容器SN
				ruleSn=packLevel+"-"+ df.format(new Date());
				//校验容器sn是否已存在
				PackContainerInfo packContainerInfo = getBoxSnCapacity(dataAuth,ruleSn,null);
				if (packContainerInfo != null 
						&& StringUtils.isNotBlank(packContainerInfo.getContainerSn())) {
					resMap.put("isFlag", "NG");
					resMap.put("resMsg", "NG:容器SN已存在");
					resMap.put("ignoreLevel",false);
					return resMap;
				}
			}else {
				//包装策略是否配置了包装规则
				if(StringUtils.isNotBlank(snGenRule)){
					//获取容器SN
					map = getSnService.getSnByConfigureId(snGenRule, 
									"M_PARAM:"+packLevel, "1", 
									userId, dataAuth);
					if(!Boolean.valueOf(map.get("res").toString())) {
						resMap.put("isFlag", "NG");
						resMap.put("resMsg", map.get("res"));
						resMap.put("ignoreLevel",false);
						return resMap;
					}
					List tempList = (List) map.get("list");
					ruleSn = String.join(",", tempList);
				}else {
					if (StringUtils.isBlank(newRuleId)) {
						resMap.put("isFlag", "NG");
						resMap.put("resMsg", "NG:条码规则没配置");
						return resMap;
					}else {
						//获取容器SN
						map = getSnService.getSnByConfigureId(newRuleId, 
										"M_PARAM:"+packLevel, "1", 
										userId, dataAuth);
						if(!map.get("res").toString().equals("OK")) {
							resMap.put("isFlag", "NG");
							resMap.put("resMsg", map.get("res"));
							resMap.put("ignoreLevel",false);
							return resMap;
						}
						List tempList = (List) map.get("list");
						ruleSn = String.join(",", tempList);
					}
				}
			}
			//添加容器信息
			PackContainerInfo containerInfo = new PackContainerInfo();
			containerInfo.setDataAuth(dataAuth);
			containerInfo.setId(IdKit.fastSimpleUUID());
			containerInfo.setCreateTime(new Date());
			containerInfo.setCreateUser(userId);
			containerInfo.setDeptId(dataAuth);
			//containerInfo.setDocNo(docNo);
			containerInfo.setContainerSn(ruleSn);
			containerInfo.setParentSn(parentSn);
			containerInfo.setLevelName(levelName);
			containerInfo.setPackLevel(packLevel);
			containerInfo.setCapacity(new BigDecimal(capacity));
			containerInfo.setContainerFlag("0");
			if (currentCount == listSize) {
				containerInfo.setPackQty(new BigDecimal(0));
			}else {
				containerInfo.setPackQty(new BigDecimal(1));
			}
			daoSupport.insert(containerInfo);
			parentSn = ruleSn;
			resMap.put("isFlag", "OK");
			resMap.put("ignoreLevel",true);
			resMap.put("parentSn",parentSn);
			resMap.put("ruleSn",ruleSn);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			resMap.put("isFlag", "false");
			return resMap;
		}
		return resMap;
	}
	

	/**
	 * 	获取层级
     * @param detailList 策略明细集合
     * @param packLevel 容器层级
     * @param type 类型
     * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-20 yuqian 创建方法
     */
	public String getLevel(String dataAuth, String tacticsId,String packLevel,String type) {
		String level="";
		List<Map<String, Object>> detailList = getTacticsDetail(dataAuth, tacticsId,"2"); 
		for (int i = 0; i < detailList.size(); i++) {
			if (detailList.get(i).get("PACK_LEVEL").equals(packLevel)) {
				if (type.equals("1")) {
					level= detailList.get(i+1).get("PACK_LEVEL").toString();
					break;
				}else if(type.equals("2")){
					level= detailList.get(i-1).get("PACK_LEVEL").toString();
					break;
				}else {
					level= detailList.get(i).get("PACK_LEVEL").toString();
					break;
				}
			}
		}
		return level;
	}
	
	/**
	 * 获取容器下的产品SN 通过 容器SN
	 * @param dataAuth 组织机构
	 * @param tacticsvCode 策略编码
	 * @return
	 */
	public Map<String, Object> getProSnByContainerSn(String dataAuth, String boxSn) {
		String sql = "SELECT PRO_SN FROM T_PACK_SN_INFO T WHERE T.CONTAINER_SN=? AND T.DATA_AUTH=? limit 1";
		return daoSupport.queryForMap(sql, new Object[] { boxSn, dataAuth });
	}

	/**
	 * 比较产品SN 制令单，机种 是否一致
	 * @param dataAuth 组织机构
	 * @param boxProSn 容器下的SN
	 * @param proSn 输入的SN
	 * @return
	 */
	public int checkProSn(String dataAuth, String boxProSn, String proSn) {
		String sql = "SELECT count(1) FROM T_WIP_TRACKING T WHERE T.PRO_SN = ? AND (T.MO_NUMBER,T.MODEL_CODE) "
				+ "IN (SELECT MO_NUMBER,MODEL_CODE FROM T_WIP_TRACKING WHERE PRO_SN = ? AND DATA_AUTH = ?)AND DATA_AUTH = ?";
		return daoSupport.queryForInt(sql, new Object[] { proSn, boxProSn, dataAuth, dataAuth });
	}

	/**
	 * 比较产品SN 制令单，机种,工序 是否一致
	 * @param dataAuth 组织机构
	 * @param boxProSn 容器下的SN
	 * @param proSn 输入的SN
	 * @return
	 */
	public int checkGroupCode(String dataAuth, String boxProSn, String proSn) {
		String sql = "SELECT count(1) FROM T_WIP_TRACKING T WHERE T.PRO_SN = ? AND (T.MO_NUMBER,T.MODEL_CODE,T.GROUP_CODE) "
				+ "IN (SELECT MO_NUMBER,MODEL_CODE,GROUP_CODE FROM T_WIP_TRACKING WHERE PRO_SN = ? AND DATA_AUTH = ?) "
				+ "AND DATA_AUTH = ?";
		return daoSupport.queryForInt(sql, new Object[] { proSn, boxProSn, dataAuth, dataAuth });
	}

	/**
	 * @Description: 若制令单有启用顺序包装，则判定该SN之前的SN是否已包装完成，若没有，则输出没完成包装的SN进行占位；
	 * @param dataAuth         组织机构
	 * @param snNum            箱SN
	 * @param currentMo        制令单
	 * @param itemCode         散件料号
	 * @param snNum            sn数量
	 * @param actualWeight     实际重量
	 * @param currentContainer 层级
	 * @param stationID        工作中心id
	 * @param stationSN        工作中心SN
	 * @param fqcNo            FQC检验单
	 * @param takePlaceStart   占位SN
	 * @param takePlaceEnd     占位SN
	 * @param isProductPack    是否为占位SN
	 * @param checkIndex
	 * @param packtype         打包类型
	 * @return
	 */
	public List<Object> checkScanSn(String dataAuth, String sn, String currentMo, String itemCode, int snNum,
			String actualWeight, String currentContainer, String stationID, String stationSN, String packtype,
			String fqcNo, String takePlaceStart, String takePlaceEnd, Boolean isProductPack, 
			List<Object> checkIndex,String loginName,UserDetail userDetails)  throws Exception{
		long startTime = System.currentTimeMillis();
		String maxLevel = "";// 勾选最小层级index+1
		String minLevel = "";// 勾选最大层级index+1
		for (int i = 0; i < checkIndex.size(); i++) {
			if (i == 0) {
				minLevel = String.valueOf(checkIndex.get(i));
			}
			if (i == checkIndex.size() - 1) {
				maxLevel = String.valueOf(checkIndex.get(i));
			}
		}
		 
		//存储过程名称
		String dataSource = "P_PACKING_CHECK_SN";
		List<Object> relist = new ArrayList<Object>();

		
		//参数		
	   	Map<String, Object> inArgIndexValueMap = new HashMap<>();
	    inArgIndexValueMap.put("M_DATA_AUTH", dataAuth);
	    inArgIndexValueMap.put("M_SN", sn);
	    inArgIndexValueMap.put("M_CURRENT_MO_NUMBER", currentMo);
		inArgIndexValueMap.put("M_ITEMCODE", itemCode == null ? null : itemCode);
	    inArgIndexValueMap.put("M_SN_NUM", snNum + "");
	    inArgIndexValueMap.put("M_PSI_ACTUAL_WEIGHT", actualWeight);
	    inArgIndexValueMap.put("M_PSI_CONTAINER_SN",currentContainer);
	    inArgIndexValueMap.put("M_EMP", loginName);
	    inArgIndexValueMap.put("M_WORK_STATIONID", stationID);
	    inArgIndexValueMap.put("M_WORK_STATIONSN", stationSN);
	    inArgIndexValueMap.put("M_PACKTYPE", packtype);
		inArgIndexValueMap.put("M_TAKEPLACE_START", takePlaceStart == null ? null : takePlaceStart);
		inArgIndexValueMap.put("M_TAKEPLACE_END", takePlaceEnd == null ? null : takePlaceEnd);
	    inArgIndexValueMap.put("M_ISPRODUCTPACK",isProductPack ? "Y" : "N");
	    inArgIndexValueMap.put("M_PACKMAXLEVEL",maxLevel);
	    inArgIndexValueMap.put("M_PACKMINLEVEL",minLevel);
	    inArgIndexValueMap.put("M_LANG", "zh_CN");
	    inArgIndexValueMap.put("M_FQC_DOC",fqcNo == null ? "" : fqcNo);

		log.info("P_PACKING_CHECK_SN::" + JsonKit.toJson(inArgIndexValueMap));
		try {
			//调用存储过程
			Map<String, Object>  outIndexTypeMap = daoSupport.executeProcedure(dataSource, inArgIndexValueMap);
			log.info("outIndexTypeMap::" + outIndexTypeMap.toString());
			relist.add(outIndexTypeMap.get("M_MO_NUMBER"));
			relist.add(outIndexTypeMap.get("M_TACTICS_ID"));
			relist.add(outIndexTypeMap.get("M_OUT_CONTANINER_SN"));
			relist.add(outIndexTypeMap.get("M_AUTO_PRINT"));
			relist.add(outIndexTypeMap.get("M_INSPECT_SN"));
			relist.add(outIndexTypeMap.get("M_SEND_NUM"));
			relist.add(outIndexTypeMap.get("M_SN_OUT_NUM"));
			relist.add(outIndexTypeMap.get("RES"));
			return relist;
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			log.info("Exception::" + e);
			throw new N2MachineException("创建容器sn异常，异常原因：" + e.getMessage());
		}
	}

	/**
	 *	校验是否多工序包装
	 * @param dataAuth 组织机构
	 * @param moNumber 制令单
	 * @param groupType 工序类型
	 * @return
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public int checkMultiProcess(String dataAuth, String moNumber, String groupType) {
		String sql = "SELECT count(1) FROM T_PM_MO_BASE T LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T1 ON T.TECH_ID = T1.TECH_ID "
				+ " and t.data_auth = T1.data_auth LEFT JOIN T_CO_GROUP T2 ON T1.GROUP_ID =T2.ID and T1.data_auth = T2.data_auth"
				+ " WHERE T.MO_NUMBER = ? AND T.DATA_AUTH = ? AND T2.GROUP_TYPE = ?";
		return daoSupport.queryForInt(sql, new Object[] {moNumber,dataAuth, groupType});
	}

	/**
	 * @Description: 获取容器目录
	 * 
	 * @param dataAuth 组织机构
	 * @param moNumber 制令单号
	 * @return
	 */
	public List<Map<String, Object>> getSubRootList(String dataAuth, String moNumber, String parentSn, String showClose,
			String isMixPack,String docNo) {
		String sql = "SELECT A.CONTAINER_SN AS ID, coalesce(A.PACK_QTY,0) || '/' || A.CAPACITY AS NAME,A.PARENT_SN AS PID,"
				+ " A.PACK_LEVEL AS TYPE,A.CONTAINER_FLAG AS FLAG,A.CAPACITY,A.PACK_QTY,A.PACK_LEVEL,T1.VALUE AS IS_STATUS "
				+ "FROM T_PACK_CONTAINER_INFO A LEFT JOIN SY_DICT_VAL T1 ON T1.CODE=A.CONTAINER_FLAG AND "
				+ "T1.DICT_CODE='CONTAINER_FLAG' WHERE 1 = 1";
		Map<String, Object> whereMap = new HashMap<String, Object>();
		if (StringUtils.isNotBlank(dataAuth)) {
			sql += " AND A.DATA_AUTH =:dataAuth ";
			whereMap.put("dataAuth", dataAuth);
		}
		if (StringUtils.isNotBlank(showClose) && !showClose.equals("1") && StringUtils.isNotBlank(isMixPack)
				&& isMixPack.equals("Y") && StringUtils.isBlank(docNo)) {
			sql += " AND ( (CONTAINER_FLAG='0' AND MO_NUMBER<>:moNumber)  OR MO_NUMBER =:moNumber )  ";
			whereMap.put("moNumber", moNumber);
		}

		if (StringUtils.isNotBlank(parentSn)) {
			sql += " AND A.PARENT_SN =:parentSn ";
			whereMap.put("parentSn", parentSn);
		}
		sql += " ORDER BY A.CONTAINER_SN DESC";

		return daoSupport.queryForMapList(sql, whereMap);
	}

	/**
	 * @Description: 拼装返回前端树形结构容器树的Map参数
	 * @param imgPath  图片路径
	 * @param map      入参map
	 * @param isParent 是否存在下级
	 * @param dataAuth 组织机构
	 * @return
	 */
	public Map<String, Object> getContainerTreeParamMap(Map<String, Object> map, String isParent,
			String dataAuth) {
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("upId", map.get("pid"));
		paramMap.put("flag", map.get("flag"));
		paramMap.put("AREA_TYPE", map.get("type"));
		paramMap.put("name", map.get("id") + "[" + map.get("name") + "]"+"-"+map.get("is_status"));
		paramMap.put("id", map.get("id"));
		paramMap.put("capacity", map.get("capacity"));
		paramMap.put("packQty", map.get("pack_qty"));
		paramMap.put("packLevel", map.get("pack_level"));
		//paramMap.put("icon", imgPath + "ico-left-.png");
		//paramMap.put("iconClose", imgPath + "1_close.png");
		//paramMap.put("iconOpen", imgPath + "1_open.png");
		paramMap.put("isParent", isParent);
		paramMap.put("dataAuth", dataAuth);
		return paramMap;
	}

	/**
	 * @Description: 获取容器根目录
	 * @param dataAuth 组织机构
	 * @param moNumber 制令单号
	 * @return
	 */
	public List<Map<String, Object>> getRootList(String dataAuth, String moNumber, String workSn, String boxSn, String isMixPack,
			String modelCode, String showClose,String docNo,String packType,String packLevel) {
		String sql = "SELECT A.CONTAINER_SN AS ID, coalesce(A.PACK_QTY,0) || '/' || A.CAPACITY AS NAME,A.PARENT_SN AS PID, "
				+ "A.CONTAINER_FLAG AS FLAG,A.CAPACITY,A.PACK_QTY,A.PACK_LEVEL,T1.VALUE AS IS_STATUS "
				+ "FROM T_PACK_CONTAINER_INFO A LEFT JOIN SY_DICT_VAL T1 ON T1.CODE=A.CONTAINER_FLAG AND "
				+ "T1.DICT_CODE='CONTAINER_FLAG' LEFT JOIN T_PM_MO_BASE T ON A.MO_NUMBER = T.MO_NUMBER AND "
				+ "A.DATA_AUTH =T.DATA_AUTH LEFT JOIN T_PM_PROJECT_BASE T2 ON T.PROJECT_ID=T2.ID "
				+ "LEFT JOIN T_CO_AREA T3 ON (T3.AREA_SN = A.WORK_STATIONSN AND A.REMOVE_WORK IS NULL) OR "
				+ "A.REMOVE_WORK = T3.AREA_SN AND A.DATA_AUTH =T3.DATA_AUTH" ;
		String sqlWhere=" WHERE 1 = 1 AND ( A.PARENT_SN = 'N/A' or A.PARENT_SN is null or A.PARENT_SN = '')  ";
	
		Map<String, Object> whereMap = new HashMap<String, Object>();
		if (StringUtils.isNotBlank(packLevel)) {
			sqlWhere +=" AND ( (A.PACK_LEVEL = '"+packLevel+"' AND A.REMOVE_LEVEL IS NULL ) OR A.REMOVE_LEVEL= '"+packLevel+"' )";
			//whereMap.put("packLevel", packLevel);
		}
		
		if (StringUtils.isNotBlank(dataAuth)) {
			sqlWhere += " AND A.DATA_AUTH =:dataAuth ";
			whereMap.put("dataAuth", dataAuth);
		}
		if (StringUtils.isNotBlank(moNumber) && (StringUtils.isBlank(isMixPack) || isMixPack.equals("N"))) {
			sqlWhere += " AND A.MO_NUMBER = :moNumber  ";
			whereMap.put("moNumber", moNumber);
		}
		
		if(packType.equals("4") && StringUtils.isNotBlank(modelCode)) {
			sqlWhere += " AND A.MODEL_CODE = :modelCode  ";
			whereMap.put("modelCode", modelCode);
		}else if (StringUtils.isNotBlank(modelCode) && (StringUtils.isNotBlank(isMixPack) && isMixPack.equals("Y"))) {
			sqlWhere += " AND A.MODEL_CODE = :modelCode  ";
			whereMap.put("modelCode", modelCode);
		}
		if (StringUtils.isNotBlank(showClose) && !showClose.equals("1") && StringUtils.isNotBlank(isMixPack)
				&& isMixPack.equals("Y") && StringUtils.isBlank(docNo) && !packType.equals("4")) {
			sqlWhere += " AND ( (A.CONTAINER_FLAG='0' AND A.MO_NUMBER<>:moNumber)  OR A.MO_NUMBER =:moNumber )  ";
			whereMap.put("moNumber", moNumber);
		}
		
		if (StringUtils.isNotBlank(workSn) && !packType.equals("2")) {
			sqlWhere += " AND A.WORK_STATIONSN =:workSn ";
			whereMap.put("workSn", workSn);
		}
		if(StringUtils.isNotBlank(isMixPack) && isMixPack.equals("Y") && !packType.equals("4") 
				&& !packType.equals("3")) {
			sqlWhere +="  AND EXISTS("
					+ " SELECT 1 "
					+ "  FROM T_PM_MO_BASE T4 "
					+ "  LEFT JOIN T_PM_PROJECT_BASE T5 "
					+ " ON T4.PROJECT_ID = T5.ID "
					+ " WHERE T4.MO_NUMBER = :moNumber "
					+ "  AND T4.DATA_AUTH = :dataAuth "
					+ " AND T.MODEL_CODE = T4.MODEL_CODE"
					+ "  AND T.MODEL_VER = T4.MODEL_VER "
					+ "  AND T.AREA_SN = T4.AREA_SN "
					+ "  AND T.DATA_AUTH = T4.DATA_AUTH"
					+ " AND coalesce(T5.CUST_CODE, '0') = coalesce(T2.CUST_CODE, '0') "
					+ "  )  ";
			if(packType.equals("2") && StringUtils.isNotBlank(workSn)) {
				sqlWhere+=" AND  T3.GROUP_CODE = ( "
						+ " SELECT GROUP_CODE FROM  T_CO_AREA WHERE AREA_SN=:workSn "
						+ " AND DATA_AUTH =  :dataAuth )  ";
				whereMap.put("workSn", workSn);
			}
			if (StringUtils.isNotBlank(packLevel)) {
				sqlWhere +=" AND ( (A.PACK_LEVEL = '"+packLevel+"' AND A.REMOVE_LEVEL IS NULL ) OR A.REMOVE_LEVEL= '"+packLevel+"' )";
				whereMap.put("packLevel", packLevel);
			}
		}else if(StringUtils.isNotBlank(isMixPack) && isMixPack.equals("Y") && !packType.equals("4") 
				&& packType.equals("3") ) {
			sqlWhere +="  AND EXISTS("
					+ " SELECT 1 "
					+ "  FROM T_PM_MO_BASE T4 "
					+ "  LEFT JOIN T_PM_PROJECT_BASE T5 "
					+ " ON T4.PROJECT_ID = T5.ID "
					+ "  WHERE T4.MO_NUMBER = :moNumber "
					+ "  AND T4.DATA_AUTH = :dataAuth "
					+ " AND T.MODEL_CODE = T4.MODEL_CODE"
					+ "  AND T.MODEL_VER = T4.MODEL_VER "
					+ "  AND T.DATA_AUTH = T4.DATA_AUTH"
					+ " AND coalesce(T5.CUST_CODE, '0') = coalesce(T2.CUST_CODE, '0') "
					+ "  )  ";
			
		}else if(packType.equals("2") && StringUtils.isNotBlank(workSn) && isMixPack.equals("N")) {
			sqlWhere += " AND A.WORK_STATIONSN =:workSn ";
			whereMap.put("workSn", workSn);
		}
		if (StringUtils.isNotBlank(boxSn)) {

			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				sqlWhere += " AND A.CONTAINER_SN IN (SELECT T.CONTAINER_SN FROM "
						+ "( with recursive cte as(select t.DATA_AUTH,t.CONTAINER_SN,t.PACK_LEVEL,t.CONTAINER_FLAG,t.PARENT_SN "
						+ "from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = :boxSn union all select y.DATA_AUTH,y.CONTAINER_SN,"
						+ "y.PACK_LEVEL,y.CONTAINER_FLAG,y.PARENT_SN from T_PACK_CONTAINER_INFO y join cte c on "
						+ "c.PARENT_SN = y.CONTAINER_SN)select * from cte ) " + " T WHERE t.DATA_AUTH = :dataAuth) ";
			} else {
				sqlWhere += " AND A.CONTAINER_SN IN (SELECT T.CONTAINER_SN FROM "
						+ "( SELECT T.CONTAINER_SN,T.PACK_LEVEL,T.CONTAINER_FLAG,T.PARENT_SN FROM T_PACK_CONTAINER_INFO T   "
						+ "  WHERE  DATA_AUTH = :dataAuth   START WITH CONTAINER_SN = :boxSn  CONNECT BY PRIOR  PARENT_SN = CONTAINER_SN ) T "
						+ "  ) ";
			}
			whereMap.put("boxSn", boxSn);
			whereMap.put("dataAuth", dataAuth);
		}

		sqlWhere += " ORDER BY A.CONTAINER_SN DESC ";
		whereMap.put("moNumber", moNumber);
		log.info("sql+sqlWhere::" + sql + sqlWhere);
		return daoSupport.queryForMapList(sql+sqlWhere, whereMap);
	}

	/**
	 * @Description: 获取制令单信息
	 * @param moNumber 制令单号
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<PmMoBase> getMoInfoMap(String dataAuth,String moNumber){
//		 String sql ="SELECT A.AREA_SN, A.PLAN_QTY, A.model_code_ID, B.ITEM_NAME T2ITEM_NAME FROM T_PM_MO_BASE A "
//		 		+ "LEFT JOIN T_CO_ITEM B ON A.model_code = B.ITEM_CODE WHERE 1 = 1 AND A.DATA_AUTH = ? AND A.MO_NUMBER = ?";
		String sql = " SELECT A.* FROM  T_PM_MO_BASE A WHERE A.DATA_AUTH = ? AND A.MO_NUMBER = ? ";
		 return daoSupport.queryForBeanList(sql, new Object[]{dataAuth,moNumber}, PmMoBase.class);
	}

	// 查询参数配置
	public List<Map<String, Object>> getParameterInfo(String vrClass, String dataAuth) {
		String sql = "SELECT VR_CLASS,DEL_FLAG,PRG_NAME,VR_DESC,VR_FUNC,VR_ITEM,"
				+ "VR_TYPE,VR_VALUE FROM T_SYS_PARAMETER_INI WHERE VR_CLASS=? and data_auth=? ";
		List<Map<String, Object>> caIdLists = daoSupport.queryForMapList(sql, new Object[] { vrClass, dataAuth });
		return caIdLists;
	}

	/**
	 * @Description: 校验输入的是容器sn还是产品sn
	 * @param proSn 
	 * @param dataAuth
	 * @return 不为0则是容器SN
	 */
	public int checkContainerSnOrProSn(String proSn,String dataAuth) {
		String sql = "select count(1) from t_pack_container_info where container_sn = ? and data_auth = ?";
		return daoSupport.queryForInt(sql, new Object[] {proSn,dataAuth});
	}
	/**
	 * @Description:根据proSn获取容器信息
	 * @param proSn
	 * @param dataAuth
	 * @return
	 */
	public List<PackSnInfo> getContainerSnByProSn(List<String> proSn,String dataAuth) {
		String sql = "select CONTAINER_SN from T_PACK_SN_INFO where PRO_SN in (:proSn) and DATA_AUTH = :dataAuth "
				+ "group by CONTAINER_SN";
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("proSn", proSn);
		paramMap.put("dataAuth", dataAuth);
		return daoSupport.queryForBeanList(sql, paramMap, PackSnInfo.class);
	}

	/**
	 * @Description: 若制令单有启用顺序包装，则判定该SN之前的SN是否已包装完成，若没有，则输出没完成包装的SN进行占位；
	 * @param dataAuth         组织机构
	 * @param mTargetBox       目标容器
	 * @param mTargetMovetoBox 被移入容器
	 * @param mFlag            操作类型（1:新增 2：解除 3：移入 4：移出 ）<非空>
	 * @param mPtiSn           策略编码
	 * @param mMoNumber        制令单号
	 * @param mPciModelCode    机种/散件料号
	 * @param mWorkStationId   工作中心
	 * @param mWorkStationSn   工作中心SN
	 * @param mPackType        -打包类型
	 * @param mNum             SN数量
	 * @param mIsProductPack   是否产品包装
	 * @param mPackMaxLevel    勾选最大层级index+1
	 * @param mPackMinLevel    勾选最小层级index+1
	 * @return
	 */
	public List<Object> handleSnInfo(String dataAuth, String mTargetBox, String mTargetMovetoBox, String mFlag,
			String mPtiSn, String mMoNumber, String mPciModelCode, String mWorkStationId, String mWorkStationSn,
			String mPackType, String mNum, String mIsProductPack, String mPackMaxLevel, 
			String mPackMinLevel,String loginName,UserDetail userDetails) throws Exception {
		log.info("林茄玲222222222222222222222222222" ); 
		long startTime = System.currentTimeMillis();
		// 输出的参数
		int[] outMap = new int[] {Types.VARCHAR,Types.VARCHAR};
		//输入参数
		Object[] paramArray = new Object[] { dataAuth, mTargetBox, mTargetMovetoBox,mFlag,mPtiSn,mMoNumber,mPciModelCode,mWorkStationId,
				mWorkStationSn,mPackType,mNum,mIsProductPack,mPackMaxLevel,mPackMinLevel,loginName, "zh_CN"};
		//存储过程名称
		String dataSource = "P_PACKING_OPERA_BOX";
		List<Object> relist = new ArrayList<Object>();
		Object[] executeProcedure = null;
		try {
			log.info("handleSnInfoIn::" + JsonKit.toJson(paramArray));
			//调用存储过程
			executeProcedure = daoSupport.executeProcedure(dataSource, paramArray, outMap);
			relist.add(executeProcedure[0]);
			relist.add(executeProcedure[1]);
			log.info("handleSnInfoOut::" + JsonKit.toJson(relist));
			return relist;
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			throw new N2MachineException("创建容器sn异常，异常原因：" + e.getMessage());
		}finally {
			long endTime = System.currentTimeMillis();
			String validResult = "NG";
			if(relist != null && relist.get(1) != null) {
				validResult = DataUtils.validOrderResultString(relist.get(1).toString());
			}
//			WipOperationLogOperation logOperation = new WipOperationLogOperation();
//			BigDecimal runTime = BigDecimal.valueOf(endTime - startTime);
//			WipOperationLog wipOperationLog = logOperation.initWipOperationLog(userDetails, dataAuth, null,
//					JsonKit.toJson(paramArray), dataSource, new BigDecimal(1), mTargetBox, validResult,
//					JsonKit.toJson(executeProcedure), mWorkStationId, mWorkStationSn, runTime, 
//					ProductWorkTypeEnum.SN_CHECK);
//			logOperation.recodeWipOperationLog(wipOperationLog);
		}
	}

	/**
	 *	通过产品sn获取容器
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public Map<String, Object> getBoxSnByPackSn(String dataAuth, String packSn) {
		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			sql = "SELECT CONTAINER_SN FROM T_PACK_SN_INFO WHERE PRO_SN=? AND DATA_AUTH=? LIMIT 1 ";
		}else {
			sql = "SELECT CONTAINER_SN FROM T_PACK_SN_INFO WHERE PRO_SN=? AND DATA_AUTH=? AND ROWNUM = 1 ";
		}
		return daoSupport.queryForMap(sql, new Object[] { packSn, dataAuth});
	}

	/**
	 * @Description: 移出产品SN
	 * @param dataAuth 组织机构
	 * @param proSn 产品SN
	 * @return
	 */
	public int deleteProSnByProSn(String dataAuth, String proSn) {
		String sql = "DELETE FROM T_PACK_SN_INFO A WHERE A.PRO_SN = ? AND A.DATA_AUTH = ? ";
		return daoSupport.executeSQL(sql, new Object[] { proSn, dataAuth });
	}

	/**
	 * @Description: 修改容器数量
	 * @param dataAuth 组织机构
	 * @param boxSn 产品SN
	 * @return
	 */
	public int updateBoxQtyByBoxSn(String dataAuth, String boxSn,String boxQty) {
		String sql = "UPDATE T_PACK_CONTAINER_INFO A SET A.PACK_QTY = A.PACK_QTY - ? WHERE A.CONTAINER_SN = ? AND A.DATA_AUTH = ?";
		return daoSupport.executeSQL(sql, new Object[] { boxQty,boxSn, dataAuth });
	}

	/**
	 * @Description: 关结容器
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public void updateConFlag(String dataAuth, String boxSn, String containerFlag) {
		String sql = "UPDATE T_PACK_CONTAINER_INFO SET CONTAINER_FLAG = ? WHERE CONTAINER_SN IN (select A.CONTAINER_SN "
				+ "FROM (with recursive cte as(select t.DATA_AUTH,t.CONTAINER_SN,t.PARENT_SN from T_PACK_CONTAINER_INFO t "
				+ "where t.CONTAINER_SN = ? union all select y.DATA_AUTH,y.CONTAINER_SN,y.PARENT_SN "
				+ "from T_PACK_CONTAINER_INFO y join cte c on c.PARENT_SN = y.CONTAINER_SN)select * from cte) A "
				+ "WHERE A.DATA_AUTH=? ) AND DATA_AUTH = ?";
		daoSupport.executeSQL(sql, new Object[] { containerFlag,boxSn, dataAuth, dataAuth });
	}

	/**
	 * @Description: 将容器SN移出
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public void updateParentSn(String dataAuth, String boxSn,String targetBoxSn) {
		String sql = "UPDATE T_PACK_CONTAINER_INFO A SET A.PARENT_SN = ? WHERE A.CONTAINER_SN = ? AND A.DATA_AUTH = ?";
		daoSupport.executeSQL(sql, new Object[] { targetBoxSn,boxSn, dataAuth });
	}
	
	/**
	 * @Description: 获取当前容器SN信息
	 * @param dataAuth    组织机构
	 * @param moNumber    制令单
	 * @param containerSn 容器SN
	 * @return Map
	 */
	public PackContainerInfo getContainerSnInfo(String dataAuth, String moNumber, String containerSn) {
		String sql = "";
		if(EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			  sql = "SELECT T.PACK_QTY,T.CONTAINER_SN,T.capacity,T.container_flag,"
					//+ "T1.VALUE AS IS_STATUS,"
					+ "T.parent_sn,T.pack_level FROM T_PACK_CONTAINER_INFO T "
					//+ " LEFT JOIN SY_DICT_VAL T1 ON T1.CODE=T.CONTAINER_FLAG AND T1.DICT_CODE='CONTAINER_FLAG' "
					+ "WHERE T.DATA_AUTH =? AND T.CONTAINER_SN =? LIMIT 1 ";
		}else {
			  sql = "SELECT T.PACK_QTY,T.CONTAINER_SN,T.capacity,T.container_flag,"
					//+ "T1.VALUE AS IS_STATUS,"
					+ "T.parent_sn,T.pack_level FROM T_PACK_CONTAINER_INFO T "
					//+ " LEFT JOIN SY_DICT_VAL T1 ON T1.CODE=T.CONTAINER_FLAG AND T1.DICT_CODE='CONTAINER_FLAG' "
					+ "WHERE T.DATA_AUTH =? AND T.CONTAINER_SN =? and rownum = 1";
		}
		
		return daoSupport.queryForBean(sql, new Object[] { dataAuth, containerSn }, PackContainerInfo.class);
	}
	
	/**
	 * @Description:获取最大包装层级
	 * @param dataAuth 组织机构
	 * @param tacticsvCode 策略编码
	 * @return
	 */
	public List<Map<String, Object>> getMaxPackLevel(String dataAuth, String tacticsvCode) {
		String sql = "SELECT PACK_LEVEL FROM T_PACK_TACTICS_DETAIL T LEFT JOIN T_PACK_TACTICS_INFO T1 ON "
				+ "T.TACTICS_ID = T1.ID WHERE T1.TACTICS_CODE=? AND T.DATA_AUTH=? ORDER BY PACK_LEVEL";
		return daoSupport.queryForMapList(sql, new Object[] { tacticsvCode, dataAuth });
	}
	
	/**
	 * @Description:根据包装箱号获取未发货的产品料号及产品数量
	 * @param containerSn
	 * @param dataAuth
	 * @return
	 */
	public List<PackSnInfo> getPackSnInfoList(String containerSn,String dataAuth){
		String sql = "SELECT MODEL_CODE_ID,SUM(PRO_QTY) PRO_QTY FROM T_PACK_SN_INFO "
				+ "WHERE CONTAINER_SN IN ("+containerSn+") AND DATA_AUTH = ? AND MODEL_CODE_ID IS NOT NULL "
//				+ "AND MODEL_CODE_ID != '' GROUP BY MODEL_CODE_ID";
				+ "GROUP BY MODEL_CODE_ID";
				
		return daoSupport.queryForBeanList(sql, new Object[] {dataAuth}, PackSnInfo.class);
	}
	/**
	 * @Description: 获取产品SN集合
	 * @param dataAuth    组织机构
	 * @param moNumber    制令单
	 * @param containerSn 容器SN
	 * @return List
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<PackSnInfoVo> getPackSnInfo(String dataAuth, String moNumber, String containerSn,
			String proSn) {
		return getPackSnInfo(dataAuth, moNumber, containerSn, proSn, "", "", "");
	}
	
	/**
	 * @Description: 获取产品SN集合
	 * @param dataAuth    组织机构
	 * @param moNumber    制令单
	 * @param containerSn 容器SN
	 * @param isMixPack 混单标识
	 * @param workStationSn 工作中心
	 * @param packType 包装类型
	 * @return List
     * @Author: yuqian
     * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<PackSnInfoVo> getPackSnInfo(String dataAuth, String moNumber, String containerSn,
			String proSn,String isMixPack,String workStationSn,String packType) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT A.ID,A.MO_NUMBER,A.PRO_SN,A.CONTAINER_SN,A.PRO_QTY,B.AREA_NAME , B.AREA_SN, A.AREA_ID "
				+ "FROM T_PACK_SN_INFO A LEFT JOIN T_CO_AREA B ON B.ID = A.AREA_ID and "
				+ "B.DATA_AUTH = A.DATA_AUTH LEFT JOIN T_PACK_CONTAINER_INFO C ON C.CONTAINER_SN = A.CONTAINER_SN "
				+ "AND A.DATA_AUTH = C.DATA_AUTH WHERE 1=1";
		if (StringUtils.isNotBlank(dataAuth)) {
			sql += " AND A.DATA_AUTH =:dataAuth ";
			map.put("dataAuth", dataAuth);
		}
		
		 if (StringUtils.isNotBlank(moNumber) && StringUtils.isBlank(containerSn)
				 && (StringUtils.isBlank(isMixPack) || isMixPack.equals("N"))) { 
			 sql+=" AND A.MO_NUMBER =:moNumber ";
			 map.put("moNumber", moNumber); 
		 }
		
		if (StringUtils.isNotBlank(containerSn)) {
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				sql += " AND A.CONTAINER_SN in (WITH RECURSIVE cte as(select t.CONTAINER_SN,t.PARENT_SN from "
						+ "T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = :containerSn and t.data_auth = :dataAuth "
						+ "union all select y.CONTAINER_SN,y.PARENT_SN from T_PACK_CONTAINER_INFO y join cte c on "
						+ "c.CONTAINER_SN = y.PARENT_SN)select CONTAINER_SN from cte) ";
			} else {
				sql += " AND A.CONTAINER_SN IN ( SELECT T.CONTAINER_SN FROM T_PACK_CONTAINER_INFO T  WHERE  T.DATA_AUTH = :dataAuth "
						+ " START WITH  T.CONTAINER_SN = :containerSn  CONNECT BY PRIOR  T.CONTAINER_SN = T.PARENT_SN  ) ";
			}
			map.put("containerSn", containerSn);
		}
		
		if ( StringUtils.isNotBlank(packType) && packType.equals("1") && StringUtils.isNotBlank(moNumber)) {
			int count = checkMultiProcess(dataAuth, moNumber, "4");
	    	 // >1 代表是多工序包装
	    	 if(count>1) {
	    		 if(StringUtils.isNotBlank(isMixPack) && isMixPack.equals("Y")) {
	    			 sql+=" AND EXISTS ( "
	 	    		 		+ " SELECT 1 "
	 	    		 		+ " FROM T_CO_AREA A "
	 	    		 		+ " WHERE B.GROUP_CODE = A.GROUP_CODE "
	 	    		 		+ " AND A.WORK_STATIONSN =:workStationSn)  ";
	 				 map.put("workStationSn", workStationSn); 
	    		 }
	    	 }
	    	 if(StringUtils.isNotBlank(workStationSn)  && StringUtils.isBlank(containerSn) && !isMixPack.equals("Y") ) {
				if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
//	    		 sql+=" AND A.CONTAINER_SN in (with recursive cte as(select t.CONTAINER_SN,t.PARENT_SN from "
//	    		 		+ "T_PACK_CONTAINER_INFO t where t.MO_NUMBER = :moNumber and t.data_auth = :dataAuth "
//	    		 		+ "and WORK_STATIONSN = :workStationSn union all select y.CONTAINER_SN,y.PARENT_SN "
//	    		 		+ "from T_PACK_CONTAINER_INFO y join cte c on c.CONTAINER_SN = y.PARENT_SN)"
//	    		 		+ "select CONTAINER_SN from cte";
					sql += " AND A.CONTAINER_SN in ( WITH RECURSIVE CTE_NAME AS (   SELECT T.CONTAINER_SN,T.PACK_LEVEL,T.CONTAINER_FLAG,T.PARENT_SN   "
							+ "FROM T_PACK_CONTAINER_INFO T WHERE   t.MO_NUMBER = :moNumber and t.data_auth = :dataAuth "
							+ "and WORK_STATIONSN = :workStationSn union all SELECT Y.CONTAINER_SN,Y.PACK_LEVEL,Y.CONTAINER_FLAG,Y.PARENT_SN  "
							+ "FROM T_PACK_CONTAINER_INFO Y JOIN CTE_NAME  C ON C.PARENT_SN = Y.CONTAINER_SN )"
							+ "SELECT CONTAINER_SN FROM CTE_NAME";
	    		 
				} else {
					sql += " AND A.CONTAINER_SN IN ( SELECT T.CONTAINER_SN FROM T_PACK_CONTAINER_INFO T "
							+ " WHERE  T.DATA_AUTH = :dataAuth " + " AND T.MO_NUMBER = :moNumber "
							+ " AND T.WORK_STATIONSN = :workStationSn "
							+ " CONNECT BY PRIOR  T.CONTAINER_SN = T.PARENT_SN  ) ";
				}
	    		 
	    		 map.put("workStationSn", workStationSn); 
	    		 map.put("moNumber", moNumber); 
	    	 }
	    	 
		}
		if (StringUtils.isNotBlank(proSn)) {
			sql += " AND A.PRO_SN =:proSn ";
			map.put("proSn", proSn);
		}
		log.info("sql=" + sql);
		return daoSupport.queryForBeanList(sql, map, PackSnInfoVo.class);
	}
	
	/**
	 * @Description:修改产品SN的父级容器
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public int updateBoxSnByProSn(String dataAuth, String boxSn,String proSn) {
		String sql = "UPDATE T_PACK_SN_INFO A SET A.CONTAINER_SN = ? WHERE A.PRO_SN = ? AND A.DATA_AUTH = ?";
		return daoSupport.executeSQL(sql, new Object[] { boxSn,proSn, dataAuth });
	}
	
	
	/**
	 * @Description:修改入库中间物料表信息
	 * @param dataAuth 组织机构
	 * @param proSn 产品SN
	 * @param packFirst 一级容器
	 * @param packSecond 二级容器
	 * @param packThird 三级容器
	 * @param packFourth 四级容器
	 * @return
	 */
	public int updateMidItemInfo(String dataAuth, String proSn,
			String packFirst,String packSecond,String packThird,String packFourth) {
		String sql = "UPDATE T_WMS_MID_ITEM A SET PACK_FIRST=?,PACK_SECOND = ?,PACK_THIRD = ?,PACK_FOURTH=? "
				+ "WHERE A.ITEM_SN =? AND A.DATA_AUTH =?";
		return daoSupport.executeSQL(sql, new Object[] {packFirst,packSecond,packThird,packFourth, proSn, dataAuth });
	}
	
	/**
	 * @Description: 移出产品SN
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public int deleteProSnByBoxSn(String dataAuth, String boxSn) {
		String sql = "DELETE FROM T_PACK_SN_INFO A WHERE A.CONTAINER_SN = ? AND A.DATA_AUTH = ?";
		return daoSupport.executeSQL(sql, new Object[] { boxSn, dataAuth });
	}
	
	/**
	 *  --获取目标容器及其所有子容器
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public List<Map<String, Object>> getAllBoxSn(String dataAuth, String boxSn) {
		String sql = "SELECT A.* FROM (with recursive cte as(select t.* from T_PACK_CONTAINER_INFO t "
				+ "where t.CONTAINER_SN = ? union all select y.* from T_PACK_CONTAINER_INFO y "
				+ "join cte c on c.PARENT_SN = y.CONTAINER_SN)select * from cte) A WHERE A.DATA_AUTH = ?";
		return daoSupport.queryForMapList(sql, new Object[] {boxSn,dataAuth });
	}
	
	/**
	 * @Description: 删除容器信息
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public int deleteBoxSn(String dataAuth, String boxSn) {
		String sql = "DELETE FROM T_PACK_CONTAINER_INFO A WHERE A.CONTAINER_SN =? AND A.DATA_AUTH = ?";
		return daoSupport.executeSQL(sql, new Object[] { boxSn, dataAuth });
	}
	
	/**
     *@Description:获取自动打印数据
     * @param dataAuth       组织机构(M_DATA_AUTH)
	 * @param operaBoxSn      容器SN
	 * @param tacticsCode 	 策略编码
   * @return 
   */
	public String autoprintInfo(String dataAuth,String operaBoxSn,String tacticsCode) {
		String autoprint="";
		//获取当前容器SN和父级容器SN
		List<Map<String, Object>> allSnList = getAllBoxSnByBoxSn(dataAuth, operaBoxSn, "1");
		for (Map<String, Object> map2 : allSnList) {
			//判定其所有子集是否有可包装容器
			int count =  checkBoxSnFlagBySn(dataAuth, map2.get("container_sn").toString(), "1");
			if(count==0) {
				Map<String, Object> printerMap = getPrinterInfo(dataAuth, tacticsCode, map2.get("pack_level").toString());
				if (null!=printerMap && !printerMap.isEmpty()) {
					if (StringUtils.isBlank(autoprint)) {
						autoprint = map2.get("container_sn")+":"+printerMap.get("label_id")
						+":"+printerMap.get("print_label")+":"+printerMap.get("list_id")
						+":"+printerMap.get("print_list")+":"+""+":"+printerMap.get("pack_level");
					}else {
						autoprint+=","+map2.get("container_sn")+":"+printerMap.get("label_id")
						+":"+printerMap.get("print_label")+":"+printerMap.get("list_id")
						+":"+printerMap.get("print_list")+":"+""+":"+printerMap.get("pack_level");
					}
				}
			}
		}	
		return autoprint;
	}
	
	/**
	 *	校验容器SN是否为顶级容器
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public Map<String, Object> checkContIsTop(String dataAuth, String boxSn) {
		String sql = "SELECT id,PARENT_SN FROM T_PACK_CONTAINER_INFO WHERE CONTAINER_SN=? AND DATA_AUTH = ? limit 1";
		return daoSupport.queryForMap(sql, new Object[] { boxSn, dataAuth});
	}
	
	/**
	 *	获取当前容器以及子级容器信息
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public List<Map<String, Object>> getBoxSnBybox(String dataAuth, String boxSn) {
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			String sql = "SELECT s.CONTAINER_SN FROM (with recursive cte as(select t.DATA_AUTH,t.CONTAINER_SN,t.PARENT_SN "
					+ "from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = ? union all select y.DATA_AUTH,y.CONTAINER_SN,"
					+ "y.PARENT_SN from T_PACK_CONTAINER_INFO y join cte c on c.PARENT_SN = y.CONTAINER_SN)select * from cte) s "
					+ "WHERE s.DATA_AUTH = ?";
			return daoSupport.queryForMapList(sql, new Object[] { boxSn, dataAuth });
		} else {
			String sql = " SELECT * FROM T_PACK_CONTAINER_INFO where data_auth = ? "
					+ " START WITH CONTAINER_SN = ?  CONNECT BY PRIOR  CONTAINER_SN = PARENT_SN   ";
			return daoSupport.queryForMapList(sql, new Object[] { dataAuth, boxSn });
		}

	}
	
	
	/**
	 * @Description: 校验容器底下是否存在产品SN
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public int checkExistenceProSn(String dataAuth, String boxSn) {
		String sql = "SELECT count(1) FROM T_PACK_SN_INFO WHERE CONTAINER_SN = ? AND DATA_AUTH = ?";
		return daoSupport.queryForInt(sql, new Object[] {boxSn,dataAuth});
	}
	
	/**
	 * @Description:移除产品或容器后删除已包装数为0 的容器
	 * @param containerSn
	 * @param dataAuth
	 * @return
	 */
	public int deletePackContainerInfoByContainerSn(String containerSn,String dataAuth) {
		String sql = "delete from T_PACK_CONTAINER_INFO where CONTAINER_SN in ("+containerSn+") and DATA_AUTH = ? and pack_qty = 0";
		return daoSupport.executeSQL(sql, new Object[] {dataAuth});
	}
	/**
	 *	关结容器
	 * @param dataAuth 组织机构
	 * @param boxSn 容器SN
	 * @return
	 */
	public void closeBoxSn(String containerFlag,String dataAuth, String boxSn) {
		String sql = "UPDATE T_PACK_CONTAINER_INFO SET CONTAINER_FLAG=? WHERE DATA_AUTH =? AND CONTAINER_SN=? ";
		daoSupport.executeSQL(sql, new Object[] { containerFlag,dataAuth, boxSn});
	}
	/**
	 * @Description: 根据容器SN、制令单号、物料料号查询容器信息
	 * @param proSN
	 * @param dataAuth
	 * @param moNumber
	 * @param modelCode
	 * @return
	 */
	public List<PackContainerInfoTreeVo> getPackContainerInfoList(String containerSn,String dataAuth,
			String moNumber,String modelCodeId){
		String sql = "select t.container_sn,t.pack_level from T_PACK_CONTAINER_INFO t left join T_PACK_SN_INFO p "
				+ "on p.CONTAINER_SN = t.CONTAINER_SN and p.DATA_AUTH = t.DATA_AUTH where t.CONTAINER_SN = ? and"
				+ " t.MO_NUMBER = ? and p.MODEL_CODE_ID = ? and t.DATA_AUTH = ?";
		return daoSupport.queryForBeanList(sql, new Object[] {containerSn,moNumber,modelCodeId,dataAuth},
				PackContainerInfoTreeVo.class);
	}
	/**
	 * @Description: 获取最顶级的容器sn
	 * @param containerSn
	 * @param dataAuth
	 * @return
	 */
	public PackContainerInfoTreeVo getParentSn(String containerSn,String dataAuth) {

		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			String sql = "with recursive cte as(select t.capacity,t.pack_qty,t.id,t.level_name,t.container_sn,t.pack_level,t.parent_sn,t.data_auth,"
					+ "t.shipment_flag,t.container_flag from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN = ? union all "
					+ "select y.capacity,y.pack_qty,y.id,y.level_name,y.CONTAINER_SN,y.PACK_LEVEL,y.PARENT_SN,y.data_auth,y.shipment_flag,y.container_flag from "
					+ "t_pack_container_info y join cte c on c.PARENT_SN = y.CONTAINER_SN)select * from cte "
					+ "where (cte.parent_sn is null or cte.parent_sn = '-1' or COALESCE(cte.parent_sn,'') = '')"
					+ " and cte.data_auth = ? ";
			return daoSupport.queryForBean(sql, new Object[] { containerSn, dataAuth }, PackContainerInfoTreeVo.class);
		} else {
			String sql = " SELECT * FROM T_PACK_CONTAINER_INFO T "
					+ " WHERE  (T.PARENT_SN IS NULL OR T.PARENT_SN = '-1' OR T.PARENT_SN = '' ) and t.data_auth = ? "
					+ " START WITH T.CONTAINER_SN = ? " + " CONNECT BY PRIOR  T.PARENT_SN = T.CONTAINER_SN ";
			return daoSupport.queryForBean(sql, new Object[] { dataAuth, containerSn }, PackContainerInfoTreeVo.class);

		}

	}
	
	
	/**
	 * @Description: 根据产品SN获取最顶级的容器sn
	 * @param containerSn
	 * @param dataAuth
	 * @return
	 */
	public PackContainerInfoTreeVo getParentSnByproSN(String proSN,String dataAuth) {

		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			String sql = "with recursive cte as(select t.capacity,t.pack_qty,t.id,t.level_name,t.container_sn,t.pack_level,t.parent_sn,t.data_auth,"
					+ "t.shipment_flag,t.container_flag from T_PACK_CONTAINER_INFO t where t.CONTAINER_SN in "
					+ "(select CONTAINER_SN from T_PACK_SN_INFO where PRO_SN = ? and DATA_AUTH = ?) union all "
					+ "select y.capacity,y.pack_qty,y.id,y.level_name,y.CONTAINER_SN,y.PACK_LEVEL,y.PARENT_SN,y.data_auth,y.shipment_flag,y.container_flag from "
					+ "t_pack_container_info y join cte c on c.PARENT_SN = y.CONTAINER_SN)select * from cte "
					+ "where (cte.parent_sn is null or cte.parent_sn = '-1' or COALESCE(cte.parent_sn,'') = '')"
					+ " and cte.data_auth = ? ";
			return daoSupport.queryForBean(sql, new Object[] { proSN, dataAuth, dataAuth },
					PackContainerInfoTreeVo.class);
		} else {
			String sql = " SELECT T.CAPACITY,T.PACK_QTY,T.ID,T.LEVEL_NAME,T.CONTAINER_SN,T.PACK_LEVEL,T.PARENT_SN,T.DATA_AUTH,T.SHIPMENT_FLAG,T.CONTAINER_FLAG FROM  "
					+ " T_PACK_CONTAINER_INFO T WHERE T.CONTAINER_SN IN(  SELECT CONTAINER_SN FROM T_PACK_SN_INFO WHERE PRO_SN = ? AND DATA_AUTH = ? ) "
					+ " AND T.PARENT_SN IS NULL OR T.PARENT_SN = '-1' OR T.PARENT_SN = ''    "
					+ " CONNECT BY PRIOR  T.PARENT_SN = T.CONTAINER_SN   ";
			return daoSupport.queryForBean(sql, new Object[] { proSN, dataAuth }, PackContainerInfoTreeVo.class);
		}

	}
	
	/**
	 * @Description: 修改容器SN
	 * @param oldContainerSn
	 * @param newContainerSn
	 * @return
	 */
	public String updateContainerSn(String oldContainerSn,String newContainerSn,String dataAuth,
			String userId) {
		try {
			Date date = new Date();
			//先将旧容器信息查询出来
			String sql = "select * from t_pack_container_info where container_sn = ? and data_auth = ?";
//			PackContainerInfo packContainerInfo = daoSupport.queryForBean(sql, 
//					new Object[] {oldContainerSn,dataAuth}, PackContainerInfo.class);
//			//修改销售发货产品表对应的容器SN
//			sql = "update t_wms_shipment_delivery_detail set edit_time = ?,edit_user = ?,";
//			switch (packContainerInfo.getPackLevel()) {
//				case "1":
//					sql += "pack_first = ? where pack_first = ?";
//					break;
//				case "2":
//					sql += "pack_second = ? where pack_second = ?";
//					break;
//				case "3":
//					sql += "pack_third = ? where pack_third = ?";
//					break;
//				case "4":
//					sql += "pack_forth = ? where pack_forth = ?";
//					break;
//			}
//			sql += " and data_auth = ?";
//			daoSupport.executeSQL(sql, new Object[] {date,userId,newContainerSn,oldContainerSn,dataAuth});
			//修改SN
			sql = "update t_pack_container_info set edit_time = ?,edit_user = ?,container_sn = ? where container_sn = ? "
					+ "and data_auth = ?";
			daoSupport.executeSQL(sql, new Object[] {date,userId,newContainerSn,oldContainerSn,dataAuth});
			//修改子集的父SN
			sql = "update t_pack_container_info set edit_time = ?,edit_user = ?,parent_sn = ? where "
					+ "parent_sn = ? and data_auth = ?";
			daoSupport.executeSQL(sql, new Object[] {date,userId,newContainerSn,oldContainerSn,dataAuth});
			//修改产品包装信息表SN
			sql = "update t_pack_sn_info set edit_time = ?,edit_user = ?,container_sn = ? where container_sn = ? "
					+ "and data_auth = ?";
			daoSupport.executeSQL(sql, new Object[] {date,userId,newContainerSn,oldContainerSn,dataAuth});
			//修改产品包装操作记录表SN
			sql = "update t_pack_sn_info_log set edit_time = ?,edit_user = ?,container_sn = ? where "
					+ "container_sn = ? and data_auth = ?";
			daoSupport.executeSQL(sql, new Object[] {date,userId,newContainerSn,oldContainerSn,dataAuth});
			return "1";
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return e.getMessage();
		}
		
	}
	
	
	
	/**
	 * @Description: 无单据发货撤销需要查询日志表根据包装箱号获取未发货的产品料号及产品数量
	 * @param containerSn
	 * @param dataAuth
	 * @return
	 */
	public List<PackSnInfo> getPackSnInfoLogList(String containerSn,String dataAuth){
		String sql = "SELECT MODEL_CODE_ID,SUM(PRO_QTY) PRO_QTY FROM T_PACK_SN_INFO_LOG "
				+ "WHERE CONTAINER_SN IN ("+containerSn+") AND DATA_AUTH = ? GROUP BY MODEL_CODE_ID";
		return daoSupport.queryForBeanList(sql, new Object[] {dataAuth}, PackSnInfo.class);
	}
	
	
	public List<Map<String, Object>> getPackLevelByAreaSnAndMoNumber(String workStationId,String moNumber) {
		String sql ="SELECT T.GROUP_CODE, T.PACK_LEVEL, T2.MO_NUMBER\r\n" + 
				"  FROM T_CO_TECHNICS_ROUTE_GROUP T\r\n" + 
				"  LEFT JOIN T_CO_AREA T1\r\n" + 
				"    ON T1.GROUP_CODE = T.GROUP_CODE\r\n" + 
				"   AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_CO_TECHNICS T2\r\n" + 
				"    ON T.TECH_ID = T2.ID\r\n" + 
				" WHERE T1.ID = ? \r\n" + 
				"   AND T2.MO_NUMBER = ?";
		
		return ServiceFacade.getDaoSupport().queryForMapList(sql,workStationId,moNumber);
	}
	
}
