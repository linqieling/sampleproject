package moredev.test01.code.dao.impl;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.test01.code.dao.PocInfoPocDao;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年8月29日 上午9:19:37
 */
@Repository
public class PocInfoPocDaoImpl extends BaseDaoImpl<PurchaseOrder> implements PocInfoPocDao {

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public long countPurchaseOrderByPoDoc(String docNo) {
		IWrapper<PurchaseOrder> qWrapper = WrapperBuilder.create(PurchaseOrder.class);
		qWrapper.eq(PurchaseOrder::getPoDoc, docNo);
		return daoSupport.count(qWrapper);
	}

}

