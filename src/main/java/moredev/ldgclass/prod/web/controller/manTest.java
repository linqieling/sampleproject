package moredev.ldgclass.prod.web.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import moredev.ldgclass.prod.dao.manTestDao;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;

import java.util.Map;
/**
 *
 * @author 李帝光
 * 2025-09-22
 */
@RestController
@RequestMapping("/webmvc/api/man")
public class manTest {
	@Autowired
	private manTestDao manTestDao;

	/**
	* 测试请求
	* @return
	*/
	@PostMapping("/whatcanisay")
	public Response myTest(@RequestBody Map<String, Object> map) throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		Map<String, Object> resMap = manTestDao.myTest(userPrincipal, map);
		return Result.success(resMap);
	}
}
