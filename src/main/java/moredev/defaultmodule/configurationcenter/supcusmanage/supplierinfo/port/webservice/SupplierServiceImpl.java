package moredev.defaultmodule.configurationcenter.supcusmanage.supplierinfo.port.webservice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.webservice.IWebService;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.supplier.BussSupplier;
import com.more.mes.util.http.EnumHttpResult;
/**
 * 
 * @ClassName: 供应商web逻辑处理
 * @Description: 供应商web逻辑处理
 * @author wzy
 * @date 2022-11-07 
 */
public class SupplierServiceImpl implements IWebService{
	 
	@Override
	public Map<String, Object> execute(Object... objs) {
		// TODO Auto-generated method stub
		List<CoSupplier> supplierList = null;
		Map<String, Object> resMap = new HashMap<String, Object>();
		Map<String, Object> infoMap;
		if (null==objs[0]) {
			 resMap.put("msg",  "FALSE:"+ServiceFacade.getMessageSource().getProText("数据为空", "default_module"));
			 return resMap;
		}
		supplierList= JsonKit.parseJson(StrKit.toString(objs[0]),CoSupplier.class);

		BussSupplier mBusssupplier = new BussSupplier();
		infoMap = mBusssupplier.saveSupplierInfoByInterface(supplierList);
		String type="type";
		if (StrKit.equals(StrKit.toString(resMap.get(type)),EnumHttpResult.HTTP_FAIL.getCode())) {
			resMap.put("msg",  EnumHttpResult.HTTP_FAIL.getValue());
			return resMap;
		}
		return infoMap;
	}
	
}
