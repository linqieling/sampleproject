package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.wmsinfo.inventory.WmsInventoryDetail;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.util.db.EnumDbType;


import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryItem;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.vo.InventoryDetailVo;
/**
 * @Title 盘点操作公用类
 * @Description 盘点操作公用类
 * @ClassName BussInventory
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-27 wzy 创建类 
 */
public class InventoryDao {

	/**
	 * 
	 * @MethodName: getWhCode
	 * @Description:  获取仓库信息
	 * @author wzy
	 * @param arenSn 编码
	 * @param dataAuth 组织机构
	 * @param type 仓库类型
	 * @return List<Map<String, Object>>
	 * @date 2022-09-27
	 */
	public List<SelectorDataSourceVo> getWhCode(String[] arenSn, String dataAuth, String type) {
		List<Object> list = new ArrayList<Object>();
		String sql=" SELECT  ID AS value ,AREA_NAME AS label "
				 + " FROM T_WMS_AREA "
				 + " WHERE 1=1";
		if (StrKit.isNotBlank(dataAuth)) {
			sql+=" AND DATA_AUTH =?";
			list.add(dataAuth);
		}
		if (StrKit.isNotBlank(type)) {
			sql+=" AND AREA_TYPE =?";
			list.add(type);
		}
		if (StrKit.isNotBlank(arenSn) && arenSn.length>0) {
			sql+=" AND SUPERIOR_ID IN ( ";
			for (int i = 0; i < arenSn.length; i++) {
				if(i==0) {
					sql+=" ?";
					list.add(arenSn[i].trim());
				}else {
					sql+=" ,? ";
					list.add(arenSn[i].trim());
				}
			}
			sql+= " ) ";
		}
		
		
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, list.toArray(),SelectorDataSourceVo.class);
		 
	}
	
	/**
	 * 
	 * @MethodName: querySumItem/querySumItem/querySumItemSql
	 * @Description:  获取物料汇总信息
	 * @author wzy
	 * @param itemCode 物料编码
	 * @param custCode 客户编码
	 * @param supCode 供应商编码
	 * @param storeEmp 库管员
	 * @param whCode 仓库编码
	 * @param districtCode 库区编码
	 * @param storageCode 库位编码
	 * @param dataAuth 组织机构
	 * @param page 分页
	 * @return PagingResult
	 * @date 2022-09-29
	 */
	public PagingResult<Map<String, Object>> querySumItemByPage(String itemCode,String custCode,String supCode,
			String storeEmp,String whCode,String districtCode,String storageCode,String auth,
			Pager page){
		Map<String, Object> maps = querySumItemSql(itemCode, custCode, supCode, storeEmp, whCode, districtCode, storageCode, auth);
		String querySql= StrKit.toString(maps.get("sql"));
		Map<String, Object> sqlParaMap = (Map<String, Object>) maps.get("whereMap");
		PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String,Object>>();
		pagingResult =  ServiceFacade.getDaoSupport().pageForMapList(querySql, page, sqlParaMap);
		pagingResult=ServiceFacade.getDaoSupport().convertMapKey(pagingResult, MapKeyCaseType.UPPER);
		return pagingResult;
	}
	public List<Map<String, Object>> querySumItem(String itemCode,String custCode,String supCode,
			String storeEmp,String whCode,String districtCode,String storageCode,String auth){
		Map<String, Object> maps = querySumItemSql(itemCode, custCode, supCode, storeEmp, whCode, districtCode, storageCode, auth);
		String querySql= StrKit.toString(maps.get("sql"));
		Map<String, Object> sqlParaMap = (Map<String, Object>) maps.get("whereMap");
		List<Map<String, Object>> pagingResult = new ArrayList<Map<String,Object>>();
		pagingResult =  ServiceFacade.getDaoSupport().queryForMapList(querySql, sqlParaMap);
		
		return pagingResult;
	}
	 public Map<String, Object> querySumItemSql(String itemCode,String custCode,String supCode,
			String storeEmp,String whCode,String districtCode,String storageCode,String auth){
		String sql = "SELECT A.ITEM_CODE,SUM(T.ITEM_QTY) ITEM_NUM,A.ITEM_NAME,B.ITEM_SPEC,D.AREA_NAME, "
				+ "  D.AREA_SN AS WH_CODE,T.WH_ID,T.ITEM_CODE_ID " 
				+ " FROM T_WMS_STOCK_INFO T "
				+ " LEFT JOIN T_CO_ITEM A ON A.ID=T.ITEM_CODE_ID AND A.DATA_AUTH=T.DATA_AUTH "
				+ " LEFT JOIN T_CO_ITEM B ON B.ID=T.ITEM_CODE_ID AND B.DATA_AUTH=T.DATA_AUTH "
				+ "	LEFT JOIN T_WMS_AREA D ON D.ID=T.WH_ID AND D.DATA_AUTH=T.DATA_AUTH ";
		Map<String, Object> sqlParaMap = new HashMap<String, Object>();
		String sqlWhere = "";	
		Map<String, Object> map=new HashMap<String, Object>();
		if (StrKit.isNotBlank(itemCode)) {
			itemCode = itemCode.replace(" ", "");
			sqlWhere += " and t.ITEM_CODE_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,itemCode,"itemCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(custCode)) {
			custCode = custCode.replace(" ", "");
			sqlWhere += " and t.CUST_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,custCode,"custCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
			//sqlParaMap.put("custCode", custCode);
		}
		if (StrKit.isNotBlank(supCode)) {
			supCode = supCode.replace(" ", "");
			sqlWhere += " and t.SUPPLIER_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,supCode,"supCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(whCode)) {
			whCode = whCode.replace(" ", "");
			String whSql = " and t.WH_ID in ( ";
			map= this.setSqlWhereMap(whSql,whCode,"whCode");
			whSql=map.get("sqlWhere").toString();
			if (null!=((Map<String, Object>) map.get("sqlMap")) && ((Map<String, Object>) map.get("sqlMap")).size()>0) {
				sqlWhere+=whSql;
				sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
			}
		}
		if (StrKit.isNotBlank(districtCode)) {
			districtCode = districtCode.replace(" ", "");
			sqlWhere += " and t.DISTRICT_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,districtCode,"districtCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(storageCode)) {
			storageCode = storageCode.replace(" ", "");
			sqlWhere += " and t.STORAGE_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,storageCode,"storageCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(storeEmp)) {
			sql += "LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL C \r\n" + 
					"		ON C.CONTROL_VALUE = T.ITEM_CODE_ID AND CONTROL_TYPE='2'\r\n" + 
					"		AND C.DATA_AUTH = T.DATA_AUTH \r\n" + 
					"		LEFT JOIN T_WMS_ITEM_CONTROL E ON E.ID = C.CONTROL_ID\r\n" + 
					"		AND E.DATA_AUTH = T.DATA_AUTH ";
			sqlWhere += " and  E.STORE_EMP=:storeEmp";
			sqlParaMap.put("storeEmp", storeEmp);
		}
		//状态改成 人工关结 6，审核通过8，审核拒绝9 yyz
		sql += "WHERE 1=1 AND NOT EXISTS(SELECT 1 FROM T_WMS_INVENTORY_DETAIL A WHERE A.ITEM_SN=T.ITEM_SN"
				+ " AND A.DATA_AUTH=:AUTH AND EXISTS ( SELECT 1 FROM T_WMS_INVENTORY_ITEM T2 "
				+ " LEFT JOIN T_WMS_INVENTORY_DOC T3 ON T3.ID = T2.DOC_ID  "
				+ " WHERE INV_DOC_STATUS NOT IN('6','8','9') AND T3.DATA_AUTH=:AUTH "
				+ " AND T2.ID = A.ITEM_ID ) ) AND T.STATUS=:STATE AND T.DATA_AUTH=:AUTH ";
		String groupSql = " GROUP BY A.ITEM_CODE, A.ITEM_NAME, B.ITEM_SPEC, "
				+ " D.AREA_NAME, D.AREA_SN,T.WH_ID,T.ITEM_CODE_ID ";
		String querySql = sql+sqlWhere+groupSql;
		sqlParaMap.put("AUTH", auth);
		sqlParaMap.put("STATE", "2");
		Map<String, Object> maps = new HashMap<String, Object>();
		maps.put("sql", querySql);
		maps.put("whereMap", sqlParaMap);
		return maps;
	}
	/**
	 * 
	 * @MethodName: queryStockItem
	 * @Description:  获取库存物料信息
	 * @author wzy
	 * @param itemCode 物料编码
	 * @param custCode 客户编码
	 * @param supCode 供应商编码
	 * @param storeEmp 库管员
	 * @param whCode 仓库编码
	 * @param districtCode 库区编码
	 * @param storageCode 库位编码
	 * @param dataAuth 组织机构
	 * @param page 分页
	 * @return PagingResult
	 * @date 2022-09-29
	 */
	public PagingResult<Map<String, Object>> queryStockItem(String itemCode,String custCode,String supCode,
			String storeEmp,String whCode,String districtCode,String storageCode,String auth,String itemSn,
			Pager page){
		Map<String, Object> sqlParaMap = new HashMap<String, Object>();
		String sql = "SELECT T.ID,T.ITEM_SN,T.ITEM_QTY,T6.ITEM_CODE AS STOCK_ITEM_CODE,"
				+ "T1.AREA_NAME WH_NAME,T2.AREA_NAME DISTRICT_NAME,"
				+ "T3.AREA_NAME STORAGE_NAME,T6.ITEM_NAME AS STOCK_ITEM_NAME,T6.ITEM_SPEC AS STOCK_ITEM_SPEC,"
				+ "T6.ID AS ITEM_ID,T.PACK_FIRST,"
				+ "T.PACK_SECOND, T.ITEM_LOT, T.PACK_THIRD,T.PACK_FORTH,T1.ID AS WH_CODE,T2.ID AS DISTRICT_CODE,T3.ID AS STORAGE_CODE "
				+ "FROM T_WMS_STOCK_INFO T "
				+ "LEFT JOIN T_WMS_AREA T1 ON T1.ID=T.WH_ID AND T1.DATA_AUTH=T.DATA_AUTH "
				+ "LEFT JOIN T_WMS_AREA T2 ON T2.ID=T.DISTRICT_ID AND T2.DATA_AUTH=T.DATA_AUTH  "
				+ "LEFT JOIN T_WMS_AREA T3 ON T3.ID=T.STORAGE_ID AND T3.DATA_AUTH=T.DATA_AUTH  "
				+ "LEFT JOIN T_CO_ITEM T6 ON T6.ID=T.ITEM_CODE_ID AND T6.DATA_AUTH=T.DATA_AUTH  ";
		
		String sqlWhere = "";
		if (StrKit.isNotBlank(storeEmp)) {
			sql += "LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL T7 \r\n" + 
					"		ON T7.CONTROL_VALUE = T.ITEM_CODE_ID AND T7.CONTROL_TYPE='2'\r\n" + 
					"		AND T7.DATA_AUTH = T.DATA_AUTH \r\n" + 
					"		LEFT JOIN T_WMS_ITEM_CONTROL T8 ON T8.ID = T7.CONTROL_ID\r\n" + 
					"		AND T8.DATA_AUTH = T.DATA_AUTH";
			sqlWhere += " AND  t8.STORE_EMP=:STOREEMP";
			sqlParaMap.put("STOREEMP", storeEmp);;
		}
		//状态改成 人工关结 6，审核通过8，审核拒绝9 yyz
		sql += " WHERE NOT EXISTS(SELECT 1 FROM T_WMS_INVENTORY_DETAIL A WHERE A.ITEM_SN=T.ITEM_SN"
				+ " AND A.DATA_AUTH=:AUTH AND EXISTS ( SELECT 1 FROM T_WMS_INVENTORY_ITEM T2 "
				+ " LEFT JOIN T_WMS_INVENTORY_DOC T3 ON T2.DOC_ID = T3.ID "
				+ " WHERE INV_DOC_STATUS NOT IN('6','8','9') AND T3.DATA_AUTH=:AUTH AND T2.ID = A.ITEM_ID )) AND T.STATUS=:STATE AND T.DATA_AUTH=:AUTH ";
		sqlParaMap.put("AUTH", auth);

		sqlParaMap.put("STATE", "2");
		Map<String, Object> map=new HashMap<String, Object>();
		if (StrKit.isNotBlank(itemCode)) {
			itemCode = itemCode.replace(" ", "");
			sqlWhere += " and t.ITEM_CODE_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,itemCode,"itemCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(custCode)) {
			custCode = custCode.replace(" ", "");
			sqlWhere += " and t.CUST_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,custCode,"custCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
			//sqlParaMap.put("custCode", custCode);
		}
		if (StrKit.isNotBlank(supCode)) {
			supCode = supCode.replace(" ", "");
			sqlWhere += " and t.SUPPLIER_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,supCode,"supCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(whCode)) {
			whCode = whCode.replace(" ", "");
			String whSql = " and t.WH_ID in ( ";
			map= this.setSqlWhereMap(whSql,whCode,"whCode");
			whSql=map.get("sqlWhere").toString();
			if (null!=((Map<String, Object>) map.get("sqlMap")) && ((Map<String, Object>) map.get("sqlMap")).size()>0) {
				sqlWhere+=whSql;
				sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
			}
		}
		if (StrKit.isNotBlank(itemSn)) {
			sqlWhere += " and t.ITEM_SN =:itemSn ";
			sqlParaMap.put("itemSn", itemSn);
		}
		if (StrKit.isNotBlank(districtCode)) {
			districtCode = districtCode.replace(" ", "");
			sqlWhere += " and t.DISTRICT_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,districtCode,"districtCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(storageCode)) {
			storageCode = storageCode.replace(" ", "");
			sqlWhere += " and t.STORAGE_ID in ( ";
			map= this.setSqlWhereMap(sqlWhere,storageCode,"storageCode");
			sqlWhere=map.get("sqlWhere").toString();
			sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		String sql1 = sql+sqlWhere + " ORDER BY T6.ITEM_CODE ";
		PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String,Object>>();
		pagingResult =  ServiceFacade.getDaoSupport().pageForMapList(sql1, page, sqlParaMap);
		pagingResult=ServiceFacade.getDaoSupport().convertMapKey(pagingResult, MapKeyCaseType.UPPER);
		return pagingResult;
	}
	
	/**
     * @Description: 将sql参数放入map中
     * @Param: sqlWhere sql条件语句 
     * @Param: Parameter 参数 
     * @Param: where 指代参数 ：xxx
     * @Return:  map
     * @Author: wzy
     * @ChangeLog: 2022-10-9 wzy 创建方法
     */
	public  Map<String, Object> setSqlWhereMap(String sqlWhere,String parameter, String where){
		if(parameter.indexOf("[")!=-1) {
			parameter=parameter.substring(1, parameter.length());
		}
		if(parameter.indexOf("]")!=-1) {
			parameter=parameter.substring(0, parameter.length()-1);
		}
		//parameter=parameter.substring(1, parameter.length()-1);
		String[] parameters = StrKit.splitToArray(parameter,',');
		Map<String, Object> map = new HashMap<String, Object>();
		List<Map<String, String>> list= new ArrayList<Map<String,String>>();
		Map<String, Object> sqlMap = new HashMap<String, Object>();
		for (int i = 0; i < parameters.length; i++) {
			if(i==0) {
				sqlWhere+=":"+where+i;
				map.put(where+i,parameters[i]);
			}else {
				sqlWhere+=",:"+where+i;
				map.put(where+i,parameters[i]);
			}
		}
		sqlWhere+=" ) ";
		sqlMap.put("sqlWhere", sqlWhere);
		sqlMap.put("sqlMap", map);
		return sqlMap;
	}
	
	/**
	 * 
	 * @MethodName: insertInvDetail
	 * @Description:  保存盘点明细信息
	 * @author wzy
	 * @param custCode 客户编码
	 * @param supCode 供应商编码
	 * @param storeEmp 库管员
	 * @param type 1.新增 2.修改 
	 * @param districtCode 库区编码
	 * @param storageCode 库位编码
	 * @param auth 组织机构
	 * @param docNo 盘点单号
	 * @param userId 操作员
	 * @return 、 
	 * @date 2022-09-29
	 */
	public  void insertInvDetail(String docNo,String auth,
			String storeEmp,String type,String custCode,String supCode,
			String districtCode,String storageCode,String userId){
		Map<String, Object> sqlParaMap = new HashMap<String, Object>();
		String sql = " INSERT INTO T_WMS_INVENTORY_DETAIL "
				+ " ( ID,DATA_AUTH,CREATE_TIME,CREATE_USER, "
				+ " ITEM_ID,ITEM_LOT,ITEM_SN,STOCK_QTY, "
				+ " PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,"
				+ " WH_ID,DISTRICT_ID,STORAGE_ID,INV_STATUS,ITEM_CODE_ID) ";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql+= "SELECT F_C_GETNEWID(), ?,now(),?, "
					+ " T1.ID,T.ITEM_LOT,T.ITEM_SN,T.ITEM_QTY, "
					+ " T.PACK_FIRST,T.PACK_SECOND, T.PACK_THIRD,T.PACK_FORTH, "
					+ " T.WH_ID,T.DISTRICT_ID,T.STORAGE_ID,'1',T.ITEM_CODE_ID "
					+ "FROM T_WMS_STOCK_INFO T "
					+ " LEFT JOIN T_WMS_INVENTORY_ITEM T1 "
					+ " ON T.ITEM_CODE_ID = T1.ITEM_CODE_ID "
					+ " AND T1.DATA_AUTH = T.DATA_AUTH "
					+ " AND coalesce(T.WH_ID,'0') = coalesce(T1.WH_ID,'0') ";
		}else {
			sql+= "SELECT F_C_GETNEWID(), ?,SYSDATE,?, "
				+ " T1.ID,T.ITEM_LOT,T.ITEM_SN,T.ITEM_QTY, "
				+ " T.PACK_FIRST,T.PACK_SECOND, T.PACK_THIRD,T.PACK_FORTH, "
				+ " T.WH_ID,T.DISTRICT_ID,T.STORAGE_ID,'1',T.ITEM_CODE_ID "
				+ "FROM T_WMS_STOCK_INFO T "
				+ " LEFT JOIN T_WMS_INVENTORY_ITEM T1 "
				+ " ON T.ITEM_CODE_ID = T1.ITEM_CODE_ID "
				+ " AND T1.DATA_AUTH = T.DATA_AUTH "
				+ " AND coalesce(T.WH_ID,'0') = coalesce(T1.WH_ID,'0') ";
		}
		
		
		List<Object> list = new ArrayList<Object>();
		list.add(auth);
		list.add(userId);
		
		String sqlWhere = " WHERE 1=1 ";
		if (StrKit.isNotBlank(storeEmp)) {
			sql += "LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL T7 \r\n" + 
					"		ON T7.CONTROL_VALUE = T.ITEM_CODE_ID AND T7.CONTROL_TYPE='2'\r\n" + 
					"		AND T7.DATA_AUTH = T.DATA_AUTH \r\n" + 
					"		LEFT JOIN T_WMS_ITEM_CONTROL T8 ON T8.ID = T7.CONTROL_ID\r\n" + 
					"		AND T8.DATA_AUTH = T.DATA_AUTH";
			sqlWhere += " AND  t8.STORE_EMP=?";
			list.add(storeEmp);
		}
		//状态改成 人工关结 6，审核通过8，审核拒绝9 yyz
		sqlWhere += " AND  NOT EXISTS(SELECT 1 FROM T_WMS_INVENTORY_DETAIL A "
				+ "  LEFT JOIN    T_WMS_INVENTORY_ITEM B "
				+ "  ON A.ITEM_ID = B.ID "
				+ "  WHERE A.ITEM_SN=T.ITEM_SN"
				+ " AND A.DATA_AUTH=? "
				+ " AND EXISTS ( SELECT DOC_NO FROM T_WMS_INVENTORY_DOC T3 "
				+ " WHERE INV_DOC_STATUS NOT IN('6','8','9') "
				+ " AND DATA_AUTH=? AND T3.ID=B.DOC_ID )) "
				+ " AND T.STATUS=? AND T.DATA_AUTH=? ";
		if (StrKit.isNotBlank(custCode)) {
			sqlWhere += " and t.CUST_ID "+" IN ('" + StrKit.join("','", custCode.split(",")) + "')";
		}
		if (StrKit.isNotBlank(supCode)) {
			sqlWhere += " and t.SUPPLIER_ID  " +" IN ('" + StrKit.join("','", supCode.split(",")) + "')";
		}
		if (StrKit.isNotBlank(districtCode)) {
			sqlWhere += " and t.DISTRICT_ID "+" IN ('" + StrKit.join("','", districtCode.split(",")) + "')";
		}
		if (StrKit.isNotBlank(storageCode)) {
			sqlWhere += " and t.STORAGE_ID "+" IN ('" + StrKit.join("','", storageCode.split(",")) + "')";
		}
		list.add(auth);
		list.add(auth);
		list.add("2");
		list.add(auth); 
		sqlWhere += " AND T1.DOC_ID = ?";
		list.add(docNo);
		Object[] arr = list.toArray();
		String insSql = sql+sqlWhere;
		ServiceFacade.getDaoSupport().executeSQL(insSql, arr);
	}
	
	/**
     * @Description:删除前修改库存信息表
     * @Param: userId 用户id
     * @Param: docId 盘点单ID
     * @Param: auth 组织机构
     * @Param: itemId 盘点物料id
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2022-9-29 wzy 创建方法
     */
	public  void editStockInfo(String userId,String status, 
			 String auth, String docId){
		
		String sql3 = " UPDATE T_WMS_STOCK_INFO T SET STATUS =? ,EDIT_USER = ?,EDIT_TIME = ? "
				+ " WHERE DATA_AUTH= ? "
				+ " AND EXISTS "
				+ " ( SELECT 1  FROM "
				+ "  T_WMS_INVENTORY_DETAIL A "
				+ "  LEFT JOIN    T_WMS_INVENTORY_ITEM B "
				+ "  ON A.ITEM_ID = B.ID  "
				+ "  WHERE  B.DOC_ID= ? "
				+ "  AND A.ITEM_SN = T.ITEM_SN "
				+ "  AND A.DATA_AUTH=T.DATA_AUTH "
				+ " AND A.DATA_AUTH = ?  ) ";

		ServiceFacade.getDaoSupport().executeSQL(sql3, new Object[] {status,userId,DateKit.currentTime(), 
				auth, docId, auth });
	}
	
	/**
	 * 
	 * @MethodName: insertInvItem
	 * @Description:  保存盘点物料信息
	 * @author wzy
	 * @param itemCode 物料编码
	 * @param custCode 客户编码
	 * @param supCode 供应商编码
	 * @param storeEmp 库管员
	 * @param whCode 仓库编码
	 * @param districtCode 库区编码
	 * @param storageCode 库位编码
	 * @param dataAuth 组织机构
	 * @param docId 盘点单号
	 * @param userId 操作员
	 * @return 、
	 * @date 2022-09-29
	 */
	public void insertInvItem(String dataAuth,String docId,String itemCode,
			String custCode,String supCode,String whCode,String districtCode,
			String storageCode,String storeEmp,String userId) {
		String sql = " INSERT INTO T_WMS_INVENTORY_ITEM "
				+ " ( ID,DATA_AUTH,DEPT_ID,CREATE_USER,CREATE_TIME, "
				+ " DOC_ID,ITEM_STATUS,"
				+ " STOCK_QTY,WH_ID,ITEM_CODE_ID) ";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql+= "SELECT F_C_GETNEWID(),?,?,?,now(),"
					+ " ?, ?,SUM(T.ITEM_QTY) ITEM_NUM, "
					+ " T.WH_ID,T.ITEM_CODE_ID " +
					" FROM T_WMS_STOCK_INFO T "
					+ "	LEFT JOIN T_WMS_AREA D ON D.ID=T.WH_ID AND D.DATA_AUTH=T.DATA_AUTH ";
		}else {
			sql+= "SELECT F_C_GETNEWID(),?,?,?,SYSDATE,"
					+ " ?,?,SUM(T.ITEM_QTY) ITEM_NUM, "
					+ " T.WH_ID,T.ITEM_CODE_ID " +
					" FROM T_WMS_STOCK_INFO T "
					+ "	LEFT JOIN T_WMS_AREA D ON D.ID=T.WH_ID AND D.DATA_AUTH=T.DATA_AUTH ";
		}
		
		String sqlWhere = ""; 
		List<Object> list = new ArrayList<Object>();
		list.add(dataAuth);
		list.add(dataAuth);
		list.add(userId);
		list.add(docId);
		list.add(1);
		Map<String, Object> map=new HashMap<String, Object>();
		if (StrKit.isNotBlank(itemCode)) {
			
			sqlWhere += " and t.ITEM_CODE_ID  "+" IN ('" + StrKit.join("','", itemCode.split(",")) + "')";
		}
		if (StrKit.isNotBlank(custCode)) {
			sqlWhere += " and t.CUST_ID "+" IN ('" + StrKit.join("','", custCode.split(",")) + "')";
		}
		if (StrKit.isNotBlank(supCode)) {
			sqlWhere += " and t.SUPPLIER_ID  " +" IN ('" + StrKit.join("','", supCode.split(",")) + "')";
		}
		if (StrKit.isNotBlank(whCode)) {
			sqlWhere += " and t.WH_ID  "+" IN ('" + StrKit.join("','", whCode.split(",")) + "')";
		}
		if (StrKit.isNotBlank(districtCode)) {
			sqlWhere += " and t.DISTRICT_ID "+" IN ('" + StrKit.join("','", districtCode.split(",")) + "')";
		}
		if (StrKit.isNotBlank(storageCode)) {
			sqlWhere += " and t.STORAGE_ID "+" IN ('" + StrKit.join("','", storageCode.split(",")) + "')";
		}
		if (StrKit.isNotBlank(storeEmp)) {
			sql += "LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL C \r\n" + 
					"		ON C.CONTROL_VALUE = T.ITEM_CODE_ID AND CONTROL_TYPE='2'\r\n" + 
					"		AND C.DATA_AUTH = T.DATA_AUTH \r\n" + 
					"		LEFT JOIN T_WMS_ITEM_CONTROL E ON E.ID = C.CONTROL_ID\r\n" + 
					"		AND E.DATA_AUTH = T.DATA_AUTH ";
			
		}
		//状态改成 人工关结 6，审核通过8，审核拒绝9 yyz
		sql += "WHERE 1=1 AND NOT EXISTS(SELECT 1 FROM T_WMS_INVENTORY_DETAIL A "
				+ "  LEFT JOIN    T_WMS_INVENTORY_ITEM B "
				+ "  ON A.ITEM_ID = B.ID "
				+ "  WHERE A.ITEM_SN=T.ITEM_SN"
				+ " AND A.DATA_AUTH=? AND EXISTS ( SELECT DOC_NO FROM T_WMS_INVENTORY_DOC T3 "
				+ " WHERE INV_DOC_STATUS NOT IN('6','8','9') AND DATA_AUTH=? "
				+ " AND T3.ID=B.DOC_ID ) ) AND T.STATUS=? AND T.DATA_AUTH=? ";
		String groupSql = " GROUP BY T.ITEM_CODE_ID,D.AREA_NAME,T.WH_ID ";
		list.add(dataAuth);
		list.add(dataAuth);
		list.add("2");
		list.add(dataAuth);
		if (StrKit.isNotBlank(storeEmp)) {
			sqlWhere += " AND  E.STORE_EMP= ? ";
			list.add(storeEmp);
		}
		String querySql = sql+sqlWhere+groupSql;
		Object[] arr = list.toArray();
		ServiceFacade.getDaoSupport().executeSQL(querySql, arr);
	}
	
	/**
     * @Description: 盘点-盘点汇总
     * @Param: id 盘点单号id
     * @Param: page 分页信息
     * @Return:  PagingResult<Map<String, Object>> 分页数据
     * @Author: wzy
     * @ChangeLog: 2022-10-8 wzy 创建方法
     */
	public  PagingResult<Map<String, Object>> getStockItemDoc(String id,Pager page){
		Map<String, String> sqlParaMap = new HashMap<String, String>();
//		String sql = " SELECT T1.AREA_NAME AS \"AREA_NAME\",A.ITEM_CODE AS \"ITEM_CODE\",A.ITEM_NAME AS \"ITEM_NAME\",B.ITEM_SPEC AS \"ITEM_SPEC\",T.STOCK_QTY AS \"STOCK_QTY\" "
//				+ " FROM T_WMS_INVENTORY_ITEM T "
//				+ " LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T.DOC_ID = T2.ID AND T.DATA_AUTH =T2.DATA_AUTH "
//				+ " LEFT JOIN T_WMS_AREA T1 ON T1.ID =T.WH_ID AND T1.DATA_AUTH=T.DATA_AUTH "
//				+ " LEFT JOIN T_CO_ITEM A ON A.ID=T.ITEM_CODE_ID AND A.DATA_AUTH=T.DATA_AUTH "
//				+ " LEFT JOIN T_CO_ITEM B ON B.ID=T.ITEM_CODE_ID AND B.DATA_AUTH=T.DATA_AUTH "
//				+ " WHERE 1=1 ";
//		if (StrKit.isNotBlank(id)) {
//			sql += " AND T2.ID=:ID ";
//			sqlParaMap.put("ID", id);
//		}
		// zy 2023.09.22 分组统计展示数量
		String sql = "SELECT T1.AREA_NAME AS \"AREA_NAME\", A.ITEM_CODE AS \"ITEM_CODE\", A.ITEM_NAME AS \"ITEM_NAME\", B.ITEM_SPEC AS \"ITEM_SPEC\", SUM(T.STOCK_QTY) AS \"STOCK_QTY\"\r\n" + 
				"FROM T_WMS_INVENTORY_ITEM T\r\n" + 
				"LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T.DOC_ID = T2.ID AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				"LEFT JOIN T_WMS_AREA T1 ON T1.ID = T.WH_ID AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"LEFT JOIN T_CO_ITEM A ON A.ID = T.ITEM_CODE_ID AND A.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"LEFT JOIN T_CO_ITEM B ON B.ID = T.ITEM_CODE_ID AND B.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"WHERE 1 = 1 ";
		if (StrKit.isNotBlank(id)) {
			sql += " AND T2.ID=:ID ";
			sqlParaMap.put("ID", id);
		}
		sql += "GROUP BY\r\n" + 
				"	T1.AREA_NAME, A.ITEM_CODE, A.ITEM_NAME, B.ITEM_SPEC";
		PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String,Object>>();
		pagingResult =  ServiceFacade.getDaoSupport().pageForMapList(sql, page, sqlParaMap);
	    return pagingResult;
	}
	
	/**
     * @Description: 盘点-库存明细
     * @Param: id 盘点单号id
     * @Param: page 分页信息
     * @Return:  PagingResult<Map<String, Object>> 分页数据
     * @Author: wzy
     * @ChangeLog: 2022-10-8 wzy 创建方法
     */
	public  PagingResult<Map<String, Object>> getStockItemDetail(String id,Pager page){
		Map<String, String> sqlParaMap = new HashMap<String, String>();
		String sql = "SELECT T.ID AS \"ID\",T6.VALUE AS \"INV_STATUS\", T.ITEM_SN AS \"ITEM_SN\", T2.AREA_NAME AS  \"WH_NAME\", T1.ITEM_SPEC AS \"ITEM_SPEC\", T4.AREA_NAME AS \"DISTRICT_NAME\",\n" +
				"T5.AREA_NAME AS \"STORAGE_NAME\", T1.ITEM_NAME AS \"ITEM_NAME\", T1.ITEM_CODE AS \"ITEM_CODE\",T.STOCK_QTY AS \"STOCK_QTY\"\n" +
				"FROM T_WMS_INVENTORY_DETAIL T\n" +
				"LEFT JOIN T_WMS_INVENTORY_ITEM T8 ON T.ITEM_ID = T8.ID AND T.DATA_AUTH =T8.DATA_AUTH\n" +
				"LEFT JOIN T_WMS_INVENTORY_DOC T7 ON T8.DOC_ID = T7.ID AND T8.DATA_AUTH =T7.DATA_AUTH\n" +
				"LEFT JOIN T_CO_ITEM T1 ON T1.ID = T.ITEM_CODE_ID AND T1.DATA_AUTH = T.DATA_AUTH\n" +
				"LEFT JOIN T_WMS_AREA T2 ON T2.ID = T.WH_ID AND T2.DATA_AUTH = T.DATA_AUTH\n" +
				"LEFT JOIN T_WMS_AREA T4 ON T4.ID = T.DISTRICT_ID AND T4.DATA_AUTH = T.DATA_AUTH\n" +
				"LEFT JOIN T_WMS_AREA T5 ON T5.ID = T.STORAGE_ID AND T5.DATA_AUTH = T.DATA_AUTH\n" +
				"LEFT JOIN SY_DICT_VAL T6 ON T6.CODE =T.INV_STATUS  AND T6.DICT_CODE='INV_STATUS'\n" +
				"WHERE 1=1";
		if (StrKit.isNotBlank(id)) {
			sql += " AND T7.ID=:ID ";
			sqlParaMap.put("ID", id);
		}
		return  ServiceFacade.getDaoSupport().pageForMapList(sql, page, sqlParaMap);
	    
	}
	
	/**
	 * @Description: 删除盘点单明细
	 * @Param: id 盘点单明细id
	 * @return void 
	 * @Author: wzy
	 * @ChangeLog: 2022-10-10 wzy 创建方法
	 */
	public void delDetailInfo(String id) {
		 String sql=" DELETE FROM T_WMS_INVENTORY_DETAIL WHERE ID =? ";
		 
		 ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {id});
	}
	
	/**
	 * @Description: 将库存表状态改为2
	 * @Param: dataAuth 组织机构
     * @Param: itemSn 物料SN
	 * @return void 
	 * @Author: wzy
	 * @ChangeLog: 2022-10-11 wzy 创建方法
	 */
	public void updateStockStatus(String dataAuth, String itemSn) {

		 String stockSql =" UPDATE T_WMS_STOCK_INFO SET STATUS='2' "
					+ " WHERE ITEM_SN  = ? "
					+ " AND DATA_AUTH=?   ";
		 
		 ServiceFacade.getDaoSupport().executeSQL(stockSql,new Object[] {itemSn,dataAuth});
	}
	
	/**
     * @Description:删除盘点单物料信息
     * @Param: docNo 盘点单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2022-10-12 wzy 创建方法
     */
	public void delInventoryItemInfo(String docId,String dataAuth){
		
		String sql=" DELETE FROM T_WMS_INVENTORY_ITEM T "
				+ " WHERE T.DOC_Id=? "
				+ " AND T.DATA_AUTH=? "
				+ " AND T.ID NOT IN ( "
				+ " SELECT ITEM_ID "
				+ " FROM T_WMS_INVENTORY_DETAIL T1 "
				+ " WHERE T1.DATA_AUTH=? "
				+ " AND T1.ITEM_ID=T.ID ) ";
		
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {docId,dataAuth,dataAuth});
	}
	
	/**
     * @Description: 修改盘点单物料信息--物料数量
     * @Param: dataAuth 组织机构
     * @Param: itemId 物料 ID
     * @Return:  map 盘点物料Id
     * @Author: wzy
     * @ChangeLog: 2022-10-12 wzy 创建方法  
     */
	public void updateInventoryItemItemQty(String dataAuth,String docId){
		
		
		
		String updateSql = "  UPDATE T_WMS_INVENTORY_ITEM T "
				+ "  SET STOCK_QTY = ( "
				+ " SELECT SUM(STOCK_QTY)  "
				+ " FROM T_WMS_INVENTORY_DETAIL  T1  "
				+ "  WHERE T1.ITEM_ID=T.ID AND T1.DATA_AUTH=?  ) "
				+ " WHERE DATA_AUTH=? AND DOC_ID=?  ";
		
		ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[] {dataAuth,dataAuth,docId});
		
	}
	
	/**
     * @Description:保存物料
     * @Param: docNo 盘点单号
     * @Param: dataAuth 组织机构
     * @Param: stockId 库存id
     * @Param: userId 用户id
     * @Author: wzy
     * @ChangeLog: 2022-10-12 wzy 创建方法 
     */
	public  void insertInventoryItem(String docId,String dataAuth,String stockId,String userId){
		String insSql = "";
		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			insSql = " INSERT INTO T_WMS_INVENTORY_ITEM "
					+ " ( ID,DATA_AUTH,DEPT_ID,CREATE_USER,CREATE_TIME, "
					+ " DOC_ID,ITEM_CODE_ID,ITEM_STATUS,"
					+ " WH_ID) "
					+ " SELECT F_C_GETNEWID(),?,?,?,SYSDATE, "
					+ " ?,T.ITEM_CODE_ID,'1',"
					+ " T.WH_ID "
					+ " FROM T_WMS_STOCK_INFO T "
					+ " WHERE T.ID "+" IN ('" + StrKit.join("','", stockId.split(",")).trim() + "') "
					+ " AND T.DATA_AUTH = ? "
					+ " AND NOT EXISTS ( "
					+ " SELECT 1 "
					+ " FROM T_WMS_INVENTORY_ITEM T1 "
					+ " WHERE T1.DOC_ID = ? "
					+ " AND T1.DATA_AUTH = ? "
					+ " AND T1.ITEM_CODE_ID = T.ITEM_CODE_ID "
					+ " AND T1.WH_ID = T.WH_ID) "
					+ " GROUP BY T.ITEM_CODE_ID,T.WH_ID  ";
		} else {
			insSql = " INSERT INTO T_WMS_INVENTORY_ITEM "
					+ " ( ID,DATA_AUTH,DEPT_ID,CREATE_USER,CREATE_TIME, "
					+ " DOC_ID,ITEM_CODE_ID,ITEM_STATUS,"
					+ " WH_ID) "
					+ " SELECT F_C_GETNEWID(),?,?,?,now(), "
					+ " ?,T.ITEM_CODE_ID,'1',"
					+ " T.WH_ID "
					+ " FROM T_WMS_STOCK_INFO T "
					+ " WHERE T.ID "+" IN ('" + StrKit.join("','", stockId.split(",")) + "') "
					+ " AND T.DATA_AUTH = ? "
					+ " AND NOT EXISTS ( "
					+ " SELECT 1 "
					+ " FROM T_WMS_INVENTORY_ITEM T1 "
					+ " WHERE T1.DOC_ID = ? "
					+ " AND T1.DATA_AUTH = ? "
					+ " AND T1.ITEM_CODE_ID = T.ITEM_CODE_ID "
					+ " AND T1.WH_ID = T.WH_ID) "
					+ " GROUP BY T.ITEM_CODE_ID,T.WH_ID  ";
		}
			ServiceFacade.getDaoSupport().executeSQL(insSql, new Object[] {
				dataAuth,dataAuth, userId,docId,dataAuth,docId,dataAuth});
		
	}
	
	
	/**
     * @Description:保存物料明细
     * @Param: docNo 盘点单号
     * @Param: dataAuth 组织机构
     * @Param: stockId 库存id
     * @Param: userId 用户id
     * @Return:  map 盘点物料Id
     * @Author: wzy
     * @ChangeLog: 2022-10-9 wzy 创建方法 
     */
	public  void insertInventoryItemDetial(String docId,String dataAuth,String stockId,String userId){
		String insSql = "";
		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			insSql = "INSERT INTO T_WMS_INVENTORY_DETAIL("
					+ " ID,DEPT_ID,CREATE_USER,CREATE_TIME,DATA_AUTH,"
					+ " ITEM_ID,ITEM_CODE_ID,ITEM_SN,STOCK_QTY,"
					+ " INV_STATUS,WH_ID,DISTRICT_ID,STORAGE_ID,"
					+ " PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,"
					+ " ITEM_LOT) "
					+ " SELECT F_C_GETNEWID(),?,?,SYSDATE,?,"
					+ " A.ID,T.ITEM_CODE_ID,T.ITEM_SN,T.ITEM_QTY,"
					+ " '1',T.WH_ID,T.DISTRICT_ID,T.STORAGE_ID,"
					+ " T.PACK_FIRST,T.PACK_SECOND,T.PACK_THIRD,T.PACK_FORTH,NULL,"
					+ " T.ITEM_LOT "
					+ " FROM T_WMS_INVENTORY_ITEM A "
					+ " LEFT JOIN  T_WMS_STOCK_INFO T "
					+ " ON T.ITEM_CODE_ID = A.ITEM_CODE_ID "
					+ " AND T.WH_ID = A.WH_ID "
					+ " AND T.DATA_AUTH =A.DATA_AUTH "
					+ " WHERE T.ID " +" IN ('" + StrKit.join("','", stockId.split(",")) + "') "
					+ " AND T.DATA_AUTH = ? "
					+ " AND A.DOC_ID = ? ";
		} else {
			insSql = "INSERT INTO T_WMS_INVENTORY_DETAIL("
					+ " ID,DEPT_ID,CREATE_USER,CREATE_TIME,DATA_AUTH,"
					+ " ITEM_ID,ITEM_CODE_ID,ITEM_SN,STOCK_QTY,"
					+ " INV_STATUS,WH_ID,DISTRICT_ID,STORAGE_ID,"
					+ " PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,"
					+ " ITEM_LOT) "
					+ " SELECT F_C_GETNEWID(),?,?,now(),?,"
					+ " A.ID,T.ITEM_CODE_ID,T.ITEM_SN,T.ITEM_QTY,"
					+ " '1',T.WH_ID,T.DISTRICT_ID,T.STORAGE_ID,"
					+ " T.PACK_FIRST,T.PACK_SECOND,T.PACK_THIRD,T.PACK_FORTH,NULL,"
					+ " T.ITEM_LOT "
					+ " FROM T_WMS_INVENTORY_ITEM A "
					+ " LEFT JOIN  T_WMS_STOCK_INFO T "
					+ " ON T.ITEM_CODE_ID = A.ITEM_CODE_ID "
					+ " AND T.WH_ID = A.WH_ID "
					+ " AND T.DATA_AUTH =A.DATA_AUTH "
					+ " WHERE T.ID " +" IN ('" + StrKit.join("','", stockId.split(",")) + "') "
					+ " AND T.DATA_AUTH = ? "
					+ " AND A.DOC_ID = ? ";
		}
		ServiceFacade.getDaoSupport().executeSQL(insSql, new Object[] {
				dataAuth,userId,dataAuth,dataAuth,docId});
		
	}
	
	/**
     * @Description: 修改库存信息的状态
     * @Param: id 盘点单号id
     * @Param: status 库存状态
     * @Param: dataAuth 组织机构
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2022-10-12 wzy 创建方法
     */
	public  void updateStockStauts(String id,String status,String dataAuth){
		String sql = " UPDATE T_WMS_STOCK_INFO SET STATUS=?"
				+ " WHERE ITEM_SN IN  ( "
				+ " SELECT T1.ITEM_SN FROM T_WMS_INVENTORY_DETAIL T1 "
				+ " LEFT JOIN  T_WMS_INVENTORY_ITEM T2 "
				+ " ON T2.ID = T1.ITEM_ID "
				+ " LEFT JOIN  T_WMS_INVENTORY_DOC T "
				+ " ON T2.DOC_ID = T.ID AND T.DATA_AUTH = T2.DATA_AUTH "
				+ " WHERE T.ID=? AND T1.DATA_AUTH=?) "
				+ " AND DATA_AUTH=?  ";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { status,id,dataAuth,dataAuth });
	}
	
	/**
     * @Description:删除盘点明细
     * @Param: auth 组织机构
     * @Return:  docId 单号id
     * @Author: wzy
     * @ChangeLog: 2022-10-14 wzy 创建方法
     */
	public  void delInvItemDetail(String auth, String docId){
		String sql3 = " DELETE FROM T_WMS_INVENTORY_DETAIL "
				+ " WHERE ITEM_ID IN (SELECT ID FROM T_WMS_INVENTORY_ITEM WHERE DOC_ID "+" IN ('" + StrKit.join("','", docId.split(",")) + "')" +")"
				+ " AND DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql3, new Object[] {auth });
	
	}
	
	/**
     * @Description:删除盘点物料
     * @Param: auth 组织机构
     * @Return:   docId 单号id
     * @Author: wzy
     * @ChangeLog: 2022-10-14 wzy 创建方法
     */
	public  void delInvItem(String auth, String docId){
		String sql3 = " DELETE FROM T_WMS_INVENTORY_ITEM "
				+ " WHERE DOC_ID  "+" IN ('" + StrKit.join("','", docId.split(",")) + "')" 
				+ " AND DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql3, new Object[] {auth });
	
	}
	/**
     * @Description:删除盘点单
     * @Param: auth 组织机构
     * @Return:   docId 单号id
     * @Author: wzy
     * @ChangeLog: 2022-10-14 wzy 创建方法
     */
	public  void delInvDoc(String auth, String docId){
		String sql3 = " DELETE FROM T_WMS_INVENTORY_DOC "
				+ " WHERE ID  "+" IN ('" + StrKit.join("','", docId.split(",")) + "')" 
				+ " AND DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql3, new Object[] {auth });
	}
	
	 /**
     * 
            *   修改盘点物料的物料状态
     * @param dataAuth 组织机构
     * @param docNo 单号
     * @param status 状态
     * @return 
     * @ChangeLog: 2022-10-14 wzy 创建方法
     */
    public void editItemStatus(String docNo,String dataAuth,String status) {
        
    	String sql=" UPDATE T_WMS_INVENTORY_ITEM T SET ITEM_STATUS= ?"
    			
    			 + " WHERE DOC_ID=? AND DATA_AUTH=? ";
    	
    	ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {status,docNo,dataAuth});
    	
    }
    
    /**
     * @Description: 修改盘点单明细信息的物料状态
     * @Param: invStatus 盘点状态
     * @Param: invResult 盘点结果
     * @Param: userId 用户id
     * @Param: invQty 盘点数量
     * @Param: checkIds 明细id
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2022-10-20 wzy 创建方法
     */
	public  void updateInventoryDetail(String invStatus,String invResult,
			String userId,double invQty,String checkIds) {
		String sql="";
		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
		sql =" UPDATE T_WMS_INVENTORY_DETAIL "
				+ " SET INV_STATUS =?, "
				+ " INV_RESULT = ?, "
				+ " PROFIT_QTY = coalesce(INV_QTY,0) - coalesce(STOCK_QTY,0), "
				+ " INV_QTY = ?,  "
				+ " INV_TIME = SYSDATE,"
				+ " INV_EMP = ?,"
				+ " EDIT_TIME = SYSDATE,"
				+ " EDIT_USER = ? "
				+ " WHERE ID = ?";
		}else {
			
			sql =" UPDATE T_WMS_INVENTORY_DETAIL "
					+ " SET INV_STATUS =?, "
					+ " INV_RESULT = ?, "
					+ " PROFIT_QTY = coalesce(INV_QTY,0) - coalesce(STOCK_QTY,0), "
					+ " INV_QTY = ?,  "
					+ " INV_TIME = now(),"
					+ " INV_EMP = ?,"
					+ " EDIT_TIME = now(),"
					+ " EDIT_USER = ? "
					+ " WHERE ID = ?";
		}
		
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {invStatus,invResult,invQty,userId,userId,checkIds});
	
	}
	
	/**
     * @Description: 取消盘0
     * @Param: invStatus 盘点状态
     * @Param: invResult 盘点结果
     * @Param: userId 用户id
     * @Param: invQty 盘点数量
     * @Param: checkIds 明细id
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2020-3-15 wzy 创建方法
     */
	public  void updateInvDetail(String invStatus,String invResult,
			String userId,String checkIds) {
		String sql="";
		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql =" UPDATE T_WMS_INVENTORY_DETAIL "
					+ " SET INV_STATUS =?, "
					+ " INV_RESULT = ?, "
					+ " PROFIT_QTY = '', "
					+ " INV_QTY = '',  "
					+ " INV_TIME = null,"
					+ " INV_EMP = '',"
					+ " EDIT_TIME = SYSDATE,"
					+ " EDIT_USER = ? "
					+ " WHERE ID  = ? ";
		}else {
			sql =" UPDATE T_WMS_INVENTORY_DETAIL "
					+ " SET INV_STATUS =?, "
					+ " INV_RESULT = ?, "
					+ " PROFIT_QTY = null, "
					+ " INV_QTY = null,  "
					+ " INV_TIME = null,"
					+ " INV_EMP = '',"
					+ " EDIT_TIME = now(),"
					+ " EDIT_USER = ? "
					+ " WHERE ID  = ?";
		}
		
			ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {invStatus,invResult,userId,checkIds});
	
	}
    
    /**
     * @Description: 修改库存信息
     * @Param: docNo 盘点单号
     * @Param: auth 组织机构
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2022-10-20 wzy 创建方法
     */
	public void upadateStockInfo(String docId,String auth) {
		
		List<Object> list = new ArrayList<Object>();
		// 审核/单据关结/删除，则修改库存表状态为之前状态
		String upSql = "merge into t_wms_stock_info a "
				+ " using ( select distinct '2' storage_status,b.item_sn "
				+ " from T_WMS_INVENTORY_DETAIL b "
				+ " LEFT JOIN T_WMS_INVENTORY_ITEM C "
				+ " ON C.ID = B.ITEM_ID "
				+ " where 1=1  AND  C.DOC_ID =? and b.data_auth =?  ) aa on (aa.item_sn=a.item_sn)  "
				+ " when matched then update set a.STATUS=aa.storage_status";
		list.add(docId);
		list.add(auth);
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			upSql="UPDATE t_wms_stock_info T SET STATUS = '2' \r\n" + 
					"WHERE T.ITEM_SN IN ( SELECT DISTINCT A.ITEM_SN storage_status \r\n" + 
					"	FROM T_WMS_INVENTORY_DETAIL B, t_wms_stock_info A,T_WMS_INVENTORY_ITEM C  \r\n" + 
					"	WHERE  C.ID = B.ITEM_ID AND A.ITEM_SN = B.ITEM_SN  and c.DOC_ID =? and b.data_auth =? ) AND T.DATA_AUTH = ? " ;
				list.add(auth);
		}
		ServiceFacade.getDaoSupport().executeSQL(upSql, list.toArray());
}
	
	 /**
     * @Description: 获取盘点审核明细信息
     * @Param: WmsInventoryDetail 盘点明细信息实体表
     * @Param: pager 分页信息
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2022-10-19 wzy 创建方法
     */
	public PagingResult<Map<String, Object>> getItemInfoByAudit(InventoryDetailVo inventoryDetail,Pager pager){
		Map<String, Object> sqlParaMap = new HashMap<String, Object>();
		String sql = "SELECT T.ID,T.ITEM_SN,A.ITEM_CODE,T.INV_STATUS,T.INV_RESULT,"
				+ "T.STOCK_QTY,T.INV_QTY,A.ITEM_NAME,A.ITEM_SPEC,B.AREA_NAME WH_NAME,T3.NAME AS INV_USER, "
				+ "C.AREA_NAME DISTRICT_NAME,D.AREA_NAME STORAGE_NAME, "
				+ "TO_CHAR(T.INV_TIME,'YYYY-MM-DD HH24:MI:SS') INV_DATE "
				+ "FROM T_WMS_INVENTORY_DETAIL T "
				+ "LEFT JOIN T_CO_ITEM A ON A.ID=T.ITEM_CODE_ID AND A.DATA_AUTH=T.DATA_AUTH "
				+ "LEFT JOIN T_WMS_AREA B ON B.ID=T.WH_ID AND B.DATA_AUTH=T.DATA_AUTH "
				+ "LEFT JOIN T_WMS_AREA C ON C.ID=T.DISTRICT_ID AND C.DATA_AUTH=T.DATA_AUTH "
				+ "LEFT JOIN T_WMS_AREA D ON D.ID=T.STORAGE_ID AND D.DATA_AUTH=T.DATA_AUTH "
				+ "LEFT JOIN T_WMS_INVENTORY_ITEM E ON E.ID = T.ITEM_ID  "
				+ "LEFT JOIN T_WMS_INVENTORY_DOC T2 "
				+ "ON T2.ID = E.DOC_ID "
				+ "LEFT JOIN SY_USER T3 ON T3.ID=T.INV_EMP WHERE 1=1 ";
		if(StrKit.isNotBlank(inventoryDetail.getDataAuth())) {
			sql+=" AND T.DATA_AUTH =:AUTH ";
			sqlParaMap.put("AUTH", inventoryDetail.getDataAuth());
		}
		if(StrKit.isNotBlank(inventoryDetail.getDocNo())) {
			sql+=" AND T2.DOC_NO =:DOC_NO ";
			sqlParaMap.put("DOC_NO", inventoryDetail.getDocNo());
		}
		if(StrKit.isNotBlank(inventoryDetail.getInvStatus())) {
			sql+=" AND T.INV_STATUS =:INV_STATUS ";
			sqlParaMap.put("INV_STATUS", inventoryDetail.getInvStatus());
		}
		if(StrKit.isNotBlank(inventoryDetail.getInvResult())) {
			sql+=" AND T.INV_RESULT =:INV_RESULT ";
			sqlParaMap.put("INV_RESULT", inventoryDetail.getInvResult());
		}
		PagingResult<Map<String,Object>> list = ServiceFacade.getDaoSupport().pageForMapList(sql, pager, sqlParaMap);
		// Convert all String values in the Map to uppercase
		list.getItems().forEach(map -> {
			Map<String, Object> upperCaseMap = new HashMap<>();
			map.forEach((key, value) -> upperCaseMap.put(key.toUpperCase(), value));
			map.clear();
			map.putAll(upperCaseMap);
		});
		return  list;
	}
	
	 /**
     * 
            *   修改盘点物料的物料状态---页面盘0时
     * @param auth 组织机构
     * @param docNo 单号
     * @param 
     * @return 
     * @ChangeLog: 2022-10-20 wzy 创建方法 
     */
	public  void updateItemStatus(String docId, String auth) {
		// TODO Auto-generated method stub

        
    	String sql=" UPDATE T_WMS_INVENTORY_ITEM SET ITEM_STATUS=( "
    			 + " SELECT  CASE WHEN COUNT(*)=0 THEN 3 ELSE 2 END "
    			 + " FROM T_WMS_INVENTORY_DETAIL T1,T_WMS_INVENTORY_ITEM "
    			 + " WHERE T_WMS_INVENTORY_ITEM.DOC_ID=? AND T1.DATA_AUTH=? "
    			 + " AND INV_RESULT IS NULL "
    			 + " AND T1.ITEM_ID = T_WMS_INVENTORY_ITEM.ID ) "
    			 + " WHERE DOC_ID=? AND DATA_AUTH=? ";
    	
    	ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {docId,auth,docId,auth});
    	
    
	}
	
	/**
     * @Description: 判断是否所有物料状态都为待盘点
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: 
     * @Return:  pList 判断是否所有物料状态都为待盘点
     * @Author: wzy
     * @ChangeLog: 2022-10-19 wzy 创建方法
     */
	public  List<WmsInventoryDetail> getInventoryDetailInfo(String docId,String dataAuth,String sqlWhere){
		String sql = "SELECT T.INV_STATUS,T.ID,T1.DOC_ID FROM T_WMS_INVENTORY_DETAIL T "
				+ " LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID = T1.ID "
				+" WHERE T1.DOC_ID=? AND T.DATA_AUTH=? ";
		sql+=sqlWhere;
		return ServiceFacade.getDaoSupport().queryForBeanList(sql,new Object[] { docId,dataAuth }, WmsInventoryDetail.class);
		
	}
	
	 /**
     * 
            *   修改盘点物料的物料状态---页面取消盘0时
     * @param dataAuth 组织机构
     * @param docNo 单号
     * @param 
     * @return 
     * @ChangeLog: 2022-10-19 wzy 创建方法
     */
    public  void editItemStatus(String docId,String dataAuth) {
        
    	String sql=" UPDATE T_WMS_INVENTORY_ITEM  SET ITEM_STATUS=( "
    			 + " SELECT case when COUNT(*)=0 then 1 else 2 end  "
    			 + " FROM T_WMS_INVENTORY_DETAIL T1,T_WMS_INVENTORY_ITEM "
    			 + " WHERE T_WMS_INVENTORY_ITEM.DOC_ID=? AND T1.DATA_AUTH=? "
    			 + " AND INV_RESULT IS NULL "
    			 + " AND T1.ITEM_ID = T_WMS_INVENTORY_ITEM.ID ) "
    			 + " WHERE DOC_ID=? AND DATA_AUTH=? ";
    	
    	ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {docId,dataAuth,docId,dataAuth});
    	
    }
    
    /**
     * 
            *   盘点审核通过---明细修改
     * @param nowTime 当前时间
     * @param oldInvStatus 当前盘点状态
     * @param invStatus 修改后的状态
     * @param userId 用户id
     * @param dataAuth 组织机构
     * @param docId 单号id
     * @param 
     * @return 
     * @ChangeLog: 2022-10-19 wzy 创建方法
     */
    public  void auditInvDetail(Date nowTime,String oldInvStatus,String invStatus,String docId,String dataAuth,String userId) {
        
    	String sql = "  UPDATE T_WMS_INVENTORY_DETAIL T SET "
				+ " EDIT_TIME=?,EDIT_USER=?,AUDIT_TIME = ? ,AUDIT_EMP = ?,INV_STATUS = ? "
				+ " WHERE  EXISTS ("
				+ " SELECT 1"
				+ " FROM T_WMS_INVENTORY_ITEM T1 "
				+ " WHERE T1.ID = T.ITEM_ID "
				+ " AND T1.DOC_ID = ?  "
				+ " ) AND DATA_AUTH=? "
				+ " AND INV_STATUS = ? " ;
    	
    	ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {nowTime,userId,nowTime,userId,invStatus,
    			docId,dataAuth,oldInvStatus});
    	
    }
    /**
     * 
     *  	 获取盘点物料信息
     * @param dataAuth 组织机构
     * @param docNo 单号
     * @param 
     * @return 
     * @ChangeLog: 2022-10-19 wzy 创建方法
     */
	public List<WmsInventoryItem> getInventoryItem(String docId, String auth) {
		// TODO Auto-generated method stub
		String sql=" SELECT ID,ITEM_CODE_ID,WH_ID,STOCK_QTY,DOC_ID "
				+ " FROM T_WMS_INVENTORY_ITEM WHERE DOC_ID=? AND DATA_AUTH=? ";
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] {docId,auth},WmsInventoryItem.class);
		
	}
	
	/**
     * @Description: 获取盘点明细数据
     * @Param: docNum 关联单号
     * @Param: auth 组织机构
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2022-10-21 wzy 创建方法
     */
	public  List<WmsInventoryDetail> getInventoryDetailByIetmId(String itemId,String auth) {
		
		String deSql = "select * from T_WMS_INVENTORY_DETAIL where ITEM_ID=? and DATA_AUTH=? "
				+ " AND INV_STATUS='3' ";
		return ServiceFacade.getDaoSupport().queryForBeanList(deSql,
				new Object[] { itemId, auth },WmsInventoryDetail.class);
		 
	} 
	
	/**
     * @Description: 修改盘点物料数据-盈亏数量
     * @Param: docId 单号id
     * @Param: itemId 物料行ID
     * @Param: dataAuth 组织机构
     * @Return:  map 获取盘点物料数据
     * @Author: wzy
     * @ChangeLog: 2022-10-21 wzy 创建方法
     */
	public  void editInventoryItem(String docId,String dataAuth,String itemId) {
		String sql=" UPDATE T_WMS_INVENTORY_ITEM SET PROFIT_QTY= "
				+ " (SELECT COALESCE(SUM(PROFIT_QTY),0) FROM T_WMS_INVENTORY_DETAIL "
				+ " WHERE DATA_AUTH=? AND ITEM_ID = ?)  "
				+ "WHERE DOC_ID = ? AND DATA_AUTH = ? AND ID = ?" ;
		ServiceFacade.getDaoSupport().executeSQL(sql, 
				new Object[] {dataAuth,itemId,docId,dataAuth,itemId});
	}
	
	/**
     * @Description: 修改盘点物料明细数据-审核人，审核时间
     * @Param: docId 单号id
     * @Param: itemCode 物料
     * @Param: dataAuth 组织机构
     * @Return:  map 获取盘点物料数据
     * @Author: wzy
     * @ChangeLog: 2020-4-27 wzy 创建方法
     */
	public  void editInventoryDetailInfo(String docId,String itemId,String dataAuth,String userId) {
		List<Object> sqlList = new ArrayList<Object>();
		String sql=" update T_WMS_INVENTORY_DETAIL T set AUDIT_EMP=?, AUDIT_TIME=SYSDATE,EDIT_TIME = SYSDATE ,EDIT_USER = ? "
				+ " WHERE  EXISTS ("
				+ " SELECT 1"
				+ " FROM T_WMS_INVENTORY_ITEM T1 "
				+ " WHERE T1.ID = T.ITEM_ID "
				+ " AND T1.DOC_ID = ?  "
				+ " ) and DATA_AUTH=? ";
		
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql=" update T_WMS_INVENTORY_DETAIL T set AUDIT_EMP=?, AUDIT_TIME=NOW(),EDIT_TIME = NOW() ,EDIT_USER = ? "
					+ " WHERE  EXISTS ("
					+ " SELECT 1"
					+ " FROM T_WMS_INVENTORY_ITEM T1 "
					+ " WHERE T1.ID = T.ITEM_ID "
					+ " AND T1.DOC_ID = ?  "
					+ " ) and DATA_AUTH=?";
		}
		sqlList.add(userId);
		sqlList.add(userId);
		sqlList.add(docId);
		sqlList.add(dataAuth);
		if(StrKit.isNotBlank(itemId)) {
			sql+= " AND T.ITEM_ID=? ";
			sqlList.add(itemId);
		}
		ServiceFacade.getDaoSupport().executeSQL(sql, sqlList.toArray());
	} 
	
	/**
	 * @Description: 根据入库单号和物料id获取数据
	 * @param docNum 关联单号 ,
	 * @param itemCodeId 物料料号
	 * @param dataAuth 组织机构
	 * @return ReceiveItem
	 * @Author: wzy
	 * @ChangeLog: 2022-10-25 wzy 创建方法
	 */
		public  WmsReceiveItem getReDocQtyInfo(String docNum, String itemCodeId, String dataAuth) {
			// TODO Auto-generated method stub
			
			String sql = " SELECT ID,PLAN_QTY,RECEIVE_QTY,HANDOVER_QTY "
					+ " FROM T_WMS_RECEIVE_ITEM "
					+ " WHERE CONNECT_DOC = ? AND ITEM_CODE_ID= ?  AND DATA_AUTH=?  ";
			return ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { docNum,itemCodeId,dataAuth },WmsReceiveItem.class);
			
		}
		
		/**
	     * @Description: 校验物料SN是否存在库存中
	     * @Param: itemSn 物料sn
	     * @Param: auth 组织机构
	     * @Return:  
	     * @Author: wzy
	     * @ChangeLog: 2020-4-13 wzy 创建方法
	     */
		public int getStockItemSn(String itemSn,String auth) {
			String sql = " SELECT 1 FROM T_WMS_STOCK_INFO WHERE ITEM_SN =? "
					+ " AND DATA_AUTH=? ";
			return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { itemSn,auth });
			
		} 
	
		/**
		 * @Description: 单据审核时校验物料sn是否存在库存中，不存在则添加到库存中
		 * @Param:  itemSn-物料SN
		 * @Param:  userId - 用户id
		 * @Param:  dataAuth-组织机构
		 * @Return: 
		 * @Author: wzy
		 * @ChangeLog: 2020-3-17 wzy 创建方法
		 */
		public  void addStockInfo(String itemSn,String userId,
				String dataAuth ) {
			String sql=" INSERT INTO T_WMS_STOCK_INFO ( "
					+ " ID,CREATE_USER,CREATE_TIME,DATA_AUTH,ITEM_SN,ITEM_QTY, "
					+ " ITEM_CODE_ID,SUPPLIER_ID,CUST_ID,ITEM_LOT,INVALID_DATE,"
					+ " MANUFACTURER,WH_ID,DISTRICT_ID,STORAGE_ID,"
					+ " STATUS,QC_STATUS,IS_INSPECT,IS_FREEZE,IS_RETURN,IS_SCRAP,"
					+ " PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,PACK_FIRST,"
					+ " PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,LIGHT_DOC,IN_DOC, "
					+ " OUT_DOC,LIGHT_STATUS) "
					+ " SELECT F_C_GETNEWID(),?,SYSDATE,T.DATA_AUTH,T.ITEM_SN,T.STOCK_QTY, "
					+ " T.ITEM_CODE_ID,NULL,NULL,T.ITEM_LOT,NULL, "
					+ " NULL,T.WH_ID,T.DISTRICT_ID,T.STORAGE_ID, "
					+ " '8','0','N','N','N','N',"
					+ " NULL,NULL,SYSDATE,?,T.PACK_FIRST, "
					+ " T.PACK_SECOND,T.PACK_THIRD,T.PACK_FORTH,NULL,NULL,NULL,"
					+ " NULL,NULL "
					+ " FROM T_WMS_INVENTORY_DETAIL T "
					+ " WHERE T.ITEM_SN=? "
					+ " AND DATA_AUTH=? ";

              if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				sql=" INSERT INTO T_WMS_STOCK_INFO ( "
						+ " ID,CREATE_USER,CREATE_TIME,DATA_AUTH,ITEM_SN,ITEM_QTY, "
						+ " ITEM_CODE_ID,SUPPLIER_ID,CUST_ID,ITEM_LOT,INVALID_DATE,"
						+ " MANUFACTURER,WH_ID,DISTRICT_ID,STORAGE_ID,"
						+ " STATUS,QC_STATUS,IS_INSPECT,IS_FREEZE,IS_RETURN,IS_SCRAP,"
						+ " PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,PACK_FIRST,"
						+ " PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,LIGHT_DOC,IN_DOC, "
						+ " OUT_DOC,LIGHT_STATUS ) "
						+ " SELECT F_C_GETNEWID(),?,NOW(),T.DATA_AUTH,T.ITEM_SN,T.STOCK_QTY, "
						+ " T.ITEM_CODE_ID,NULL,NULL,T.ITEM_LOT,NULL, "
						+ " NULL,T.WH_ID,T.DISTRICT_ID,T.STORAGE_ID, "
						+ " '8','0','N','N','N','N',"
						+ " NULL,NULL,NOW(),?,T.PACK_FIRST, "
						+ " T.PACK_SECOND,T.PACK_THIRD,T.PACK_FORTH,NULL,NULL,NULL,"
						+ " NULL,NULL "
						+ " FROM T_WMS_INVENTORY_DETAIL T "
						+ " WHERE T.ITEM_SN=? "
						+ " AND DATA_AUTH=? ";
			}
              ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {userId,userId,itemSn,dataAuth});	
		} 
	
		/**
		 * @Description: 根据关联单号和物料料号ID获取数据
		 * @param docNum 关联单号
		 * @param itemCodeId 物料料号ID
		 * @param dataAuth 组织机构
		 * @return OutStockItem 
		 * @Author: wzy
		 * @ChangeLog: 2022-10-25 wzy 创建方法
		 */
		public WmsOutstockItem getOutDocQtyInfo(String docNum, String itemCodeId, String dataAuth) {
			// TODO Auto-generated method stub
			
			String sql = " SELECT ID,PLAN_QTY,OUT_QTY,HANDOVER_QTY FROM T_WMS_OUTSTOCK_ITEM "
					   + " WHERE CONNECT_DOC = ? and ITEM_CODE_ID= ? and DATA_AUTH=?";
			return ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { docNum,itemCodeId,dataAuth },WmsOutstockItem.class);
		
		}
		
		/**
	     * @return 
		 * @Description: 校验明细信息
	     * @Param: type 区分是入库还是出库
	     * @Param: docId 单号id
	     * @Param: auth 组织机构
	     * @Return:  
	     * @Author: wzy
	     * @ChangeLog: 2020-3-15 wzy 创建方法
	     */
		public List<WmsInventoryDetail> getwInvDetail(String type,String docId,String auth) {
			// 审核/单据关结/删除，则修改库存表状态为之前状态
			String querySql = " SELECT T.* FROM T_WMS_INVENTORY_DETAIL T "
					+ "LEFT JOIN T_WMS_INVENTORY_ITEM T1 "
					+ " ON T.ITEM_ID = T1.ID "
					+ " WHERE  T1.DOC_ID=? AND T.DATA_AUTH=?   ";
			switch (type) {
			case "1":
				querySql+="  AND T.PROFIT_QTY  > 0  ";
				break;
			case "2":
				querySql+=" AND T.PROFIT_QTY <= 0 AND T.STOCK_QTY <> T.INV_QTY ";
				break;	
			case "3":
				querySql+=" AND T.PROFIT_QTY != 0 ";
				break;
			default:
				break;
			}
			
			return ServiceFacade.getDaoSupport().queryForBeanList(querySql, new Object[] { docId, auth },WmsInventoryDetail.class);
		} 
		
		/**
	     * @Description: 修改库存信息
	     * @Param: invNum 物料数量
	     * @Param: nowTime 当前时间
	     * @Param: userId 用户id
	     * @Param: itemSn 物料sn
	     * @Param: auth 组织机构
	     * @Return:  
	     * @Author: wzy
	     * @ChangeLog: 2021-10-25 wzy 创建方法
	     */
		public void editStockInfo(BigDecimal invNum,Date nowTime,String userId,String itemSn,String auth) {
			// 审核/单据关结/删除，则修改库存表状态为之前状态
			String upSql = "UPDATE T_WMS_STOCK_INFO SET ITEM_QTY=?,EDIT_USER = ?, EDIT_TIME = ?  WHERE ITEM_SN=? AND DATA_AUTH=? ";
			ServiceFacade.getDaoSupport().executeSQL(upSql, new Object[] { invNum,userId,nowTime,itemSn,auth });
		} 
		
		/**
	     * @Description: 若为盘0物料，将盘0物料库存信息复制到库存日志表
	     * @Param: remark 说明
	     * @Param: docNum 单号
	     * @Param: auth 组织机构
	     * @Param: userId 用户id
	     * @Param: deptId 部门id
	     * @Return:  
	     * @Author: wzy
	     * @ChangeLog: 2020-3-15 wzy 创建方法
	     */
		public void addStockInfoHistory(String remark, String docNum,String auth,String userId,String deptId) {
			// 若为盘0物料，将盘0物料库存信息复制到库存日志表，删除库存信息表数据
			String insSql = "INSERT INTO T_WMS_STOCK_INFO_HISTORY("
					+ "ITEM_SN,ITEM_QTY,ITEM_CODE_ID,SUPPLIER_ID,"
					+ "CUST_ID,ITEM_LOT,INVALID_DATE,MANUFACTURER,WH_ID,DISTRICT_ID,"
					+ "STORAGE_ID,STATUS,QC_STATUS,LIGHT_DOC,IS_INSPECT,IS_FREEZE,"
					+ "IS_RETURN,IS_SCRAP,PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,"
					+ "PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,REMARK,ID,DEPT_ID,CREATE_USER,"
					+ "CREATE_TIME,DATA_AUTH) "
					+ "SELECT ITEM_SN,ITEM_QTY,ITEM_CODE_ID,SUPPLIER_ID,"
					+ "CUST_ID,ITEM_LOT,INVALID_DATE,MANUFACTURER,WH_ID,DISTRICT_ID,"
					+ "STORAGE_ID,STATUS,QC_STATUS, LIGHT_DOC, IS_INSPECT,IS_FREEZE, "
					+ " IS_RETURN, IS_SCRAP,PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,"
					+ "PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,?,"
					+ " F_C_GETNEWID(),?,?,SYSDATE,? "
					+ " FROM T_WMS_STOCK_INFO "
					+ " WHERE ITEM_SN IN(SELECT T.ITEM_SN FROM T_WMS_INVENTORY_DETAIL T  "
					+ " LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T1.ID = T.ITEM_ID "
					+ " WHERE T.INV_RESULT='3' AND T1.DOC_ID=? AND T.DATA_AUTH=? ) AND DATA_AUTH=? ";
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				insSql = "INSERT INTO T_WMS_STOCK_INFO_HISTORY("
						+ "ITEM_SN,ITEM_QTY,ITEM_CODE_ID,SUPPLIER_ID,"
						+ "CUST_ID,ITEM_LOT,INVALID_DATE,MANUFACTURER,WH_ID,DISTRICT_ID,"
						+ "STORAGE_ID,STATUS,QC_STATUS,LIGHT_DOC,IS_INSPECT,IS_FREEZE,"
						+ "IS_RETURN,IS_SCRAP,PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,"
						+ "PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,REMARK,ID,DEPT_ID,CREATE_USER,"
						+ "CREATE_TIME,DATA_AUTH) "
						+ "SELECT ITEM_SN,ITEM_QTY,ITEM_CODE_ID,SUPPLIER_ID,"
						+ "CUST_ID,ITEM_LOT,INVALID_DATE,MANUFACTURER,WH_ID,DISTRICT_ID,"
						+ "STORAGE_ID,STATUS,QC_STATUS, LIGHT_DOC, IS_INSPECT,IS_FREEZE, "
						+ " IS_RETURN, IS_SCRAP,PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,"
						+ "PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,?,"
						+ " F_C_GETNEWID(),?,?,NOW(),? "
						+ " FROM T_WMS_STOCK_INFO "
						+ " WHERE ITEM_SN IN(SELECT T.ITEM_SN FROM T_WMS_INVENTORY_DETAIL T  "
						+ " LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T1.ID = T.ITEM_ID "
						+ " WHERE T.INV_RESULT='3' AND DOC_ID=? AND T.DATA_AUTH=? ) AND DATA_AUTH=? ";
			}
			
			ServiceFacade.getDaoSupport().executeSQL(insSql,
						new Object[] {remark ,deptId, userId,
								deptId, docNum, auth, auth });
		}

		/**
     * @Description: 删除库存信息
     * @Param: 
     * @Param: docId 单号id
     * @Param: auth 组织机构
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2020-3-15 wzy 创建方法
     */
	public void delStockInfo(String docId,String auth) {
		// 审核/单据关结/删除，则修改库存表状态为之前状态
		String delSql = "DELETE FROM T_WMS_STOCK_INFO WHERE ITEM_SN IN(SELECT T.ITEM_SN FROM T_WMS_INVENTORY_DETAIL T "
				+ " LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID = T1.ID "
				+ "WHERE T.INV_RESULT='3' AND T1.DOC_ID=? AND T.DATA_AUTH=?) AND DATA_AUTH=? ";
		ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] { docId, auth, auth });
	} 
	
	/**
     * @Description: 修改库存信息
     * @Param: type where 条件
     * @Param: docNum 单号
     * @Param: auth 组织机构
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2020-3-15 wzy 创建方法
     */
	public void upadateStockInfo(String type,String  docNum,String dataAuth) {
		String sqlWhere="";
		switch (type) {
		case "1":
			sqlWhere = " AND  C.DOC_ID =? and b.data_auth =?  ";
			break;

		default:
			break;
		}
		List<Object> sqlList = new ArrayList<Object>();
		sqlList.add(docNum);
		sqlList.add(dataAuth);
		// 审核/单据关结/删除，则修改库存表状态为之前状态
		String upSql = "merge into t_wms_stock_info a "
				+ " using ( select distinct '2' storage_status,b.item_sn "
				+ " from T_WMS_INVENTORY_DETAIL b "
				+ " LEFT JOIN T_WMS_INVENTORY_ITEM C ON C.ID = B.ITEM_ID  "
				+ " where 1=1  ";
		upSql+= sqlWhere + " ) aa on (aa.item_sn=a.item_sn)  "
				+ " when matched then  " + "update set a.STATUS=aa.storage_status";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			upSql="UPDATE t_wms_stock_info T \r\n" + 
					"SET STATUS = '2' \r\n" + 
					"WHERE\r\n" + 
					"	T.ITEM_SN IN (\r\n" + 
					"	SELECT DISTINCT A\r\n" + 
					"		.ITEM_SN storage_status \r\n" + 
					"	FROM\r\n" + 
					"		T_WMS_INVENTORY_DETAIL B,\r\n" + 
					"		t_wms_stock_info A, "
					+ "     T_WMS_INVENTORY_ITEM C \r\n" + 
					"	WHERE\r\n" + 
					"		1 = 1 \r\n" + 
					sqlWhere+
					"		AND A.ITEM_SN = B.ITEM_SN "
					+ " and C.ID = B.ITEM_ID  \r\n" + 
					"	) \r\n" + 
					"	AND T.DATA_AUTH = ? \r\n" + 
					"";
			sqlList.add(dataAuth);
		}
		ServiceFacade.getDaoSupport().executeSQL(upSql, sqlList.toArray());
	}
	
	
	/**
     * @Description:定期盘点定时器触发 -修改库存状态:动态盘点，静态盘点，根据盘点单据的盘点方式
     * @Param: 
     * @Return:  
     * @Author: wzy
     * @ChangeLog: 2022-10-31 wzy 创建方法
     */
	public void periodicInventory(){

		String sql="";
		 if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			 sql="UPDATE T_WMS_STOCK_INFO A SET STATUS= CASE WHEN T.INV_WAY ='1' THEN '6' ELSE '7' END  " + 
				 		"  FROM T_WMS_INVENTORY_DETAIL T1  " +
						"  LEFT JOIN T_WMS_INVENTORY_ITEM T3  ON T3.ID = T1.ITEM_ID  "+ 
				 		"				  LEFT JOIN T_WMS_INVENTORY_DOC T " + 
				 		"				  ON T3.DOC_ID = T1.ID AND T.DATA_AUTH = T1.DATA_AUTH   " + 
				 		"	WHERE TO_CHAR(T.INV_DATE,'YYYY-MM-DD') = TO_CHAR(NOW(),'YYYY-MM-DD')   " + 
				 		"				  AND TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD') <> TO_CHAR(NOW(),'YYYY-MM-DD')   " + 
				 		"				  AND A.STATUS='8' " + 
				 		"					AND A.ITEM_SN = T1.ITEM_SN AND A.DATA_AUTH = T1.DATA_AUTH  ";
		 }else {
			 sql=" MERGE INTO T_WMS_STOCK_INFO A  "
						+ " USING (SELECT T2.ID,CASE WHEN T.INV_WAY ='1' THEN '6' ELSE '7' END STORAGE_STATUS "
						+ " FROM T_WMS_STOCK_INFO T2 "
						+ " LEFT JOIN T_WMS_INVENTORY_DETAIL T1  "
						+ " ON T2.ITEM_SN = T1.ITEM_SN AND T2.DATA_AUTH = T1.DATA_AUTH "
						+ " LEFT JOIN T_WMS_INVENTORY_ITEM T3 "
						+ " ON T3.ID = T1.ITEM_ID "
						+ " LEFT JOIN T_WMS_INVENTORY_DOC T "
						+ " ON T3.DOC_ID = T1.ID AND T.DATA_AUTH = T1.DATA_AUTH   "
						+ " WHERE TO_CHAR(T.INV_DATE,'YYYY-MM-DD') = TO_CHAR(SYSDATE,'YYYY-MM-DD')   "
						+ " AND TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD') <> TO_CHAR(SYSDATE,'YYYY-MM-DD')   "
						+ " AND T2.STATUS='8'   "
						+ " ) AA ON (AA.ID=A.ID) "
						+ " WHEN MATCHED THEN UPDATE SET A.STATUS=AA.STORAGE_STATUS ";
		 }
		 ServiceFacade.getDaoSupport().executeSQL(sql);
	}
	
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

	public List<WmsBackupMatCmd> getcmdList(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsBackupMatCmd> qWrapper = WrapperBuilder.create(WmsBackupMatCmd.class);
		qWrapper.eq(WmsBackupMatCmd::getDocNum, docNo).eq(WmsBackupMatCmd::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(qWrapper);
	}
}
