package moredev.qualitycenter.abnormalquality.web.handler;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.result.Response;

import moredev.qualitycenter.abnormalquality.service.WipFreezeInfoService;

/**
 * @ClassName 生产冻结
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年3月29日
 */

@RestController
@RequestMapping("/webmvc/api/wipfreezeinfo")
public class WipFreezeInfoConterller {
	
	@Autowired
	WipFreezeInfoService wipFreezeInfoService;
	
	/**@Description: 生产冻结 冻结功能
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月29日 
	 */
	@RequestMapping(value = "/SaveProductFreezeInfo",method= RequestMethod.POST)
	@RepeatSubmit
	public Response SaveProductFreezeInfo(@RequestBody Map<String, Object> map) {
				
		return wipFreezeInfoService.SaveProductFreezeInfo(map);
		
	}
	
	/**@Description: 通过异常单号查询 产品sn数据
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月29日 
	 */
	@RequestMapping(value = "/getErrorItemSnById",method= RequestMethod.POST)
	public Response getErrorItemSnById(@RequestBody Map<String, Object> map) {
		
		return wipFreezeInfoService.getErrorItemSnById(map);
		
	}

}
