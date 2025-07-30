package moredev.productionctrl.accefixture.acceitemrecord.dao.impl;

import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.productionctrl.accefixture.acceitemrecord.dao.AcceInfoDao;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceScrapLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceSnLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceStockInfo;

@Repository
public class AcceInfoDaoImpl extends BaseDaoImpl<Object> implements AcceInfoDao {
		
	@Override
	public Map<String, Object> getIsControl(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT COUNT(1) AS CNUM\r\n" + 
				"  FROM T_SYS_PARAMETER_INI T\r\n" + 
				" WHERE T.VR_CLASS = 'SMT001'\r\n" + 
				"   AND T.VR_VALUE = '1'\r\n" + 
				"   AND T.DATA_AUTH = ?";
		
		Map<String, Object> queryForMap =ServiceFacade.getDaoSupport().queryForMap(sql,dataAuth);
		return queryForMap;
	}


	@Override
	public Map<String, Object> getStorageCode(String storageId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT COUNT(1) AS CON FROM T_ACCE_STOCK_INFO T WHERE T.STORAGE_ID=? AND T.DATA_AUTH = ?";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,storageId,dataAuth);
		return queryForMap;
	}


	@Override
	public Map<String, Object> getStockInfo(String itemCodeId, String productLot, String storageId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT COUNT(1) AS CNUM FROM T_ACCE_STOCK_INFO T WHERE T.ITEM_CODE_ID = ? AND T.PRODUCT_LOT = ? AND T.STORAGE_ID = ? AND T.DATA_AUTH = ?";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,itemCodeId,productLot,storageId,dataAuth);
		return queryForMap;
	}


	@Override
	public Map<String, Object> getStockInfo(String itemCodeId, String storageId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT COUNT(1) AS CNUM FROM T_ACCE_STOCK_INFO T WHERE T.ITEM_CODE_ID = ? AND T.STORAGE_ID = ? AND T.DATA_AUTH = ?";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,itemCodeId,storageId,dataAuth);
		return queryForMap;
	}


	@Override
	public Map<String, Object> getAcceItemByCode(String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT T.ID, \r\n" + 
				"     T.DATA_AUTH, \r\n" + 
				"     T2.ITEM_CODE, \r\n" + 
				"     T.ITEM_TYPE, \r\n" + 
				"     T.SAFTY_STOCK, \r\n" + 
				"     T.SAFTY_STOCK_UNIT, \r\n" + 
				"     T.THAWING_MIN, \r\n" + 
				"     T.THAWING_MAX, \r\n" + 
				"     T.THAWING_COUNT, \r\n" + 
				"     T.MIXING_MIN, \r\n" + 
				"     T.MIXING_MAX, \r\n" + 
				"     T.OPEN_CYCLE, \r\n" + 
				"     T.OPEN_REMIND, \r\n" + 
				"     T.THAWING_DECAY, \r\n" + 
				"     T.IS_ROHS, \r\n" + 
				"     T.IS_MIXING, \r\n" + 
				"     T.IS_VISCOSITY, \r\n" + 
				"     T.SN_GEN_RULE, \r\n" + 
				"     T.SN_CHECK_RULE, \r\n" + 
				"     T.STOCK_CYCLE, \r\n" + 
				"     T.CYCLE_REMIND, \r\n" + 
				"     T.VISCOSITY_MIN, \r\n" + 
				"     T.VISCOSITY_MAX, \r\n" + 
				"     T.REFLOW_TIME \r\n" + 
				"FROM T_ACCE_ITEM T \r\n" + 
				"LEFT JOIN T_CO_ITEM T2\r\n" + 
				"ON T.ITEM_CODE_ID =T2.ID\r\n" + 
				"WHERE T.ID = ? \r\n" + 
				" AND T.DATA_AUTH = ?";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,itemCodeId,dataAuth);
		return queryForMap;
	}


	@Override
	public Map<String, Object> getDefaultCheckRule(String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT T.ID\r\n" + 
				"  FROM T_CO_BARCODE_RULE T\r\n" + 
				" WHERE T.BARCODE_TYPE = '2'\r\n" + 
				"   AND T.IS_DEFAULT = 'Y'\r\n" + 
				"   AND T.DATA_AUTH = ?";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,dataAuth);
		return queryForMap;
	}


	@Override
	public String checkSnByProcedure(String dataAuth, String itemSn, String checkSnRule) {
		// TODO Auto-generated method stub
		String proc = "P_C_CHECK_SN_RULE";
	    //序号1,3,4,5,6为入参
	    Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
	    inArgIndexValueMap.put(1,dataAuth);
	    inArgIndexValueMap.put(2, itemSn);
	    inArgIndexValueMap.put(3, checkSnRule);
	    inArgIndexValueMap.put(4, "zh_CN");

	    //序号2为出参
	    Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
	    outIndexTypeMap.put(5, Types.VARCHAR);
	    outIndexTypeMap.put(6, Types.VARCHAR);
	    outIndexTypeMap.put(7, Types.VARCHAR);
	    outIndexTypeMap.put(8, Types.VARCHAR);
	    outIndexTypeMap.put(9, Types.VARCHAR);
	    outIndexTypeMap.put(10, Types.VARCHAR);
	    outIndexTypeMap.put(11, Types.VARCHAR);
	    outIndexTypeMap.put(12, Types.VARCHAR);
	    outIndexTypeMap.put(13, Types.VARCHAR);
	    outIndexTypeMap.put(14, Types.VARCHAR);
	    outIndexTypeMap.put(15, Types.VARCHAR);
	    outIndexTypeMap.put(16, Types.VARCHAR);
	    outIndexTypeMap.put(17, Types.VARCHAR);
	    Object[] result = ServiceFacade.getDaoSupport().executeProcedure(proc, inArgIndexValueMap, outIndexTypeMap);
	    String res = (String) result[result.length-1]; // 结果
		String returnStr = "";
		if (!"OK".equals(res)) {
			returnStr = res;
		} else {
			returnStr = "OK";
		}
		return returnStr;
	}


	@Override
	public Map<String, Object> getAcceStockInfoByItemSn(String tempItemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT T.ID,        T.DATA_AUTH,        T9.NAME             DATA_AUTH_NAME,\r\n" + 
				"               T.CREATE_USER,        T2.NAME             CREATE_USER_NAME,\r\n" + 
				"               T.CREATE_TIME,        T.EDIT_USER,\r\n" + 
				"               T3.NAME             EDIT_USER_NAME,        T.EDIT_TIME,\r\n" + 
				"               T11.ITEM_CODE,        T.ITEM_SN,        T.STATUS,\r\n" + 
				"               T4.VALUE            STATUS_NAME,        T5.SUPPLIER_CODE,\r\n" + 
				"               T5.SUPPLIER_NAME,        T.WEIGHT,        T.INSTOCK_TIME,\r\n" + 
				"               T.INSTOCK_EMP,        T6.NAME             INSTOCK_EMP_NAME,\r\n" + 
				"               T.OPEN_TIME,        T.OPEN_EMP,        T7.NAME             OPEN_EMP_NAME,\r\n" + 
				"               T.PRODUCT_LOT,        T8.AREA_SN STORAGE_CODE,        T8.AREA_NAME,\r\n" + 
				"               T.CONTROL_TYPE,        T.THAWING_MIN,        T.THAWING_MAX,\r\n" + 
				"               T.THAWING_COUNT_MAX,        T.MIXING_MIN,        T.MIXING_MAX,\r\n" + 
				"               T.OPEN_CYCLE,        T.OPEN_REMIND,        T.THAWING_DECAY,\r\n" + 
				"               T.IS_ROHS,        T.IS_MIXING,        T.IS_VISCOSITY,\r\n" + 
				"               T.VISCOSITY_MIN,        T.VISCOSITY_MAX,        T.TEMPLATE_ID,\r\n" + 
				"               T.IS_RETURN,        T.THAWING_COUNT,        T.THAWING_ID,\r\n" + 
				"               T.MIXING_ID,        T.VISCOSITY_ID,        T.MEMO,\r\n" + 
				"               T14.PO_DOC,        T.STOCK_CYCLE,        T.CYCLE_REMIND,\r\n" + 
				"               T.REFLOW_TIME,        T11.ITEM_SPEC,        T11.ITEM_NAME,\r\n" + 
				"               T12.VALUE ITEM_TYPE_SHOW   FROM T_ACCE_STOCK_INFO T\r\n" + 
				"          LEFT JOIN SY_USER T2     ON T.CREATE_USER = T2.ID   LEFT JOIN SY_USER T3\r\n" + 
				"            ON T.EDIT_USER = T3.ID   LEFT JOIN SY_DICT_VAL T4     ON T.STATUS = T4.CODE\r\n" + 
				"           AND T4.DICT_CODE = 'ACCE_STATUS'   LEFT JOIN T_CO_SUPPLIER T5\r\n" + 
				"            ON T.SUPPLIER_ID = T5.ID    AND T.DATA_AUTH = T4.DATA_AUTH\r\n" + 
				"          LEFT JOIN SY_USER T6     ON T.INSTOCK_EMP = T6.ID   LEFT JOIN SY_USER T7\r\n" + 
				"            ON T.OPEN_EMP = T7.ID   LEFT JOIN T_CO_AREA T8\r\n" + 
				"            ON T.STORAGE_ID = T8.ID   AND T.DATA_AUTH = T8.DATA_AUTH\r\n" + 
				"          LEFT JOIN SY_DEPT T9     ON T.DATA_AUTH = T9.ID   LEFT JOIN T_ACCE_ITEM T10\r\n" + 
				"            ON T.ITEM_CODE_ID = T10.ID    AND T.DATA_AUTH = T10.DATA_AUTH\r\n" + 
				"          LEFT JOIN T_CO_ITEM T11     ON T10.ITEM_CODE_ID = T11.ID\r\n" + 
				"           AND T.DATA_AUTH = T11.DATA_AUTH   LEFT JOIN SY_DICT_VAL T12\r\n" + 
				"            ON T10.ITEM_TYPE = T12.CODE    AND T12.DICT_CODE = 'ACCE_ITEM_TYPE'\r\n" + 
				"         LEFT JOIN T_WMS_PO_DETAIL T13\r\n" + 
				"            ON  T.PO_DETAIL_ID=T13.ID\r\n" + 
				"            LEFT JOIN T_WMS_PO_INFO T14\r\n" + 
				"            ON T13.PO_ID=T14.ID"+
				" WHERE T.ITEM_SN IN (" + tempItemSn + ") AND T.DATA_AUTH=?";
		
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,dataAuth);
		return queryForMap;
	}


	@Override
	public void saveAcceSnLog(AcceSnLog acceSnLog) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insert(acceSnLog);
	}


	@Override
	public AcceStockInfo getAcceStockInfoById(String id) {
		// TODO Auto-generated method stub
		IWrapper<AcceStockInfo> iWrapper=WrapperBuilder.create(AcceStockInfo.class);
		iWrapper.eq(AcceStockInfo::getId, id);
		AcceStockInfo queryForBean = ServiceFacade.getDaoSupport().queryForBean(iWrapper);
		return queryForBean;
	}


	@Override
	public void editPurchaseOrderDetail(String poDetailId) {
		// TODO Auto-generated method stub
		String sql="UPDATE T_WMS_PO_DETAIL T\r\n" + 
				"   SET RECEIVE_NUM = coalesce(RECEIVE_NUM, 0) + -1 \r\n" + 
				" WHERE T.ID = ?";
		ServiceFacade.getDaoSupport().executeSQL(sql,poDetailId);
	}


	@Override
	public void delAcceStockInfoById(String id) {
		// TODO Auto-generated method stub
		AcceStockInfo acceStockInfo=new AcceStockInfo();
		acceStockInfo.setId(id);
		ServiceFacade.getDaoSupport().delete(acceStockInfo);				
	}


	@Override
	public List<Map<String, Object>> getScrapAccesList(String id) {
		// TODO Auto-generated method stub
		String sql="SELECT T.ID,\r\n" + 
				"       T.DATA_AUTH,\r\n" + 
				"       T.ITEM_SN,\r\n" + 
				"       T.ITEM_CODE_ID,\r\n" + 
				"       T.SUPPLIER_ID,\r\n" + 
				"       T1.SUPPLIER_NAME,\r\n" + 
				"       T.PO_DETAIL_ID,\r\n" + 
				"       T.PRODUCT_LOT,\r\n" + 
				"       T3.ITEM_CODE,\r\n" + 
				"       T3.ITEM_NAME,\r\n" + 
				"       T3.ITEM_SPEC,\r\n" + 
				"       T5.PO_DOC,\r\n" + 
				"       T2.ITEM_TYPE\r\n" + 
				"  FROM T_ACCE_STOCK_INFO T\r\n" + 
				"   LEFT JOIN T_CO_SUPPLIER T1\r\n" + 
				"   ON T.SUPPLIER_ID=T1.ID\r\n" + 
				"   LEFT JOIN T_ACCE_ITEM T2\r\n" + 
				"   ON T.ITEM_CODE_ID =T2.ID\r\n" + 
				"   LEFT JOIN T_CO_ITEM T3\r\n" + 
				"   ON T2.ITEM_CODE_ID =T3.ID\r\n" + 
				"  LEFT JOIN T_WMS_PO_DETAIL T4 \r\n" + 
				"  ON T.PO_DETAIL_ID=T4.ID\r\n" + 
				"  LEFT JOIN T_WMS_PO_INFO T5\r\n" + 
				"  ON T4.PO_ID=T5.ID\r\n" + 
				"  WHERE T.ID=?";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,id);		
		return queryForMapList;
	}


	@Override
	public void ScrapAccesAdd(AcceScrapLog acceScrapLog) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insert(acceScrapLog);
	}


	@Override
	public void AcceStockInfoEdit(AcceStockInfo acceStockInfo) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().update(acceStockInfo);
	}


	@Override
	public List<Map<String, Object>> getPoNum(String poDetailId, String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="select COALESCE(PLAN_NUM, 0) PLAN_NUM, COALESCE(RECEIVE_NUM, 0) RECEIVE_NUM,T.ITEM_CODE_ID\r\n" + 
				"  from T_WMS_PO_DETAIL T\r\n" + 
				" where T.ID = ?\r\n" + 
				"   and T.ITEM_CODE_ID = (SELECT ITEM_CODE_ID FROM T_ACCE_ITEM t2 WHERE t2.id = ?)\r\n" + 
				"   and DATA_AUTH = ?";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,poDetailId,itemCodeId,dataAuth);
		return queryForMapList;
	}


	@Override
	public Map<String, Object> getControlRules(Map<String, Object> map) {
		// TODO Auto-generated method stub
		String itemCodeId = (String) map.get("id");
		String sql = "SELECT * FROM T_ACCE_ITEM T WHERE T.ID = ?";
		Map<String, Object> result = ServiceFacade.getDaoSupport().queryForMap(sql,itemCodeId);
		result = MapKeyToUpperCase.upperCaseMap(result);
		return result;
	}

}
