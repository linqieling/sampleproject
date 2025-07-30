package moredev.test01.code.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.test01.code.dao.PocInfoPocDao;
import moredev.test01.code.service.PoInfoPocService;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年8月29日 上午9:18:18
 */
@Service
public class PoInfoPocServiceImpl extends BaseServiceImpl<PurchaseOrder> implements PoInfoPocService {

	@Autowired
	private PocInfoPocDao pocInfoPocDao;

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public long countPurchaseOrderByPoDoc(String docNo) {

		return pocInfoPocDao.countPurchaseOrderByPoDoc(docNo);
	}

	@Override
	public void validateReadyNum(List<UpdateFormDomain> domainList) {
		for (UpdateFormDomain updateFormDomain : domainList) {
//			BaseDomain domain = updateFormDomain.getDomain();
			List<? extends UpdateFormDomain> childrens = updateFormDomain.getChildren();
			for (UpdateFormDomain children : childrens) {
				BaseDomain cDomain = children.getDomain();
				if (cDomain instanceof PurchaseOrderDetail) {
					PurchaseOrderDetail pod = (PurchaseOrderDetail) cDomain;
					validateReadyNumWithDt(pod);
				}
			}
		}
	}

	private void validateReadyNumWithDt(PurchaseOrderDetail pod) {
		BigDecimal zero = new BigDecimal("0");
		BigDecimal alreadyNum = pod.getAlreadyNum() == null ? zero : pod.getAlreadyNum();
		BigDecimal readyNum = pod.getReadyNum() == null ? zero : pod.getReadyNum();
		BigDecimal planNum = pod.getPlanNum() == null ? zero : pod.getPlanNum();
		// 行数据存在下达时
		if (null != readyNum) {
			if (planNum.compareTo(alreadyNum.add(readyNum)) < 0) {
				throw new ExtApiException("500",ServiceFacade.getMessageSource().getProText("下达数量超出最大可下达数量", "default_module"));
			}
		}
	}

	@Override
	public void addReceiveDocInfoDt(List<PurchaseOrderDetail> purchaseOrderDetail, PurchaseOrder purchaseOrder,UserPrincipal userPrincipal) {
		List<WmsReceiveItem> receiveItems = new ArrayList<WmsReceiveItem>();
		WmsReceiveDoc wmsReceiveDoc = new WmsReceiveDoc();
		wmsReceiveDoc.setDocNo(purchaseOrder.getPoDoc() + "生成采购入库单");
		AppToolService appToolService = ServiceFacade.getAppToolService();
		appToolService.addSysDefCol(wmsReceiveDoc, userPrincipal);
//		daoSupport.insert(wmsReceiveDoc);
		for (PurchaseOrderDetail pod : purchaseOrderDetail) {
			BigDecimal zero = new BigDecimal("0");
			BigDecimal alreadyNum = pod.getAlreadyNum() == null ? zero : pod.getAlreadyNum();
			BigDecimal readyNum = pod.getReadyNum() == null ? zero : pod.getReadyNum();
			if (null != readyNum && zero.compareTo(readyNum) != 0) {
				pod.setAlreadyNum(alreadyNum.add(readyNum));
				pod.setReadyNum(zero);
				WmsReceiveItem wmsReceiveItem = new WmsReceiveItem();
				wmsReceiveItem.setItemCodeId(pod.getItemCodeId());
				wmsReceiveItem.setReceiveDocId(wmsReceiveDoc.getId());
				wmsReceiveItem.setPlanQty(readyNum);
				appToolService.addSysDefCol(wmsReceiveItem, userPrincipal);
				receiveItems.add(wmsReceiveItem);
			}
		}
		if (receiveItems.size() > 0) {
			daoSupport.insert(wmsReceiveDoc);
			daoSupport.insertBatch(receiveItems);
		} else {
			throw new ExtApiException("500",ServiceFacade.getMessageSource().getProText("未输入正确的下达数量，无法正确下达", "default_module"));
		}
	}

	@Override
	public void addReceiveDocInfo(List<? extends UpdateFormDomain> childrens, PurchaseOrder purchaseOrder,
			UserPrincipal userPrincipal) {
		List<PurchaseOrderDetail> purchaseOrderDetail = new ArrayList<PurchaseOrderDetail>();
		for (UpdateFormDomain updateFormDomain : childrens) {
			BaseDomain domain = updateFormDomain.getDomain();
			purchaseOrderDetail.add((PurchaseOrderDetail) domain);
		}
		addReceiveDocInfoDt(purchaseOrderDetail, purchaseOrder,userPrincipal);
	}

	@Override
	public void validateReadyNumDt(List<PurchaseOrderDetail> purchaseOrderDetails) {
		for (PurchaseOrderDetail purchaseOrderDetail : purchaseOrderDetails) {
			validateReadyNumWithDt(purchaseOrderDetail);
		}
	}

//	@Override
//	public void addReceiveDocInfo(PurchaseOrderDetail purchaseOrderDetail) {
////		PurchaseOrderDetail pod = (PurchaseOrderDetail) cDomain;
////		BigDecimal zero = new BigDecimal("0");
////		BigDecimal alreadyNum = pod.getAlreadyNum() == null ? zero : pod.getAlreadyNum();
////		BigDecimal readyNum = pod.getReadyNum() == null ? zero : pod.getReadyNum();
////		BigDecimal planNum = pod.getPlanNum() == null ? zero : pod.getPlanNum();
//	}
}

