package moredev.suhclass.initialwarehousing.web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
/**
 *
 * @author 林茄玲
 * 2025-07-09
 */
@RestController
@RequestMapping("/webmvc/api/print")
public class WmsData {
	/**
	* 测试请求
	* @return
	*/
	@GetMapping("/wmsData")
	public Response wmsData() {
		return Result.success();
	}
}
