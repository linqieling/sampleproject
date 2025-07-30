package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao;

import java.util.List;
import java.util.Map;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureScrapLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceSnLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceStockInfo;

public interface FixtureInfoDao {

	Map<String, Object> getIsControl(String dataAuth);


	Map<String, Object> getStorageCode(String storageId, String dataAuth);

	Map<String, Object> getIsInQc(String itemCodeId);

	Map<String, Object> getInOnlineQc(String itemCodeId);



	Map<String, Object> getStockInfo(String itemCodeId, String storageId, String dataAuth);


	Map<String, Object> getFixtureItemByCode(String itemCodeId, String dataAuth);


	Map<String, Object> getDefaultCheckRule(String dataAuth);


	String checkSnByProcedure(String dataAuth, String itemSn, String checkSnRule);


	Map<String, Object> getFixtureStockInfoByItemSn(String tempItemSn, String dataAuth);


	void saveFixtureSnLog(FixtureSnLog fixtureSnLog);


	FixtureStockInfo getFixtureStockInfoById(String id);


	void editPurchaseOrderDetail(String poDetailId);


	void delFixtureStockInfoById(String string);


	/**@Description: 查询 需要报废的辅料库存信息
	 * @param id
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	List<Map<String, Object>> getScrapFixturesList(String id);


	/**@Description: 辅料信息 报废
	 * @param acceScrapLog
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	void scrapFixturesAdd(FixtureScrapLog fixtureScrapLog);


	/**@Description: TODO 修改 辅料库存 状态
	 * @param acceStockInfo
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	void FixtureStockInfoEdit(FixtureStockInfo fixtureStockInfo);


	List<Map<String, Object>> getPoNum(String poDetailId, String itemCodeId, String dataAuth);

}
