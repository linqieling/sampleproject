package moredev.datacenter.production.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.datacenter.production.dao.DirectRateDao;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @ClassName DirectRateDaoImpl
 * @Description TODO
 * @Author mkc
 * @Date 2024/4/16 10:04
 */
@Repository
public class DirectRateDaoImpl implements DirectRateDao {
    @Override
    public List<Map<String, Object>> queryDirectRateData(Map<String, Object> requestMap) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String chooseDate = requestMap.getOrDefault("chooseDate", "1").toString();
        // 根据7天维度进行分组
        String week = "\t\tTO_CHAR(\n" +
                "\t\t\tTO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) + (\n" +
                "\t\t\t\tCAST (\n" +
                "\t\t\t\t\tFLOOR (\n" +
                "\t\t\t\t\t\t(\n" +
                "\t\t\t\t\t\t\tTO_DATE( TO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) - TO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) \n" +
                "\t\t\t\t\t\t) / 7 \n" +
                "\t\t\t\t\t) AS INTEGER \n" +
                "\t\t\t\t) \n" +
                "\t\t\t) * 7,\n" +
                "\t\t\t'yyyy-MM-dd' \n" +
                "\t\t\t) || '~' || TO_CHAR(\n" +
                "\t\tCASE\n" +
                "\t\t\t\t\n" +
                "\t\t\t\tWHEN (\n" +
                "\t\t\t\t\tTO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) + (\n" +
                "\t\t\t\t\t\tCAST (\n" +
                "\t\t\t\t\t\t\tFLOOR (\n" +
                "\t\t\t\t\t\t\t\t(\n" +
                "\t\t\t\t\t\t\t\t\tTO_DATE( TO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) - TO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) \n" +
                "\t\t\t\t\t\t\t\t) / 7 \n" +
                "\t\t\t\t\t\t\t) AS INTEGER \n" +
                "\t\t\t\t\t\t) + 1 \n" +
                "\t\t\t\t\t) * 7 - 1 \n" +
                "\t\t\t\t\t) > TO_DATE( to_char( TO_DATE( :endTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) THEN\n" +
                "\t\t\t\t\tTO_DATE( to_char( TO_DATE( :endTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) ELSE TO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) + (\n" +
                "\t\t\t\t\t\tCAST (\n" +
                "\t\t\t\t\t\t\tFLOOR (\n" +
                "\t\t\t\t\t\t\t\t(\n" +
                "\t\t\t\t\t\t\t\t\tTO_DATE( TO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) - TO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) \n" +
                "\t\t\t\t\t\t\t\t) / 7 \n" +
                "\t\t\t\t\t\t\t) AS INTEGER \n" +
                "\t\t\t\t\t\t) + 1 \n" +
                "\t\t\t\t\t) * 7 - 1 \n" +
                "\t\t\t\tEND,\n" +
                "\t\t\t\t'yyyy-MM-dd' \n" +
                "\t\t\t) ";
        String groupBy = StrKit.equals(chooseDate, "1") ? "\t\tTO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ) " :
                StrKit.equals(chooseDate, "2") ? week : "\t\tTO_CHAR( T.WORK_DATE, 'yyyy-MM' ) ";
        String sql = "SELECT DISTINCT\n" +
                "\tB.AREA_SN,\n" +
                "\tCOALESCE( T4.AREA_NAME, T5.AREA_NAME ) AS AREA_NAME,\n" +
                "\tT1.MODEL_CODE_ID,\n" +
                "\tT2.ITEM_CODE,\n" +
                "\tde.name AS DATA_AUTH_NAME,\n" +
                "\tT2.ITEM_NAME MODEL_NAME,\n" +
                "\tT2.ITEM_SPEC MODEL_SPEC,\n" +
                "\tT3.DATA_AUTH DATA_AUTH,\n" +
                "\tCOALESCE( B.OK_QTY, 0 ) OK_NUM,\n" +
                "\tCOALESCE( B.NG_QTY, 0 ) NG_NUM,\n" +
                "\tB.OK_QTY + B.NG_QTY TOTAL_NUM,\n" +
                "\tROUND(\n" +
                "\t\tCOALESCE( B.OK_QTY, 0 ) /\n" +
                "\tCASE\n" +
                "\t\t\t\n" +
                "\t\t\tWHEN ( COALESCE( B.OK_QTY, 0 ) + COALESCE( B.NG_QTY, 0 ) ) = 0 THEN\n" +
                "\t\t\t1 ELSE COALESCE( B.OK_QTY, 0 ) + COALESCE( B.NG_QTY, 0 ) \n" +
                "\t\tEND,\n" +
                "\t\t2 \n" +
                "\t) * 100 DIRECT_RATE,\n" +
                "\tB.WORK_DATE AS STATIS_DATE \n" +
                "FROM\n" +
                "\t(\n" +
                "\tSELECT\n" +
                "\t\tT.AREA_SN,\n" +
                "\t\tT.MO_NUMBER,\n" +
                "\t\tT.DATA_AUTH,\n" +
                "\t\tSUM( T.OK_QTY ) OK_QTY,\n" +
                "\t\tSUM( T.NG_QTY ) NG_QTY,\n" +
                groupBy +
                "AS WORK_DATE \n" +
                "\tFROM\n" +
                "\t\tT_MID_GROUP_STATISTIC T \n" +
                "\tWHERE\n" +
                "\t\tT.WORK_DATE BETWEEN TO_DATE( :startTime, 'yyyy-MM-dd HH24:mi:ss' ) AND TO_DATE( :endTime, 'yyyy-MM-dd HH24:mi:ss' )  \n" +
                "\tGROUP BY\n" +
                "\t\tT.AREA_SN,\n" +
                "\t\tWORK_DATE,\n" +
                "\t\tT.DATA_AUTH,\n" +
                "\t\tT.MO_NUMBER \n" +
                "\t) B\n" +
                "\tLEFT JOIN T_PM_MO_BASE T1 ON T1.MO_NUMBER = B.MO_NUMBER \n" +
                "\tAND T1.DATA_AUTH = B.DATA_AUTH\n" +
                "\tLEFT JOIN T_CO_BOM bom ON bom.id = MODEL_CODE_ID\n" +
                "\tLEFT JOIN T_CO_ITEM T2 ON bom.ITEM_CODE_ID = T2.id \n" +
                "\tAND T1.DATA_AUTH = T2.DATA_AUTH\n" +
                "\tLEFT JOIN SY_DEPT T3 ON B.DATA_AUTH = T3.DATA_AUTH\n" +
                "\tLEFT JOIN sy_dept de ON t3.data_auth = de.id\n" +
                "\tLEFT JOIN T_CO_AREA T4 ON B.AREA_SN = T4.ID\n" +
                "\tLEFT JOIN T_CO_AREA T5 ON B.AREA_SN = T5.AREA_SN \n" +
                "WHERE\n" +
                "\t1 = 1 \n" +
                (ObjectKit.isNotEmpty(requestMap.get("areaSn")) ? "\tAND B.AREA_SN = :areaSn \n" : "") +
                (ObjectKit.isNotEmpty(requestMap.get("itemCode")) ? "\tAND T2.ITEM_CODE = :itemCode \n" : "") +
                (ObjectKit.isNotEmpty(requestMap.get("dataAuth")) ? "\tAND T3.DATA_AUTH = :dataAuth \n" :
                        "\tAND T3.DATA_AUTH IN (SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = :userId ) \n") +
                "ORDER BY\n" +
                "\tSTATIS_DATE DESC";
        return daoSupport.queryForMapList(sql, requestMap);
    }
}
