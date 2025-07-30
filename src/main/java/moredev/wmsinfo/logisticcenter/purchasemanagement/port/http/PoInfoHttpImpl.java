
package moredev.wmsinfo.logisticcenter.purchasemanagement.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.http.EnumHttpResult;

import moredev.wmsinfo.purchasemanagement.dao.BussPurchase;
import moredev.wmsinfo.purchasemanagement.model.vo.PurchaseOrderVo;

import java.util.List;
import java.util.Map;
/**
 * 
 * @ClassName: PoInfoHttp
 * @Description: 采购单HTTP接口
 * @author wzy
 * @date 2022-11-7 
 */
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
/**
 * 
 * @ClassName: PoInfoHttp
 * @Description: 采购单http接口
 * @author wzy
 * @date 2022-11-7 
 */
public class PoInfoHttpImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String purchaseOrderVoInfo = context.parseRequestBodyAsJson();
		List<PurchaseOrderVo> poList = null;
		Map<String, Object> resMap = null;

		poList = JsonKit.parseJson(purchaseOrderVoInfo, PurchaseOrderVo.class);
		resMap = BussPurchase.checkCustInfoByInterface(poList);

		String type="type";
		if (StrKit.equals(StrKit.toString(resMap.get(type)),EnumHttpResult.HTTP_FAIL.getCode())) {
			return Result.fail(EnumHttpResult.HTTP_FAIL.getValue());
		}
		return Result.success(resMap.get("msg"));
	}

}
