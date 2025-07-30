package moredev.datacenter.warehousedata.dao;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;



import moredev.datacenter.warehousedata.web.vo.StockAgeInfoVo;
import net.bytebuddy.asm.Advice.This;

/**
 * @Title 库龄分析报表
 * @Description 库龄分析报表类
 * @ClassName StockAgeInfoDao
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-6 zwn 创建类 
 */
public class StockAgeInfoDao {
	
	private Logger logging = LoggerFactory.getLogger(This.class);
	
	/**
	 * 获取库龄 分组后的统计情况 进行条件查询
	 * @param whCode
	 * @param itemAttr
	 * @param itemCode
	 * @param itemGenre
	 * @param itemType
	 * @param instockTime
	 * @return
	 */
	public List<StockAgeInfoVo> stockeinfoList(String whCode,String  itemAttr,String itemCode,
			String itemGenre,String itemType,String[]  instockTime ,String dataAuth){
		Map<String, Object> maps = stockeinfoSqlMap(  whCode,  itemAttr, itemCode,
				 itemGenre, itemType,  instockTime,dataAuth);
		String querySql= StrKit.toString(maps.get("sql"));
		Map<String, Object> sqlParaMap = (Map<String, Object>) maps.get("whereMap");
		
		return ServiceFacade.getDaoSupport().queryForBeanList(querySql, sqlParaMap,StockAgeInfoVo.class);
		
	}
	
	
	/**
	 * 获取库龄 分组后的统计情况 进行条件查询
	 * @param whCode  仓库
	 * @param itemAttr  生产类别
	 * @param itemCode  物料料号
	 * @param itemGenre   物料分组
	 * @param itemType    存货类别
	 * @param instockTime  入库时间
	 * @return
	 */
	public Map<String,Object>  stockeinfoSqlMap(String whCode,String  itemAttr,String itemCode,
			String itemGenre,String itemType,String[]  instockTime,String dataAuth ){
		
		
		//查询条件键值对集合
		Map<String,Object> whereParaMap = new HashMap<String,Object>();
		//查询语句
		String sqlWhere="";
		//存放条件键 ，值的数组
		Map<String,Object> setMap= new HashMap<String,Object>();
		
		Map<String,Object> map= new HashMap<String,Object>();

		
	//拼接查询条件
		
		//判断查询条件是否为空
		if (StrKit.isNotBlank(whCode)) {
			//拼接查询条件
			sqlWhere += " AND TA.WH_ID IN ( ";
			//调用方法获取对应的
			map= this.setSqlWhereMap(sqlWhere,whCode,"whCode");
				//将带）括号的sql获取到
			sqlWhere=map.get("sqlWhere").toString();
			
			//存放集合
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		
		if (StrKit.isNotBlank(itemAttr)) {
			sqlWhere += " AND TB.ITEM_ATTR IN ( ";
			map= this.setSqlWhereMap(sqlWhere,itemAttr,"itemAttr");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(itemCode)) {
			sqlWhere += "  AND TA.ITEM_CODE_ID IN ( ";
			map= this.setSqlWhereMap(sqlWhere,itemCode,"itemCode");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		
		if (StrKit.isNotBlank(itemGenre)) {
			sqlWhere += " AND TB.ITEM_GENRE IN ( ";
			map= this.setSqlWhereMap(sqlWhere,itemGenre,"itemGenre");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(itemType)) {
			sqlWhere += "AND TB.ITEM_TYPE IN ( ";
			map= this.setSqlWhereMap(sqlWhere,itemType,"itemType");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		//大于时间范围
		if (StrKit.isNotBlank(instockTime)) {
			sqlWhere += "AND TA.INSTOCK_TIME >= TO_DATE( :gtInstockTime ,'yyyy-MM-dd' ) ";		
			String gtInstockTime = StrKit.toString(instockTime[0].trim());
			setMap.put("gtInstockTime", gtInstockTime);
		}
		//小于时间范围
		if (StrKit.isNotBlank(instockTime)) {
			sqlWhere += "AND TA.INSTOCK_TIME <= TO_DATE(:ltInstockTime ,'yyyy-MM-dd' ) ";		
			String ltInstockTime = StrKit.toString(instockTime[1].trim()); 
			setMap.put("ltInstockTime", ltInstockTime);
		}
		
		if (StrKit.isNotBlank(dataAuth)) {
			sqlWhere += "AND TA.DATA_AUTH IN ( ";
			map= this.setSqlWhereMap(sqlWhere,dataAuth,"dataAuth");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		
		
		//查询sql
		String querySql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			 querySql= "SELECT T1.*, T2.VALUE MONTH_VALUE\r\n" + 
					"                             FROM  (select ((DATE_PART('year', now()::date) - DATE_PART('year',TA.INSTOCK_TIME::date)) * 12 +(DATE_PART('month', now()::date) - DATE_PART('month', TA.INSTOCK_TIME::date))) AS MONTH_COUNT,\r\n" + 
					"                                          ROUND(SUM(ITEM_QTY),2) AS ITEM_QTY\r\n" + 
					"                                     FROM T_WMS_STOCK_INFO TA \r\n" + 
					"                                     JOIN T_CO_ITEM_EXTEND TB \r\n" + 
					"                                       ON TA.ITEM_CODE_ID = TB.ITEM_ID \r\n" + 
					"                                      AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" + 
					"                                    WHERE TA.DATA_AUTH = TB.DATA_AUTH   \r\n" + sqlWhere+
					"                                    GROUP BY ((DATE_PART('year', now()::date) - DATE_PART('year',TA.INSTOCK_TIME::date)) * 12 +(DATE_PART('month', now()::date) - DATE_PART('month', TA.INSTOCK_TIME::date))) "+
					"                                    ORDER BY MONTH_COUNT DESC) T1 \r\n" + 
					"                             LEFT JOIN SY_DICT_VAL T2 \r\n" + 
					"                               ON T2.DICT_CODE = 'DULL_CYCLE' \r\n" + 
					"                              AND T2.CODE =cast(T1.MONTH_COUNT as varchar)";
			
			
			Map<String, Object> maps = new HashMap<String, Object>();
			maps.put("sql", querySql);
			maps.put("whereMap", setMap);
			
			return maps;
		}else {
			 querySql= "SELECT T1.*, T2.VALUE MONTH_VALUE\r\n" + 
					"                             FROM (SELECT FLOOR((sysdate - TA.INSTOCK_TIME) / 30)+1 AS MONTH_COUNT,\r\n" + 
					"                                          ROUND(SUM(ITEM_QTY),2) AS ITEM_QTY\r\n" + 
					"                                     FROM T_WMS_STOCK_INFO TA \r\n" + 
					"                                     JOIN T_CO_ITEM_EXTEND TB \r\n" + 
					"                                       ON TA.ITEM_CODE_ID = TB.ITEM_ID \r\n" + 
					"                                      AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" + 
					"                                    WHERE INSTOCK_TIME < sysdate \r\n" + 
					"                                      AND TA.DATA_AUTH = TB.DATA_AUTH   \r\n" + sqlWhere+
					"                                    GROUP BY FLOOR((sysdate - TA.INSTOCK_TIME) / 30) \r\n" + 
					"                                    ORDER BY MONTH_COUNT DESC) T1 \r\n" + 
					"                             LEFT JOIN SY_DICT_VAL T2 \r\n" + 
					"                               ON T2.DICT_CODE = 'DULL_CYCLE' \r\n" + 
					"                              AND T2.CODE = T1.MONTH_COUNT ORDER BY T1.MONTH_COUNT";
			
			
			Map<String, Object> maps = new HashMap<String, Object>();
			maps.put("sql", querySql);
			maps.put("whereMap", setMap);
			return maps;
		}
		
		
	}
	
	
	
	/**
	 * 获取库存总数总数
	 * @return
	 */
	public String totalStockAgeInfo(String whCode,String  itemAttr,String itemCode,
			String itemGenre,String itemType,String[]  instockTime,String dataAuth ) {
		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			 sql= "SELECT  SUM( ITEM_QTY )   AS  QTY\r\n" + 
					"			FROM\r\n" + 
					"				T_WMS_STOCK_INFO TA LEFT JOIN T_CO_ITEM_EXTEND TB ON TA.ITEM_CODE_ID = TB.ITEM_ID  \r\n" + 
					"				AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" + 
					"			WHERE\r\n" + 
					"				date_part('second', now() - TA.INSTOCK_TIME) > 0   \r\n" + 
					"				AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" ;
		}else {
			 sql= "SELECT  SUM( ITEM_QTY )   AS  QTY\r\n" + 
					"			FROM\r\n" + 
					"				T_WMS_STOCK_INFO TA LEFT JOIN T_CO_ITEM_EXTEND TB ON TA.ITEM_CODE_ID = TB.ITEM_ID  \r\n" + 
					"				AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" + 
					"			WHERE\r\n" + 
					"				sysdate - TA.INSTOCK_TIME > 0 \r\n" + 
					"				AND TA.DATA_AUTH = TB.DATA_AUTH \r\n" ;
		}

		Map<String,Object> queryMap = new HashMap<>();
		
		Map<String,Object> map= new HashMap<String,Object>();
		
		//大于时间范围
		if (StrKit.isNotBlank(instockTime)) {
			sql += "AND TA.INSTOCK_TIME >= TO_DATE( :gtInstockTime ,'yyyy-MM-dd' ) ";		
			String gtInstockTime = StrKit.toString(instockTime[0].trim());
			queryMap.put("gtInstockTime", gtInstockTime);
		}
		//小于时间范围
		if (StrKit.isNotBlank(instockTime)) {
			sql += "AND TA.INSTOCK_TIME <= TO_DATE(:ltInstockTime ,'yyyy-MM-dd' ) ";		
			String ltInstockTime = StrKit.toString(instockTime[1].trim()); 
			queryMap.put("ltInstockTime", ltInstockTime);
		}
		
		if(StrKit.isNotBlank(dataAuth)) {
			sql+= " AND TA.DATA_AUTH= :dataAuth ";
			queryMap.put("dataAuth", dataAuth);
		}
		
		//判断查询条件是否为空
		if (StrKit.isNotBlank(whCode)) {
			//拼接查询条件
			sql += " AND TA.WH_ID IN ( ";
			//调用方法获取对应的
			map= this.setSqlWhereMap(sql,whCode,"whCode");
				//将带）括号的sql获取到
			sql=map.get("sqlWhere").toString();
			
			//存放集合
			queryMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		
		if (StrKit.isNotBlank(itemAttr)) {
			sql += " AND TB.ITEM_ATTR IN ( ";
			map= this.setSqlWhereMap(sql,itemAttr,"itemAttr");
			sql=map.get("sqlWhere").toString();
			queryMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(itemCode)) {
			sql += "  AND TA.ITEM_CODE_ID IN ( ";
			map= this.setSqlWhereMap(sql,itemCode,"itemCode");
			sql=map.get("sqlWhere").toString();
			queryMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		
		if (StrKit.isNotBlank(itemGenre)) {
			sql += " AND TB.ITEM_GENRE IN ( ";
			map= this.setSqlWhereMap(sql,itemGenre,"itemGenre");
			sql=map.get("sqlWhere").toString();
			queryMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(itemType)) {
			sql += "AND TB.ITEM_TYPE IN ( ";
			map= this.setSqlWhereMap(sql,itemType,"itemType");
			sql=map.get("sqlWhere").toString();
			queryMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}

		
		Map<String, Object> resultMap =ServiceFacade.getDaoSupport().queryForMap(sql,queryMap);
		String sum="";
		if ( StrKit.isBlankIfStr(resultMap.get("QTY"))) {
			
			sum = "0";
		} else {
			sum = resultMap.get("QTY").toString();
			
		}
		
		return sum;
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
//		List<Map<String, String>> list= new ArrayList<Map<String,String>>();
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
