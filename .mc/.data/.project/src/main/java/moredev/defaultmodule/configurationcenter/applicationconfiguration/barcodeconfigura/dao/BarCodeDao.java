package moredev.defaultmodule.configurationcenter.applicationconfiguration.barcodeconfigura.dao;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
public class BarCodeDao {
	
	public static List<Map<String, Object>> getTableDefaultData(){
		// 数据库类型
		String sql = "SELECT * FROM (SELECT '料号' AS content ,'' AS dataSource, 1 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'A' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '数量' AS content ,'' AS dataSource, 2 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'B' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '批号' AS content ,'' AS dataSource, 3 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'C' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '供应商代码' AS content ,'' AS dataSource, 4 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'D' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '追溯码' AS content ,'' AS dataSource, 5 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'E' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '生产日期' AS content ,'' AS dataSource, 6 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'F' AS columnContent FROM dual\r\n"
				+
				"UNION\r\n" + 
				"SELECT '流水号' AS content ,'' AS dataSource, 7 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'G' AS columnContent FROM dual\r\n"
				+
				"UNION\r\n" + 
				"SELECT '扩展字段A' AS content ,'' AS dataSource, 8 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'H' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '扩展字段B' AS content ,'' AS dataSource, 9 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'I' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '扩展字段C' AS content ,'' AS dataSource, 10 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'J' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '扩展字段D' AS content ,'' AS dataSource, 11 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'K' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '扩展字段E' AS content ,'' AS dataSource, 12 AS startPos, '' AS conentLength,'' AS methodName,'' AS prefixLen,'' AS suffixLen,'' AS memo ,'L' AS columnContent FROM dual) A \r\n" + 
				"ORDER BY A.startPos";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> dataList = daoSupport.queryForMapList(sql);
		return dataList;
	}
	
	public static List<Map<String, Object>> getTableDefaultDataDatabase(){
		// 数据库类型
		String sql = "SELECT * FROM (SELECT '料号' AS content ,'' AS dataSource, '' AS columnName, '' AS filterColumn,'' AS methodName,'' AS memo,'A' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '数量' AS content ,'' AS dataSource, '' AS columnName, '' AS filterColumn,'' AS methodName,'' AS memo,'B' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '批号' AS content ,'' AS dataSource, '' AS columnName, '' AS filterColumn,'' AS methodName,'' AS memo,'C' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '供应商代码' AS content ,'' AS dataSource, '' AS columnName, '' AS filterColumn,'' AS methodName,'' AS memo,'D' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '追溯码' AS content ,'' AS dataSource, '' AS columnName, '' AS filterColumn,'' AS methodName,'' AS memo,'E' AS columnContent FROM dual\r\n" + 
				"UNION\r\n" + 
				"SELECT '生产日期' AS content ,'' AS dataSource, '' AS columnName, '' AS filterColumn,'' AS methodName,'' AS memo,'F' AS columnContent FROM dual) A \r\n"
				+ 
				"ORDER BY A.columnContent";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> dataList = daoSupport.queryForMapList(sql);
		return dataList;
	}
}
