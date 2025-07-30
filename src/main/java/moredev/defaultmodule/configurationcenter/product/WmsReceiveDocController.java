package moredev.defaultmodule.configurationcenter.product;

import java.util.Map;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;

/**
 * @ClassName 成品客退
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月15日下午1:45:32
 */
@RestController
@RequestMapping("/webmvc/api/wmsReceiveDoc")
public class WmsReceiveDocController {
	WmsReceiveDocService wmsReceiveDocService=new WmsReceiveDocService();
	/** selectStateReturnProduct 成品退客修改功能状态判断
	 *  2022/11/07
	 */
	@RequestMapping(value="/getReturnProductState",method= RequestMethod.POST)
	@ResponseBody
	public Object getReturnProductState(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();		
		return wmsReceiveDocService.getReturnProductState(map,userPrincipal);		
	}
	
	
	/**@Description: TODO 关结
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月9日 上午9:07:05
	 */
	@RequestMapping(value = "/closeFinPoCusReturnDoc", method =RequestMethod.POST)
	@ResponseBody
	public Object closeFinPoCusReturnDoc(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();		
		return wmsReceiveDocService.closeFinPoCusReturnDoc(map,userPrincipal);	
		
	}

}
