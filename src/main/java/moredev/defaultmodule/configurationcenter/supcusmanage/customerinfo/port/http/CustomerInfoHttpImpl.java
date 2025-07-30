
package moredev.defaultmodule.configurationcenter.supcusmanage.customerinfo.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.customer.BussCustomer;
import com.more.mes.util.http.EnumHttpResult;

import java.util.List;
import java.util.Map;

import com.more.buss.db.supcusinfo.CoCustomer;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
/**
 * 
 * @ClassName: 客户http接口
 * @Description: 客户http接口
 * @author wzy
 * @date 2022-11-03 
 */
public class CustomerInfoHttpImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String customerInfo =context.parseRequestBodyAsJson();
		List<CoCustomer> custList= JsonKit.parseJson(customerInfo, CoCustomer.class);
		BussCustomer bussCustomer = new BussCustomer();
		Map<String, Object> resMap = bussCustomer.saveCustInfoByInterface(custList);
		String type="type";
		if (StrKit.equals(StrKit.toString(resMap.get(type)),EnumHttpResult.HTTP_FAIL.getCode())) {
			return Result.fail(EnumHttpResult.HTTP_FAIL.getValue());
		}
		return Result.success(resMap.get("msg"));
	}

}
