package moredev.datacenter.production.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.datacenter.production.dao.ProcessDirectRateDao;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @ClassName ProcessDirectRateDaoImpl
 * @Description TODO
 * @Author mkc
 * @Date 2024/4/17 10:05
 */
@Repository
public class ProcessDirectRateDaoImpl implements ProcessDirectRateDao {
    @Override
    public List<Map<String, Object>> queryProcessDirectRate(Map<String, Object> requestMap) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String chooseDate = requestMap.getOrDefault("chooseDate", "1").toString();
        // 根据7天维度进行分组
        String week = "\t\tTO_CHAR(\n" +
                "\t\t\tTO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) + (\n" +
                "\t\t\t\tCAST (\n" +
                "\t\t\t\t\tFLOOR (\n" +
                "\t\t\t\t\t\t(\n" +
                "\t\t\t\t\t\t\tTO_DATE( TO_CHAR( A.WORK_DATE, 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) - TO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) \n" +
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
                "\t\t\t\t\t\t\t\t\tTO_DATE( TO_CHAR( A.WORK_DATE, 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) - TO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) \n" +
                "\t\t\t\t\t\t\t\t) / 7 \n" +
                "\t\t\t\t\t\t\t) AS INTEGER \n" +
                "\t\t\t\t\t\t) + 1 \n" +
                "\t\t\t\t\t) * 7 - 1 \n" +
                "\t\t\t\t\t) > TO_DATE( to_char( TO_DATE( :endTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) THEN\n" +
                "\t\t\t\t\tTO_DATE( to_char( TO_DATE( :endTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) ELSE TO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) + (\n" +
                "\t\t\t\t\t\tCAST (\n" +
                "\t\t\t\t\t\t\tFLOOR (\n" +
                "\t\t\t\t\t\t\t\t(\n" +
                "\t\t\t\t\t\t\t\t\tTO_DATE( TO_CHAR( A.WORK_DATE, 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) - TO_DATE( to_char( TO_DATE( :startTime, 'YYYY-MM-DD HH24:MI:SS' ), 'yyyy-MM-dd' ), 'yyyy-MM-dd' ) \n" +
                "\t\t\t\t\t\t\t\t) / 7 \n" +
                "\t\t\t\t\t\t\t) AS INTEGER \n" +
                "\t\t\t\t\t\t) + 1 \n" +
                "\t\t\t\t\t) * 7 - 1 \n" +
                "\t\t\t\tEND,\n" +
                "\t\t\t\t'yyyy-MM-dd' \n" +
                "\t\t\t) ";
        String groupBy = StrKit.equals(chooseDate, "1") ? "\t\tTO_CHAR( A.WORK_DATE, 'yyyy-MM-dd' ) " :
                StrKit.equals(chooseDate, "2") ? week : "\t\tTO_CHAR( A.WORK_DATE, 'yyyy-MM' ) ";
        String sql = "SELECT DISTINCT\n" +
                "\tT.DATA_AUTH DATA_AUTH,\n" +
                "\tT.AREA_SN AREA_SN,\n" +
                "\tT.MO_NUMBER,\n" +
                "\tT.CREATE_USER,\n" +
                "\tT.DEPT_ID,\n" +
                "\tT.AREA_NAME,\n" +
                "\tF.ITEM_CODE MODEL_CODE,\n" +
                "\tF.ITEM_NAME MODEL_NAME,\n" +
                "\tF.ITEM_SPEC MODEL_SPEC,\n" +
                "\tE.MODEL_VER,\n" +
                "\tC.GROUP_NAME GROUP_NAME,\n" +
                "\t( T.OK_QTY + T.NG_QTY ) TOTAL_NUM,\n" +
                "\tT.OK_QTY AS OK_NUM,\n" +
                "\tT.NG_QTY AS NG_NUM,\n" +
                "\tROUND( T.OK_QTY / ( T.OK_QTY + T.NG_QTY ), 2 ) * 100 DIRECT_RATE,\n" +
                "\tT.EDIT_TIME,\n" +
                "\tT.WORK_DATE AS STATIS_DATE \n" +
                "FROM\n" +
                "\t(\n" +
                "\tSELECT\n" +
                "\t\tSUM( A.OK_QTY ) OK_QTY,\n" +
                "\t\tSUM( A.NG_QTY ) NG_QTY,\n" +
                "\t\tA.DATA_AUTH,\n" +
                "\t\tA.MO_NUMBER,\n" +
                "\t\tB.GROUP_ID,\n" +
                "\t\tA.CREATE_USER,\n" +
                "\t\tA.DEPT_ID,\n" +
                groupBy +
                "AS WORK_DATE,\n" +
                "\t\tA.AREA_SN,\n" +
                "\t\tT11.AREA_NAME,\n" +
                "\t\tA.EDIT_TIME \n" +
                "\tFROM\n" +
                "\t\tT_MID_GROUP_STATISTIC A\n" +
                "\t\tLEFT JOIN T_CO_TECHNICS_ROUTE_GROUP B ON A.GROUP_ID = B.ID\n" +
                "\t\tLEFT JOIN T_CO_AREA T11 ON T11.ID = A.AREA_SN \n" +
                "\t\tAND A.DATA_AUTH = B.DATA_AUTH \n" +
                "\tWHERE\n" +
                "\t\tA.WORK_DATE BETWEEN TO_DATE( :startTime, 'yyyy-MM-dd HH24:mi:ss' ) AND TO_DATE( :endTime, 'yyyy-MM-dd HH24:mi:ss' ) \n" +
                "\tGROUP BY\n" +
                "\t\tB.GROUP_CODE,\n" +
                "\t\tWORK_DATE,\n" +
                "\t\tA.DATA_AUTH,\n" +
                "\t\tA.MO_NUMBER,\n" +
                "\t\tB.GROUP_ID,\n" +
                "\t\tA.CREATE_USER,\n" +
                "\t\tA.DEPT_ID,\n" +
                "\t\tA.AREA_SN,\n" +
                "\t\tT11.AREA_NAME,\n" +
                "\t\tA.EDIT_TIME \n" +
                "\t) T\n" +
                "\tLEFT JOIN T_CO_GROUP C ON T.GROUP_ID = C.ID \n" +
                "\tAND T.DATA_AUTH = C.DATA_AUTH\n" +
                "\tLEFT JOIN T_PM_MO_BASE D ON T.MO_NUMBER = D.MO_NUMBER \n" +
                "\tAND T.DATA_AUTH = D.DATA_AUTH\n" +
                "\tLEFT JOIN T_CO_BOM E ON D.MODEL_CODE_id = E.id \n" +
                "\tAND D.DATA_AUTH = E.DATA_AUTH\n" +
                "\tLEFT JOIN T_CO_ITEM F ON E.ITEM_CODE_ID = F.ID \n" +
                "\tAND T.DATA_AUTH = F.DATA_AUTH \n" +
                "WHERE\n" +
                "\tC.GROUP_TYPE = '2' \n" +
                "\tAND ( ( coalesce( T.OK_QTY, 0 ) ) + coalesce( T.NG_QTY, 0 ) ) <> 0 \n" +
                (ObjectKit.isNotEmpty(requestMap.get("areaName")) ? "\tAND T.AREA_NAME = :areaName \n" : "") +
                (ObjectKit.isNotEmpty(requestMap.get("dataAuth")) ? "\tAND T.DATA_AUTH = :dataAuth \n" :
                        "\tAND T.DATA_AUTH IN (SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = :userId ) \n") +
                (ObjectKit.isNotEmpty(requestMap.get("groupName")) ? "\tAND C.GROUP_NAME = :groupName \n" : "") +
                (ObjectKit.isNotEmpty(requestMap.get("modelCode")) ? "\tAND F.ITEM_CODE = :modelCode \n" : "") +
                (ObjectKit.isNotEmpty(requestMap.get("moNumber")) ? "\tAND T.MO_NUMBER = :moNumber \n" : "") +
                "ORDER BY\n" +
                "\tSTATIS_DATE ASC";
        return daoSupport.queryForMapList(sql, requestMap);
    }
}
