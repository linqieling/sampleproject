package moredev.producemanager.productionscheduling;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;

@RestController
@RequestMapping("/webmvc/productionScheduling")
public class BaseContorller {
	private static final Logger LOGGER = LoggerFactory.getLogger(BaseContorller.class);

	DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 
	 * @Description: 新增 
	 */
	@PostMapping("/calendar")
	@ResponseBody
	public Object calendar(@RequestBody Map map) {
		String areaId = String.valueOf(map.get("areaId"));
		String dataAuth = String.valueOf(map.get("dataAuth"));
		Map<String, Object> returnMap = new HashMap<String, Object>();
		List<Map<String, Object>> list = null;
		List<Map<String, Object>> workList = null;
		String calendarId = null;
		String dbType=daoSupport.getDbType().getName();
		try {
			String  sql = "SELECT T.CALENDAR_ID FROM T_CO_CALENDAR_LINE T LEFT JOIN T_CO_AREA T1"
					+ " ON T.AREA_SN = T1.AREA_SN AND T.DATA_AUTH = T1.DATA_AUTH "
					+ " JOIN T_CO_CALENDAR T2 ON T2.ID = T.CALENDAR_ID "
					+ "WHERE T1.ID = ? AND T1.DATA_AUTH = ? ";
			list = daoSupport.queryForMapList(sql,  new Object[] { areaId,dataAuth});
			if(null == list || list.size() == 0) {
				return Result.success("查询成功!");
			}
			calendarId = String.valueOf(list.get(0).get("CALENDAR_ID"));
			
			sql = "SELECT T.* FROM T_CO_CALENDAR T WHERE T.ID = ? AND T.DATA_AUTH = ? ";
			list = daoSupport.queryForMapList(sql,  new Object[] { calendarId,dataAuth});
			returnMap.put("CALENDAR", list);
			
			if("oracle".equals(dbType)) {
				sql = "SELECT T.ID,T.WORK_BEGIN,T.CALENDAR_ID,T.WORK_CLASS,T.WORK_END,(T.WORK_TIME-T.REST_TIME) AS WORK_TOTAL_TIME \n" +
						"FROM (SELECT T.ID,T.DATA_AUTH,T.WORK_CLASS,T.CALENDAR_ID,TO_CHAR(T.WORK_BEGIN,'YYYY-MM-DD hh24:mi:ss') AS WORK_BEGIN,\n" +
						"TO_CHAR(T.WORK_END,'YYYY-MM-DD hh24:mi:ss') AS WORK_END,COALESCE((SELECT SUM(COALESCE(((T1.REST_END  - T1.REST_BEGIN) * 24 * 60),0)) FROM T_CO_CALENDAR_RESTTIME T1 WHERE T1.WORK_ID=T.ID),0) \n" +
						"AS REST_TIME,COALESCE(((T.WORK_END - T.WORK_BEGIN) * 24 * 60),0) AS WORK_TIME FROM T_CO_CALENDAR_WORKTIME T) T WHERE T.CALENDAR_ID = ? AND T.DATA_AUTH = ?";
			}else {
				sql = "SELECT T.ID,T.WORK_BEGIN,T.CALENDAR_ID,T.WORK_CLASS,T.WORK_END,(T.WORK_TIME-T.REST_TIME) AS WORK_TOTAL_TIME \n" +
						"FROM (SELECT T.ID,T.DATA_AUTH,T.WORK_CLASS,T.CALENDAR_ID,TO_CHAR(T.WORK_BEGIN,'YYYY-MM-DD hh24:mi:ss') AS WORK_BEGIN,\n" +
						"TO_CHAR(T.WORK_END,'YYYY-MM-DD hh24:mi:ss') AS WORK_END,COALESCE((SELECT SUM(COALESCE(((T1.REST_END  - T1.REST_BEGIN) * 24 * 60),'0')) FROM T_CO_CALENDAR_RESTTIME T1 WHERE T1.WORK_ID=T.ID),'0') \n" +
						"AS REST_TIME,COALESCE(((T.WORK_END - T.WORK_BEGIN) * 24 * 60),'0') AS WORK_TIME FROM T_CO_CALENDAR_WORKTIME T) T WHERE T.CALENDAR_ID = ? AND T.DATA_AUTH = ?";
			}
			workList = daoSupport.queryForMapList(sql,  new Object[] { calendarId,dataAuth});
			returnMap.put("CALENDAR_WORKTIME", workList);
		}catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("calendar:",e.getMessage());
			return Result.fail("查询失败!");
		}
		return Result.success(returnMap);
	
	}
	/**
	 * 
	 * @Description: 查询字典 
	 */
	@PostMapping("/getDict")
	@ResponseBody
	public Object getDict(@RequestBody Map map) {
		LOGGER.info("BaseContorller，getDict方法，参数对象:{}", map.toString());
		Map paramMap = new HashMap();
		List<Map<String, Object>> orderSortList = new ArrayList<Map<String,Object>>();
		String dictCode = String.valueOf(map.get("DICT_CODE"));
		paramMap.put("dictCode", dictCode);
		try {
			String  sql = "SELECT CODE,VALUE FROM SY_DICT_VAL WHERE DICT_CODE = :dictCode ";
			orderSortList = daoSupport.queryForMapList(sql,paramMap);
		}catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("查询失败!");
		}
		return Result.success("查询成功!",orderSortList);
	
	}
	/**
	 * 
	 * @Description: 获取物料信息
	 */
	@PostMapping("/getMaterialStock")
	@ResponseBody
	public Object getMaterialStock(@RequestBody Map map) {
		LOGGER.info("BaseContorller，getMaterialStock方法，参数对象:{}", map.toString());
		String dataAuth = String.valueOf(map.get("dataAuth"));
		String itemIds = String.valueOf(map.get("itemIds"));
		List<Map<String, Object>> sqlList= new ArrayList<Map<String,Object>>();
		List<Map<String, Object>> stockList= new ArrayList<Map<String,Object>>();
		Map<String, Object> returnMap = new HashMap<String, Object>();
		List<String> itemList = new ArrayList<String>();
		 String whereSql = "";
		try {
			if(StringUtils.isNotBlank(itemIds) && !"null".equals(itemIds)) {
				itemList = Arrays.asList(itemIds.split(","));
				for (String item : itemList) {
		        	whereSql = whereSql + "'" + item + "'" + ",";
		        }
				whereSql = whereSql.substring(0,whereSql.length()-1);
			}
			 String sql=" SELECT  t1.ID,COALESCE(SUM(t.ITEM_QTY),0)  AS INVENTORY FROM T_WMS_STOCK_INFO t "
					 + " join T_CO_ITEM T1 ON T1.ID = T.ITEM_CODE_ID "
			 		+ " WHERE t.DATA_AUTH= ?   ";
			 if(StringUtils.isNotBlank(whereSql)) {
				 sql += "and t1.id in ("+whereSql+ ") ";
			 }
			 sql += " group by t1.ID ";
			 //传参数要注意顺序,lastIds为list对象
			 stockList = daoSupport.queryForMapList(sql, new Object[] { dataAuth});
			 returnMap.put("stockList", stockList);
			 
			 sql = "SELECT t5.ID ,COALESCE(sum(t.STANDARD_TIME), 0) AS GROUP_DURATION\r\n" + 
			 		"	FROM T_CO_STANDARD_TIME t\r\n" + 
			 		"	  JOIN T_CO_TECHNICS_MODEL t1 ON t.MODEL_CODE_ID = t1.MODEL_CODE_ID\r\n" + 
			 		"	  JOIN T_CO_TECHNICS_ROUTE_GROUP t2 ON t2.TECH_ID = t1.TECH_ID\r\n" + 
			 		"	  JOIN T_CO_AREA t3 ON 	t3.GROUP_CODE = t2.GROUP_CODE\r\n" + 
			 		"	 AND t3.DATA_AUTH = t2.DATA_AUTH AND t3.AREA_SN = t.AREA_SN  AND t3.DATA_AUTH =t.DATA_AUTH \r\n" + 
			 		"	 JOIN T_CO_BOM T4 ON T4.ID = t.MODEL_CODE_ID\r\n" + 
			 		"	 JOIN T_CO_ITEM T5 ON T5.ID = T4.ITEM_CODE_ID\r\n  " + 
			 		" WHERE t.data_auth = ?   ";
			 if(StringUtils.isNotBlank(whereSql)) {
				 sql += "AND t5.ID in ("+whereSql+ ")";
			 }
			 sql += " group by t5.ID ";
			 sqlList = daoSupport.queryForMapList(sql,  new Object[] {dataAuth});
			 returnMap.put("groupList", sqlList);
		}catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("查询失败!");
		}
		return Result.success("查询成功!",returnMap);
	
	}
	/**
	 * 
	 * @Description: 获取物料信息
	 */
	@PostMapping("/getMaterialInfo")
	@ResponseBody
	public Object getMaterialInfo(@RequestBody Map map) {
		LOGGER.info("BaseContorller，getMaterialInfo方法，参数对象:{}", map.toString());
		String dataAuth = String.valueOf(map.get("dataAuth"));
		String itemIds = String.valueOf(map.get("itemIds"));
		List<Map<String, Object>> stockList= new ArrayList<Map<String,Object>>();
		List<Map<String, Object>> receivedList= new ArrayList<Map<String,Object>>();
		Map<String, Object> returnMap = new HashMap<String, Object>();
		List<String> itemList = new ArrayList<String>();
		 String whereSql = "";
		try {
			if(StringUtils.isNotBlank(itemIds) && !"null".equals(itemIds)) {
				itemList = Arrays.asList(itemIds.split(","));
				for (String item : itemList) {
		        	whereSql = whereSql + "'" + item + "'" + ",";
		        }
				whereSql = whereSql.substring(0,whereSql.length()-1);
			}
			//已检验 采购入库收料清点已检验未交接的 
			 String sql="    SELECT COALESCE(SUM(A.SEND_QTY),0) AS COUNT,T.ITEM_CODE_ID\r\n" + 
			 		"				  FROM T_WMS_RECEIVE_ITEM T JOIN T_WMS_RECEIVE_DOC T1 ON T.RECEIVE_DOC_ID = T1.ID \r\n" + 
			 		"					JOIN (SELECT B.CONNECT_DOC,B.SEND_QTY\r\n" + 
			 		"							  FROM T_QM_INSPECT_PARENT_INFO A\r\n" + 
			 		"							  LEFT JOIN T_QM_INSPECT_INFO B\r\n" + 
			 		"								ON A.DOC_ID = B.ID\r\n" + 
			 		"							   AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
			 		"							 WHERE    A.DATA_AUTH = ? AND B.STATUS IN ('3','4') \r\n" + 
			 		"					    ) A ON A.CONNECT_DOC = T1.DOC_NO \r\n" + 
			 		"					     WHERE  T.DATA_AUTH = ?  AND T1.DOC_TYPE = 'DJ02' \r\n" + 
			 		"					AND  T.HANDOVER_QTY = 0 AND T.RECEIVE_QTY > 0  \r\n" + 
			 		"					    and T.ITEM_CODE_ID in (" +whereSql+ 
			 		"				 ) GROUP BY T.ITEM_CODE_ID ";
			 stockList = daoSupport.queryForMapList(sql, new Object[] { dataAuth,dataAuth});
			 returnMap.put("verifiedNumList", stockList);
			 
			 //已到料 物料需要检验的情况:采购入库收料清点未检验  品质抽样检验   IQC检验 送检中，送检完成
			 //物料免检的情况： 采购入库收料清点未交接
			 sql="  SELECT SUM(T.PLAN_QTY) AS COUNT,T.ITEM_CODE_ID FROM (\r\n" + 
			 		" SELECT COALESCE(SUM(T.PLAN_QTY),0) AS PLAN_QTY,T.ITEM_CODE_ID\r\n" + 
			 		"				  FROM T_WMS_RECEIVE_ITEM T JOIN T_WMS_RECEIVE_DOC T1 ON T.RECEIVE_DOC_ID = T1.ID \r\n" + 
			 		"					\r\n" + 
			 		"					     WHERE    T.DATA_AUTH = ? AND T1.DOC_TYPE = 'DJ02' \r\n" + 
			 		"					AND   T.RECEIVE_QTY > 0 \r\n" + 
			 		"				AND NOT EXISTS (SELECT B.CONNECT_DOC\r\n" + 
			 		"							  FROM T_QM_INSPECT_PARENT_INFO A\r\n" + 
			 		"							  LEFT JOIN T_QM_INSPECT_INFO B\r\n" + 
			 		"								ON A.DOC_ID = B.ID\r\n" + 
			 		"							   AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
			 		"							 WHERE    A.DATA_AUTH = T1.DATA_AUTH AND B.CONNECT_DOC = T1.DOC_NO \r\n" + 
			 		"					    )  				\r\n" + 
			 		"				  GROUP BY T.ITEM_CODE_ID \r\n" + 
			 		"		UNION ALL \r\n" + 
			 		"		SELECT COALESCE(SUM(T.PLAN_QTY),0) AS PLAN_QTY,T.ITEM_CODE_ID\r\n" + 
			 		"				  FROM T_WMS_RECEIVE_ITEM T JOIN T_WMS_RECEIVE_DOC T1 ON T.RECEIVE_DOC_ID = T1.ID \r\n" + 
			 		"					\r\n" + 
			 		"					     WHERE   T.DATA_AUTH = ?  AND T1.DOC_TYPE = 'DJ02' \r\n" + 
			 		"					AND   T.HANDOVER_QTY = 0 \r\n" + 
			 		"				AND NOT EXISTS (SELECT A.ID\r\n" + 
			 		"						  FROM T_QM_EXEMPTION_INFO A\r\n" + 
			 		"						 WHERE A.ITEM_CODE_ID = T.ITEM_CODE_ID  )\r\n" + 
			 		"					     				\r\n" + 
			 		"				  GROUP BY T.ITEM_CODE_ID\r\n" + 
			 		"		) T "
			 		+ " where T.ITEM_CODE_ID in ("+whereSql+ 
			 		  " ) GROUP BY T.ITEM_CODE_ID ";
			 receivedList = daoSupport.queryForMapList(sql, new Object[] {dataAuth,dataAuth});
			 returnMap.put("reveivedNumList", receivedList);	
			 
		}catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("BaseContorller:getMaterialInfo",e);
			return Result.fail("查询失败!");
		}
		return Result.success("查询成功!",returnMap);
	
	}
}
