package moredev.qualitycenter.abnormalquality.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.qmsinfo.abnormalquality.model.entity.CoQeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfoLog;
import moredev.qualitycenter.abnormalquality.dao.WipFreezeInfoDao;

@Repository
public class WipFreezeInfoDaoImpl implements WipFreezeInfoDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@Override
	public List<Map<String, Object>> getWipTracking(String proSn, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		String sql="SELECT T1.MO_NUMBER,\r\n" + 
				"       T1.MODEL_CODE_ID,\r\n" + 
				"       T1.ID,\r\n" + 
				"       T7.ITEM_CODE MODEL_CODE,\r\n" + 
				"       T1.PRO_QTY,\r\n" + 
				"       T1.PRO_LOT,\r\n" + 
				"       T2.PARENT_SN,\r\n" + 
				"       T1.CUST_ID,\r\n" + 
				"       T8.CUST_CODE,\r\n" + 
				"       T1.ERROR_FLAG,\r\n" + 
				"       T4.DOC_NO AS ERROR_NO,\r\n" + 
				"       T5.DOC_NO ,\r\n" + 
				"       T5.ID INSPECT_LOT \r\n" + 
				"  FROM T_WIP_TRACKING T1\r\n" + 
				"  LEFT JOIN T_CO_AREA T2\r\n" + 
				"    ON T2.ID = T1.WORK_STATIONID\r\n" + 
				"   AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_QM_INSPECT_PARENT_INFO T3\r\n" + 
				"    ON T3.ITEM_SN = T1.PRO_SN\r\n" + 
				"    AND T3.DATA_AUTH = T1.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_QM_INSPECT_INFO T5\r\n" + 
				"   ON T3.DOC_ID=T5.ID  \r\n" + 
				"  LEFT JOIN T_CO_QE_INFO T4\r\n" + 
				"    ON T4.PRO_SN = T1.PRO_SN\r\n" + 
				"   AND T4.DATA_AUTH = T1.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_CO_BOM T6\r\n" + 
				"  ON T1.MODEL_CODE_ID=T6.ID\r\n" + 
				"  LEFT JOIN T_CO_ITEM T7\r\n" + 
				"  ON T6.ITEM_CODE_ID=T7.ID\r\n" + 
				"  LEFT JOIN T_CO_CUSTOMER T8\r\n" + 
				"  ON T1.CUST_ID=T8.ID\r\n" + 
				" WHERE T1.PRO_SN = ?\r\n" + 
				"   AND T1.DATA_AUTH = ?";
		List<Map<String, Object>> trackingList = daoSupport.queryForMapList(sql,proSn,userPrincipal.getDataAuth());
		return trackingList;
	}

	@Override
	public void saveWipFreezeInfo(WipFreezeInfo wipFreezeInfo) {
		// TODO Auto-generated method stub
		daoSupport.insert(wipFreezeInfo);		
	}

	@Override
	public void updateWipTracking(WipTracking wipTracking) {
		// TODO Auto-generated method stub
		daoSupport.update(wipTracking);
	}

	@Override
	public void saveWipFreezeInfoLogId(WipFreezeInfoLog wipFreezeInfoLog) {
		// TODO Auto-generated method stub
		daoSupport.insert(wipFreezeInfoLog);		
		
	}

	@Override
	public CoQeInfo getCoQeInfoById(String id) {
		// TODO Auto-generated method stub
		IWrapper<CoQeInfo> cIWrapper=WrapperBuilder.create(CoQeInfo.class);
		cIWrapper.eq(CoQeInfo::getId, id);
		CoQeInfo queryForBean = daoSupport.queryForBean(cIWrapper);
		return queryForBean;
	}

	@Override
	public List<Map<String, Object>> getWipTrackingByDocId(String inspectLot) {
		// TODO Auto-generated method stub
		String sql="SELECT T.PRO_SN\r\n" + 
				"  FROM T_WIP_TRACKING T\r\n" + 
				"  LEFT JOIN T_QM_INSPECT_PARENT_INFO T1\r\n" + 
				"    ON T1.ITEM_SN = T.PRO_SN\r\n" + 
				" WHERE T1.DOC_ID = ?";
		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql,inspectLot);
		return queryForMapList;
	}

	/**
	 *
	 * @MethodName: editStockStatusInfo
	 * @Description: 修改库存物料状态为解冻
	 * @author gjx
	 * @param proSn
	 * @param dataAuth void
	 * @date 2024-6-21
	 */
	@Override
	public void editStockStatusInfoN(String proSn, String dataAuth) {
		String sql = " update T_WMS_STOCK_INFO set IS_FREEZE='N' where ITEM_SN=? and DATA_AUTH=? ";
		ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {proSn,dataAuth});
	}

	/**
	 *
	 * @MethodName: editStockStatusInfo
	 * @Description: 修改库存物料状态为冻结
	 * @author gjx
	 * @param proSn
	 * @param dataAuth void
	 * @date 2024-6-21
	 */
	@Override
	public void editStockStatusInfoY(String proSn, String dataAuth) {
		String sql = " update T_WMS_STOCK_INFO set IS_FREEZE='Y' where ITEM_SN=? and DATA_AUTH=? ";
		ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {proSn,dataAuth});
	}
}
