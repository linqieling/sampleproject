package moredev.baseinfo.homepage.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface HomePageService {

	/**@Description: 获取库存物料种类 ，收料数量 ，手里的待检数量，发货数量
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月19日 
	 */
	Response getUpperPartData(Map<String, Object> map);

	/**@Description: 今日计划采购入库单数
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月19日 
	 */
	Response getPlannedReceipt(Map<String, Object> map);

	/**@Description: 今日计划采购收料数量
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Response getPlannedReceiptCountCard(Map<String, Object> map);
	
	
	/**@Description: 今日的销售发货单
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Response getSalesInvoice(Map<String, Object> map);

	/**@Description: 销售发货单产品数量
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Response getSalesInvoiceCount(Map<String, Object> map);

	/**@Description: 仓库收发数量接口
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月20日 
	 */
	Response getWareReceiptAndDelivery(Map<String, Object> map);

	/**@Description: 仓库收料饼图数据
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月21日 
	 */
	Response getAreaNumReceiptPie(Map<String, Object> map);

	/**@Description: 发料饼图数据
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月21日 
	 */
	Response getAreaNumOutPie(Map<String, Object> map);

}
