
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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 备料看板
 * 
 * @author 李长斌 2023-02-27
 */
public class ProductionKanban implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		Map<String, Object> map = new HashMap<String, Object>();
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		//看板仓库
		String whCode = "";
		try {

			String dataAuth = StrKit.toString(requestMap.get("dataAuth"));
			// 看板编码
			String kbCode = StrKit.toString(requestMap.get("kbCode"));

			if (StrKit.isNotBlank(kbCode)) {
				// 看板配置
				List<Map<String, Object>> list = dataBaseUtils.getKanBanInfo(kbCode);

				if (list.size() > 0) {
					dataAuth = list.get(0).get("KB_DATA_AUTH") + "";
					whCode = list.get(0).get("AREA_SN") + "";
					map.put("kanbanTitle", list.get(0).get("KANBAN_NAME") + "");// 传看板NAME
				} 

			}
			// 当天单据的状态占比
			List<Map<String, Object>> list1 = todayDocStatusPro(dataAuth,whCode);
			List<Map<String, Object>> statusList=new ArrayList<Map<String,Object>>();
			if (list1!=null) {
				//开立
				int kailiCount=0;
				int caozuozhongCount=0;
				int guanjieCount=0;
				Map<String, Object> kailiMap=new HashMap<String, Object>();
				Map<String, Object> caozuozhongMap=new HashMap<String, Object>();
				Map<String, Object> guanjieMap=new HashMap<String, Object>();
				for (int i = 0; i < list1.size(); i++) {
					
					
					if (StrKit.toString(list1.get(i).get("DOC_STATUS")).equals("1")) {
						kailiCount=Integer.valueOf(StrKit.toString(list1.get(i).get("VALUE")))+kailiCount;
						kailiMap.put("NAME", StrKit.toString(list1.get(i).get("NAME")));
						kailiMap.put("VALUE", kailiCount);
					}
					else if (StrKit.toString(list1.get(i).get("DOC_STATUS")).equals("2")) {
						caozuozhongCount=Integer.valueOf(StrKit.toString(list1.get(i).get("VALUE")))+caozuozhongCount;
						caozuozhongMap.put("NAME", StrKit.toString(list1.get(i).get("NAME")));
						caozuozhongMap.put("VALUE", caozuozhongCount);
					}
					else if (StrKit.toString(list1.get(i).get("DOC_STATUS")).equals("3")) {
						guanjieCount=Integer.valueOf(StrKit.toString(list1.get(i).get("VALUE")))+guanjieCount;
						guanjieMap.put("NAME", StrKit.toString(list1.get(i).get("NAME")));
						guanjieMap.put("VALUE", guanjieCount);
					}
				}
				statusList.add(kailiMap);
				statusList.add(caozuozhongMap);
				statusList.add(guanjieMap);
			}
			// 生产领料单信息
			List<Map<String, Object>> list = productDocInfo(dataAuth,whCode);
			
			// 当天拣货物料数量
			List<Map<String, Object>> list2 = todayPickItemNum(dataAuth,whCode);

			// 当天备料耗时
			List<Map<String, Object>> list3 = todayPreprarationTimeConsume(dataAuth,whCode);
			map.put("productionList", list);// 生产备料表
			map.put("todayDocStatusPro", statusList);// 当天单据状态数
//			map.put("todayDocStatusPro", list1);// 当天单据状态数
			map.put("todayItemQtyInf", list2);// 当天拣货数量
			map.put("todayTimeConsuming", list3);// 当天备料
		} catch (Exception e) {
//			CommonMethod.addLog(url, ip, port, jsonString,
//					new Gson().toJson(Result.fail(ResponseCode.BAD_REQUEST,
//							CommonMethod.getMulLaguageString("备料看板") + CommonMethod.getMulLaguageString("异常") + ":"
//									+ (e.getMessage() == null ? "" : e.getMessage()))));
			logging.error("备料看板异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("备料看板")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
//		CommonMethod.addLog(url, ip, port, jsonString, new Gson().toJson(Result.success(map)));
		return Result.success(map);
	}
	
	/**
	 * 备料看板--当天备料耗时
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> todayPreprarationTimeConsume(String dataAuth,String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT  \n" + 
					"      DOC_NO, \n" + 
					"      CASE  \n" + 
					"          WHEN PLAN_QTY > HANDOVER_QTY THEN COALESCE(ROUND( TO_NUMBER(SYSDATE - MIN_TIME) *24,2),0.00) \n" + 
					"          ELSE COALESCE(ROUND(TO_NUMBER(MAX_TIME - MIN_TIME)*24,2),0.00) \n" + 
					"      END AS TIMEINTERVAL \n" + 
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
					"      WHERE T1.DOC_TYPE = 'DJ11'  \n" + 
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
					"			 END AS TIMEINTERVAL \n" + 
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
					"			 WHERE T1.DOC_TYPE = 'DJ11'  \n" + 
					"					 AND T.CREATE_TIME >= now()::DATE\n" + 
					"					 AND T.CREATE_TIME < now() + INTERVAL '1DAY'		\n" + 
					"					 AND T.DATA_AUTH =?  \n" + 
					"					 AND T2.AREA_SN =? \n" + 
					"			 GROUP BY T1.DOC_NO \n" + 
					"		) AS A \n" + 
					"		ORDER BY TIMEINTERVAL DESC \n" + 
					"		LIMIT 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth,whCode });
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 备料看板--当天拣货物料数量
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> todayPickItemNum(String dataAuth,String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "  SELECT ITEM_CODE,HANDNUM FROM (  \n" + 
					"     SELECT T2.ITEM_CODE,   \n" + 
					"            SUM(COALESCE(T.ITEM_QTY,0)) AS HANDNUM  \n" + 
					"     FROM T_WMS_OUTSTOCK_DETAIL T  \n" + 
					"     LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \n" + 
					"       ON T.DOC_NO =T1.DOC_NO\n" + 
					"      AND T.DATA_AUTH=T1.DATA_AUTH\n" + 
					"     LEFT JOIN T_CO_ITEM T2  \n" + 
					"        ON T.ITEM_CODE_ID = T2.ID  \n" + 
					"     LEFT JOIN T_WMS_AREA T3  \n" + 
					"        ON T.WH_ID = T3.ID  \n" + 
					"     WHERE T1.DOC_TYPE = 'DJ11'  \n" + 
					"        AND T.CREATE_TIME >= TRUNC(SYSDATE)  \n" + 
					"        AND T.CREATE_TIME < TRUNC(SYSDATE)+1  \n" + 
					"        AND T1.DATA_AUTH =? \n" + 
					"        AND T3.AREA_SN =? \n" + 
					"      GROUP BY T2.ITEM_CODE  \n" + 
					"      ORDER BY SUM(COALESCE(T.ITEM_QTY,0)) DESC,MIN(T.CREATE_TIME) DESC  \n" + 
					"     )  \n" + 
					"    WHERE ROWNUM <=5 ";
		} else {
			sql = "  SELECT ITEM_CODE,HANDNUM FROM (  \n" + 
					"     SELECT T2.ITEM_CODE,   \n" + 
					"            SUM(COALESCE(T.ITEM_QTY,0)) AS HANDNUM  \n" + 
					"     FROM T_WMS_OUTSTOCK_DETAIL T  \n" + 
					"     LEFT JOIN T_WMS_OUTSTOCK_DOC T1 \n" + 
					"       ON T.DOC_NO =T1.DOC_NO\n" + 
					"      AND T.DATA_AUTH=T1.DATA_AUTH\n" + 
					"     LEFT JOIN T_CO_ITEM T2  \n" + 
					"        ON T.ITEM_CODE_ID = T2.ID  \n" + 
					"     LEFT JOIN T_WMS_AREA T3  \n" + 
					"        ON T.WH_ID = T3.ID  \n" + 
					"     WHERE T1.DOC_TYPE = 'DJ11'  \n" + 
					"        AND T.CREATE_TIME >= now()::date\n" + 
					"        AND T.CREATE_TIME <  now() + INTERVAL '1' DAY\n" + 
					"        AND T1.DATA_AUTH = ? \n" + 
					"        AND T3.AREA_SN =? \n" + 
					"      GROUP BY T2.ITEM_CODE  \n" + 
					"      ORDER BY SUM(COALESCE(T.ITEM_QTY,0)) DESC,MIN(T.CREATE_TIME) DESC  \n" + 
					"     ) A  \n" + 
					"   LIMIT 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth,whCode });
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 备料看板--生产领料单信息
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> productDocInfo(String dataAuth,String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = " SELECT \n" + 
					"  T.ID,\n" + 
					"  T.DOC_NO,\n" + 
					"  T.DOC_STATUS,\n" + 
					"  T2.VALUE AS STATUS, \n" + 
					"    coalesce(TO_CHAR( T.PLAN_OUTSTOCK_DATE, 'yyyy-MM-dd' ) ， '暂无计划' ) AS PLANOUTDATE, \n" + 
					"    coalesce( TO_CHAR( T.OUTSTOCK_DATE, 'yyyy-MM-dd' ), '暂未拣货' ) AS OUTDATE,\n" + 
					"    T1.OUTSTOCK_DOC_ID,\n" + 
					"    T1.ITEMTYPENUM \n" + 
					"    ,T1.OUTITEMTYPENUM\n" + 
					"    ,T1.OVERITEMTYPENUM \n" + 
					"    ,SUM(T1.SUM_PLAN_QTY) SUM_PLAN_QTY\n" + 
					"    ,COALESCE(SUM(T1.SUM_HANDOVER_QTY),0) SUM_HANDOVER_QTY,\n" + 
					"		ROUND(coalesce( \n" + 
					"							DECODE( T1.SUM_PLAN_QTY, 0, 0, ( coalesce( T1.SUM_HANDOVER_QTY, 0 ) / T1.SUM_PLAN_QTY ) * 100 ), \n" + 
					"							0  \n" + 
					"						), 0) AS PERSEN\n" + 
					"  FROM T_WMS_OUTSTOCK_DOC T \n" + 
					"  LEFT JOIN (\n" + 
					"  SELECT WH_ID ,OUTSTOCK_DOC_ID,DATA_AUTH,COUNT(ITEM_CODE_ID) AS ITEMTYPENUM,\n" + 
					"    COUNT( ( CASE WHEN OUT_QTY > 0 THEN OUTSTOCK_DOC_ID END ) ) AS OUTITEMTYPENUM,\n" + 
					"    COUNT( CASE WHEN HANDOVER_QTY >= PLAN_QTY THEN OUTSTOCK_DOC_ID END ) AS OVERITEMTYPENUM ,\n" + 
					"    SUM(T11.PLAN_QTY) SUM_PLAN_QTY,\n" + 
					"    SUM(T11.HANDOVER_QTY) SUM_HANDOVER_QTY\n" + 
					"     FROM T_WMS_OUTSTOCK_ITEM T11\n" + 
					"  GROUP BY  WH_ID ,OUTSTOCK_DOC_ID,DATA_AUTH\n" + 
					"  ) T1 ON T1.DATA_AUTH = T.DATA_AUTH    AND T.ID = T1.OUTSTOCK_DOC_ID \n" + 
					"  LEFT JOIN SY_DICT_VAL T2 ON T.DOC_STATUS = T2.CODE  \n" + 
					"            AND T2.DICT_CODE = 'DOC_STATUS'  \n" + 
					"  LEFT JOIN T_WMS_AREA T3 ON T3.ID=T1.WH_ID      \n" + 
					"    WHERE \n" + 
					"            T.DATA_AUTH =  ?    \n" + 
					"            AND T.DOC_TYPE = 'DJ11'  \n" + 
					"            AND T.DOC_STATUS != '3'  \n" + 
					"            AND T.PLAN_OUTSTOCK_DATE IS NOT NULL  \n" + 
					"          --  AND T.PLAN_OUTSTOCK_DATE > ( SYSDATE - interval '7' day )  \n" + 
					"            AND T3.AREA_SN=? \n" + 
					"            GROUP BY T.ID,\n" + 
					"  T.DOC_NO,\n" + 
					"  T.DOC_STATUS,\n" + 
					"  T2.VALUE , \n" + 
					"  T.PLAN_OUTSTOCK_DATE,\n" + 
					"  T.OUTSTOCK_DATE,\n" + 
					"    T1.OUTSTOCK_DOC_ID,\n" + 
					"    T1.ITEMTYPENUM --物料种类\n" + 
					"    ,T1.OUTITEMTYPENUM\n" + 
					"    ,T1.OVERITEMTYPENUM \n" + 
					"		,SUM_PLAN_QTY\n" + 
					"    ,SUM_HANDOVER_QTY\n" + 
					"  ORDER BY \n" + 
					"            T.PLAN_OUTSTOCK_DATE DESC ";
		} else {
			sql = " SELECT T.ID,\n" + 
					"	T.DOC_NO,\n" + 
					"	T.DOC_STATUS,\n" + 
					"	T2.\n" + 
					"VALUE\n" + 
					"	AS STATUS,\n" + 
					"	COALESCE ( TO_CHAR( T.PLAN_OUTSTOCK_DATE, 'yyyy-MM-dd' ), '暂无计划' ) AS PLANOUTDATE,\n" + 
					"	COALESCE ( TO_CHAR( T.OUTSTOCK_DATE, 'yyyy-MM-dd' ), '暂未拣货' ) AS OUTDATE,\n" + 
					"	T1.OUTSTOCK_DOC_ID,\n" + 
					"	T1.ITEMTYPENUM --物料种类\n" + 
					"	,\n" + 
					"	T1.OUTITEMTYPENUM,\n" + 
					"	T1.OVERITEMTYPENUM --完成种类\n" + 
					"	,\n" + 
					"	SUM ( T1.SUM_PLAN_QTY ) SUM_PLAN_QTY,\n" + 
					"	COALESCE ( SUM ( T1.SUM_HANDOVER_QTY ), 0 ) SUM_HANDOVER_QTY,\n" + 
					"	ROUND(\n" + 
					"		(\n" + 
					"		CASE\n" + 
					"				\n" + 
					"				WHEN T1.SUM_PLAN_QTY = '0' THEN\n" + 
					"				0 ELSE ( COALESCE ( T1.SUM_HANDOVER_QTY, 0 ) / T1.SUM_PLAN_QTY ) * 100 \n" + 
					"			END \n" + 
					"			),\n" + 
					"			0 \n" + 
					"		)  AS PERSEN \n" + 
					"	FROM\n" + 
					"		T_WMS_OUTSTOCK_DOC\n" + 
					"		T LEFT JOIN (\n" + 
					"		SELECT\n" + 
					"			WH_ID,\n" + 
					"			OUTSTOCK_DOC_ID,\n" + 
					"			DATA_AUTH,\n" + 
					"			COUNT ( ITEM_CODE_ID ) AS ITEMTYPENUM,\n" + 
					"			COUNT ( ( CASE WHEN OUT_QTY > 0 THEN OUTSTOCK_DOC_ID END ) ) AS OUTITEMTYPENUM,\n" + 
					"			COUNT ( CASE WHEN HANDOVER_QTY >= PLAN_QTY THEN OUTSTOCK_DOC_ID END ) AS OVERITEMTYPENUM,\n" + 
					"			SUM ( T11.PLAN_QTY ) SUM_PLAN_QTY,\n" + 
					"			SUM ( T11.HANDOVER_QTY ) SUM_HANDOVER_QTY \n" + 
					"		FROM\n" + 
					"			T_WMS_OUTSTOCK_ITEM T11 \n" + 
					"		GROUP BY\n" + 
					"			WH_ID,\n" + 
					"			OUTSTOCK_DOC_ID,\n" + 
					"			DATA_AUTH \n" + 
					"		) T1 ON T1.DATA_AUTH = T.DATA_AUTH \n" + 
					"		AND T.ID = T1.OUTSTOCK_DOC_ID\n" + 
					"		LEFT JOIN SY_DICT_VAL T2 ON T.DOC_STATUS = T2.CODE \n" + 
					"		AND T2.DICT_CODE = 'DOC_STATUS'\n" + 
					"		LEFT JOIN T_WMS_AREA T3 ON T3.ID = T1.WH_ID \n" + 
					"	WHERE\n" + 
					"		T.DATA_AUTH = ? \n" + 
					"		AND T.DOC_TYPE = 'DJ11' \n" + 
					"		AND T.DOC_STATUS != '3' \n" + 
					"		AND T.PLAN_OUTSTOCK_DATE IS NOT NULL --  AND T.PLAN_OUTSTOCK_DATE > ( SYSDATE - interval '7' day )\n" + 
					"		\n" + 
					"		AND T3.AREA_SN = ? \n" + 
					"	GROUP BY\n" + 
					"		T.ID,\n" + 
					"		T.DOC_NO,\n" + 
					"		T.DOC_STATUS,\n" + 
					"		T2.\n" + 
					"	VALUE\n" + 
					"		,\n" + 
					"		T.PLAN_OUTSTOCK_DATE,\n" + 
					"		T.OUTSTOCK_DATE,\n" + 
					"		T1.OUTSTOCK_DOC_ID,\n" + 
					"		T1.ITEMTYPENUM --物料种类\n" + 
					"		,\n" + 
					"		T1.OUTITEMTYPENUM,\n" + 
					"		T1.OVERITEMTYPENUM,\n" + 
					"		SUM_PLAN_QTY,\n" + 
					"		SUM_HANDOVER_QTY \n" + 
					"ORDER BY\n" + 
					"	T.PLAN_OUTSTOCK_DATE DESC ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth,whCode });
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 备料看板--当天单据的状态占比
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> todayDocStatusPro(String dataAuth,String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = " SELECT\n" + 
					"	T1.VALUE AS NAME,T.DOC_NO\n" + 
					"	,T.DOC_STATUS, \n" + 
					"	count( T.DOC_STATUS ) AS VALUE \n" + 
					"FROM\n" + 
					"	T_WMS_OUTSTOCK_DOC T\n" + 
					"	INNER JOIN SY_DICT_VAL T1 ON T.DOC_STATUS = T1.CODE \n" + 
					"	AND DICT_CODE = 'DOC_STATUS' \n" + 
					"WHERE " + 
					" T.DATA_AUTH =? \n" + 
					"	AND T.DOC_TYPE = 'DJ11' \n" + 
					"   AND TO_CHAR( T.PLAN_OUTSTOCK_DATE, 'yyyy-mm-dd' ) = TO_CHAR( SYSDATE , 'yyyy-mm-dd' )" +
					"	and EXISTS (\n" + 
					"			select 1 \n" + 
					"			from T_WMS_OUTSTOCK_ITEM t2 \n" + 
					"			LEFT JOIN T_WMS_AREA t3 on t3.id=t2.wh_id\n" + 
					"			where  t2.OUTSTOCK_DOC_ID=t.id and t3.AREA_SN=?\n" + 
					"	\n" + 
					"	) \n" + 
					"GROUP BY\n" + 
					"T1.VALUE,T.DOC_NO,T.DOC_STATUS ";
		} else {
			sql = " SELECT\n" + 
					"	T1.VALUE AS NAME,T.DOC_NO\n" + 
					"	,T.DOC_STATUS,\n" + 
					"	count( T.DOC_STATUS ) AS VALUE \n" + 
					"FROM\n" + 
					"	T_WMS_OUTSTOCK_DOC T\n" + 
					"	INNER JOIN SY_DICT_VAL T1 ON T.DOC_STATUS = T1.CODE \n" + 
					"	AND DICT_CODE = 'DOC_STATUS' \n" + 
					"WHERE\n" + 
					"	T.DATA_AUTH =? \n" + 
					"	AND T.DOC_TYPE = 'DJ11' \n"+
					"   AND TO_CHAR( T.PLAN_OUTSTOCK_DATE, 'yyyy-mm-dd' ) = TO_CHAR( now() , 'yyyy-mm-dd' ) "+ 
					"	and EXISTS (\n" + 
					"			select 1 \n" + 
					"			from T_WMS_OUTSTOCK_ITEM t2 \n" + 
					"			LEFT JOIN T_WMS_AREA t3 on t3.id=t2.wh_id\n" + 
					"			where  t2.OUTSTOCK_DOC_ID=t.id and t3.AREA_SN=? \n" + 
					"	\n" + 
					"	) \n" + 
					"GROUP BY\n" + 
					"T1.VALUE,T.DOC_NO,T.DOC_STATUS  ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth,whCode });
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}