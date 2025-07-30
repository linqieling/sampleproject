
package moredev.defaultmodule.configurationcenter.supcusmanage.supplierinfo.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.mes.base.supplier.BussSupplier;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 黄俣昇
 * 2023-02-07
 */
public class GetSupplierInfoHttpImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Map<String,String[]> map = context.getParamMap();
		String[] lastTimes = map.get("LAST_TIME");
		String lastTime=null; 
		if(!StringUtils.isNoneEmpty(lastTimes)&&lastTimes.length==1) {
			lastTime = lastTimes[0];
		}
		BussSupplier mBusssupplier = new BussSupplier();
		return Result.success(mBusssupplier.getSupplierInfo(null));
	}

}
