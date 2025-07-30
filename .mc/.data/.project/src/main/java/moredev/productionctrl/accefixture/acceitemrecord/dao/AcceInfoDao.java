package moredev.productionctrl.accefixture.acceitemrecord.dao;

import java.util.List;
import java.util.Map;

import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceScrapLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceSnLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceStockInfo;

public interface AcceInfoDao {

	Map<String, Object> getIsControl(String dataAuth);


	Map<String, Object> getStorageCode(String storageId, String dataAuth);


	Map<String, Object> getStockInfo(String itemCodeId, String productLot, String storageId, String dataAuth);


	Map<String, Object> getStockInfo(String itemCodeId, String storageId, String dataAuth);


	Map<String, Object> getAcceItemByCode(String itemCodeId, String dataAuth);


	Map<String, Object> getDefaultCheckRule(String dataAuth);


	String checkSnByProcedure(String dataAuth, String itemSn, String checkSnRule);


	Map<String, Object> getAcceStockInfoByItemSn(String tempItemSn, String dataAuth);


	void saveAcceSnLog(AcceSnLog acceSnLog);


	AcceStockInfo getAcceStockInfoById(String id);


	void editPurchaseOrderDetail(String poDetailId);


	void delAcceStockInfoById(String string);


	/**@Description: 查询 需要报废的辅料库存信息
	 * @param id
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	List<Map<String, Object>> getScrapAccesList(String id);


	/**@Description: 辅料信息 报废
	 * @param acceScrapLog
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	void ScrapAccesAdd(AcceScrapLog acceScrapLog);


	/**@Description: TODO 修改 辅料库存 状态
	 * @param acceStockInfo
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	void AcceStockInfoEdit(AcceStockInfo acceStockInfo);


	List<Map<String, Object>> getPoNum(String poDetailId, String itemCodeId, String dataAuth);

	Map<String, Object> getControlRules(Map<String, Object> map);
}
