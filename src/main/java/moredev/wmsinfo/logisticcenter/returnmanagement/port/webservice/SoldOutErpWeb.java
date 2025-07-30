
package moredev.wmsinfo.logisticcenter.returnmanagement.port.webservice;

import java.util.Map;

import com.more.fw.api.webservice.IWebServiceSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

public class SoldOutErpWeb {

        /**
        * 注意：禁止在方法上抛出异常。
        */
		public String getReturnManagement(String info){
			IWebServiceSupport iWebServiceSupport = ServiceFacade.getWebServiceSupport();
			Map<String, Object> resMap = iWebServiceSupport.execWebService("moredev.wmsinfo.logisticcenter.returnmanagement.port.webservice.SoldOutErpServiceImpl", info);
			return StrKit.toString(resMap);
		}

}
