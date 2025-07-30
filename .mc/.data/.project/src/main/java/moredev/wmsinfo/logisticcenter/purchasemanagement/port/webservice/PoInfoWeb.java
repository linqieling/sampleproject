
package moredev.wmsinfo.logisticcenter.purchasemanagement.port.webservice;

import java.util.Map;

import com.more.fw.api.webservice.IWebServiceSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
/**
 * 
 * @ClassName: PoInfoweb
 * @Description: 采购单web接口
 * @author wzy
 * @date 2022-11-7 
 */
public class PoInfoWeb {

        /**
        * 注意：禁止在方法上抛出异常。
        */
		public String getUserName(String name){
			
			IWebServiceSupport iWebServiceSupport = ServiceFacade.getWebServiceSupport();
			Map<String, Object> resMap = iWebServiceSupport.execWebService("moredev.wmsinfo.logisticcenter.purchasemanagement.port.webservice.PoInfoServiceImpl", name);
			return StrKit.toString(resMap);
		}

}
