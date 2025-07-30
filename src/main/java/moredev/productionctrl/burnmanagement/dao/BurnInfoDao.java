package moredev.productionctrl.burnmanagement.dao;

import java.util.List;
import java.util.Map;

import moredev.productionctrl.burnmanagement.model.entity.WipBurnInfo;

public interface BurnInfoDao {
 
	/**@Description: TODO 查询本地记录
	 */
	List<Map<String, Object>> getListByCodeEtc(String modelCodeId,String modelVer,String productSide, String softName, String softVer, String jigCode, String dataAuth);
	
	List<Map<String, Object>> getItemInfo(String itemCodeId,String softName,String softVer,String jigcode,String dataAuth);
	
	public Map<String, Object> getItemBomInfo(String itemCodeId, String dataAuth);

	List<Map<String, Object>> getModelInfoById(String modelCodeId, String modelVer, String productSide, String softName,
			String softVer, String jigCode, String dataAuth, String id);
	List<Map<String, Object>> getModelInfoById(String modelCodeId,  String productSide,
			 String dataAuth);

	List<Map<String, Object>> getModelInfoById(String modelCodeId, String modelVer, String productSide, String dataAuth,
			String id);

	List<Map<String, Object>> getItemInfoById(String itemCodeId, String softName, String softVer, String jigCode,
			String dataAuth, String id);

	List<Map<String, Object>> getItemInfoById(String itemCodeId, String productSide,String dataAuth);
	List<Map<String, Object>> getItemInfoById(String itemCodeId, String dataAuth);

	List<Map<String, Object>> queryMaintenanceJigStockInfo(String jigSn);

	List<Map<String, Object>> getJigSnCheckItem(String itemSn,String jigSn,String jigType);
	
	int checkJigStatus(String jigSn);

	int getTestCountInWorkstation(String workstationSn, String itemSn);

	int getTestGroupCount(String workstationSn);

	void editJigStockNum(String jigSn);

	int getMaterielBurnSame(String jigSn, String itemSn, String softVer);

	List<Map<String, Object>> getMaterielBurnQty(String jigSn, String itemSn, String softVer);

	List<Map<String, Object>> getMaterielQty(String itemSn);
	
	List getProSnRelIdInfo(String proSn, String dataAuth);

	void updateBatch(List<Map<String, Object>> list);

	List<WipBurnInfo> getBurnInfoList(String jigSn, String itemSn, String softVer, String dataAuth);

	int getItemSnInfo(String itemSn, String dataAuth);
	
}
