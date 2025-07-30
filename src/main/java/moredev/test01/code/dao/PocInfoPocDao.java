package moredev.test01.code.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年8月29日 上午9:18:50
 */
public interface PocInfoPocDao extends BaseDao<PurchaseOrder> {

	long countPurchaseOrderByPoDoc(String docNo);

}

