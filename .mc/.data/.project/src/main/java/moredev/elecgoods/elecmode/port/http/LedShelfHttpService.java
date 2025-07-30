
package moredev.elecgoods.elecmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.led.executor.Shelfexecutor;

import moredev.common.cls.commonmode.CommonMethod;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 *
  * 货架执行命令接口
 * @author 李长斌
 * 2023-06-29
 */
public class LedShelfHttpService implements IHttpService<Object> {
	Logger logging = LoggerFactory.getLogger(LedShelfHttpService.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		 try {
			 	logging.error("进入货架执行命令接口==");
//				String jsonString = context.parseRequestBodyAsJson();
//				logging.error("进入货架执行命令接口的参数=="+jsonString);
//				Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
//				
//				String cmd = requestMap.get("CMD");
				
				String cmd = context.getRequest().getParameter("CMD");
				logging.error("进入货架执行命令接口的cmd=="+cmd);
//	            System.out.println(cmd);
	            Shelfexecutor shelf = CommonMethod.getShelfexecutor();
				Boolean isTrue = shelf.Execute(cmd);
	            Map<String, String> map = new HashMap<String, String>();
	            return Result.success("ok");
	        }
	        catch (Exception ex) {
	        	logging.error("进入货架执行命令接口异常=="+(ex.getMessage()==null ? "" : ex.getMessage()));
	            return Result.fail(ResponseCode.BAD_REQUEST, "error:"+ ex.toString());
	        }
	}
}