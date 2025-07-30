package moredev.productionctrl.feederinfo.service;

import com.more.fw.api.result.Response;
import com.more.fw.sdk.mvc.service.BaseService;
import moredev.productionctrl.feederinfo.model.entity.FeederChanelInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederSnLog;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;
import moredev.productionctrl.feederinfo.model.entity.form.MaintenanceInfoDTO;

import java.util.List;
import java.util.Map;


public interface IFeederStockInfoService extends BaseService<FeederStockInfo>{
	List<FeederStockInfo> getList();
	
	MaintenanceInfoDTO getMaintenanceInfoDTO(String id);

	/**@Description: feederSN 唯一性校验
	 * @param feederSn
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月29日 
	 */
	int getFeederStockInfoByFeederSn(String feederSn, String dataAuth);

	/**@Description: feederId 唯一性校验
	 * @param feederSn
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月29日 
	 */
	int getFeederStockInfoByFeederId(String feederSn, String dataAuth);

	/**@Description: 添加 FEEDER通道信息
	 * @param feederChanelInfo
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月30日 
	 */
	void addFeederChanelInfo(FeederChanelInfo feederChanelInfo);

	/**@Description:添加 FEEDER库存信息
	 * @param feederStockInfo
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月30日 
	 */
	void addFeederStockInfo(FeederStockInfo feederStockInfo);

	/**@Description: 更新FEEDER通道信息
	 * @param feederChanelInfo
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月30日 
	 */
	void updateFeederChanelInfo(FeederChanelInfo feederChanelInfo);

	/**@Description: FEEDER 库存信息报废
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年6月1日 
	 */
	Response scrapFeederInfo(Map<String, Object> map);

	/**@Description: 根据ID查询FEEDER库存信息数据
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年6月1日 
	 */
	Response getFeederStockInfoById(Map<String, Object> map);

	/**@Description: FEEDER库存信息-报修
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年6月1日 
	 */
	Response addfeederReport(Map<String, Object> map);

	/**@Description: 添加FEEDERSN操作状态 
	 * @param feederSnLog
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年6月2日 
	 */
	void addFeederSnLog(FeederSnLog feederSnLog);

	/**
	 * 保存FEEDER库存信息
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月11日 上午10:34:39
	 */
	Map<String, Object> addFeederInfo(Map<String, Object> paramMap);

	/**
	 * 修改FEEDER库存信息
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年8月11日 下午4:31:49
	 */
	Map<String, Object> editFeederInfo(Map<String, Object> paramMap);

	/**
	 * 获取FEEDER维修确认信息
	 *
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年8月15日 上午10:51:49
	 */
	Map<String, Object> getFeederRepairMap(Map<String, Object> paramMap);
}
