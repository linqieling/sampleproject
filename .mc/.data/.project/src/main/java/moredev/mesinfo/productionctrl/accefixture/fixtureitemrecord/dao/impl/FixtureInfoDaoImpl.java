package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.impl;

import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.db.EnumDbType;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.FixtureInfoDao;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureScrapLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;

@Repository
public class FixtureInfoDaoImpl extends BaseDaoImpl<Object> implements FixtureInfoDao {
		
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
		String sql="SELECT COUNT(1) AS CON FROM T_FIXTURE_STOCK_INFO T WHERE T.STORAGE_ID=? AND T.DATA_AUTH = ?";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,storageId,dataAuth);
		return queryForMap;
	}


	@Override
	public Map<String, Object> getIsInQc(String itemCodeId) {
		// TODO Auto-generated method stub
		String sql="SELECT COUNT(1) AS CON \r\n" +
				"  FROM T_FIXTURE_QC_ITEM T\r\n" + 
				"  LEFT JOIN T_FIXTURE_ITEM T1\r\n" + 
				"    ON T1.ID = T.ITEM_ID\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T2\r\n" + 
				"    ON T.TEST_RANGE = T2.CODE\r\n" + 
				"   AND T2.DICT_CODE = 'TEST_RANGE'\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T3\r\n" + 
				"    ON T.TEST_UNIT = T3.CODE\r\n" + 
				"   AND T3.DICT_CODE = 'TEST_UNIT'\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T4\r\n" + 
				"    ON T4.DICT_CODE = 'TEST_WAY'\r\n" + 
				"   AND T4.CODE = T.TEST_WAY\r\n" + 
				" WHERE T1.ITEM_CODE_ID = ? AND T.QC_TYPE = ? ";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,itemCodeId,"1");
		return queryForMap;
	}


	@Override
	public Map<String, Object> getInOnlineQc(String itemCodeId) {
		// TODO Auto-generated method stub
		String sql="SELECT COUNT(1) AS CON \r\n" +
				"  FROM T_FIXTURE_QC_ITEM T\r\n" + 
				"  LEFT JOIN T_FIXTURE_ITEM T1\r\n" + 
				"    ON T1.ID = T.ITEM_ID\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T2\r\n" + 
				"    ON T.TEST_RANGE = T2.CODE\r\n" + 
				"   AND T2.DICT_CODE = 'TEST_RANGE'\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T3\r\n" + 
				"    ON T.TEST_UNIT = T3.CODE\r\n" + 
				"   AND T3.DICT_CODE = 'TEST_UNIT'\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T4\r\n" + 
				"    ON T4.DICT_CODE = 'TEST_WAY'\r\n" + 
				"   AND T4.CODE = T.TEST_WAY\r\n" + 
				" WHERE T1.ITEM_CODE_ID = ? AND T.QC_TYPE = ? ";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,itemCodeId,"2");
		return queryForMap;
	}
	@Override
	public Map<String, Object> getStockInfo(String itemCodeId, String storageId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT COUNT(1) AS CNUM FROM T_FIXTURE_STOCK_INFO T WHERE T.ITEM_CODE_ID = ? AND T.STORAGE_ID = ? AND T.DATA_AUTH = ?";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,itemCodeId,storageId,dataAuth);
		return queryForMap;
	}


	@Override
	public Map<String, Object> getFixtureItemByCode(String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT T.ID,\r\n" + 
				"       T.DATA_AUTH,\r\n" + 
				"       T2.ITEM_CODE,\r\n" + 
				"       IN_ONLINE_QC,\r\n" + 
				"       IS_IN_QC,\r\n" + 
				"       T.ITEM_CODE_ID,\r\n" + 
				"       t.ITEM_TYPE,\r\n" + 
				"       T.MAINTAIN_COUNT,\r\n" + 
				"       T.MAINTAIN_CYCLE,\r\n" + 
				"       T.MAX_USE_COUNT,\r\n" + 
				"       T.MAX_USE_CYCLE,\r\n" + 
				"       T.REMIND_COUNT,\r\n" + 
				"       T.REMIND_DAY,\r\n" + 
				"       T.SAFTY_STOCK,\r\n" + 
				"       T.SAFTY_STOCK_UNIT,\r\n" + 
				"       T.SN_CHECK_RULE,\r\n" + 
				"       T.SN_GEN_RULE\r\n" + 
				"  FROM T_FIXTURE_ITEM T\r\n" + 
				"  LEFT JOIN T_CO_ITEM T2\r\n" + 
				"    ON T.ITEM_CODE_ID = T2.ID\r\n" + 
				" WHERE (T.ITEM_CODE_ID = ? OR (T2.ITEM_CODE = ? AND T2.DATA_AUTH =? )) ";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,itemCodeId,itemCodeId,dataAuth);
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
	public Map<String, Object> getFixtureStockInfoByItemSn(String tempItemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql=" SELECT T.ID,\r\n" + 
					"       T.DATA_AUTH,\r\n" + 
					"       T9.NAME DATA_AUTH_NAME,\r\n" + 
					"       T.CREATE_USER,\r\n" + 
					"       T2.NAME CREATE_USER_NAME,\r\n" + 
					"       T.CREATE_TIME,\r\n" + 
					"       T.EDIT_USER,\r\n" + 
					"       T3.NAME EDIT_USER_NAME,\r\n" + 
					"       TO_CHAR(T.EDIT_TIME, 'yyyy-MM-dd hh24:mi:ss') EDIT_TIME,\r\n" + 
					"       T11.ITEM_CODE,\r\n" + 
					"       T11.ITEM_SPEC,\r\n" + 
					"       T11.ITEM_NAME,\r\n" + 
					"       T.ITEM_SN,\r\n" + 
					"       T.STATUS,\r\n" + 
					"       T4.VALUE STATUS_NAME,\r\n" + 
					"       T5.SUPPLIER_CODE,\r\n" + 
					"       T5.SUPPLIER_NAME,\r\n" + 
					"       TO_CHAR(T.INSTOCK_TIME, 'yyyy-MM-dd hh24:mi:ss') INSTOCK_TIME,\r\n" + 
					"       T.INSTOCK_EMP,\r\n" + 
					"       T6.NAME INSTOCK_EMP_NAME,\r\n" + 
					"       T8.AREA_SN STORAGE_CODE,\r\n" + 
					"       T8.AREA_NAME,\r\n" + 
					"       T.CONTROL_TYPE,\r\n" + 
					"       T14.PO_DOC,\r\n" + 
					"       T11.ITEM_SPEC,\r\n" + 
					"       T11.ITEM_NAME,\r\n" + 
					"       T10.ITEM_TYPE,\r\n" + 
					"       T12.VALUE ITEM_TYPE_SHOW,       \r\n" + 
					"       coalesce(T.USE_COUNT, 0) USE_COUNT,\r\n" + 
					"       coalesce(T.MAINTAIN_COUNT, 0) MAINTAIN_COUNT,\r\n" + 
					"       coalesce(T.REMIND_COUNT, 0) REMIND_COUNT,\r\n" + 
					"       T.MAINTAIN_TIME,\r\n" + 
					"       TO_CHAR(T.MAINTAIN_TIME, 'yyyy-MM-dd hh24:mi:ss') MAINTAIN_TIMES,\r\n" + 
					"       T6.NAME MAINTAIN_USER,\r\n" + 
					"       coalesce(T.MAINTAIN_CYCLE, 0) MAINTAIN_CYCLE,\r\n" + 
					"       coalesce(T.REMIND_DAY, 0) REMIND_DAY\r\n" + 
					"  FROM T_FIXTURE_STOCK_INFO T\r\n" + 
					"  LEFT JOIN SY_USER T2\r\n" + 
					"    ON T.CREATE_USER = T2.ID\r\n" + 
					"  LEFT JOIN SY_USER T3\r\n" + 
					"    ON T.EDIT_USER = T3.ID\r\n" + 
					"  LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"    ON T.STATUS = T4.CODE\r\n" + 
					"   AND T4.DICT_CODE = 'FIXTURE_STATUS'\r\n" + 
					"  LEFT JOIN T_CO_SUPPLIER T5\r\n" + 
					"    ON T.SUPPLIER_ID = T5.ID\r\n" + 
					"   AND T.DATA_AUTH = T4.DATA_AUTH\r\n" + 
					"  LEFT JOIN SY_USER T6\r\n" + 
					"    ON T.MAINTAIN_USER = T6.ID\r\n" + 
					"  LEFT JOIN T_CO_AREA T8\r\n" + 
					"    ON T.STORAGE_ID = T8.ID\r\n" + 
					"  LEFT JOIN SY_DEPT T9\r\n" + 
					"    ON T.DATA_AUTH = T9.ID\r\n" + 
					"  LEFT JOIN T_FIXTURE_ITEM T10\r\n" + 
					"    ON T.ITEM_CODE_ID = T10.ITEM_CODE_ID\r\n" + 
					"  LEFT JOIN T_CO_ITEM T11\r\n" + 
					"    ON T10.ITEM_CODE_ID = T11.ID\r\n" + 
					"  LEFT JOIN SY_DICT_VAL T12\r\n" + 
					"    ON T10.ITEM_TYPE = T12.CODE\r\n" + 
					"   AND T12.DICT_CODE = 'FIXTURE_TYPE'\r\n" + 
					"  LEFT JOIN T_WMS_PO_DETAIL T13\r\n" + 
					"    ON T.PO_DETAIL_ID = T13.ID\r\n" + 
					"  LEFT JOIN T_WMS_PO_INFO T14\r\n" + 
					"    ON T13.PO_ID = T14.ID\r\n" + 
					"  LEFT JOIN SY_USER T15\r\n" + 
					"    ON T.MAINTAIN_USER = T15.ID "+
					" WHERE T.ITEM_SN IN (" + tempItemSn + ") AND T.DATA_AUTH=? "
							+ "LIMIT  2";
		}else {
			sql=" SELECT T.ID,\r\n" + 
					"       T.DATA_AUTH,\r\n" + 
					"       T9.NAME DATA_AUTH_NAME,\r\n" + 
					"       T.CREATE_USER,\r\n" + 
					"       T2.NAME CREATE_USER_NAME,\r\n" + 
					"       T.CREATE_TIME,\r\n" + 
					"       T.EDIT_USER,\r\n" + 
					"       T3.NAME EDIT_USER_NAME,\r\n" + 
					"       TO_CHAR(T.EDIT_TIME, 'yyyy-MM-dd hh24:mi:ss') EDIT_TIME,\r\n" + 
					"       T11.ITEM_CODE,\r\n" + 
					"       T11.ITEM_SPEC,\r\n" + 
					"       T11.ITEM_NAME,\r\n" + 
					"       T.ITEM_SN,\r\n" + 
					"       T.STATUS,\r\n" + 
					"       T4.VALUE STATUS_NAME,\r\n" + 
					"       T5.SUPPLIER_CODE,\r\n" + 
					"       T5.SUPPLIER_NAME,\r\n" + 
					"       TO_CHAR(T.INSTOCK_TIME, 'yyyy-MM-dd hh24:mi:ss') INSTOCK_TIME,\r\n" + 
					"       T.INSTOCK_EMP,\r\n" + 
					"       T6.NAME INSTOCK_EMP_NAME,\r\n" + 
					"       T8.AREA_SN STORAGE_CODE,\r\n" + 
					"       T8.AREA_NAME,\r\n" + 
					"       T.CONTROL_TYPE,\r\n" + 
					"       T14.PO_DOC,\r\n" + 
					"       T11.ITEM_SPEC,\r\n" + 
					"       T11.ITEM_NAME,\r\n" + 
					"       T10.ITEM_TYPE,\r\n" + 
					"       T12.VALUE ITEM_TYPE_SHOW,       \r\n" + 
					"       coalesce(T.USE_COUNT, 0) USE_COUNT,\r\n" + 
					"       coalesce(T.MAINTAIN_COUNT, 0) MAINTAIN_COUNT,\r\n" + 
					"       coalesce(T.REMIND_COUNT, 0) REMIND_COUNT,\r\n" + 
					"       T.MAINTAIN_TIME,\r\n" + 
					"       TO_CHAR(T.MAINTAIN_TIME, 'yyyy-MM-dd hh24:mi:ss') MAINTAIN_TIMES,\r\n" + 
					"       T6.NAME MAINTAIN_USER,\r\n" + 
					"       coalesce(T.MAINTAIN_CYCLE, 0) MAINTAIN_CYCLE,\r\n" + 
					"       coalesce(T.REMIND_DAY, 0) REMIND_DAY\r\n" + 
					"  FROM T_FIXTURE_STOCK_INFO T\r\n" + 
					"  LEFT JOIN SY_USER T2\r\n" + 
					"    ON T.CREATE_USER = T2.ID\r\n" + 
					"  LEFT JOIN SY_USER T3\r\n" + 
					"    ON T.EDIT_USER = T3.ID\r\n" + 
					"  LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"    ON T.STATUS = T4.CODE\r\n" + 
					"   AND T4.DICT_CODE = 'FIXTURE_STATUS'\r\n" + 
					"  LEFT JOIN T_CO_SUPPLIER T5\r\n" + 
					"    ON T.SUPPLIER_ID = T5.ID\r\n" + 
					"   AND T.DATA_AUTH = T4.DATA_AUTH\r\n" + 
					"  LEFT JOIN SY_USER T6\r\n" + 
					"    ON T.MAINTAIN_USER = T6.ID\r\n" + 
					"  LEFT JOIN T_CO_AREA T8\r\n" + 
					"    ON T.STORAGE_ID = T8.ID\r\n" + 
					"  LEFT JOIN SY_DEPT T9\r\n" + 
					"    ON T.DATA_AUTH = T9.ID\r\n" + 
					"  LEFT JOIN T_FIXTURE_ITEM T10\r\n" + 
					"    ON T.ITEM_CODE_ID = T10.ITEM_CODE_ID\r\n" + 
					"  LEFT JOIN T_CO_ITEM T11\r\n" + 
					"    ON T10.ITEM_CODE_ID = T11.ID\r\n" + 
					"  LEFT JOIN SY_DICT_VAL T12\r\n" + 
					"    ON T10.ITEM_TYPE = T12.CODE\r\n" + 
					"   AND T12.DICT_CODE = 'FIXTURE_TYPE'\r\n" + 
					"  LEFT JOIN T_WMS_PO_DETAIL T13\r\n" + 
					"    ON T.PO_DETAIL_ID = T13.ID\r\n" + 
					"  LEFT JOIN T_WMS_PO_INFO T14\r\n" + 
					"    ON T13.PO_ID = T14.ID\r\n" + 
					"  LEFT JOIN SY_USER T15\r\n" + 
					"    ON T.MAINTAIN_USER = T15.ID "+
					" WHERE T.ITEM_SN IN (" + tempItemSn + ") AND T.DATA_AUTH=? "
							+ "AND ROWNUM < 2";
		}
		
		
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,dataAuth);
		return queryForMap;
	}


	@Override
	public void saveFixtureSnLog(FixtureSnLog fixtureSnLog) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insert(fixtureSnLog);
	}


	@Override
	public FixtureStockInfo getFixtureStockInfoById(String id) {
		// TODO Auto-generated method stub
		IWrapper<FixtureStockInfo> iWrapper=WrapperBuilder.create(FixtureStockInfo.class);
		iWrapper.eq(FixtureStockInfo::getId, id);
		FixtureStockInfo queryForBean = ServiceFacade.getDaoSupport().queryForBean(iWrapper);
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
	public void delFixtureStockInfoById(String id) {
		// TODO Auto-generated method stub
		FixtureStockInfo fixtureStockInfo=new FixtureStockInfo();
		fixtureStockInfo.setId(id);
		ServiceFacade.getDaoSupport().delete(fixtureStockInfo);				
	}


	@Override
	public List<Map<String, Object>> getScrapFixturesList(String id) {
		// TODO Auto-generated method stub
		String sql="SELECT T.ID,\r\n" + 
				"       T.DATA_AUTH,\r\n" + 
				"       T.ITEM_SN,\r\n" + 
				"       T.ITEM_CODE_ID,\r\n" + 
				"       T.SUPPLIER_ID,\r\n" + 
				"       T1.SUPPLIER_NAME,\r\n" + 
				"       T.PO_DETAIL_ID,\r\n" + 
				"       T3.ITEM_CODE,\r\n" + 
				"       T3.ITEM_NAME,\r\n" + 
				"       T3.ITEM_SPEC,\r\n" + 
				"       T5.PO_DOC,\r\n" + 
				"       T2.ITEM_TYPE,\r\n" + 
				"       T6.AREA_NAME\r\n" + 
				"  FROM T_FIXTURE_STOCK_INFO T\r\n" + 
				"  LEFT JOIN T_CO_SUPPLIER T1\r\n" + 
				"    ON T.SUPPLIER_ID = T1.ID\r\n" + 
				"  LEFT JOIN T_FIXTURE_ITEM T2\r\n" + 
				"    ON T.ITEM_CODE_ID = T2.ITEM_CODE_ID\r\n" + 
				"  LEFT JOIN T_CO_ITEM T3\r\n" + 
				"    ON T2.ITEM_CODE_ID = T3.ID\r\n" + 
				"  LEFT JOIN T_WMS_PO_DETAIL T4\r\n" + 
				"    ON T.PO_DETAIL_ID = T4.ID\r\n" + 
				"  LEFT JOIN T_WMS_PO_INFO T5\r\n" + 
				"    ON T4.PO_ID = T5.ID\r\n" + 
				"  LEFT JOIN T_WMS_AREA T6\r\n" + 
				"    ON T.STORAGE_ID = T6.ID\r\n" + 
				" WHERE T.ID = ? ";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,id);		
		return queryForMapList;
	}


	@Override
	public void scrapFixturesAdd(FixtureScrapLog fixtureScrapLog) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insert(fixtureScrapLog);
	}


	@Override
	public void FixtureStockInfoEdit(FixtureStockInfo fixtureStockInfo) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().update(fixtureStockInfo);
	}


	@Override
	public List<Map<String, Object>> getPoNum(String poDetailId, String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="select COALESCE(PLAN_NUM, 0) PLAN_NUM, COALESCE(RECEIVE_NUM, 0) RECEIVE_NUM\r\n" + 
				"  from T_WMS_PO_DETAIL T\r\n" + 
				" where T.ID = ?\r\n" + 
				"   and T.ITEM_CODE_ID = ?\r\n" + 
				"   and DATA_AUTH = ?";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,poDetailId,itemCodeId,dataAuth);
		return queryForMapList;
	}



}
