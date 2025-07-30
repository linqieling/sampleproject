package moredev.datacenter.kbcode.iqccode.dao.impl;

import java.util.List;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.kbcode.iqccode.dao.IqcKbDao;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcBadRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcConsumeTime;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcDocInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcErrorInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcPassRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcTodaySum;

public class IqcKbDaoImpl implements IqcKbDao{
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public List<KbIqcDocInfo> getKbIqcDocInfo() {
		// TODO Auto-generated method stub
		
		return daoSupport.findAll(KbIqcDocInfo.class);
	}

	@Override
	public void deleteKbIqcDocInfo(List<KbIqcDocInfo> kbIqcDocInfoList) {
		// TODO Auto-generated method stub
		 daoSupport.deleteBatch(kbIqcDocInfoList);
	}

	@Override
	public List<KbIqcDocInfo> getKbIqcDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT CONNECT_DOC,TEST_STEP_NAME,DOC_NO,INSEPCT_GRADE_NAME,STATUS_NAME,ITEM_CODE,ITEM_NAME,ITEM_SPEC,SEND_END_TIME,\r\n" +
					"       SEND_QTY,PLAN_QTY,IS_URGENT,PERSEN\r\n" + 
					"  FROM (SELECT COALESCE(T.CONNECT_DOC, '') AS CONNECT_DOC,\r\n" + 
					"               T2.VALUE AS TEST_STEP_NAME,\r\n" + 
					"               COALESCE(T.DOC_NO, '') AS DOC_NO,\r\n" + 
					"               T3.VALUE AS INSEPCT_GRADE_NAME,\r\n" + 
					"               T4.VALUE AS STATUS_NAME,\r\n" + 
					"               T5.ITEM_CODE,T5.ITEM_NAME,T5.ITEM_SPEC,\r\n" +
					"               COALESCE(TO_CHAR(T.SEND_END_TIME, 'YYYY-MM-DD HH24:MI:SS'), '') AS SEND_END_TIME,\r\n" + 
					"               COALESCE(T.SEND_QTY, 0) AS SEND_QTY,\r\n" + 
					"               COALESCE(T.PLAN_QTY, 0) AS PLAN_QTY,\r\n" + 
					"               T.IS_URGENT,\r\n" + 
					"               ROUND(COALESCE(LEAST(DECODE(T.PLAN_QTY,0,0,(T.REAL_QTY / T.PLAN_QTY) * 100),100),0),0) AS PERSEN,\r\n" + 
					"               COALESCE(T6.WH_ID, T7.WH_ID) AS AREA_ID\r\n" + 
					"          FROM T_QM_INSPECT_INFO T\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                      LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                        ON T2.RECEIVE_DOC_ID = T1.ID) T6\r\n" + 
					"            ON T6.DOC_NO = T.CONNECT_DOC\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                      LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                        ON T2.DOC_ID = T1.ID) T7\r\n" + 
					"            ON T7.DOC_NO = T.CONNECT_DOC\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T2\r\n" + 
					"            ON T.TEST_STEP = T2.CODE\r\n" + 
					"           AND T2.DICT_CODE = 'TEST_STEP'\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T3\r\n" + 
					"            ON T.INSEPCT_GRADE = T3.CODE\r\n" + 
					"           AND T3.DICT_CODE = 'INSEPCT_GRADE'\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"            ON T.STATUS = T4.CODE\r\n" + 
					"           AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"          LEFT JOIN T_CO_ITEM T5\r\n" + 
					"            ON T.ITEM_CODE_ID = T5.ID\r\n" + 
					"         WHERE T.TEST_STEP = '1'\r\n" + 
					"           AND T.DATA_AUTH = ?\r\n" + 
					"           AND T.STATUS NOT IN ('5', '6','7','9')\r\n" + 
					"           AND T.CONNECT_DOC IS NOT NULL) A\r\n" + 
	//				" WHERE A.AREA_ID = ?\r\n" + 
					" ORDER BY SEND_END_TIME DESC\r\n";
		} else {
			sql = "SELECT CONNECT_DOC,TEST_STEP_NAME,DOC_NO,INSEPCT_GRADE_NAME,STATUS_NAME,ITEM_CODE,ITEM_NAME,ITEM_SPEC,SEND_END_TIME,\r\n" +
					"       SEND_QTY,PLAN_QTY,IS_URGENT,PERSEN\r\n" + 
					"  FROM (SELECT COALESCE(T.CONNECT_DOC, '') AS CONNECT_DOC,\r\n" + 
					"               T2.VALUE AS TEST_STEP_NAME,\r\n" + 
					"               COALESCE(T.DOC_NO, '') AS DOC_NO,\r\n" + 
					"               T3.VALUE AS INSEPCT_GRADE_NAME,\r\n" + 
					"               T4.VALUE AS STATUS_NAME,\r\n" + 
					"               T5.ITEM_CODE,T5.ITEM_NAME,T5.ITEM_SPEC,\r\n" +
					"               COALESCE(TO_CHAR(T.SEND_END_TIME, 'YYYY-MM-DD HH24:MI:SS'), '') AS SEND_END_TIME,\r\n" + 
					"               COALESCE(T.SEND_QTY, 0) AS SEND_QTY,\r\n" + 
					"               COALESCE(T.PLAN_QTY, 0) AS PLAN_QTY,\r\n" + 
					"               T.IS_URGENT,\r\n" + 
					"               ROUND(COALESCE(LEAST(CASE WHEN T.PLAN_QTY = 0 THEN 0 ELSE (T.REAL_QTY / T.PLAN_QTY) * 100 END, 100), 0), 0) AS PERSEN,\r\n" + 
					"               COALESCE(T6.WH_ID, T7.WH_ID) AS AREA_ID\r\n" + 
					"          FROM T_QM_INSPECT_INFO T\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                      LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                        ON T2.RECEIVE_DOC_ID = T1.ID) T6\r\n" + 
					"            ON T6.DOC_NO = T.CONNECT_DOC\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                      LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                        ON T2.DOC_ID = T1.ID) T7\r\n" + 
					"            ON T7.DOC_NO = T.CONNECT_DOC\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T2\r\n" + 
					"            ON T.TEST_STEP = T2.CODE\r\n" + 
					"           AND T2.DICT_CODE = 'TEST_STEP'\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T3\r\n" + 
					"            ON T.INSEPCT_GRADE = T3.CODE\r\n" + 
					"           AND T3.DICT_CODE = 'INSEPCT_GRADE'\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"            ON T.STATUS = T4.CODE\r\n" + 
					"           AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"          LEFT JOIN T_CO_ITEM T5\r\n" + 
					"            ON T.ITEM_CODE_ID = T5.ID\r\n" + 
					"         WHERE T.TEST_STEP = '1'\r\n" + 
					"           AND T.DATA_AUTH = ? \r\n" + 
					"           AND T.STATUS NOT IN ('5', '6','7','9')\r\n" + 
					"           AND T.CONNECT_DOC IS NOT NULL) A\r\n" + 
			//		" WHERE A.AREA_ID = ?\r\n" + 
					" ORDER BY SEND_END_TIME DESC\r\n" + 
					"";
		}
		List<KbIqcDocInfo> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth },KbIqcDocInfo.class);
		return list;
	}

	@Override
	public void addKbIqcDocInfo(List<KbIqcDocInfo> kbIqcDocInfo) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbIqcDocInfo);
	}

	@Override
	public List<KbIqcConsumeTime> getKbIqcConsumeTime() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbIqcConsumeTime.class);
	}

	@Override
	public void deleteKbIqcConsumeTime(List<KbIqcConsumeTime> kbIqcConsumeTimeList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbIqcConsumeTimeList);
	}

	@Override
	public List<KbIqcConsumeTime> getKbIqcConsumeTimeByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT A.DOC_NO DATA_NAME, A.CONSUME_TIME DATA_VALUE,A.WH_ID AREA_ID\r\n" + 
					"  FROM (SELECT T.DOC_NO,\r\n" + 
					"               ROUND(((CASE WHEN T.TEST_END_TIME IS NULL THEN SYSDATE ELSE T.TEST_END_TIME END) - T.TEST_START_TIME) * 24, 2) AS CONSUME_TIME,\r\n" + 
					"               COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\r\n" + 
					"          FROM T_QM_INSPECT_INFO T\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                      LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                        ON T2.RECEIVE_DOC_ID = T1.ID) T2\r\n" + 
					"            ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                      LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                        ON T2.DOC_ID = T1.ID) T3\r\n" + 
					"            ON T3.DOC_NO = T.CONNECT_DOC\r\n" + 
					"         WHERE  T.TEST_STEP = '1'\r\n" + 
					"           AND T.TEST_START_TIME IS NOT NULL\r\n" + 
					"           AND T.TEST_START_TIME >= trunc(sysdate)\r\n" + 
					"           AND T.TEST_START_TIME < trunc(sysdate)+1\r\n" + 
					"           AND T.DATA_AUTH =?) A\r\n" + 
				//	" WHERE A.WH_ID = ?\r\n" + 
					" ORDER BY CONSUME_TIME DESC\r\n" + 
					" FETCH FIRST 5 ROWS ONLY\r\n" ;
		} else {
			sql = "SELECT A.DOC_NO DATA_NAME, A.CONSUME_TIME DATA_VALUE,A.WH_ID AREA_ID\r\n" + 
					"  FROM (SELECT T.DOC_NO,\r\n" + 
					"               ROUND(cast( extract( EPOCH from ( ( (CASE WHEN T.TEST_END_TIME IS NULL THEN NOW() ELSE T.TEST_END_TIME END) - T.TEST_START_TIME ) ) ) / 3600 as numeric ), 2) AS CONSUME_TIME,\r\n" + 
					"               COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\r\n" + 
					"          FROM T_QM_INSPECT_INFO T\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                      LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                        ON T2.RECEIVE_DOC_ID = T1.ID) T2\r\n" + 
					"            ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                      LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                        ON T2.DOC_ID = T1.ID) T3\r\n" + 
					"            ON T3.DOC_NO = T.CONNECT_DOC\r\n" + 
					"         WHERE  T.TEST_STEP = '1'\r\n" + 
					"           AND T.TEST_START_TIME IS NOT NULL\r\n" + 
					"           AND T.TEST_START_TIME >= now()::date \r\n" + 
					"           AND T.TEST_START_TIME < now()::date + INTERVAL '1DAY'\r\n" + 
					"           AND T.DATA_AUTH = ?) A\r\n" + 
				//	" WHERE A.WH_ID = ?\r\n" + 
					" ORDER BY CONSUME_TIME DESC\r\n" + 
					" limit 5\r\n" ;
		}
		List<KbIqcConsumeTime> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth},KbIqcConsumeTime.class);
		return list;
	}

	@Override
	public void addKbIqcConsumeTime(List<KbIqcConsumeTime> kbIqcConsumeTimes) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbIqcConsumeTimes);
	}

	@Override
	public List<KbIqcErrorInfo> getKbIqcErrorInfo() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbIqcErrorInfo.class);
	}

	@Override
	public void deleteKbIqcErrorInfo(List<KbIqcErrorInfo> kbIqcErrorInfo) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbIqcErrorInfo);
	}

	@Override
	public List<KbIqcErrorInfo> getKbIqcErrorInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT SUM(A.ERROR_NUM) DATA_VALUE, A.ERROR_CODE DATA_NAME,MAX(AREA_ID)\r\n" + 
					"  FROM (SELECT T2.ERROR_QTY AS ERROR_NUM,\r\n" + 
					"               T2.ERROR_CODE,\r\n" + 
					"               COALESCE(T3.WH_ID, T4.WH_ID) AS AREA_ID\r\n" + 
					"          FROM (SELECT ID,DOC_ID,DATA_AUTH,ERROR_QTY,TEST_TIME,ERROR_CODE FROM T_QM_INSPECT_ITEM_INFO\r\n" + 
					"    WHERE INSTR(ERROR_CODE, ',') =0 \r\n" + 
					"				 UNION ALL\r\n" + 
					"				 SELECT ID,DOC_ID,DATA_AUTH,1 AS ERROR_QTY,TEST_TIME,\r\n" + 
					"       REGEXP_SUBSTR(COALESCE(ERROR_CODE_LIST,ERROR_CODE), '[^,]+', 1, LEVEL) AS ERROR_CODE\r\n" + 
					"FROM T_QM_INSPECT_ITEM_INFO WHERE INSTR(ERROR_CODE, ',') >0 \r\n" + 
					"CONNECT BY REGEXP_SUBSTR(COALESCE(ERROR_CODE_LIST,ERROR_CODE), '[^,]+', 1, LEVEL) IS NOT NULL\r\n" + 
					"      AND PRIOR id = id\r\n" + 
					"      AND PRIOR DBMS_RANDOM.VALUE IS NOT NULL) T2\r\n" + 
					"          LEFT JOIN T_QM_INSPECT_INFO T\r\n" + 
					"            ON T.ID = T2.DOC_ID\r\n" + 
					"           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                      LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                        ON T2.RECEIVE_DOC_ID = T1.ID) T3\r\n" + 
					"            ON T3.DOC_NO = T.CONNECT_DOC\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                      LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                        ON T2.DOC_ID = T1.ID) T4\r\n" + 
					"            ON T4.DOC_NO = T.CONNECT_DOC\r\n" + 
					"         WHERE T.TEST_STEP = '1'\r\n" + 
					"           AND T2.TEST_TIME >= trunc(sysdate)\r\n" + 
					"           AND T2.TEST_TIME < trunc(sysdate)+1\r\n" + 
					"           AND T.DATA_AUTH = ?\r\n" + 
					"           AND T2.ERROR_CODE IS NOT NULL AND T2.ERROR_CODE <> ''\r\n" + 
					"      ) A GROUP BY ERROR_CODE\r\n";
			//" WHERE A.AREA_ID = ?\r\n" ;
		} else {
			sql = "SELECT SUM(A.ERROR_NUM) DATA_VALUE, A.ERROR_CODE DATA_NAME,MAX(AREA_ID)\r\n" + 
					"  FROM (SELECT T2.ERROR_QTY AS ERROR_NUM,\r\n" + 
					"               T2.ERROR_CODE,\r\n" + 
					"               COALESCE(T3.WH_ID, T4.WH_ID) AS AREA_ID\r\n" + 
					"          FROM ( SELECT DOC_ID,DATA_AUTH,ERROR_CODE,ERROR_QTY,TEST_TIME\r\n" + 
					"                       FROM T_QM_INSPECT_ITEM_INFO WHERE POSITION(',' IN ERROR_CODE) = 0\r\n" + 
					"                       	UNION ALL SELECT DOC_ID,DATA_AUTH,UNNEST(STRING_TO_ARRAY(COALESCE(ERROR_CODE_LIST,ERROR_CODE),',')) ERROR_CODE ,1 AS ERROR_QTY,TEST_TIME\r\n" + 
					"                       	FROM T_QM_INSPECT_ITEM_INFO  WHERE POSITION(',' IN ERROR_CODE) > 0\r\n" + 
					"                           ) T2\r\n" + 
					"          LEFT JOIN T_QM_INSPECT_INFO T\r\n" + 
					"            ON T.ID = T2.DOC_ID\r\n" + 
					"           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                      LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                        ON T2.RECEIVE_DOC_ID = T1.ID) T3\r\n" + 
					"            ON T3.DOC_NO = T.CONNECT_DOC\r\n" + 
					"          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                      FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                      LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                        ON T2.DOC_ID = T1.ID) T4\r\n" + 
					"            ON T4.DOC_NO = T.CONNECT_DOC\r\n" + 
					"         WHERE T.TEST_STEP = '1'\r\n" + 
					"    AND T2.ERROR_CODE IS NOT NULL AND T2.ERROR_CODE <> '' \r\n"+
					"      AND  TO_CHAR(T2.TEST_TIME,'YYYY-MM-DD') = TO_CHAR(NOW() ,'YYYY-MM-DD')\r\n" + 
					"           AND T.DATA_AUTH = ?\r\n" + 
					"      ) A GROUP BY ERROR_CODE\r\n";
		//	" WHERE A.AREA_ID = ?\r\n" ;
		}
		List<KbIqcErrorInfo> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth},KbIqcErrorInfo.class);
		return list;
	}

	@Override
	public void addKbIqcErrorInfo(List<KbIqcErrorInfo> kbIqcErrorInfo) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbIqcErrorInfo);
	}

	@Override
	public List<KbIqcPassRate> getKbIqcPassRate() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbIqcPassRate.class);
	}

	@Override
	public void deleteKbIqcPassRate(List<KbIqcPassRate> kbIqcPassRate) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbIqcPassRate);
	}

	@Override
	public List<KbIqcPassRate> getKbIqcPassRateByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT TEMP_A.TEMP_DATE DATA_NAME,\r\n" + 
					"       ROUND(DECODE(TEMP_B.TOTAL_COUNT, 0, 0, (TEMP_A.ACCEPT_COUNT) / TEMP_B.TOTAL_COUNT),4) * 100 AS DATA_VALUE\r\n" + 
					"  FROM (SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.ACO_COUNT, 0) AS ACCEPT_COUNT\r\n" + 
					"          FROM (SELECT TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1,'MM-DD') AS TIME,\r\n" + 
					"                       TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1,'MM-DD') AS TEMP_DATE\r\n" + 
					"                FROM DUAL\r\n" + 
					"                CONNECT BY ROWNUM <=TRUNC(TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD'), 'YYYY/MM/DD') -TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY/MM/DD')) + 1) C\r\n" + 
					"          LEFT JOIN (SELECT D.*\r\n" + 
					"                      FROM (SELECT *\r\n" + 
					"                              FROM (SELECT COUNT(T.DOC_NO) AS ACO_COUNT,T.REVIEW_RESULT,TO_CHAR(T.AUDIT_TIME, 'MM-DD') AS STATIS_DATE\r\n" + 
					"                                      FROM (SELECT T.*, COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\r\n" + 
					"                                              FROM T_QM_INSPECT_INFO T\r\n" + 
					"                                              LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                                                          FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                                                          LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                                                            ON T2.RECEIVE_DOC_ID = T1.ID) T2\r\n" + 
					"                                                ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"                                              LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                                                          FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                                                          LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                                                            ON T2.DOC_ID = T1.ID) T3\r\n" + 
					"                                                ON T3.DOC_NO = T.CONNECT_DOC) T\r\n" + 
					"                                      LEFT JOIN T_CO_ITEM T2\r\n" + 
					"                                        ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"                                       AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"                                     WHERE 1 = 1\r\n" + 
					"                                       AND (T.TEST_RESULT = '1' OR T.REVIEW_RESULT = '1')\r\n" + 
					"                                       AND T.STATUS in ('5','7','9')\r\n" + 
					"                                       AND T.TEST_STEP = '1'\r\n" + 
					"                                       AND T.AUDIT_TIME IS NOT NULL\r\n" + 
					"                                       AND T.DATA_AUTH =?\r\n" + 
					"                                       AND T.AUDIT_TIME BETWEEN TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),'YYYY-MM-DD') AND\r\n" + 
					"                                           TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') ||' 23:59:59','YYYY-MM-DD HH24:MI:SS')\r\n" + 
				//	"                                       AND T.WH_ID =?\r\n" + 
					"                                     GROUP BY TO_CHAR(T.AUDIT_TIME, 'MM-DD'),\r\n" + 
					"                                              T.REVIEW_RESULT\r\n" + 
					"                                     ORDER BY TO_CHAR(T.AUDIT_TIME, 'MM-DD')) T) D) B\r\n" + 
					"            ON B.STATIS_DATE = C.TIME) TEMP_A\r\n" + 
					"  LEFT JOIN (SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE(B.TOTAL_COUNT, 0) AS TOTAL_COUNT\r\n" + 
					"               FROM (SELECT TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),'YYYY-MM-DD') + ROWNUM - 1,'MM-DD') AS TIME,\r\n" + 
					"                            TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),'YYYY-MM-DD') + ROWNUM - 1,'YYYY-MM-DD') AS TEMP_DATE\r\n" + 
					"                       FROM DUAL\r\n" + 
					"                     CONNECT BY ROWNUM <=TRUNC(TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD'), 'YYYY/MM/DD') -TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),'YYYY/MM/DD')) + 1) C\r\n" + 
					"               LEFT JOIN (SELECT COUNT(T.DOC_NO) AS TOTAL_COUNT,\r\n" + 
					"                                TO_CHAR(T.AUDIT_TIME, 'MM-DD') AS STATIS_DATE\r\n" + 
					"                           FROM (SELECT T.*, COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\r\n" + 
					"                                   FROM T_QM_INSPECT_INFO T\r\n" + 
					"                                   LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                                               FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                                               LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                                                 ON T2.RECEIVE_DOC_ID = T1.ID) T2\r\n" + 
					"                                     ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"                                   LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                                               FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                                               LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                                                 ON T2.DOC_ID = T1.ID) T3\r\n" + 
					"                                     ON T3.DOC_NO = T.CONNECT_DOC) T\r\n" + 
					"                           LEFT JOIN T_CO_ITEM T2\r\n" + 
					"                             ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"                            AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"                          WHERE T.STATUS in ('5','7','9')\r\n" + 
					"                            AND T.TEST_STEP = '1'\r\n" + 
					"                            AND T.AUDIT_TIME IS NOT NULL\r\n" + 
					"                            AND T.DATA_AUTH =?\r\n" + 
					"                            AND T.AUDIT_TIME BETWEEN\r\n" + 
					"                                TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') AND\r\n" + 
					"                                TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 23:59:59','YYYY-MM-DD HH24:MI:SS')\r\n" +
					//"                                       AND T.WH_ID =?\r\n" + 
					"                          GROUP BY TO_CHAR(T.AUDIT_TIME, 'MM-DD')\r\n" + 
					"                          ORDER BY TO_CHAR(T.AUDIT_TIME, 'MM-DD')) B\r\n" + 
					"                 ON B.STATIS_DATE = C.TIME) TEMP_B\r\n" + 
					"    ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE\r\n" + 
					" ORDER BY TEMP_A.STATIS_DATE\r\n" ;
		} else {
			sql = "SELECT\r\n" + 
					"	TO_CHAR( TEMP_A.TEMP_DATE, 'MM-DD' ) AS DATA_NAME,\r\n" + 
					"	ROUND(( CASE WHEN TEMP_B.TOTAL_COUNT = 0 THEN 0 ELSE ( TEMP_A.ACCEPT_COUNT :: FLOAT / TEMP_B.TOTAL_COUNT ) * 100 END ) :: NUMERIC,2 ) AS DATA_VALUE \r\n" + 
					"FROM\r\n" + 
					"	(\r\n" + 
					"	SELECT C.TIME AS STATIS_DATE,C.TEMP_DATE,COALESCE ( B.ACO_COUNT, 0 ) AS ACCEPT_COUNT \r\n" + 
					"	FROM\r\n" + 
					"		(SELECT CURRENT_DATE+ s AS TEMP_DATE,\r\n" + 
					"			TO_CHAR( CURRENT_DATE + s, 'MM-DD' ) AS TIME \r\n" + 
					"		FROM generate_series ( - 6, 0, 1 ) AS s \r\n" + 
					"		)\r\n" + 
					"		C LEFT JOIN (\r\n" + 
					"		SELECT D.*  FROM (\r\n" + 
					"			SELECT * \r\n" + 
					"			FROM (\r\n" + 
					"				SELECT COUNT ( T.DOC_NO ) AS ACO_COUNT, T.REVIEW_RESULT, TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) AS STATIS_DATE \r\n" + 
					"				FROM (\r\n" + 
					"					SELECT T.*, COALESCE ( T2.WH_ID, T3.WH_ID ) AS WH_ID \r\n" + 
					"					FROM\r\n" + 
					"						T_QM_INSPECT_INFO T \r\n" + 
					"						LEFT JOIN ( SELECT DISTINCT T1.DOC_NO, T2.WH_ID FROM T_WMS_RECEIVE_DOC T1 LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON T2.RECEIVE_DOC_ID = T1.ID ) T2 ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"						LEFT JOIN ( SELECT DISTINCT T1.DOC_NO, T2.WH_ID FROM T_QM_RECHECK_DOC T1 LEFT JOIN T_QM_RECHECK_DETAIL T2 ON T2.DOC_ID = T1.ID ) T3 ON T3.DOC_NO = T.CONNECT_DOC \r\n" + 
					"					)\r\n" + 
					"					T LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n" + 
					"					AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + 
					"				WHERE( T.TEST_RESULT = '1' OR T.REVIEW_RESULT = '1' ) \r\n" + 
					"					AND T.STATUS in ('5','7','9') \r\n" + 
					"					AND T.TEST_STEP = '1' \r\n" + 
					"					AND T.AUDIT_TIME IS NOT NULL \r\n" + 
					"					AND T.DATA_AUTH = ?\r\n" + 
					"					AND T.AUDIT_TIME BETWEEN TO_DATE( TO_CHAR( NOW( ) - INTERVAL '6 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" + 
					"					AND TO_DATE( TO_CHAR( NOW( ) + INTERVAL '1 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" + 
				//	"                                       AND T.WH_ID = ?\r\n" + 
					"				GROUP BY TO_CHAR( T.AUDIT_TIME, 'MM-DD' ), T.REVIEW_RESULT \r\n" + 
					"				ORDER BY TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) \r\n" + 
					"				) T \r\n" + 
					"			) D \r\n" + 
					"		) B ON B.STATIS_DATE = C.TIME \r\n" + 
					"	) TEMP_A\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"	SELECT C .TIME AS STATIS_DATE, C.TEMP_DATE, COALESCE ( B.TOTAL_COUNT, 0 ) AS TOTAL_COUNT \r\n" + 
					"	FROM\r\n" + 
					"		(\r\n" + 
					"		SELECT CURRENT_DATE + s AS TEMP_DATE, TO_CHAR( CURRENT_DATE + s, 'MM-DD' ) AS TIME \r\n" + 
					"		FROM\r\n" + 
					"			generate_series ( - 6, 0, 1 ) AS s \r\n" + 
					"		)\r\n" + 
					"		C LEFT JOIN (\r\n" + 
					"		SELECT COUNT ( T.DOC_NO ) AS TOTAL_COUNT, TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) AS STATIS_DATE \r\n" + 
					"		FROM\r\n" + 
					"			(\r\n" + 
					"			SELECT T .*, COALESCE ( T2.WH_ID, T3.WH_ID ) AS WH_ID \r\n" + 
					"			FROM\r\n" + 
					"				T_QM_INSPECT_INFO T LEFT JOIN ( SELECT DISTINCT T1.DOC_NO, T2.WH_ID FROM T_WMS_RECEIVE_DOC T1 LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON T2.RECEIVE_DOC_ID = T1.ID ) T2 ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"				LEFT JOIN ( SELECT DISTINCT T1.DOC_NO, T2.WH_ID FROM T_QM_RECHECK_DOC T1 LEFT JOIN T_QM_RECHECK_DETAIL T2 ON T2.DOC_ID = T1.ID ) T3 ON T3.DOC_NO = T.CONNECT_DOC \r\n" + 
					"			)\r\n" + 
					"			T LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n" + 
					"			AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + 
					"		WHERE  T.STATUS in ('5','7','9') \r\n" + 
					"			AND T.TEST_STEP = '1' \r\n" + 
					"			AND T.AUDIT_TIME IS NOT NULL \r\n" + 
					"			AND T.DATA_AUTH = ?\r\n" + 
					"			AND T.AUDIT_TIME BETWEEN TO_DATE( TO_CHAR( NOW( ) - INTERVAL '6 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" + 
					"			AND TO_DATE( TO_CHAR( NOW( ) + INTERVAL '1 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" + 
				//	"                                       AND T.WH_ID = ?\r\n" + 
					"		GROUP BY\r\n" + 
					"			TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) \r\n" + 
					"		ORDER BY\r\n" + 
					"			TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) \r\n" + 
					"		) B ON B.STATIS_DATE = C.TIME \r\n" + 
					"	) TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE \r\n" + 
					"ORDER BY\r\n" + 
					"	TEMP_A.STATIS_DATE";
		}
		List<KbIqcPassRate> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth, kbDataAuth },KbIqcPassRate.class);
		return list;
	}

	@Override
	public void addKbIqcPassRate(List<KbIqcPassRate> kbIqcPassRate) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbIqcPassRate);
	}

	@Override
	public List<KbIqcBadRate> getKbIqcBadRate() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbIqcBadRate.class);
	}

	@Override
	public void deleteKbIqcBadRate(List<KbIqcBadRate> kbIqcBadRateList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbIqcBadRateList);
	}

	@Override
	public List<KbIqcBadRate> getKbIqcBadRateByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT TEMP_A.TEMP_DATE AS DATA_NAME,\r\n" + 
					"       TEMP_B.TOTAL_COUNT,\r\n" + 
					"       TEMP_A.NG_COUNT AS DATA_VALUE,\r\n" + 
					"       ROUND(CASE WHEN DECODE(TEMP_B.TOTAL_COUNT, 0, 0, (TEMP_A.NG_COUNT) / TEMP_B.TOTAL_COUNT) > 0 AND\r\n" + 
					"                      DECODE(TEMP_B.TOTAL_COUNT, 0, 0, (TEMP_A.NG_COUNT) / TEMP_B.TOTAL_COUNT) <\r\n" + 
					"                      0.0001 THEN\r\n" + 
					"                  0.0001\r\n" + 
					"                 ELSE\r\n" + 
					"                  DECODE(TEMP_B.TOTAL_COUNT, 0, 0, (TEMP_A.NG_COUNT) / TEMP_B.TOTAL_COUNT)\r\n" + 
					"             END,\r\n" + 
					"             4) * 100 AS DATA_RATE\r\n" + 
					"  FROM (SELECT C.TIME AS STATIS_DATE, C.TEMP_DATE, COALESCE(B.NG_COUNT, 0) AS NG_COUNT\r\n" + 
					"          FROM (SELECT TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') +\r\n" + 
					"                               ROWNUM - 1,\r\n" + 
					"                               'MM-DD') AS TIME,\r\n" + 
					"                       TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') +\r\n" + 
					"                               ROWNUM - 1,\r\n" + 
					"                               'MM-DD') AS TEMP_DATE\r\n" + 
					"                  FROM DUAL\r\n" + 
					"                CONNECT BY ROWNUM <=\r\n" + 
					"                           TRUNC(TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD'), 'YYYY/MM/DD') -\r\n" + 
					"                                 TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY/MM/DD')) + 1) C\r\n" + 
					"          LEFT JOIN (SELECT D.*\r\n" + 
					"                      FROM (SELECT *\r\n" + 
					"                              FROM (SELECT SUM(T3.ERROR_QTY) AS ACO_COUNT,\r\n" + 
					"                                           T3.TEST_RESULT,\r\n" + 
					"                                           TO_CHAR(T.AUDIT_TIME, 'MM-DD') AS STATIS_DATE\r\n" + 
					"                                      FROM T_QM_INSPECT_PARENT_INFO T3\r\n" + 
					"                                      LEFT JOIN (SELECT T.*,\r\n" + 
					"                                                       COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\r\n" + 
					"                                                  FROM T_QM_INSPECT_INFO T\r\n" + 
					"                                                  LEFT JOIN (SELECT DISTINCT T1.DOC_NO,\r\n" + 
					"                                                                            T2.WH_ID\r\n" + 
					"                                                              FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                                                              LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                                                                ON T2.RECEIVE_DOC_ID = T1.ID) T2\r\n" + 
					"                                                    ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"                                                  LEFT JOIN (SELECT DISTINCT T1.DOC_NO,\r\n" + 
					"                                                                            T2.WH_ID\r\n" + 
					"                                                              FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                                                              LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                                                                ON T2.DOC_ID = T1.ID) T3\r\n" + 
					"                                                    ON T3.DOC_NO = T.CONNECT_DOC) T\r\n" + 
					"                                        ON T.ID = T3.DOC_ID\r\n" + 
					"                                       AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"                                      LEFT JOIN T_CO_ITEM T2\r\n" + 
					"                                        ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"                                       AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"                                     WHERE T3.TEST_RESULT = '2'\r\n" + 
					"                                       AND T.STATUS  in ('5','7','9') \r\n" + 
					"                                       AND T.TEST_STEP = '1'\r\n" + 
					"                                       AND T.AUDIT_TIME IS NOT NULL\r\n" + 
					"                                       AND T.DATA_AUTH = ?\r\n" + 
					"                                       AND T.AUDIT_TIME BETWEEN\r\n" + 
					"                                           TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),\r\n" + 
					"                                                   'YYYY-MM-DD') AND\r\n" + 
					"                                           TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') ||\r\n" + 
					"                                                   ' 23:59:59',\r\n" + 
					"                                                   'YYYY-MM-DD HH24:MI:SS')\r\n" + 
			//		"                                       AND T.WH_ID = ?\r\n" + 
					"                                     GROUP BY TO_CHAR(T.AUDIT_TIME, 'MM-DD'), T3.TEST_RESULT\r\n" + 
					"                                     ORDER BY TO_CHAR(T.AUDIT_TIME, 'MM-DD')) T\r\n" + 
					"                            PIVOT(SUM(ACO_COUNT)\r\n" + 
					"                               FOR TEST_RESULT IN('1' AS OK_COUNT, '2' AS NG_COUNT))) D) B\r\n" + 
					"            ON B.STATIS_DATE = C.TIME) TEMP_A\r\n" + 
					"  LEFT JOIN (SELECT C.TIME AS STATIS_DATE,\r\n" + 
					"                    C.TEMP_DATE,\r\n" + 
					"                    COALESCE(B.TOTAL_COUNT, 0) AS TOTAL_COUNT\r\n" + 
					"               FROM (SELECT TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),\r\n" + 
					"                                            'YYYY-MM-DD') + ROWNUM - 1,\r\n" + 
					"                                    'MM-DD') AS TIME,\r\n" + 
					"                            TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),\r\n" + 
					"                                            'YYYY-MM-DD') + ROWNUM - 1,\r\n" + 
					"                                    'YYYY-MM-DD') AS TEMP_DATE\r\n" + 
					"                       FROM DUAL\r\n" + 
					"                     CONNECT BY ROWNUM <=\r\n" + 
					"                                TRUNC(TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD'), 'YYYY/MM/DD') -\r\n" + 
					"                                      TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'),\r\n" + 
					"                                              'YYYY/MM/DD')) + 1) C\r\n" + 
					"               LEFT JOIN (SELECT SUM(T3.TEST_QTY) AS TOTAL_COUNT,\r\n" + 
					"                                TO_CHAR(T.AUDIT_TIME, 'MM-DD') AS STATIS_DATE\r\n" + 
					"                           FROM T_QM_INSPECT_PARENT_INFO T3\r\n" + 
					"                           LEFT JOIN (SELECT T.*, COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\r\n" + 
					"                                       FROM T_QM_INSPECT_INFO T\r\n" + 
					"                                       LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                                                   FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                                                   LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                                                     ON T2.RECEIVE_DOC_ID = T1.ID) T2\r\n" + 
					"                                         ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"                                       LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                                                   FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                                                   LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                                                     ON T2.DOC_ID = T1.ID) T3\r\n" + 
					"                                         ON T3.DOC_NO = T.CONNECT_DOC) T\r\n" + 
					"                             ON T.ID = T3.DOC_ID\r\n" + 
					"                            AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"                           LEFT JOIN T_CO_ITEM T2\r\n" + 
					"                             ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"                            AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"                          WHERE T.TEST_RESULT IS NOT NULL\r\n" + 
					"                            AND T.STATUS  in ('5','7','9') \r\n" + 
					"                            AND T.TEST_STEP = '1'\r\n" + 
					"                            AND T.AUDIT_TIME IS NOT NULL\r\n" + 
					"                            AND T.DATA_AUTH = ?\r\n" + 
					"                            AND T.AUDIT_TIME BETWEEN\r\n" + 
					"                                TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') AND\r\n" + 
					"                                TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 23:59:59',\r\n" + 
					"                                        'YYYY-MM-DD HH24:MI:SS')\r\n" + 
			//		"                                       AND T.WH_ID = ?\r\n" + 
					"                          GROUP BY TO_CHAR(T.AUDIT_TIME, 'MM-DD')\r\n" + 
					"                          ORDER BY TO_CHAR(T.AUDIT_TIME, 'MM-DD')) B\r\n" + 
					"                 ON B.STATIS_DATE = C.TIME) TEMP_B\r\n" + 
					"    ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE\r\n" + 
					" ORDER BY TEMP_A.STATIS_DATE\r\n" + 
					"" ;
		} else {
			sql = "SELECT\r\n" + 
					"	TEMP_A.TEMP_DATE AS DATA_NAME,\r\n" + 
					"	TEMP_B.TOTAL_COUNT,\r\n" + 
					"   TEMP_A.NG_COUNT AS DATA_VALUE,\r\n" + 
					"	ROUND((CASE WHEN TEMP_B.TOTAL_COUNT = 0 THEN 0 ELSE ( TEMP_A.NG_COUNT :: FLOAT / TEMP_B.TOTAL_COUNT ) * 100 END) :: NUMERIC,2) AS DATA_RATE \r\n" + 
					"FROM\r\n" + 
					"	(\r\n" + 
					"	SELECT C.TIME AS STATIS_DATE,\r\n" + 
					"		C.TEMP_DATE,\r\n" + 
					"		COALESCE ( B.OK_COUNT, 0 ) AS OK_COUNT,\r\n" + 
					"		COALESCE ( B.NG_COUNT, 0 ) AS NG_COUNT \r\n" + 
					"	FROM\r\n" + 
					"		(\r\n" + 
					"		SELECT\r\n" + 
					"			TO_CHAR( CURRENT_DATE + s, 'MM-DD' ) AS TIME,\r\n" + 
					"			TO_CHAR( CURRENT_DATE + s, 'MM-DD' ) AS TEMP_DATE \r\n" + 
					"		FROM\r\n" + 
					"			generate_series ( - 6, 0, 1 ) AS s \r\n" + 
					"		)\r\n" + 
					"		C LEFT JOIN (\r\n" + 
					"		SELECT\r\n" + 
					"			D.* \r\n" + 
					"		FROM\r\n" + 
					"			(\r\n" + 
					"			SELECT T\r\n" + 
					"				.STATIS_DATE,\r\n" + 
					"				SUM ( CASE WHEN T.TEST_RESULT = '1' THEN T.ACO_COUNT ELSE 0 END ) AS OK_COUNT,\r\n" + 
					"				SUM ( CASE WHEN T.TEST_RESULT = '2' THEN T.ACO_COUNT ELSE 0 END ) AS NG_COUNT \r\n" + 
					"			FROM\r\n" + 
					"				(\r\n" + 
					"				SELECT SUM\r\n" + 
					"					( T3.ERROR_QTY ) AS ACO_COUNT,\r\n" + 
					"					T3.TEST_RESULT,\r\n" + 
					"					TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) AS STATIS_DATE \r\n" + 
					"				FROM\r\n" + 
					"					T_QM_INSPECT_PARENT_INFO T3\r\n" + 
					"					LEFT JOIN (\r\n" + 
					"					SELECT T.*,\r\n" + 
					"						COALESCE ( T2.WH_ID, T3.WH_ID ) AS WH_ID \r\n" + 
					"					FROM\r\n" + 
					"						T_QM_INSPECT_INFO\r\n" + 
					"						T LEFT JOIN ( SELECT DISTINCT T1.DOC_NO, T2.WH_ID FROM T_WMS_RECEIVE_DOC T1 LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON T2.RECEIVE_DOC_ID = T1.ID ) T2 ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"						LEFT JOIN ( SELECT DISTINCT T1.DOC_NO, T2.WH_ID FROM T_QM_RECHECK_DOC T1 LEFT JOIN T_QM_RECHECK_DETAIL T2 ON T2.DOC_ID = T1.ID ) T3 ON T3.DOC_NO = T.CONNECT_DOC \r\n" + 
					"					) T ON T.ID = T3.DOC_ID \r\n" + 
					"					AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"					LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n" + 
					"					AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + 
					"				WHERE\r\n" + 
					"					T3.TEST_RESULT IN ( '1', '2' ) \r\n" + 
					"					AND T.STATUS in ('5','7','9')  \r\n" + 
					"					AND T.TEST_STEP = '1' \r\n" + 
					"					AND T.AUDIT_TIME IS NOT NULL \r\n" + 
					"					AND T.DATA_AUTH =?\r\n" + 
					"					AND T.AUDIT_TIME BETWEEN TO_DATE( TO_CHAR( NOW( ) - INTERVAL '6 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" + 
					"					AND TO_DATE( TO_CHAR( NOW( ) + INTERVAL '1 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" + 
					//"                            AND T.WH_ID = ?\r\n" + 
					"				GROUP BY\r\n" + 
					"					TO_CHAR( T.AUDIT_TIME, 'MM-DD' ),\r\n" + 
					"					T3.TEST_RESULT \r\n" + 
					"				ORDER BY\r\n" + 
					"					TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) \r\n" + 
					"				) T \r\n" + 
					"			GROUP BY\r\n" + 
					"				STATIS_DATE \r\n" + 
					"			) D \r\n" + 
					"		) B ON B.STATIS_DATE = C.TIME \r\n" + 
					"	) TEMP_A\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"	SELECT C\r\n" + 
					"		.TIME AS STATIS_DATE,\r\n" + 
					"		C.TEMP_DATE,\r\n" + 
					"		COALESCE ( B.TOTAL_COUNT, 0 ) AS TOTAL_COUNT \r\n" + 
					"	FROM\r\n" + 
					"		(\r\n" + 
					"		SELECT\r\n" + 
					"			TO_CHAR( CURRENT_DATE + s.A, 'MM-DD' ) AS TIME,\r\n" + 
					"			TO_CHAR( CURRENT_DATE + s.A, 'YYYY-MM-DD' ) AS TEMP_DATE \r\n" + 
					"		FROM\r\n" + 
					"			generate_series ( - 6, 0, 1 ) AS s ( A ) \r\n" + 
					"		)\r\n" + 
					"		C LEFT JOIN (\r\n" + 
					"		SELECT SUM\r\n" + 
					"			( T3.TEST_QTY ) AS TOTAL_COUNT,\r\n" + 
					"			TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) AS STATIS_DATE \r\n" + 
					"		FROM\r\n" + 
					"			T_QM_INSPECT_PARENT_INFO T3\r\n" + 
					"			LEFT JOIN (\r\n" + 
					"			SELECT T.*,\r\n" + 
					"				COALESCE ( T2.WH_ID, T3.WH_ID ) AS WH_ID \r\n" + 
					"			FROM\r\n" + 
					"				T_QM_INSPECT_INFO\r\n" + 
					"				T LEFT JOIN ( SELECT DISTINCT T1.DOC_NO, T2.WH_ID FROM T_WMS_RECEIVE_DOC T1 LEFT JOIN T_WMS_RECEIVE_DETAIL T2 ON T2.RECEIVE_DOC_ID = T1.ID ) T2 ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"				LEFT JOIN ( SELECT DISTINCT T1.DOC_NO, T2.WH_ID FROM T_QM_RECHECK_DOC T1 LEFT JOIN T_QM_RECHECK_DETAIL T2 ON T2.DOC_ID = T1.ID ) T3 ON T3.DOC_NO = T.CONNECT_DOC \r\n" + 
					"			) T ON T.ID = T3.DOC_ID \r\n" + 
					"			AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"			LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n" + 
					"			AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + 
					"		WHERE\r\n" + 
					"			1 = 1 \r\n" + 
					"			AND T.TEST_RESULT IS NOT NULL \r\n" + 
					"			AND T.STATUS in ('5','7','9') \r\n" + 
					"			AND T.TEST_STEP = '1' \r\n" + 
					"			AND T.AUDIT_TIME IS NOT NULL \r\n" + 
					"			AND T.DATA_AUTH = ?\r\n" + 
					"			AND T.AUDIT_TIME BETWEEN TO_DATE( TO_CHAR( NOW( ) - INTERVAL '6 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" + 
					"			AND TO_DATE( TO_CHAR( NOW( ) + INTERVAL '1 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" + 
					//"                            AND T.WH_ID = ?\r\n" + 
					"		GROUP BY\r\n" + 
					"			TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) \r\n" + 
					"		ORDER BY\r\n" + 
					"			TO_CHAR( T.AUDIT_TIME, 'MM-DD' ) \r\n" + 
					"		) B ON B.STATIS_DATE = C.TIME \r\n" + 
					"	) TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE \r\n" + 
					"ORDER BY\r\n" + 
					"	TEMP_A.STATIS_DATE ";
		}
		List<KbIqcBadRate> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth,kbDataAuth },KbIqcBadRate.class);
		return list;
	}

	@Override
	public void addKbIqcBadRate(List<KbIqcBadRate> kbIqcBadRates) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbIqcBadRates);
	}

	@Override
	public List<KbIqcTodaySum> getKbIqcTodaySum() {
		// TODO Auto-generated method stub
		return daoSupport.findAll(KbIqcTodaySum.class);
	}

	@Override
	public void deleteKbIqcTodaySum(List<KbIqcTodaySum> kbIqcTodaySumList) {
		// TODO Auto-generated method stub
		daoSupport.deleteBatch(kbIqcTodaySumList);
	}

	@Override
	public List<KbIqcTodaySum> getKbIqcTodaySumByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
		// TODO Auto-generated method stub
		String type = daoSupport.getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT DATA_NAME,DATA_VALUE,AREA_ID\r\n" + 
					"  FROM (SELECT T4.VALUE AS DATA_NAME, A.ACO_COUNT AS DATA_VALUE, AREA_ID\r\n" + 
					"          FROM (SELECT COUNT(B.STATUS) AS ACO_COUNT, B.STATUS, MAX(B.WH_ID) AREA_ID\r\n" + 
					"                  FROM (SELECT T.STATUS, COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\r\n" + 
					"                          FROM T_QM_INSPECT_INFO T\r\n" + 
					"                          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                                      FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                                      LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                                        ON T2.RECEIVE_DOC_ID = T1.ID) T2\r\n" + 
					"                            ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"                          LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                                      FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                                      LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                                        ON T2.DOC_ID = T1.ID) T3\r\n" + 
					"                            ON T3.DOC_NO = T.CONNECT_DOC\r\n" + 
					"                         WHERE T.TEST_STEP = '1'\r\n" + 
					"                           AND T.CREATE_TIME >= TRUNC(SYSDATE)\r\n" + 
					"                           AND T.CREATE_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"                           AND T.DATA_AUTH =?) B\r\n" + 
					//"                            AND T.WH_ID = ?\r\n" + 
					"                 GROUP BY B.STATUS) A\r\n" + 
					"          LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"            ON A.STATUS = T4.CODE\r\n" + 
					"           AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"		    ORDER BY ACO_COUNT DESC "+
					"        )\r\n";
		} else {
			sql = "SELECT DATA_NAME,DATA_VALUE,AREA_ID\r\n" + 
					" FROM (SELECT T4.VALUE AS DATA_NAME, A.ACO_COUNT AS DATA_VALUE,AREA_ID\r\n" + 
					"  FROM (SELECT COUNT(B.STATUS) AS ACO_COUNT, B.STATUS,MAX(B.WH_ID) AREA_ID\r\n" + 
					"          FROM (SELECT T.STATUS, COALESCE(T2.WH_ID, T3.WH_ID) AS WH_ID\r\n" + 
					"                  FROM T_QM_INSPECT_INFO T\r\n" + 
					"                  LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                              FROM T_WMS_RECEIVE_DOC T1\r\n" + 
					"                              LEFT JOIN T_WMS_RECEIVE_DETAIL T2\r\n" + 
					"                                ON T2.RECEIVE_DOC_ID = T1.ID) T2\r\n" + 
					"                    ON T2.DOC_NO = T.CONNECT_DOC\r\n" + 
					"                  LEFT JOIN (SELECT DISTINCT T1.DOC_NO, T2.WH_ID\r\n" + 
					"                              FROM T_QM_RECHECK_DOC T1\r\n" + 
					"                              LEFT JOIN T_QM_RECHECK_DETAIL T2\r\n" + 
					"                                ON T2.DOC_ID = T1.ID) T3\r\n" + 
					"                    ON T3.DOC_NO = T.CONNECT_DOC\r\n" + 
					"                 WHERE T.TEST_STEP = '1'\r\n" + 
					"                   AND T.CREATE_TIME >=now()::date \r\n" + 
					"                   AND T.CREATE_TIME < now()::date + INTERVAL '1DAY'\r\n" + 
					"                   AND T.DATA_AUTH = ?) B\r\n" + 
				//	"                            AND T.WH_ID = ?\r\n" + 
					"         GROUP BY B.STATUS) A\r\n" + 
					"  LEFT JOIN SY_DICT_VAL T4\r\n" + 
					"    ON A.STATUS = T4.CODE\r\n" + 
					"   AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"	 ORDER BY ACO_COUNT DESC\r\n" + 
					") A\r\n";
		}
		List<KbIqcTodaySum> list = daoSupport.queryForBeanList(sql, new Object[] { kbDataAuth },KbIqcTodaySum.class);
		return list;
	}

	@Override
	public void addKbIqcTodaySum(List<KbIqcTodaySum> kbIqcTodaySums) {
		// TODO Auto-generated method stub
		daoSupport.insertBatch(kbIqcTodaySums);
	}

	

}
