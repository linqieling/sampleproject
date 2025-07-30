package moredev.productionctrl.accefixture.acceitemrecord.service;

import java.util.List;
import java.util.Map;

import com.more.fw.api.result.Response;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceSnLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceStockInfo;

public interface AcceInfoService {

	/**@Description: 是否管控冰箱存放辅料
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月8日 
	 */
	Map<String, Object> getIsControl(String dataAuth);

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

	/**@Description:根据批次、料号、库位管控查询辅料建档信息
	 * @param itemCodeId
	 * @param productLot
	 * @param storageId
	 * @param dataAuth
	 * @return
	 * @return Map
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月8日 
	 */
	Map<String,Object> getStockInfo(String itemCodeId, String productLot, String storageId, String dataAuth);

	/**@Description:辅料信息，未开启相同库位管控，同一库位只能存放同一料号辅料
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
	Map<String,Object> getAcceItemByCode(String itemCodeId, String dataAuth);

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
	/**@Description: 根据SN获取辅料库存信息
	 * @param tempItemSn
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月8日 
	 */
	Map<String, Object> getAcceStockInfoByItemSn(String tempItemSn, String dataAuth);

	/**@Description: 保存操作表记录
	 * @param acceSnLog
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月9日 
	 */
	void saveAcceSnLog(AcceSnLog acceSnLog);

	/**@Description: 通过ID获取辅料信息
	 * @param id
	 * @return
	 * @return AcceStockInfo
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月9日 
	 */
	AcceStockInfo getAcceStockInfoById(String id);

	void editPurchaseOrderDetail(String poDetailId);

	Response delAcceStockInfoById(String id, String type);

	Response getScrapAccesList(String id);

	/**@Description: 辅料信息 保存报废
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	Response ScrapAccesAdd(Map<String, Object> map);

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

	void editPodetailNew(int length, String poDetailId, String itemCodeId, String dataAuth, String userId);

	Map<String, Object> getControlRules(Map<String, Object> map);
}
