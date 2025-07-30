package moredev.wmsinfo.purchasemanagement.web.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.common.barcode.GetSnService;

import moredev.wmsinfo.purchasemanagement.dao.BussPurchase;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import moredev.wmsinfo.purchasemanagement.model.vo.PurchaseOrderVo;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;


/**
 * 
 * @ClassName: PurchaseOrderCommonController
 * @Description: 采购管理MVC通用接口
 * @author wangxiang
 * @date 2022-12-05 10:14:03
 */
@RestController
@RequestMapping("/webmvc/api/wms/po")
public class PurchaseOrderCommonController {
	
	
	private static final Logger LOGGER = LoggerFactory.getLogger(PurchaseOrderCommonController.class);


	/**
	 * 
	 * @MethodName: queryPoInfo
	 * @Description: 获取采购单信息
	 * @author wangxiang
	 * @param poId
	 * @return PurchaseOrderVo
	 * @date 2022-09-06 02:32:25
	 */
	@GetMapping("/info/{poId}")
	@ResponseBody
	public PurchaseOrderVo queryPoInfo(@PathVariable("poId") String poId) {

		return BussPurchase.queryPoInfoById(poId);
	}

	/**
	 * 
	 * @MethodName: queryDocDispatchTypeList
	 * @Description: 获取收发类型数据
	 * @author wangxiang
	 * @return List<WmsDocDispatchType>
	 * @date 2022-09-15 04:04:25
	 */
	@GetMapping("/dispatch")
	@ResponseBody
	public List<WmsDocDispatchType> queryDocDispatchTypeList() {
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

//		BussPurchase buss = new BussPurchase();

		return BussPurchase.queryDocDispatchTypeList(userPrincipal.getDataAuth());
	}

	/**
	 * 
	 * @MethodName: doPurchaseOrderReady
	 * @Description: 计划下达
	 * @author wangxiang
	 * @param po void
	 * @date 2022-09-06 03:42:16
	 */
	@PutMapping("/doPurchaseOrderReady")
	@ResponseBody
	public Object doPurchaseOrderReady(@RequestBody PurchaseOrderVo po) {
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		// 入库单
		WmsReceiveDoc receiveDoc = null;
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			GetSnService gss = new GetSnService();
			String docNo = gss.getSnForDocNum("DJ02", "", userPrincipal.getUserId(), userPrincipal.getDataAuth());
			
			if(StrKit.containsIgnoreCase(docNo,"NG")) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("生成单号规则配置异常:", "default_module")+docNo); 
			}
			
			receiveDoc = new WmsReceiveDoc();
			// 入库单号
			receiveDoc.setDocNo(docNo);
			receiveDoc.setDocType("DJ02");
			receiveDoc.setDocStatus("1");
			receiveDoc.setDocSource("1");
			receiveDoc.setDispatchSn("");
			receiveDoc.setIsUrgent("N");
			receiveDoc.setIsUploadErp("N");
			receiveDoc.setPlanReceiveDate(po.getArrivalTime());
		    receiveDoc.setSupplierId(po.getSupplierId());
			receiveDoc.setMemo(po.getMemo());
			receiveDoc.setDataAuth(userPrincipal.getDataAuth());
			receiveDoc.setCreateUser(userPrincipal.getUserId());
			receiveDoc.setCreateTime(new Date());
			receiveDoc.setId(IdKit.fastSimpleUUID());

			List<WmsReceiveItem> receiveItemList = new ArrayList<WmsReceiveItem>();
			// 入库明细
			for (int i = 0; i < po.getDetailList().size(); i++) {
				// 采购明细
				PurchaseOrderDetail poDetail = po.getDetailList().get(i);
				//验证下达数量 是否超额    下达数量 <= 计划数量 - 已下达数量
				int alreadyNum = BussReceive.queryAlreadyNumByPoDetailId(poDetail.getId());
				//计划数量
				BigDecimal planNum = poDetail.getPlanNum();
				//本次下达数量
				BigDecimal readyNum = poDetail.getReadyNum();
				
				if(!NumberKit.isGreaterOrEqual(planNum,NumberKit.add(alreadyNum,readyNum))) {
					 throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("下达数量大于可下达数量", "default_module"));
				}
				// 入库明细
				WmsReceiveItem receiveItem = new WmsReceiveItem();
				receiveItem.setDocNo(receiveDoc.getDocNo());
				receiveItem.setReceiveDocId(receiveDoc.getId());
				receiveItem.setStatus("1");
				// 采购单号
				receiveItem.setConnectDoc(po.getPoDoc());
				receiveItem.setDataAuth(userPrincipal.getDataAuth());
				receiveItem.setCreateUser(userPrincipal.getUserId());
				receiveItem.setCreateTime(new Date());
				receiveItem.setId(IdKit.fastSimpleUUID());
				// 业务数据
				//物料ID
				receiveItem.setItemCodeId(poDetail.getItemCodeId());
				// 项次
				receiveItem.setItemSeq(poDetail.getItemSeq());
				// 计划入库量（采购计划下达量）
				receiveItem.setPlanQty(poDetail.getReadyNum());
				// 备注
				receiveItem.setMemo(poDetail.getMemo());
				//仓库ID
				receiveItem.setWhId(poDetail.getWhId());
				receiveItem.setPoDetailId(poDetail.getId());
				// 数量 >0 才保存
				if (receiveItem.getPlanQty().compareTo(new BigDecimal(0)) > 0) {
					receiveItemList.add(receiveItem);
					
					//保存采购明细数据 2023.10.20
					PurchaseOrderDetail poDetailTmp = new PurchaseOrderDetail();
					poDetailTmp.setId(poDetail.getId());
					poDetailTmp.setAlreadyNum(poDetail.getAlreadyNum().add(poDetail.getReadyNum()));
					poDetailTmp.setPlanNum(poDetail.getPlanNum());
//					poDetailTmp.setReadyNum(poDetail.getReadyNum());
					ServiceFacade.getDaoSupport().update(poDetailTmp);
				}
			}
			;
			// 没有下达数量
			if (receiveItemList.size() == 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("本次操作没有提交下达数量", "default_module"));
			}
			// 入库数据保存
			BussReceive.addReceiveDoc(receiveDoc, receiveItemList);
			// 采购单更新
			PurchaseOrder poInfo = new PurchaseOrder();
			poInfo.setId(po.getId());
			poInfo.setArrivalTime(po.getArrivalTime());
			poInfo.setMemo(po.getMemo());
			poInfo.setStatus("2");
			BussPurchase.updateForDoReceive(poInfo);
			// 事务提交
			transactionManager.commit(transactionStatus);
		} catch (Throwable  e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			LOGGER.info(e.getMessage());
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("计划下达成功,生成入库单:", "default_module")+receiveDoc.getDocNo());
	}

}
