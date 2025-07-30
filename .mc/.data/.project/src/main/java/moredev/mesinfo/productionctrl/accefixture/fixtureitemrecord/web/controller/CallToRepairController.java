package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
/**
 *
 * @author 杨林馀
 * 2023-05-18
 */
@RestController
@RequestMapping("/webmvc/api/")
public class  CallToRepairController{
	/**
	* 测试请求
	* @return
	*/
	@GetMapping("/test")
	public Response test() {
		return Result.success();
	}
}
