package moredev.ldgclass.prod.web.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import moredev.ldgclass.prod.dao.ProdInfoDao;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;

import java.util.Map;

/**
 *
 * @author 李帝光
 * 2025-09-16
 */
@RestController
@RequestMapping("/webmvc/api/prod/info")
public class ProdInfoController {
	@Autowired
	private ProdInfoDao prodInfoDao;
	/**
	* 测试请求
	* @return
	*/
	@PostMapping("/getmo")
	public Response getMoNumber(@RequestBody Map<String, Object> map) throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		Map<String, Object> resMap = prodInfoDao.getMoByLotNo(userPrincipal, map);
		return Result.success(resMap);
	}
}
