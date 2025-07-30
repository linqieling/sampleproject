package moredev.datacenter.kbcode.linecode.dao.impl;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.datacenter.kbcode.linecode.dao.LineKbDao;
import moredev.datacenter.kbcode.linecode.model.entity.*;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class LineKbDaoImpl implements LineKbDao {
    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    @Override
    public List<KbLineDocBasicInfo> getKbLineDocBasicInfo() {
        // TODO Auto-generated method stub
        List<KbLineDocBasicInfo> kbLineDocBasicInfos = daoSupport.findAll(KbLineDocBasicInfo.class);
        return kbLineDocBasicInfos;
    }

    @Override
    public void deleteKbLineDocBasicInfo(List<KbLineDocBasicInfo> kbLineDocBasicInfos) {
        // TODO Auto-generated method stub
        daoSupport.deleteBatch(kbLineDocBasicInfos);
    }

    @Override
    public List<KbLineDocBasicInfo> getKbLineDocBasicInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
        // TODO Auto-generated method stub
        String type = daoSupport.getDbType().getName();
        String sql = "";
        if ("oracle".equals(type) || "dm".equals(type)) {
            sql = "SELECT MO_NUMBER, MODEL_CODE, PRODUCT_SIDE, PROJECT_TYPE,AREA_ID,OUTPUT_QTY OUT_PUT_NUM,\r\n" +
                    "       GREATEST ( PLAN_QTY - OUTPUT_QTY, 0 ) UN_PRODUCT_NUM, GREATEST ( INPUT_QTY - OUTPUT_QTY, 0 ) WORK_PROCESS_NUM,\r\n" +
                    "       DECODE(PLAN_QTY,0,0, ROUND((OUTPUT_QTY/PLAN_QTY)* 100,2))MO_NUMBER_RATE,\r\n" +
                    "       DECODE(PRO_PLAN_QTY,0,0, ROUND((PRO_OUTPUT_QTY/PRO_PLAN_QTY)*100,2))PROJECT_RATE\r\n" +
                    "  FROM (SELECT T.MO_NUMBER,\r\n" +
                    "               T2.ITEM_CODE AS MODEL_CODE,\r\n" +
                    "               T3.VALUE PRODUCT_SIDE,\r\n" +
                    "               A.PROJECT_TYPE,\r\n" +
                    "               COALESCE(C.PLAN_QTY, 0) PLAN_QTY, \r\n" +
                    "               COALESCE(C.OUTPUT_QTY, 0) OUTPUT_QTY, \r\n" +
                    "				COALESCE(C.INPUT_QTY, 0) INPUT_QTY,\r\n" +
                    "               COALESCE(A.PLAN_QTY, 0) PRO_PLAN_QTY, \r\n" +
                    "               COALESCE(A.OUTPUT_QTY, 0) PRO_OUTPUT_QTY,\r\n" +
                    "               T.AREA_ID\r\n" +
                    "          FROM T_PM_MO_ONLINE T\r\n" +
                    "          LEFT JOIN T_CO_BOM T1\r\n" +
                    "            ON T.MODEL_CODE_ID = T1.ID\r\n" +
                    "          LEFT JOIN T_CO_ITEM T2\r\n" +
                    "            ON T1.ITEM_CODE_ID = T2.ID\r\n" +
                    "          LEFT JOIN T_PM_PROJECT_BASE A\r\n" +
                    "            ON T.PROJECT_ID = A.ID\r\n" +
                    "          LEFT JOIN T_CO_CUSTOMER B\r\n" +
                    "            ON A.CUST_ID = B.ID\r\n" +
                    "           AND A.DATA_AUTH = B.DATA_AUTH\r\n" +
                    "          LEFT JOIN T_PM_MO_BASE C\r\n" +
                    "            ON T.MO_NUMBER = C.MO_NUMBER\r\n" +
                    "           AND T.DATA_AUTH = C.DATA_AUTH\r\n" +
                    "          LEFT JOIN SY_DICT_VAL T3\r\n" +
                    "            ON T.PRODUCT_SIDE = T3.CODE\r\n" +
                    "           AND T3.DICT_CODE = 'PRODUCT_SIDE'\r\n" +
                    "         WHERE T.AREA_ID = ?\r\n" +
                    "           AND T.DATA_AUTH = ?\r\n" +
                    "        )A";
        } else {
            sql = "SELECT MO_NUMBER, MODEL_CODE, PRODUCT_SIDE, PROJECT_TYPE,AREA_ID,OUTPUT_QTY OUT_PUT_NUM, \r\n" +
                    "       GREATEST ( PLAN_QTY - OUTPUT_QTY, 0 ) UN_PRODUCT_NUM,  GREATEST ( INPUT_QTY - OUTPUT_QTY, 0 ) WORK_PROCESS_NUM,\r\n" +
                    "			 CASE  WHEN PLAN_QTY = 0 THEN 0  ELSE ROUND(OUTPUT_QTY::NUMERIC / PLAN_QTY * 100, 2)  END AS MO_NUMBER_RATE, \r\n" +
                    "       CASE  WHEN PRO_PLAN_QTY = 0 THEN 0  ELSE ROUND(PRO_OUTPUT_QTY::NUMERIC / PRO_PLAN_QTY * 100, 2)  END AS PROJECT_RATE \r\n" +
                    "  FROM (SELECT T.MO_NUMBER, \r\n" +
                    "               T2.ITEM_CODE AS MODEL_CODE, \r\n" +
                    "               T3.VALUE PRODUCT_SIDE, \r\n" +
                    "               A.PROJECT_TYPE, \r\n" +
                    "               COALESCE(C.PLAN_QTY, 0) PLAN_QTY,  \r\n" +
                    "               COALESCE(C.OUTPUT_QTY, 0) OUTPUT_QTY,  \r\n" +
                    "				COALESCE(C.INPUT_QTY, 0) INPUT_QTY,\r\n" +
                    "               COALESCE(A.PLAN_QTY, 0) PRO_PLAN_QTY,  \r\n" +
                    "               COALESCE(A.OUTPUT_QTY, 0) PRO_OUTPUT_QTY, \r\n" +
                    "               T.AREA_ID \r\n" +
                    "          FROM T_PM_MO_ONLINE T \r\n" +
                    "          LEFT JOIN T_CO_BOM T1 \r\n" +
                    "            ON T.MODEL_CODE_ID = T1.ID \r\n" +
                    "          LEFT JOIN T_CO_ITEM T2 \r\n" +
                    "            ON T1.ITEM_CODE_ID = T2.ID \r\n" +
                    "          LEFT JOIN T_PM_PROJECT_BASE A \r\n" +
                    "            ON T.PROJECT_ID = A.ID \r\n" +
                    "          LEFT JOIN T_CO_CUSTOMER B \r\n" +
                    "            ON A.CUST_ID = B.ID \r\n" +
                    "           AND A.DATA_AUTH = B.DATA_AUTH \r\n" +
                    "          LEFT JOIN T_PM_MO_BASE C \r\n" +
                    "            ON T.MO_NUMBER = C.MO_NUMBER \r\n" +
                    "           AND T.DATA_AUTH = C.DATA_AUTH \r\n" +
                    "          LEFT JOIN SY_DICT_VAL T3 \r\n" +
                    "            ON T.PRODUCT_SIDE = T3.CODE \r\n" +
                    "           AND T3.DICT_CODE = 'PRODUCT_SIDE' \r\n" +
                    "         WHERE T.AREA_ID = ? \r\n" +
                    "           AND T.DATA_AUTH =? \r\n" +
                    "        )A";
        }
        List<KbLineDocBasicInfo> list = daoSupport.queryForBeanList(sql, new Object[]{areaId, kbDataAuth}, KbLineDocBasicInfo.class);
        return list;
    }

    @Override
    public int getKbWipPackCount(String areaId, String kbDataAuth, String moNumber) {
        // TODO Auto-generated method stub
        String sql = "SELECT COUNT(1)\r\n" +
                "  FROM T_WIP_TRACKING\r\n" +
                " WHERE WORK_STATIONSN IN (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_ID = ?)\r\n" +
                "   AND DATA_AUTH = ? AND MO_NUMBER = ? ";
        int count = daoSupport.queryForInt(sql, areaId, kbDataAuth, moNumber);
        return count;
    }

    @Override
    public void addKbLineDocBasicInfo(List<KbLineDocBasicInfo> kbLineDocBasicInfos) {
        // TODO Auto-generated method stub
        daoSupport.insertBatch(kbLineDocBasicInfos);
    }

    @Override
    public List<KbLineLowWarning> getKbLineLowWarning() {
        // TODO Auto-generated method stub
        List<KbLineLowWarning> kbLowWarnings = daoSupport.findAll(KbLineLowWarning.class);
        return kbLowWarnings;
    }

    @Override
    public void deleteKbLineLowWarning(List<KbLineLowWarning> kbLowWarningList) {
        // TODO Auto-generated method stub
        daoSupport.deleteBatch(kbLowWarningList);
    }

    @Override
    public List<KbLineLowWarning> getKbLineLowWarningByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
        String type = daoSupport.getDbType().getName();
        String sql = "";
        if ("oracle".equals(type) || "dm".equals(type)) {
            sql = "select ITEM_CODE DATA_NAME,SUM(ITEM_QTY)DATA_VALUE,MAX(WARNNUM) WARN_LINE from (SELECT T3.ITEM_CODE,\r\n" +
                    "       (SELECT COALESCE(SUM(TA1.ITEM_QTY), 0)\r\n" +
                    "          FROM V_WIP_STATION_ITEM TA1\r\n" +
                    "         WHERE TA1.MO_NUMBER = T1.MO_NUMBER\r\n" +
                    "           AND TA1.DATA_AUTH = T1.DATA_AUTH\r\n" +
                    "           AND TA1.TRACK_TYPE = T1.TRACK_TYPE\r\n" +
                    "           AND TA1.LOADPOINT = T1.LOADPOINT\r\n" +
                    "           AND TA1.CHANEL_SN = T1.CHANEL_SN\r\n" +
                    "           AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID) AS ITEM_QTY,\r\n" +
                    "       (SELECT ITEM_QTY\r\n" +
                    "          FROM T_CO_LOW_WARNING_CONFIG\r\n" +
                    "         WHERE PRODUCT_STEP = T4.PRODUCT_STEP\r\n" +
                    "           AND DATA_AUTH =?\r\n" +
                    "           AND ROWNUM ='1'\r\n" +
                    "          ) AS WARNNUM\r\n" +
                    "  FROM T_CO_MATERIAL_ONLINE T1\r\n" +
                    "  LEFT JOIN T_PM_PROJECT_BASE T2\r\n" +
                    "    ON T1.PROJECT_ID = T2.ID\r\n" +
                    "  LEFT JOIN T_CO_ITEM T3\r\n" +
                    "    ON T1.ITEM_CODE_ID=T3.ID\r\n" +
                    "  LEFT JOIN T_PM_MO_BASE T4 ON T1.MO_NUMBER = T4.MO_NUMBER \r\n" +
                    " WHERE (SELECT COALESCE(SUM(TA1.ITEM_QTY), 0)\r\n" +
                    "          FROM V_WIP_STATION_ITEM TA1\r\n" +
                    "         WHERE TA1.MO_NUMBER = T1.MO_NUMBER\r\n" +
                    "           AND TA1.DATA_AUTH = T1.DATA_AUTH\r\n" +
                    "           AND TA1.TRACK_TYPE = T1.TRACK_TYPE\r\n" +
                    "           AND TA1.LOADPOINT = T1.LOADPOINT\r\n" +
                    "           AND TA1.CHANEL_SN = T1.CHANEL_SN\r\n" +
                    "           AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID) <=\r\n" +
                    "       (SELECT ITEM_QTY\r\n" +
                    "          FROM T_CO_LOW_WARNING_CONFIG\r\n" +
                    "         WHERE PRODUCT_STEP = T4.PRODUCT_STEP\r\n" +
                    "                AND ROWNUM ='1'\r\n" +
                    "           AND DATA_AUTH = ?\r\n" +
                    "       )\r\n" +
                    "  AND T1.DATA_AUTH = ?\r\n" +
                    "   AND T1.AREA_ID =?\r\n" +
                    ")\r\n" +
                    "GROUP BY ITEM_CODE";
        } else {
            sql = "select ITEM_CODE DATA_NAME,SUM(ITEM_QTY)DATA_VALUE,MAX(WARNNUM) WARN_LINE \r\n" +
                    "from (\r\n" +
                    "	SELECT T3.ITEM_CODE,\r\n" +
                    "       (SELECT COALESCE(SUM(TA1.ITEM_QTY), 0)\r\n" +
                    "          FROM V_WIP_STATION_ITEM TA1\r\n" +
                    "         WHERE TA1.MO_NUMBER = T1.MO_NUMBER\r\n" +
                    "           AND TA1.DATA_AUTH = T1.DATA_AUTH\r\n" +
                    "           AND TA1.TRACK_TYPE = T1.TRACK_TYPE\r\n" +
                    "           AND TA1.LOADPOINT = T1.LOADPOINT\r\n" +
                    "           AND TA1.CHANEL_SN = T1.CHANEL_SN\r\n" +
                    "           AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID) AS ITEM_QTY,\r\n" +
                    "       (SELECT ITEM_QTY\r\n" +
                    "          FROM T_CO_LOW_WARNING_CONFIG\r\n" +
                    "         WHERE PRODUCT_STEP = T4.PRODUCT_STEP\r\n" +
                    "           AND DATA_AUTH = ?\r\n" +
                    "          LIMIT 1\r\n" +
                    "          ) AS WARNNUM\r\n" +
                    "  FROM T_CO_MATERIAL_ONLINE T1\r\n" +
                    "  LEFT JOIN T_PM_PROJECT_BASE T2\r\n" +
                    "    ON T1.PROJECT_ID = T2.ID\r\n" +
                    "  LEFT JOIN T_CO_ITEM T3\r\n" +
                    "    ON T1.ITEM_CODE_ID=T3.ID\r\n" +
                    "  LEFT JOIN T_PM_MO_BASE T4 ON T1.MO_NUMBER = T4.MO_NUMBER \r\n" +
                    " WHERE (SELECT COALESCE(SUM(TA1.ITEM_QTY), 0)\r\n" +
                    "          FROM V_WIP_STATION_ITEM TA1\r\n" +
                    "         WHERE TA1.MO_NUMBER = T1.MO_NUMBER\r\n" +
                    "           AND TA1.DATA_AUTH = T1.DATA_AUTH\r\n" +
                    "           AND TA1.TRACK_TYPE = T1.TRACK_TYPE\r\n" +
                    "           AND TA1.LOADPOINT = T1.LOADPOINT\r\n" +
                    "           AND TA1.CHANEL_SN = T1.CHANEL_SN\r\n" +
                    "           AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID) <=\r\n" +
                    "       (SELECT ITEM_QTY\r\n" +
                    "          FROM T_CO_LOW_WARNING_CONFIG\r\n" +
                    "         WHERE PRODUCT_STEP = T4.PRODUCT_STEP\r\n" +
                    "           AND DATA_AUTH = ?\r\n" +
                    "					 LIMIT 1\r\n" +
                    "       )\r\n" +
                    "  AND T1.DATA_AUTH = ?\r\n" +
                    "  AND T1.AREA_ID =?\r\n" +
                    ") A\r\n" +
                    "GROUP BY ITEM_CODE\r\n";
        }
        List<KbLineLowWarning> list = daoSupport.queryForBeanList(sql, new Object[]{kbDataAuth, kbDataAuth, kbDataAuth, areaId}, KbLineLowWarning.class);
        return list;
    }

    @Override
    public void addKbLineLowWarning(List<KbLineLowWarning> kbLineLowWarnings) {
        // TODO Auto-generated method stub
        daoSupport.insertBatch(kbLineLowWarnings);
    }

    @Override
    public List<KbLineTimeProduction> getKbLineTimeProduction() {
        // TODO Auto-generated method stub
        return daoSupport.findAll(KbLineTimeProduction.class);
    }

    @Override
    public void deleteKbLineTimeProduction(List<KbLineTimeProduction> kbLineTimeProductionList) {
        // TODO Auto-generated method stub
        daoSupport.deleteBatch(kbLineTimeProductionList);
    }

    @Override
    public List<KbLineTimeProduction> getKbLineTimeProductionByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
        // TODO Auto-generated method stub
        String type = daoSupport.getDbType().getName();
        String sql = "";
        List<KbLineTimeProduction> list = new ArrayList<>();
        if ("oracle".equals(type) || "dm".equals(type)) {
            sql = "SELECT B.DATA_NAME,COALESCE(A2.data_value,B.DATA_VALUE) AS  DATA_VALUE FROM (\r\n" +
                    " SELECT CONCAT(TO_CHAR(IN_TIME, 'FMHH24'),'点') data_name, SUM(PRO_QTY)data_value\r\n" +
                    "   FROM (SELECT T.ID,T.IN_TIME, T.PRO_QTY\r\n" +
                    "           FROM T_WIP_DETAIL T\r\n" +
                    "           LEFT JOIN T_CO_AREA T1\r\n" +
                    "             ON T.WORK_STATIONID = T1.ID\r\n" +
                    "          WHERE T1.PARENT_ID = ? \r\n" +
                    "            AND T.DATA_AUTH = ? \r\n" +
                    "            AND T.IN_TIME >= TRUNC(SYSDATE)\r\n" +
                    "            AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n" +
                    "            AND T.ROUTE_END = 'Y' AND T.SC_END = 'N' \r\n" +
                    "         UNION \r\n" +
                    "         SELECT ID,IN_TIME, PRO_QTY\r\n" +
                    "           FROM (SELECT T.ID,T.IN_TIME,\r\n" +
                    "                        T.PRO_QTY,\r\n" +
                    "                        ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN\r\n" +
                    "                   FROM T_WIP_DETAIL T\r\n" +
                    "                   LEFT JOIN T_CO_AREA T1\r\n" +
                    "                     ON T.WORK_STATIONID = T1.ID\r\n" +
                    "                  WHERE T1.PARENT_ID = ?\r\n" +
                    "                    AND T.DATA_AUTH = ? \r\n" +
                    "                    AND T.IN_TIME >= TRUNC(SYSDATE)\r\n" +
                    "                    AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n" +
                    "                    AND T.SC_END = 'Y')\r\n" +
                    "          WHERE RN = '1') A\r\n" +
                    "  GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A2 \r\n" +
                    "  RIGHT JOIN  (SELECT \r\n" +
                    "    CONCAT(TO_CHAR(TIMESTAMP  '2024-01-01 00:00:00' + (LEVEL-1)*1.0/24,'FMHH24'),'点') AS DATA_NAME,\r\n" +
                    "    CAST(TO_CHAR(TIMESTAMP  '2024-01-01 00:00:00' + (LEVEL-1)*1.0/24,'FMHH24') AS INT) AS H,\r\n" +
                    "     0 AS DATA_VALUE \r\n" +
                    "     FROM DUAL CONNECT BY LEVEL <= COALESCE((SELECT CAST(TO_CHAR(COALESCE(G.WORK_END,G2.WORK_END),'FMHH24') AS INT) FROM T_CO_KANBAN_CONFIG C  \r\n" +
                    "     LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE \r\n" +
                    "    LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID \r\n" +
                    "    LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.WORK_CLASS = G.WORK_CLASS \r\n" +
                    "     LEFT JOIN T_CO_CALENDAR_WORKTIME G2 ON E.PARENT_SN  = G2.AREA_SN \r\n" +
                    "    WHERE AREA_ID =? AND ROWNUM =1 ),19) ORDER BY H) B  \r\n" +
                    "   ON A2.DATA_NAME = B.DATA_NAME where B.H >=  COALESCE((SELECT CAST(TO_CHAR(COALESCE(G.WORK_BEGIN,G2.WORK_BEGIN),'FMHH24') AS INT) FROM T_CO_KANBAN_CONFIG C  \r\n" +
                    "    LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE \r\n" +
                    "   LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID \r\n" +
                    "   LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.WORK_CLASS = G.WORK_CLASS \r\n" +
                    "   LEFT JOIN T_CO_CALENDAR_WORKTIME G2 ON E.PARENT_SN  = G2.AREA_SN \r\n" +
                    "    WHERE AREA_ID =? AND ROWNUM =1 ),8) ORDER BY B.H";
            list = daoSupport.queryForBeanList(sql, new Object[]{areaId, kbDataAuth, areaId, kbDataAuth, areaId, areaId}, KbLineTimeProduction.class);
        } else {
            sql = "SELECT B.DATA_NAME,COALESCE(A2.data_value,B.DATA_VALUE) AS  DATA_VALUE FROM (\r\n" +
                    "SELECT CONCAT(TO_CHAR(IN_TIME, 'FMHH24'),'点') AS data_name, SUM(PRO_QTY) AS data_value\r\n" +
                    "FROM (\r\n" +
                    "    SELECT T.ID, T.IN_TIME, T.PRO_QTY\r\n" +
                    "    FROM T_WIP_DETAIL T\r\n" +
                    "    LEFT JOIN T_CO_AREA T1 ON T.WORK_STATIONID = T1.ID\r\n" +
                    "    WHERE T1.PARENT_ID = ? \r\n" +
                    "        AND T.DATA_AUTH = ?\r\n" +
                    "        AND T.IN_TIME >= now()::date\r\n" +
                    "        AND T.IN_TIME < now()::date+ INTERVAL '1 day'\r\n" +
                    "        AND T.ROUTE_END = 'Y' AND T.SC_END = 'N' \r\n" +
                    "    UNION \r\n" +
                    "    SELECT ID, IN_TIME, PRO_QTY\r\n" +
                    "    FROM (\r\n" +
                    "        SELECT T.ID, T.IN_TIME, T.PRO_QTY,\r\n" +
                    "            ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) AS RN\r\n" +
                    "        FROM T_WIP_DETAIL T\r\n" +
                    "        LEFT JOIN T_CO_AREA T1 ON T.WORK_STATIONID = T1.ID\r\n" +
                    "        WHERE T1.PARENT_ID = ?\r\n" +
                    "            AND T.DATA_AUTH = ? \r\n" +
                    "            AND T.IN_TIME >= now()::date\r\n" +
                    "            AND T.IN_TIME < now()::date + INTERVAL '1 day'\r\n" +
                    "            AND T.SC_END = 'Y'\r\n" +
                    "    ) a\r\n" +
                    "    WHERE RN = 1\r\n" +
                    ") A\r\n" +
                    "GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A2 \r\n" +
                    "RIGHT JOIN  (SELECT CONCAT(TO_CHAR(HOUR,'FMHH24'),'点') AS DATA_NAME,CAST(TO_CHAR(HOUR,'FMHH24') AS INT) H, 0 AS DATA_VALUE\r\n" +
                    "						FROM GENERATE_SERIES( '2024-01-01 00:00'::TIMESTAMP,'2024-01-01 23:00','1 hour') HOUR ) B\r\n" +
                    "					ON A2.DATA_NAME = B.DATA_NAME where B.H IN (\r\n" +
                    "SELECT GENERATE_SERIES(CAST(TO_CHAR(COALESCE(G.WORK_BEGIN,G2.WORK_BEGIN),'FMHH24') AS INT),\r\n" +
                    " CAST(TO_CHAR(COALESCE(G.WORK_END,G2.WORK_END),'FMHH24') AS INT)) FROM T_CO_KANBAN_CONFIG C \r\n" +
                    "					LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE\r\n" +
                    "					LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID\r\n" +
                    "					LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.work_class = G.WORK_CLASS\r\n" +
                    "					LEFT JOIN T_CO_CALENDAR_WORKTIME G2 ON E.PARENT_SN  = G2.AREA_SN\r\n" +
                    "					WHERE AREA_ID =?)";
            list = daoSupport.queryForBeanList(sql, new Object[]{areaId, kbDataAuth, areaId, kbDataAuth, areaId}, KbLineTimeProduction.class);
        }
        return list;
    }

    @Override
    public void addKbLineTimeProduction(List<KbLineTimeProduction> kbLineTimeProductions) {
        // TODO Auto-generated method stub
        daoSupport.insertBatch(kbLineTimeProductions);
    }

    @Override
    public List<KbLineTopFiveBadRate> getKbLineTopFiveBadRate() {
        // TODO Auto-generated method stub
        return daoSupport.findAll(KbLineTopFiveBadRate.class);
    }

    @Override
    public void deleteKbLineTopFiveBadRate(List<KbLineTopFiveBadRate> kbLineFiveBadRateList) {
        // TODO Auto-generated method stub
        daoSupport.deleteBatch(kbLineFiveBadRateList);
    }

    @Override
    public List<KbLineTopFiveBadRate> getKbLineTopFiveBadRateByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
        // TODO Auto-generated method stub
        String type = daoSupport.getDbType().getName();
        String sql = "";
        if ("oracle".equals(type) || "dm".equals(type)) {
            sql = "SELECT B.ERROR_NAME DATA_NAME, B.BAD_NUM DATA_VALUE\r\n" +
                    "  FROM (\r\n" +
                    "       SELECT COALESCE(SUM(T.NG_QTY), 0) BAD_NUM,\r\n" +
                    "               A.ERROR_NAME\r\n" +
                    "          FROM T_WIP_ERROR T\r\n" +
                    "          LEFT JOIN T_CO_ERROR_CODE A\r\n" +
                    "            ON T.ERROR_CODE = A.ERROR_CODE\r\n" +
                    "           AND T.DATA_AUTH = A.DATA_AUTH\r\n" +
                    "          LEFT JOIN T_CO_AREA T1\r\n" +
                    "            ON T.WORK_STATIONID=t1.Id\r\n" +
                    "         WHERE T.TEST_TIME >= trunc(sysdate)\r\n" +
                    "           AND T.TEST_TIME <trunc(sysdate)+1\r\n" +
                    "           AND T.DATA_AUTH =? \r\n" +
                    "           AND T1.PARENT_ID=? \r\n" +
                    "           AND NOT EXISTS (SELECT 1 FROM T_WIP_SN_MISJUDGE_INFO d WHERE d.wr_id = t.id) " +
                    "         GROUP BY A.ERROR_NAME\r\n" +
                    "         ORDER BY BAD_NUM DESC\r\n" +
                    "       ) B\r\n" +
                    "  WHERE ROWNUM <= 5";
        } else {
            sql = "SELECT B.ERROR_NAME DATA_NAME, B.BAD_NUM DATA_VALUE\r\n" +
                    "  FROM (\r\n" +
                    "       SELECT COALESCE(SUM(T.NG_QTY), 0) BAD_NUM,\r\n" +
                    "               A.ERROR_NAME\r\n" +
                    "          FROM T_WIP_ERROR T\r\n" +
                    "          LEFT JOIN T_CO_ERROR_CODE A\r\n" +
                    "            ON T.ERROR_CODE = A.ERROR_CODE\r\n" +
                    "           AND T.DATA_AUTH = A.DATA_AUTH\r\n" +
                    "          LEFT JOIN T_CO_AREA T1\r\n" +
                    "            ON T.WORK_STATIONID=t1.Id\r\n" +
                    "         WHERE T.TEST_TIME >=now()::date\r\n" +
                    "           AND T.TEST_TIME < now()::date+ INTERVAL '1 day'\r\n" +
                    "           AND T.DATA_AUTH =? \r\n" +
                    "           AND T1.PARENT_ID=? \r\n" +
                    "           AND NOT EXISTS (SELECT 1 FROM T_WIP_SN_MISJUDGE_INFO d WHERE d.wr_id = t.id) " +
                    "         GROUP BY A.ERROR_NAME\r\n" +
                    "         ORDER BY BAD_NUM DESC\r\n" +
                    "       ) B\r\n" +
                    "  LIMIT 5";
        }
        List<KbLineTopFiveBadRate> list = daoSupport.queryForBeanList(sql, new Object[]{kbDataAuth, areaId}, KbLineTopFiveBadRate.class);
        return list;
    }

    @Override
    public void addKbLineTopFiveBadRate(List<KbLineTopFiveBadRate> kbLineFiveBadRates) {
        // TODO Auto-generated method stub
        daoSupport.insertBatch(kbLineFiveBadRates);
    }

    @Override
    public List<KbLineMassPassRate> getKbLineMassPassRate() {
        // TODO Auto-generated method stub
        return daoSupport.findAll(KbLineMassPassRate.class);
    }

    @Override
    public void deleteKbLineMassPassRate(List<KbLineMassPassRate> kbLineMassPassRateList) {
        // TODO Auto-generated method stub
        daoSupport.deleteBatch(kbLineMassPassRateList);
    }

    @Override
    public List<KbLineMassPassRate> getKbLineMassPassRateByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
        // TODO Auto-generated method stub
        String type = daoSupport.getDbType().getName();
        String sql = "";
        if ("oracle".equals(type) || "dm".equals(type)) {
            sql = " SELECT CONCAT(A.DATA_NAME,'点') DATA_NAME,\r\n" +
                    "        ROUND((CASE WHEN COUNT_QTY = '0' THEN 0  ELSE NG_QTY / COUNT_QTY  END), 4) * 100 DATA_VALUE\r\n" +
                    "   FROM (SELECT TO_CHAR(IN_TIME, 'FMHH24') DATA_NAME, SUM(PRO_QTY) COUNT_QTY\r\n" +
                    "           FROM (SELECT T.IN_TIME, T.PRO_QTY\r\n" +
                    "                   FROM T_WIP_DETAIL T\r\n" +
                    "                   LEFT JOIN T_CO_AREA T1\r\n" +
                    "                     ON T.WORK_STATIONID = T1.ID\r\n" +
                    "                  WHERE T1.PARENT_ID = ?\r\n" +
                    "                    AND T.DATA_AUTH = ?\r\n" +
                    "                    AND T.IN_TIME >= TRUNC(SYSDATE)\r\n" +
                    "                    AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n" +
                    "                    AND T.ROUTE_END = 'Y'\r\n" +
                    "                 UNION ALL\r\n" +
                    "                 SELECT IN_TIME, PRO_QTY\r\n" +
                    "                   FROM (SELECT T.IN_TIME,\r\n" +
                    "                                T.PRO_QTY,\r\n" +
                    "                                ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN\r\n" +
                    "                           FROM T_WIP_DETAIL T\r\n" +
                    "                           LEFT JOIN T_CO_AREA T1\r\n" +
                    "                             ON T.WORK_STATIONID = T1.ID\r\n" +
                    "                          WHERE T1.PARENT_ID = ?\r\n" +
                    "                            AND T.DATA_AUTH = ?\r\n" +
                    "                            AND T.IN_TIME >= TRUNC(SYSDATE)\r\n" +
                    "                            AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n" +
                    "                            AND T.SC_END = 'Y') A\r\n" +
                    "                  WHERE RN = '1') A\r\n" +
                    "          GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A\r\n" +
                    "   LEFT JOIN (SELECT TO_CHAR(IN_TIME, 'FMHH24') DATA_NAME, SUM(T.NG_QTY) NG_QTY\r\n" +
                    "                FROM T_WIP_DETAIL T\r\n" +
                    "                LEFT JOIN T_CO_AREA T1\r\n" +
                    "                  ON T.WORK_STATIONID = T1.ID\r\n" +
                    "               WHERE T1.PARENT_ID = ?\r\n" +
                    "                 AND T.DATA_AUTH = ?\r\n" +
                    "                 AND T.ERROR_FLAG = '1'\r\n" +
                    "                 AND T.IN_TIME >= TRUNC(SYSDATE)\r\n" +
                    "                 AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n" +
                    "               GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) B\r\n" +
                    "     ON A.DATA_NAME = B.DATA_NAME) ";
        } else {
            sql = "SELECT CONCAT(A.DATA_NAME,'点') DATA_NAME,\r\n" +
                    "        ROUND((CASE WHEN COUNT_QTY = '0' THEN 0  ELSE NG_QTY / COUNT_QTY  END), 4) * 100 DATA_VALUE\r\n" +
                    "   FROM (SELECT TO_CHAR(IN_TIME, 'FMHH24') DATA_NAME, SUM(PRO_QTY) COUNT_QTY\r\n" +
                    "           FROM (SELECT T.IN_TIME, T.PRO_QTY\r\n" +
                    "                   FROM T_WIP_DETAIL T\r\n" +
                    "                   LEFT JOIN T_CO_AREA T1\r\n" +
                    "                     ON T.WORK_STATIONID = T1.ID\r\n" +
                    "                  WHERE T1.PARENT_ID = ?\r\n" +
                    "                    AND T.DATA_AUTH = ?\r\n" +
                    "                    AND T.IN_TIME >= now()::date\r\n" +
                    "                    AND T.IN_TIME < now()::date+ INTERVAL '1 day'\r\n" +
                    "                    AND T.ROUTE_END = 'Y'\r\n" +
                    "                 UNION ALL\r\n" +
                    "                 SELECT IN_TIME, PRO_QTY\r\n" +
                    "                   FROM (SELECT T.IN_TIME,\r\n" +
                    "                                T.PRO_QTY,\r\n" +
                    "                                ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN\r\n" +
                    "                           FROM T_WIP_DETAIL T\r\n" +
                    "                           LEFT JOIN T_CO_AREA T1\r\n" +
                    "                             ON T.WORK_STATIONID = T1.ID\r\n" +
                    "                          WHERE T1.PARENT_ID = ?\r\n" +
                    "                            AND T.DATA_AUTH = ?\r\n" +
                    "                            AND T.IN_TIME >= now()::date\r\n" +
                    "                            AND T.IN_TIME < now()::date+ INTERVAL '1 day'\r\n" +
                    "                            AND T.SC_END = 'Y') A\r\n" +
                    "                  WHERE RN = '1') A\r\n" +
                    "          GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) A\r\n" +
                    "   LEFT JOIN (SELECT TO_CHAR(IN_TIME, 'FMHH24') DATA_NAME, SUM(T.NG_QTY) NG_QTY\r\n" +
                    "                FROM T_WIP_DETAIL T\r\n" +
                    "                LEFT JOIN T_CO_AREA T1\r\n" +
                    "                  ON T.WORK_STATIONID = T1.ID\r\n" +
                    "               WHERE T1.PARENT_ID =?\r\n" +
                    "                 AND T.DATA_AUTH = ?\r\n" +
                    "                 AND T.ERROR_FLAG = '1'\r\n" +
                    "                 AND T.IN_TIME >= now()::date\r\n" +
                    "                 AND T.IN_TIME < now()::date+ INTERVAL '1 day'\r\n" +
                    "               GROUP BY TO_CHAR(IN_TIME, 'FMHH24') ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)) B\r\n" +
                    "     ON A.DATA_NAME = B.DATA_NAME ";
        }
        List<KbLineMassPassRate> list = daoSupport.queryForBeanList(sql, new Object[]{areaId, kbDataAuth, areaId, kbDataAuth, areaId, kbDataAuth}, KbLineMassPassRate.class);
        return list;
    }

    @Override
    public void addKbLineMassPassRate(List<KbLineMassPassRate> kbLineMassPassRates) {
        // TODO Auto-generated method stub
        daoSupport.insertBatch(kbLineMassPassRates);
    }

    @Override
    public int getExistOnlineMoNumber(String areaId, String kbDataAuth) {
        // TODO Auto-generated method stub
        IWrapper<PmMoOnline> wrapper = WrapperBuilder.create(PmMoOnline.class);
        // 增加areaId的null处理 2024/11/25 lj #39727 
        wrapper.eq(PmMoOnline::getAreaId, Optional.ofNullable(areaId).orElse(""))
                .eq(PmMoOnline::getDataAuth, kbDataAuth);
        long count = daoSupport.count(wrapper);
        return Math.toIntExact(count);
    }

    @Override
    public Map<String, Object> getUphByAreaIdAndDataAuth(String areaId, String kbDataAuth) {
        // TODO Auto-generated method stub
        String type = daoSupport.getDbType().getName();
        String sql = "";
        // 2024/09/18 lj FMHH24在dm库会报错，改为HH24
        if ("oracle".equals(type) || "dm".equals(type)) {
            sql = "SELECT COALESCE(SUM(a.PRO_QTY), 0) AS PRO_QTY FROM  \r\n" +
                    "  (SELECT T.PRO_QTY FROM T_WIP_DETAIL T\r\n" +
                    "  left JOIN T_CO_AREA t1\r\n" +
                    "   oN T.WORK_STATIONID=t1.id\r\n" +
                    " WHERE T.DATA_AUTH = ?\r\n" +
                    "   AND T1.PARENT_ID=?\r\n" +
                    "  AND TRUNC(T.IN_TIME,'HH24') = TRUNC(SYSDATE,'HH24')  \r\n " +
                    " AND T.ROUTE_END = 'Y'  AND T.SC_END = 'N'" +
                    " UNION ALL SELECT a.PRO_QTY FROM (\r\n" +
                    " SELECT T.PRO_QTY,ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) AS RN \r\n" +
                    "  FROM T_WIP_DETAIL T \r\n" +
                    " LEFT JOIN T_CO_AREA t1 \r\n" +
                    "  ON T.WORK_STATIONID=t1.id \r\n" +
                    "  WHERE T.DATA_AUTH = ? \r\n" +
                    "  AND T1.PARENT_ID=?  \r\n" +
                    " AND TRUNC(T.IN_TIME,'HH24') = TRUNC(SYSDATE,'HH24')   \r\n" +
                    "  AND T.SC_END = 'Y') a) A";
        } else {
            sql = "SELECT COALESCE(SUM(a.PRO_QTY), 0) AS PRO_QTY FROM\r\n" +
                    "  (SELECT T.PRO_QTY FROM T_WIP_DETAIL T\r\n" +
                    "  LEFT JOIN T_CO_AREA t1\r\n" +
                    "   ON T.WORK_STATIONID=t1.id\r\n" +
                    " WHERE T.DATA_AUTH = ?\r\n" +
                    "   AND T1.PARENT_ID=? \r\n" +
                    "   AND DATE_TRUNC('hour',T.IN_TIME) = DATE_TRUNC('hour',NOW()) \r\n " +
                    " AND T.ROUTE_END = 'Y'  AND T.SC_END = 'N'" +
                    " UNION ALL SELECT a.PRO_QTY FROM (\r\n" +
                    " SELECT T.PRO_QTY,ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) AS RN \r\n" +
                    "  FROM T_WIP_DETAIL T \r\n" +
                    " LEFT JOIN T_CO_AREA t1 \r\n" +
                    "  ON T.WORK_STATIONID=t1.id \r\n" +
                    "  WHERE T.DATA_AUTH = ? \r\n" +
                    "  AND T1.PARENT_ID=?  \r\n" +
                    " AND DATE_TRUNC('hour',T.IN_TIME) = DATE_TRUNC('hour',NOW())  \r\n" +
                    "  AND T.SC_END = 'Y') a) A";

        }
        Map<String, Object> map = daoSupport.queryForMap(sql, kbDataAuth, areaId, kbDataAuth, areaId);
        return map;
    }

    @Override
    public List<Map<String, Object>> massPassRate(String areaId, String dataAuth) {
        String type = ServiceFacade.getDaoSupport().getDbType().getName();
        String sql = "";
        // 2024/08/09 lj #39728 更新计算公式
        if ("oracle".equals(type) || "dm".equals(type)) {
//			sql = "select time_name,WORK_STATIONSN,count_qty,oK_qty,group_name,\n" +
//					"    decode(count_qty,0,0, round(to_number(oK_qty)/to_number(count_qty),4)) fyp_qty\n" +
//					"from \n" +
//					" (\n" +
//					"  SELECT TO_CHAR(IN_TIME, 'FMHH24') time_name,WORK_STATIONSN,count(*) count_qty,max(group_name)group_name,\n" +
//					"         SUM(case when ERROR_FLAG ='0' then 1 else 0 end) oK_qty\n" +
//					"        FROM (\n" +
//					"          SELECT T.IN_TIME,t.pro_sn,t.WORK_STATIONsn,t.group_name,T.ERROR_FLAG,T.SC_END,   \n" +
//					"                     ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,t.WORK_STATIONsn ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC ) RN \n" +
//					"                FROM T_WIP_DETAIL T \n" +
//					"                LEFT JOIN T_CO_AREA T1 \n" +
//					"                  ON T.WORK_STATIONID = T1.ID \n" +
//					"					LEFT JOIN T_WIP_ERROR T4 \r\n" +
//					"	  				   ON T.ID =T4.WD_ID\r\n" +
//					"               WHERE T1.PARENT_ID = ? \n" +
//					"                 AND T.DATA_AUTH = ? \n" +
//					"                 AND T.IN_TIME >= trunc(sysdate)\n" +
//					"                 AND T.IN_TIME < trunc(sysdate)+1\n" +
//					"				  AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y' \r\n" +
//					"              ) A \n" +
//					"       WHERE RN = '1'\n" +
//					"    GROUP BY TO_CHAR(IN_TIME, 'FMHH24'),WORK_STATIONSN ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)\n" +
//					"  )B";
            sql = "SELECT\n" +
                    "\tT11.TIME_NAME,\n" +
                    "CASE\n" +
                    "\t\tWHEN T12.INPUT_QTY > 0 THEN\n" +
                    "\t\tROUND( ( to_number( T11.OUT_QTY ) / to_number( T12.INPUT_QTY ) ) * 100, 2 ) ELSE 0 \n" +
                    "\tEND AS FYP_RATE \n" +
                    "FROM\n" +
                    "\t(\n" +
                    "\tSELECT\n" +
                    "\t\tTO_CHAR(T10.IN_TIME, 'FMHH24' ) AS TIME_NAME,\n" +
                    "\t\tSUM ( T10.PRO_QTY - T10.NG_QTY ) AS OUT_QTY \n" +
                    "\tFROM\n" +
                    "\t\t(\n" +
                    "\t\tSELECT\n" +
                    "\t\t\tT6.IN_TIME,\n" +
                    "\t\t\tT7.MO_NUMBER,\n" +
                    "\t\t\tT7.PRO_SN,\n" +
                    "\t\t\tT7.PRO_QTY,\n" +
                    "\t\tCASE\n" +
                    "\t\t\t\t\n" +
                    "\t\t\t\tWHEN COALESCE ( T8.ERROR_COUNT, 0 ) > 0 THEN\n" +
                    "\t\t\t\tT7.PRO_QTY ELSE 0 \n" +
                    "\t\t\tEND AS NG_QTY,\n" +
                    "\t\t\tROW_NUMBER ( ) OVER (\n" +
                    "\t\t\t\tPARTITION BY T7.MO_NUMBER,\n" +
                    "\t\t\t\tT7.PRO_SN\n" +
                    "\t\t\tORDER BY\n" +
                    "\t\t\t\tT8.ERROR_COUNT,\n" +
                    "\t\t\t\tT7.CREATE_TIME DESC \n" +
                    "\t\t\t) AS RN \n" +
                    "\t\tFROM\n" +
                    "\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
                    "\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
                    "\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
                    "\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
                    "\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_OUTPUT_ID\n" +
                    "\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
                    "\t\t\tINNER JOIN (\n" +
                    "\t\t\tSELECT \n" +
                    "\t\t\t\tA.IN_TIME,\n" +
                    "\t\t\t\tA.GROUP_CODE,\n" +
                    "\t\t\t\tA.MO_NUMBER,\n" +
                    "\t\t\t\tA.DATA_AUTH,\n" +
                    "\t\t\t\tA.PRO_SN \n" +
                    "\t\t\tFROM\n" +
                    "\t\t\t\tT_WIP_DETAIL A \n" +
                    "\t\t\tWHERE A.IN_TIME >= trunc( SYSDATE ) \n" +
                    "\t\t\t\tAND A.IN_TIME < trunc( SYSDATE ) + 1\n" +
                    "\t\t\t\tAND A.DATA_AUTH =? \n" +
                    "\t\t\t) T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
                    "\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
                    "\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
                    "\t\t\tINNER JOIN T_WIP_DETAIL T7 ON T6.GROUP_CODE = T7.GROUP_CODE \n" +
                    "\t\t\tAND T6.MO_NUMBER = T7.MO_NUMBER \n" +
                    "\t\t\tAND T6.DATA_AUTH = T7.DATA_AUTH \n" +
                    "\t\t\tAND T6.PRO_SN = T7.PRO_SN\n" +
                    "\t\t\tLEFT JOIN ( SELECT WD_ID, COUNT ( 1 ) AS ERROR_COUNT FROM T_WIP_ERROR WHERE COALESCE ( IS_MISTAKE, 'N' ) <> 'Y' GROUP BY WD_ID ) T8 ON T8.WD_ID = T7.\n" +
                    "\t\t\tID \n" +
                    "\t\t\tWHERE T3.AREA_ID =? \n" +
                    "\t\t) T10 \n" +
                    "\tWHERE\n" +
                    "\t\tT10.RN = 1 \n" +
                    "\tGROUP BY\n" +
                    "\t\tTO_CHAR(T10.IN_TIME, 'FMHH24' )\n" +
                    "\t) T11\n" +
                    "\tINNER JOIN (\n" +
                    "\tSELECT\n" +
                    "\t\tTO_CHAR(T8.IN_TIME, 'FMHH24' ) AS TIME_NAME,\n" +
                    "\t\tSUM ( T8.PRO_QTY ) AS INPUT_QTY \n" +
                    "\tFROM\n" +
                    "\t\t(\n" +
                    "\t\tSELECT \n" +
                    "\t\t\tT6.IN_TIME,\n" +
                    "\t\t\tT6.MO_NUMBER,\n" +
                    "\t\t\tT6.PRO_SN,\n" +
                    "\t\t\tT6.PRO_QTY,\n" +
                    "\t\t\tROW_NUMBER ( ) OVER (\n" +
                    "\t\t\t\tPARTITION BY T6.MO_NUMBER,\n" +
                    "\t\t\t\tT6.PRO_SN\n" +
                    "\t\t\tORDER BY\n" +
                    "\t\t\t\tT6.IN_TIME DESC \n" +
                    "\t\t\t) AS RN  \n" +
                    "\t\tFROM\n" +
                    "\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
                    "\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
                    "\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
                    "\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
                    "\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_INPUT_ID\n" +
                    "\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
                    "\t\t\tINNER JOIN T_WIP_DETAIL T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
                    "\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
                    "\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
                    "\t\t\tINNER JOIN T_CO_AREA T7 ON T7.ID = T3.AREA_ID \n" +
                    "\t\tWHERE T6.IN_TIME >= trunc( SYSDATE ) \n" +
                    "\t\t\tAND T6.IN_TIME < trunc( SYSDATE ) + 1 \n" +
                    "\t\t\tAND T6.DATA_AUTH =? \n" +
                    "\t\t\tAND T3.AREA_ID  =? \n" +
                    "\t\t) T8 \n" +
                    "\t\tWHERE RN = 1\n" +
                    "\tGROUP BY\n" +
                    "\tTO_CHAR(T8.IN_TIME, 'FMHH24' )\n" +
                    "\t) T12 ON T11.TIME_NAME = T12.TIME_NAME";
        } else {
//			sql = "select time_name,WORK_STATIONSN,count_qty,oK_qty,group_name,\n" +
//					"	 case when count_qty = 0 then 0 else  round(oK_qty::NUMERIC/ count_qty::NUMERIC,4) END fyp_rate\n" +
//					"from \n" +
//					" (\n" +
//					"	SELECT TO_CHAR(IN_TIME, 'FMHH24') time_name,WORK_STATIONSN,count(*) count_qty,max(group_name)group_name,\n" +
//					"	       SUM(case when ERROR_FLAG ='0' then 1 else 0 end) oK_qty\n" +
//					"				FROM (\n" +
//					"					SELECT T.IN_TIME,t.pro_sn,t.WORK_STATIONsn,t.group_name,T.ERROR_FLAG,T.SC_END,	 \n" +
//					"										 ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,t.WORK_STATIONsn ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC ) RN \n" +
//					"								FROM T_WIP_DETAIL T \n" +
//					"								LEFT JOIN T_CO_AREA T1 \n" +
//					"									ON T.WORK_STATIONID = T1.ID \n" +
//					"								LEFT JOIN T_WIP_ERROR T4 \r\n" +
//					"	  				   				ON T.ID =T4.WD_ID\r\n" +
//					"							 WHERE T1.PARENT_ID = ? \n" +
//					"								 AND T.DATA_AUTH = ?\n" +
//					"								 AND T.IN_TIME >= now()::date \n" +
//					"								 AND T.IN_TIME < now()::date+ INTERVAL '1 day'\n" +
//					"				  				 AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y' \r\n" +
//					"							) A \n" +
//					"			 WHERE RN = '1'\n" +
//					"		GROUP BY TO_CHAR(IN_TIME, 'FMHH24'),WORK_STATIONSN ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)\n" +
//					"	)B";
            sql = "SELECT\n" +
                    "\tT11.TIME_NAME,\n" +
                    "CASE\n" +
                    "\t\tWHEN T12.INPUT_QTY > 0 THEN\n" +
                    "\t\tROUND( ( T11.OUT_QTY :: NUMERIC / T12.INPUT_QTY :: NUMERIC ) * 100, 2 ) ELSE 0 \n" +
                    "\tEND FYP_RATE \n" +
                    "FROM\n" +
                    "\t( SELECT\n" +
                    "\t\tTO_CHAR( T10.IN_TIME, 'FMHH24' ) AS TIME_NAME,\n" +
                    "\t\tSUM ( T10.PRO_QTY - T10.NG_QTY ) AS OUT_QTY \n" +
                    "\tFROM\n" +
                    "\t\t(\n" +
                    "\t\tSELECT\n" +
                    "\t\t\tT6.IN_TIME,\n" +
                    "\t\t\tT7.MO_NUMBER,\n" +
                    "\t\t\tT7.PRO_SN,\n" +
                    "\t\t\tT7.PRO_QTY,\n" +
                    "\t\tCASE\n" +
                    "\t\t\t\tWHEN COALESCE ( T8.ERROR_COUNT, 0 ) > 0 THEN\n" +
                    "\t\t\t\tT7.PRO_QTY ELSE 0 \n" +
                    "\t\t\tEND AS NG_QTY,\n" +
                    "\t\t\tROW_NUMBER ( ) OVER ( PARTITION BY T7.MO_NUMBER, T7.PRO_SN ORDER BY T8.ERROR_COUNT, T7.CREATE_TIME DESC ) AS RN \n" +
                    "\t\tFROM\n" +
                    "\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
                    "\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
                    "\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
                    "\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
                    "\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_OUTPUT_ID\n" +
                    "\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
                    "\t\t\tINNER JOIN (\n" +
                    "\t\t\tSELECT A.IN_TIME,\n" +
                    "\t\t\t\tA.GROUP_CODE,\n" +
                    "\t\t\t\tA.MO_NUMBER,\n" +
                    "\t\t\t\tA.DATA_AUTH,\n" +
                    "\t\t\t\tA.PRO_SN \n" +
                    "\t\t\tFROM T_WIP_DETAIL A \n" +
                    "\t\t\tWHERE A.IN_TIME >= NOW( ) :: DATE \n" +
                    "\t\t\t\tAND A.IN_TIME < NOW( ) :: DATE + INTERVAL '1 DAY' \n" +
                    "\t\t\t\tAND A.DATA_AUTH =? \n" +
                    "\t\t\t) T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
                    "\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
                    "\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
                    "\t\t\tINNER JOIN T_WIP_DETAIL T7 ON T6.GROUP_CODE = T7.GROUP_CODE \n" +
                    "\t\t\tAND T6.MO_NUMBER = T7.MO_NUMBER \n" +
                    "\t\t\tAND T6.DATA_AUTH = T7.DATA_AUTH \n" +
                    "\t\t\tAND T6.PRO_SN = T7.PRO_SN\n" +
                    "\t\t\tLEFT JOIN ( SELECT WD_ID, COUNT ( 1 ) AS ERROR_COUNT FROM T_WIP_ERROR WHERE COALESCE ( IS_MISTAKE, 'N' ) <> 'Y' GROUP BY WD_ID ) T8 ON T8.WD_ID = T7.ID \n" +
                    "\t\tWHERE T3.AREA_ID =? \n" +
                    "\t\t) T10 \n" +
                    "\tWHERE\n" +
                    "\t\tT10.RN = 1 \n" +
                    "\tGROUP BY\n" +
                    "\t\tTO_CHAR( T10.IN_TIME, 'FMHH24' ) \n" +
                    "\t) T11\n" +
                    "\tLEFT JOIN (\n" +
                    "\tSELECT\n" +
                    "\t\tTO_CHAR( T8.IN_TIME, 'FMHH24' ) AS TIME_NAME,\n" +
                    "\t\tSUM ( T8.PRO_QTY ) AS INPUT_QTY \n" +
                    "\tFROM ( SELECT\n" +
                    "\t\t\tT6.IN_TIME,\n" +
                    "\t\t\tT6.MO_NUMBER,\n" +
                    "\t\t\tT6.PRO_SN,\n" +
                    "\t\t\tT6.PRO_QTY,\n" +
                    "\t\t\tROW_NUMBER ( ) OVER ( PARTITION BY T6.MO_NUMBER, T6.PRO_SN ORDER BY T6.IN_TIME DESC ) AS RN \n" +
                    "\t\tFROM\n" +
                    "\t\t\tT_CO_TECHNICS_ROUTE T1\n" +
                    "\t\t\tINNER JOIN T_CO_TECHNICS T2 ON T2.ID = T1.TECH_ID\n" +
                    "\t\t\tINNER JOIN T_PM_MO_BASE T3 ON T2.MO_NUMBER = T3.MO_NUMBER \n" +
                    "\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
                    "\t\t\tINNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.ID = T1.MO_INPUT_ID\n" +
                    "\t\t\tINNER JOIN T_CO_GROUP T5 ON T5.ID = T4.GROUP_ID\n" +
                    "\t\t\tINNER JOIN T_WIP_DETAIL T6 ON T6.GROUP_CODE = T5.GROUP_CODE \n" +
                    "\t\t\tAND T6.MO_NUMBER = T3.MO_NUMBER \n" +
                    "\t\t\tAND T6.DATA_AUTH = T5.DATA_AUTH\n" +
                    "\t\t\tINNER JOIN T_CO_AREA T7 ON T7.ID = T3.AREA_ID \n" +
                    "\t\tWHERE T6.IN_TIME >= NOW( ) :: DATE \n" +
                    "\t\t\tAND T6.IN_TIME < NOW( ) :: DATE + INTERVAL '1 DAY' \n" +
                    "\t\t\tAND T6.DATA_AUTH =? \n" +
                    "\t\t\tAND T3.AREA_ID =? \n" +
                    "\t\t) T8 \n" +
                    "\tWHERE RN = 1 \n" +
                    "\tGROUP BY TO_CHAR( T8.IN_TIME, 'FMHH24' ) \n" +
                    "\t) T12 ON T11.TIME_NAME = T12.TIME_NAME";
        }
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, areaId, dataAuth, areaId);
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        return list;
    }
}
