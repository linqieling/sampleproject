
package moredev.common.cls;

import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.webservice.IWebService;
import com.more.fw.sdk.ServiceFacade;

/**
  * 条码打印公用类
 * @author lcb
 * @Date 2022年10月18日
 */
public class BussCodePrint{

	private static DaoSupport daoSupport=ServiceFacade.getDaoSupport();
	
	/**
	 * @Description: 获取打印数据项信息
	 * @Param:labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: itemList 打印数据项信息
	 */

	public static List<Map<String, Object>> getDataItemsInfo(String labelId, String dataAuth) {

		String sql = "SELECT T.TEMPLATE_ID,T.DATA_ITEMS_NAME,T.DATA_ITEMS_ALIAS, " + " T.BARCODE_ITEM "
				+ " FROM T_CO_LABEL_DATA_ITEMS T " + " WHERE T.TEMPLATE_ID=? AND T.PICTURE_FLAG!='Y'  ORDER BY SEQ";
		List<Map<String, Object>> itemList = daoSupport.queryForMapList(sql, new Object[] { labelId });

		return itemList;
	}
	
	/**
	 * @Description: 获取打印包装规则信息
	 * @Param:labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: map 打印包装规则信息
	 * @Author: wzy
	 * @ChangeLog: 2020-3-9 wzy 创建方法
	 */
	@SuppressWarnings("unchecked")
	public static Map<String, Object> getPackagingRulesInfo(String labelId, String dataAuth) {

		String sql = "SELECT T.CLASS_ONE_LABEL_ID, " + " T.CLASS_ONE_LABEL_ITEM, " + " T.CLASS_TWO_LABEL_ID, "
				+ " T.CLASS_TWO_LABEL_ITEM, " + " T.CLASS_THREE_LABEL_ID, " + " T.CLASS_THREE_LABEL_ITEM "
				+ " FROM ML_PACKAGING_RULES T " + " WHERE T.ITEM_LABEL_ID = ?  ";
		Map<String, Object> map = daoSupport.queryForMap(sql, new Object[] { labelId });

		return map;
	}
	
	/**
	 * @Description: 根据获取打印日志ID获取打印信息
	 * @Param:labelId 打印日志ID
	 * @Return: map 打印信息
	 * @Author: csj
	 * @ChangeLog: 2020-9-23 csj 创建方法
	 */
	@SuppressWarnings("unchecked")
	public static Map<String, Object> getPrintInfoById(String dataId) {

		String sql = "SELECT T.PRINT_CONTEENT FROM T_CO_PRINT_LOG T WHERE T.ID=?  ";
		Map<String, Object> map = daoSupport.queryForMap(sql, new Object[] { dataId });

		return map;
	}
	
	/**
	 * @Description: 获取标签数据项信息
	 * @Param:labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: labelList 获取标签数据项信息
	 * @Author: wzy
	 * @ChangeLog: 2020-3-9 wzy 创建方法
	 */
	public static List<Map<String, Object>> getLabelDataInfo(String labelId, String dataAuth) {

		String sql = " SELECT DISTINCT T.ITEM_ALIAS, T1.DATA_ITEMS_NAME,T.COLUMN_NAME "
				+ " FROM T_CO_LABEL_DATACONFIGURE T " + " LEFT JOIN T_CO_LABEL_DATA_ITEMS T1 "
				+ " ON T.TEMPLATE_ID = T1.TEMPLATE_ID  " + " AND T.ITEM_ALIAS = T1.DATA_ITEMS_ALIAS "
				+ " WHERE T.TEMPLATE_ID = ?  ";
		List<Map<String, Object>> labelList = daoSupport.queryForMapList(sql, new Object[] { labelId });

		return labelList;
	}
	
	/**
	 * @Description: 获取模板数据源
	 * @Param:labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: map 获取模板数据源信息
	 * @Author: wzy
	 * @ChangeLog: 2020-3-9 wzy 创建方法
	 */
	public static Map<String, Object> getLabelSourceInfo(String labelId, String dataAuth) {

		String sql = "SELECT T.SQL_TEXT,T.CODE_ALIAS,T.NUM_ALIAS " + " FROM T_CO_LABEL_DATASOURCE T "
				+ "WHERE T.TEMPLATE_ID=?  ";
		Map<String, Object> map = daoSupport.queryForMap(sql, new Object[] { labelId });

		return map;
	}
	
	/**
	 * @Description: 获取打印数据项信息表-数据项名
	 * @Param: labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: tempMap 获取打印数据项信息表-数据项名
	 * @Author: wzy
	 * @ChangeLog: 2020-3-9 wzy 创建方法
	 */
	public static Map<String, Object> getItemsNameInfo(String labelId, String dataAuth) {

		String sql = "SELECT T.DATA_ITEMS_NAME " + " FROM T_CO_LABEL_DATA_ITEMS T WHERE T.TEMPLATE_ID=? "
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
	 * @Author: wzy
	 * @ChangeLog: 2020-3-9 wzy 创建方法
	 */
	public static List<Map<String, Object>> getWmsStockInfo(String itemSn, String dataAuth, String type) {
		List<Map<String, Object>> list;
		String sql = "SELECT T.ITEM_CODE,T.ITEM_QTY FROM T_WMS_STOCK_INFO T ";
		if (type.equals("1")) {
			sql += " WHERE IS_FREEZE='Y' AND ITEM_SN=? AND data_auth=?";
		} else {
			sql += " where ITEM_SN=? AND data_auth=?";
		}

		list = daoSupport.queryForMapList(sql, new Object[] { itemSn, dataAuth });

		return list;
	}

	/**
	 * @Description: 获取模板数据项数据源配置
	 * @Param: labelId 模板id
	 * @Param: dataAuth 组织结构
	 * @Param: otherName 数据项别名
	 * @Return: list 获取数据
	 * @Author: wzy
	 * @ChangeLog: 2020-3-9 wzy 创建方法
	 */
	public static List<Map<String, Object>> getLabelItemInfo(String labelId, String otherName, String dataAuth) {

		String itemSql = "SELECT T.* FROM T_CO_LABEL_ITEM_DATASOURCE T "
				+ "WHERE T.TEMPLATE_ID = ? AND T.ITEM_ALIAS=? ";
		List<Map<String, Object>> itemList =daoSupport.queryForMapList(itemSql, new Object[] { labelId, otherName });

		return itemList;
	}
	
	/**
	 * @Description: 获取模板数据项配置信息表
	 * @Param: labelId 模板id
	 * @Param: dataAuth 组织结构
	 * @Param: otherName 数据项别名
	 * @Return: list 获取数据
	 * @Author: wzy
	 * @ChangeLog: 2020-3-9 wzy 创建方法
	 */
	public static List<Map<String, Object>> getDataconfigureInfo(String labelId, String otherName, String dataAuth) {

		String tempSql = "SELECT T.* FROM T_CO_LABEL_DATACONFIGURE T " + "WHERE T.TEMPLATE_ID=? AND T.ITEM_ALIAS=?  ";
		List<Map<String, Object>> tempList = daoSupport.queryForMapList(tempSql, new Object[] { labelId, otherName });

		return tempList;
	}
}
