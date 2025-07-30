
package moredev.defaultmodule.configurationcenter.supcusmanage.customerinfo.port.webservice;


import java.util.Map;

import com.more.fw.api.webservice.IWebServiceSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
/**
 * 
 * @ClassName: 客户webservice接口
 * @Description: 客户webservice接口
 * @author wzy
 * @date 2022-11-07 
 */
public class CustomerInfoWeb {

        /**
        * 注意：禁止在方法上抛出异常。
        */
		public String getUserName(String name){
			IWebServiceSupport IWebServiceSupport = ServiceFacade.getWebServiceSupport();
			Map<String, Object> resMap = IWebServiceSupport.execWebService("moredev.defaultmodule.configurationcenter.supcusmanage.customerinfo.port.webservice.CustomerInfoServiceImpl", name);
			return StrKit.toString(resMap);
			
		}

}
