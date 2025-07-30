package moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.buss.db.common.workstation.WorkStation;
import com.more.buss.db.common.workstation.WorkStationCmd;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.led.executor.Shelfexecutor;

import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.dao.WmsAreaDao;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsAreaLamp;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.vo.WmsAreaVo;
import moredev.common.cls.command.MultilingualUtil;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;

/**
 * @Description: 仓库建模服务类
 * @version 1.0
 * @author hqj
 * @date 2022年12月9日 下午3:38:05
 */
public class WmsAreaService {

	private WmsAreaDao wmsAreaDao = new WmsAreaDao();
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
	public String saveAreaBatch(JSONObject data, UserPrincipal userPrincipal)
			throws IllegalArgumentException, IllegalAccessException {
		AppToolService appToolsService = HttpRequestContextHolder.getHttpRequestContext().getAppToolService();
		List<WmsArea> list = new ArrayList<WmsArea>();
		// 组织机构
		String dataAuth = userPrincipal.getDataAuth();
		// 仓库类型 2：库区 3：库位
		String areaType = data.optString("wmsArea.areaType");
		// 批量数量
		int snNum = data.optInt("options.num");
		// 流水位数
		int flowNum = data.optInt("wmsArea.flowNum");
		// 编码前缀
		String snPrefix = data.optString("options.codePrefix");
		int startCode = data.optInt("options.startCode");
		String storageType = data.optString("wmsArea.storageType");
		// 硬体编码前缀
		String hardWarePrefix = data.optString("options.hardWarePrefix");
		// 硬体编码起始编码
		int hardWareStartCode = data.optInt("options.hardWareStartCode");
		JSONArray tempJsonArray = data.optJSONArray("wmsArea.superiorId");
		String superiorId = null ;
		if( null != tempJsonArray) {
			superiorId = tempJsonArray.getString(0);
		}
		// 仓库名称
		String wmsAreaName = getJsonData(data, "wmsArea.areaName");
		String tempStorageCapacity = getJsonData(data, "wmsArea.storageCapacity");
		BigDecimal storagetCapacity = StrKit.isNotBlank(tempStorageCapacity) ? new BigDecimal(tempStorageCapacity)
				: null;
		String relateOrderset = getJsonData(data, "wmsArea.relateOrderset");

		int lampSeq = data.optInt("wmsArea.lampSeq");
		int storeyNo = data.optInt("wmsArea.storeyNo");
		int areaVolume = data.optInt("wmsArea.areaVolume");
		String shelfIp = getJsonData(data, "wmsArea.shelfIp");
		String wareType = getJsonData(data, "options.wareType");
		String areaFace = getJsonData(data, "wmsArea.areaFace");
		String areaMemo = getJsonData(data, "wmsArea.areaMemo");

		for (int i = 0; i < snNum; i++) {
			int code = startCode + i;
			String areaSn = "";
			String areaName = "";
			// 添加默认字段
			WmsArea wmsArea = new WmsArea();
			appToolsService.addSysDefCol(wmsArea, userPrincipal);
			// 库区
			if ("2".equals(areaType)) {
				areaSn = snPrefix + fillStr(code + "", 3);
				areaName = wmsAreaName + fillStr(code + "", 3);
			} else {
				// 库位
				areaSn = snPrefix + fillStr(code + "", flowNum);
				areaName = wmsAreaName + fillStr(code + "", flowNum);
				// 电子货架 生成货架硬体编码
				if ("1".equals(storageType)) {
					int shelfCode = hardWareStartCode + i;
					String shelfSn = hardWarePrefix + fillStr(shelfCode + "", flowNum);
					validateShelfSn(dataAuth, superiorId, shelfSn);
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
			wmsAreaInit(areaType, storageType, superiorId, storagetCapacity, relateOrderset, shelfIp, wareType,
					areaFace, areaMemo, areaSn, areaName, wmsArea);
			list.add(wmsArea);
		}
		wmsAreaDao.saveBatch(list);
		// 库位 并且为电子货架时，添加灯序列
		if ("3".equals(areaType) && "1".equals(storageType)) {
			for (WmsArea wmsArea : list) {
				addLamps(userPrincipal, wmsArea.getId(), wmsArea.getShelfSn(), lampSeq,wmsArea.getAreaSn());
			}
		}

		return "";
	}


	private void wmsAreaInit(String areaType, String storageType, String superiorId, BigDecimal storagetCapacity,
			String relateOrderset, String shelfIp, String wareType, String areaFace, String areaMemo, String areaSn,
			String areaName, WmsArea wmsArea) {
		wmsArea.setAreaSn(areaSn);
		wmsArea.setAreaName(areaName);
		wmsArea.setAreaType(areaType);
		wmsArea.setSuperiorId(superiorId);
		if (null != storagetCapacity) {
			wmsArea.setStorageCapacity(storagetCapacity);
		}
		wmsArea.setRelateOrderset(relateOrderset);
		wmsArea.setShelfIp(shelfIp);
		wmsArea.setStorageType(storageType);
		wmsArea.setWarehouseType(wareType);
		wmsArea.setAreaFace(areaFace);
		wmsArea.setAreaMemo(areaMemo);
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
	public void validateShelfSn(String dataAuth, String superiorId, String shelfSn) {
		long count = wmsAreaDao.getAreaCountByShelfSn(dataAuth, superiorId, shelfSn, null);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("货架硬体编码已存在", "default_module"));
		}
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
	public void validateShelfSn(String dataAuth, String superiorId, String shelfSn, String areaId) {
		long count = wmsAreaDao.getAreaCountByShelfSn(dataAuth, superiorId, shelfSn, areaId);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("货架硬体编码已存在", "default_module"));
		}
	}

	public static String getJsonData(JSONObject jsonObject, String key) {
		String result = jsonObject.optString(key);
		if (StrKit.isBlank(result)) {
			result = null;
		}
		return result;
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
		StringBuilder result = new StringBuilder();
		int times = length - charData.length();
		for (int i = 0; i < times; i++) {
			result.append("0");
		}
		result.append(charData);
		return result.toString();
	}

	/**
	 * 
	 * @Description: 是否存在相同编码的仓库
	 * @author hqj
	 * @date 2022年9月27日 上午11:48:30
	 * @param dataAuth
	 * @param areaSn
	 */
	public void isExist(String dataAuth, String areaSn) {
		long count = wmsAreaDao.getAreaCountByAreaSn(dataAuth, areaSn);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("编码已存在:", "default_module")+areaSn);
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
	public void addLamps(UserPrincipal userPrincipal, String areaId, String shelfSn, int lampSeq,String areaSn)
			throws IllegalArgumentException, IllegalAccessException {
		addLamps(userPrincipal.getDataAuth(), userPrincipal.getUserId(), areaId, shelfSn, userPrincipal.getDataAuth(),
				lampSeq,areaSn);
	}

	/**
	 * 
	 * @Description:校验货架服务IP
	 * @author hqj
	 * @date 2022年9月28日 下午1:54:48
	 * @param shelfIp
	 * @param dataAuth
	 */
	public void validateShelfIp(String shelfIp, String dataAuth) {
		long count = wmsAreaDao.getAreaCountByShelfIp(dataAuth, shelfIp);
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
	public void addLamps(String dataAuth, String userId, String areaId, String shelfSn, String deptId,
			int lampSeqs,String areaSn) throws IllegalArgumentException, IllegalAccessException {
		if (lampSeqs == 1) {
			WmsAreaLamp areaLamp = new WmsAreaLamp();
			areaLamp.setDataAuth(dataAuth);
			areaLamp.setCreateTime(new Date());
			areaLamp.setCreateUser(userId);
			areaLamp.setDeptId(deptId);
			areaLamp.setIsLight("N");
			areaLamp.setAreaId(areaId);
			areaLamp.setShelfSn(shelfSn);
			areaLamp.setIsMultiLamp("N");
			areaLamp.setAreaSn(areaSn);
			wmsAreaDao.save(areaLamp);
		} else {
			List<WmsAreaLamp> areaLampList = new ArrayList<WmsAreaLamp>();
			for (int i = 0; i < lampSeqs; i++) {
				WmsAreaLamp areaLamp = new WmsAreaLamp();
				areaLamp.setDataAuth(dataAuth);
				areaLamp.setCreateTime(new Date());
				areaLamp.setCreateUser(userId);
				areaLamp.setDeptId(deptId);
				areaLamp.setIsLight("N");
				areaLamp.setAreaId(areaId);
				areaLamp.setShelfSn(shelfSn + (i + 1));
				areaLamp.setIsMultiLamp("Y");
				areaLamp.setId(IdKit.simpleUUID());
				areaLamp.setAreaSn(areaSn);
				areaLampList.add(areaLamp);
			}
			wmsAreaDao.saveBatch(areaLampList);
		}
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
	public void deleteAreaTree(String areaId, String dataAuth) { // 获取到第二级的所有对象
		List<WmsArea> areaList = wmsAreaDao.getAreaListBySuperiorId(areaId, dataAuth);
		// 删除灯序列表中的数据
		deleteAreaLamp(areaId, dataAuth);
		for (WmsArea wmsArea : areaList) {
			String childrenAreaSn = wmsArea.getAreaSn(); 
			deleteAreaTree(wmsArea.getId(), dataAuth); // 删除下级数据
			deleteWorkStationInfo(childrenAreaSn, dataAuth); // 删除工作站及工作站指令信息
			wmsAreaDao.delete(wmsArea); // 数据库删除数据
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
	public void deleteWorkStationInfo(String areaSn, String dataAuth) {
		wmsAreaDao.deleteWorkStation(areaSn, dataAuth);
		wmsAreaDao.deleteWorkStationCmd(areaSn, dataAuth);
	}

	/**
	 * 
	 * @Description:根据给定areaId删除对应数据
	 * @author hqj
	 * @date 2022年10月18日 下午4:44:40
	 * @param areaSn
	 * @param dataAuth
	 * @param daoSupport
	 */
	public void deleteAreaLamp(String areaId, String dataAuth) {
		wmsAreaDao.deleteAreaLamp(areaId, dataAuth);
	}

	public WmsArea find(String id, Class<WmsArea> clazz) {
		return wmsAreaDao.find(id, clazz);
	}

	public void saveWorkStationInfo(UserPrincipal userPrincipal, WmsArea area) {
		AppToolService appToolService = ServiceFacade.getAppToolService();
		String areaSn = area.getAreaSn();
		String relateOrderset = area.getRelateOrderset();
		String areaName = area.getAreaName();
		WorkStation workStation = new WorkStation();
		WorkStationCmd workStationCmd = new WorkStationCmd();
		workStation.setTwStationId(areaSn);
		workStation.setTwStationSn(areaSn);
		workStation.setTwStationName(areaName);
		workStation.setTwLanguage("A");
		appToolService.addSysDefCol(workStation, userPrincipal);
		wmsAreaDao.save(workStation);
		workStationCmd.setTwStationSn(areaSn);
		workStationCmd.setTcsCode(relateOrderset);
		appToolService.addSysDefCol(workStationCmd, userPrincipal);
		wmsAreaDao.save(workStationCmd);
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
	public void updateWorkStationNameByAreaSn(String areaSn, String areaName, String dataAuth) {
		wmsAreaDao.updateWorkStationNameByAreaSn(areaSn, areaName, dataAuth);
	}

	public void updateWorkStationCmdInfoByAreaSn(String relateOrderset, String areaSn, String dataAuth) {
		wmsAreaDao.updateWorkStationCmdInfoByAreaSn(relateOrderset, areaSn, dataAuth);
	}

	public WmsAreaVo getParentTreeById(String areaId, UserPrincipal userPrincipal) {
		WmsAreaVo wmsAreaVo = getAreaTree(areaId);
		return wmsAreaVo;
	}

	private WmsAreaVo getAreaTree(String areaId) {
		WmsAreaVo wmsAreaVo = wmsAreaDao.findWmsAreaVo(areaId, WmsAreaVo.class);
		String superiorId = wmsAreaVo.getSuperiorId();
		if (StrKit.isNotBlank(superiorId) && !"-1".equals(superiorId)) {
			wmsAreaVo.setParent(getAreaTree(superiorId));
		}
		return wmsAreaVo;
	}

	public Object light(String dataAuth, String whCode, String type, String loginName, String mLang) {
		// TODO Auto-generated method stub
		JdbcTransactionDefinition definition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
//		// 配置事务传播行为： 总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction(definition);
			String res = this.light(dataAuth, null, whCode, null, null, type, null, loginName, mLang);
			if (!res.equals("OK")) {
				transactionManager.rollback(status);
				return Result.fail(ResponseCode.BAD_REQUEST, "NG:"+res);
			}
			WmsArea area = wmsAreaDao.getAreaListById(whCode, dataAuth);
			if (area == null) {
				transactionManager.rollback(status);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("当前登录的组织机构下没有有找到对应仓库信息"));
			}
			this.ExecuteLightUp(area.getAreaSn(), dataAuth);
			transactionManager.commit(status);
		} catch (Throwable e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),"NG:"+e.getMessage());
		}

		return Result.success(getLightResMsg(type));
	}

	private String getLightResMsg(String type) {
		String msg = "";
		switch (type) {
		case "1":
			msg = ServiceFacade.getMessageSource().getProText("亮灯成功", "default_module");
			break;
		case "2":
			msg = ServiceFacade.getMessageSource().getProText("灭灯成功", "default_module");
			break;
		case "11":
			msg = ServiceFacade.getMessageSource().getProText("空闲库位亮灯成功", "default_module");
			break;
		default:
			break;
		}
		return msg;
	}

	/**
	 * 
	 * 根据单据号和组织机构 获取单据亮灯的命令信息
	 * 
	 * @param docNo       单据号
	 * @param dataAuth    组织机构
	 * @param modelAction
	 */
	private void ExecuteLightUp(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		try {

			List<WmsBackupMatCmd> cmdList = wmsAreaDao.getcmdList(docNo, dataAuth);
			String cmd = null;
			if (cmdList != null && cmdList.size() > 0) {
				int num = cmdList.size();
				String offCmd = "";// 灭灯
				String ligCmd = "";// 亮灯
				String flaCmd = "";// 闪灯
				for (int i = 0; i < num; i++) {
					cmd = (String) cmdList.get(i).getCmd();
					if (StrKit.isNotBlank(cmd) && !"null".equals(cmd)) {
						if (cmd.indexOf("@@OFF") != -1) { // 有灭灯指令
							String[] cmdStr = cmd.split("@@OFF");
							offCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
						if (cmd.indexOf("@@LIGHT") != -1) { // 有亮灯指令
							String[] cmdStr = cmd.split("@@LIGHT");
							ligCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
						if (cmd.indexOf("@@FLASH") != -1) { // 有闪灯指令
							String[] cmdStr = cmd.split("@@FLASH");
							flaCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
					}
				}
				String lightCmd = offCmd + ligCmd + flaCmd;
				Shelfexecutor Shelfexecutor = new com.more.led.executor.Shelfexecutor();
				Boolean isTrue = Shelfexecutor.Execute(lightCmd);
			}
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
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
	public String light(String dataAuth, String docNo, String whCode, String type, String loginName, String mLang) {
		return this.light(dataAuth, docNo, whCode, null, null, type, null, loginName, mLang);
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
	public String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCodeId, String loginName, String mLang) {
		return wmsAreaDao.light(dataAuth, docNo, whCode, storageSn, storageSn, mark, null, null, null, itemCodeId,
				loginName, mLang);
	}


}

