
package moredev.wmsinfo.logisticcenter.inmanagement.port.webservice;

import java.util.Map;

import com.more.fw.api.webservice.IWebServiceSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

public class ProduceReturnErpWeb {

        /**
        * 注意：禁止在方法上抛出异常。
        */
		public String getInmanagement(String info){
			IWebServiceSupport iWebServiceSupport = ServiceFacade.getWebServiceSupport();
			Map<String, Object> resMap = iWebServiceSupport.execWebService("moredev.wmsinfo.logisticcenter.inmanagement.port.webservice.ProduceReturnErpServiceImpl", info);
			return StrKit.toString(resMap);
		}

}
