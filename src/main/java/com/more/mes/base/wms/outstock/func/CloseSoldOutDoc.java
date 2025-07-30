package com.more.mes.base.wms.outstock.func;

import java.util.ArrayList;
import java.util.HashMap;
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
import com.more.mes.base.wms.outmateriel.BussOutMateriel;
import com.more.mes.base.wms.wmsstock.BussWmsStock;

import net.bytebuddy.asm.Advice.This;

@RestController
@RequestMapping("/webmvc/api/wms/soldOut")
public class CloseSoldOutDoc {
	
	
	private Logger logging = LoggerFactory.getLogger(This.class);	

	/**
	 * 
	 * @MethodName: closeOutMateriel
	 * @Description: 关结销售发货单
	 * @param id
	 * @return Object
	 * @date 2022年9月15日 15点35分
	 */
	@PutMapping("/close/{id}")
	@ResponseBody
	public Object closeOutMateriel(@PathVariable("id") String id) {
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String userId = "";
			if (userPrincipal != null) {
				userId = userPrincipal.getUserId();
			}

			List<Map<String, Object>> docItemList = BussOutMateriel.getOutstockItemId(id);
			Map<String, Object> docMap = new HashMap<String, Object>();
			String delId = "";// 需要删除的id
			if (docItemList != null && docItemList.size() > 0) {
				int dNum = docItemList.size();
				for (int j = 0; j < dNum; j++) {
					docMap = docItemList.get(j);
					if (j == 0) {
						delId = StrKit.toString(docMap.get("ID"));
					} else {
						delId = delId + "," + docMap.get("ID");
					}
				}
			}

			String[] strArray = delId.split(",");
			List<Map<String, Object>> itemList = null;
			List<Map<String, Object>> docList = null;
			List<Map<String, Object>> docLists = null;
			List<WmsDocDispatchType> disList = new ArrayList<WmsDocDispatchType>(); // 收发类型是否交接
			List<WmsDocType> dList =  new ArrayList<WmsDocType>(); // 单据类型是否交接
			String docNum = null;
			String dataAuth = null;
			String status = null;
			String isHandover = "N";
			// 判断是否交接
			int sNum = strArray.length;
			for (int i = 0; i < sNum; i++) {
				// 根据id获取单据号
				itemList = BussOutMateriel.getOutstockItemDoc(strArray[i]);

				if (itemList != null && itemList.size() > 0) {
					if (StrKit.isNotBlank(itemList.get(0).get("DOC_NO"))) {
						docNum = (String) itemList.get(0).get("DOC_NO");
						dataAuth = (String) itemList.get(0).get("DATA_AUTH");
					}
				}

				docLists = BussOutMateriel.getOutDocStatus(docNum, dataAuth);
				if (docLists != null && docLists.size() > 0) {
					if (StrKit.isNotBlank(docLists.get(0).get("DOC_STATUS"))) {
						status = (String) docLists.get(0).get("DOC_STATUS");
					}
				}
				docList = BussOutMateriel.getOutDocType(docNum, dataAuth);
				if (docList != null && docList.size() > 0) {
					if (StrKit.isNotBlank(docList.get(0).get("DISPATCH_SN"))) { // 有收发类型
						disList = BussDocType.getIsHandover(StrKit.toString(docList.get(0).get("DISPATCH_SN")),
								dataAuth);
						if (disList != null && disList.size() > 0) {
							if (StrKit.isNotBlank(disList.get(0).getIsHandover()) && 
									disList.get(0).getIsHandover().equals("Y")) {
								isHandover = "Y";
							}
						}
					} else { // 没有收发类型
						dList = BussDocType.getDocIsHandover(StrKit.toString(docList.get(0).get("DOC_TYPE")), dataAuth);
						if (dList != null && dList.size() > 0) {
							if (StrKit.isNotBlank(dList.get(0).getIsHandover()) && 
									dList.get(0).getIsHandover().equals("Y")) {
								isHandover = "Y";
							}
						}
					}
				}
			}
			// 如果交接则判断当前单据的物料是否还在库存中，若存在则提示“物料未交接，不允许关结”
			if (isHandover.equals("Y")) {
				Map<String, Object> map = BussWmsStock.getStockInfo(dataAuth, docNum);
				if (!status.equals("1")) {
					if (!StrKit.toString(map.get("CNUM")).equals("0")) {
						return Result.success(ServiceFacade.getMessageSource().getProText("物料未交接，不允许关结", "default_module"));

					}
				}
			}
			// 20200616 csj 单据亮灯状态下不允许关结
			/*boolean flag = BussOutStock.isDocLight(docNum, dataAuth);
			if (flag == true) {
				return Result.success(ServiceFacade.getMessageSource().getProText("单据亮灯状态下不允许关结", "default_module"));
			}*/
			transactionStatus = transactionManager.getTransaction();
			int num = strArray.length;
			for (int i = 0; i < num; i++) {
				itemList = BussOutMateriel.getOutstockItemDoc(strArray[i]);
				if (itemList != null && itemList.size() > 0) {
					if (StrKit.isNotBlank(itemList.get(0).get("DOC_NO"))) {
						docNum = (String) itemList.get(0).get("DOC_NO");
					}
				}

				BussOutMateriel.finishOtherDoc(docNum, dataAuth, userId);
				BussOutMateriel.closeOutstockItem(docNum, dataAuth, userId);
				BussWmsStock.updateSoctInfoStatus(dataAuth, strArray[i], "2");
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			logging.error("销售发货关结失败:"+this.getClass(),e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("销售发货关结失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("关结成功", "default_module"));
	}

}
