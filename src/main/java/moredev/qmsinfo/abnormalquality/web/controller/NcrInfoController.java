package moredev.qmsinfo.abnormalquality.web.controller;


import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.abnormalquality.dao.BussAbnormalQuality;



@RestController
@RequestMapping("/webmvc/api/abnormalquality/ncrInfo")
public class NcrInfoController {
	@PostMapping("/getNcrInfoDetail")
	@ResponseBody
	public List<Map<String, Object>> getNcrInfoDetail(@RequestBody Map map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String id = (String) map.get("id");
		String dataAuth = userPrincipal.getDataAuth();
		List<Map<String, Object>> coList = BussAbnormalQuality.getNcrInfoDetail(id,dataAuth);
		return coList;
	}
	
	@PostMapping("/getInspectLotCount")
	@ResponseBody
	public boolean getInspectLotCount(@RequestBody Map map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		List<Map<String, Object>> snList = (List<Map<String, Object>>) map.get("detailList");
		String dataAuth = userPrincipal.getDataAuth();
		String inSql = "(";
		for (Map<String, Object> map1 : snList) {
			String proSn = (String) map1.get("proSn");
			Boolean singleFlag = BussAbnormalQuality.getInspectLotCountSingle(proSn, dataAuth);
			if(singleFlag == false) {
				return false;
			}
			inSql = inSql + "'" + proSn + "',";
		}
		inSql = inSql.substring(0,inSql.length()-1);
		inSql = inSql + ") ";
		Boolean flag = BussAbnormalQuality.getInspectLotCount(inSql, dataAuth);
		return flag;
	}
	

	@PostMapping("/doFreeze")
	@ResponseBody
	public Object doFreeze(@RequestBody Map map) {
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			List<Map<String, Object>> snList = (List<Map<String, Object>>) map.get("detailListSelect");
			String dataAuth = userPrincipal.getDataAuth();
			String userId = userPrincipal.getUserId();
			String deptId = userPrincipal.getDeptId();
			for (Map<String, Object> map1 : snList) {
				String proSn = (String) map1.get("proSn");
				BussAbnormalQuality.saveFreezeInfo(proSn, "", "", userId, dataAuth, deptId);
			}
			transactionManager.commit(transactionStatus);
			// 事务提交
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("冻结成功", "default_module"));
	}
}
