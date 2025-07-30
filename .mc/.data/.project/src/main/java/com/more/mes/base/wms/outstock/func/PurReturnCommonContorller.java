package com.more.mes.base.wms.outstock.func;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.doctype.BussDocType;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.base.wms.wmsstock.BussWmsStock;
import com.more.mes.scm.ItemScmSync;

import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import net.bytebuddy.asm.Advice.This;

/**
 * 
 * @ClassName: PurReturnCommonContorller
 * @Description: 采购退料服务接口
 * @author wangxiang
 * @date 2022-10-17 07:44:25
 */
@RestController
@RequestMapping("/webmvc/api/wms/outstock/return")
public class PurReturnCommonContorller {
	
	private Logger logging = LoggerFactory.getLogger(This.class);	
	/**
	 * 
	 * @MethodName: closeOutstockDoc
	 * @Description: 关结出库单
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2022-10-13 03:40:05
	 */
	@PutMapping("/close/{id}")
	@ResponseBody
	public Object closeOutstockDoc(@PathVariable("id") String id){
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		// 收发类型是否交接
		List<WmsDocDispatchType> disList = new ArrayList<WmsDocDispatchType>(); 
		// 单据类型是否交接
		List<WmsDocType> dList =  new ArrayList<WmsDocType>(); 
		//交接标志
		String isHandover = "N";
		try {
			transactionStatus = transactionManager.getTransaction();
			//获取当前出库单
			WmsOutstockDoc doc = BussOutStock.getWmsOutStockDocById(id);
			if("3".equals(doc.getDocStatus())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("出库单已关结", "default_module")); 
			}
			//收发类型
			String dispatchSn = doc.getDispatchSn();
			//单据类型交接
			String docType = doc.getDocType();
			//有收发类型
			if(StrKit.isNotBlank(dispatchSn)) {
				disList = BussDocType.getIsHandover(dispatchSn, userPrincipal.getDataAuth());
				if (disList != null && disList.size() > 0) {
					if (StrKit.isNotBlank(disList.get(0).getIsHandover()) && 
							disList.get(0).getIsHandover().equals("Y")) {
						isHandover = "Y";
					}
				}
			}else {//无收发类型
				dList= BussDocType.getDocIsHandover(dispatchSn,userPrincipal.getDataAuth());
				if (dList != null && dList.size() > 0) {
					if (StrKit.isNotBlank(dList.get(0).getIsHandover()) && 
							dList.get(0).getIsHandover().equals("Y")) {
						isHandover = "Y";
					}
				}
			}
			//如需交接
			if("Y".equals(isHandover)) {
				//如果交接则判断当前单据的物料是否还在库存中，若存在则提示“物料未交接，不允许关结”
				Map<String,Object> map = BussWmsStock.getStockInfo( doc.getDocNo(),userPrincipal.getDataAuth());
				if (!"1".equals(doc.getDocStatus())) {
					if (!("0").equals(map.get("CNUM").toString())) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("物料未交接，不允许关结", "default_module")); 
					}
				}
			}
			//关结操作
			BussOutStock.closeOutStockDocById(id);
			BussWmsStock.updateSoctInfoStatus(doc.getDocNo(), userPrincipal.getDataAuth(), "2","docNo");
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			logging.error(e.getMessage());
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("异常,关结失败", "default_module")); 
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("关结成功", "default_module"));
	}
	
	
	/**
	 * 
	 * @MethodName: erpOutstockDoc
	 * @Description: 回传
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2022-10-13 03:39:59
	 */
	@PutMapping("/erp/{id}")
	@ResponseBody
	public Object erpOutstockDoc(@PathVariable("id") String id,@RequestBody Map paramMap){
//		
//		String type  = (String)paramMap.get("type");
//		String docType  = (String)paramMap.get("docType");
//		
		
		ItemScmSync pp = new ItemScmSync();
		try {
			pp.execute(null);
		} catch (JobExecutionException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return Result.success(ServiceFacade.getMessageSource().getProText("回传成功", "default_module")); 
	}
	
	
	/**
	 * 
	 * @MethodName: queryPoDetailByOutId
	 * @Description: 获取采购单相关数据(接收数量、计划数量等)
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2022-12-27 15:07:40
	 */
	@PutMapping("/poDetail/{id}")
	@ResponseBody
	public Object queryPoDetailByOutId(@PathVariable("id") String id){
		
		
		List<Map<String,Object>> mapList = BussOutStock.queryPoDetailByOutId(id);
		
		return mapList; 
	}
}
