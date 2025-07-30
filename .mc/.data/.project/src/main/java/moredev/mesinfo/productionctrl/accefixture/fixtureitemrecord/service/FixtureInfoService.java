package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service;

import java.util.List;
import java.util.Map;

import com.more.fw.api.result.Response;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;

public interface FixtureInfoService {

	/**@Description:查询库位是否有数据
	 * @param storageId
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月8日 
	 */
	Map<String, Object> getStorageCode(String storageId, String dataAuth);

	/**@Description:查询物料的检验项目是否有数据
	 * @param Itemcode
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author zxm
	 * @date 2023年4月23日 
	 */
	Map<String, Object> getIsInQc(String itemCodeId);

	/**@Description:查询物料的QC检验项目是否有数据
	 * @param Itemcode
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author zxm
	 * @date 2023年4月23日 
	 */
	Map<String, Object> getInOnlineQc(String itemCodeId);

	/**@Description:制具信息，未开启相同库位管控，同一库位只能存放同一料号辅料
	 * @param itemCodeId
	 * @param storageId
	 * @param dataAuth
	 * @return
	 * @return Map
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月8日 
	 */
	Map<String,Object> getStockInfo(String itemCodeId, String storageId, String dataAuth);

	/**@Description: 根据料号获取辅料料号信息
	 * @param itemCodeId
	 * @param dataAuth
	 * @return
	 * @return Map
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月8日 
	 */
	Map<String,Object> getFixtureItemByCode(String itemCodeId, String dataAuth);

	/**@Description:获取默认条码校验规则ID
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月8日 
	 */
	Map<String, Object> getDefaultCheckRule(String dataAuth);

	/**@Description: TODO methods
	 * @param dataAuth
	 * @param itemSn
	 * @param checkSnRule
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月8日 
	 */
	String checkSnByProcedure(String dataAuth, String itemSn, String checkSnRule);
	/**@Description: 根据SN获取制具库存信息
	 * @param tempItemSn
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月8日 
	 */
	Map<String, Object> getFixtureStockInfoByItemSn(String tempItemSn, String dataAuth);

	/**@Description: 保存操作表记录
	 * @param FixtureSnLog
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月9日 
	 */
	void saveFixtureSnLog(FixtureSnLog fixtureSnLog);

	/**@Description: 通过ID获取制具信息
	 * @param id
	 * @return
	 * @return FixtureStockInfo
	 * @version v1.0
	 * @author zxm
	 * @date 2023年3月25日 
	 */
	FixtureStockInfo getFixtureStockInfoById(String id);

	void editPurchaseOrderDetail(String poDetailId);

	Response delFixtureStockInfoById(String id, String type);

	Response getScrapFixturesList(String id);

	/**@Description: 制具信息 保存报废
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	Response scrapFixturesAdd(Map<String, Object> map);

	/**@Description: 获取 采购单数量
	 * @param poDetailId
	 * @param itemCodeId
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月20日 
	 */
	List<Map<String, Object>> getPoNum(String poDetailId, String itemCodeId, String dataAuth);

	void editPodetail(int length, String poDetailId, String itemCodeId, String dataAuth);
	
	void editPoInfoStatus(String status, String poDetailId, String dataAuth);
	
	void editPodetailNew(int length, String poDetailId, String itemCodeId, String dataAuth,String userId);
	
	void editPoInfoStatusNew(String status, String poDetailId, String dataAuth,String userId);

	/**@Description: 制具信息删除
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author zy
	 * @date 2023年08月29日 
	 */
	Response scrapAccesDel(Map<String, Object> map);

}
