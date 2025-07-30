package moredev.productionplan.productpointlist.preparmodel.web.handler;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.command.MultilingualUtil;
import moredev.productionplan.productpointlist.preparmodel.service.PrepareModelItemService;
/**
 * @ClassName	产品检查项目配置
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年12月2日下午3:57:40
 */
@RestController
@RequestMapping("/webmvc/api/preparmodel")
public class PrepareModelItemConterller {
	PrepareModelItemService prepareModelItemService=new PrepareModelItemService();
	
	@RequestMapping(value = "/getByTepmIdpmPrepareItemList",method= RequestMethod.POST)
	@ResponseBody
	public  Object getByTepmIdpmPrepareItemList(@RequestBody Map<String, Object> map) {
		
		String templateId =StrKit.toString(map.get("modelId"));
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		List<Map<String, Object>> list=prepareModelItemService.getByTepmIdpmPrepareItemList(templateId,userPrincipal.getDataAuth());		
		return Result.fail(ResponseCode.SUCCESS.getCode(), MultilingualUtil.handleLanguage("查找数据成功"), list);
		
	}
}
