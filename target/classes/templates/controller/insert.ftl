package com.more.;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;

@RestController
@RequestMapping("/webmvc/api/")
public class  {
	/**
	* 测试请求
	* @return
	*/
	@GetMapping("/test")
	public Response test() {
		return Result.success();
	}
}