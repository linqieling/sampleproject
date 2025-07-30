package moredev.supplychain.supply.sched.task.jobx;

import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;


public class BaseInfoDao {
	public static CoItem getItem(String itemCode, String dataAuth) {
		String selectSql = "SELECT T.*  FROM  T_CO_ITEM T  WHERE T.Item_code =? AND t.DATA_AUTH =? and rownum = '1'";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.queryForBean(selectSql, new Object[] { itemCode, dataAuth }, CoItem.class);
	}
	
	public static CoSupplier getSupplierIdbySuCode(String supplierCode,String dataAuth) {
		String selectSql = "select T.* from T_CO_SUPPLIER T where supplier_code = ? AND t.DATA_AUTH =? and rownum = '1'";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.queryForBean(selectSql, new Object[] { supplierCode,dataAuth }, CoSupplier.class);
	}
}
