
package moredev.wmsinfo.wmsmanage.allot.port.webservice;

import java.util.Map;

import com.more.fw.api.webservice.IWebServiceSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
/**
 * 
 * @ClassName: 调拨单web接口
 * @Description: 调拨单web接口
 * @author wzy
 * @date 2022-11-07 
 */
public class AllotWeb {

        /**
        * 注意：禁止在方法上抛出异常。
        */
		public String getUserName(String name){
			IWebServiceSupport iWebServiceSupport = ServiceFacade.getWebServiceSupport();
			Map<String, Object> resMap = iWebServiceSupport.execWebService("moredev.wmsinfo.wmsmanage.allot.sched.task.wsclient.AllotClientImpl", name);
			return StrKit.toString(resMap);
		}

}
