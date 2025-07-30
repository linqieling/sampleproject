package moredev.configinfo.templateconfig.onlineprintconfig.web.handler;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.mes.base.common.vo.SyDeptVo;

import moredev.configinfo.templateconfig.onlineprintconfig.service.IOnlinePrintConfigService;
import com.more.fw.api.result.Response;

/**
 * @ClassName 在线打印配置
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年5月26日
 */

@RestController
@RequestMapping("/webmvc/api/onlineprintconfig")
public class OnlinePrintConfigController {
	
	@Autowired
	private IOnlinePrintConfigService iOnlinePrintConfigService;
	
	@PostMapping("/getPringUrl")
    public Response getPringUrl(@RequestBody Map<String,Object> map) {
		
		return iOnlinePrintConfigService.getPringUrl(map);
		
	}

}
