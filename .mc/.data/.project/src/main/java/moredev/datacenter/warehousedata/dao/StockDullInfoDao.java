package moredev.datacenter.warehousedata.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.warehousedata.web.vo.StockDullInfoVo;

/**
 * @Title 库存呆滞报表
 * @Description 库存呆滞报表
 * @ClassName  StockDullInfoController
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-9 zwn 创建类 
 */
public class StockDullInfoDao {

	
	/**
	 * 
	 * @param whCode 仓库
	 * @param itemAttr 生产类别
	 * @param itemGenre  物料分组
	 * @param itemType  存货类型
	 * @param abcType   ABC类
	 * @return
	 */
	public List<StockDullInfoVo> queryInfo(String whCode,String  itemAttr,
			String itemGenre,String itemType,String  abcType,String dataAuth) {
		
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
			sqlWhere += " AND TA.ITEM_ATTR IN ( ";
			map= this.setSqlWhereMap(sqlWhere,itemAttr,"itemAttr");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
	
		
		if (StrKit.isNotBlank(itemGenre)) {
			sqlWhere += " AND TA.ITEM_GENRE IN ( ";
			map= this.setSqlWhereMap(sqlWhere,itemGenre,"itemGenre");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		if (StrKit.isNotBlank(itemType)) {
			sqlWhere += "AND TA.ITEM_TYPE IN ( ";
			map= this.setSqlWhereMap(sqlWhere,itemType,"itemType");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		
		if (StrKit.isNotBlank(abcType)) {
			sqlWhere += "AND TA.ABC_TYPE IN ( ";
			map= this.setSqlWhereMap(sqlWhere,abcType,"abcType");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		
		if(StrKit.isNotBlank(dataAuth)) {
			sqlWhere += "AND TA.DATA_AUTH IN ( ";
			map= this.setSqlWhereMap(sqlWhere,dataAuth,"dataAuth");
			sqlWhere=map.get("sqlWhere").toString();
			setMap.putAll((Map<String, Object>) map.get("sqlMap"));
		}
		
		String sql = "SELECT TA.*,\r\n" + 
				"'ITEM_GENRE' ITEM_GENRE,\r\n" + 
				"'ITEM_MODEL' ITEM_MODEL,\r\n" + 
				"'ITEM_NAME' ITEM_NAME,\r\n" + 
				"'ITEM_SPEC' ITEM_SPEC,\r\n" + 
				"'ITEM_TYPE' ITEM_TYPE,\r\n" + 
				"'ITEM_ATTR'  ITEM_ATTR,\r\n" + 
				"'ABC_TYPE' ABC_TYPE ,\r\n" + 
				"TB.NAME\r\n" + 
				" FROM T_WMS_STOCK_INFO TA LEFT  JOIN SY_DEPT TB ON TA.DEPT_ID = TB.ID WHERE 1=1"+sqlWhere;
		 List<StockDullInfoVo> queryForBeanList = ServiceFacade.getDaoSupport().queryForBeanList(sql,setMap,StockDullInfoVo.class);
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
