package com.more.mes.base.template.dao;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.buss.db.split.ItemSplitLot;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

public class BussCodePrintDao {
	private final Log log = LogFactory.getLog(this.getClass());
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	/**
	 * @Description: 获取标签数据项信息
	 * @Param:labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: labelList 获取标签数据项信息
	 * @Author: lqh
	 * @ChangeLog: 2022-11-8 lqh 创建方法
	 */
	public List<Map<String, Object>> getLabelDataInfo(String labelId, String dataAuth) {

		String sql = " SELECT DISTINCT T.ITEM_ALIAS, T1.DATA_ITEMS_NAME,T.COLUMN_NAME "
				+ " FROM T_CO_LABEL_DATACONFIGURE T " + " LEFT JOIN T_CO_LABEL_DATA_ITEMS T1 "
				+ " ON T.TEMPLATE_ID = T1.TEMPLATE_ID  " + " AND T.ITEM_ALIAS = T1.DATA_ITEMS_ALIAS "
				+ " WHERE T.TEMPLATE_ID = ?  ";
		List<Map<String,Object>> queryForMapList = daoSupport.queryForMapList(sql, new Object[] { labelId });

		return queryForMapList;
	}
	/**
	 * @Description: 获取模板数据源
	 * @Param:labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: map 获取模板数据源信息
	 * @Author: lqh
	 * @ChangeLog: 2022-11-8 lqh 创建方法
	 */
	public Map<String, Object> getLabelSourceInfo(String labelId, String dataAuth) {
		String sql = "SELECT T.SQL_TEXT,T.CODE_ALIAS,T.NUM_ALIAS " + " FROM T_CO_LABEL_DATASOURCE T "
				+ "WHERE T.TEMPLATE_ID=?  ";
		Map<String, Object> queryForMap = daoSupport.queryForMap(sql, new Object[] { labelId });
		return queryForMap;
	}

	/**
	 * @Description: 获取打印数据项信息表-数据项名
	 * @Param: labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: tempMap 获取打印数据项信息表-数据项名
	 * @Author: lqh
	 * @ChangeLog: 2022-11-8 lqh 创建方法
	 */
	public Map<String, Object> getItemsNameInfo(String labelId, String dataAuth) {

		String sql = "SELECT T.DATA_ITEMS_NAME " 
				+ " FROM T_CO_LABEL_DATA_ITEMS T WHERE T.TEMPLATE_ID=? "
				+ "AND T.LABEL_COUNT ='Y'  ";
		Map<String, Object> tempMap = daoSupport.queryForMap(sql, new Object[] { labelId });

		return tempMap;
	}
	/**
	 * @Description: 判断物料SN
	 * @Param: itemSn 物料sn
	 * @Param: dataAuth 组织结构
	 * @Param: type 类型 1：判断是否冻结，2.查询是否存在与库存表
	 * @Return: list 获取数据
	 * @Author: lqh
	 * @ChangeLog: 2022-11-8 lqh 创建方法
	 */
	public List<Map<String, Object>> getWmsStockInfo(String itemSn, String dataAuth, String type) {
		
		String sql = "SELECT T.ITEM_CODE,T.ITEM_QTY FROM T_WMS_STOCK_INFO T ";
		if (type.equals("1")) {
			sql += " WHERE IS_FREEZE='Y' AND ITEM_SN=? AND data_auth=?";
		} else {
			sql += " where ITEM_SN=? AND data_auth=?";
		}
		List<Map<String,Object>> queryForMapList = daoSupport.queryForMapList(sql, new Object[] { itemSn, dataAuth });

		return queryForMapList;
	}
	
	
	  public List<Map<String, Object>> getWmsStockInfo(String itemSn, String dataAuth) {

			String getStockInfoSql = "SELECT * FROM T_WMS_STOCK_INFO  WHERE ITEM_SN = ? AND DATA_AUTH= ? ";

			List<Map<String,Object>> itemList = daoSupport.queryForMapList(getStockInfoSql, new Object[] { itemSn, dataAuth });

			return itemList;
		}
	/**
	 * @Description: 获取模板数据项数据源配置
	 * @Param: labelId 模板id
	 * @Param: dataAuth 组织结构
	 * @Param: otherName 数据项别名
	 * @Return: list 获取数据
	 * @Author: lqh
	 * @ChangeLog: 2020-11-8 lqh 创建方法
	 */
	public List<Map<String, Object>> getLabelItemInfo(String labelId, String otherName, String dataAuth) {

		String itemSql = "SELECT T.* FROM T_CO_LABEL_DATASOURCE  T "
				+ "WHERE T.TEMPLATE_ID = ?  AND DATA_AUTH = ?";
		List<Map<String,Object>> queryForMapList = daoSupport.queryForMapList(itemSql, new Object[] { labelId, dataAuth });

		return queryForMapList;
	}
	/**
	 * @Description: 获取模板数据项配置信息表
	 * @Param: labelId 模板id
	 * @Param: dataAuth 组织结构
	 * @Param: otherName 数据项别名
	 * @Return: list 获取数据
	 * @Author: lqh
	 * @ChangeLog: 2022-11-8 lqh 创建方法
	 */
	public List<Map<String, Object>> getDataconfigureInfo(String labelId, String otherName, String dataAuth) {

		String tempSql = "SELECT T.* FROM T_CO_LABEL_DATACONFIGURE T " + "WHERE T.TEMPLATE_ID=? AND T.ITEM_ALIAS=? AND DATA_AUTH = ? ";
		List<Map<String,Object>> queryForMapList = daoSupport.queryForMapList(tempSql, new Object[] { labelId, otherName, dataAuth });

		return queryForMapList;
	}
	
	/**
	 * @Description: 获取库存信息
	 * @Param: itemSn 物料SN
	 * @Param: dataAuth 组织机构
	 * @Return: itemList 库存信息
	 * @Author: lqh
	 * @ChangeLog: 2022-11-11 lqh 创建方法
	 */
	public List<Map<String, Object>> getWmsStock(String itemSn, String dataAuth) {

		String getStockInfoSql = " SELECT ID,DEPT_ID, CREATE_USER, to_char(CREATE_TIME,'yyyy-MM-DD HH24:MI:SS') CREATE_TIME, "
				+ "EDIT_USER,to_char(EDIT_TIME,'YYYY-MM-DD HH24:MI:SS') EDIT_TIME, DATA_AUTH,"
				+ "to_char(INSPECT_TIME,'YYYY-MM-DD HH24:MI:SS') INSPECT_TIME, INSTOCK_EMP,"
				+ "to_char(INSTOCK_TIME,'YYYY-MM-DD HH24:MI:SS')  INSTOCK_TIME,TO_CHAR(INVALID_DATE,'YYYY-MM-DD HH24:MI:SS') INVALID_DATE, "
				+ "IN_DOC, IS_FREEZE, IS_INSPECT, IS_RETURN, IS_SCRAP, ITEM_LOT, LIGHT_STATUS, ITEM_QTY, ITEM_SN, "
				+ "LIGHT_DOC, MANUFACTURER, MEMO, OUT_DOC, PACK_FIRST, PACK_FORTH, PACK_SECOND, PACK_THIRD, "
				+ "PRODUCT_DATE, QC_STATUS, STATUS, STOCK_AUTH, STORAGE_TIME, CONSIGNOR, CUST_ID, SUPPLIER_ID, "
				+ "WH_ID, ITEM_CODE_ID, DISTRICT_ID, STORAGE_ID, ITEM_TYPE, ITEM_GENRE, ITEM_ATTR, SN09_CODE, "
				+ "ITEM_CODE, ABC_TYPE FROM T_WMS_STOCK_INFO T " 
				+ " WHERE T.ITEM_SN = ? AND T.DATA_AUTH=? AND T.STATUS NOT IN('1','14')";

		List<Map<String,Object>> itemList = daoSupport.queryForMapList(getStockInfoSql,
				new Object[] { itemSn, dataAuth });

		return ServiceFacade.getDaoSupport().convertMapKey(itemList, MapKeyCaseType.UPPER);
	}
	
    /**
     * 根据id删除库存物料信息
     * @param id
     * @param modelAction
     */
    public void getItemIdDel(String id,String dataAuth) {
    	try {
    		String sql = "DELETE FROM T_WMS_STOCK_INFO WHERE ID = ? AND DATA_AUTH = ?";
    		daoSupport.executeSQL(sql, new Object[] {id,dataAuth});
			log.error("getItemIdDel：：" + id);
    	} catch (Exception e) {
			log.error("删除失败"+e.getMessage());
		}
    }
    /**
	 * @Description: 获取物料拆分流水
	 * @Param: itemSn 原物料SN
	 * @Param: dataAuth 组织机构
	 * @Return: tempMap 获取物料拆分流水信息
	 * @Author: lqh
	 * @ChangeLog: 2022-11-11 lqh 创建方法
	 */
	public Map<String, Object> getItemSplitInfo(String itemSn, String dataAuth) {

		String sql = "SELECT T.MAX_NUM " + " FROM T_CO_ITEM_SPLIT_LOT T " + " WHERE T.ITEM_SN_OLD=? AND T.DATA_AUTH=? ";
		Map<String, Object> tempMap = daoSupport.queryForMap(sql, new Object[] { itemSn, dataAuth });

		return tempMap;
	}
	
	public int editWmsStock(String itemSn ,String editUser,Date editTime,String dataAuth,BigDecimal tempNum ) {
		try {
			String sql = "UPDATE T_WMS_STOCK_INFO SET ITEM_QTY = ? ,EDIT_USER = ?, EDIT_TIME = ? WHERE ITEM_SN = ? AND DATA_AUTH = ?";
			daoSupport.executeSQL(sql, new Object[] {tempNum,editUser,editTime,itemSn,dataAuth});
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			return 0;
		}
		
		return 1;
	}
	
	/**
	 * @Description: 物料SN获取生产物料中间表存在的对应数量
	 * @Param:itemSn 物料SN
	 * @Return: int 物料SN对应数量
	 * @Author: lqh
	 * @ChangeLog: 2022-11-14 lqh 创建方法
	 */
	public int countMidSpotItem(String itemSn, String dataAuth) {
		String sql = "SELECT COUNT(id) AS COUNT    FROM T_MID_SPOT_ITEM_INFO T WHERE T.ITEM_SN = ? AND T.DATA_AUTH = ?";
		int countSql = daoSupport.queryForInt(sql, new Object[] {itemSn,dataAuth});
		return countSql;
	}
	
	/**
	 * @Description: 物料SN获取生产物料中间表信息
	 * @Param:itemSn 物料SN
	 * @Return: List<Map> 生产物料中间表信息
	 * @Author: lqh
	 * @ChangeLog: 2022-11-14 lqh 创建方法
	 */
	public List<Map<String, Object>> getMidSpotItemInfo(String itemSn, String dataAuth) {
		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			 sql="SELECT F_C_GETNEWID() AS ID, now() AS CREATE_TIME, "
					+ "T.ITEM_CODE AS ITEM_CODE, T.SUPPLIER_CODE AS SUPPLIER_CODE,  "
					+ "T.ITEM_LOT AS ITEM_LOT,  OUT_DOC AS OUT_DOC, T.STATUS AS STATUS, "
					+ "T.INVALID_DATE AS INVALID_DATE, T.ITEM_QTY AS ITEM_QTY, "
					+ "T.ITEM_SN AS ITEM_SN "
					+ "FROM T_MID_SPOT_ITEM_INFO T WHERE T.ITEM_SN = ? AND T.DATA_AUTH = ?  and rowNum < 2";
			List<Map<String, Object>> midSpotItemList = daoSupport.queryForMapList(sql,new Object[] {itemSn,dataAuth});
			return midSpotItemList;
		}else {
			sql="SELECT F_C_GETNEWID() AS ID, SYSDATE AS CREATE_TIME, "
					+ "T.ITEM_CODE AS ITEM_CODE, T.SUPPLIER_CODE AS SUPPLIER_CODE,  "
					+ "T.ITEM_LOT AS ITEM_LOT,  OUT_DOC AS OUT_DOC, T.STATUS AS STATUS, "
					+ "T.INVALID_DATE AS INVALID_DATE, T.ITEM_QTY AS ITEM_QTY, "
					+ "T.ITEM_SN AS ITEM_SN "
					+ "FROM T_MID_SPOT_ITEM_INFO T WHERE T.ITEM_SN = ? AND T.DATA_AUTH = ?   limit 2";
			List<Map<String, Object>> midSpotItemList = daoSupport.queryForMapList(sql,new Object[] {itemSn,dataAuth});
			return midSpotItemList;
		}

	}
	/**
	 * @Description: 获取标签基础信息
	 * @Param:labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: map 打印包装规则信息
	 * @Author: lqh
	 * @ChangeLog: 2022-11-17 lqh 创建方法 getLabelInfo
	 */
	@SuppressWarnings("unchecked")
	public Map<String, Object> getLabelInfo(String labelId, String dataAuth) {

		String sql = "SELECT T.ID LABEL_ID,T.LABEL_NAME LABEL_NAME,T.LABELCSS,T.MODEL_FILE_S, "
				+ " T.LABEL_TYPE, LABEL_MD5,  T.SAMPLE_MAP,T.LABEL_LENGTH," + " T.LABEL_WIDTH,T.SIZE_UNIT "
				+ " FROM T_CO_LABEL_TEMPLATE T "
				+ " WHERE 1=1 "
				+ " AND T.ID = ? "
				+ " AND T.DATA_AUTH = ? "
				+ " ORDER BY T.LABEL_TYPE";
		Map<String, Object> map = daoSupport.queryForMap(sql, new Object[] {labelId,dataAuth} );

		return map;
	}
	/**
	 * @Description 模板ID获取模板名称
	 * @Param: tableId 模板ID
	 * @author liaojun
	 * @ChangeLog: 2022-04-25 liaojun 创建方法
	 *
	 */
	public String getLabelName(String tableId) {
		String sql = "select T1.LABEL_NAME from T_CO_LABEL_TEMPLATE T1 where T1.ID = :tableId";
		Map<String, Object> sqlParaMap = new HashMap<String, Object>();
		sqlParaMap.put("tableId", tableId);
		List<Map<String,Object>> itemlist = daoSupport.queryForMapList(sql, sqlParaMap);
		String table = itemlist.get(0).get("LABEL_NAME").toString();
		return table;
	}
	/**
	 * @Description 获取条码打印数据
	 * @Param: tableId 模板ID
	 * @author 罗青寒
	 * @ChangeLog: 2022-12-7 罗青寒 创建方法 
	 */
	public Map<String, Object> getLabelInfo(String id){
		
		String sql = "SELECT * FROM T_CO_PRINT_LOG WHERE ID = ?";
		Map<String, Object> getLabelInfo = daoSupport.queryForMap(sql,new Object[] {id});
		return getLabelInfo;
	}
	
	/**
	 * 
	 * @MethodName: editItemSplitLot
	 * @Description: 修改物料拆分流水
	 * @author wangxiang
	 * @param itemSplitLot void
	 * @date 2023-02-15 14:17:28
	 */
	public void editItemSplitLot(ItemSplitLot itemSplitLot) {
		
		String upsql = "  UPDATE T_CO_ITEM_SPLIT_LOT SET EDIT_USER =?  , EDIT_TIME =?   ,MAX_NUM = ? WHERE ITEM_SN_OLD=? AND DATA_AUTH=?  " ;
		
		daoSupport.executeSQL(upsql, new Object[] {itemSplitLot.getCreateUser(),new Date(),itemSplitLot.getMaxNum(),itemSplitLot.getItemSnOld(),itemSplitLot.getDataAuth()  });
		
	}
}
