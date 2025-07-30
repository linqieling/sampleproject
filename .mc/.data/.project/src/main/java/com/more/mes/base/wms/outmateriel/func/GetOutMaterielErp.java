package com.more.mes.base.wms.outmateriel.func;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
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

import net.bytebuddy.asm.Advice.This;

@RestController
@RequestMapping("/webmvc/api/wms/outMateriel")
public class GetOutMaterielErp {
	
	private Logger logging = LoggerFactory.getLogger(This.class);	
	
	/**
	 * 
	 * @MethodName: syncErp
	 * @Description: 同步ERP生产领料单
	 * @param id
	 * @return Object
	 * @date 2022年9月15日 15点35分
	 */
	@PutMapping("/sync/{id}")
	@ResponseBody
	public Object syncErp(@PathVariable("id") String id) {
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String userId = "";
			if (userPrincipal != null) {
				userId = userPrincipal.getUserId();
			}

			
			transactionStatus = transactionManager.getTransaction();
			// TODO update语句
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			logging.error("生产领料回传失败:"+this.getClass(),e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("生产领料回传失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("回传成功", "default_module"));
	}

}
