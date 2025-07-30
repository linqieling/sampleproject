package com.more.mes.base.wms.receive.func;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.doctype.BussDocType;
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.common.utils.exception.N2MachineException;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * @Title 完工入库按钮操作类
 * @Description 完工入库按钮操作类
 * @ClassName WipCompletionCommonController
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-11-04 yuqian 创建类
 */
@RestController
@RequestMapping("/webmvc/api/wms/wipCompletionCommon")
public class WipCompletionCommonController {
	private final Log log = LogFactory.getLog(this.getClass());
	/**
	* 测试请求
	* @return
	*/
	@GetMapping("/test")
	public Response test() {
		return Result.success();
	}
	
	/**
	 * 
	 * @MethodName: closeReceiveDoc
	 * @Description: 关结入库单
	 * @author yuqian
	 * @param id
	 * @return Object
	 * @date 2022-11-04 05:53:02
	 */
	@PutMapping("/close/{id}")
	@ResponseBody
	public Object closeReceiveDoc(@PathVariable("id") String delDoc){
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			// 权限
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String dataAuth = userPrincipal.getDataAuth();
			// 获取当前入库单
			WmsReceiveDoc doc = BussReceive.getWmsReceiveDocById(delDoc);
			List<WmsReceiveItem> docList = BussReceive.getWmsReceiveItemListByDocId(delDoc);
			List<WmsDocDispatchType> disList = new ArrayList<WmsDocDispatchType>(); // 收发类型是否交接
			List<WmsDocType> dList =  new ArrayList<WmsDocType>(); // 单据类型是否交接
			String status = null;
			String isHandover = "N";
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport()
					.getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			// 判断是否交接
			status = doc.getDocStatus();
			if (docList != null && docList.size() > 0) {
				if (StringUtils.isNotBlank(doc.getDispatchSn())) { // 有收发类型
					disList = BussDocType.getIsHandover(doc.getDispatchSn(), dataAuth);
					if (disList != null && disList.size() > 0) {
						if (StringUtils.isNotBlank(disList.get(0).getIsHandover())
								&& disList.get(0).getIsHandover().equals("Y")) {
							isHandover = "Y";
						}
					}
				} else { // 没有收发类型
					dList = BussDocType.getDocIsHandover(doc.getDocType(), dataAuth);
					if (dList != null && dList.size() > 0) {
						if (StringUtils.isNotBlank(dList.get(0).getIsHandover())
								&& dList.get(0).getIsHandover().equals("Y")) {
							isHandover = "Y";
						}
					}
				}
			}

			for (WmsReceiveItem receiveItem : docList) {
				if (isHandover.equals("Y")) {
					int allMap = BussReceive.getItemSnCount(receiveItem.getId(), dataAuth);
					int map = BussReceive.getIsHandOver(receiveItem.getId(), dataAuth);
					if (!status.equals("1")) {
						if (map == 0 || (map != 0 && map != allMap)) {
							throw new N2MachineException("物料未交接，不允许关结");
						}
					}
				}
				String docNo = "";
				if (StringUtils.isNotBlank(receiveItem.getDocNo())) {
					docNo = receiveItem.getDocNo();
				}
				BussReceive.closePoReceive(doc.getId(), dataAuth);
				// BussWmsStock.updateReceiveSoctInfoStatus(doc.getId(), dataAuth, "2");
			}
			transactionManager.commit(transactionStatus);
			return Result.success("关结成功");
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			e.printStackTrace();
			log.error(e);
			return Result.fail("关结失败");
		}
	}
}
