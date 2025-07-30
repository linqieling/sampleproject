package moredev.datacenter.warehousedata.dao;

import java.util.List;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;

public interface IStockInfoDao extends BaseDao<WmsStockInfo> {

	String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCode, String lot, String customer, String itemCodeId, String loginName, String mLang);

	List<WmsBackupMatCmd> getcmdList(String docNo, String dataAuth);
}

