package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryDoc;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryItem;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryTactics;

/**
 * @Title 循环盘点公用类
 * @Description 循环盘点公用类
 * @ClassName InventoryLoopDao
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-26 wzy 创建类
 */
public class InventoryLoopDao {
	/**
	 * @Description: 校验盘点方案名称是否重复
	 * @Param: name 循环名称
	 * @Param: dataAuth 组织机构
	 * @Param: id id
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-26 wzy 创建方法
	 */
	public int checkInvTacticsName(String name, String dataAuth, String id) {
		String sql = " SELECT 1 FROM T_WMS_INVENTORY_TACTICS  WHERE  DATA_AUTH=? AND TACTICS_NAME =?  ";
		List<Object> list = new ArrayList<Object>();
		list.add(dataAuth);
		list.add(name);
		if (StrKit.isNotBlank(id)) {
			sql += " AND ID<>? ";
			list.add(id);
		}
		return ServiceFacade.getDaoSupport().queryForInt(sql, list.toArray());

	}

	/**
	 * @Description:校验是否重复
	 * @Param: auth 组织机构
	 * @Param: whCode 仓库
	 * @Param: abcType 物料abc类
	 * @Param: itemGenre 物料组别
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-26 wzy 创建方法
	 */
	public static int getInvTacticsInfo(String whId, String abcType, String itemGenre, String dataAuth) {
		List<Object> list = new ArrayList<Object>();
		list.add(dataAuth);
		String sqlWhere = "";
		if (StrKit.isNotBlank(whId)) {
			sqlWhere += " AND WH_ID=? ";
			list.add(whId);
		} else {
			sqlWhere += " AND WH_ID IS NULL ";
		}
		if (StrKit.isNotBlank(abcType)) {
			sqlWhere += " AND ABC_TYPE=? ";
			list.add(abcType);
		} else {
			sqlWhere += " AND ABC_TYPE IS NULL ";
		}
		if (StrKit.isNotBlank(itemGenre)) {
			sqlWhere += " AND ITEM_GENRE=? ";
			list.add(itemGenre);
		} else {
			sqlWhere += " AND ITEM_GENRE IS NULL ";
		}
		String sql = " SELECT 1 FROM T_WMS_INVENTORY_TACTICS WHERE DATA_AUTH=?  ";

		sql += sqlWhere;
		return ServiceFacade.getDaoSupport().queryForInt(sql, list.toArray());
	}

	/**
	 * @Description: 循环盘点定时器-获取当前未生成盘点的方案
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-28 wzy 创建方法
	 */
	public List<WmsInventoryTactics> getInventoryTacticsTrig() {
		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = " SELECT T.ID,T.INV_WAY,T.INV_RANGE,T.INV_MODE, "
					+ " T.DATA_AUTH,T.TACTICS_UUID,T.IS_DTF_WH,T.INV_SYCLE, COALESCE(T.CYCLE_TIMES,0) AS CYCLE_TIMES,"
					+ " T.CREATE_USER,T.WH_ID,T.ABC_TYPE,T.ITEM_GENRE," + " T.LAST_TRRIGER_TIME ,"
					+ " T.STOCK_DURATION " + "  FROM T_WMS_INVENTORY_TACTICS T "
					+ " WHERE (T.LAST_TRRIGER_TIME IS NULL OR " + " TO_CHAR(T.LAST_TRRIGER_TIME,'YYYY-MM-DD')"
					+ " < TO_CHAR(NOW(),'YYYY-MM-DD') ) " + " AND T.IS_VAILD='Y' ";
		} else {
			sql = " SELECT T.ID,T.INV_WAY,T.INV_RANGE,T.INV_MODE, "
					+ " T.DATA_AUTH,T.TACTICS_UUID,T.IS_DTF_WH,T.INV_SYCLE, COALESCE(T.CYCLE_TIMES,0) AS CYCLE_TIMES,"
					+ " T.CREATE_USER,T.WH_ID,T.ABC_TYPE,T.ITEM_GENRE," + " T.LAST_TRRIGER_TIME ,"
					+ " T.STOCK_DURATION " + "  FROM T_WMS_INVENTORY_TACTICS T "
					+ " WHERE (T.LAST_TRRIGER_TIME IS NULL OR " + " TO_CHAR(T.LAST_TRRIGER_TIME,'YYYY-MM-DD')"
					+ " < TO_CHAR(SYSDATE,'YYYY-MM-DD') ) " + " AND T.IS_VAILD='Y' ";

		}
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, WmsInventoryTactics.class);

	}

	/**
	 * @Description: 循环盘点定时器-获取库存信息
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-28 wzy 创建方法
	 */
	public static List<Map<String, Object>> getWhCodeTrig(WmsInventoryTactics invTactics, String type) {

		Map<String, Object> whereMap = new HashMap<String, Object>();

		String sqlWhere = " ";
		if (StrKit.isNotBlank(invTactics.getWhId())) {
			sqlWhere += " AND T.WH_ID=:WHID ";
			whereMap.put("WHID", invTactics.getWhId());
		}
		if (StrKit.isNotBlank(invTactics.getItemGenre())) {
			sqlWhere += " AND T3.ITEM_GENRE=:ITEMGENRE ";
			whereMap.put("ITEMGENRE", invTactics.getItemGenre());
		}
		if (StrKit.isNotBlank(invTactics.getAbcType())) {
			sqlWhere += " AND T3.ABC_TYPE=:ABCTYPE ";
			whereMap.put("ABCTYPE", invTactics.getAbcType());
		}

		if (StrKit.isNotBlank(invTactics.getStockDuration())) {

			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				sqlWhere += " And (T.INSTOCK_TIME + (:STOCK_DURATION || 'day') ::INTERVAL )  <= NOW() ";
			} else {
				sqlWhere += " And (T.INSTOCK_TIME + :STOCK_DURATION )  <= SYSDATE ";
			}
			whereMap.put("STOCK_DURATION", invTactics.getStockDuration());
		}
		String sqlQuery;
		switch (type) {
		case "1":
			sqlQuery = " T.WH_ID ";
			break;

		default:
			sqlQuery = " T.ITEM_CODE_ID ";
			break;
		}

		String sql = " SELECT  " + sqlQuery + " FROM  T_WMS_STOCK_INFO T "
				+ " LEFT JOIN T_CO_ITEM T1 ON T1.DATA_AUTH = T.DATA_AUTH " + " AND T.ITEM_CODE_ID = T1.ID "
				+ " LEFT JOIN T_CO_ITEM_EXTEND T3 ON T3.ITEM_ID = T1.ID "
				+ " LEFT JOIN T_WMS_AREA T2 ON T2.DATA_AUTH = T.DATA_AUTH " + " AND T.WH_ID = T2.ID "
				+ " WHERE T.DATA_AUTH=:DATAAUTH AND T.STATUS='2' ";

		whereMap.put("DATAAUTH", invTactics.getDataAuth());

		switch (type) {
		case "1":
			sql = "SELECT WH_ID FROM (" + sql + sqlWhere + " GROUP BY t.WH_ID ) TT ";
			break;

		default:
			sql = "SELECT COUNT(ITEM_CODE_ID) AS TYPE from (" + sql + sqlWhere + " GROUP BY t.ITEM_CODE_ID ) TT ";
			break;
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, whereMap);

		return list;
	}

	/**
	 * @Description: 循环盘点定时器-获取库存信息
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-28 wzy 创建方法
	 */
	public static List<WmsStockInfo> getWmsStockTrig(WmsInventoryTactics invTactics, double capacity, String way,
			String WhId) {

		Map<String, Object> whereMap = new HashMap<String, Object>();
		String sqlWhere = " ";
		if (StrKit.isNotBlank(WhId)) {
			sqlWhere += " AND T.WH_ID=:WHID ";
			whereMap.put("WHID", WhId);
		} else if (StrKit.isNotBlank(invTactics.getWhId())) {
			sqlWhere += " AND T.WH_ID=:WHID ";
			whereMap.put("WHID", invTactics.getWhId());
		}
		if (StrKit.isNotBlank(invTactics.getItemGenre())) {
			sqlWhere += " AND T3.ITEM_GENRE=:ITEMGENRE ";
			whereMap.put("ITEMGENRE", invTactics.getItemGenre());
		}
		if (StrKit.isNotBlank(invTactics.getAbcType())) {
			sqlWhere += " AND T3.ABC_TYPE=:ABCTYPE ";
			whereMap.put("ABCTYPE", invTactics.getAbcType());
		}

		if (StrKit.isNotBlank(invTactics.getStockDuration())) {

			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				sqlWhere += " And (T.INSTOCK_TIME + (:STOCK_DURATION || 'day') ::INTERVAL )  <= NOW() ";
			} else {
				sqlWhere += " And (T.INSTOCK_TIME + :STOCK_DURATION )  <= SYSDATE ";
			}
			whereMap.put("STOCK_DURATION", invTactics.getStockDuration());
		}

		if (StrKit.isNotBlank(invTactics.getStockDuration())) {

			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				sqlWhere += " And (t.INSTOCK_TIME + (:STOCK_DURATION || 'day') ::INTERVAL )  <= NOW() ";
			} else {
				sqlWhere += " And (t.INSTOCK_TIME + :STOCK_DURATION )  <= SYSDATE ";
			}
			whereMap.put("STOCK_DURATION", invTactics.getStockDuration());
		}

		String sqlRownum = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sqlRownum = " row_number() over() as rownum, ";
		}

		String sql = " SELECT " + sqlRownum + " SUM(T.ITEM_QTY) ITEM_QTY,T.ITEM_CODE_ID,WH_ID "
				+ " FROM  T_WMS_STOCK_INFO T " + " LEFT JOIN T_CO_ITEM T1 ON T1.DATA_AUTH = T.DATA_AUTH "
				+ " AND T.ITEM_CODE_ID = T1.ID " + " LEFT JOIN T_CO_ITEM_EXTEND T3 ON T3.ITEM_ID = T1.ID "
				+ " WHERE T.DATA_AUTH=:DATAAUTH AND T.STATUS='2' ";

		String orderSql = " GROUP  BY T.WH_ID,T.ITEM_CODE_ID ORDER BY T.ITEM_CODE_ID ";
		if (way.equals("1")) {
			sql += sqlWhere + orderSql;
		} else {
			sql = "SELECT ITEM_QTY,WH_ID,ITEM_CODE_ID FROM ( " + sql + sqlWhere + orderSql
					+ " ) TT WHERE  ROWNUM<=:CAPACITY ORDER BY ROWNUM ASC ";
			whereMap.put("CAPACITY", capacity);
		}

		whereMap.put("DATAAUTH", invTactics.getDataAuth());

		return ServiceFacade.getDaoSupport().queryForBeanList(sql, whereMap, WmsStockInfo.class);

	}

	/**
	 * @Description: 循环盘点定时器-新增盘点单号
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-28 wzy 创建方法
	 */
	public void addInventoryDoc(String id, String userId, String dataAuth, String docNo, String tachticsUuid,
			String tachticsId, String invWay, String invRange, String invMode, String docType, String docCreateType,
			String isUploadErp, String isUrgent, String invDocStatus) {
		WmsInventoryDoc inventoryDoc = new WmsInventoryDoc();
		inventoryDoc.setCreateUser(userId);
		inventoryDoc.setCreateTime(DateKit.currentTime());
		inventoryDoc.setDataAuth(dataAuth);
		inventoryDoc.setDocNo(docNo);
		inventoryDoc.setTachticsUuid(tachticsUuid);
		inventoryDoc.setTachticsId(tachticsId);
		inventoryDoc.setInvWay(invWay);
		inventoryDoc.setInvRange(invRange);
		inventoryDoc.setInvMode(invMode);
		inventoryDoc.setId(id);
		inventoryDoc.setDocType(docType);
		inventoryDoc.setDocCreateType(docCreateType);
		inventoryDoc.setIsUploadErp(isUploadErp);
		inventoryDoc.setIsUrgent(isUrgent);
		inventoryDoc.setInvDate(DateKit.currentTime());
		inventoryDoc.setInvDocStatus(invDocStatus);
		ServiceFacade.getDaoSupport().insert(inventoryDoc);
	}

	/**
	 * @Description: 循环盘点定时器-新增盘点物料
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-28 wzy 创建方法
	 */
	public void addInventoryItem(String id, String userId, String dataAuth, String docId, String itemCode,
			String itemCodeId, BigDecimal itemQty, String whCode) {
		WmsInventoryItem inventoryItem = new WmsInventoryItem();
		inventoryItem.setCreateUser(userId);
		inventoryItem.setCreateTime(DateKit.currentTime());
		inventoryItem.setDataAuth(dataAuth);
		inventoryItem.setDocId(docId);
		inventoryItem.setId(id);
		inventoryItem.setItemCodeId(itemCodeId);
		inventoryItem.setStockQty(itemQty);
		inventoryItem.setWhId(whCode);
		inventoryItem.setItemStatus("1");
		ServiceFacade.getDaoSupport().insert(inventoryItem);
	}

	/**
	 * @Description: 循环盘点定时器-新增盘点明细
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-28 wzy 创建方法
	 */
	public void addInventoryDetail(String docId, String itemId, String whCode, WmsInventoryTactics inventoryTactics) {
		String insSql = "";
		String whereSql = "";
		List<Object> objList = new ArrayList<Object>();
		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			insSql = "INSERT INTO T_WMS_INVENTORY_DETAIL(" + "ITEM_ID,ITEM_SN, "
					+ " STOCK_QTY,INV_QTY,PROFIT_QTY,INV_STATUS,"
					+ " WH_ID,DISTRICT_ID,STORAGE_ID,INV_RESULT,ERP_STATUS,ERP_TIME,"
					+ " ERP_MSG,PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,"
					+ " AUDIT_EMP,AUDIT_TIME,ID,CREATE_USER," + " CREATE_TIME,DATA_AUTH,ITEM_CODE_ID,ITEM_LOT) "
					+ " SELECT T2.ID, T.ITEM_SN, " + " T.ITEM_QTY,0,0,'1',"
					+ " T.WH_ID,T.DISTRICT_ID,T.STORAGE_ID,NULL,'N',NULL,"
					+ " NULL,T.PACK_FIRST,T.PACK_SECOND, T.PACK_THIRD, T.PACK_FORTH,NULL, "
					+ " NULL, NULL, F_C_GETNEWID(),?,SYSDATE,T.DATA_AUTH,T.ITEM_CODE_ID,T.ITEM_LOT "
					+ " FROM T_WMS_STOCK_INFO T \r\n" + " LEFT JOIN T_WMS_INVENTORY_ITEM T2\r\n"
					+ "   ON T2.ITEM_CODE_ID = T.ITEM_CODE_ID\r\n" + "  AND T2.DATA_AUTH = T.DATA_AUTH\r\n"
					+ "  AND T2.WH_ID = T.WH_ID\r\n" + " LEFT JOIN T_CO_ITEM T3\r\n"
					+ "				ON T3.ID = T.ITEM_CODE_ID \r\n" + "			 AND T3.DATA_AUTH = T.DATA_AUTH\r\n"
					+ " LEFT JOIN T_CO_ITEM_EXTEND T4 ON T3.ID = T4.ITEM_ID " + "WHERE T2.ID =? \r\n"
					+ "  AND T2.DOC_ID =? \r\n"
					+ " AND T.ITEM_SN NOT IN (SELECT ITEM_SN FROM  T_WMS_INVENTORY_DETAIL A "
					+ " LEFT JOIN T_WMS_INVENTORY_ITEM C ON A.ITEM_ID = C.ID "
					+ " LEFT JOIN T_WMS_INVENTORY_DOC B ON C.DOC_ID = B.ID " + " AND A.DATA_AUTH =B.DATA_AUTH "
					+ " WHERE (B.TACHTICS_UUID<> ? OR B.TACHTICS_UUID IS NULL ) "
					+ " AND B.INV_DOC_STATUS IN('1','2','3') " + " AND A.DATA_AUTH=?) " + "	AND T.DATA_AUTH =? \r\n"
					+ "	AND T.WH_ID =? \r\n" + "	AND T.STATUS = '2'";
		} else {
			insSql = "INSERT INTO T_WMS_INVENTORY_DETAIL(" + "ITEM_ID,ITEM_SN, "
					+ " STOCK_QTY,INV_QTY,PROFIT_QTY,INV_STATUS,"
					+ " WH_ID,DISTRICT_ID,STORAGE_ID,INV_RESULT,ERP_STATUS,ERP_TIME,"
					+ " ERP_MSG,PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,"
					+ " AUDIT_EMP,AUDIT_TIME,ID,CREATE_USER," + " CREATE_TIME,DATA_AUTH,ITEM_CODE_ID,ITEM_LOT) "
					+ " SELECT T2.ID, T.ITEM_SN, " + " T.ITEM_QTY,0,0,'1',"
					+ " T.WH_ID,T.DISTRICT_ID,T.STORAGE_ID,NULL,'N',NULL,"
					+ " NULL,T.PACK_FIRST,T.PACK_SECOND, T.PACK_THIRD, T.PACK_FORTH,NULL, "
					+ " NULL, NULL, F_C_GETNEWID(),?,now(),T.DATA_AUTH,T.ITEM_CODE_ID,T.ITEM_LOT "
					+ " FROM T_WMS_STOCK_INFO T \r\n" + " LEFT JOIN T_WMS_INVENTORY_ITEM T2\r\n"
					+ "   ON T2.ITEM_CODE_ID = T.ITEM_CODE_ID\r\n" + "  AND T2.DATA_AUTH = T.DATA_AUTH\r\n"
					+ "  AND T2.WH_ID = T.WH_ID\r\n" + " LEFT JOIN T_CO_ITEM T3\r\n"
					+ "				ON T3.ID = T.ITEM_CODE_ID \r\n" + "			 AND T3.DATA_AUTH = T.DATA_AUTH\r\n"
					+ " LEFT JOIN T_CO_ITEM_EXTEND T4 ON T3.ID = T4.ITEM_ID " + "WHERE T2.ID =? \r\n"
					+ "  AND T2.DOC_ID =? \r\n"
					+ " AND T.ITEM_SN NOT IN (SELECT ITEM_SN FROM  T_WMS_INVENTORY_DETAIL A "
					+ " LEFT JOIN T_WMS_INVENTORY_ITEM C ON A.ITEM_ID = C.ID "
					+ " LEFT JOIN T_WMS_INVENTORY_DOC B ON C.DOC_ID = B.ID " + " AND A.DATA_AUTH =B.DATA_AUTH "
					+ " WHERE (B.TACHTICS_UUID<> ? OR B.TACHTICS_UUID IS NULL ) "
					+ " AND B.INV_DOC_STATUS IN('1','2','3') " + " AND A.DATA_AUTH=?) " + "	AND T.DATA_AUTH =? \r\n"
					+ "	AND T.WH_ID =? \r\n" + "	AND T.STATUS = '2'";
		}
		objList.add(inventoryTactics.getCreateUser());
		objList.add(itemId);
		objList.add(docId);
		objList.add(inventoryTactics.getTacticsUuid());
		objList.add(inventoryTactics.getDataAuth());
		objList.add(inventoryTactics.getDataAuth());
		objList.add(whCode);

		if (StrKit.isNotBlank(inventoryTactics.getWhId())) {
			insSql += "           AND T.WH_ID = ?\r\n";
			objList.add(inventoryTactics.getWhId());
		}
		if (StrKit.isNotBlank(inventoryTactics.getItemGenre())) {
			insSql += "           AND T4.ITEM_GENRE = ?\r\n";
			objList.add(inventoryTactics.getItemGenre());
		}

		if (StrKit.isNotBlank(inventoryTactics.getAbcType())) {
			insSql += "           AND T4.ABC_TYPE = ?\r\n";
			objList.add(inventoryTactics.getAbcType());
		}

		if (StrKit.isNotBlank(inventoryTactics.getStockDuration())) {

			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				insSql += " And (T.INSTOCK_TIME + (? || 'day') ::INTERVAL )  <= NOW() ";
			} else {
				insSql += " And (T.INSTOCK_TIME + ? )  <= SYSDATE ";
			}
			objList.add(inventoryTactics.getStockDuration());
		}
		ServiceFacade.getDaoSupport().executeSQL(insSql, objList.toArray());
	}

	public void editWmsStockInfo(String docNo, String itemId, WmsInventoryTactics invTactics, String whCode) {
		// TODO Auto-generated method stub

		String sql = "";
		String whereSql = "";
		List<Object> objList = new ArrayList<Object>();

		sql = "UPDATE T_WMS_STOCK_INFO T\r\n";
		if (invTactics.getInvWay().equals("1")) {
			sql += "   SET STATUS = '6'\r\n";
		} else {
			sql += "   SET STATUS = '7'\r\n";
		}

		sql += "  WHERE EXISTS\r\n" + " (SELECT *\r\n" + "          FROM T_WMS_STOCK_INFO A\r\n"
				+ "          LEFT JOIN T_CO_ITEM B\r\n" + "            ON B.ID = A.ITEM_CODE_ID \r\n"
				+ "           AND A.DATA_AUTH = B.DATA_AUTH\r\n"
				+ " LEFT JOIN T_CO_ITEM_EXTEND T4 ON B.ID = T4.ITEM_ID "
				+ "          LEFT JOIN T_WMS_INVENTORY_ITEM C\r\n"
				+ "            ON C.ITEM_CODE_ID = A.ITEM_CODE_ID\r\n" + "           AND C.WH_ID = A.WH_ID\r\n"
				+ "           AND C.DATA_AUTH = A.DATA_AUTH\r\n" + "         WHERE A.ID = T.ID\r\n"
				+ "           AND A.STATUS = '2'\r\n" + "           AND C.ID = ?\r\n"
				+ "           AND C.DOC_ID = ?\r\n" + "           AND A.ITEM_SN NOT IN\r\n"
				+ "               (SELECT ITEM_SN\r\n" + "                  FROM T_WMS_INVENTORY_DETAIL A\r\n "
				+ " LEFT JOIN T_WMS_INVENTORY_ITEM C ON A.ITEM_ID = C.ID "
				+ "                  LEFT JOIN T_WMS_INVENTORY_DOC B\r\n" + "                    ON C.DOC_ID = B.ID\r\n"
				+ "                   AND A.DATA_AUTH = B.DATA_AUTH\r\n"
				+ "                 WHERE (B.TACHTICS_UUID <> ? OR B.TACHTICS_UUID IS NULL)\r\n"
				+ "                   AND B.INV_DOC_STATUS IN ('1', '2', '3')\r\n"
				+ "                   AND A.DATA_AUTH = ?)\r\n" + "           AND A.WH_ID = ?\r\n"
				+ "           AND A.DATA_AUTH = ?\r\n";

		objList.add(itemId);
		objList.add(docNo);
		objList.add(invTactics.getTacticsUuid());
		objList.add(invTactics.getDataAuth());
		objList.add(whCode);
		objList.add(invTactics.getDataAuth());
		if (StrKit.isNotBlank(invTactics.getWhId())) {
			sql += "           AND A.WH_ID = ? ";
			objList.add(invTactics.getWhId());
		}
		if (StrKit.isNotBlank(invTactics.getItemGenre())) {
			sql += "           AND T4.ITEM_GENRE = ?\r\n";
			objList.add(invTactics.getItemGenre());
		}

		if (StrKit.isNotBlank(invTactics.getAbcType())) {
			sql += "           AND T4.ABC_TYPE = ?\r\n";
			objList.add(invTactics.getAbcType());
		}

		if (StrKit.isNotBlank(invTactics.getStockDuration())) {

			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				sql += " And (A.INSTOCK_TIME + (? || 'day') ::INTERVAL )  <= NOW() ";
			} else {
				sql += " And (A.INSTOCK_TIME + ? )  <= SYSDATE ";
			}
			objList.add(invTactics.getStockDuration());
		}

		sql += ")";
		ServiceFacade.getDaoSupport().executeSQL(sql, objList.toArray());

	}
}
