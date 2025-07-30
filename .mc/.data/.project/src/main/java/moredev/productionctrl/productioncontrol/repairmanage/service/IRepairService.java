package moredev.productionctrl.productioncontrol.repairmanage.service;

import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.sdk.mvc.service.BaseService;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.ViewRepairWorkstation;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnMisjudgeInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.RepairHttpVo;

public interface IRepairService extends BaseService<WipTracking> {
	
	/**
	 * 
	 * @Description: 产品维修-开始维修
	 * @author zy
	 * @date 2023年07月24日
	 * @return
	 */
	Object startRepair(JSONObject jsonObject, String userId);
	
	/**
	 * 
	 * @Description: 产品维修-是否超时
	 * @author zy
	 * @date 2023年07月25日
	 * @return
	 */
	Object isTimeOut(RepairHttpVo httpVo);
	
	/**
	 * 
	 * @Description: 产品维修-获取不良信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object getProductError(RepairHttpVo httpVo);

	/**
	 * 
	 * @Description: 产品维修-获取不良现象
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object getErrorDesc(RepairHttpVo httpVo);

	/**
	 * 
	 * @Description: 产品维修-保存不良信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object saveErrorInfo(RepairHttpVo httpVo);

	/**
	 * 
	 * @Description: 产品维修-获取知识库信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object getRepairInfo(String dataId);

	/**
	 * 
	 * @Description: 产品维修-删除不良信息
	 * @author wzy
	 * @date 2023年 02月24日
	 * @return
	 */
	Object delErrorConfirm(String[] ids);

	/**
	 * 
	 * @Description: 产品维修 - 获取产品结构信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object getTechItemInfo(RepairHttpVo httpVo);
	
	/**
	 * 
	 * @Description: 产品维修-获取产品BOM信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object getProjectBom(RepairHttpVo httpVo);

	/**
	 * 
	 * @Description: 产品维修-获取料站信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object getMaterialTable(RepairHttpVo httpVo);
	
	/**
	 * 
	 * @Description: 产品维修-添加误判消息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object saveMisjudgeInfo(WipSnMisjudgeInfo judgeInfo);

	/**
	 * 
	 * @Description: 产品维修-获取组件信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object queryKeypList(RepairHttpVo httpVo);
	
	/**
	 * 
	 * @Description: 产品维修-保存产品报废/拆解信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object saveScrapInfo(RepairHttpVo httpVo);
	
	/**
	 * 
	 * @Description: 产品维修-通过点位获取不良料号信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object getErrorItem(RepairHttpVo httpVo);
	
	/**
	 * 
	 * @Description: 产品维修-通过物料SN获取不良料号信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object getItemSnInfo(RepairHttpVo httpVo);
	
	/**
	 * 
	 * @Description: 产品维修-通过物料SN获取不良料号信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object saveRepairInfo(Map<String, Object> requestMap);

	/**
	 * 
	 * @Description: 产品维修-替换保存
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object saveReplaceKeypInfo(RepairHttpVo httpVo);

	/**
	 * 
	 * @Description: 产品维修-完成维修
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object completeRepair(RepairHttpVo httpVo);

	/**
	 * 
	 * @Description: 审核通过产品报废/拆解信息
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object auditScrapInfo(Map<String, Object> map);

	/**
	 * 
	 * @Description: 校验是否允许审核
	 * @author wzy
	 * @date 2023年02月24日
	 * @return
	 */
	Object checkRepairAudit(String id);

	/**
	 * @Title 加载维修完成的审核信息
	 * @Description 加载维修完成的审核信息
	 * @Author wzy
	 * @Copyright: Copyright © 2011-2020 morewis
	 * @ChangeLog: 2023-4-3 创建类
	 * 
	 */
	Object getRepairAuditList(String id);

	/**
	 * @Title 加载产品维修基本信息
	 * @Description 加载产品维修基本信息
	 * @ClassName getProductInfoById
	 * @Author wzy
	 * @Copyright: Copyright © 2011-2020 morewis
	 * @ChangeLog: 2022-06-07 创建类
	 * 
	 */
	Object getProductInfoById(RepairHttpVo httpVo);

	/**
	 * @Title 维修信息
	 * @Description 维修信息
	 * @ClassName DetailErrorInfo
	 * @author wzy
	 * @date 2023年02月24日
	 */
	Object getDetailErrorInfo(String id);

	/**
	 * @Title 产品sn按enter键获取信息
	 * @Description 产品sn按enter键获取信息
	 * @ClassName getProSnInfo
	 * @author wzy
	 * @date 2023年06月25日
	 */
	Object getProSnInfo(RepairHttpVo httpVo);
	
	Object checkSnByProcedure(String itemCode, String dataAuth, String keypSnReplace);

	List<ViewRepairWorkstation> getViewRepWorkInfoByUserIdAndDataAuth(String dataAuth, String userId);

	String getParentSnById(String workStationId, String dataAuth);

	/**
	 * 获取产品SN列表
	 *
	 * @param groupCode 当前工序
	 * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
	 */
	List<String> getProSnListByGroupCode(String groupCode);

	/**
	 * 获取产品SN列表
	 *
	 *
	 * @param groupCode 当前工序
	 * @param proSn 产品SN
	 * @return {@link List}<{@link String}>
	 */
	List<Map<String, Object>> getProSnByProSn(String groupCode, String proSn);

	Object getWipWipTrackingById(RepairHttpVo httpVo);
	
}
