package moredev.productionctrl.technology.productconfiguration.web.controller;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.websocket.server.PathParam;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;

import moredev.productionctrl.technology.productconfiguration.service.ProductParameterService;

/**  
* @ClassName: ProductParameterController  
* @Description: 产品工艺参数
* @author chs
* @date 2023年4月24日  
*    
*/  
@RestController
@RequestMapping("/webmvc/api/productParameter")
public class ProductParameterController {
	
	@Resource
	private ProductParameterService parameterService;
	
	/**  
	* @Description: 获取生产工序及工序参数信息
	* @param @param id
	* @param @return    参数  
	* @return Object    返回类型  
	* @author chs
	* @date 2023年4月24日 
	*/  
	@GetMapping("/getGroupInfo/{id}")
	@ResponseBody
	public  Object getGroupInfo(@PathVariable("id") String id) {
		List<Map<String, Object>> itemList;
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		itemList = parameterService.getGroupInfo(id,dataAuth);
		return Result.success(itemList);
	}
}
