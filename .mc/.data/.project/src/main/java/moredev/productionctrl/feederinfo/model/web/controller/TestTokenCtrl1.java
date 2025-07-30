package moredev.productionctrl.feederinfo.model.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

@RestController
@RequestMapping("/webmvc/api/testToken")
public class TestTokenCtrl1 {

	private static final Logger LOGGER = LoggerFactory.getLogger(DemoTest.class);

	@GetMapping("/getMsg")
	public Response getMsg() {

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		LOGGER.info("请求成功!");
		return Result.success("请求成功!",userPrincipal);
	}

}
