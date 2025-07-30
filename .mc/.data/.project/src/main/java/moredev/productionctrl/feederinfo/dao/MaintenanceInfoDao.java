package moredev.productionctrl.feederinfo.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.productionctrl.feederinfo.model.entity.FeederMaintainInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;

import java.util.List;
import java.util.Map;

/**
 * 
 * @Title FEEDER维保信息
 * @description FEEDER维保信息
 * @ClassName MaintenanceInfoDao.java
 * @author mkc
 * @version 1.0 developer 2023年8月10日 下午5:33:26 created
 * @see MaintenanceInfoDao.java
 * @since 2023年8月10日 下午5:33:26
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public interface MaintenanceInfoDao extends BaseDao<FeederMaintainInfo>{

	/**
	 *  获取保养项目列表
	 * @param dataAuth
	 * @return
	 * @author mkc
	 * @since 2023年8月10日 下午5:33:36
	 */
	List<Map<String, Object>> getMainTainItemList(String dataAuth);

	/**
	 * 获取FEEDER信息
	 * @param feederSn
	 * @param userId
	 * @param dataAuth
	 * @return
	 * @author mkc
	 * @since 2023年8月10日 下午5:33:38
	 */
	Map<String, Object> getFeederSnInfo(String feederSn, String userId, String dataAuth);

	/**
	 * 修改feeder信息
	 *
	 * @param feederSn
	 * @param dataAuth
	 * @param maintainUser
	 * @author mkc
	 * @since 2023年8月11日 上午9:44:21
	 */
	FeederStockInfo editFeederInfoWithMaintain(String feederSn, String dataAuth, String maintainUser);
}
