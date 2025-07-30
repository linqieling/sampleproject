
package moredev.wmsinfo.kanbanmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 发货看板
 * @author 李长斌
 * 2023-03-01
 */
public class OutStockKanban implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		String dataAuth = "";// StrKit.toString(requestMap.get("dataAuth"));
		// 看板编码
		String kbCode = StrKit.toString(requestMap.get("kbCode"));
		//看板仓库
		String whCode = "";
		//看板仓库ID
		String whId = "";
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		try {
			if (StrKit.isNotBlank(kbCode)) {
				// 看板配置
				List<Map<String, Object>> list = dataBaseUtils.getKanBanInfo(kbCode);
				if (list.size() > 0) {
					dataAuth = list.get(0).get("KB_DATA_AUTH") + "";
					whCode = list.get(0).get("AREA_SN") + "";
					whId = list.get(0).get("AREA_ID") + "";
					map.put("kanbanTitle", list.get(0).get("KANBAN_NAME") + "");// 传看板NAME
				}
			}
			
			// 当天单据的状态、占比
			List<Map<String, Object>> list1 = todayDocStatusForOut(dataAuth,whCode);
			List<Map<String, Object>> list5 = new ArrayList<Map<String, Object>>();
			if (list1 != null && list1.size() > 0) {
				for (int i = 0; i < list1.size(); i++) {
					if (StrKit.isNotBlank(list1.get(i).get("KAILI"))) {
						Map<String, Object> map2 = new HashMap<String, Object>();
						map2.put("NAME", "开立");
						map2.put("VALUE", list1.get(i).get("KAILI"));
						list5.add(map2);
					}
					if (StrKit.isNotBlank(list1.get(i).get("CAOZUOZHONG"))) {
						Map<String, Object> map2 = new HashMap<String, Object>();
						map2.put("NAME", "操作中");
						map2.put("VALUE", list1.get(i).get("CAOZUOZHONG"));
						list5.add(map2);
					}
					if (StrKit.isNotBlank(list1.get(i).get("GUANJIE"))) {
						Map<String, Object> map2 = new HashMap<String, Object>();
						map2.put("NAME", "关结");
						map2.put("VALUE", list1.get(i).get("GUANJIE"));
						list5.add(map2);
					}
				}
			}
			
			// 销售发货单信息(即采购入库单信息)
			List<Map<String, Object>> list = dataBaseUtils.docInfo(dataAuth,whCode);
			// 销售出货产品的数量
			List<Map<String, Object>> list2 = todayOutNum(dataAuth,whCode);
			List<Map<String, Object>> newList2 = list2.stream().limit(5).collect(Collectors.toList());
			// 当天单据发货耗时
			List<Map<String, Object>> list3 = todaySendDocTime(dataAuth,whCode);
			List<Map<String, Object>> newList3 = list3.stream().limit(5).collect(Collectors.toList());
		
			// 最近7天库存周转率
			List<Map<String, Object>> list4 = dataBaseUtils.inventoryRate(dataAuth,whCode);
			map.put("outStockInfo", list); // 销售发货单信息
			map.put("outStockStatus", list5);// 当天单据的状态、占比
			map.put("outStockNum", newList2);// 销售出货产品的数量
			map.put("outStockTime", newList3); // 备料耗时
			map.put("outStockRate", list4); // 库存周转率
		} catch (Exception e) {
			CommonMethod.addLog(url, ip, port, jsonString,
					new Gson().toJson(Result.fail(ResponseCode.BAD_REQUEST,
							CommonMethod.getMulLaguageString("发货看板") + CommonMethod.getMulLaguageString("异常") + ":"
									+ (e.getMessage() == null ? "" : e.getMessage()))));
			logging.error("发货看板异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("发货看板")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
		CommonMethod.addLog(url, ip, port, jsonString, new Gson().toJson(Result.success(map)));
		return Result.success(map);
	}
	
	/**
	 * 发货看板-当天单据的状态、占比
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> todayDocStatusForOut(String dataAuth,String whCode ) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "		SELECT \n" + 
					"	CASE\n" + 
					"				\n" + 
					"				WHEN COUNT( T.DOC_STATUS ) = '0' THEN\n" + 
					"			0 ELSE ( COUNT( CASE WHEN T.DOC_STATUS = '1' THEN T.DOC_STATUS END ) ) \n" + 
					"END AS KAILI,\n" + 
					"	CASE\n" + 
					"				\n" + 
					"				WHEN COUNT( T.DOC_STATUS ) = '0' THEN\n" + 
					"			0 ELSE ( COUNT( CASE WHEN T.DOC_STATUS = '2' THEN T.DOC_STATUS END ) ) \n" + 
					"END AS CAOZUOZHONG,\n" + 
					"CASE\n" + 
					"				\n" + 
					"				WHEN COUNT( T.DOC_STATUS ) = '0' THEN\n" + 
					"			0 ELSE ( COUNT( CASE WHEN T.DOC_STATUS = '3' THEN T.DOC_STATUS END ) ) \n" + 
					"END AS GUANJIE\n" + 
					"FROM\n" + 
					"	T_WMS_OUTSTOCK_DOC T\n" + 
					"	LEFT JOIN (SELECT OUTSTOCK_DOC_ID,WH_ID FROM T_WMS_OUTSTOCK_ITEM GROUP BY OUTSTOCK_DOC_ID,WH_ID) T1 ON T.ID = T1.OUTSTOCK_DOC_ID \n" + 
					"	LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T.CUST_ID \n" + 
					"	AND T.DATA_AUTH = T3.DATA_AUTH \n" + 
					"	LEFT JOIN T_WMS_AREA T4 ON T1.WH_ID=T4.ID \n" + 
					"WHERE\n" + 
					"	T.DOC_TYPE = 'DJ12' \n" + 
					"	AND T.DATA_AUTH = ? \n" + 
					"	AND TO_CHAR( T.PLAN_OUTSTOCK_DATE, 'yyyy-mm-dd' ) = TO_CHAR( SYSDATE , 'yyyy-mm-dd' ) \n" + 
					"	AND T3.CUSTOMER IS NOT NULL \n" + 
					"		AND T4.AREA_SN=? ";
		}else {
			sql = "		SELECT \n" + 
					"	CASE\n" + 
					"				\n" + 
					"				WHEN COUNT( T.DOC_STATUS ) = '0' THEN\n" + 
					"			0 ELSE ( COUNT( CASE WHEN T.DOC_STATUS = '1' THEN T.DOC_STATUS END ) ) \n" + 
					"END AS KAILI,\n" + 
					"	CASE\n" + 
					"				\n" + 
					"				WHEN COUNT( T.DOC_STATUS ) = '0' THEN\n" + 
					"			0 ELSE ( COUNT( CASE WHEN T.DOC_STATUS = '2' THEN T.DOC_STATUS END ) ) \n" + 
					"END AS CAOZUOZHONG,\n" + 
					"CASE\n" + 
					"				\n" + 
					"				WHEN COUNT( T.DOC_STATUS ) = '0' THEN\n" + 
					"			0 ELSE ( COUNT( CASE WHEN T.DOC_STATUS = '3' THEN T.DOC_STATUS END ) ) \n" + 
					"END AS GUANJIE\n" + 
					"FROM\n" + 
					"	T_WMS_OUTSTOCK_DOC T\n" + 
					"	LEFT JOIN (SELECT OUTSTOCK_DOC_ID,WH_ID FROM T_WMS_OUTSTOCK_ITEM GROUP BY OUTSTOCK_DOC_ID,WH_ID) T1 ON T.ID = T1.OUTSTOCK_DOC_ID \n" +
					"	LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T.CUST_ID \n" + 
					"	AND T.DATA_AUTH = T3.DATA_AUTH \n" + 
					"	LEFT JOIN T_WMS_AREA T4 ON T1.WH_ID=T4.ID \n" + 
					"WHERE\n" + 
					"	T.DOC_TYPE = 'DJ12' \n" + 
					"	AND T.DATA_AUTH = ? \n" + 
					"	AND TO_CHAR( T.PLAN_OUTSTOCK_DATE, 'yyyy-mm-dd' ) = TO_CHAR( now() , 'yyyy-mm-dd' ) \n" + 
					"	AND T3.CUSTOMER IS NOT NULL \n" + 
					"		AND T4.AREA_SN=? ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth,whCode });
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 发货看板-销售出货产品的数量(即当天发货产品的数量)
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> todayOutNum(String dataAuth,String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = " 	SELECT ta.ITEM_CODE,MAX(ta.AREA_SN) AS AREA_SN,SUM(COALESCE(ta.ITEM_QTY,0)) AS OUT_QTY\n" + 
					"	from (\n" + 
					"	SELECT  \n" + 
					"						 COALESCE(T4.ITEM_CODE,T6.ITEM_CODE) ITEM_CODE, T7.AREA_SN,\n" + 
					"						T2.ITEM_QTY  \n" + 
					"					FROM \n" + 
					"						T_WMS_OUTSTOCK_DOC T \n" + 
					"						LEFT JOIN T_WMS_OUTSTOCK_ITEM T1 ON T.ID = T1.OUTSTOCK_DOC_ID  \n" + 
					"						AND T.DATA_AUTH = T1.DATA_AUTH \n" + 
					"						LEFT JOIN T_WMS_OUTSTOCK_DETAIL T2 ON T2.ITEM_ID = T1.ID  \n" + 
					"						AND T.DATA_AUTH = T2.DATA_AUTH \n" + 
					"						LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T.CUST_ID  \n" + 
					"						AND T.DATA_AUTH = T3.DATA_AUTH  \n" + 
					"						LEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID   \n" + 
					"							LEFT JOIN T_CO_BOM T5 ON T5.ID = T1.MODEL_CODE_ID \n" + 
					"	LEFT JOIN  T_CO_ITEM T6 ON T6.ID = T5.ITEM_CODE_ID  \n" + 
					"	LEFT JOIN  T_WMS_AREA T7 ON T7.ID = T1.WH_ID \n" + 
					"					 WHERE \n" + 
					"					 T.DOC_TYPE = 'DJ12'  \n" + 
					"						AND T.DATA_AUTH = ?  \n" + 
					"						AND TO_CHAR( T2.CREATE_TIME, 'yyyy-mm-dd' ) = TO_CHAR( sysdate , 'yyyy-mm-dd' )  \n" + 
					"						AND T1.PLAN_QTY IS NOT NULL  \n" + 
					"						AND T1.OUT_QTY IS NOT NULL  \n" + 
					"						AND T7.AREA_SN= ? \n" + 
					"					 ORDER BY \n" + 
					"						T2.ITEM_QTY) ta GROUP BY ta.ITEM_CODE ORDER BY OUT_QTY DESC  ";
		}else {
			sql = "		SELECT ta.ITEM_CODE,MAX(ta.AREA_SN) AS AREA_SN,SUM(COALESCE(ta.ITEM_QTY,0)) AS OUT_QTY\n" + 
					"	from (\n" + 
					"	SELECT  \n" + 
					"						 COALESCE(T4.ITEM_CODE,T6.ITEM_CODE) ITEM_CODE, T7.AREA_SN,\n" + 
					"						T2.ITEM_QTY  \n" + 
					"					FROM \n" + 
					"						T_WMS_OUTSTOCK_DOC T \n" + 
					"						LEFT JOIN T_WMS_OUTSTOCK_ITEM T1 ON T.ID = T1.OUTSTOCK_DOC_ID  \n" + 
					"						AND T.DATA_AUTH = T1.DATA_AUTH \n" + 
					"						LEFT JOIN T_WMS_OUTSTOCK_DETAIL T2 ON T2.ITEM_ID = T1.ID  \n" + 
					"						AND T.DATA_AUTH = T2.DATA_AUTH \n" + 
					"						LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T.CUST_ID  \n" + 
					"						AND T.DATA_AUTH = T3.DATA_AUTH  \n" + 
					"						LEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID   \n" + 
					"							LEFT JOIN T_CO_BOM T5 ON T5.ID = T1.MODEL_CODE_ID \n" + 
					"	LEFT JOIN  T_CO_ITEM T6 ON T6.ID = T5.ITEM_CODE_ID  \n" + 
					"	LEFT JOIN  T_WMS_AREA T7 ON T7.ID = T1.WH_ID \n" + 
					"					 WHERE \n" + 
					"					 T.DOC_TYPE = 'DJ12'  \n" + 
					"						AND T.DATA_AUTH = ?  \n" + 
					"						AND TO_CHAR( T2.CREATE_TIME, 'yyyy-mm-dd' ) = TO_CHAR( NOW() , 'yyyy-mm-dd' )  \n" + 
					"						AND T1.PLAN_QTY IS NOT NULL  \n" + 
					"						AND T1.OUT_QTY IS NOT NULL  \n" + 
					"						AND T7.AREA_SN=? \n" + 
					"					 ORDER BY \n" + 
					"						T2.ITEM_QTY) ta GROUP BY ta.ITEM_CODE ORDER BY OUT_QTY DESC ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth,whCode });
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 发货看板-当天单据发货耗时
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> todaySendDocTime(String dataAuth,String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT  \n" + 
					"      DOC_NO, \n" + 
					"      CASE  \n" + 
					"          WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND( TO_NUMBER(SYSDATE - MIN_TIME) *24,2),0.00) \n" + 
					"          ELSE COALESCE(ROUND(TO_NUMBER(MAX_TIME - MIN_TIME)*24,2),0.00) \n" + 
					"      END AS TIME \n" + 
					"  FROM ( \n" + 
					"      SELECT \n" + 
					"          T1.DOC_NO, \n" + 
					"          MAX(T.CREATE_TIME) MAX_TIME, \n" + 
					"          MIN(T.CREATE_TIME) MIN_TIME, \n" + 
					"          MAX((SELECT SUM(COALESCE(TO_NUMBER(T3.PLAN_QTY),0)) FROM t_wms_OUTSTOCK_item t3 WHERE T3.DOC_NO =T.DOC_NO AND T3.DATA_AUTH=T.DATA_AUTH)) AS PLAN_QTY, \n" + 
					"          MAX((SELECT SUM(COALESCE(TO_NUMBER(T4.out_qty),0)) FROM t_wms_OUTSTOCK_item t4 WHERE T4.DOC_NO =T.DOC_NO AND T4.DATA_AUTH=T.DATA_AUTH)) AS HANDOVER_QTY \n" + 
					"      FROM T_WMS_OUTSTOCK_DETAIL T  \n" + 
					"      LEFT JOIN T_WMS_OUTSTOCK_DOC T1 ON T.DOC_NO =T1.DOC_NO AND T.DATA_AUTH=T1.DATA_AUTH\n" + 
					"      LEFT JOIN T_WMS_AREA T2 ON T.WH_ID = T2.ID \n" + 
					"      WHERE T1.DOC_TYPE = 'DJ12'  \n" + 
					"           AND T.CREATE_TIME >= trunc(sysdate)\n" + 
					"           AND T.CREATE_TIME < trunc(sysdate)+1\n" + 
					"           AND T.DATA_AUTH =? \n" + 
					"           AND T2.AREA_SN =?  \n" + 
					"      GROUP BY T1.DOC_NO \n" + 
					"      ORDER BY CASE  \n" + 
					"          WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND( TO_NUMBER(SYSDATE - MIN_TIME) / 3600,2),0.00) \n" + 
					"          ELSE COALESCE(ROUND(TO_NUMBER(MAX_TIME - MIN_TIME) / 3600,2),0.00) \n" + 
					"      END DESC \n" + 
					"  ) A \n" + 
					"   WHERE ROWNUM <=5 ";
		} else {
			sql = "SELECT  \n" + 
					"			 DOC_NO, \n" + 
					"			 CASE  \n" + 
					"					 WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND(EXTRACT(EPOCH FROM (NOW() - MIN_TIME))::NUMERIC / 3600,2),0.00) \n" + 
					"					 ELSE COALESCE(ROUND(EXTRACT(EPOCH FROM (MAX_TIME - MIN_TIME))::NUMERIC / 3600,2),0.00) \n" + 
					"			 END AS TIME \n" + 
					"		FROM ( \n" + 
					"			 SELECT \n" + 
					"					 T1.DOC_NO, \n" + 
					"					 MAX(T.CREATE_TIME) MAX_TIME, \n" + 
					"					 MIN(T.CREATE_TIME) MIN_TIME, \n" + 
					"					 MAX((SELECT SUM(COALESCE(T3.PLAN_QTY::NUMERIC,0)) FROM t_wms_OUTSTOCK_item t3 WHERE T3.DOC_NO =T.DOC_NO AND T3.DATA_AUTH=T.DATA_AUTH)) AS PLAN_QTY, \n" + 
					"					 MAX((SELECT SUM(COALESCE(T4.out_qty::NUMERIC,0)) FROM t_wms_OUTSTOCK_item t4 WHERE T4.DOC_NO =T.DOC_NO AND T4.DATA_AUTH=T.DATA_AUTH)) AS 	HANDOVER_QTY \n" + 
					"			 FROM T_WMS_OUTSTOCK_DETAIL T  \n" + 
					"			 LEFT JOIN T_WMS_OUTSTOCK_DOC T1 ON T.DOC_NO =T1.DOC_NO AND T.DATA_AUTH=T1.DATA_AUTH\n" + 
					"			 LEFT JOIN T_WMS_AREA T2 ON T.WH_ID = T2.ID \n" + 
					"			 WHERE T1.DOC_TYPE = 'DJ12'  \n" + 
					"					 AND T.CREATE_TIME >= now()::DATE\n" + 
					"					 AND T.CREATE_TIME < now() + INTERVAL '1DAY'		\n" + 
					"					 AND T.DATA_AUTH =?  \n" + 
					"					 AND T2.AREA_SN =? \n" + 
					"			 GROUP BY T1.DOC_NO \n" + 
					"		) AS A \n" + 
					"		ORDER BY TIME DESC \n" + 
					"		LIMIT 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, whCode });
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}
