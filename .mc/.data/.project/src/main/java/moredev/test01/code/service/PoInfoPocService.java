package moredev.test01.code.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.service.BaseService;

import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年8月29日 上午9:17:32
 */
@Service
public interface PoInfoPocService extends BaseService<PurchaseOrder> {

	long countPurchaseOrderByPoDoc(String docNo);

	void validateReadyNum(List<UpdateFormDomain> domainList);

	void validateReadyNumDt(List<PurchaseOrderDetail> purchaseOrderDetails);

	void addReceiveDocInfoDt(List<PurchaseOrderDetail> purchaseOrderDetail, PurchaseOrder purchaseOrder,
			UserPrincipal userPrincipal);

	void addReceiveDocInfo(List<? extends UpdateFormDomain> childrens, PurchaseOrder purchaseOrder,
			UserPrincipal userPrincipal);

}

