package moredev.datacenter.warehousedata.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;

@Repository
public class StockInfoDaoImpl extends BaseDaoImpl<WmsStockInfo> implements IStockInfoDao {

	@Override
	public String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCode, String lot, String customer, String itemCodeId, String loginName, String mLang) {
		// TODO Auto-generated method stub
		Map<String, Object> inArgIndexValueMap = new HashMap<String, Object>();
		inArgIndexValueMap.put("M_DATA_AUTH", dataAuth);
		inArgIndexValueMap.put("M_DOC_NO", docNo);
		inArgIndexValueMap.put("M_WH_ID", whCode);
		inArgIndexValueMap.put("M_STORAGE_ID", storageSn);
		inArgIndexValueMap.put("M_SN", sn);
		inArgIndexValueMap.put("M_ITEM_CODE", itemCode);
		inArgIndexValueMap.put("M_ITEM_CODE_ID", itemCodeId);
		inArgIndexValueMap.put("M_LOT", lot);
		inArgIndexValueMap.put("M_CUSTOMER", customer);
		inArgIndexValueMap.put("M_MARK", mark);
		inArgIndexValueMap.put("M_EMP", loginName);
		inArgIndexValueMap.put("M_LANG", mLang);
		Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure("P_W_STOCK_LIGHT",
				inArgIndexValueMap);
		return StrKit.toString(result.get("RES"));
	}

	@Override
	public List<WmsBackupMatCmd> getcmdList(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsBackupMatCmd> qWrapper = WrapperBuilder.create(WmsBackupMatCmd.class);
		qWrapper.eq(WmsBackupMatCmd::getDocNum, docNo).eq(WmsBackupMatCmd::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(qWrapper);
	}
}
