
package moredev.defaultmodule.configurationcenter.supcusmanage.supplierinfo.port.webservice;


import java.util.Map;

import com.more.fw.api.webservice.IWebServiceSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * @ClassName: 供应商web接口
 * @Description: 供应商web接口
 * @author wzy
 * @date 2022-11-07 
 */
public class SupplierInfoWeb {
        /**
        * 注意：禁止在方法上抛出异常。
        */
		public String getUserName(String name){
			IWebServiceSupport IWebServiceSupport = ServiceFacade.getWebServiceSupport();
			Map<String, Object> resMap = IWebServiceSupport.execWebService("moredev.defaultmodule.configurationcenter.supcusmanage.supplierinfo.port.webservice.SupplierServiceImpl", name);
			return StrKit.toString(resMap);
		}

}
