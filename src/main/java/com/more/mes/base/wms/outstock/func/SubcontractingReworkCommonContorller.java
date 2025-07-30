package com.more.mes.base.wms.outstock.func;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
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
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.doctype.BussDocType;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.base.wms.wmsstock.BussWmsStock;

import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import net.bytebuddy.asm.Advice.This;

/**
 * 
 * @ClassName: SubcontractingReworkCommonContorller
 * @Description: 委外返修服务接口
 * @author wangxiang
 * @date 2022-10-19 09:02:34
 */
@RestController
@RequestMapping("/webmvc/api/wms/outstock/subcontractingRework")
public class SubcontractingReworkCommonContorller {
	
	private Logger logging = LoggerFactory.getLogger(This.class);	
	
	/**
	 * 
	 * @MethodName: close
	 * @Description: 关结
	 * @author wangxiang
	 * @param docNo
	 * @return Object
	 * @date 2022-10-18 10:25:03
	 */
	@PutMapping("/close/{docNo}")
	@ResponseBody
	public Object close(@PathVariable("docNo") String docNo) {
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		//组织机构
		String dataAuth = userPrincipal.getDataAuth();
		//交接标识  默认不交接
		String isHandover = "N";
		// 收发类型是否交接
		List<WmsDocDispatchType> disList = new ArrayList<WmsDocDispatchType>(); 
		 // 单据类型是否交接
		List<WmsDocType> dList =  new ArrayList<WmsDocType>();
		try {
			transactionStatus = transactionManager.getTransaction();
			//出库单信息
			WmsOutstockDoc doc = BussOutStock.getOutStockDoc(docNo, dataAuth);
			if("3".equals(doc.getDocStatus())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("出库单已关结", "default_module")); 
			}
			//收发类型
			String dispatchSn = doc.getDispatchSn();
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
			BussOutStock.closeOutStockDocById(doc.getId());
			BussWmsStock.updateSoctInfoStatus(doc.getDocNo(), userPrincipal.getDataAuth(), "2","docNo");
			transactionManager.commit(transactionStatus);
		}catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			logging.error(e.getMessage());
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage()); 
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("关结成功", "default_module"));
	}

}
