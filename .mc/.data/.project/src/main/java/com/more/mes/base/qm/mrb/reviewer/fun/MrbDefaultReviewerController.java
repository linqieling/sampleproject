package com.more.mes.base.qm.mrb.reviewer.fun;


import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

import com.more.mes.base.qm.mrb.reviewer.BussReviewer;
import com.more.mes.base.qm.mrb.reviewer.vo.QmMrbAuditUserVo;


import moredev.defaultmodule.mrbitem.model.entity.QmMrbAuditUser;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:54:20
 * @description
 */
@RestController
@RequestMapping("/webmvc/api/qm/mrb")
public class MrbDefaultReviewerController {
	/**
	 * 
	 * @Title: doSaveMRBDefaultReviewer 
	 * @author cgc
	 * @date 2022年11月2日上午9:20:50
	 * @Description:保存该组织的MRB默认评审员列表
	 */
	@PutMapping("/doSaveMRBDefaultReviewer")
	@ResponseBody
	public Object doSaveMrbDefaultReviewer(@RequestBody QmMrbAuditUserVo po ) {
		//数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			
			String dataAuth = userPrincipal.getDataAuth();
			
			BussReviewer.delMrbAuditUser(dataAuth);
			
			List<QmMrbAuditUser> detailList = po.getDetailList();

			BussReviewer.addMrbAuditUser(detailList);
		   //事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage()); 
		}
	    return Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
	}
	
	/**
	 * 
	 * @Title: getQmMrbAuditUserList 
	 * @author cgc
	 * @date 2022年11月1日下午5:02:34
	 * @Description: 获取该组织的默认评审员列表
	 */
	@PostMapping("/getAllReviewer")
	@ResponseBody
	public List<QmMrbAuditUser> getQmMrbAuditUserList() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<QmMrbAuditUser> qmMrbAuditUsers = BussReviewer.queryAllQmMrbAuditUser(dataAuth);
		return qmMrbAuditUsers;
	}
}
