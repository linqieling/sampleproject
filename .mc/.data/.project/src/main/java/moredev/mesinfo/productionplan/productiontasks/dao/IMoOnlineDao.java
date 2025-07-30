package moredev.mesinfo.productionplan.productiontasks.dao;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmDeviceOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnlineLog;
import moredev.mesinfo.productionplan.productiontasks.model.vo.RapidOnLineVo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;

public interface IMoOnlineDao extends BaseDao<PmMoOnline> {

	/**
	 * @Description: 获取在线设备信息
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @Chan 2023-2-24
	 */
	PmDeviceOnline findDeviceOnline(String moNumber, String dataAuth);
	
	List<PmDeviceOnline> findDeviceOnlines(String moNumber, String dataAuth);

	/**
	 * @Description: 获取在线设备信息
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @Chan 2023-2-24
	 */
	List<PmMoOnline> findMoBase(List<String> list);

	/**
	 * @Description: 获取设备信息
	 * @Param: id id
	 * @Author: wzy
	 * @Chan 2023-2-24
	 */
	CoDevice findCoDevice(String id);

	/**
	 * @Description: 获取线别信息
	 * @Param: areaId id
	 * @Author: wzy
	 * @Chan 2023-2-24
	 */
	CoArea findCoArea(String areaId);

	/**
	 * @Description: 获取物料信息
	 * @Param: modelCodeId 产品料号ID
	 * @Author: wzy
	 * @Chan 2023-2-24
	 */
	CoItem findCoItem(String modelCodeId);

	String downLine(String dataAuth, String mark, String areaSn, String truckSn, String loadpointSn, String itemSn,
			String itemCode, String itemCodeId, String moNumber, String projectSide, String tableNo, String trackType,
			String userId, String locale, String workStationsn, String workStationId, String curCmdCode,
			String deviceSn, BigDecimal deviceSeq);

	/**
	 * @Description: 获取参数配置
	 * @Param: vrClass 参数编码
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @Chan 2023-2-28
	 */
	SysParameterIni getParameterInfo(String vrClass, String dataAuth);

	List<RapidOnLineVo> getRapidNumberBySn(String[] deviceId, String moNumber, String modelCodeId, String productSide,
			String areaId, String dataAuth, String isLoad, String isSkip);

	List<RapidOnLineVo> getMaterialDetailBySn(String[] deviceId, String modelCodeId, String productSide, String areaId,
			String dataAuth);

	long checkReplace(String mainItemId, String replaceItemId, String dataAuth);

	long getNumberOnline(String dataAuth, String moNumber);

	PmMoBase getMoBase(String dataAuth, String moNumber);

	/**
	 * @Description: 快速转产-替换的制令单上线
	 * @Param: projectId 工单id
	 * @Param: oldNumber 原制令单号
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Param: face 面别
	 * @Param: techId 工艺ID
	 * @Param: userId 用户id
	 * @Author: wzy
	 * @ChangeLog: 2023-03-1 wzy 创建方法 insertNumberOnline
	 */
	void insertNumberOnline(String dataAuth, String projectId, String moNumber, String oldNumber, String face,
			String techId, String userId);

	/**
	 * @Description: 快速转产-替换的制令单上线日志表
	 * @Param: projectId 工单id
	 * @Param: oldNumber 原制令单号
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Param: userId 用户id
	 * @Author: wzy
	 * @ChangeLog: 2023-03-1 wzy 创建方法 insertNumberOnlineLog
	 */
	void insertNumberOnlineLog(String dataAuth, String projectId, String moNumber, String oldNumber, String userId);

	/**
	 * @Description: 快速转产-添加新的设备
	 * @Param: oldNumber 原制令单号
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Param: deviceSeq 设备序号
	 * @Param: userId 用户id
	 * @Author: wzy
	 * @ChangeLog: 2023-03-1 wzy 创建方法 insertDeviceOnline
	 */
	void insertDeviceOnline(String dataAuth, String moNumber, String oldNumber, String deviceSeq, String userId);

	/**
	 * @Description: 快速转产-计算制令单计划数量
	 * @Param: type 类型 -》1：制令单，2：转产制令单
	 * @Param: itemQty 计划数量
	 * @Param: moNumber 制令单号
	 * @Param: itemSn 物料Sn
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2021-03-15 wzy 创建方法 editStationItem
	 */
	void editStationItem(String type, BigDecimal itemQty, String moNumber, String itemSn, String dataAuth);
	
	void saveWmsReceiveDoc(String id, String deptId, String dataAuth, String createUser, Date createTime,
			String docType, String docNo, String docStatus, String isUploadErp);

	//void insertReceiveDetail(List<Object[]> list);
	
	List<Map<String, Object>> getStationItem(String itemCodeId,
			String moNumber,String loadpoint,String tableNo,
			String trackType, String chanelSn, String dataAuth, String itemSn);
	
	void insertDeviceOnlineLog(String id, String dataAuth, String deptId, String createUser, Date createTime,
			String deviceId, String deviceSn, String differenceInfo, String changeReason, String treatmentType,
			String deviceStatus, String deviceModel, String deviceType, String deviceName,
			String moNumber, String trackType, String moLogId, String moNumberNew);

	PmMoOnlineLog findPmMoOnlineLog(String moNumber, String dataAuth);
	
	String zcSaveInfo(String dataAuth, String areaId, String workSn, 
			String workId, String mDeviceId, String moNumber,String modelCodeId,
			String projectSide, String targetMo,String targetModel, String targetSide,
			String trackType, String mCurCmdCode,String deviceSn,
			String userId, String locale);
	/**
	 * @Description: 获取制令单信息
	 */
	Map<String, Object> getWipMoInfo(String areaId, String dataAuth);
	
	/**
	 * 快速转产-获取制令单信息
	 * @param deviceId 设备ID数组
	 * @param moNumber 制令单号
	 * @param replaceModelCodeId 产品料号
	 * @param areaId 线别
	 * @param dataAuth
	 * @param projectStep
	 * @return
	 */
	public List<RapidOnLineVo> getRapidNumberCruxItemBySn(String[] deviceId, String moNumber, String replaceModelCodeId,
			String areaId, String dataAuth, String projectStep);
	
	/**
	 * 快速转产-获取转产制令单信息
	 * @param moNumber 制令单号
	 * @param dataAuth
	 * @return
	 */
	public List<RapidOnLineVo> getCruxMaterialDetailBySn(String moNumber, String dataAuth);

	public CoTechnics getTechnicsInfo(String id, String dataAuth);

	void insertReceiveDetail(List<Object[]> list, List<Map<String, Object>> itemList);
}
