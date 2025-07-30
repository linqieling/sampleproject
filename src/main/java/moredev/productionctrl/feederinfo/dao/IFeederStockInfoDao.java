package moredev.productionctrl.feederinfo.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.productionctrl.feederinfo.model.entity.FeederChanelInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederRepairInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederScrapInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederSnLog;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;
import moredev.productionctrl.feederinfo.model.entity.form.MaintenanceInfoDTO;

import java.util.List;
import java.util.Map;


public interface IFeederStockInfoDao extends BaseDao<FeederStockInfo>{

	MaintenanceInfoDTO getMaintenanceInfoDTO(String id);

	int getFeederStockInfoByFeederSn(String feederSn, String dataAuth);

	int getFeederStockInfoByFeederId(String feederId, String dataAuth);

	void addFeederChanelInfo(FeederChanelInfo feederChanelInfo);

	void addFeederStockInfo(FeederStockInfo feederStockInfo);

	void updateFeederChanelInfo(FeederChanelInfo feederChanelInfo);

	/**@Description: 根据ID查找FEEDER库存信息数据
	 * @param string
	 * @return
	 * @return FeederStockInfo
	 * @version v1.0
	 * @author lgh
	 * @date 2023年6月1日 
	 */
	FeederStockInfo getFeederStockById(String string);

	/**@Description: 保存FEEDER_SN报废记录
	 * @param feederScrapInfo
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年6月1日 
	 */
	void addFeederScrapInfo(FeederScrapInfo feederScrapInfo);

	/**@Description: 根据ID更新状态
	 * @param feederStockInfo2
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年6月1日 
	 */
	void updateFeederStockInfo(FeederStockInfo feederStockInfo2);

	/**@Description:保存维修信息
	 * @param feederRepairInfo
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年6月1日 
	 */
	void addFeederRepairInfo(FeederRepairInfo feederRepairInfo);

	/**@Description: 添加FEEDERSN操作表
	 * @param feederSnLog
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年6月2日 
	 */
	void addFeederSnLog(FeederSnLog feederSnLog);

	/**
	 * 判断feeder是否存在
	 * @param feederId
	 * @param dataAuth
	 * @param id
	 * @return
	 * @author mkc
	 * @since 2023年8月11日 下午4:58:24
	 */
	int getFeederStockInfoByFeederIdEdit(String feederId, String dataAuth, String id);

	/**
	 *  获取FEEDER保养信息
	 * @param dataAuth
	 * @param feederSn
	 * @param status
	 * @return
	 * @author mkc
	 * @since 2023年8月15日 上午11:13:10
	 */
	List<Map<String, Object>> getFeederInfo(String dataAuth, String feederSn, String status);

	/**
	 * 获取 FEEDER维修信息
	 * @param dataAuth
	 * @param feederSn
	 * @param status
	 * @return
	 * @author mkc
	 * @since 2023年8月15日 上午11:13:15
	 */
	List<Map<String, Object>> getFeederRepairInfo(String dataAuth, String feederSn, String status);

	/**
	 *
	 * @MethodName: isMeetDelCondition
	 * @Description: 判断FEEDER台账是否满足删除条件
	 * @author 郭俊雄
	 * @param id
	 * @return boolean
	 * @date 2024-06-24
	 */
	boolean isMeetDelCondition(String id);
}
