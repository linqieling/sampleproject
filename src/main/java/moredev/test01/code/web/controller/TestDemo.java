package moredev.test01.code.web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
/**
 *
 * @author 黄琦杰
 * 2023-08-30
 */
@RestController
@RequestMapping("/webmvc/api/")
public class  TestDemo{
	/**
	* 测试请求
	* @return
	*/
	@GetMapping("/test1")
	public Response test() {
		return Result.success();
	}
}
