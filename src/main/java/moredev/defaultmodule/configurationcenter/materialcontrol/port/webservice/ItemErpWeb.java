
package moredev.defaultmodule.configurationcenter.materialcontrol.port.webservice;

import java.util.Map;

import com.more.fw.api.webservice.IWebServiceSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**  
* @ClassName: ItemErpWeb  
* @Description: 同步物料信息web接口 
* @author chs
* @date 2022年11月9日  
*    
*/  
public class ItemErpWeb {

        /**
        * 注意：禁止在方法上抛出异常。
        */
		public String getUserName(String name){
			IWebServiceSupport iWebServiceSupport = ServiceFacade.getWebServiceSupport();
			Map<String, Object> resMap = iWebServiceSupport.execWebService("moredev.defaultmodule.configurationcenter.supcusmanage.supplierinfo.port.webservice.ItemErpServiceImpl", name);
			return StrKit.toString(resMap);
		}

}
