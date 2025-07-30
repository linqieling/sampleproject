package moredev.baseinfo.configurationcenter.production.workshop.web.controller;

import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.production.workshop.model.vo.CoAreaVo;
import moredev.baseinfo.configurationcenter.production.workshop.service.CoAreaService;

/**
 * @Description: 车间建模接口
 * @version 1.0
 * @author hqj
 * @date 2022年10月21日 上午11:22:32
 */
@RestController
@RequestMapping("/webmvc/api/configurationCenter/coArea")
public class CoAreaController {
 
	private static final Logger LOGGER = LoggerFactory.getLogger(CoAreaController.class);

	@Autowired
	private CoAreaService coAreaService;

	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@PostMapping("/save")
	@ResponseBody
	public Result save() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			coAreaService.save(data, userPrincipal);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			return Result.fail(ResponseCode.BAD_REQUEST, e.getMessage());
		}

		return Result.success(true);
	}

	@PostMapping("/get")
	@ResponseBody
	public Result get() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		Map<String, Object> map = coAreaService.get(data.optString("id"), userPrincipal);
		return Result.success("success", map);
	}

	
	@PostMapping("/update")
	@ResponseBody
	public Result update() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			coAreaService.update(data, userPrincipal);
			transactionManager.commit(status);
		} catch (Throwable e) {
			transactionManager.rollback(status);
			LOGGER.info("ztf 修改子区域,人员配置",e);
			return Result.fail(ResponseCode.BAD_REQUEST, e.getMessage());
		}

		return Result.success(true);
	}

	@PostMapping("/getCoArea")
	@ResponseBody
	public Result getCoArea() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
//		CoAreaService coAreaService = new CoAreaService();
		CoAreaVo coAreaVo = coAreaService.getCoArea(data.optString("id"), userPrincipal);
		return Result.success("success", coAreaVo);
	}
	
	/**
	 * 
	 * @Title: checkExitPmMoBase 
	 * @author cgc
	 * @date 2023年4月19日上午11:01:41
	 * @Description:判断是否存在已上线的制令单
	 */
	@PostMapping("/checkExitPmMoBase")
	@ResponseBody
	public Result checkExitPmMoBase(@RequestBody Map map) {
		String id = (String) map.get("id");
		Boolean flag = coAreaService.checkExitPmMoBase(id);
		return Result.success("success", flag);
	}
	
	/**
	 *   批量删除前判断是否存在已上线的制令单
	 * @param map
	 * @return
	 */
	@PostMapping("/checkExitPmMoBaseByIds")
	public Result checkExitPmMoBaseByIds(@RequestBody Map<String, List<String>> map) {
		Boolean flag = false;
		List<String> ids = map.get("ids");
		for (String id : ids) {
			flag = coAreaService.checkExitPmMoBase(id);
			if(!flag) {
				break;
			}
		}
		return Result.success("success", flag);
	}
}

