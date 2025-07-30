package moredev.datacenter.warehousedata.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

/**
 * @Title 呆滞周期分布类
 * @Description 呆滞周期分布类
 * @ClassName DullPeriodSpread
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-6 zwn 创建类 
 */
public class DullPeriodSpreadDao {

	
	/**调用方法 获取结果
	 * @param whCode 仓库名
	 * @param itemAttr  生产类别
	 * @param itemCode  物料料号
	 * @param itemGenre  物料分组
	 * @param itemType  存货类型
	 * @param dullPeriod 呆滞周期
	 * @param dullNum  呆滞数量
	 * @param dullRate  导致周期比例
 	 * @param page 分页
	 * @return
	 */
	public List<Map<String, Object>> queryDullPeriodSpreadList(String  whCode,String itemAttr,String itemCode,String itemGenre,
			String itemType,String dullPeriod,String dullNum,String dullRate,String dataAuth){
		
		Map<String, Object> maps = queryDullPSSql( whCode, itemAttr, itemCode, itemGenre,
				itemType, dullPeriod, dullNum, dullRate, dataAuth);
		String querySql= StrKit.toString(maps.get("sql"));
		Map<String, Object> sqlParaMap = (Map<String, Object>) maps.get("whereMap");
		List<Map<String, Object>> pagingResult = new ArrayList<Map<String,Object>>();
		pagingResult =  ServiceFacade.getDaoSupport().queryForMapList(querySql, sqlParaMap);
		
		return pagingResult;
	}
	
	
	
	/**sql处理
	 * @param whCode 仓库名
	 * @param itemAttr  生产类别
	 * @param itemCode  物料料号
	 * @param itemGenre  物料分组
	 * @param itemType  存货类型
	 * @param dullPeriod 呆滞周期
	 * @param dullNum  呆滞数量
	 * @param dullRate  导致周期比例
 	 * @param page 分页
	 * @return
	 */
	 public Map<String, Object> queryDullPSSql(String  whCode,String itemAttr,String itemCode,String itemGenre,
				String itemType,String dullPeriod,String dullNum,String dullRate,String dataAuth){
			
			Map<String, Object> sqlParaMap = new HashMap<String, Object>();
			String whereSql = "";	
			Map<String, Object> map=new HashMap<String, Object>();
			if (StrKit.isNotBlank(whCode)) {
				whereSql += " AND TA.WH_ID IN ( ";
				map= this.setSqlWhereMap(whereSql,whCode,"whCode");
				whereSql=map.get("sqlWhere").toString();
				sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
			}
			if (StrKit.isNotBlank(itemAttr)) {
				whereSql += " AND TB.ITEM_ATTR in ( '"+ itemAttr +"')";
				sqlParaMap.put("itemAttr", itemAttr);
			}
			if (StrKit.isNotBlank(itemCode)) {
				whereSql += " AND TA.ITEM_CODE_ID in ( '"+ itemCode +"')";
				sqlParaMap.put("itemCode",itemCode);
			}
			if (StrKit.isNotBlank(itemGenre)) {
				whereSql += " AND TB.ITEM_GENRE IN ( ";
				map= this.setSqlWhereMap(whereSql,itemGenre,"itemGenre");
				whereSql=map.get("sqlWhere").toString();
				sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
//				String[] itemGenreStrings =  itemGenre.replaceAll("\\[", "").replaceAll("\\]", "").split(",");
//				whereSql += " AND TB.ITEM_GENRE in ( '"+ itemGenre +"')";
//				sqlParaMap.put("itemGenre",itemGenre);.
			}
			if (StrKit.isNotBlank(itemType)) {
				whereSql += " AND TB.ITEM_TYPE in ( '"+ itemType +"')";
				sqlParaMap.put("itemType",itemType);
			}
			
			/*组织机构*/
			if (StrKit.isNotBlank(dataAuth)) {
				whereSql += " AND TB.DATA_AUTH in ( '"+ dataAuth +"')";
				sqlParaMap.put("dataAuth", dataAuth);
			}
			/*呆滞数量*/
//			if (StrKit.isNotBlank(dullNum)) {
//				whereSql += " AND t.STORAGE_CODE in ( '"+ whCode +"')";
//				map= this.setSqlWhereMap(whereSql,dullNum,"dullNum");
//				whereSql=map.get("whereSql").toString();
//				sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
//			}
			/*呆滞比例*/
//			if (StrKit.isNotBlank(dullRate)) {
//				whereSql += " AND t.STORAGE_CODE in ( '"+ whCode +"')";
//				map= this.setSqlWhereMap(whereSql,dullRate,"dullRate");
//				whereSql=map.get("whereSql").toString();
//				sqlParaMap.putAll((Map<String, Object>) map.get("sqlMap"));
//			}
			
			//根据条件查询到相应的数据
			String  sql = "";
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
				sql="SELECT\r\n" + 
						"	 FLOOR(date_part('day', now()-(to_date(to_char(Ta.INSTOCK_TIME, 'yyyy-MM-dd'),'yyyy-MM-dd') +( tb.DULL_CYCLE || 'day' ) :: interval)) / 30)+1 AS MONTH_COUNT,  \r\n" + 
						"	\r\n" + 
						"	ROUND(SUM(ITEM_QTY),2) AS dullNum,\r\n" + 
						"	\r\n" + 
						"	(	CASE\r\n" + 
						"			FLOOR(date_part('day', now()-(to_date(to_char(Ta.INSTOCK_TIME, 'yyyy-MM-dd'),'yyyy-MM-dd') +( tb.DULL_CYCLE || 'day' ) :: interval)) / 30)+1 \r\n" + 
						"			WHEN 1 THEN\r\n" + 
						"			'小于一个月' \r\n" + 
						"			WHEN 2 THEN\r\n" + 
						"			'大于等于一个月，小于两个月' \r\n" + 
						"			WHEN 3 THEN\r\n" + 
						"			'大于等于两个月，小于三个月' \r\n" + 
						"			WHEN 4 THEN\r\n" + 
						"			'大于等于三个月，小于四个月' \r\n" + 
						"			WHEN 5 THEN\r\n" + 
						"			'大于等于四个月，小于五个月' \r\n" + 
						"			WHEN 6 THEN\r\n" + 
						"		    '大于等于五个月，小于六个月' \r\n" + 
						"			WHEN 7 THEN\r\n" + 
						"			'大于等于六个月，小于七个月' \r\n" + 
						"			WHEN 8 THEN\r\n" + 
						"			'大于等于七个月，小于八个月' \r\n" + 
						"			WHEN 9 THEN\r\n" + 
						"			'大于等于八个月，小于九个月' \r\n" + 
						"			WHEN 10 THEN\r\n" + 
						"			'大于等于九个月，小于十个月' \r\n" + 
						"			WHEN 11 THEN\r\n" + 
						"			'大于等于十个月，小于十一个月' \r\n" + 
						"			WHEN 12 THEN\r\n" + 
						"			'大于等于十一个月，小于十二个月' ELSE '大于等于一年' \r\n" + 
						"		END) AS dullPeriod,\r\n" + 
						"	\r\n" + 
						"	ROUND(SUM( ITEM_QTY ) / (SELECT\r\n" + 
						"				SUM( ITEM_QTY ) \r\n" + 
						"			FROM\r\n" + 
						"				T_WMS_STOCK_INFO TA  JOIN T_CO_ITEM_EXTEND TB ON TA.ITEM_CODE_ID = TB.ITEM_ID  \r\n" + 
						"				AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" + 
						"			WHERE\r\n" + 
						"				FLOOR(date_part('day', now()-(to_date(to_char(Ta.INSTOCK_TIME, 'yyyy-MM-dd'),'yyyy-MM-dd') +( tb.DULL_CYCLE || 'day' ) :: interval)) / 30) >= 0  \r\n" + whereSql+
						"				AND TA.DATA_AUTH = TB.DATA_AUTH AND TB.DULL_CYCLE IS NOT NULL\r\n" + 
						"				),4)*100||'%' AS dullRate\r\n" + 
						"\r\n" + 
						"FROM\r\n" + 
						"	T_WMS_STOCK_INFO TA  JOIN T_CO_ITEM_EXTEND TB ON TA.ITEM_CODE_ID = TB.ITEM_ID  \r\n" + 
						"	AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" + 
						"WHERE\r\n" + 
					"	 FLOOR(date_part('day', now()-(to_date(to_char(Ta.INSTOCK_TIME, 'yyyy-MM-dd'),'yyyy-MM-dd') +( tb.DULL_CYCLE || 'day' ) :: interval)) / 30) >= 0  \r\n" + whereSql
					+ " AND TB.DULL_CYCLE IS NOT NULL	" + " AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" +
						"GROUP BY\r\n" + 
						"	 FLOOR(date_part('day', now()-(to_date(to_char(Ta.INSTOCK_TIME, 'yyyy-MM-dd'),'yyyy-MM-dd') +( tb.DULL_CYCLE || 'day' ) :: interval)) / 30) \r\n" + 
						"	\r\n" + 
						"ORDER BY\r\n" + 
						"	MONTH_COUNT";
				
				

				Map<String, Object> maps = new HashMap<String, Object>();
				maps.put("sql", sql);
				maps.put("whereMap", sqlParaMap);
				return maps;
			}else {
				sql="SELECT\r\n" + 
						"	FLOOR( ( SYSDATE - TA.INSTOCK_TIME - TB.DULL_CYCLE ) / 30 ) + 1 AS MONTH_COUNT, \r\n" + 
						"	\r\n" + 
						"	ROUND(SUM(ITEM_QTY),2) AS dullNum,\r\n" + 
						"	\r\n" + 
						"	(	CASE\r\n" + 
						"			FLOOR( ( SYSDATE - TA.INSTOCK_TIME - TB.DULL_CYCLE ) / 30 ) + 1 \r\n" + 
						"			WHEN 1 THEN\r\n" + 
						"			'小于一个月' \r\n" + 
						"			WHEN 2 THEN\r\n" + 
						"			'大于等于一个月，小于两个月' \r\n" + 
						"			WHEN 3 THEN\r\n" + 
						"			'大于等于两个月，小于三个月' \r\n" + 
						"			WHEN 4 THEN\r\n" + 
						"			'大于等于三个月，小于四个月' \r\n" + 
						"			WHEN 5 THEN\r\n" + 
						"			'大于等于四个月，小于五个月' \r\n" + 
						"			WHEN 6 THEN\r\n" + 
						"			'大于等于五个月，小于六个月' \r\n" + 
						"			WHEN 7 THEN\r\n" + 
						"			'大于等于六个月，小于七个月' \r\n" + 
						"			WHEN 8 THEN\r\n" + 
						"			'大于等于七个月，小于八个月' \r\n" + 
						"			WHEN 9 THEN\r\n" + 
						"			'大于等于八个月，小于九个月' \r\n" + 
						"			WHEN 10 THEN\r\n" + 
						"			'大于等于九个月，小于十个月' \r\n" + 
						"			WHEN 11 THEN\r\n" + 
						"			'大于等于十个月，小于十一个月' \r\n" + 
						"			WHEN 12 THEN\r\n" + 
						"			'大于等于十一个月，小于十二个月' ELSE '大于等于一年' \r\n" + 
						"		END) AS dullPeriod,\r\n" + 
						"	\r\n" + 
						"	ROUND(SUM( ITEM_QTY ) / (SELECT\r\n" + 
						"				SUM( ITEM_QTY ) \r\n" + 
						"			FROM\r\n" + 
						"				T_WMS_STOCK_INFO TA  JOIN T_CO_ITEM_EXTEND TB ON TA.ITEM_CODE_ID = TB.ITEM_ID  \r\n" + 
						"				AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" + 
						"			WHERE\r\n" + 
						"				FLOOR( ( SYSDATE - TA.INSTOCK_TIME - TB.DULL_CYCLE ) / 30 ) >= 0 \r\n" + whereSql+
						"				AND TA.DATA_AUTH = TB.DATA_AUTH AND TB.DULL_CYCLE IS NOT NULL\r\n" + 
						"				),4)*100||'%' AS dullRate\r\n" + 
						"\r\n" + 
						"FROM\r\n" + 
						"	T_WMS_STOCK_INFO TA  JOIN T_CO_ITEM_EXTEND TB ON TA.ITEM_CODE_ID = TB.ITEM_ID  \r\n" + 
						"	AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" + 
						"WHERE\r\n" + 
					"	FLOOR( ( SYSDATE - TA.INSTOCK_TIME - TB.DULL_CYCLE ) / 30 ) >= 0 \r\n" + whereSql
					+ "  AND TB.DULL_CYCLE IS NOT NULL 	" + "AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" + 
						"GROUP BY\r\n" + 
						"	FLOOR( ( SYSDATE - TA.INSTOCK_TIME - TB.DULL_CYCLE ) / 30 ) \r\n" + 
						"	\r\n" + 
						"ORDER BY\r\n" + 
						"	MONTH_COUNT";
				
				

				Map<String, Object> maps = new HashMap<String, Object>();
				maps.put("sql", sql);
				maps.put("whereMap", sqlParaMap);
				return maps;
				
		
			}
			 
	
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
			//获取到map中的值，
			parameter=parameter.substring(0, parameter.length());
			//将map值转为对应的数组
			String[] parameters = StrKit.splitToArray(parameter,',');
			//存放  结果及数组
			Map<String, Object> valueArrayMap = new HashMap<String, Object>();
//			List<Map<String, String>> list= new ArrayList<Map<String,String>>();
			//存放查询sql 和 查 询条件
			Map<String, Object> sqlMap = new HashMap<String, Object>();
			
			for (int i = 0; i < parameters.length; i++) {
				String replace = parameters[i].replaceAll("\\[", "");
				replace = replace.replaceAll("\\]", "");
				replace = replace.replaceAll(" ", "");
				if(i==0) {
					sqlWhere+=":"+where+i+" ";
					valueArrayMap.put(where+i,replace);
				}else {
					sqlWhere+=",:"+where+i;
					valueArrayMap.put(where+i,replace);
				}
			}

				sqlWhere+=") ";

			
			sqlMap.put("sqlWhere", sqlWhere);
			sqlMap.put("sqlMap", valueArrayMap);
			return sqlMap;
		}
	 
	 
	 
	 
	 
	 
	
	 

}
