package moredev.wmsinfo.logisticcenter.purchasemanagement.port.webservice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.webservice.IWebService;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.http.EnumHttpResult;

import moredev.wmsinfo.purchasemanagement.dao.BussPurchase;
import moredev.wmsinfo.purchasemanagement.model.vo.PurchaseOrderVo;
/**
 * 
 * @ClassName: PoInfoService
 * @Description: 采购单web逻辑接口
 * @author wzy
 * @date 2022-11-7 
 */
public class PoInfoServiceImpl implements IWebService {

	@Override
	public Map<String, Object> execute(Object... objs) {
		List<PurchaseOrderVo> orderVos = null;
		Map<String, Object> resMap = new HashMap<String, Object>();
		Map<String, Object> infoMap = null;
		if (null == objs[0]) {
			resMap.put("msg", "FALSE:" + ServiceFacade.getMessageSource().getProText("数据为空", "default_module"));
			return resMap;
		}

		orderVos = JsonKit.parseJson(StrKit.toString(objs[0]), PurchaseOrderVo.class);

		infoMap = BussPurchase.checkCustInfoByInterface(orderVos);
		String type="type";
		if (StrKit.equals(StrKit.toString(resMap.get(type)),EnumHttpResult.HTTP_FAIL.getCode())) {
			resMap.put("msg",  EnumHttpResult.HTTP_FAIL.getValue());
			return resMap;
		}
		return infoMap;
	}
}
