package moredev.baseinfo.homepage.dao;

import java.util.List;
import java.util.Map;

public interface HomePageDao {

	/**@Description: 获取库存物料种类
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @param dataAuth 
	 * @date 2023年4月19日 
	 */
	Map<String, Object> getInventoryType(String dataAuth);

	/**@Description: 收料数量
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月19日 
	 */
	Map<String, Object> getQuantityReceived(String dataAuth);

	/**@Description: 收料待检数量
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月19日 
	 */
	Map<String, Object> getReceivingInspectedNum(String dataAuth);

	/**@Description: 获取今日发货总数量
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月19日 
	 */
	Map<String, Object> getDeliverGoodsNum(String dataAuth);

	/**@Description: 今日计划采购单数
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月19日 
	 */
	Map<String, Object> getPlaneReceiptCount(String dataAuth);

	/**@Description: 同比
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月19日 
	 */
	Map<String, Object> getPlaneReceiptYoy(String dataAuth);

	/**@Description: 逾期
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月19日 
	 */
	Map<String, Object> getPlaneReceiptOverdue(String dataAuth);

	/**@Description:7天情况
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月19日 
	 */
	List<Map<String, Object>> getPlaneReceiptList(String dataAuth);

	/**@Description: 今日的采购入库单物料数量
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Map<String, Object> getPurchaseWarehousingReceivingNum(String dataAuth);

	/**@Description: 今日的采购入库单物料数量 同比
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Map<String, Object> getPurchaseWarehousingReceivingYoy(String dataAuth);

	/**@Description: 今日的采购入库单物料数量 逾期
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Map<String, Object> getPurchaseWarehousingReceivingOverdue(String dataAuth);

	/**@Description: 今日的采购入库单物料数量 -折线图
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	List<Map<String, Object>> getPurchaseWarehousingReceivingList(String dataAuth);

	/**@Description: 今日的销售发货单
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Map<String, Object> getSalesInvoiceNum(String dataAuth);

	/**@Description: 今日的销售发货单-同比
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Map<String, Object> getSalesInvoiceYoy(String dataAuth);

	/**@Description: 今日的销售发货单-逾期
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Map<String, Object> getSalesInvoiceOverdue(String dataAuth);

	/**@Description: 今日的销售发货单-折线图
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	List<Map<String, Object>> getSalesInvoiceList(String dataAuth);

	/**@Description: 今日的销售发货产品数量
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Map<String, Object> getSalesInvoiceModelNum(String dataAuth);

	/**@Description:  今日的销售发货产品数量-同比
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Map<String, Object> getSalesInvoiceModelYoy(String dataAuth);

	/**@Description: 今日的销售发货产品数量-逾期
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Map<String, Object> getSalesInvoiceModelOverdue(String dataAuth);

	/**@Description: 今日的销售发货产品数量-折线图
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	List<Map<String, Object>> getSalesInvoiceModelList(String dataAuth);

	/**@Description: 实际和计划发货数量
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @param dataAuth 
	 * @date 2023年4月20日 
	 */
	List<Map<String, Object>> getPalnAndSjReceiveNum(String dataAuth);

	/**@Description: 实际和计划出货数量
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	List<Map<String, Object>> getPalnAndSjOutNum(String dataAuth);

	/**@Description: 仓库收料饼图数据
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @param dataAuth 
	 * @date 2023年4月21日 
	 */
	List<Map<String, Object>> getAreaNumReceiptPie(String dataAuth);

	/**@Description:仓库出库
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月23日 
	 */
	List<Map<String, Object>> getAreaNumOutPie(String dataAuth);

}
