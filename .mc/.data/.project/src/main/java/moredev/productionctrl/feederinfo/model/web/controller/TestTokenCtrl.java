package moredev.productionctrl.feederinfo.model.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

/**
 * @author lcz
 *
 */
@RestController
@RequestMapping("/webmvc/api/testToken")
public class TestTokenCtrl {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(TestTokenCtrl.class);
	
	@GetMapping("/getMsgById/{id}")
	public Response getMsg(@PathVariable Integer id ) {
		
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

	
		if (id ==1) {
			LOGGER.info("请求成功!");
			return Result.success("id正确，请求成功001",userPrincipal);
		}
		LOGGER.error("请求失败!");
		return Result.fail("id错误，请求失败！");
		
	}
	
	


}
