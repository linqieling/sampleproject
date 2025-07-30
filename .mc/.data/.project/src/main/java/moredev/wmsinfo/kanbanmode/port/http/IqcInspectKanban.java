
package moredev.wmsinfo.kanbanmode.port.http;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

/**
 *
 * IQC检验看板--即IQC看板
 * 
 * @author 李长斌 2023-02-23
 */
public class IqcInspectKanban implements IHttpService<Object> {
	
	static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private Logger logging = LoggerFactory.getLogger(this.getClass());

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		Map<String, Object> map = new HashMap<String, Object>();
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		String dataAuth = "";// StrKit.toString(requestMap.get("dataAuth"));
		String warehouseId = "";
		// 看板编码
		String kbCode = StrKit.toString(requestMap.get("kbCode"));
		try {
			DataBaseUtils dataBaseUtils = new DataBaseUtils();
			if (StrKit.isNotBlank(kbCode)) {
				// 看板配置
				List<Map<String, Object>> list = dataBaseUtils.getKanBanInfo(kbCode);
				if (list.size() > 0) {
					dataAuth = list.get(0).get("KB_DATA_AUTH") + "";
					warehouseId = (String)list.get(0).get("AREA_ID");
					map.put("kanbanTitle", list.get(0).get("KANBAN_NAME") + "");// 传看板NAME
				}

			}
			// 当天检验耗时
			List<Map<String, Object>> list = this.dayInspectionTime(dataAuth, warehouseId);
			List<Map<String, Object>> processList = this.processdayInspectionTime(list);
			
			// 前五大不良
			List<Map<String, Object>> list2 = this.topFiveBad(dataAuth, warehouseId);
			List<Map<String, Object>> processList2 = this.processFiveBad(list2);

			// IQC检验单信息
			List<Map<String, Object>> list3 = this.checkIQCinfo(dataAuth, warehouseId);
			// 七天合格率趋势
			List<Map<String, Object>> list4 = this.sevenDayRateTrend(dataAuth, warehouseId);
			// 七天样本不良率
			List<Map<String, Object>> list5 = this.sampleDefectRate(dataAuth, warehouseId);
			// 当天检验单汇总
			List<Map<String, Object>> list6 = this.dayInspectionList(dataAuth, warehouseId);

			map.put("iqcConsumeTimeList", processList);// 当天检验耗时
			map.put("iqcTop5ErrorList", processList2);// 前五大不良
			map.put("iqcInsoectDocList", list3); // IQC检验单信息
			map.put("iqcPassRateList", list4); // 七天合格率趋势
			map.put("iqcBadRateList", list5); // 七天样本不良率
			map.put("iqcPartRateList", list6);// 当天检验单汇总

		} catch (Exception e) {
			logging.info("IQC-KB.error: ", e);
			CommonMethod.addLog(url, ip, port, jsonString,
					new Gson().toJson(Result.fail(ResponseCode.BAD_REQUEST,
							CommonMethod.getMulLaguageString("IQC检验看板") + CommonMethod.getMulLaguageString("异常") + ":"
									+ (e.getMessage() == null ? "" : e.getMessage()))));
			logging.error("IQC检验看板异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("IQC检验看板")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
		CommonMethod.addLog(url, ip, port, jsonString, new Gson().toJson(Result.success(map)));
		return Result.success(map);
	}

	private List<Map<String, Object>> processdayInspectionTime(List<Map<String, Object>> list) {
		for (Map<String, Object> map : list) {
			String docNo = (String) map.get("DOC_NO");
			String replace = docNo.replace("-", "-\n");
			map.put("DOC_NO", replace);
		}
		return list;
	}

	/**
	 * 处理五大不良数据
	 *
	 * @param list2 列表2
	 * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
	 */
	private List<Map<String, Object>> processFiveBad(List<Map<String, Object>> list2) {
		ArrayList<Map<String, Object>> mapList = new ArrayList<>();
		ArrayList<String> strProcessList = new ArrayList<>();
		//拆分获取所有不良代码
		for (Map<String, Object> map : list2) {
			String errorCode = (String)map.get("ERROR_CODE");
			if (((BigDecimal)map.get("ERROR_NUM")).intValue() == 1){
				strProcessList.add(errorCode);
				continue;
			}
			List<String> errorCodeList = new ArrayList<>(Arrays.asList(errorCode.split(",")));
			strProcessList.addAll(errorCodeList);
		}
		//聚合统计
		Map<String, Long> collect = strProcessList.stream().collect(Collectors.groupingBy(s -> s, Collectors.counting()));
		mapList = collect.entrySet().stream()
				.sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
				.limit(5)
				.map(entry -> {
					HashMap<String, Object> hashMap = new HashMap<>();
					hashMap.put("ERROR_CODE", entry.getKey());
					hashMap.put("ERROR_NUM", entry.getValue());
					return hashMap;
				}).collect(Collectors.toCollection(ArrayList::new));
		return mapList;
	}

	/**
	 * IQC检验看板(即IQC看板)--当天检验耗时
	 * 
	 * @param dataAuth
	 * @param warehouseId 
	 * @return
	 */
	public List<Map<String, Object>> dayInspectionTime(String dataAuth, String warehouseId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT A.DOC_NO, A.CONSUME_TIME\n" + 
					"FROM \n" + 
					"(SELECT\n" + 
					"	T.DOC_NO,\n" + 
					"	ROUND(((CASE WHEN T.TEST_END_TIME IS NULL THEN SYSDATE ELSE T.TEST_END_TIME END) - T.TEST_START_TIME) * 24, 2) AS CONSUME_TIME,\n" + 
					"	COALESCE (T2.WH_ID, T3.WH_ID) AS WH_ID\n" + 
					"FROM\n" + 
					"	T_QM_INSPECT_INFO T\n" + 
					"LEFT JOIN (SELECT\n" + 
					"	DISTINCT T1.DOC_NO,\n" + 
					"	T2.WH_ID \n" + 
					"FROM\n" + 
					"	T_WMS_RECEIVE_DOC T1\n" + 
					"	LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON T2.RECEIVE_DOC_ID  = T1.ID) T2 ON T2.DOC_NO = T.CONNECT_DOC \n" + 
					"LEFT JOIN (SELECT\n" + 
					"	DISTINCT T1.DOC_NO,\n" + 
					"	T2.WH_ID \n" + 
					"FROM\n" + 
					"	T_QM_RECHECK_DOC T1\n" + 
					"	LEFT JOIN T_QM_RECHECK_DETAIL T2 ON T2.DOC_ID = T1.ID) T3 ON T3.DOC_NO = T.CONNECT_DOC \n" + 
					"WHERE\n" + 
					"	1 = 1\n" + 
					"	AND T.TEST_STEP = '1'\n" + 
					"	AND T.TEST_START_TIME IS NOT NULL\n" + 
					"	AND TO_CHAR(T.TEST_START_TIME, 'YYYY-MM-DD') = TO_CHAR(sysdate, 'YYYY-MM-DD')\n" + 
					"	AND T.DATA_AUTH = ? ) A\n" + 
//					"WHERE A.WH_ID = ?\n" + 
					"ORDER BY\n" + 
					"	CONSUME_TIME DESC\n" + 
					"FETCH FIRST 5 ROWS ONLY";
		} else {
			sql = "SELECT A.DOC_NO, A.CONSUME_TIME\n" + 
					"FROM \n" + 
					"(SELECT\n" + 
					"	T.DOC_NO,\n" + 
					"	ROUND(cast( extract( EPOCH from ( ( (CASE WHEN T.TEST_END_TIME IS NULL THEN NOW() ELSE T.TEST_END_TIME END) - T.TEST_START_TIME ) ) ) / 3600 as numeric ), 2) as CONSUME_TIME,\n" + 
					"	COALESCE (T2.WH_ID, T3.WH_ID) AS WH_ID\n" + 
					"FROM\n" + 
					"	T_QM_INSPECT_INFO T\n" + 
					"LEFT JOIN (SELECT\n" + 
					"	DISTINCT T1.DOC_NO,\n" + 
					"	T2.WH_ID \n" + 
					"FROM\n" + 
					"	T_WMS_RECEIVE_DOC T1\n" + 
					"	LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON T2.RECEIVE_DOC_ID  = T1.ID) T2 ON T2.DOC_NO = T.CONNECT_DOC \n" + 
					"LEFT JOIN (SELECT\n" + 
					"	DISTINCT T1.DOC_NO,\n" + 
					"	T2.WH_ID \n" + 
					"FROM\n" + 
					"	T_QM_RECHECK_DOC T1\n" + 
					"	LEFT JOIN T_QM_RECHECK_DETAIL T2 ON T2.DOC_ID = T1.ID) T3 ON T3.DOC_NO = T.CONNECT_DOC \n" + 
					"WHERE\n" + 
					"	1 = 1\n" + 
					"	AND T.TEST_STEP = '1'\n" + 
					"	AND T.TEST_START_TIME IS NOT NULL\n" + 
					"	and TO_CHAR( T.TEST_START_TIME,'YYYY-MM-DD' ) = TO_CHAR( NOW(),'YYYY-MM-DD' )\n" + 
					"	and T.DATA_AUTH = ? ) A\n" + 
//					"WHERE A.WH_ID = ?\n" + 
					"order by\n" + 
					"	CONSUME_TIME desc\n" + 
					"limit 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth});
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * IQC检验看板(即IQC看板)--前五大不良
	 * 
	 * @param dataAuth
	 * @param warehouseId 
	 * @return
	 */
	public List<Map<String, Object>> topFiveBad(String dataAuth, String warehouseId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT A.ERROR_NUM, A.ERROR_CODE FROM (\n" + 
					"	SELECT \n" + 
					"		T2.ERROR_QTY AS ERROR_NUM,\n" + 
					"		T2.ERROR_CODE,\n" + 
					"		COALESCE (T3.WH_ID, T4.WH_ID) AS WH_ID\n" + 
					"          FROM (SELECT ID,DOC_ID,DATA_AUTH,ERROR_QTY,TEST_TIME,ERROR_CODE FROM T_QM_INSPECT_ITEM_INFO\r\n" + 
					"    WHERE INSTR(ERROR_CODE, ',') =0 \r\n" + 
					"				 UNION ALL\r\n" + 
					"				 SELECT ID,DOC_ID,DATA_AUTH,1 AS ERROR_QTY,TEST_TIME,\r\n" + 
					"       REGEXP_SUBSTR(COALESCE(ERROR_CODE_LIST,ERROR_CODE), '[^,]+', 1, LEVEL) AS ERROR_CODE\r\n" + 
					"		FROM T_QM_INSPECT_ITEM_INFO WHERE INSTR(ERROR_CODE, ',') >0 \r\n" + 
					"		CONNECT BY REGEXP_SUBSTR(COALESCE(ERROR_CODE_LIST,ERROR_CODE), '[^,]+', 1, LEVEL) IS NOT NULL\r\n" + 
					"      AND PRIOR id = id\r\n" + 
					"      AND PRIOR DBMS_RANDOM.VALUE IS NOT NULL) T2\r\n" + 
					"	LEFT JOIN T_QM_INSPECT_INFO T\n" + 
					"		ON T.ID = T2.DOC_ID AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
					"	LEFT JOIN (SELECT\n" + 
					"		DISTINCT T1.DOC_NO,\n" + 
					"		T2.WH_ID \n" + 
					"	FROM\n" + 
					"		T_WMS_RECEIVE_DOC T1\n" + 
					"		LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON T2.RECEIVE_DOC_ID  = T1.ID) T3 ON T3.DOC_NO = T.CONNECT_DOC \n" + 
					"	LEFT JOIN (SELECT\n" + 
					"		DISTINCT T1.DOC_NO,\n" + 
					"		T2.WH_ID \n" + 
					"	FROM\n" + 
					"		T_QM_RECHECK_DOC T1\n" + 
					"		LEFT JOIN T_QM_RECHECK_DETAIL T2 ON T2.DOC_ID = T1.ID) T4 ON T4.DOC_NO = T.CONNECT_DOC \n" + 
					"	WHERE T.TEST_STEP = '1'\n" + 
					"		AND T2.ERROR_CODE IS NOT NULL\n" + 
					"		AND T.DATA_AUTH = ?\n" + 
					"		AND TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') = TO_CHAR(sysdate, 'YYYY-MM-DD')) A\n" ;
//					"	WHERE A.WH_ID = ?" ;
		} else {
			sql = "SELECT A.ERROR_NUM, A.ERROR_CODE FROM (\n" + 
					"	SELECT \n" + 
					"		T2.ERROR_QTY AS ERROR_NUM,\n" + 
					"		T2.ERROR_CODE,\n" + 
					"		COALESCE (T3.WH_ID, T4.WH_ID) AS WH_ID\n" + 
					"      FROM ( SELECT DOC_ID,DATA_AUTH,ERROR_CODE,ERROR_QTY,TEST_TIME\r\n" + 
					"                       FROM T_QM_INSPECT_ITEM_INFO WHERE POSITION(',' IN ERROR_CODE) = 0\r\n" + 
					"                       	UNION ALL SELECT DOC_ID,DATA_AUTH,UNNEST(STRING_TO_ARRAY(COALESCE(ERROR_CODE_LIST,ERROR_CODE),',')) ERROR_CODE ,1 AS ERROR_QTY,TEST_TIME\r\n" + 
					"                       	FROM T_QM_INSPECT_ITEM_INFO  WHERE POSITION(',' IN ERROR_CODE) > 0\r\n" + 
					"                           ) T2\r\n" + 
					"	LEFT JOIN T_QM_INSPECT_INFO T\n" + 
					"		ON T.ID = T2.DOC_ID AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
					"	LEFT JOIN (SELECT\n" + 
					"		DISTINCT T1.DOC_NO,\n" + 
					"		T2.WH_ID \n" + 
					"	FROM\n" + 
					"		T_WMS_RECEIVE_DOC T1\n" + 
					"		LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON T2.RECEIVE_DOC_ID  = T1.ID) T3 ON T3.DOC_NO = T.CONNECT_DOC \n" + 
					"	LEFT JOIN (SELECT\n" + 
					"		DISTINCT T1.DOC_NO,\n" + 
					"		T2.WH_ID \n" + 
					"	FROM\n" + 
					"		T_QM_RECHECK_DOC T1\n" + 
					"		LEFT JOIN T_QM_RECHECK_DETAIL T2 ON T2.DOC_ID = T1.ID) T4 ON T4.DOC_NO = T.CONNECT_DOC \n" + 
					"	WHERE T.TEST_STEP = '1'\n" + 
					"		and T2.ERROR_CODE is not null and T2.ERROR_CODE <> ''\n" + 
					"		and T.DATA_AUTH = ?\n" + 
					"		and TO_CHAR(T2.TEST_TIME,'YYYY-MM-DD') = TO_CHAR(NOW() ,'YYYY-MM-DD')) A\n";
//					"	WHERE A.WH_ID = ? ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * IQC检验看板(即IQC看板)--IQC检验单信息
	 * 
	 * @param dataAuth
	 * @param warehouseId 
	 * @return
	 */
	public List<Map<String, Object>> checkIQCinfo(String dataAuth, String warehouseId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT A.*\n" + 
					"  FROM (SELECT COALESCE(T.CONNECT_DOC, ' ') AS CONNECT_DOC,\n" + 
					"               T2.VALUE AS TEST_STEP_NAME,\n" + 
					"               COALESCE(T.DOC_NO, ' ') AS DOC_NO,\n" + 
					"               T3.VALUE AS INSEPCT_GRADE_NAME,\n" + 
					"               T4.VALUE AS STATUS_NAME,\n" + 
					"               T5.ITEM_CODE,\n" + 
					"               COALESCE(TO_CHAR(T.SEND_END_TIME, 'YYYY-MM-DD HH24:MI:SS'), ' ') AS SEND_END_TIME,\n" + 
					"               COALESCE(T.SEND_QTY, 0) AS SEND_QTY,\n" + 
					"               COALESCE(T.PLAN_QTY, 0) AS PLAN_QTY,\n" + 
					"               T.IS_URGENT,\n" + 
					"               ROUND(COALESCE(LEAST(DECODE(T.PLAN_QTY,0,0,(T.REAL_QTY / T.PLAN_QTY) * 100),100),0),0) AS PERSEN,\n" + 
					"               COALESCE(T6.WH_ID, T7.WH_ID) AS WH_ID\n" + 
					"          FROM T_QM_INSPECT_INFO T\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\n" + 
					"                      FROM T_WMS_RECEIVE_DOC T1\n" + 
					"                      LEFT JOIN T_WMS_RECEIVE_DETAIL T2\n" + 
					"                        ON T2.RECEIVE_DOC_ID = T1.ID) T6\n" + 
					"            ON T6.DOC_NO = T.CONNECT_DOC\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\n" + 
					"                      FROM T_QM_RECHECK_DOC T1\n" + 
					"                      LEFT JOIN T_QM_RECHECK_DETAIL T2\n" + 
					"                        ON T2.DOC_ID = T1.ID) T7\n" + 
					"            ON T7.DOC_NO = T.CONNECT_DOC\n" + 
					"          LEFT JOIN SY_DICT_VAL T2\n" + 
					"            ON T.TEST_STEP = T2.CODE\n" + 
					"           AND T2.DICT_CODE = 'TEST_STEP'\n" + 
					"          LEFT JOIN SY_DICT_VAL T3\n" + 
					"            ON T.INSEPCT_GRADE = T3.CODE\n" + 
					"           AND T3.DICT_CODE = 'INSEPCT_GRADE'\n" + 
					"          LEFT JOIN SY_DICT_VAL T4\n" + 
					"            ON T.STATUS = T4.CODE\n" + 
					"           AND T4.DICT_CODE = 'QM_DOC_STATUS'\n" + 
					"          LEFT JOIN T_CO_ITEM T5\n" + 
					"            ON T.ITEM_CODE_ID = T5.ID\n" + 
					"         WHERE T.TEST_STEP = '1'\n" + 
					"		   AND T.DATA_AUTH = ?\n" + 
					"		   AND T.STATUS not in ('5','6')\n" + 
					"           AND T.CONNECT_DOC IS NOT NULL\n" + 
					"           ) A\n" + 
//					" WHERE A.WH_ID = ? " +
					 "ORDER BY SEND_END_TIME DESC";
		}else {
			sql = "SELECT A.* FROM \n" + 
					"(SELECT \r\n" + 
					"    COALESCE(T.CONNECT_DOC, ' ') AS CONNECT_DOC,\r\n" + 
					"    T2.VALUE AS TEST_STEP_NAME,\r\n" + 
					"    COALESCE(T.DOC_NO, ' ') AS DOC_NO,\r\n" + 
					"    T3.VALUE AS INSEPCT_GRADE_NAME,\r\n" + 
					"    T4.VALUE AS STATUS_NAME,\r\n" + 
					"    T5.ITEM_CODE,\r\n" + 
					"    COALESCE(TO_CHAR(T.SEND_END_TIME, 'YYYY-MM-DD HH24:MI:SS'), ' ') AS SEND_END_TIME,\r\n" + 
					"    COALESCE(T.SEND_QTY, 0) AS SEND_QTY,\r\n" + 
					"    COALESCE(T.PLAN_QTY, 0) AS PLAN_QTY,\r\n" + 
					"    T.IS_URGENT,\r\n" + 
					"    ROUND(COALESCE(LEAST(CASE WHEN T.PLAN_QTY = 0 THEN 0 ELSE (T.REAL_QTY / T.PLAN_QTY) * 100 END, 100), 0), 0) AS PERSEN, \r\n" + 
					"	COALESCE (T6.WH_ID, T7.WH_ID) AS WH_ID\n" + 
					"FROM \r\n" + 
					"    T_QM_INSPECT_INFO T\r\n" + 
					"LEFT JOIN (SELECT\n" + 
					"	DISTINCT T1.DOC_NO,\n" + 
					"	T2.WH_ID \n" + 
					"FROM\n" + 
					"	T_WMS_RECEIVE_DOC T1\n" + 
					"	LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON T2.RECEIVE_DOC_ID  = T1.ID) T6 ON T6.DOC_NO = T.CONNECT_DOC \n" + 
					"LEFT JOIN (SELECT\n" + 
					"	DISTINCT T1.DOC_NO,\n" + 
					"	T2.WH_ID \n" + 
					"FROM\n" + 
					"	T_QM_RECHECK_DOC T1\n" + 
					"	LEFT JOIN T_QM_RECHECK_DETAIL T2 ON T2.DOC_ID = T1.ID) T7 ON T7.DOC_NO = T.CONNECT_DOC \n" +
					"LEFT JOIN \r\n" + 
					"    SY_DICT_VAL T2 ON T.TEST_STEP = T2.CODE AND T2.DICT_CODE = 'TEST_STEP'\r\n" + 
					"LEFT JOIN \r\n" + 
					"    SY_DICT_VAL T3 ON T.INSEPCT_GRADE = T3.CODE AND T3.DICT_CODE = 'INSEPCT_GRADE'\r\n" + 
					"LEFT JOIN \r\n" + 
					"    SY_DICT_VAL T4 ON T.STATUS = T4.CODE AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"LEFT JOIN \r\n" + 
					"    T_CO_ITEM T5 ON T.ITEM_CODE_ID = T5.ID \r\n" + 
					"WHERE \r\n" + 
					"    T.TEST_STEP = '1'  AND T.STATUS not in ('5','6') AND T.CONNECT_DOC IS NOT NULL AND T.DATA_AUTH = ?\r\n" + 
					"    ) A "+
//					"WHEREA.WH_ID = ?"+
					" ORDER BY SEND_END_TIME DESC";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * IQC检验看板(即IQC看板)--七天合格率趋势
	 * 
	 * @param dataAuth
	 * @param warehouseId 
	 * @return
	 */
	public List<Map<String, Object>> sevenDayRateTrend(String dataAuth, String warehouseId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT\n" + 
					"	TEMP_A.TEMP_DATE,\n" + 
					"	ROUND(DECODE(TEMP_B.TOTAL_COUNT, 0, 0, to_number(TEMP_A.ACCEPT_COUNT) / to_number(TEMP_B.TOTAL_COUNT)), 4) * 100 AS PASS_RATE\n" + 
					"FROM\n" + 
					"	(\n" + 
					"	SELECT\n" + 
					"		C.TIME AS STATIS_DATE,\n" + 
					"		C.TEMP_DATE,\n" + 
					"		COALESCE(B.ACO_COUNT, 0) AS ACCEPT_COUNT\n" + 
					"	FROM\n" + 
					"		(\n" + 
					"		SELECT\n" + 
					"			TO_CHAR(TO_DATE(TO_CHAR(sysdate - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1, 'MM-DD') AS TIME,\n" + 
					"			TO_CHAR(TO_DATE(TO_CHAR(sysdate - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1, 'YYYY-MM-DD') AS TEMP_DATE\n" + 
					"		FROM\n" + 
					"			DUAL\n" + 
					"		CONNECT BY\n" + 
					"			ROWNUM <= TRUNC(TO_DATE(TO_CHAR(sysdate, 'YYYY-MM-DD'), 'YYYY/MM/DD') - TO_DATE(TO_CHAR(sysdate - 6, 'YYYY-MM-DD'), 'YYYY/MM/DD')) + 1\n" + 
					") C\n" + 
					"	LEFT JOIN (\n" + 
					"		SELECT\n" + 
					"			D.*\n" + 
					"		FROM\n" + 
					"			(SELECT\n" + 
					"				*\n" + 
					"			FROM\n" + 
					"				(SELECT\n" + 
					"					COUNT(T.DOC_NO) AS ACO_COUNT,\n" + 
					"					TO_CHAR(T.CREATE_TIME, 'MM-DD') AS STATIS_DATE\n" + 
					"				FROM\n" + 
					"					(SELECT T.*, COALESCE (T2.WH_ID,T3.WH_ID) AS WH_ID \n" + 
					"					 FROM T_QM_INSPECT_INFO T\n" + 
					"					 LEFT JOIN (\n" + 
					"						SELECT\n" + 
					"							DISTINCT T1.DOC_NO,\n" + 
					"							T2.WH_ID\n" + 
					"						FROM\n" + 
					"							T_WMS_RECEIVE_DOC T1\n" + 
					"						LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON\n" + 
					"							T2.RECEIVE_DOC_ID = T1.ID) T2 ON\n" + 
					"						T2.DOC_NO = T.CONNECT_DOC\n" + 
					"					LEFT JOIN (\n" + 
					"						SELECT\n" + 
					"							DISTINCT T1.DOC_NO,\n" + 
					"							T2.WH_ID\n" + 
					"						FROM\n" + 
					"							T_QM_RECHECK_DOC T1\n" + 
					"						LEFT JOIN T_QM_RECHECK_DETAIL T2 ON\n" + 
					"							T2.DOC_ID = T1.ID) T3 ON\n" + 
					"						T3.DOC_NO = T.CONNECT_DOC) T\n" + 
					"				LEFT JOIN T_CO_ITEM T2 ON\n" + 
					"					T.ITEM_CODE_ID = T2.ID\n" + 
					"					AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
					"				WHERE\n" + 
					"					1 = 1\n" + 
					"					AND (T.TEST_RESULT = '1'\n" + 
					"						OR T.REVIEW_RESULT = '1')\n" + 
					"					AND T.STATUS = '5'\n" + 
					"					AND T.TEST_STEP = '1'\n" + 
					"					AND T.CREATE_TIME IS NOT NULL\n" + 
					"					AND T.DATA_AUTH = ?\n" + 
					"					AND T.CREATE_TIME BETWEEN TO_DATE(TO_CHAR(sysdate - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD')\n" + 
					"						AND TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 23:59:59', 'YYYY-MM-DD HH24:MI:SS')\n" + 
//					"					AND T.WH_ID = ?\n" + 
					"				GROUP BY\n" + 
					"					TO_CHAR(T.CREATE_TIME, 'MM-DD')\n" + 
					"				ORDER BY\n" + 
					"					TO_CHAR(T.CREATE_TIME, 'MM-DD')\n" + 
					"				) T\n" + 
					"			) D\n" + 
					"		) B ON B.STATIS_DATE = C.TIME\n" + 
					") TEMP_A\n" + 
					"LEFT JOIN (\n" + 
					"	SELECT\n" + 
					"		C.TIME AS STATIS_DATE,\n" + 
					"		C.TEMP_DATE,\n" + 
					"		COALESCE(B.TOTAL_COUNT, 0) AS TOTAL_COUNT\n" + 
					"	FROM\n" + 
					"		(\n" + 
					"		SELECT\n" + 
					"			TO_CHAR(TO_DATE(TO_CHAR(sysdate - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1, 'MM-DD') AS TIME,\n" + 
					"			TO_CHAR(TO_DATE(TO_CHAR(sysdate - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1, 'MM-DD') AS TEMP_DATE\n" + 
					"		FROM\n" + 
					"			DUAL\n" + 
					"		CONNECT BY\n" + 
					"			ROWNUM <= TRUNC(TO_DATE(TO_CHAR(sysdate, 'YYYY-MM-DD'), 'YYYY/MM/DD') - TO_DATE(TO_CHAR(sysdate - 6, 'YYYY-MM-DD'), 'YYYY/MM/DD')) + 1\n" + 
					") C\n" + 
					"	LEFT JOIN (\n" + 
					"		SELECT\n" + 
					"			COUNT(T.DOC_NO) AS TOTAL_COUNT,\n" + 
					"			TO_CHAR(T.CREATE_TIME, 'MM-DD') AS STATIS_DATE\n" + 
					"		FROM\n" + 
					"			(SELECT T.*, COALESCE (T2.WH_ID,T3.WH_ID) AS WH_ID \n" + 
					"					 FROM T_QM_INSPECT_INFO T\n" + 
					"					 LEFT JOIN (\n" + 
					"						SELECT\n" + 
					"							DISTINCT T1.DOC_NO,\n" + 
					"							T2.WH_ID\n" + 
					"						FROM\n" + 
					"							T_WMS_RECEIVE_DOC T1\n" + 
					"						LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON\n" + 
					"							T2.RECEIVE_DOC_ID = T1.ID) T2 ON\n" + 
					"						T2.DOC_NO = T.CONNECT_DOC\n" + 
					"					LEFT JOIN (\n" + 
					"						SELECT\n" + 
					"							DISTINCT T1.DOC_NO,\n" + 
					"							T2.WH_ID\n" + 
					"						FROM\n" + 
					"							T_QM_RECHECK_DOC T1\n" + 
					"						LEFT JOIN T_QM_RECHECK_DETAIL T2 ON\n" + 
					"							T2.DOC_ID = T1.ID) T3 ON\n" + 
					"						T3.DOC_NO = T.CONNECT_DOC) T\n" + 
					"		LEFT JOIN T_CO_ITEM T2 ON\n" + 
					"			T.ITEM_CODE_ID = T2.ID\n" + 
					"			AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
					"		WHERE\n" + 
					"			1 = 1\n" + 
					"			AND T.STATUS = '5'\n" + 
					"			AND T.TEST_STEP = '1'\n" + 
					"			AND T.CREATE_TIME IS NOT NULL\n" + 
					"			AND T.DATA_AUTH = ?\n" + 
					"			AND T.CREATE_TIME BETWEEN TO_DATE(TO_CHAR(sysdate - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD')\n" + 
					"				AND TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 23:59:59', 'YYYY-MM-DD HH24:MI:SS')\n" + 
//					"			AND T.WH_ID = ?\n" + 
					"		GROUP BY\n" + 
					"			TO_CHAR(T.CREATE_TIME, 'MM-DD')\n" + 
					"		ORDER BY\n" + 
					"			TO_CHAR(T.CREATE_TIME, 'MM-DD')\n" + 
					") B ON\n" + 
					"		B.STATIS_DATE = C.TIME\n" + 
					") TEMP_B ON\n" + 
					"	TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE\n" + 
					"ORDER BY\n" + 
					"	TEMP_A.STATIS_DATE";
		} else {
						sql = "SELECT\n" + 
								"    TO_CHAR(TEMP_A.TEMP_DATE, 'YYYY-MM-DD') AS TEMP_DATE,\n" + 
								"    ROUND((CASE\n" + 
								"        WHEN TEMP_B.TOTAL_COUNT = 0 THEN 0\n" + 
								"        ELSE (TEMP_A.ACCEPT_COUNT::float / TEMP_B.TOTAL_COUNT) * 100\n" + 
								"    END)::numeric, 2) AS PASS_RATE\n" + 
								"FROM\n" + 
								"    (\n" + 
								"    SELECT\n" + 
								"        C.TIME AS STATIS_DATE,\n" + 
								"        C.TEMP_DATE,\n" + 
								"        COALESCE(B.ACO_COUNT, 0) AS ACCEPT_COUNT\n" + 
								"    FROM\n" + 
								"        (\n" + 
								"        SELECT\n" + 
								"            CURRENT_DATE + s AS TEMP_DATE,\n" + 
								"            TO_CHAR(CURRENT_DATE + s, 'MM-DD') AS TIME\n" + 
								"        FROM\n" + 
								"            generate_series(-6, 0, 1) AS s\n" + 
								"        ) C\n" + 
								"        LEFT JOIN (\n" + 
								"        SELECT\n" + 
								"            D.*\n" + 
								"        FROM\n" + 
								"            (\n" + 
								"            SELECT\n" + 
								"                *\n" + 
								"            FROM\n" + 
								"                (\n" + 
								"                SELECT\n" + 
								"                    COUNT(T.DOC_NO) AS ACO_COUNT,\n" +
								"                    TO_CHAR(T.CREATE_TIME, 'MM-DD') AS STATIS_DATE\n" + 
								"                FROM\n" + 
								"                (SELECT T.*, COALESCE (T2.WH_ID,T3.WH_ID) AS WH_ID \n" + 
								"					 FROM T_QM_INSPECT_INFO T\n" + 
								"					 LEFT JOIN (\n" + 
								"						SELECT\n" + 
								"							DISTINCT T1.DOC_NO,\n" + 
								"							T2.WH_ID\n" + 
								"						FROM\n" + 
								"							T_WMS_RECEIVE_DOC T1\n" + 
								"						LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON\n" + 
								"							T2.RECEIVE_DOC_ID = T1.ID) T2 ON\n" + 
								"						T2.DOC_NO = T.CONNECT_DOC\n" + 
								"					LEFT JOIN (\n" + 
								"						SELECT\n" + 
								"							DISTINCT T1.DOC_NO,\n" + 
								"							T2.WH_ID\n" + 
								"						FROM\n" + 
								"							T_QM_RECHECK_DOC T1\n" + 
								"						LEFT JOIN T_QM_RECHECK_DETAIL T2 ON\n" + 
								"							T2.DOC_ID = T1.ID) T3 ON\n" + 
								"						T3.DOC_NO = T.CONNECT_DOC) T\n" + 
								"                    LEFT JOIN T_CO_ITEM T2 ON\n" + 
								"                        T.ITEM_CODE_ID = T2.ID\n" + 
								"                        AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
								"                WHERE\n" + 
								"                    1 = 1\n" + 
								"                    AND (T.TEST_RESULT = '1' OR T.REVIEW_RESULT = '1')\n" + 
								"                    AND T.STATUS = '5'\n" + 
								"                    AND T.TEST_STEP = '1'\n" + 
								"                    AND T.CREATE_TIME IS NOT NULL\n" + 
								"                    AND T.DATA_AUTH = ? \n" + 
								"                    AND T.CREATE_TIME BETWEEN TO_DATE(TO_CHAR(NOW() - INTERVAL '6 DAY', 'YYYY-MM-DD'), 'YYYY-MM-DD')\n" + 
								"                        AND TO_DATE(TO_CHAR(NOW() + INTERVAL '1 DAY', 'YYYY-MM-DD'), 'YYYY-MM-DD')\n" + 
//								"                    AND T.WH_ID = ? \n" + 
								"                GROUP BY\n" + 
								"                    TO_CHAR(T.CREATE_TIME, 'MM-DD')\n" +
								"                ORDER BY\n" + 
								"                    TO_CHAR(T.CREATE_TIME, 'MM-DD')\n" + 
								"                ) T\n" + 
								"            ) D\n" + 
								"        ) B ON\n" + 
								"            B.STATIS_DATE = C.TIME\n" + 
								"    ) TEMP_A\n" + 
								"    LEFT JOIN (\n" + 
								"    SELECT\n" + 
								"        C.TIME AS STATIS_DATE,\n" + 
								"        C.TEMP_DATE,\n" + 
								"        COALESCE(B.TOTAL_COUNT, 0) AS TOTAL_COUNT\n" + 
								"    FROM\n" + 
								"        (\n" + 
								"        SELECT\n" + 
								"            CURRENT_DATE + s AS TEMP_DATE,\n" + 
								"            TO_CHAR(CURRENT_DATE + s, 'MM-DD') AS TIME\n" + 
								"        FROM\n" + 
								"            generate_series(-6, 0, 1) AS s\n" + 
								"        ) C\n" + 
								"        LEFT JOIN (\n" + 
								"        SELECT\n" + 
								"            COUNT(T.DOC_NO) AS TOTAL_COUNT,\n" + 
								"            TO_CHAR(T.CREATE_TIME, 'MM-DD') AS STATIS_DATE\n" + 
								"        FROM\n" + 
								"        (SELECT T.*, COALESCE (T2.WH_ID,T3.WH_ID) AS WH_ID \n" + 
								"					 FROM T_QM_INSPECT_INFO T\n" + 
								"					 LEFT JOIN (\n" + 
								"						SELECT\n" + 
								"							DISTINCT T1.DOC_NO,\n" + 
								"							T2.WH_ID\n" + 
								"						FROM\n" + 
								"							T_WMS_RECEIVE_DOC T1\n" + 
								"						LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON\n" + 
								"							T2.RECEIVE_DOC_ID = T1.ID) T2 ON\n" + 
								"						T2.DOC_NO = T.CONNECT_DOC\n" + 
								"					LEFT JOIN (\n" + 
								"						SELECT\n" + 
								"							DISTINCT T1.DOC_NO,\n" + 
								"							T2.WH_ID\n" + 
								"						FROM\n" + 
								"							T_QM_RECHECK_DOC T1\n" + 
								"						LEFT JOIN T_QM_RECHECK_DETAIL T2 ON\n" + 
								"							T2.DOC_ID = T1.ID) T3 ON\n" + 
								"						T3.DOC_NO = T.CONNECT_DOC) T\n" + 
								"            LEFT JOIN T_CO_ITEM T2 ON\n" + 
								"                T.ITEM_CODE_ID = T2.ID\n" + 
								"                AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
								"        WHERE\n" + 
								"            1 = 1\n" + 
								"            AND T.STATUS = '5'\n" + 
								"            AND T.TEST_STEP = '1'\n" + 
								"            AND T.CREATE_TIME IS NOT NULL\n" + 
								"            AND T.DATA_AUTH = ? \n" + 
								"            AND T.CREATE_TIME BETWEEN TO_DATE(TO_CHAR(NOW() - INTERVAL '6 DAY', 'YYYY-MM-DD'), 'YYYY-MM-DD')\n" + 
								"                AND TO_DATE(TO_CHAR(NOW() + INTERVAL '1 DAY', 'YYYY-MM-DD'), 'YYYY-MM-DD')\n" + 
//								"            AND T.WH_ID = ? \n" + 
								"        GROUP BY\n" + 
								"            TO_CHAR(T.CREATE_TIME, 'MM-DD')\n" + 
								"        ORDER BY\n" + 
								"            TO_CHAR(T.CREATE_TIME, 'MM-DD')\n" + 
								"        ) B ON\n" + 
								"            B.STATIS_DATE = C.TIME\n" + 
								"    ) TEMP_B ON\n" + 
								"        TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE\n" + 
								"ORDER BY\n" + 
								"    TEMP_A.STATIS_DATE";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { dataAuth,dataAuth});
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * IQC检验看板(即IQC看板)--七天样本不良率
	 * 
	 * @param dataAuth
	 * @param warehouseId 
	 * @return
	 */
	public List<Map<String, Object>> sampleDefectRate(String dataAuth, String warehouseId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT TEMP_A.TEMP_DATE,\n" + 
					"       TEMP_B.TOTAL_COUNT,\n" + 
					"       TEMP_A.NG_COUNT,\n" + 
					"       ROUND(CASE WHEN DECODE(TEMP_B.TOTAL_COUNT, 0, 0, to_number((TEMP_A.NG_COUNT)) / to_number(TEMP_B.TOTAL_COUNT)) > 0 AND\n" + 
					"                      DECODE(TEMP_B.TOTAL_COUNT, 0, 0, to_number((TEMP_A.NG_COUNT)) / to_number(TEMP_B.TOTAL_COUNT)) < 0.0001 THEN 0.0001 ELSE\n" + 
					"                  DECODE(TEMP_B.TOTAL_COUNT, 0, 0, to_number((TEMP_A.NG_COUNT)) / to_number(TEMP_B.TOTAL_COUNT)) END, 4) * 100 AS BAD_RATE\n" + 
					"  FROM (SELECT C.TIME AS STATIS_DATE, C.TEMP_DATE, COALESCE(B.NG_COUNT, 0) AS NG_COUNT\n" + 
					"          FROM (SELECT TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') +  ROWNUM - 1, 'MM-DD') AS TIME,\n" + 
					"                       TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1, 'YYYY-MM-DD') AS TEMP_DATE\n" + 
					"                  FROM DUAL\n" + 
					"                CONNECT BY ROWNUM <= TRUNC(TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD'), 'YYYY/MM/DD') - TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY/MM/DD')) + 1) C\n" + 
					"          LEFT JOIN (SELECT D.*\n" + 
					"                      FROM (SELECT *\n" + 
					"                              FROM (SELECT SUM(T3.ERROR_QTY) AS ACO_COUNT,\n" + 
					"                                           T3.TEST_RESULT,\n" + 
					"                                           TO_CHAR(T3.TEST_TIME, 'MM-DD') AS STATIS_DATE\n" + 
					"                                      FROM T_QM_INSPECT_PARENT_INFO T3\n" + 
					"                                      LEFT JOIN (SELECT T.*,\n" + 
					"                                                       COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\n" + 
					"                                                  FROM T_QM_INSPECT_INFO T\n" + 
					"                                                  LEFT JOIN (SELECT DISTINCT T1.DOC_NO,\n" + 
					"                                                                            T2.WH_ID\n" + 
					"                                                              FROM T_WMS_RECEIVE_DOC T1\n" + 
					"                                                              LEFT JOIN T_WMS_RECEIVE_DETAIL T2\n" + 
					"                                                                ON T2.RECEIVE_DOC_ID = T1.ID) T2\n" + 
					"                                                    ON T2.DOC_NO = T.CONNECT_DOC\n" + 
					"                                                  LEFT JOIN (SELECT DISTINCT T1.DOC_NO,\n" + 
					"                                                                            T2.WH_ID\n" + 
					"                                                              FROM T_QM_RECHECK_DOC T1\n" + 
					"                                                              LEFT JOIN T_QM_RECHECK_DETAIL T2\n" + 
					"                                                                ON T2.DOC_ID = T1.ID) T3\n" + 
					"                                                    ON T3.DOC_NO = T.CONNECT_DOC) T\n" + 
					"                                        ON T.ID = T3.DOC_ID\n" + 
					"                                       AND T.DATA_AUTH = T3.DATA_AUTH\n" + 
					"                                      LEFT JOIN T_CO_ITEM T2\n" + 
					"                                        ON T.ITEM_CODE_ID = T2.ID\n" + 
					"                                       AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
					"                                     WHERE T3.TEST_RESULT = '2'\n" + 
					"                                       AND T.STATUS = '5'\n" + 
					"                                       AND T.TEST_STEP = '1'\n" + 
					"                                       AND T.AUDIT_TIME IS NOT NULL\n" + 
					"                                       AND T.DATA_AUTH = ?\n" + 
					"                                       AND T.AUDIT_TIME BETWEEN\n" + 
					"                                           TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),\n" + 
					"                                                   'YYYY-MM-DD') AND\n" + 
					"                                           TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') ||\n" + 
					"                                                   ' 23:59:59',\n" + 
					"                                                   'YYYY-MM-DD HH24:MI:SS')\n" + 
//					"                                       AND T.WH_ID = ?\n" + 
					"                                     GROUP BY TO_CHAR(T3.TEST_TIME, 'MM-DD'), T3.TEST_RESULT\n" + 
					"                                     ORDER BY TO_CHAR(T3.TEST_TIME, 'MM-DD')) T\n" + 
					"                            PIVOT(SUM(ACO_COUNT)\n" + 
					"                               FOR TEST_RESULT IN('1' AS OK_COUNT, '2' AS NG_COUNT))) D) B\n" + 
					"            ON B.STATIS_DATE = C.TIME) TEMP_A\n" + 
					"  LEFT JOIN (SELECT C.TIME AS STATIS_DATE,\n" + 
					"                    C.TEMP_DATE,\n" + 
					"                    COALESCE(B.TOTAL_COUNT, 0) AS TOTAL_COUNT\n" + 
					"               FROM (SELECT TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),\n" + 
					"                                            'YYYY-MM-DD') + ROWNUM - 1,\n" + 
					"                                    'MM-DD') AS TIME,\n" + 
					"                            TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),\n" + 
					"                                            'YYYY-MM-DD') + ROWNUM - 1,\n" + 
					"                                    'MM-DD') AS TEMP_DATE\n" + 
					"                       FROM DUAL\n" + 
					"                     CONNECT BY ROWNUM <=\n" + 
					"                                TRUNC(TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD'), 'YYYY/MM/DD') -\n" + 
					"                                      TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),\n" + 
					"                                              'YYYY/MM/DD')) + 1) C\n" + 
					"               LEFT JOIN (SELECT SUM(T3.ERROR_QTY) AS TOTAL_COUNT,\n" + 
					"                                TO_CHAR(T3.TEST_TIME, 'MM-DD') AS STATIS_DATE\n" + 
					"                           FROM T_QM_INSPECT_PARENT_INFO T3\n" + 
					"                           LEFT JOIN (SELECT T.*, COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\n" + 
					"                                       FROM T_QM_INSPECT_INFO T\n" + 
					"                                       LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\n" + 
					"                                                   FROM T_WMS_RECEIVE_DOC T1\n" + 
					"                                                   LEFT JOIN T_WMS_RECEIVE_DETAIL T2\n" + 
					"                                                     ON T2.RECEIVE_DOC_ID = T1.ID) T2\n" + 
					"                                         ON T2.DOC_NO = T.CONNECT_DOC\n" + 
					"                                       LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\n" + 
					"                                                   FROM T_QM_RECHECK_DOC T1\n" + 
					"                                                   LEFT JOIN T_QM_RECHECK_DETAIL T2\n" + 
					"                                                     ON T2.DOC_ID = T1.ID) T3\n" + 
					"                                         ON T3.DOC_NO = T.CONNECT_DOC) T\n" + 
					"                             ON T.ID = T3.DOC_ID\n" + 
					"                            AND T.DATA_AUTH = T3.DATA_AUTH\n" + 
					"                           LEFT JOIN T_CO_ITEM T2\n" + 
					"                             ON T.ITEM_CODE_ID = T2.ID\n" + 
					"                            AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
					"                          WHERE 1 = 1\n" + 
					"                            AND T.TEST_RESULT IS NOT NULL\n" + 
					"                            AND T.STATUS = '5'\n" + 
					"                            AND T.TEST_STEP = '1'\n" + 
					"                            AND T.CREATE_TIME IS NOT NULL\n" + 
					"                            AND T.DATA_AUTH = ?\n" + 
					"                            AND T.CREATE_TIME BETWEEN\n" + 
					"                                TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') AND\n" + 
					"                                TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 23:59:59',\n" + 
					"                                        'YYYY-MM-DD HH24:MI:SS')\n" + 
//					"                            AND T.WH_ID = ?\n" + 
					"                          GROUP BY TO_CHAR(T3.TEST_TIME, 'MM-DD')\n" + 
					"                          ORDER BY TO_CHAR(T3.TEST_TIME, 'MM-DD')) B\n" + 
					"                 ON B.STATIS_DATE = C.TIME) TEMP_B\n" + 
					"    ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE\n" + 
					" ORDER BY TEMP_A.STATIS_DATE\n" + 
					"";
		} else {
			sql = "SELECT TEMP_A.TEMP_DATE, TEMP_B.TOTAL_COUNT, TEMP_A.NG_COUNT,\n" + 
					"       ROUND(CASE WHEN TEMP_B.TOTAL_COUNT = 0 THEN  0  ELSE (TEMP_A.NG_COUNT) / TEMP_B.TOTAL_COUNT END, 4) * 100 AS BAD_RATE\n" + 
					"  FROM (SELECT C.TIME AS STATIS_DATE, C.TEMP_DATE, COALESCE(B.OK_COUNT, 0) AS OK_COUNT, COALESCE(B.NG_COUNT, 0) AS NG_COUNT\n" + 
					"          FROM (SELECT TO_CHAR(CURRENT_DATE + S, 'MM-DD') AS TIME, TO_CHAR(CURRENT_DATE + S, 'YYYY-MM-DD') AS TEMP_DATE\n" + 
					"                  FROM GENERATE_SERIES(-6, 0, 1) AS S) C\n" + 
					"          LEFT JOIN (SELECT D.*\n" + 
					"                      FROM (SELECT T.STATIS_DATE,\n" + 
					"                                   SUM(CASE WHEN T.TEST_RESULT = '1' THEN  T.ACO_COUNT ELSE 0 END) AS OK_COUNT,\n" + 
					"                                   SUM(CASE WHEN T.TEST_RESULT = '2' THEN T.ACO_COUNT ELSE 0 END) AS NG_COUNT\n" + 
					"                              FROM (SELECT SUM(T3.ERROR_QTY) AS ACO_COUNT, T3.TEST_RESULT, TO_CHAR( T.AUDIT_TIME, 'MM-DD') AS STATIS_DATE\n" + 
					"                                      FROM T_QM_INSPECT_PARENT_INFO T3\n" + 
					"                                      LEFT JOIN (SELECT T.*, COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\n" + 
					"                                                  FROM T_QM_INSPECT_INFO T\n" + 
					"                                                  LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\n" + 
					"                                                              FROM T_WMS_RECEIVE_DOC T1\n" + 
					"                                                              LEFT JOIN T_WMS_RECEIVE_DETAIL T2\n" + 
					"                                                                ON T2.RECEIVE_DOC_ID = T1.ID) T2\n" + 
					"                                                    ON T2.DOC_NO = T.CONNECT_DOC\n" + 
					"                                                  LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\n" + 
					"                                                              FROM T_QM_RECHECK_DOC T1\n" + 
					"                                                              LEFT JOIN T_QM_RECHECK_DETAIL T2\n" + 
					"                                                                ON T2.DOC_ID = T1.ID) T3\n" + 
					"                                                    ON T3.DOC_NO = T.CONNECT_DOC) T\n" + 
					"                                        ON T.ID = T3.DOC_ID\n" + 
					"                                       AND T.DATA_AUTH = T3.DATA_AUTH\n" + 
					"                                      LEFT JOIN T_CO_ITEM T2\n" + 
					"                                        ON T.ITEM_CODE_ID = T2.ID\n" + 
					"                                       AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
					"                                     WHERE T3.TEST_RESULT IN ('1', '2')\n" + 
					"                                       AND T.STATUS = '5'\n" + 
					"                                       AND T.TEST_STEP = '1'\n" + 
					"                                       AND  T.AUDIT_TIME IS NOT NULL\n" + 
					"                                       AND T.DATA_AUTH = ?\n" + 
					"                                       AND  T.AUDIT_TIME BETWEEN\n" + 
					"                                           TO_DATE(TO_CHAR(NOW() - INTERVAL '6 DAY', 'YYYY-MM-DD'), 'YYYY-MM-DD') AND\n" + 
					"                                           TO_DATE(TO_CHAR(NOW() + INTERVAL '1 DAY', 'YYYY-MM-DD'), 'YYYY-MM-DD')\n" + 
//					"                                       AND T.WH_ID = ?\n" + 
					"                                     GROUP BY TO_CHAR( T.AUDIT_TIME, 'MM-DD'), T3.TEST_RESULT\n" + 
					"                                     ORDER BY TO_CHAR( T.AUDIT_TIME, 'MM-DD')) T\n" + 
					"                             GROUP BY STATIS_DATE) D) B\n" + 
					"            ON B.STATIS_DATE = C.TIME) TEMP_A\n" + 
					"  LEFT JOIN (SELECT C.TIME AS STATIS_DATE, C.TEMP_DATE, COALESCE(B.TOTAL_COUNT, 0) AS TOTAL_COUNT\n" + 
					"               FROM (SELECT TO_CHAR(CURRENT_DATE + S.A, 'MM-DD') AS TIME, TO_CHAR(CURRENT_DATE + S.A, 'YYYY-MM-DD') AS TEMP_DATE\n" + 
					"                       FROM GENERATE_SERIES(-6, 0, 1) AS S(A)) C\n" + 
					"               LEFT JOIN (SELECT SUM(T3.TEST_QTY) AS TOTAL_COUNT, TO_CHAR( T3.TEST_TIME, 'MM-DD') AS STATIS_DATE\n" + 
					"                           FROM T_QM_INSPECT_PARENT_INFO T3\n" + 
					"                           LEFT JOIN (SELECT T.*, COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\n" + 
					"                                       FROM T_QM_INSPECT_INFO T\n" + 
					"                                       LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\n" + 
					"                                                   FROM T_WMS_RECEIVE_DOC T1\n" + 
					"                                                   LEFT JOIN T_WMS_RECEIVE_DETAIL T2\n" + 
					"                                                     ON T2.RECEIVE_DOC_ID = T1.ID) T2\n" + 
					"                                         ON T2.DOC_NO = T.CONNECT_DOC\n" + 
					"                                       LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\n" + 
					"                                                   FROM T_QM_RECHECK_DOC T1\n" + 
					"                                                   LEFT JOIN T_QM_RECHECK_DETAIL T2\n" + 
					"                                                     ON T2.DOC_ID = T1.ID) T3\n" + 
					"                                         ON T3.DOC_NO = T.CONNECT_DOC) T\n" + 
					"                             ON T.ID = T3.DOC_ID\n" + 
					"                            AND T.DATA_AUTH = T3.DATA_AUTH\n" + 
					"                           LEFT JOIN T_CO_ITEM T2\n" + 
					"                             ON T.ITEM_CODE_ID = T2.ID\n" + 
					"                            AND T.DATA_AUTH = T2.DATA_AUTH\n" + 
					"                          WHERE  T.TEST_RESULT IS NOT NULL\n" + 
					"                            AND T.STATUS = '5'\n" + 
					"                            AND T.TEST_STEP = '1'\n" + 
					"                            AND  T.CREATE_TIME IS NOT NULL\n" + 
					"                            AND T.DATA_AUTH = ?\n" + 
					"                            AND  T.CREATE_TIME BETWEEN\n" + 
					"                                TO_DATE(TO_CHAR(NOW() - INTERVAL '6 DAY', 'YYYY-MM-DD'), 'YYYY-MM-DD') AND\n" + 
					"                                TO_DATE(TO_CHAR(NOW() + INTERVAL '1 DAY', 'YYYY-MM-DD'), 'YYYY-MM-DD')\n" + 
//					"                            AND T.WH_ID = ?\n" + 
					"                          GROUP BY TO_CHAR( T3.TEST_TIME, 'MM-DD')\n" + 
					"                          ORDER BY TO_CHAR( T3.TEST_TIME, 'MM-DD')) B\n" + 
					"                 ON B.STATIS_DATE = C.TIME) TEMP_B\n" + 
					"    ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE\n" + 
					" ORDER BY TEMP_A.STATIS_DATE";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { dataAuth, dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * IQC检验看板(即IQC看板)--当天检验单汇总
	 * 
	 * @param dataAuth
	 * @param warehouseId 
	 * @return
	 */
	public List<Map<String, Object>> dayInspectionList(String dataAuth, String warehouseId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {

			sql = "SELECT \n" + 
					"	T4.VALUE AS STATUS_NAME,\n" + 
					"	A.ACO_COUNT AS PART_RATE\n" + 
					"FROM\n" + 
					"	(\n" + 
					"	SELECT\n" + 
					"		COUNT(B.STATUS) AS ACO_COUNT,\n" + 
					"		B.STATUS\n" + 
					"	FROM\n" + 
					"		(\n" + 
					"		SELECT\n" + 
					"			T.STATUS,\n" + 
					"			COALESCE (T2.WH_ID,\n" + 
					"			T3.WH_ID) AS WH_ID\n" + 
					"		FROM\n" + 
					"			T_QM_INSPECT_INFO T\n" + 
					"		LEFT JOIN (\n" + 
					"			SELECT\n" + 
					"				DISTINCT T1.DOC_NO,\n" + 
					"				T2.WH_ID\n" + 
					"			FROM\n" + 
					"				T_WMS_RECEIVE_DOC T1\n" + 
					"			LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON\n" + 
					"				T2.RECEIVE_DOC_ID = T1.ID) T2 ON\n" + 
					"			T2.DOC_NO = T.CONNECT_DOC\n" + 
					"		LEFT JOIN (\n" + 
					"			SELECT\n" + 
					"				DISTINCT T1.DOC_NO,\n" + 
					"				T2.WH_ID\n" + 
					"			FROM\n" + 
					"				T_QM_RECHECK_DOC T1\n" + 
					"			LEFT JOIN T_QM_RECHECK_DETAIL T2 ON\n" + 
					"				T2.DOC_ID = T1.ID) T3 ON\n" + 
					"			T3.DOC_NO = T.CONNECT_DOC\n" + 
					"		WHERE\n" + 
					"			T.TEST_STEP = '1'\n" + 
					"			AND TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') = TO_CHAR(sysdate, 'YYYY-MM-DD')\n" + 
					"			AND T.DATA_AUTH = ?) B\n" + 
//					"	WHERE\n" + 
//					"		B.WH_ID = ?\n" + 
					"	GROUP BY\n" + 
					"		B.STATUS) A\n" + 
					"LEFT JOIN\n" + 
					"SY_DICT_VAL T4 ON\n" + 
					"	A.STATUS = T4.CODE\n" + 
					"	AND T4.DICT_CODE = 'QM_DOC_STATUS'";
		} else {
			sql = "SELECT \n" + 
					"	T4.VALUE AS STATUS_NAME,\n" + 
					"	A.ACO_COUNT AS PART_RATE\n" + 
					"FROM\n" + 
					"	(\n" + 
					"	SELECT\n" + 
					"		COUNT(B.STATUS) AS ACO_COUNT,\n" + 
					"		B.STATUS\n" + 
					"	FROM\n" + 
					"		(\n" + 
					"		SELECT\n" + 
					"			T.STATUS,\n" + 
					"			COALESCE (T2.WH_ID,\n" + 
					"			T3.WH_ID) AS WH_ID\n" + 
					"		FROM\n" + 
					"			T_QM_INSPECT_INFO T\n" + 
					"		LEFT JOIN (\n" + 
					"			SELECT\n" + 
					"				DISTINCT T1.DOC_NO,\n" + 
					"				T2.WH_ID\n" + 
					"			FROM\n" + 
					"				T_WMS_RECEIVE_DOC T1\n" + 
					"			LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON\n" + 
					"				T2.RECEIVE_DOC_ID = T1.ID) T2 ON\n" + 
					"			T2.DOC_NO = T.CONNECT_DOC\n" + 
					"		LEFT JOIN (\n" + 
					"			SELECT\n" + 
					"				DISTINCT T1.DOC_NO,\n" + 
					"				T2.WH_ID\n" + 
					"			FROM\n" + 
					"				T_QM_RECHECK_DOC T1\n" + 
					"			LEFT JOIN T_QM_RECHECK_DETAIL T2 ON\n" + 
					"				T2.DOC_ID = T1.ID) T3 ON\n" + 
					"			T3.DOC_NO = T.CONNECT_DOC\n" + 
					"		WHERE\n" + 
					"			T.TEST_STEP = '1'\n" + 
					"			AND TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD') = TO_CHAR(NOW(),'YYYY-MM-DD') \n" + 
					"			AND T.DATA_AUTH = ?) B\n" + 
//					"	WHERE\n" + 
//					"		B.WH_ID = ?\n" + 
					"	GROUP BY\n" + 
					"		B.STATUS) A\n" + 
					"LEFT JOIN\n" + 
					"SY_DICT_VAL T4 ON\n" + 
					"	A.STATUS = T4.CODE\n" + 
					"	AND T4.DICT_CODE = 'QM_DOC_STATUS'";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { dataAuth});
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}