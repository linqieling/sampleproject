package moredev.productionctrl.burnmanagement.dao.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.stereotype.Repository;

import com.alibaba.fastjson.JSON;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.common.utils.file.FileUtil;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.http.HttpUtil;
import moredev.productionctrl.burnmanagement.dao.BurnInfoDao;
import moredev.productionctrl.burnmanagement.model.entity.WipBurnInfo;

@Repository
public class BurnInfoDaoImpl extends BaseDaoImpl<Object> implements BurnInfoDao {

	@Override
	public List<Map<String, Object>> getListByCodeEtc(String modelCodeId, String modelVer, String productSide,
			String softName, String softVer, String jigCode, String dataAuth) {
		String sql = "SELECT T.ID FROM T_CO_BURN_INFO T\r\n"
				+ " WHERE T.MODEL_CODE_ID = ? AND T.MODEL_VER = ? AND T.PRODUCT_SIDE = ?\r\n"
				+ "   AND T.SOFT_NAME = ? AND T.SOFT_VER = ? AND T.JIG_CODE = ? AND T.DATA_AUTH = ?";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql, modelCodeId,
				modelVer, productSide, softName, softVer, jigCode, dataAuth);
		return queryForMapList;
	}

	@Override
	public List<Map<String, Object>> getItemInfo(String itemCodeId,String softName,String softVer,String jigcode,String dataAuth) {
		List<Map<String, Object>> list;
		String sql = "SELECT T.ID FROM T_CO_BURN_INFO T WHERE T.ITEM_CODE_ID = ?AND T.DATA_AUTH=?  AND T.SOFT_NAME=? AND T.SOFT_VER=? AND T.JIG_CODE=?";
		list = ServiceFacade.getDaoSupport().queryForMapList(sql, itemCodeId,dataAuth,softName,softVer,jigcode);
		return list;
	}

	@Override
	public Map<String, Object> getItemBomInfo(String itemCodeId, String dataAuth) {
		String sql = " SELECT T1.ID,T.ITEM_CODE,t.id as item_id FROM T_CO_ITEM T LEFT JOIN T_CO_BOM T1 "
				+ " ON T1.ITEM_CODE_ID = T.ID " + " WHERE T.ID=? and t.data_auth = ? ";

		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql, itemCodeId, dataAuth);
		return map;
	}

	@Override
	public List<Map<String, Object>> getModelInfoById(String modelCodeId, String modelVer, String productSide,
			String softName, String softVer, String jigCode, String dataAuth, String id) {
		String sql = "SELECT T.ID FROM T_CO_BURN_INFO T WHERE T.MODEL_CODE_ID = ? AND T.MODEL_VER = ? AND T.PRODUCT_SIDE = ?\r\n"
				+ "   AND T.SOFT_NAME = ? AND T.SOFT_VER = ? AND T.JIG_CODE = ? AND T.DATA_AUTH = ? AND T.ID <> ? ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, modelCodeId, modelVer,
				productSide, softName, softVer, jigCode, dataAuth, id);
		return list;
	}

	@Override
	public List<Map<String, Object>> getModelInfoById(String modelCodeId, String modelVer, String productSide,
			String dataAuth, String id) {
		String sql = "SELECT T.ID\r\n" + "  FROM T_CO_BURN_INFO T\r\n" + " WHERE T.MODEL_CODE_ID = ?\r\n"
				+ "   AND T.MODEL_VER = ?\r\n" + "   AND T.PRODUCT_SIDE = ?\r\n" + "   AND T.DATA_AUTH = ?\r\n"
				+ "   AND T.ID <> ?\r\n" + "   AND T.IS_DEFAULT='Y' ";

		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, modelCodeId, modelVer,
				productSide, dataAuth, id);
		return list;
	}

	@Override
	public List<Map<String, Object>> getItemInfoById(String itemCodeId, String softName, String softVer, String jigCode,
			String dataAuth, String id) {
		String sql = "SELECT T.ID\r\n" + "  FROM T_CO_BURN_INFO T\r\n" + " WHERE T.ITEM_CODE_ID = ?\r\n"
				+ "   AND T.SOFT_NAME = ?\r\n" + "   AND T.SOFT_VER = ?\r\n" + "   AND T.JIG_CODE = ?\r\n"
				+ "   AND T.DATA_AUTH = ?\r\n" + "   AND T.ID <> ?";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, itemCodeId, softName,
				softVer, jigCode, dataAuth, id);
		return list;
	}

	@Override
	public List<Map<String, Object>> getItemInfoById(String itemCodeId, String dataAuth, String id) {
		String sql = "SELECT T.ID\r\n" + "  FROM T_CO_BURN_INFO T\r\n" + " WHERE T.ITEM_CODE_ID = ?\r\n"
				+ "   AND T.DATA_AUTH = ?\r\n" + "   AND T.ID <> ?\r\n" + "   AND T.IS_DEFAULT='Y' ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, itemCodeId, dataAuth, id);
		return list;
	}

	@Override
	public List<Map<String, Object>> queryMaintenanceJigStockInfo(String jigSn) {
		Map<String, String> map = new HashMap<String, String>();
		List<Map<String, Object>> qList = null;
		String querySql = "";
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String dbtype = FileUtil.getDBType();
		querySql = "SELECT T.ID,\r\n" + "                      T.DATA_AUTH DATA_AUTH_VAL,\r\n"
				+ "       T6.NAME DATA_AUTH_NAME,\r\n" + "       T.JIG_SN,\r\n"
				+ "    			   T.STATUS,T.STATUS STATUS_ORIGION,\r\n" + "       T4.VALUE STATUS_NAME,\r\n"
				+ "       T2.ITEM_CODE,\r\n" + "                     T.ITEM_NAME,\r\n"
				+ "       T.JIG_TYPE JIG_TYPE_ORIGION,\r\n" + " T5.VALUE JIG_TYPE_NAME,\r\n"
				+ "       T9.SUPPLIER_CODE SUPPLIER_CODE_ORIGION,\r\n"
				+ "     						     T9.SUPPLIER_NAME,\r\n" + "       T.INSTOCK_EMP,\r\n"
				+ "       	 										     T11.NAME INSTOCK_EMP_NAME,\r\n"
				+ "       TO_CHAR(T.INSTOCK_TIME, 'yyyy-MM-dd hh24:mi:ss') INSTOCK_TIME,\r\n"
				+ "       T.CREATE_USER,\r\n"
				+ "           									         T7.NAME CREATE_USER_NAME,\r\n"
				+ "       TO_CHAR(T.CREATE_TIME, 'yyyy-MM-dd hh24:mi:ss') CREATE_TIME,\r\n"
				+ "          T.EDIT_USER,\r\n" + "       T8.NAME EDIT_USER_NAME,\r\n"
				+ "       TO_CHAR(T.EDIT_TIME, 'yyyy-MM-dd hh24:mi:ss') EDIT_TIME,\r\n"
				+ "       coalesce(T.USE_COUNT, 0) USE_COUNT,\r\n"
				+ "       coalesce(T.MAINTAIN_COUNT, 0) MAINTAIN_COUNT,\r\n"
				+ "       coalesce(T.REMIND_COUNT, 0) REMIND_COUNT,\r\n"
				+ "       TO_CHAR(T.MAINTAIN_TIME, 'yyyy-MM-dd hh24:mi:ss') MAINTAIN_TIME,\r\n"
				+ "       coalesce(T.MAINTAIN_CYCLE, 0) MAINTAIN_CYCLE,\r\n"
				+ "       coalesce(T.REMIND_DAY, 0) REMIND_DAY,\r\n" + "			T2.MAX_USE_COUNT,\r\n"
				+ "	T.TOTAL_USE_COUNT\r\n" + "  FROM T_JIG_STOCK_INFO T\r\n"

				+ "  LEFT JOIN T_JIG_TYPE_INFO   T2 ON T.ITEM_CODE_ID = T2.id " + "  LEFT JOIN SY_DICT_VAL T4\r\n"
				+ "    ON T.STATUS = T4.CODE\r\n" + "     AND T4.DICT_CODE = 'JIG_STATUS'\r\n"

				+ "  LEFT JOIN SY_DICT_VAL T5\r\n" + "    ON T.JIG_TYPE = T5.CODE\r\n"
				+ "   AND T5.DICT_CODE = 'JIG_TYPE'\r\n"

				+ "  LEFT JOIN SY_DEPT T6\r\n" + "    ON T.DATA_AUTH = T6.ID\r\n"

				+ "  LEFT JOIN SY_USER T7\r\n" + "    ON T.CREATE_USER = T7.ID\r\n"

				+ "  LEFT JOIN SY_USER T8\r\n" + "    ON T.EDIT_USER = T8.ID\r\n"

				+ "  LEFT JOIN T_CO_SUPPLIER T9  ON T.SUPPLIER_ID = T9.id\r\n"

				+ "  LEFT JOIN SY_USER T11\r\n" + "    ON T.INSTOCK_EMP = T11.ID  where 1=1 ";

		String sqlWhere = "";
		if (StringUtils.isNotBlank(dataAuth)) {
			sqlWhere += " AND t.DATA_AUTH= ? ";
			map.put("dataAuth", dataAuth);
		}
		if (dbtype.equals("pg")) {
			sqlWhere += "AND (t.STATUS='7' OR t.STATUS='8' OR (( ((coalesce(T.USE_COUNT, 0) >=\r\n"
					+ "				                       coalesce(T.MAINTAIN_COUNT, 0) - coalesce(T.REMIND_COUNT, 0)) OR\r\n"
					+ "				                       (CLOCK_TIMESTAMP() >=\r\n"
					+ "				                       T.MAINTAIN_TIME + ((coalesce(T.MAINTAIN_CYCLE, 0) - coalesce(T.REMIND_DAY, 0))||'DAY')::INTERVAL))) OR ( ((coalesce(T.USE_COUNT, 0) >= coalesce(T.MAINTAIN_COUNT, 0)) OR\r\n"
					+ "												 (CLOCK_TIMESTAMP() >= (T.MAINTAIN_TIME::TIMESTAMP + (coalesce(T.MAINTAIN_CYCLE, 0)||'DAY')::INTERVAL))))))  ";
		} else {
			sqlWhere += " AND (t.STATUS='7' OR t.STATUS='8' OR (( ((coalesce(T.USE_COUNT, 0) >=\r\n"
					+ "                       coalesce(T.MAINTAIN_COUNT, 0) - coalesce(T.REMIND_COUNT, 0)) OR\r\n"
					+ "                       (SYSDATE >=\r\n"
					+ "                       T.MAINTAIN_TIME + coalesce(T.MAINTAIN_CYCLE, 0) - coalesce(T.REMIND_DAY, 0)))) OR ( ((coalesce(T.USE_COUNT, 0) >= coalesce(T.MAINTAIN_COUNT, 0)) OR\r\n"
					+ "								 (SYSDATE >= T.MAINTAIN_TIME + coalesce(T.MAINTAIN_CYCLE, 0)))))) ";
		}

		String sSql = querySql + sqlWhere;

		qList = ServiceFacade.getDaoSupport().queryForMapList(sSql, dataAuth);
		return qList;
	}
	/**
	 * 验证烧录座SN是否与产品/物料 SN匹配
	 * @param itemSn
	 * @param jigCode
	 * @param jigType
	 * @return
	 */
	@Override
	public List<Map<String, Object>> getJigSnCheckItem(String itemSn, String jigCode, String jigType){
		String sql = "";
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		if ("1".equals(jigType)) {
			sql = "SELECT * FROM T_WIP_TRACKING T1\r\n" + 
					"LEFT JOIN T_PM_MO_BASE T2\r\n" + 
					"ON T1.MO_NUMBER = T2.MO_NUMBER AND T1.DATA_AUTH = T2.DATA_AUTH \r\n" + 
					"LEFT JOIN T_CO_BURN_INFO T3\r\n" + 
					"ON T3.DATA_AUTH = T2.DATA_AUTH AND T3.MODEL_CODE_ID = T2.MODEL_CODE_ID \r\n" + 
					"WHERE T3.IS_DEFAULT = 'Y' AND T3.JIG_CODE = ? AND T1.PRO_SN =? AND T3.DATA_AUTH = ?";
			resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, jigCode, itemSn, dataAuth);
		} else {
			/*sql = "SELECT *\r\n" + 
					"  FROM T_CO_BURN_INFO T\r\n" + 
					"  LEFT JOIN T_WMS_STOCK_INFO T3\r\n" + 
					"    ON T3.ITEM_CODE_ID = T.ITEM_CODE_ID\r\n" + 
					" WHERE T.JIG_CODE = ?\r\n" + 
					"   AND T3.ITEM_SN = ?\r\n" + 
					"   AND T3.STATUS = '2'\r\n" + 
					"   AND T.IS_DEFAULT = 'Y'\r\n" + 
					"   AND T.DATA_AUTH = ?";
			resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, jigCode, itemSn, dataAuth);
			if (resultList.isEmpty()) {*/
				//mkc 2023/07/26 修改为直接从生产物料中间信息表取数
				sql = "SELECT *\r\n" + 
						"  FROM T_CO_BURN_INFO T\r\n" + 
						"  LEFT JOIN T_MID_SPOT_ITEM_INFO T3\r\n" + 
						"  ON T3.ITEM_CODE_ID = T.ITEM_CODE_ID\r\n" + 
						" WHERE T.JIG_CODE = ?\r\n" + 
						"   AND T3.ITEM_SN = ?\r\n" + 
						"   AND T.IS_DEFAULT = 'Y'\r\n" + 
						"   AND T.DATA_AUTH = ?";
				resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, jigCode, itemSn, dataAuth);
			/*}*/
		}
		return resultList;
	}

	@Override
	public int checkJigStatus(String jigSn) {
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		int count = 0;
		Map<String,Object> map = new HashMap<>();
		map.put("dataAuth", userPrincipal.getDataAuth());
		map.put("SN",jigSn);
		String bodyString = JSON.toJSONString(map);
		String dataStr = HttpUtil.post(MCConstants.APP_PATH+"http/interface/checkJigStatus",bodyString);
		JSONObject jsonObject = new JSONObject(dataStr);
		JSONObject data = jsonObject.optJSONObject("data");
		Integer row = (Integer)data.opt("rows");
//		String sql = "SELECT ID FROM T_JIG_STOCK_INFO T WHERE T.JIG_SN = ? AND T.DATA_AUTH = ? AND T.STATUS IN ('2','3','4')";
//		resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, jigSn, dataAuth);
//		if (null == resultList || resultList.size() == 0) {
//			count = 0;
//		} else {
//			count = resultList.size();
//		}
		return row;
	}

	@Override
	public int getTestCountInWorkstation(String workstationSn, String itemSn) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		int count = 0;
		String countSql = "SELECT ID FROM T_WIP_BURN_INFO T WHERE T.WORKSTATION_ID = ? AND T.item_sn = ? AND T.data_auth = ?";
		List<Map<String, Object>> resultList = ServiceFacade.getDaoSupport().queryForMapList(countSql, workstationSn,
				itemSn, dataAuth);
		if (null == resultList || resultList.size() == 0) {
			count = 0;
		} else {
			count = resultList.size();
		}
		return count;
	}

	@Override
	public int getTestGroupCount(String workstationSn) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		int count = 0;
		String countSql = "SELECT T2.TEST_COUNT FROM T_CO_AREA T1\r\n" + "JOIN T_CO_GROUP T2\r\n"
				+ "ON T1.GROUP_CODE = T2.GROUP_CODE\r\n" + "AND T1.DATA_AUTH = T2.DATA_AUTH\r\n"
				+ "WHERE T1.ID = ? AND T1.DATA_AUTH = ?";
		List<Map<String, Object>> resultList = ServiceFacade.getDaoSupport().queryForMapList(countSql, workstationSn,
				dataAuth);
		if (null == resultList || resultList.size() == 0) {
			count = 0;
		} else {
			resultList = MapKeyToUpperCase.upperCaseMapList(resultList);
			count = Convert.toInt(resultList.get(0).get("TEST_COUNT"), 0);
		}
		return count;
	}

	@Override
	public void editJigStockNum(String jigSn) {
		String editSql = "";
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		/*editSql = "UPDATE T_JIG_STOCK_INFO SET USE_COUNT = coalesce(USE_COUNT, 0) + 1, TOTAL_USE_COUNT = coalesce(TOTAL_USE_COUNT, 0) + 1,EDIT_USER=?,EDIT_TIME=? WHERE JIG_SN=? AND DATA_AUTH=? ";
		ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[] { userId, DateKit.currentTime(), jigSn, dataAuth });*/
		//要修改n2tpm的工装使用次数和累计使用次数
		Map<String,Object> map = new HashMap<>();
		map.put("dataAuth", dataAuth);
		map.put("userId",userId);
		map.put("jigSn",jigSn);
		String bodyString = JSON.toJSONString(map);
		HttpUtil.post(MCConstants.APP_PATH+"http/interface/editJigStockNum",bodyString);
	}

	@Override
	public int getMaterielBurnSame(String jigSn, String itemSn, String softVer) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		int count = 0;
		String countSql = "SELECT * FROM  T_WIP_BURN_INFO WHERE ITEM_SN=? AND JIG_SN=? AND DATA_AUTH=? AND SOFT_VER=?";
		List<Map<String, Object>> resultList = ServiceFacade.getDaoSupport().queryForMapList(countSql, itemSn,
				jigSn,dataAuth,softVer);
		if (null == resultList || resultList.size() == 0) {
			count = 0;
		} else {
			count = resultList.size();
		}
		return count;
	}

	@Override
	public List<Map<String, Object>> getMaterielBurnQty(String jigSn, String itemSn, String softVer) {
		String sql = "SELECT BURN_QTY FROM T_WIP_BURN_INFO WHERE ITEM_SN=? AND JIG_SN=? AND DATA_AUTH=? AND SOFT_VER=? ";
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, itemSn,jigSn , dataAuth,softVer);
		return resultList;
	}

	@Override
	public List<Map<String, Object>> getMaterielQty(String itemSn) {
		String sql = "SELECT ITEM_QTY FROM T_MID_SPOT_ITEM_INFO WHERE ITEM_SN=? AND DATA_AUTH=? ";
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, itemSn , dataAuth);
		return resultList;
	}
	@Override
	public List getProSnRelIdInfo(String proSn, String dataAuth) {
		List<Map<String, Object>> resultList = new ArrayList<>();
		String sql = "SELECT T.PRO_SN\r\n" + "  FROM T_WIP_TRACKING T\r\n" + " WHERE SN_RELID = (SELECT SN_RELID\r\n"
				+ "                     FROM T_WIP_TRACKING T\r\n" + "                    WHERE PRO_SN = ?\r\n"
				+ "                      AND DATA_AUTH = ?)";
		resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { proSn, dataAuth });
		return resultList;
	}

	@Override
	public List<Map<String, Object>> getModelInfoById(String modelCodeId, String productSide, String dataAuth) {
		// TODO Auto-generated method stub
		
			String sql = "SELECT T.ID FROM T_CO_BURN_INFO T WHERE T.MODEL_CODE_ID = ?  AND T.PRODUCT_SIDE = ?\r\n"
					+ " AND T.DATA_AUTH = ? AND T.IS_DEFAULT='Y'";
			List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, modelCodeId,
					productSide, dataAuth);
			return list;
	}

	@Override
	public List<Map<String, Object>> getItemInfoById(String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT T.ID\r\n" + "  FROM T_CO_BURN_INFO T\r\n" + " WHERE T.ITEM_CODE_ID = ?\r\n"
				+ "   AND T.DATA_AUTH = ?\r\n"  + "   AND T.IS_DEFAULT='Y' ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, itemCodeId, dataAuth);
		return list;
	}

	@Override
	public void updateBatch(List<Map<String, Object>> list) {
		// TODO Auto-generated method stub
		String sql="update T_CO_BURN_INFO T SET T.IS_DEFAULT='N' WHERE T.ID = ?";
		for(Map<String, Object> idMap : list) {
			int effectCount=ServiceFacade.getDaoSupport().executeSQL(sql, idMap.get("ID").toString());
			 Assert.isTrue(effectCount > 0);
			
		}
		
		
	}

	@Override
	public List<WipBurnInfo> getBurnInfoList(String jigSn, String itemSn, String softVer,String dataAuth) {
		IWrapper<WipBurnInfo> qWrapper = WrapperBuilder.create(WipBurnInfo.class);
		qWrapper.eq(WipBurnInfo::getJigSn, jigSn).eq(WipBurnInfo::getItemSn, itemSn)
				.eq(WipBurnInfo::getSoftVer, softVer).eq(WipBurnInfo::getDataAuth, dataAuth);
		List<WipBurnInfo> burnInfoList = ServiceFacade.getDaoSupport().findAll(qWrapper);
		return burnInfoList;
	}

	@Override
	public int getItemSnInfo(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT count(1) " + " FROM  T_MID_SPOT_ITEM_INFO T3\r\n" + " WHERE T3.ITEM_SN = ?\r\n"
				+ "   AND T3.DATA_AUTH = ?";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { itemSn, dataAuth });
	}
}
