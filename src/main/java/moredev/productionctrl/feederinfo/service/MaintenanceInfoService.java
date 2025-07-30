package moredev.productionctrl.feederinfo.service;

import java.util.List;
import java.util.Map;

import com.more.fw.api.result.Response;
import com.more.fw.sdk.mvc.service.BaseService;

import moredev.productionctrl.feederinfo.model.entity.FeederMaintainInfo;

/**
 * 
 * @Title FEEDER维保信息
 * @description FEEDER维保信息
 * @ClassName MaintenanceInfoService.java
 * @author mkc
 * @version 1.0 developer 2023年8月10日 下午5:31:52 created
 * @see MaintenanceInfoService.java
 * @since 2023年8月10日 下午5:31:52
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public interface MaintenanceInfoService extends BaseService<FeederMaintainInfo> {
	/**
	 * 获取需要维保信息列表
	 *
	 * @param paramMap
	 * @return
	 */
	Map<String, Object> getFeederRepairList(Map<String, Object> paramMap);

	/**
	 * 获取维修履历列表
	 *
	 * @param paramMap
	 * @return
	 */
	Map<String, Object> getRepairLogList(Map<String, Object> paramMap);

	/**
	 * 获取保养履历列表
	 *
	 * @param paramMap
	 * @return
	 */
	Map<String, Object> getMaintainLogList(Map<String, Object> paramMap);

	/**
	 * 获取保养项目列表
	 * @param dataAuth
	 * @return
	 * @author mkc
	 * @since 2023年8月10日 下午5:32:22
	 */
	List<Map<String, Object>> getMainTainItemList(String dataAuth);

	/**
	 * 获取FEEDER信息
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年8月10日 下午5:32:34
	 */
	List<Map<String, Object>> getFeederSnList(Map<String, Object> paramMap);

	/**
	 * 保存保养信息
	 *
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月11日 上午9:59:02
	 */
	Map<String, Object> addMainTainInfo(Map<String, Object> paramMap);

	/**
	 * 修改feeder信息
	 * @param feederSn
	 * @param dataAuth
	 * @param maintainUser
	 * @author mkc
	 * @since 2023年8月11日 上午9:44:21
	 */
	void editFeederInfoWithMaintain(String feederSn, String dataAuth, String maintainUser);

	/**
	 * 保存报修信息
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月15日 下午1:36:28
	 */
	Map<String, Object> addFeederReport(Map<String, Object> paramMap);

	/**
	 * 保存维修信息
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月15日 下午5:17:19
	 */
	Map<String, Object> addFeederRepair(Map<String, Object> paramMap);
	
	/**
	 * 保存维修确认信息
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月16日 下午5:17:19
	 */
	Map<String, Object> addRepairSure(Map<String, Object> paramMap);

	Response addOrUpdateMaintainItemDetail(Map<String, Object> paramMap);
}
