package com.more.mes.base.wms.scrap.func;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.wms.scrap.ScrapDetail;
import com.more.buss.db.wms.scrap.ScrapDoc;
import com.more.buss.db.wms.scrap.vo.ScrapDetailVo;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.scrap.BussScrap;

/**
 * 
 * @ClassName: ScrapDocCommonContorller
 * @Description: 报废管理接口类
 * @author wangxiang
 * @date 2022-10-27 04:34:16
 */
@RestController
@RequestMapping("/webmvc/api/wms/scrap")
public class ScrapDocCommonContorller {
	

	/**
	 * 
	 * @MethodName: InitiateAudit
	 * @Description: 发起审核
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2022-10-27 04:36:41
	 */
	@PutMapping("/initiateAudit/{id}")
	@ResponseBody
	public Object InitiateAudit(@PathVariable("id") String id) {
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			// 获取报废单信息
			ScrapDoc doc = BussScrap.GetScrapDocInfo(id);
			if (!"2".equals(doc.getDocStatus())) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("当前报废单状态不支持发起审核","default_module"));
			}
			doc.setDocStatus("3");// 发起审核状态
			doc.setEditTime(new Date());
			doc.setEditUser(userPrincipal.getUserId());
			transactionStatus = transactionManager.getTransaction();
			// 数据更新
			BussScrap.UpdateScrapDocInfo(doc);
			// 事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("发起审核成功","default_module"));
	}
	
	/**
	 * 
	 * @MethodName: InitiateAudit
	 * @Description: 发起审核
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2022-10-27 04:36:41
	 */
	@PutMapping("/audit/{id}")
	@ResponseBody
	public Object audit(@PathVariable("id") String id,@RequestBody Map paramMap) {
		//是否通过
		String isPass  = (String)paramMap.get("isPass");
		//审批备注
		String auditMemo = (String)paramMap.get("auditMemo");
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		BussScrap bussScrap = new BussScrap();
		try {
			//获取报废单信息
			ScrapDoc doc = BussScrap.GetScrapDocInfo(id);
			if(!"3".equals(doc.getDocStatus())) {
				return	Result.fail(ServiceFacade.getMessageSource().getProText("当前报废单状态不支持发起审核","default_module"));
			}
			List<ScrapDetail> scrapDetailList = BussScrap.getScrapDetailList(doc.getId());
			List<String> itemSnList = new ArrayList<String>();
			for (int i = 0; i < scrapDetailList.size(); i++) {
				ScrapDetail scrapDetail = scrapDetailList.get(i);
				itemSnList.add(scrapDetail.getItemSn());
			}

			transactionStatus = transactionManager.getTransaction();
			if("pass".equals(isPass)) {
				// 审核通过状态
				doc.setDocStatus("4");
				String whId = doc.getWhId();
				// 修改库存表中仓库字段数据 同时将物料状态改为报废
				// bug：39929，报废的同时，库区与库位需更新为空
				BussScrap.updateWmsStockWhId(scrapDetailList, whId);
				// MSD信息置为报废
				bussScrap.updateMsdInfoStatus(itemSnList, doc, userPrincipal, "6");
			}else if("fail".equals(isPass)) {
				// 审核不通过状态
				doc.setDocStatus("5");
				// 审核不通过将对应物料更改为在库状态
				bussScrap.updateScrapDtStatus(itemSnList, doc.getDataAuth(), "2");
				// MSD信息置为密封状态
				bussScrap.updateMsdInfoStatus(itemSnList, doc, userPrincipal, "2");
			}
			doc.setAuditMemo(auditMemo);
			doc.setAuditEmp(userPrincipal.getUserId());
			doc.setAuditTime(new Date());
			//数据更新
			BussScrap.UpdateScrapDocInfo(doc);
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage()); 
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("审核成功","default_module"));
	}
	
	
	/**
	 * 
	 * @MethodName: loadScrapDoc
	 * @Description: 加载报废单
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2023-01-13 09:28:51
	 */
	@GetMapping("/loadScraDoc/{id}")
	@ResponseBody
	public Object loadScrapDoc(@PathVariable("id") String id) {
		Map<String,Object> resMap = new HashMap<String,Object>(4);
		//获取报废单信息
		ScrapDoc doc = BussScrap.GetScrapDocInfo(id);
		//获取报废单明细
		List<ScrapDetailVo> detailList = BussScrap.GetScrapDetailVoList(id);
		resMap.put("doc", doc);
		resMap.put("detailList", detailList);
		return Result.success(ServiceFacade.getMessageSource().getProText("加载报废单成功","default_module"), resMap);
	}
}
