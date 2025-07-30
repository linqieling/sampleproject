package moredev.baseinfo.configurationcenter.warehouse.storagetactics.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;







public class BussStorageTactics {
	public static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
   
	public static Map<String, Object> verifyParentType(String areaSn,String subType,String dataAuth,
			String[] conVal, String[] itemLot) {
		
			//subType，parentType： 1.物料分组 2.物料 3.供应商 4.客户 5.产品机型
		/*
		 * 若库位不为空的情况下 storehouse 库位 维护子级的冲突管控
		 * 1.
		 */
		Map<String, Object> parentMap = new HashMap<String, Object>();//返回校验数据
		parentMap.put("isFlag", true);
		List<Map<String,Object>> typeList = BussStorageTactics.verifyParentType(dataAuth, areaSn);//获取父级数据
		if(null!=typeList && typeList.size()>0) {
		  String parentType=typeList.get(0).get("CONTROL_TYPE").toString();//父级的策略类型
		  //若父级设定为供应商，子级只能按照物料/产品料号或物料分组设置
		  if(parentType.equals("3") && (!subType.equals("1") || !subType.equals("2"))) {
			  parentMap.put("isFlag", false);
			  parentMap.put("msg", "父级设定为供应商，子级只能按照物料/产品料号或物料分组设置");
		  }//若父级设定的客户，子级只能按照物料/产品料号或产品机型设置
		  else if(parentType.equals("4") && (!subType.equals("5") || !subType.equals("2"))) {
			  parentMap.put("isFlag", false);
			  parentMap.put("msg", "父级设定为客户，子级只能按照物料/产品料号或产品机型设置");
		  }//若父级设定为物料分组或产品机型时，
		  else if(parentType.equals("1") || parentType.equals("5")){
			  //子级是否按照物料/产品料号设置
			  if(!subType.equals("2")) {
				  parentMap.put("isFlag", false);
				  parentMap.put("msg", "父级设定为物料分组或产品机型时，子级只能按照物料/产品料号设置，且设置父级设置的范围内的料号");
			  }else {
				  //子级只能按照物料/产品料号设置，且设置父级设置的范围内的料号
				  List<Map<String,Object>> valList = BussStorageTactics.verifyParentVal(dataAuth, areaSn);
				  parentMap=verifyParentVal(parentType, valList, conVal, itemLot,dataAuth);
			  }
		  }//若父级设定为物料/产品料号时，子级只能设置父级设置的范围内的料号；若父级设置了批次，子级设置的批次必须和父级一样，或不设置
		  else {
			  if(!subType.equals("2")) {
				  parentMap.put("isFlag", false);
				  parentMap.put("msg", "父级设定为物料/产品料号时，子级只能设置父级设置的范围内的料号");
			  }else {
				  //子级只能设置父级设置的范围内的料号；若父级设置了批次，子级设置的批次必须和父级一样，或不设置
				  List<Map<String,Object>> valList = BussStorageTactics.verifyParentVal(dataAuth, areaSn);
				  parentMap=verifyParentVal(parentType, valList, conVal, itemLot,dataAuth);
			  }
		  }
		}
		
		
		return parentMap;
	}
	/**
	 * @Description: 获取父级类型----判端子级是否在父级下
	 * @Param: areaSn 存储位置
	 * @Param: dataAuth 组织机构
	 * @Return: List 策略类型
	 * @Author: wzy
	 * @ChangeLog: 2020-3-27 wzy 创建方法
	 * @ChangeLog: 2021-6-25 twq 增加Oracle与pg的SQL判断
	 * 				2021年8月13日 sr  修改pg的sql语句 条件写反的问题
	 */
	public static List<Map<String,Object>> verifyParentType(String dataAuth, String areaSn) {
		List<Map<String,Object>> typeList = null;
		/*String sql = " SELECT CONTROL_TYPE FROM T_WMS_STORAGE_TACTICS" + " WHERE AREA_SN IN ( "
				+ "    SELECT SUPERIOR_SN FROM T_WMS_AREA WHERE  AREA_SN=? "
				+ " AND DATA_AUTH=? ) AND DATA_AUTH=? AND IS_VALID='Y' ";
		*/
		String sql = "";
		if(EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = "SELECT CONTROL_TYPE FROM T_WMS_STORAGE_TACTICS WHERE AREA_SN IN ( WITH RECURSIVE A AS (  " + 
					"SELECT X.AREA_SN, X.SUPERIOR_SN FROM T_WMS_AREA X WHERE X.AREA_SN = ? AND X.DATA_AUTH = ? UNION ALL SELECT Y.AREA_SN, Y.SUPERIOR_SN   " + 
					"FROM T_WMS_AREA Y JOIN A ON A.SUPERIOR_SN = Y.AREA_SN ) SELECT AREA_SN FROM  " + 
					"	A ) AND DATA_AUTH = ? AND AREA_SN <> ? AND IS_VALID = 'Y'";
		} else {
			 sql = " SELECT CONTROL_TYPE FROM T_WMS_STORAGE_TACTICS" + " WHERE AREA_SN IN ( "
					+ "    SELECT T.AREA_SN  FROM  T_WMS_AREA T START WITH T.AREA_SN =? AND T.DATA_AUTH =?  "
					+ " CONNECT BY AREA_SN= PRIOR T.SUPERIOR_SN ) AND DATA_AUTH=? AND AREA_SN<>? AND IS_VALID='Y' ";
		
			
			}
		
		daoSupport.queryForMapList(sql, new Object[] { areaSn , dataAuth, dataAuth,areaSn });
		
		return typeList;
	}
	public static List<Map<String,Object>> verifyParentVal(String dataAuth, String areaSn) {
		List<Map<String,Object>> valList = null;
		String sql ="";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) { 
			sql="SELECT  " + 
					"	CONTROL_VALUE,  " + 
					"	ITEM_LOT   " + 
					"FROM  " + 
					"	T_WMS_STORAGE_TACTICS_DETAIL   " + 
					"WHERE  " + 
					"	TACITICS_ID IN (  " + 
					"SELECT ID   " + 
					"FROM  " + 
					"	T_WMS_STORAGE_TACTICS   " + 
					"WHERE  " + 
					"	AREA_SN IN (  " + 
					"	  " + 
					"WITH RECURSIVE T ( AREA_SN, SUPERIOR_SN ) AS (  " + 
					"SELECT  " + 
					"	X.AREA_SN,  " + 
					"	X.SUPERIOR_SN   " + 
					"FROM  " + 
					"	T_WMS_AREA X   " + 
					"WHERE  " + 
					"	X.AREA_SN = ?   " + 
					"	AND X.DATA_AUTH = ? UNION ALL  " + 
					"SELECT  " + 
					"	Y.AREA_SN,  " + 
					"	Y.SUPERIOR_SN   " + 
					"FROM  " + 
					"	T_WMS_AREA Y  " + 
					"	JOIN T ON T.SUPERIOR_SN =Y.AREA_SN  " + 
					"	) SELECT  " + 
					"	AREA_SN   " + 
					"FROM  " + 
					"	T  " + 
					"	)   " + 
					"	AND DATA_AUTH =?  " + 
					"	AND IS_VALID = 'Y'   " + 
					"	)   " + 
					"	AND DATA_AUTH =? ";
		}else {
			sql =  "SELECT CONTROL_VALUE,ITEM_LOT FROM T_WMS_STORAGE_TACTICS_DETAIL WHERE TACITICS_ID IN( "
				+ " SELECT ID FROM T_WMS_STORAGE_TACTICS " + " WHERE AREA_SN IN ( "
				+ "    SELECT T.AREA_SN  FROM  T_WMS_AREA T START WITH T.AREA_SN =? AND T.DATA_AUTH =? "
				+ " CONNECT BY AREA_SN= PRIOR T.SUPERIOR_SN  ) AND DATA_AUTH=? AND IS_VALID='Y' ) AND DATA_AUTH=?";
		}
		valList = daoSupport.queryForMapList(sql, new Object[] { areaSn , dataAuth, dataAuth ,dataAuth});
		return valList;
	}
	
	//校验子级明细是否在父级明细的区间中
			public static Map<String, Object> verifyParentVal(String parentType, List<Map<String,Object>> valList,
					String[] conVal, String[] itemLot,String dataAuth){
				Map<String, Object> parentMap = new HashMap<String, Object>();//返回校验数据
				parentMap.put("isFlag", true);
				
				//若父级设定为物料分组或产品机型时，
				if(parentType.equals("1") || parentType.equals("5")) {
					   //判断子级明细是否存在与父级明细中
					int count=0;
					for (int j = 0; j < conVal.length; j++) {
						count=0;
						Map<String, Object> map = getItemInfo(conVal[j], dataAuth);
						for (int i = 0; i < valList.size(); i++) {
								if (parentType.equals("1")) {
									if(!valList.get(i).get("CONTROL_VALUE").toString().equals(map.get("ITEM_GENRE"))) {
										count++;
									}
								}else {
									if(!valList.get(i).get("CONTROL_VALUE").toString().equals(map.get("ITEM_MODEL"))) {
										count++;
									}
								}
								
							}
							if (count==valList.size() && valList.size()>0) {
								parentMap.put("isFlag", false);
								parentMap.put("msg", "子级料号不在父级设置的料号的范围内");
								break;
							}
						}
					
				}//若父级设定为物料/产品料号时
				else {
				/*	//当父级的明细少于子级明细，证明 子级料号不存在与父级明细中
					if(valList.size()<conVal.length) {
						parentMap.put("isFlag", false);
						parentMap.put("msg", "子级料号不在父级设置的料号的范围内");
						return parentMap;
					}*/
					int count=0;
					//判断子级明细是否存在与父级明细中
					for (int j = 0; j < conVal.length; j++) {
						count=0;
					for (int i = 0; i < valList.size(); i++) {
							if(!valList.get(i).get("CONTROL_VALUE").toString().equals(conVal[j])) {
								count++;
							}else {
									if(StrKit.isNotBlank(itemLot[j])
										&& StrKit.isNotBlank(valList.get(i).get("ITEM_LOT")) 
										&& !valList.get(i).get("ITEM_LOT").toString().equals(itemLot[j])	) {
										count++;
									}
								}
						}
						if(count==valList.size() && count>0 ) {
							parentMap.put("isFlag", false);
							parentMap.put("msg", "子级料号不在父级设置的料号的范围内");
							break;
						}
					}
				}
				return parentMap;
			}


public static Map<String,Object> getItemInfo(String itemCode, String dataAuth) {
	DaoSupport daoSupport2 = ServiceFacade.getDaoSupport();

	String sql = " SELECT ITEM_MODEL,ITEM_GENRE FROM  T_CO_ITEM WHERE ITEM_CODE=? and data_auth=? ";

	Map<String,Object> map = daoSupport2.queryForMap(sql, new Object[] { itemCode, dataAuth });

	return map;
}

/**
 * @Description: 通过父级获取子级，并校验子级是否在父级区间中
 * @Param: areaSn 存储位置
 * @Param: dataAuth 组织机构
 * @Param: subType 子级的策略类型
 * @Param: conVal 子级的管控值
 * @Param: itemLot 子级的物料批次
 * @Return: List 策略类型
 * @Author: wzy
 * @ChangeLog: 2020-3-27 wzy 创建方法
 */
public static Map<String, Object> verifysubType(String areaSn,String areaType,String parentType ,String dataAuth,
		String[] conVal, String[] itemLot) {
		//subType，parentType： 1.物料分组 2.物料 3.供应商 4.客户 5.产品机型
	Map<String, Object> parentMap = new HashMap<String, Object>();//返回校验数据
	Map<String, Object> whereMap = new HashMap<String, Object>();//sql条件值
	//供应商  客户 查询条件
	String supWhere=" AND T1.CONTROL_TYPE<>:TYPE1 "
					+ " AND T1.CONTROL_TYPE<>:TYPE2 ";
	
	//物料。物料分组，机型
	String genreWhere1=" AND T1.CONTROL_TYPE<>:TYPE1 ";
	//物料分组，机型 查询条件
	String genreLeft2="  LEFT JOIN  T_CO_ITEM T4  "
			  + " ON T4.ITEM_CODE = T.CONTROL_VALUE "
				+ " AND T4.DATA_AUTH=T.DATA_AUTH " + " LEFT JOIN T_CO_ITEM_EXTEND T9 " + " ON T4.ID = T9.ITEM_ID ";
	String genreWhere2=" AND T1.CONTROL_TYPE=:TYPE1 ";
	
	String itemWhere =" AND T1.CONTROL_TYPE=:TYPE1  ";
	
	parentMap.put("isFlag", true);
	List subErrList = new ArrayList();
	List sqlList = new ArrayList();
	//若父级要设定为供应商，判断子级是否按照物料/产品料号或物料分组设置
	if(parentType.equals("3")) {
		whereMap.put("TYPE1", "1");
		whereMap.put("TYPE2", "2");
		//判断子级是否按照物料/产品料号或物料分组设置
		subErrList= BussStorageTactics.verifySubErrList(dataAuth, "WST_CONTRAL_TYPE", areaSn,areaType,null,supWhere, whereMap);
	}//若父级要设定为客户，判断子级是否按照物料/产品料号或产品机型设置
	else if(parentType.equals("4")) {
		whereMap.put("TYPE1", "5");
		whereMap.put("TYPE2", "2");
		//判断子级是否按照物料/产品料号或产品机型设置
		subErrList= BussStorageTactics.verifySubErrList(dataAuth, "WST_CONTRAL_TYPE", areaSn,areaType,null,supWhere, whereMap);
		
		
	}//若父级设定为物料分组或产品机型时
	else if(parentType.equals("1") || parentType.equals("5")) {
		whereMap.put("TYPE1", "2");
		//父级设定为物料分组或产品机型时，子级只能选择物料 list.size>0,表示子级不止是物料
		subErrList= BussStorageTactics.verifySubErrList(dataAuth, "WST_CONTRAL_TYPE", areaSn,areaType,null,genreWhere1, whereMap);
		whereMap.clear();
		whereMap.put("TYPE1", "2");
		for (int i = 0; i < conVal.length; i++) {
				genreWhere2 += " AND T9.ITEM_GENRE<>:GENRE" + i;
			whereMap.put("GENRE"+i, conVal[i]);
		}
		
	  	List list= BussStorageTactics.verifySubErrList(dataAuth, "WST_CONTRAL_TYPE", areaSn,areaType,genreLeft2,genreWhere2, whereMap);
	  	
	  	if(null!=list && list.size()>0) {
	  		subErrList.addAll(list);
	  	}
	  	
	  	
	}//若父级要设定为物料/产品料号时，判断子级是否是设定为物料/产品料号且在父级的范围内
	else {
		whereMap.put("TYPE1", "2");
		//父级设定为物料时，子级只能选择物料 list.size>0,表示子级不止是物料
		subErrList= BussStorageTactics.verifySubErrList(dataAuth, "WST_CONTRAL_TYPE", areaSn,areaType,null,genreWhere1, whereMap);
		
		for (int i = 0; i < conVal.length; i++) {
			
				itemWhere+= " AND ( T. CONTROL_VALUE<>:conVal"+i
						+" AND T.ITEM_LOT<>:itemLot"+i
						+" OR T. CONTROL_VALUE<>:conVal"+i 
						+" AND T.ITEM_LOT IS NULL )";
			
			whereMap.put("conVal"+i, conVal[i]);
			whereMap.put("itemLot"+i, conVal[i]);
		}
		List list= BussStorageTactics.verifySubErrList(dataAuth, "WST_CONTRAL_TYPE", areaSn,areaType,null,itemWhere, whereMap);
		if(null!=list && list.size()>0) {
	  		subErrList.addAll(list);
	  	}
	}
	  
	if(null!=subErrList && subErrList.size()>0) {
		parentMap.put("isFlag", false);
		parentMap.put("list", subErrList);
	}
	
	
	return parentMap;
}
/**
 * @Description: 获取父级类型----判端子级是否在父级下
 * @Param: areaSn 存储位置
 * @Param: dataAuth 组织机构
 * @Return: List 策略类型
 * @Author: wzy
 * @ChangeLog: 2020-3-27 wzy 创建方法
 * @ChangeLog: 2021-6-25 twq 修改sql拼接WHERE 1=1
 * 				sr 2021年8月13日  将固定参数改为可变参数
 * 				wzy 2021年8月30日 调整方法 verifySubErrList
 */
public static List<Map<String,Object>> verifySubErrList(String dataAuth,String dictType,
		String areaSn,String areaType,String leftSql,String sqlWhere,Map<String, Object> whereMap) {
	DaoSupport daoSupport2 = ServiceFacade.getDaoSupport();
	//"WST_CONTRAL_TYPE"
	Map map = new HashMap();
	List<Map<String,Object>> typeList = null;
	String sql=" SELECT T.ID,T1.ID AS SUPID ,T3.VALUE,T1.CONTROL_TYPE,T1.AREA_SN,T2.AREA_NAME,T.CONTROL_VALUE,T.ITEM_LOT "
			+ " FROM T_WMS_STORAGE_TACTICS_DETAIL T   "
	  		+ " LEFT JOIN T_WMS_STORAGE_TACTICS T1 "
	  		+ " ON T1.ID = T.TACITICS_ID  "
	  		+ " LEFT JOIN T_WMS_AREA T2 "
	  		+ " ON T1.AREA_SN = T2.AREA_SN AND T2.DATA_AUTH=T1.DATA_AUTH "
	  		+ " LEFT JOIN SY_DICT_VAL T3 "
	  		+ " ON T3.CODE = T1.CONTROL_TYPE  ";
	String sqlWhe= "";
	
	if (EnumDbType.PG_DB_TYPE.getDbType().equals(daoSupport2.getDbType().getName())) {
		sqlWhe = "WHERE T1.AREA_SN IN("+"WITH RECURSIVE T6(AREA_SN,SUPERIOR_SN,AREA_TYPE) AS (  " + 
  				"	SELECT  " + 
  				"		X.AREA_SN,X.SUPERIOR_SN,X.AREA_TYPE  " + 
  				"	FROM  " + 
  				"		T_WMS_AREA X   " + 
  				"	WHERE  " + 
  				"		X.AREA_SN = :AREASN   " + 
  				"		AND X.DATA_AUTH = :DATAAUTH  " + 
  				"	UNION ALL  " + 
  				"	SELECT  " + 
  				"		Y.AREA_SN,Y.SUPERIOR_SN,Y.AREA_TYPE  " + 
  				"	FROM  " + 
  				"		T_WMS_AREA Y  " + 
  				"		JOIN T6 ON T6.SUPERIOR_SN = Y.AREA_SN   " + 
  				"	)SELECT AREA_SN FROM T6 WHERE 1=1";
		if(StrKit.isNotBlank(areaType)) {
  			sqlWhe+=" AND T6.AREA_TYPE =:areaType ";
			map.put("areaType", areaType);  	
		}  		
		
	}else {
		sqlWhe= " WHERE T1.AREA_SN IN( "
		  		+ " SELECT T.AREA_SN  FROM  "
		  		+ " T_WMS_AREA T START WITH T.AREA_SN =:AREASN AND T.DATA_AUTH =:DATAAUTH ";
		sqlWhe+= " CONNECT BY SUPERIOR_SN= PRIOR T.AREA_SN ";
		if(StrKit.isNotBlank(areaType)) {
  			sqlWhe+=" AND T.AREA_TYPE =:areaType ";
			map.put("areaType", areaType);  	
		}  	
		
	}		
	
		sqlWhe+= " ) AND T1.DATA_AUTH=:DATAAUTH AND T3.DICT_CODE=:dictType "
	  		+ " AND T1.AREA_SN<>:AREASN AND T1.IS_VALID='Y' ";
		if(StrKit.isNotBlank(leftSql)) {
		sql+=leftSql;
	}
		sql+=sqlWhe;
	if(StrKit.isNotBlank(sqlWhere)) {
		sql+=sqlWhere;
		map.putAll(whereMap);
	}
	
	map.put("AREASN", areaSn);
	map.put("DATAAUTH", dataAuth);
	map.put("dictType", dictType);
	
	typeList= daoSupport2.queryForMapList(sql, map);
	return typeList;
}


}

