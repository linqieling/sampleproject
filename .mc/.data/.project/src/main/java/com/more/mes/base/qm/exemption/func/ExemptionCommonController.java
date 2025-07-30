package com.more.mes.base.qm.exemption.func;

import java.util.Date;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
import com.more.mes.base.qm.exemption.BussExemption;
import com.more.mes.base.qm.exemption.vo.QmMaterialVo;

import moredev.defaultmodule.exemption.model.entity.QmExemptionInfo;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月17日 上午11:10:34
 * @description
 */
@RestController
@RequestMapping("/webmvc/api/qm/exemption")
public class ExemptionCommonController {
	private static final Logger LOGGER = LoggerFactory.getLogger(ExemptionCommonController.class);
	
	/**
	 * 
	 * @Title: qmExemptionInfo 
	 * @author cgc
	 * @date 2022年10月31日下午8:20:25
	 * @Description:根据id查找免检配置信息
	 */
	@GetMapping("/info/{exemId}")
	@ResponseBody
    public QmExemptionInfo qmExemptionInfo(@PathVariable("exemId") String exemId) {
        return BussExemption.queryExemptionInfoById(exemId);
	}
	
	/**
	 * 
	 * @Title: getMateriaNameAndItemSpec 
	 * @author cgc
	 * @date 2022年10月31日下午8:20:49
	 * @Description:根据id查询物料的名称和规格
	 */
	@PostMapping("/getMaterialInfo")
	@ResponseBody
	public QmMaterialVo getMateriaNameAndItemSpec(@RequestBody Map<String,Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<String> materiaCodes = (List<String>) map.get("materiaCode");
		String materiaCode = materiaCodes.get(0);
		QmMaterialVo qmMaterialVo = BussExemption.getQmMaterialVo(materiaCode, dataAuth);
		return qmMaterialVo;
		
	}
	
	/**
	 * 
	 * @Title: doRevoke 
	 * @author cgc
	 * @date 2022年10月31日下午8:21:26
	 * @Description: 免检配置的撤销功能
	 */
	@PutMapping("/doRevoke")
	@ResponseBody
	public Object doRevoke(@RequestBody QmExemptionInfo exemptionInfo ) {
		//数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
			//更新
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			QmExemptionInfo qmInfo = BussExemption.showExemptionInfoById(exemptionInfo.getId());
			qmInfo.setIsCancel("1");
			qmInfo.setCancelUser(userPrincipal.getUserId());
			qmInfo.setCancelTime(new Date());
			qmInfo.setCancelReason(exemptionInfo.getCancelReason());
			BussExemption.updateForDoRevoke(qmInfo);
			// 事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("撤销成功", "default_module"));
	}
	
	/**
	 * 
	 * @Title: doReset 
	 * @author cgc
	 * @date 2022年10月31日下午8:21:49
	 * @Description:免检配置的重置功能,将组建还原回未保存修改前的值
	 */
	@PutMapping("/doReset")
	@ResponseBody
	public Object doReset(@RequestBody QmExemptionInfo exemptionInfo ) {
		//数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
			//采购单更新
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			QmExemptionInfo qmInfo = BussExemption.showExemptionInfoById(exemptionInfo.getId());
			BussExemption.updateForDoRevoke(qmInfo);
			// 事务提交
			transactionManager.commit(transactionStatus);
			
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
	
	    return Result.success(ServiceFacade.getMessageSource().getProText("撤销成功", "default_module"));
	}
}
