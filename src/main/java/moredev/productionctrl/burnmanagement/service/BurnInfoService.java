package moredev.productionctrl.burnmanagement.service;

import java.util.List;
import java.util.Map;

import moredev.productionctrl.burnmanagement.model.entity.WipBurnInfo;

/**
 * @ClassName 	烧录物料设置
 * @Description: ...TODO
 * @version v1.0
 * @author yuhp
 * @date 2022年11月30日上午11:26:10
 */
public interface BurnInfoService {
	

	public List<Map<String, Object>> getListByCodeEtc(String modelCodeId,String modelVer,String productSide, String softName, String softVer, String jigCode, String dataAuth);

	public List<Map<String, Object>> getItemInfo(String itemCodeId,String softName,String softVer,String jigcode,String dataAuth);
	/**
	 * @ClassName 	烧录物料设置
	 * @Description: ...TODO
	 * @version v1.0
	 * @author yuhp
	 * @date 2022年11月30日上午11:26:10
	 */
	public Map<String, Object> getItemBomInfo(String itemCodeId, String dataAuth);
	
	public List<Map<String, Object>> queryMaintenanceJigStockInfo(String jigSn);
	
	public List<Map<String, Object>> getModelInfoById(String modelCodeId, String modelVer, String productSide,
				String softName, String softVer, String jigCode, String dataAuth, String id);
	
	public List<Map<String, Object>> getModelInfoById(String modelCodeId, String modelVer, String productSide,
				String dataAuth, String id);
	public List<Map<String, Object>> getModelInfoById(String modelCodeId, String productSide,
			String dataAuth);
	
	public List<Map<String, Object>> getItemInfoById(String itemCodeId, String softName, String softVer, String jigCode,
			String dataAuth, String id);
	public List<Map<String, Object>> getItemInfoById(String itemCodeId, 
	String dataAuth);
	
	public  List<Map<String, Object>> getItemInfoById(String itemCodeId, String dataAuth, String id);
	
	public List<Map<String, Object>> getJigSnCheckItem(String itemSn, String jigSn, String jigType);
	
	public int checkJigStatus(String jigSn) ;

	int getTestCountInWorkstation(String workstationSn, String itemSn);

	int getTestGroupCount(String workstationSn);

	void editJigStockNum(String jigSn);

	int getMaterielBurnSame(String jigSn, String itemSn, String softVer);

	List<Map<String, Object>> getMaterielBurnQty(String jigSn, String itemSn, String softVer);

	List<Map<String, Object>> getMaterielQty(String itemSn);
	List getProSnRelIdInfo(String proSn, String dataAuth);
	public void updateBatch(List<Map<String, Object>> list);

	public List<WipBurnInfo> getBurnInfoList(String jigSn, String itemSn, String softVer, String dataAuth);
		
	public int getItemSnInfo(String itemSn, String dataAuth);
}
