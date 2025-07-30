package com.more.mes.base.datacenter.topofdullperiod.dao;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.datacenter.topofdullperiod.controller.vo.TopOfDullnfoVo;
import com.more.mes.util.db.EnumDbType;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Title 查询库存呆滞报表信息
 * @Description 查询库存呆滞报表信息
 * @ClassName TopOfDullInfoService
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-8 zwn 创建类 
 */
public class TopOfDullInfoDao {
 
	private static Logger logging = LoggerFactory.getLogger(This.class);
	/**查询呆滞top情况
	 * @param whCode  仓库
	 * @param itemArr  生产分类
	 * @param itemGenre  物料分组
	 * @param itemType  存货类别
	 * @param abcType  ABC类 
	 * @return
	 */
	public List<TopOfDullnfoVo> queryTopDull(String whCode, String itemAttr, String itemGenre, String itemType,
			String abcType, String dataAuth,String instockTime ,Map<String, Object>requestMap) {
		
		
		//查询条件键值对集合
		Map<String,Object> whereParaMap = new HashMap<String,Object>();
		//查询语句
		String sqlWhere="";
		//存放条件键 ，值的数组
		Map<String,Object> setMap= new HashMap<String,Object>();
		
		Map<String,Object> map= new HashMap<String,Object>();

		
	//拼接查询条件
		
		//判断查询条件是否为空
		if (StrKit.isNotBlank(dataAuth)) {
			//拼接查询条件
			sqlWhere += " AND TA.DATA_AUTH IN ( ";
			//调用方法获取对应的
			map= this.setSqlWhereMap(sqlWhere,dataAuth,"dataAuth");
				//将带）括号的sql获取到
			sqlWhere=map.get("sqlWhere").toString();
			
			//存放集合
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		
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
		
		if (StrKit.isNotBlank(abcType)) {
			sqlWhere += "AND TB.ABC_TYPE IN ( ";
			map= this.setSqlWhereMap(sqlWhere,abcType,"abcType");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(instockTime)) {
			  List<String> instockTimeList = Arrays.asList(instockTime.split(","));
			  sqlWhere+=" AND TA.INSTOCK_TIME BETWEEN TO_DATE(:instockTime01, 'YYYY-MM-DD') AND TO_DATE(:instockTime02, 'YYYY-MM-DD') ";
			  setMap.put("instockTime01", instockTimeList.get(0));
			  setMap.put("instockTime02", instockTimeList.get(1));
		}
		
		String querySql = "";
		logging.info("EnumDbType.PG_DB_TYPE.getDbType()===" + EnumDbType.PG_DB_TYPE.getDbType());
		logging.info("ServiceFacade.getDaoSupport().getDbType().getName()===>"
				+ ServiceFacade.getDaoSupport().getDbType().getName());
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			querySql = "WITH T1 AS\r\n" + 
					"					 (SELECT TA.DATA_AUTH, TA.ITEM_CODE_ID AS ITEM_CODE, ROUND(SUM(ITEM_QTY),2) AS ITEM_QTY\r\n" +
					"					    FROM T_WMS_STOCK_INFO TA\r\n" + 
					"					    JOIN T_CO_ITEM_EXTEND TB\r\n" + 
					"					      ON TA.ITEM_CODE_ID = TB.ITEM_ID\r\n" + 
					"					     AND TA.DATA_AUTH = TB.DATA_AUTH\r\n" + 
					"					   WHERE TB.DULL_CYCLE IS NOT NULL\r\n" + 
					"                        AND TA.instock_time+  (TB.DULL_CYCLE  || 'day'):: interval<now()"+
					"					     AND TA.DATA_AUTH =TB.DATA_AUTH \r\n" +  sqlWhere+
					"					   GROUP BY TA.ITEM_CODE_ID, TA.DATA_AUTH\r\n" + 
					"					   ORDER BY ITEM_QTY DESC OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY)\r\n" + 
					"					SELECT TC.ITEM_CODE,\r\n" + 
					"					       TC.ITEM_NAME,\r\n" + "					       TC.ITEM_SPEC,\r\n" +
					"					       T2.ITEM_GENRE,\r\n" + 
					"					       T2.ITEM_TYPE,\r\n" + 
					"					       T2.ABC_TYPE,\r\n" + 
					"					       T2.DULL_CYCLE,\r\n" + 
					"					       T5.VALUE      AS ABC_VALUE,\r\n" + 
					"					       T3.VALUE      AS GENRE_VALUE,\r\n" + 
					"					       T4.VALUE      AS ITEM_VALUE,\r\n" + 
					"					       ITEM_QTY\r\n" + 
					"					  FROM T1\r\n" + 
					"					  JOIN T_CO_ITEM_EXTEND T2\r\n" + 
					"					    ON T1.ITEM_CODE = T2.ITEM_ID\r\n" + 
					"					   AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"					  LEFT JOIN SY_DICT_VAL T3\r\n" + 
					"					    ON T3.DICT_CODE = 'ITEM_GENRE'\r\n" + 
					"					   AND T3.CODE = T2.ITEM_GENRE\r\n" + 
					"					  LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"					    ON T4.DICT_CODE = 'ITEM_TYPE'\r\n" + 
					"					   AND T4.CODE = T2.ITEM_TYPE\r\n" + 

					"					  LEFT JOIN SY_DICT_VAL T5\r\n" + 
					"					    ON T5.DICT_CODE = 'ABC_TYPE'\r\n" + 
					"					   AND T5.CODE = T2.ABC_TYPE" +
					"					  LEFT JOIN T_CO_ITEM TC\r\n" + 
					"					    ON T2.ITEM_ID = TC.ID\r\n";
		} else{
			//查询sql
			querySql = "WITH T1 AS\r\n" + 
					"					 (SELECT TA.DATA_AUTH, TA.ITEM_CODE_ID AS ITEM_CODE, ROUND(SUM(ITEM_QTY),2) AS ITEM_QTY\r\n" +
					"					    FROM T_WMS_STOCK_INFO TA\r\n" + 
					"					    JOIN T_CO_ITEM_EXTEND TB\r\n" + 
					"					      ON TA.ITEM_CODE_ID = TB.ITEM_ID\r\n" + 
					"					     AND TA.DATA_AUTH = TB.DATA_AUTH\r\n" + 
					"					   WHERE TB.DULL_CYCLE IS NOT NULL\r\n" + 
					"					     AND TO_DATE(TO_CHAR(SYSDATE, 'yyyy-MM-dd'), 'yyyy-MM-dd') -\r\n" + 
					"					         (TO_DATE(TO_CHAR(TA.INSTOCK_TIME, 'yyyy-MM-dd'), 'yyyy-MM-dd') +\r\n" + 
					"					         TB.DULL_CYCLE) > 0\r\n" + 
					"					     AND TA.DATA_AUTH =TB.DATA_AUTH \r\n" +  sqlWhere+
					"					   GROUP BY TA.ITEM_CODE_ID, TA.DATA_AUTH\r\n" + 
					"					   ORDER BY ITEM_QTY DESC OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY)\r\n" + 
					"					SELECT TC.ITEM_CODE,\r\n" + 
					"					       TC.ITEM_NAME,\r\n" + "					       TC.ITEM_SPEC,\r\n"
					+ 
					"					       T2.ITEM_GENRE,\r\n" + 
					"					       T2.ITEM_TYPE,\r\n" + 
					"					       T2.ABC_TYPE,\r\n" + 
					"					       T2.DULL_CYCLE,\r\n" + 
					"					       T5.VALUE      AS ABC_VALUE,\r\n" + 
					"					       T3.VALUE      AS GENRE_VALUE,\r\n" + 
					"					       T4.VALUE      AS ITEM_VALUE,\r\n" + 
					"					       ITEM_QTY\r\n" + 
					"					  FROM T1\r\n" + 
					"					  JOIN T_CO_ITEM_EXTEND T2\r\n" + 
					"					    ON T1.ITEM_CODE = T2.ITEM_ID\r\n" + 
					"					   AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"					  LEFT JOIN SY_DICT_VAL T3\r\n" + 
					"					    ON T3.DICT_CODE = 'ITEM_GENRE'\r\n" + 
					"					   AND T3.CODE = T2.ITEM_GENRE\r\n" + 
					"					  LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"					    ON T4.DICT_CODE = 'ITEM_TYPE'\r\n" + 
					"					   AND T4.CODE = T2.ITEM_TYPE\r\n" + 

					"					  LEFT JOIN SY_DICT_VAL T5\r\n" + 
					"					    ON T5.DICT_CODE = 'ABC_TYPE'\r\n" + 
					"					   AND T5.CODE = T2.ABC_TYPE" +
					"					  LEFT JOIN T_CO_ITEM TC\r\n" + 
					"					    ON T2.ITEM_ID = TC.ID\r\n";
		}

		// bug：37671，蔡仁雄，sql手动排序
		String orderBySql = (StrKit.isNotBlank(requestMap.get("itemCodeSort")) ? ",TC.ITEM_CODE " + StrKit.upperCase(requestMap.get("itemCodeSort").toString()) : "") +
				(StrKit.isNotBlank(requestMap.get("itemNameSort")) ? ",TC.ITEM_NAME " + StrKit.upperCase(requestMap.get("itemNameSort").toString()) : "") +
				(StrKit.isNotBlank(requestMap.get("itemSpecSort")) ? ",TC.ITEM_SPEC " + StrKit.upperCase(requestMap.get("itemSpecSort").toString()) : "") +
				(StrKit.isNotBlank(requestMap.get("abcTypeSort")) ? ",T2.ABC_TYPE " + StrKit.upperCase(requestMap.get("abcTypeSort").toString()) : "") +
				(StrKit.isNotBlank(requestMap.get("dullCycleSort")) ? ",T2.DULL_CYCLE " + StrKit.upperCase(requestMap.get("dullCycleSort").toString()) : "") +
				(StrKit.isNotBlank(requestMap.get("itemGenreSort")) ? ",T2.ITEM_GENRE " + StrKit.upperCase(requestMap.get("itemGenreSort").toString()) : "") +
				(StrKit.isNotBlank(requestMap.get("itemTypeSort")) ? ",T2.ITEM_TYPE " + StrKit.upperCase(requestMap.get("itemTypeSort").toString()) : "") ;
		querySql += StrKit.isNotBlank(orderBySql) ? ("ORDER BY " + StrKit.removePrefix(orderBySql, ",") + " OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY") :
				"ORDER BY ITEM_QTY DESC OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY";

		
		logging.info("querySql===>" + querySql);
		Map<String, Object> maps = new HashMap<String, Object>();
		maps.put("sql", querySql);
		maps.put("whereMap", setMap);
		
		 List<TopOfDullnfoVo> queryForBeanList = ServiceFacade.getDaoSupport().queryForBeanList(querySql, setMap,TopOfDullnfoVo.class);
		return queryForBeanList;
		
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
			if(i==0) {
				sqlWhere+=":"+where+i;
				valueArrayMap.put(where+i,parameters[i]);
			}else {
				sqlWhere+=",:"+where+i;
				valueArrayMap.put(where+i,parameters[i]);
			}
		}
		sqlWhere+=") ";
		sqlMap.put("sqlWhere", sqlWhere);
		sqlMap.put("sqlMap", valueArrayMap);
		return sqlMap;
	}
	
	
}
