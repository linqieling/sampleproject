package moredev.defaultmodule.configurationcenter.supcusmanage.customerinfo.port.webservice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.supcusinfo.CoCustomer;
import com.more.fw.api.webservice.IWebService;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.customer.BussCustomer;
import com.more.mes.util.http.EnumHttpResult;
/**
 * 
 * @ClassName: 客户webservice逻辑接口
 * @Description: 客户webservice逻辑接口
 * @author wzy
 * @date 2022-11-07 
 */
public class CustomerInfoServiceImpl implements IWebService {

	@Override
	public Map<String, Object> execute(Object... objs) {
		// TODO Auto-generated method stub
		List<CoCustomer> custList;
		Map<String, Object> resMap = new HashMap<String, Object>();
		Map<String, Object> infoMap = null;
		if (null==objs[0]) {
			 resMap.put("msg",  "FALSE:"+ServiceFacade.getMessageSource().getProText("数据为空", "default_module"));
			 return resMap;
		}
		
			custList= JsonKit.parseJson(StrKit.toString(objs[0]),CoCustomer.class);
		
		BussCustomer bussCustomer = new BussCustomer();
		infoMap = bussCustomer.saveCustInfoByInterface(custList);
		String type="type";
		if (StrKit.equals(StrKit.toString(resMap.get(type)),EnumHttpResult.HTTP_FAIL.getCode())) {
			resMap.put("msg",  "FALSE: "+EnumHttpResult.HTTP_FAIL.getValue());
			 return resMap;
		}
		return infoMap;
	}
	
}
