package moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.web.controller;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.model.vo.QmSamplingPlanVo;
import moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.service.QmSamplingPlanService;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年11月4日 下午3:57:51
 */
@RestController
@RequestMapping("/webmvc/api/configurationCenter/samplingPlan")
public class QmSamplingPlanController {
	/**
	 * 
	 * @Description: 获取抽样标准数据
	 * @author hqj
	 * @date 2022年11月4日 下午4:07:15
	 * @return
	 */
	@GetMapping("/get/{id}")
	@ResponseBody
	public QmSamplingPlanVo get(@PathVariable("id") String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		QmSamplingPlanService qmSamplingPlanService = new QmSamplingPlanService();
		QmSamplingPlanVo qmSamplingPlanVo = qmSamplingPlanService.get(id, userPrincipal);

		return qmSamplingPlanVo;
	}

	@PostMapping("/save")
	@ResponseBody
	public Response save() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		QmSamplingPlanService qmSamplingPlanService = new QmSamplingPlanService();
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			qmSamplingPlanService.save(data, userPrincipal);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			return Result.fail(e.getMessage());
		}
		return Result.success();
	}

	@PostMapping("/update")
	@ResponseBody
	public Response update() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		QmSamplingPlanService qmSamplingPlanService = new QmSamplingPlanService();
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			qmSamplingPlanService.update(data, userPrincipal);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			return Result.fail(e.getMessage());
		}
		return Result.success();
	}

	/**
	 * 
	 * @Description: 获取抽样标准数据
	 * @author hqj
	 * @date 2022年11月4日 下午4:07:15
	 * @return
	 */
	@GetMapping("/delete/{id}")
	@ResponseBody
	public Response delete(@PathVariable("id") String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		QmSamplingPlanService qmSamplingPlanService = new QmSamplingPlanService();
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			qmSamplingPlanService.delete(id, userPrincipal);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			return Result.fail(e.getMessage());
		}
		return Result.success();
	}

	/**
	 * 
	 * @Description: 获取抽样标准数据
	 * @author hqj
	 * @date 2022年11月4日 下午4:07:15
	 * @return
	 */
	@PostMapping("/delete")
	@ResponseBody
	public Response deletePost() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		QmSamplingPlanService qmSamplingPlanService = new QmSamplingPlanService();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String ids = data.optString("id");
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			qmSamplingPlanService.deleteArray(ids, userPrincipal);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			return Result.fail(e.getMessage());
		}
		return Result.success();
	}

	@PostMapping("/getSampleCode")
	@ResponseBody
	public Map<String, Object> getSampleCode() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		QmSamplingPlanService qmSamplingPlanService = new QmSamplingPlanService();
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			resultMap = qmSamplingPlanService.getSampleCode(data, userPrincipal);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			resultMap.put("code", "500");
			resultMap.put("msg", ServiceFacade.getMessageSource().getProText("服务器内部错误", "default_module") + ":" + e.toString());
			return resultMap;
		}
		return resultMap;
	}

}

