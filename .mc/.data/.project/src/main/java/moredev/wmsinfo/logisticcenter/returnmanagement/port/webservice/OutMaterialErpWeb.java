
package moredev.wmsinfo.logisticcenter.returnmanagement.port.webservice;

import java.util.Map;

import com.more.fw.api.webservice.IWebServiceSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**  
* @ClassName: OutMaterialErpWeb  
* @Description: 生产领料web接口
* @author chs
* @date 2022年11月9日  
*    
*/  
public class OutMaterialErpWeb {

        /**
        * 注意：禁止在方法上抛出异常。
        */
		public String getReturnManagement(String info){
			IWebServiceSupport iWebServiceSupport = ServiceFacade.getWebServiceSupport();
			Map<String, Object> resMap = iWebServiceSupport.execWebService("moredev.wmsinfo.logisticcenter.returnmanagement.port.webservice.OutMaterialErpServiceImpl", info);
			return StrKit.toString(resMap);
		}

}
