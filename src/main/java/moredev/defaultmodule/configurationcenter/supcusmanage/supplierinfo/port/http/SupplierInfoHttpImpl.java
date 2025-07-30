
package moredev.defaultmodule.configurationcenter.supcusmanage.supplierinfo.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.supplier.BussSupplier;
import com.more.mes.util.http.EnumHttpResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
/**
 * 
 * @ClassName: 供应商http接口
 * @Description: 供应商http接口
 * @author wzy
 * @date 2022-11-03 
 */
public class SupplierInfoHttpImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String supplierInfo =context.parseRequestBodyAsJson();
		List<CoSupplier> supplierList= JsonKit.parseJson(supplierInfo, CoSupplier.class);
		BussSupplier mBusssupplier = new BussSupplier();
		Map<String, Object> resMap = mBusssupplier.saveSupplierInfoByInterface(supplierList);
		String type="type";
		if (StrKit.equals(StrKit.toString(resMap.get(type)),EnumHttpResult.HTTP_FAIL.getCode())) {
			return Result.fail(EnumHttpResult.HTTP_FAIL.getValue());
		}
		return Result.success(resMap.get("msg"));
	}

}
