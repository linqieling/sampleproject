package moredev.productionctrl.productioncontrol.repairmanage.dao;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.more.buss.db.badcode.CoErrorCode;
import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.datacenter.production.model.entity.WipKeypInfo;
import moredev.mesinfo.productionplan.productiontasks.model.entity.MidGroupStatisticTemp;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.ViewRepairWorkstation;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipKeypScarpRecord;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipRepair;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnMisjudgeInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnScarpInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnScarpRecord;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.DetailErrorVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ErrorInfoVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.FqcBackConfigVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.MaterialTableVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ProSnInfoVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ProductVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ProjectBomVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.RepairInfoVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.TechItemVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.TrackingVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.WipKeypInfoVo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteControl;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;

public interface IRepairDao extends BaseDao<WipTracking> {

	
	/**
	 * @Description: 获取维修信息
	 * @Param: modelCodeId 物料ID
	 * @Param: proSn 产品SN
	 * @Author: ZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	
	int getRepairTime(String proSn, String modelCodeId);
	
	/**
	 * @Description: 获取组件数量
	 * @Param: keypSn 组件SN
	 * @Param: proSn 产品SN
	 * @Author: ZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	int getQtyOfKeyp(String proSn, String keypSn, String dataAuth);
	
	/**
	 * @Description: 获取在制信息
	 * @Param: dataAuth 组织机构
	 * @Param: proSn 产品SN
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	WipTracking getTrackIngInfo(String proSn, String dataAuth);

	/**
	 * @Description: 获取制令单信息
	 * @Param: dataAuth 组织机构
	 * @Param: moNumber 指令单号
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	PmMoBase getMoInfoByNo(String moNumber, String dataAuth);

	/**
	 * @Description: 获取维修信息
	 * @Param: dataAuth 组织机构
	 * @Param: proSn 产品SN
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	
	int getRepairCount(String proSn, String dataAuth);

	/**
	 * @Description: 获取不良信息
	 * @Param: dataAuth 组织机构
	 * @Param: proSn 产品SN
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	List<ErrorInfoVo> getErrorInfo(String proSn, String dataAuth);

	/**
	 * @Description: 获取不良描述信息
	 * @Param: dataAuth 组织机构
	 * @Param: errorCode 不良代码
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	CoErrorCode getErrorInfoByCode(String errorCode, String dataAuth);

	/**
	 * @Description: 获取工厂日历时段班别信息
	 * @Param: dataAuth 组织机构
	 * @Param: workStationId 工作中心ID
	 * @Param: workStationSn 工作中心SN
	 * @Param: locale 语种
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	Map<String, Object> checkGetPeriod(String dataAuth, String workStationId, String workStationSn, String locale);

	/**
	 * @Description: 修改上传文件groupId
	 * @Param: whereList groupId/id
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	void updateUploadFile(List<Object[]> whereList);

	/**
	 * @Description: 添加不良信息
	 * @Param: error 不良实体类
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	void saveWipError(WipError error);

	/**
	 * @Description: 获取知识库信息
	 * @Param: dataId id
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	List<RepairInfoVo> getRepairInfoList(String dataId);
	
	/**
	 * @Description: 删除不良信息
	 * @Param: id id 数组
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	void delErrorConfirm(String[] id);
	
	/**
	 * @Description: 获取产品结构信息
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	List<TechItemVo> getTechItemInfo(String proSn, String dataAuth);

	/**
	 * @Description: 获取在线料表信息
	 * @Param: moNumber 制 令 单
	 * @Param: dataAuth 组织机构
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	List<MaterialTableVo> getMaterialTable(String moNumber, String dataAuth);

	/**
	 * @Description: 保存误判信息
	 * @Param: judgeInfo 产品误判表模型
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	void saveMisjudgeInfo(WipSnMisjudgeInfo judgeInfo);

	/**
	 * @Description: 修改产品误判标志
	 * @Param: wipError 产品不良表模型
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	void editErrorMistake(WipError wipError);

	/**
	 * @Description: 删除维修记录
	 * @Param: wrId 不良ID
	 * @Author: WZY
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	void delWipRepair(String wrId);

	/**
	 * @Description: 修改产品维修状态信息
	 * @param proSn    产品sn
	 * @param status   状态
	 * @param dataAuth 组织机构
	 * @Param: userId 用户ID
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 */
	void editTrackingRepairStatus(String status,String userId, String proSn, String dataAuth);

	/**
	 * @Description: 修改产品维修信息表维修结果
	 * @param id           产品不良id
	 * @param repairResult 状态
	 * @param userId       用户ID
	 * @param time         时间
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 * 
	 */
	void editRepairResult(String wrId, String repairResult, String userId, Date time);

	/**
	 * @Description: 产品维修-获取组件信息
	 * @param proSn         产品SN
	 * @param dataAuth      组织机构
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 * 
	 */
	List<WipKeypInfoVo> queryKeypList(String proSn, String dataAuth);

	/**
	 * @Description: 产品维修-报废拆解获取原因
	 * @param proSn         产品SN
	 * @param moNumber      制令单
	 * @param workStationId 工作中心ID
	 * @param dataAuth      组织机构
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-03-17 WZY 创建方法
	 * 
	 */
	WipSnScarpRecord getProductScarpRecord(String proSn, String moNumber, String workStationId, String dataAuth);
	
	/**
	 * @Description: 获取工单报废数量
	 * @Param: moNumber 制令单号 
	 * @Param: dataAuth 组织机构
	 * @Return: PmProjectBase
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	PmProjectBase getScrapQty(String moNumber, String dataAuth);
	
	/**
	 * @Description: 删除产品报废履历信息
	 * @Param: proSn 产品SN dataAuth 组织机构
	 * @Param: dataAuth 组织机构
	 * @Param: workStationId 工作中心ID 
	 * @Param: moNumber 制令单号
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void delProductScarpRecord(String proSn, String moNumber, String workStationId, String dataAuth);
	
	/**
	 * @Description: 删除产品组件报废履历信息
	 * @Param: proSn 产品SN dataAuth 组织机构
	 * @Param: dataAuth 组织机构
	 * @Param: workStationId 工作中心ID 
	 * @Param: moNumber 制令单号
	 * @Return: 
	 * @Author: zy
	 * @ChangeLog: 2023-08-02 zy 创建方法
	 */
	void delKeypScarpRecord(String proSn, String moNumber, String workStationId, String dataAuth);
	
	/**
	 * @Description: 新增产品报废履历信息
	 * @Param: ProductScarpRecordModel 产品报废履历实体类
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void saveProductScarpRecord(WipSnScarpRecord snScarpRecord);
	
	/**
	 * @Description: 新增产品组件报废拆解履历实体类
	 * @Param: keypScarpRecord 产品组件报废拆解履历实体类
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void saveKeypScarpRecord(WipKeypScarpRecord keypScarpRecord);

	/**
	 * @Description: 修改产品组件状态
	 * @Param: proSn 产品SN
	 * @Param: keypSn 组件SN
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Param: userId 用户ID
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void editKeypIsValid(String proSn, String keypSn, String moNumber, String dataAuth, String userId);
	
	/**
	 * @Description: 修改tracking状态
	 * @Param: proSn 产品SN
	 * @Param: errorFlag 不良状态
	 * @Param: currentTime 修改时间
	 * @Param: dataAuth 组织机构
	 * @Param: userId 用户ID
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void editErrorFlag(String proSn, String errorFlag, String userId, Date currentTime, String dataAuth);
	
	/**
	 * @Description: 获取物料信息
	 * @Param: errorPoint 点位
	 * @Param: modelCodeId 产品料号ID
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	CoItem getErrorItem(String errorPoint, String modelCodeId);
	
	/**
	 * @Description: 通过物料SN获取物料信息
	 * @Param: itemSn 物料SN
	 * @Param: dataAuth 组织机构
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	CoItem getMidSpotItemInfo(String itemSn, String dataAuth);
	
	/**
	 * @Description: 获取维修信息
	 * @Param: wrId 不良ID
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	WipRepair getRepairMap(String wrId);

	/**
	 * @Description: 新增维修信息
	 * @Param:repair
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void insertProductRepair(WipRepair repair);
	
	/**
	 * @Description: 修改维修信息
	 * @Param:repair
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void updateProductRepair(WipRepair repair);
	
	/**
	 * @Description: 修改产品不良信息
	 * @Param: WipError
	 * @Return: 
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void updateWipError(WipError wipError);
	
	/**
	 * @Description: 判断产品对应组别的所有产品是否维修完成
	 * @Param: proSn 产品Sn
	 * @Param: wrId 不良ID
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	int checkReplaceKeyp(String wrId, String proSn, String moNumber, String dataAuth);
	
	/**
	 * @Description: 新增物料追溯信息
	 * @Param: proSn 产品Sn
	 * @Param: userId 用户ID
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void insertItemTraceInfo(String dataAuth, String proSn, String moNumber, String userId);
	
	/**
	 * @Description: 修改替换物料追溯信息
	 * @param newSn 物料SN
	 * @param proSn 产品SN 
	 * @param moNumber 制令单号
	 * @param itemCodeId 物料料号ID
	 * @param dataAuth 组织机构
	 * @param userId 用户id
	 * @return
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	void editWipTrackeItem(String newSn, String itemCodeId, String proSn, String moNumber, String dataAuth,
			String userId);
	/**
	 * @Description: 修改产品组件状态
	 * @param newKeypId 新组件id
	 * @param proSn 产品SN
	 * @param keypSn 组件SN
	 * @param moNumber 制令单号
	 * @param dataAuth 组织机构
	 * @param userId 用户id
	 * @return
	*  @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	void editKeypIsValid(String newKeypId, String proSn, String keypSn, String moNumber, String dataAuth,
			String userId);
	/**
	 * @Description: 新增替换组件信息
	 * @param newKeypId 新组件id
	 * @param proSn 产品SN
	 * @param keypSn 组件SN
	 * @param moNumber 制令单号
	 * @param dataAuth 组织机构
	 * @param keypSnOld 原组件SN
	 * @param keypSnNew 替换组件SN
	 * @return
	 *  @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	void insertKeypSnInfo(String newKeypId, String dataAuth, String proSn, String keypSnOld, String keypSnNew,
			String moNumber, String userId);
	
	/**
	 * @Description: 新增替换组件日志信息
	 * @param newKeypId 新组件id
	 * @param proSn 产品SN
	 * @param keypSn 组件SN
	 * @param moNumber 制令单号
	 * @param dataAuth 组织机构
	 * @param keypSnOld 原组件SN
	 * @param keypSnNew 替换组件SN
	 * @return
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	void insertKeypSnLogInfo(String newKeypId, String dataAuth, String proSn, String keypSnOld, String keypSnNew,
			String moNumber, String userId);
	
	/**
	 * @Description: 获取原组件信息
	 * @Param: keypSn 组件SN 
	 * @Param: dataAuth 组织机构
	 * @Param: proSn 产品SN
	 * @Return: Map
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	WipKeypInfo getKeypOldInfo(String proSn, String keypSn, String dataAuth);
	
	/**
	 * @Description: 调用校验输入组件SN存储
	 * @param itemCode 物料料号
	 * @param proSn 产品SN
	 * @param keypSn 组件SN
	 * @param moNumber 制令单号
	 * @param dataAuth 组织机构
	 * @param workStationId 工作中心ID
	 * @param workStationSn 工作中心Sn
	 * @param itemCodeId 料号ID
	 * @param locale 语种
	 * @return
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	Map<String, Object> checkKeypByPf(String dataAuth, String proSn, String keypSn, String workStationId,
			String workStationSn, String moNumber, String itemCode,String itemCodeId, String locale);

	List<ProjectBomVo> getProjectBom(String proSn, String dataAuth);
	
	/**
	 * @Description: 添加原组件报废信息
	 * @Param: WipKeypScarpRecord
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	void saveWipKeypScarpRecord(WipKeypScarpRecord keypScarpRecord);

	/**
	 * @Description: 判断产品是否FAI不良且未维修
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @return
	 * @Author:WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	boolean isProFaiFail(String proSn, String dataAuth);

	/**
	 * @Description: 判断产品是否FQC不良维修
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @return
	 * @Author:WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	boolean isProFqcFail(String proSn, String dataAuth);

	/**
	 * @Description: 获取FQC维修回流配置
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Param: sourceGroupId 下一工序ID
	 * @return
	 * @Author:
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	FqcBackConfigVo getFqcBackConfig(String proSn, String dataAuth);

	/**
	 * @Description: 获取产品在制信息
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	WipTracking getTrackIngInfoOne(String proSn, String dataAuth);

	/**
	 * @Description: 获取工艺流程工序信息
	 * @Param: techId 工艺id
	 * @Param: repaireReflowGroup 工序id
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	CoTechnicsRouteGroup getRouteGroup(String techId, String repaireReflowGroup);

	/**
	 * @Description: 获取工艺流程工序信息
	 * @Param: techId 工艺id
	 * @Param: groupCode 工序编码
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	CoTechnicsRouteGroup getRouteGroupByGroupCode(String techId, String groupCode);

	/**
	 * @Description: 获取下一工序（维修）信息
	 * @Param: techId 工艺Id
	 * @Param: groupId 工序ID
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	CoTechnicsRouteControl getNextGroup(String techId, String groupId);

	/**
	 * @Description: 获取下一工序（维修）信息
	 * @Param: techId 工艺Id
	 * @Param: groupId 工序ID
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	CoTechnicsRouteControl getNextGroupByRouteGroup(String techId, String groupId);

	/**
	 * @Description: 获取回流工序
	 * @Param: proSn 产品Sn
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	List<CoTechnicsRouteGroup> getRefluxGroup(String proSn, String dataAuth);

	/**
	 * @Description: 获取下一工序信息
	 * @Param: proSn 产品SN
	 * @Param: groupCode 工序编码
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2023-10-23 WZY 创建方法
	 * 
	 */
	List<CoTechnicsRouteGroup> getNextGroupByFai(String proSn, String groupCode, String dataAuth);

	/**
	 * @Description: 通过在制表获取维修工序的下一道工序
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2024-5-10 WZY 创建方法
	 * 
	 */
	List<CoTechnicsRouteGroup> getFaiNextGroupByTricking(String proSn, String dataAuth);

	/**
	 * @Description: 获取回流工序
	 * @Param: proSn 产品Sn
	 * @Param: dataAuth 组织机构
	 * @Param: groupId 工序ID
	 * @Return:
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	List<CoTechnicsRouteGroup> getRefluxGroup(String groupId, String proSn, String dataAuth);

	/**
	 * @Description: 获取当前工作中心所属工序
	 * @Param: workStationId 工作中心
	 * @Return: CoArea
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	CoArea getWorkStationGroup(String workStationId);

	/**
	 * @Description: 判断产品对应组别的所有产品是否维修完成
	 * @Param: snRelid 组别ID
	 * @Param: dataAuth 组织机构
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	int checkFinishRepair(String snRelid, String dataAuth);

	/**
	 * @Description: 修改产品对应组别的所有产品状态为完成维修
	 * @Param: snRelid 组别ID
	 * @Param: dataAuth 组织机构
	 * @param: userId 用户ID
	 * @return
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	void editFinishRepair(String snRelid, String userId, String dataAuth);

	/**
	 * @Description: 修改产品报废标志
	 * @param snRelId 组别ID
	 * @param: userId 用户ID
	 * @return
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	void editScrapFlag(String snRelid, String userId);

	/**
	 * @Description: 调用产品过站校验产品存储过程
	 * @Param: dataAuth 组织机构
	 * @Param: workStationId 工作中心ID
	 * @Param: workStationSn 工作中心SN
	 * @Param: proSn 产品SN
	 * @Param: loginName 登录名
	 * @Param: moNumber 制令单号
	 * @Param: sourceGroupId 下个工序ID
	 * @Param: dataAuth 组织机构
	 * @Param: isInput 是否首次投入
	 * @Param: map 返回结果
	 * @Return: map
	 * @Author: WZY
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	Map<String, Object> scSaveSnByProcedure(String dataAuth, String workStationId, String workStationSn,
			String proSn, String loginName, String moNumber, String sourceGroupId, String isInput, String local);

	/**
	 * @Description: 修改tracking的回流工序
	 * @param snRelId       组别ID
	 * @param dataAuth      组织机构
	 * @param nextGroupCode 下工序编码
	 * @param nextGroupSeq  下工序顺序
	 * @param userId        用户ID
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 * 
	 */
	void editTrackingNextGroup(String snRelId, String dataAuth, String nextGroupCode, BigDecimal nextGroupSeq,
			String userId);

	/**
	 * @Description: 获取产品SN对应不良信息表中是否存在维修结果为NG的数据
	 * @Param: proSn 产品sn
	 * @Param: dataAuth 组织机构
	 * @Return: int
	 * @Author: wzy
	 * @ChangeLog: 2023-03-27 WZY 创建方法
	 */
	int getNgQtyOfError(String proSn, String dataAuth);

	/**
	 * @Description: 修改产品维修状态信息
	 * @param proSn    产品sn
	 * @param status   状态
	 * @param qcStatus 品质状态
	 * @Param: dataAuth 组织机构
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 */
	void editTrackingRepairStatusAndErrorFlag(String status, String snRelid, String dataAuth, BigDecimal qcStatus);

	/**
	 * @Description: 判断产品报废前的维修状态
	 * @Param: proSn 产品Sn
	 * @Param: moNumber 制令单号
	 * @Param: dataAuth 组织机构
	 * @Param: repairStatus 状态
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 */
	List<WipError> getStatusBeforeRepair(String proSn, String moNumber, String dataAuth, String repairStatus);

	/**
	 * @Description: 获取产品报废信息
	 * @Param: proSn 产品Sn
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 */
	WipSnScarpInfo getWipSnScarpInfoInfo(String proSn, String dataAuth);

	/**
	 * @Description: 修改产品维修状态
	 * @param proSn 产品SN
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	void editRepairStatus(String proSn, String status, String dataAuth, String userId);

	/**
	 * @Description: 修改产品组件状态
	 * @param proSn    产品SN
	 * @param moNumber 制令單號
	 * @param status   状态
	 * @param dataAuth 组织机构
	 * @param userId   用户ID
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	void editKeypIsValidStatus(String proSn, String moNumber, String status, String dataAuth, String userId);

	/**
	 * @Description: 获取产品在制信息
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	TrackingVo getTrackingVoInfo(String proSn, String dataAuth);

	/**
	 * @Description: 修改工单报废数量
	 * @param id       工单id
	 * @param scarpNum 报废数量
	 * @param userId   用户ID
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	void editProjectScrapQty(String id, BigDecimal scarpNum, String userId);

	/**
	 * @Description: 修改制令单报废数量
	 * @param moNumber 工单号
	 * @param scarpNum 报废数量
	 * @param dataAuth 组织机构
	 * @param userId   用户ID
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	void editMoScrapQty(String moNumber, BigDecimal scarpNum, String dataAuth, String userId);

	/**
	 * @Description: 修改产品报废标志
	 * @param proSn    产品SN
	 * @param scarpNum 报废数量
	 * @param dataAuth 组织机构
	 * @param userId   用户ID
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	void editScrapFlag(String proSn, BigDecimal scarpNum, String dataAuth, String userId);

	/**
	 * @Description: 修改产品不良信息
	 * @param proSn    产品SN
	 * @param status   状态
	 * @param dataAuth 组织机构
	 * @param userId   用户ID
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	void editErrorStatusScarp(String status, String proSn, String dataAuth, String userId);

	/**
	 * @Description: 新增产品报废信息
	 * @Param: ProductScarpModel 产品报废实体类
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 */
	void saveScarpInfo(WipSnScarpInfo scarpInfo);

	/**
	 * @Description: 产品组件报废拆解履历表
	 * 
	 * @param proSn    产品SN
	 * 
	 * @param moNumber 制令单号
	 * 
	 * @param dataAuth 组织机构
	 * 
	 * @return
	 * 
	 * @Author: wzy
	 * 
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	List<WipKeypScarpRecord> getWipKeypScarpRecord(String proSn, String moNumber, String dataAuth);

	/**
	 * @Description: 修改产品组件状态
	 * @param whereList where条件
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	void editKeypScarpInfo(List<Object[]> whereList);

	/**
	 * @Description: 获取工序统计记录临时表模型
	 * @param snRelid 组别ID
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	List<MidGroupStatisticTemp> getGroupStatisticTemp(String snRelid);

	/**
	 * @Description: 修改生产统计信息表的报废数量
	 * @param snRelid  组别ID
	 * @param scrapQty 报废数量
	 * @param userId   用户id
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	void editGroupScrapBySnRelid(String snRelid, BigDecimal scarpNum, String userId);

	/**
	 * @Description: 修改生产统计信息表的报废数量
	 * @param moNumber 制令单号
	 * @param parentSn 线别SN
	 * @param groupId  工序ID
	 * @param dataAuth 组织机构
	 * @param scrapQty 报废数量
	 * @param userId   用户id
	 * @return
	 * @Author: wzy
	 * @ChangeLog: 2023-04-3 wzy 创建
	 * 
	 */
	void editMidGroupScrapQty(String moNumber, String parentSn, String groupId, BigDecimal scarpNum, String dataAuth,
			String userId);

	/**
	 * @Description: 通过维修ID 获取基础数据
	 * @Param: dataId 维修ID
	 * @Param: groupCode 工序编码
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-03-14 wzy 创建方法
	 * 
	 */
	ProductVo getProductInfoById(String dataId, String groupCode);

	/**
	 * @Description: 获取维修信息
	 * @Param: errorId
	 * @Return: List
	 * @Author: hys
	 * @ChangeLog: 2022-06-07 hys 创建方法
	 * 
	 */
	List<DetailErrorVo> getDetailErrorInfo(String id);

	/**
	 * @Description: 调用校验流程存储过程
	 * @Param: dataAuth 组织机构
	 * @Param: proSn 产品SN
	 * @Param: workStationSn 工作中心SN
	 * @Param: workStationId 工作中心ID
	 * @Param: loginName 登录名
	 * @Param: locale 语种
	 * @Return: string
	 * @Author: wzy
	 * @ChangeLog: 2023-06-25 wzy 创建方法
	 */
	String checkRouteByProcedure(String dataAuth, String proSn, String workStationSn, String workStationId,
			String loginName, String locale);
	
	/**
	 * @Description: 判断组件SN是否有效
	 * @Param: keypSnNew 组件SN
	 * @Param: dataAuth 组织机构
	 * @Author: zy
	 * @ChangeLog: 2023-08-02 zy 创建方法
	 */
	boolean checkSnForIsValid(String keypSnNew, String dataAuth);

	/**
	 * @Description: 产品sn按enter键获取信息
	 * @Param: proSn 产品Sn
	 * @Param: dataAuth 组织机构
	 * @Return: ProSnInfoVo
	 * @Author: wzy
	 * @ChangeLog: 2023-06-25 wzy 创建方法
	 * 
	 */
	ProSnInfoVo getProSnInfo(String dataAuth, String proSn);
	
	
	String getRuleIdByItemCode(String itemCode, String dataAuth);

	List<ViewRepairWorkstation> getViewRepWorkInfoByUserIdAndDataAuth(String dataAuth, String userId);

	CoArea getParentSnById(String workStationId, String dataAuth);

	Map<String, Object> getItemCodeRule(String keypSnOld, String dataAuth);

	String checkSnByProcedure(String dataAuth, String proSn, String object);

	void editRepairStatusAndErrorFlag(String proSn, String status, String dataAuth, String userId, String string);

	CoArea getCoAreaByWorkStationSn(String workStationSn, String dataAuth);

	ProductVo getWipWipTrackingById(String dataId);

	void editGroupStatisticScarpQty(String moNumber, String groupId, String dataAuth);

	List<CoTechnicsRouteGroup> getFaiNextGroupByDefault(String proSn, String dataAuth);
	


}
