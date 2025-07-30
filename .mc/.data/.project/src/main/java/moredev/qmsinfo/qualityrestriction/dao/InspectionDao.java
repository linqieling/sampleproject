package moredev.qmsinfo.qualityrestriction.dao;

import com.more.buss.db.recheckmanage.RecheckDetail;
import com.more.buss.db.recheckmanage.RecheckDoc;
import com.more.buss.db.stockmateria.WmsStock;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.*;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.qmsinfo.qualityrestriction.model.entity.*;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDetail;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDetail;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Types;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wangxiang
 * @ClassName: InspectionDao
 * @Description: 检验单相关持久层操作
 * @date 2022-11-04 18:43:00
 */
public class InspectionDao {
    private static Logger logging = LoggerFactory.getLogger(InspectionDao.class);

    /**
     * @param docNo
     * @param dataAuth
     * @return List<Map < String, Object>>
     * @MethodName: getInspectParentSn
     * @Description: 检验单 -获取母本数据
     * @author wangxiang
     * @date 2022-11-04 18:47:11
     */
    public static List<Map<String, Object>> getInspectParentSn(String docNo, String dataAuth) {
        StringBuffer sb = new StringBuffer();
        sb.append(" SELECT T1.ID, T1.ITEM_SN,T1.TEST_RESULT,T3.VALUE AS TEST_RESULT_NAME, ");
        sb.append("  T1.DOC_ID AS DOC_NO,T1.ITEM_QTY,T1.TEST_QTY, T1.LOSS_QTY,T1.ERROR_QTY,T2.ITEM_CODE, ");
        sb.append(" T1.TEST_USER, T4.NAME  TEST_USER_NAME, T1.TEST_TIME,T1.SAMPLING_USER,  ");
        sb.append(" T5.NAME  SAMPLING_USER_NAME,T1.SAMPLING_TIME, T1.RETURN_USER,   ");
        sb.append(" T6.NAME  RETURN_USER_NAME, T1.RETURN_TIME  ");
        sb.append(" FROM T_QM_INSPECT_PARENT_INFO T1  ");
        sb.append(" LEFT JOIN T_QM_INSPECT_INFO  T2  ON T1.ID  = T2.DOC_ID AND T1.DATA_AUTH = T2.DATA_AUTH  ");
        sb.append(" LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE = 'TEST_RESULT' AND T3.CODE = T1.TEST_RESULT ");
        sb.append(" LEFT JOIN SY_USER T4  ON T4.ID = T1.TEST_USER ");
        sb.append(" LEFT JOIN SY_USER T5 ON T5.ID = T1.SAMPLING_USER ");
        sb.append(" LEFT JOIN SY_USER T6 ON T6.ID = T1.RETURN_USER ");
        sb.append(" WHERE T1.DOC_ID = ? AND T1.DATA_AUTH = ? ");
        sb.append(" ORDER BY T1.ITEM_SN ");
        return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), new Object[]{docNo, dataAuth});
    }

    /**
     * @Description: 获取检验单抽样方案项目类型信息母表关联子表
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Author: yy
     * @ChangeLog: 2022-10-17 yy 创建方法
     */
    public static List<Map<String, Object>> getSchemeInfoNew(String docNo, String dataAuth) {
        String sql = "";
        // 2020- 11-26 zqh
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            sql = " SELECT  row_number() over() as ROWNUM , ";
        } else {
            sql = " SELECT ROWNUM, ";
        }
        // 2024/07/25 lj #37794  T5.DICT_CODE = 'QMS_TEST_LEVEL'改为T5.DICT_CODE = 'TEST_LEVEL'
        sql += "  TA1.* FROM (SELECT TA1.ID,T1.PLAN_NAME,T2.VALUE AS SAMPLE_SCHEME,T.TEST_ITEM_TYPE TEST_ITEM_TYPE_VALUE, T3.VALUE     AS TEST_ITEM_TYPE, "
                + "               T4.VALUE     AS ERROR_LEVEL, " + "               T5.VALUE     AS TEST_LEVEL, "
                + "               T.TEST_GRADE, " + "               TA1.AQL_VALUE, " + "               TA1.AC_VALUE, "
                + "               TA1.RE_VALUE, " + "               T.PLAN_QTY, " + "               T.REAL_QTY, "
                + "               TA1.ERROR_QTY, " + "               T7.VALUE     AS TEST_RESULT "
                + "          FROM T_QM_INSPECT_SCHEME_INFO T "
                + "          LEFT JOIN T_QM_INSPECT_SCHEME_INFO_SUB TA1  ON TA1.MAIN_ID = T.ID "
                + "          LEFT JOIN T_QM_SAMPLING_PLAN T1   ON T1.ID = T.PLAN_ID AND T.DATA_AUTH = T1.DATA_AUTH "
                + "          LEFT JOIN SY_DICT_VAL T2  ON T1.SAMPLE_SCHEME = T2.CODE  AND T2.DICT_CODE = 'SAMPLE_SCHEME' "
                + "          LEFT JOIN SY_DICT_VAL T3  ON T3.CODE = T.TEST_ITEM_TYPE  AND T3.DICT_CODE = 'TEST_ITEM_TYPE' "
                + "          LEFT JOIN SY_DICT_VAL T4  ON T4.CODE = TA1.ERROR_LEVEL   AND T4.DICT_CODE = 'ERROR_LEVEL' "
                + "          LEFT JOIN SY_DICT_VAL T5  ON T5.CODE = T.TEST_LEVEL  AND T5.DICT_CODE = 'TEST_LEVEL' "
                + "          LEFT JOIN SY_DICT_VAL T7  ON T.TEST_RESULT = T7.CODE  AND T7.DICT_CODE = 'TEST_RESULT' "
                + "          WHERE T.DOC_ID = ?  AND T.DATA_AUTH = ? "
                + "          ORDER BY T.TEST_ITEM_TYPE,TA1.ERROR_LEVEL DESC) TA1 ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        return list;
    }

    /**
     * @Description: 获取检验项目中间表信息 以及应抽数已抽数
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Author: yy
     * @ChangeLog: 2022-10-13 yy 创建方法
     */
    public static List<Map<String, Object>> getMidItemQtyInfo(String docNo, String dataAuth, String itemSn) {
        String sql = "";
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            sql = "SELECT  row_number() over() as rownum , \r\n" +
                    "			T.ID,        T.TEST_ITEM_SN,        T.TEST_ITEM_TYPE,\r\n" +
                    "					       T1.VALUE AS ITEM_TYPE_NAME,        T.TEST_ITEM_NAME,        T.TEST_RANGE,\r\n" +
                    "					       T2.VALUE AS RANGE,        T.TEST_UNIT,        T3.VALUE AS UNIT,\r\n" +
                    "					       T.MAX_VALUE,        T.MIN_VALUE,        T.TEST_WAY,\r\n" +
                    "					       T4.VALUE AS WAY,        COALESCE(T.TEST_CONTENT, '') AS TEST_CONTENT,\r\n" +
                    "					       T.TEST_ORDER,        T8.TEST_DEVICE,  (SELECT T1.DEVICE_NAME FROM T_CO_DEVICE T1 WHERE T1.DEVICE_SN=T8.TEST_DEVICE AND T1.DATA_AUTH=T.DATA_AUTH ) DEVICE_NAME,\r\n" +
                    "					       T5.PLAN_QTY, coalesce((SELECT SUM(TC1.TEST_QTY) FROM T_QM_INSPECT_ITEM_INFO TC1\r\n" +
                    "								WHERE TC1.TEST_ITEM_SN = T.TEST_ITEM_SN AND TC1.DATA_AUTH=T.DATA_AUTH AND TC1.DOC_ID=T.DOC_ID),0) REAL_QTY,\r\n" +
                    "					       T6.UPLOADFILE_FLAG,T6.TEST_DEVICE_TYPE, T8.MEMO    FROM T_QM_INSPECT_MID_ITEM_INFO T  \r\n" +
                    "								 \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T1 ON T.TEST_ITEM_TYPE = T1.CODE  AND T1.DICT_CODE = 'TEST_ITEM_TYPE' \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T2  ON T2.CODE = T.TEST_RANGE  AND T2.DICT_CODE = 'TEST_RANGE' \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T3  ON T3.CODE = T.TEST_UNIT AND T3.DICT_CODE = 'TEST_UNIT' \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T4  ON T4.CODE = T.TEST_WAY AND T4.DICT_CODE = 'TEST_WAY' \r\n" +
                    "					  LEFT JOIN (SELECT *              FROM (SELECT TA1.ERROR_LEVEL,\r\n" +
                    "					                          TA1.PLAN_QTY,                           TA1.REAL_QTY,\r\n" +
                    "					                          TA1.DOC_ID,                           TA1.DATA_AUTH,\r\n" +
                    "					                          TA1.TEST_ITEM_TYPE,\r\n" +
                    "					                          ROW_NUMBER() OVER(PARTITION BY TEST_ITEM_TYPE ORDER BY PLAN_QTY DESC) RN\r\n" +
                    "					                     FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" +
                    "					                    WHERE TA1.DOC_ID = ? AND TA1.DATA_AUTH = ? ) TA\r\n" +
                    "					            WHERE TA.RN <= 1) T5  ON T5.DOC_ID = T.DOC_ID  AND T5.TEST_ITEM_TYPE = T.TEST_ITEM_TYPE  AND T5.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "					  LEFT JOIN T_QM_TEST_ITEM T6  ON T6.TEST_ITEM_SN = T.TEST_ITEM_SN AND T6.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "					  LEFT JOIN T_QM_INSPECT_PARENT_INFO T7 ON T.DOC_ID = T7.DOC_ID  AND T7.DATA_AUTH = T.DATA_AUTH " +
                    "                    LEFT JOIN T_QM_INSPECT_ITEM_INFO T8 ON T7.DOC_ID = T8.DOC_ID AND T8.TEST_ITEM_SN = T.TEST_ITEM_SN  AND T8.DATA_AUTH = T.DATA_AUTH\r\n " +
                    "					 AND T7.ITEM_SN = T8.ITEM_SN WHERE T.DOC_ID = ?     AND T.DATA_AUTH =? ";
        } else {
            sql = "SELECT ROWNUM,\r\n" +
                    "       T.ID,\r\n" +
                    "       T.TEST_ITEM_SN,\r\n" +
                    "       T.TEST_ITEM_TYPE,\r\n" +
                    "       T1.VALUE AS ITEM_TYPE_NAME,\r\n" +
                    "       T.TEST_ITEM_NAME,\r\n" +
                    "       T.TEST_RANGE,\r\n" +
                    "       T2.VALUE AS RANGE,\r\n" +
                    "       T.TEST_UNIT,\r\n" +
                    "       T3.VALUE AS UNIT,\r\n" +
                    "       T.MAX_VALUE,\r\n" +
                    "       T.MIN_VALUE,\r\n" +
                    "       T.TEST_WAY,\r\n" +
                    "       T4.VALUE AS WAY,\r\n" +
                    "       COALESCE(T.TEST_CONTENT, '') AS TEST_CONTENT,\r\n" +
                    "       T.TEST_ORDER,\r\n" +
                    "       T8.TEST_DEVICE,\r\n" +
                    "       (SELECT T1.DEVICE_NAME FROM T_CO_DEVICE T1 WHERE T1.DEVICE_SN=T8.TEST_DEVICE AND T1.DATA_AUTH=T.DATA_AUTH ) DEVICE_NAME,\r\n" +
                    "       T5.PLAN_QTY,\r\n" +
                    "       NVL((SELECT SUM(TC1.TEST_QTY)\r\n" +
                    "             FROM T_QM_INSPECT_ITEM_INFO TC1\r\n" +
                    "            WHERE TC1.TEST_ITEM_SN = T.TEST_ITEM_SN\r\n" +
                    "              AND TC1.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "              AND TC1.DOC_ID = T.DOC_ID),\r\n" +
                    "           0) REAL_QTY,\r\n" +
                    "       T6.UPLOADFILE_FLAG,T6.TEST_DEVICE_TYPE,\r\n" +
                    "		T8.MEMO " +
                    "  FROM T_QM_INSPECT_MID_ITEM_INFO T\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T1\r\n" +
                    "    ON T.TEST_ITEM_TYPE = T1.CODE\r\n" +
                    "   AND T1.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T2\r\n" +
                    "    ON T2.CODE = T.TEST_RANGE\r\n" +
                    "   AND T2.DICT_CODE = 'TEST_RANGE'\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T3\r\n" +
                    "    ON T3.CODE = T.TEST_UNIT\r\n" +
                    "   AND T3.DICT_CODE = 'TEST_UNIT'\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                    "    ON T4.CODE = T.TEST_WAY\r\n" +
                    "   AND T4.DICT_CODE = 'TEST_WAY'\r\n" +
                    "  LEFT JOIN (SELECT *\r\n" +
                    "               FROM (SELECT TA1.ERROR_LEVEL,\r\n" +
                    "                            TA1.PLAN_QTY,\r\n" +
                    "                            TA1.REAL_QTY,\r\n" +
                    "                            TA1.DOC_ID,\r\n" +
                    "                            TA1.DATA_AUTH,\r\n" +
                    "                            TA1.TEST_ITEM_TYPE,\r\n" +
                    "                            ROW_NUMBER() OVER(PARTITION BY TEST_ITEM_TYPE ORDER BY PLAN_QTY DESC) RN\r\n" +
                    "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" +
                    "                      WHERE TA1.DOC_ID = ?\r\n" +
                    "                        AND TA1.DATA_AUTH = ?) TA\r\n" +
                    "              WHERE TA.RN <= 1) T5\r\n" +
                    "    ON T5.DOC_ID = T.DOC_ID\r\n" +
                    "   AND T5.TEST_ITEM_TYPE = T.TEST_ITEM_TYPE\r\n" +
                    "   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_QM_TEST_ITEM T6\r\n" +
                    "    ON T6.TEST_ITEM_SN = T.TEST_ITEM_SN\r\n" +
                    "   AND T6.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_QM_INSPECT_PARENT_INFO T7 \r\n" +
                    "    ON T.DOC_ID = T7.DOC_ID \r\n" +
                    "  AND T7.DATA_AUTH = T.DATA_AUTH \r\n" +
                    " LEFT JOIN T_QM_INSPECT_ITEM_INFO T8 \r\n" +
                    " ON T7.DOC_ID = T8.DOC_ID AND T8.TEST_ITEM_SN = T.TEST_ITEM_SN  AND T8.DATA_AUTH = T.DATA_AUTH \r\n" +
                    " AND T7.ITEM_SN = T8.ITEM_SN WHERE T.DOC_ID = ? \r\n" +
                    "   AND T.DATA_AUTH = ? ";
        }
        //2024.4.19 hesh 修复bug37593
        // 增加排序功能 ORDER BY T.TEST_ORDER, T.CREATE_TIME 2024/11/04 lj 
        List<Map<String, Object>> list = null;
        if (!StrKit.isEmpty(itemSn)) {
            sql += " AND T7.ITEM_SN = ? " +
                    " ORDER BY T.TEST_ORDER, T.CREATE_TIME ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{docNo, dataAuth, docNo, dataAuth, itemSn});
        } else {
            sql += " AND T7.ITEM_SN = (SELECT item_sn FROM T_QM_INSPECT_PARENT_INFO WHERE DOC_ID = ? \r\n" +
                    "   ORDER by create_time asc FETCH FIRST 1 ROWS only)" +
                    " ORDER BY T.TEST_ORDER, T.CREATE_TIME ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{docNo, dataAuth, docNo, dataAuth, docNo});
        }
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        List<Map<String, Object>> sortedList = (List<Map<String, Object>>) list.stream()
                .sorted(Comparator.comparing(map -> (Comparable) map.get("age"), Comparator.nullsLast(Comparator.naturalOrder()))) 
                .collect(Collectors.toList());

        return sortedList;
    }

    /**
     * @Description: 获取母本信息
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Param: itemSn 物料SN
     * @Author: wzy
     * @ChangeLog: 2020-8-13 wzy 创建方法 2021-9-23 wzy 过滤掉未检验的数据
     */
    public static List<Map<String, Object>> getParentInfo(String docNo, String dataAuth, String itemSn, String status) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String sql = "";
        if (dbtype.equals("pg")) {
            sql = " SELECT  row_number() over() as rownum , ";
        } else {
            sql = " SELECT ROWNUM, ";
        }
        Map<String, String> map = MapKit.newHashMap();
        sql += "  T.ID,T.ITEM_SN,T.ITEM_QTY,T.TEST_QTY,T.LOSS_QTY,T.ERROR_QTY,"
                + " T.TEST_RESULT,T1.VALUE AS TRESULT, T2.NAME AS TEST_USER, "
                + " TO_CHAR(T.TEST_TIME,'YYYY-MM-DD HH24:MI:SS') AS TEST_TIME,T.MEMO,T3.VR_VALUE,"
                + " T.SAMPLING_FLAG,T.SAMPLING_QTY " + " FROM T_QM_INSPECT_PARENT_INFO T "
                + " LEFT JOIN SY_DICT_VAL T1 " + " ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT' "
                + " LEFT JOIN SY_USER T2 " + " ON T2.ID = T.TEST_USER " + " LEFT JOIN T_SYS_PARAMETER_INI T3 "
                + " ON 1=1 AND T3.VR_CLASS = 'QM007' AND T.DATA_AUTH=T3.DATA_AUTH "
                + " WHERE T.DOC_ID=:docNo AND T.DATA_AUTH=:dataAuth ";
        map.put("docNo", docNo);
        map.put("dataAuth", dataAuth);
        if (StrKit.isNotBlank(itemSn)) {
            sql += " AND T.ITEM_SN=:itemSn ";
            map.put("itemSn", itemSn);
        }
        if (StrKit.isNotBlank(status)) {
            sql += " AND T.TEST_STATUS=:status ";
            map.put("status", status);
        }
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, map);
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        return list;
    }

    /**
     * @Description: 获取判定结果和自动审核标志, 替换方式
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static Map<String, Object> getToExamine(String docNo, String dataAuth, String testStep) {
        //2024.4.23 hesh 修复bug编号 38673
        Map<String, Object> map;
        List<Map<String, Object>> list = null;
        if (testStep.equals("2") || testStep.equals("3")) {
            String sql = "SELECT T.JUDGE_MODE, T.IS_AUTO_AUDIT,T.PRICESS_MODE,T.NCR_GEN_TYPE "
                    + " FROM T_QM_SAMPLE_CONFIG T " + " LEFT JOIN T_QM_INSPECT_INFO T2 "
                    + " ON T.TEST_STEP = T2.TEST_STEP " + " AND T.ID = T2.CONFIG_ID "
                    + " AND T2.DATA_AUTH = T.DATA_AUTH " + " WHERE T2.DOC_NO = ? AND T.DATA_AUTH=? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo, dataAuth});
        } else {
            String sql = "SELECT T.JUDGE_MODE, T.IS_AUTO_AUDIT,T.PRICESS_MODE,T.MRB_GEN_TYPE "
                    + " FROM T_QM_SAMPLE_CONFIG T " + " LEFT JOIN T_QM_INSPECT_INFO T2 "
                    + " ON T.TEST_STEP = T2.TEST_STEP " + " AND T.ID = T2.CONFIG_ID "
                    + " AND T2.DATA_AUTH = T.DATA_AUTH " + " WHERE T2.DOC_NO = ? AND T.DATA_AUTH=? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo, dataAuth});
        }
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        return (list.size() == 0 || list == null) ? null : list.get(0);
    }

    /**
     * @Description: 获取检验项目类型
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-11 wzy 创建方法
     */
    public static List<Map<String, Object>> getMidItemType(String docNo, String dataAuth) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String tagSql2 = " SELECT ROWNUM ";
        if (dbtype.equals("pg")) {
            tagSql2 = " SELECT  row_number() over() as ROWNUM  ";
        } else {
            tagSql2 = " SELECT ROWNUM  ";
        }
        tagSql2 = tagSql2 + ",B.* FROM ( SELECT distinct T1.TEST_ITEM_TYPE ITEM_TYPE, G.VALUE AS ITEM_TYPE_NAME"
                + "			  FROM T_QM_INSPECT_MID_ITEM_INFO T1" + "			  LEFT JOIN SY_DICT_VAL G"
                + "			    ON T1.TEST_ITEM_TYPE = G.CODE" + "			   AND G.DICT_CODE = 'TEST_ITEM_TYPE'"
                + "			 WHERE T1.DOC_ID = ?" + "			   AND T1.DATA_AUTH = ?"
                + "			 ORDER BY T1.TEST_ITEM_TYPE) B";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(tagSql2,
                new Object[]{docNo, dataAuth});
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        return list;
    }

    /**
     * @param docNo
     * @param dataAuth
     * @param dataId
     * @return List<Map < String, Object>>
     * @MethodName: getRecheckDetailByDocNo
     * @Description: 获取复检单详情数据
     * @author wangxiang
     * @date 2022-11-07 18:00:14
     */
    public static List<Map<String, Object>> getRecheckDetailByDocNo(String docNo, String dataAuth, String dataId) {
        String sql = "SELECT T.* FROM T_QM_RECHECK_DETAIL T"
                + "   LEFT JOIN T_QM_RECHECK_DOC T2  ON T2.ID = T.DOC_ID AND T2.DATA_AUTH = T.DATA_AUTH"
                + "   LEFT JOIN T_QM_INSPECT_INFO T3 ON T3.DOC_NO = T2.TEST_DOC AND T3.DATA_AUTH = T.DATA_AUTH "
                + "   WHERE T3.DOC_NO = ?  AND T3.DATA_AUTH = ? AND T3.ID = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth, dataId});
        return list;
    }

    /**
     * @param docNo    单号
     * @param dataAuth 组织机构
     * @param itemSn   物料sn
     * @param type     1---》删除多样本sn检验项目 2.删除样本sn检验项目
     * @MethodName: delInsItem
     * @Description: 删除多余的检验项目
     * @author wangxiang
     * @date 2022-11-07 19:34:04
     */
    public static void delInsItem(String docNo, String dataAuth, String itemSn, String type) {
        String delSql = " DELETE  FROM T_QM_INSPECT_ITEM_INFO   WHERE DOC_ID=? AND DATA_AUTH = ? AND ITEM_SN= ? ";

        delSql += type.equals("1") ? " AND ITEM_SUB_SN IS NOT NULL " : " AND ITEM_SUB_SN IS NULL ";

        ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[]{docNo, dataAuth, itemSn});
    }

    /**
     * @Description: 重置检验母本信息
     * @Param: errorQty 不良数
     * @Param: realQty 实抽数
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-20 wzy 创建方法 sr 2021年8月9日 添加类型转换
     */
    public static void editInsSchemeNum(String errorQty, String realQty, String docNo, String dataAuth) {
        String editSql = " UPDATE T_QM_INSPECT_SCHEME_INFO  " + " SET ERROR_QTY = ?, "
                + " REAL_QTY  = ?   WHERE  DOC_ID=? AND DATA_AUTH=? ";

        int interrorQty = Integer.parseInt(errorQty);
        int intrealQty = Integer.parseInt(realQty);
        ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[]{interrorQty, intrealQty, docNo, dataAuth});
    }

    // 查询参数配置
    public static List<Map<String, Object>> getParameterInfo(String vrClass, String dataAuth) {
        String sql = "SELECT VR_CLASS,DEL_FLAG,PRG_NAME,VR_DESC,VR_FUNC,VR_ITEM,"
                + "VR_TYPE,VR_VALUE FROM T_SYS_PARAMETER_INI WHERE VR_CLASS=? and data_auth=? ";
        List<Map<String, Object>> caIdLists = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{vrClass, dataAuth});
        return caIdLists;
    }

    /**
     * @Description: 判断检验单抽样方案项目类型信息是否存在
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Param: testItemType 检验项目类型
     * @Author: wzy
     * @ChangeLog: 2020-9-17 wzy 创建方法 checkSchemeInfo
     */
    public static int checkSchemeInfo(String docNo, String dataAuth, String testItemType) {
        String sql = "SELECT COUNT(1) " + " FROM T_QM_INSPECT_SCHEME_INFO T "
                + " WHERE T.DOC_ID = ? AND T.DATA_AUTH=? AND TEST_ITEM_TYPE=? ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{docNo, dataAuth, testItemType});
        return count;
    }

    /**
     * @Description: 判断检验单抽样方案项目类型信息是否存在
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Param: testItemType 检验项目类型
     * @Author: wzy
     * @ChangeLog: 2020-9-17 wzy 创建方法 checkSchemeInfo
     */
    public static int checkSchemeInfo(String docNo, String dataAuth, String testItemType, String errorLevel) {
        String sql = "SELECT 1 "
                + " FROM T_QM_INSPECT_SCHEME_INFO T LEFT JOIN T_QM_INSPECT_SCHEME_INFO_SUB T2 ON T.ID = T2.MAIN_ID "
                + " WHERE T.DOC_ID = ? AND T.DATA_AUTH=? AND T.TEST_ITEM_TYPE=? " + " AND T2.ERROR_LEVEL =? ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql,
                new Object[]{docNo, dataAuth, testItemType, errorLevel});
        return count;
    }

    public static Map<String, Object> getInsPectByDocNo(String docNo, String dataAuth) {
        String sql = " SELECT TEST_STEP,SEND_DEPT,ITEM_CODE_ID AS ITEM_CODE,CUST_ID AS CUST_CODE,SUPPLIER_ID AS SUPPLIER_CODE,"
                + " SEND_QTY,INSEPCT_GRADE,TYPE_SETTING_ID,AREA_SN " + " FROM T_QM_INSPECT_INFO T "
                + " WHERE T.DOC_NO=? AND T.DATA_AUTH = ? ";
        Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{docNo, dataAuth});
        return map;
    }

    /**
     * @Description: 通过品质单号校验类型
     * @Param: docNo 品质单号
     * @Param: dataAuth 组织机构
     * @Param: sampleType 检验项目类型
     * @Param: errorGrade 不良等级
     * @Author: wzy
     * @ChangeLog: 2020-9-17 wzy 创建方法 2022-10-28 yy 抽样方案不为 GB/T2828.1-2012时候
     * 不校验ERROR_LEVEL
     */
    public static int checkSampleType(String docNo, String dataAuth, String sampleType, String errorGrade,
                                      String insepctGrade) {

        String sql = "SELECT 1 FROM T_QM_SAMPLE_TYPE_SETTING_SUB  T "
                + " LEFT JOIN T_QM_SAMPLING_PLAN B ON t.PLAN_ID = B.ID " + "  WHERE T.TYPE_SETTING_ID = ("
                + "  SELECT TYPE_SETTING_ID " + "  FROM T_QM_INSPECT_INFO " + "  WHERE DOC_NO =? AND DATA_AUTH = ? ) "
                + "  AND T.DATA_AUTH = ? AND TEST_ITEM_TYPE =? "
                + "  AND (ERROR_LEVEL=? OR T.SAMPLE_SCHEME <> '0') AND COALESCE(B.INSEPCT_GRADE, ' ') = CASE "
                + "  WHEN B.SAMPLE_SCHEME = '0' THEN   ?  ELSE  COALESCE(B.INSEPCT_GRADE, ' ')  END  ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql,
                new Object[]{docNo, dataAuth, dataAuth, sampleType, errorGrade, insepctGrade});

        return count;
    }

    /**
     * @Description: 添加检验项目类型
     * @Param: testStep 阶别
     * @Param: sendDept 送检部门
     * @Param: itemCode 料号
     * @Param: mEmp 员工
     * @Param: dataAuth 组织机构
     * @Param: addType 类型参数
     * @Param: custCode 客户
     * @Param: supplierCode 供应商
     * @Param: docNo 单号
     * @Param: sendQty 送检数量
     * @Param: insepctGrade 单号水平等级
     * @Param: itemType 检验类型
     * @Param: settinId 检验项目类型设置id
     * @Author: wzy
     * @ChangeLog: 2020-9-17 wzy 创建方法 getInsPectByDocNo
     */
    public static String addSampleType(String testStep, String sendDept, String itemCode, String mEmp, String dataAuth,
                                       String addType, String custCode, String supplierCode, String docNo, String sendQty, String insepctGrade,
                                       String itemType, String settinId, String mLang, String itemCodeId) {

        String dataSource = "P_QM_SAVE_INS_SCHEME";
        int[] outMap = new int[]{Types.VARCHAR};
        Object[] paramArray = new Object[]{testStep, sendDept, itemCode, itemCodeId, mEmp, dataAuth, addType,
                custCode, supplierCode, docNo, sendQty, insepctGrade, itemType, settinId, mLang};
        Object[] executeProcedure = null;
        executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray, outMap);

        String res = (String) executeProcedure[0]; // 结果
        return res;
    }

    /**
     * @Description: 删除检验项目中间表
     * @Param: InsMidItemInfo 检验项目中间表--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static void delInsItembyTestSnAndItemSn(String docNo, String testItemSn, String dataAuth, String itemSn) {
//		TableDataMapExt midItem = new TableDataMapExt();
//		List<Object> list = new ArrayList<Object>();
//		midItem.setTableName("T_QM_INSPECT_ITEM_INFO");
//		midItem.setSqlWhere(" and doc_no=? AND TEST_ITEM_SN=? and data_auth=? AND ITEM_SN =?");
//		list.add(docNo);
//		list.add(testItemSn);
//		list.add(dataAuth);
//		list.add(itemSn);
//		midItem.setSqlWhereArgs(list);
//		modelService.del(midItem);
        ServiceFacade.getDaoSupport().executeSQL(
                " DELETE FROM  T_QM_INSPECT_ITEM_INFO WHERE DOC_ID=? AND TEST_ITEM_SN=? AND DATA_AUTH=? AND ITEM_SN =? ",
                new Object[]{docNo, testItemSn, dataAuth, itemSn});
    }

    /**
     * @param insItemInfo void
     * @MethodName: addInsItem
     * @Description: 新增检验项目结果信息
     * @author wangxiang
     * @date 2022-11-08 17:21:06
     */
    public static void addInsItem(QmInspectItemInfo insItemInfo) {
        ServiceFacade.getDaoSupport().insert(insItemInfo);

    }

    /**
     * @Description: 校验多样本子集sn是否存在在T_QM_INSPECT_ITEM_INFO/检验项目结果信息表中
     * @Param: testItemSn 检验项目代码
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static int checkSampleSnbyTestSn(String testItemSn, String docNo, String dataAuth, String itemSn) {
        String sql = " SELECT 1 " + " FROM T_QM_INSPECT_ITEM_INFO T "
                + " WHERE  T.TEST_ITEM_SN=? AND T.DATA_AUTH = ? AND DOC_ID=? " + " AND (ITEM_SN=? OR ITEM_SUB_SN =? ) ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql,
                new Object[]{testItemSn, dataAuth, docNo, itemSn, itemSn});
        return count;
    }

    /**
     * @Description: 修改检验项目结果信息
     * @Param: InsMidItemInfo 检验项目结果信息表--实体类
     * @Author: yy
     * @ChangeLog: 2022-11-8 wangxiang
     */
    public static void editSampleItemInfo(QmInspectItemInfo insItemInfo, String itemSn) {
        Map<String, Object> param = MapKit.newHashMap();
        ;
        StringBuffer sb = new StringBuffer();
        sb.append(" UPDATE T_QM_INSPECT_ITEM_INFO  SET ");
        sb.append(" EDIT_TIME = :editTime, ");
        sb.append(" EDIT_USER = :editUser, ");
        sb.append(" DATA_AUTH = :dataAuth, ");
        sb.append(" DEPT_ID = :deptId, ");
        sb.append(" DOC_ID = :docNo, ");
        sb.append(" ITEM_SN = :itemSn, ");
        sb.append(" ITEM_SUB_SN = :itemSubSn, ");
        sb.append(" TEST_RESULT = :testResult, ");
        sb.append(" TEST_TIME = :testTime, ");
        sb.append(" TEST_WAY = :testWay, ");
        sb.append(" TEST_USER = :testUser, ");
        if (insItemInfo.getTestValue() != null && !"".equals(insItemInfo.getTestValue())) {
            sb.append(" TEST_VALUE_LIST = :testValueList, ");
            sb.append(" TEST_VALUE = :testValue, ");
            param.put("testValueList", insItemInfo.getTestValue());
            param.put("testValue", insItemInfo.getTestValue());
        }
        sb.append(" TEST_ORDER = :testOrder ,");
        // 上限值 固定值
        if (insItemInfo.getMaxValue() != null && !"".equals(insItemInfo.getMaxValue())) {
            String parseMaxValue = StrKit.toString(insItemInfo.getMaxValue());
            sb.append(" MAX_VALUE = :maxValue, ");
            param.put("maxValue", parseMaxValue);
        }
        sb.append(" MIN_VALUE = :minValue, ");
        sb.append(" TEST_CONTENT = :testContent, ");
        sb.append(" TEST_DEVICE = :testDevice ,");
        sb.append(" TEST_ITEM_NAME = :testItemName, ");
        sb.append(" TEST_ITEM_SN = :testItemSn, ");
        sb.append(" TEST_ITEM_TYPE = :testItemType, ");
        sb.append(" TEST_ORDER = :testOrder, ");
        sb.append(" TEST_RANGE = :testRange, ");
        sb.append(" TEST_UNIT = :testUnit, ");
        sb.append(" ERROR_CODE = :errorCode, ");
        sb.append(" ERROR_CODE_LIST = :errorCodeList, ");
        sb.append(" ERROR_QTY = :errorQty, ");
        sb.append(" MEMO = :memo ,");
        sb.append(" IMG_LIST = :imgList ,");
        sb.append(" FILE_LIST = :fileList, ");
        sb.append(" TEST_QTY = :testQty ");
        param.put("editTime", insItemInfo.getEditTime());
        param.put("editUser", insItemInfo.getEditUser());
        param.put("dataAuth", insItemInfo.getDataAuth());
        param.put("deptId", insItemInfo.getDeptId());
        param.put("docNo", insItemInfo.getDocId());
        param.put("itemSn", insItemInfo.getItemSn());
        param.put("itemSubSn", insItemInfo.getItemSubSn());
        param.put("testResult", insItemInfo.getTestResult());
        param.put("testTime", insItemInfo.getTestTime());
        param.put("testWay", insItemInfo.getTestWay());
        param.put("testUser", insItemInfo.getTestUser());
        param.put("testOrder", insItemInfo.getTestOrder());
        param.put("minValue", insItemInfo.getMinValue());
        param.put("testContent", insItemInfo.getTestContent());
        param.put("testDevice", insItemInfo.getTestDevice());
        param.put("testItemName", insItemInfo.getTestItemName());
        param.put("testItemSn", insItemInfo.getTestItemSn());
        param.put("testItemType", insItemInfo.getTestItemType());
        param.put("testOrder", insItemInfo.getTestOrder());
        param.put("testRange", insItemInfo.getTestRange());
        param.put("testUnit", insItemInfo.getTestUnit());
        param.put("errorCode", insItemInfo.getErrorCode());
        param.put("errorCodeList", insItemInfo.getErrorCode());
        param.put("errorQty", insItemInfo.getErrorQty());
        param.put("memo", insItemInfo.getMemo());
        param.put("imgList", insItemInfo.getImgList());
        param.put("fileList", insItemInfo.getFileList());
        param.put("testQty", insItemInfo.getTestQty());

        sb.append(
                " WHERE TEST_ITEM_SN =:wh_testItemSn  AND DOC_ID = :wh_docNo  AND DATA_AUTH=:wh_dataAuth AND ITEM_SN =:wh_itemSn");
        param.put("wh_testItemSn", insItemInfo.getTestItemSn());
        param.put("wh_docNo", insItemInfo.getDocId());
        param.put("wh_dataAuth", insItemInfo.getDataAuth());
        param.put("wh_itemSn", itemSn);

        ServiceFacade.getDaoSupport().executeSQL(sb.toString(), param);
    }

    /**
     * @Description: 修改母本信息数据
     * @Param: InsParentInfo 母本信息--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-21 wzy 创建方法
     */
    public static void editInsParent(QmInspectParentInfo insParentInfo) {
        List<Object> paramList = new ArrayList<Object>();
        StringBuffer sb = new StringBuffer();
        sb.append(" UPDATE T_QM_INSPECT_PARENT_INFO  SET ");
        sb.append(" EDIT_TIME = ?, ");
        sb.append(" EDIT_USER = ?, ");
        sb.append(" DATA_AUTH = ?, ");
        sb.append(" DEPT_ID = ?, ");
        sb.append(" ERROR_QTY = ?, ");
        sb.append(" LOSS_QTY = ?, ");
        sb.append(" SAMPLING_QTY = ?, ");
        sb.append(" TEST_QTY = ?, ");
        sb.append(" TEST_RESULT = ?, ");
        sb.append(" TEST_STATUS = ?, ");
        sb.append(" TEST_TIME = ?, ");
        sb.append(" TEST_USER = ?, ");
        sb.append(" MEMO = ?  ");

        paramList.add(insParentInfo.getCreateTime());
        paramList.add(insParentInfo.getCreateUser());
        paramList.add(insParentInfo.getDataAuth());
        paramList.add(insParentInfo.getDeptId());
        paramList.add(insParentInfo.getErrorQty());
        paramList.add(insParentInfo.getLossQty());
        paramList.add(insParentInfo.getSamplingQty());
        paramList.add(insParentInfo.getTestQty());
        paramList.add(insParentInfo.getTestResult());
        paramList.add(insParentInfo.getTestStatus());
        paramList.add(insParentInfo.getTestTime());
        paramList.add(insParentInfo.getTestUser());
        paramList.add(insParentInfo.getMemo());

        sb.append(" WHERE DOC_ID =?  AND ITEM_SN=?  AND DATA_AUTH =? ");
        paramList.add(insParentInfo.getDocId());
        paramList.add(insParentInfo.getItemSn());
        paramList.add(insParentInfo.getDataAuth());
        ServiceFacade.getDaoSupport().executeSQL(sb.toString(), paramList.toArray());

    }

    /**
     * @Description: 获取检验单抽样方案项目类型信息
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-11 wzy 创建方法
     */
    public static List<Map<String, Object>> getSchemeInfo(String docNo, String dataAuth) {
        String sql = "";
        // 2020- 11-26 zqh
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            sql = " SELECT  row_number() over() AS ROWNUM,T.ID,T1.PLAN_NAME,T2.VALUE AS SAMPLE_SCHEME,";
        } else {
            sql = " SELECT ROWNUM,T.ID,T1.PLAN_NAME,T2.VALUE AS SAMPLE_SCHEME,";
        }

        sql = sql + " T3.VALUE AS TEST_ITEM_TYPE,T4.VALUE AS ERROR_LEVEL, "
                + " T5.VALUE AS TEST_LEVEL,T6.VALUE AS TEST_GRADE," + " T.AQL_VALUE,T.AC_VALUE,T.RE_VALUE,T.PLAN_QTY,"
                + " T.REAL_QTY,T.ERROR_QTY,T7.VALUE AS TEST_RESULT ,'0' AS TEST_QTY"
                + " FROM T_QM_INSPECT_SCHEME_INFO T " + " LEFT JOIN T_QM_SAMPLING_PLAN T1 "
                + " ON T1.ID = T.PLAN_ID AND T.DATA_AUTH = T1.DATA_AUTH " + " LEFT JOIN SY_DICT_VAL T2 "
                + " ON T1.SAMPLE_SCHEME = T2.CODE AND T2.DICT_CODE = 'SAMPLE_SCHEME' " + " LEFT JOIN SY_DICT_VAL T3 "
                + " ON T3.CODE = T.TEST_ITEM_TYPE AND T3.DICT_CODE = 'TEST_ITEM_TYPE' " + " LEFT JOIN SY_DICT_VAL T4 "
                + " ON T4.CODE = T.ERROR_LEVEL AND T4.DICT_CODE = 'ERROR_LEVEL' " + " LEFT JOIN SY_DICT_VAL T5 "
                + " ON T5.CODE = T.TEST_LEVEL AND T5.DICT_CODE = 'QMS_TEST_LEVEL' " + " LEFT JOIN SY_DICT_VAL T6 "
                + " ON T6.CODE = T.TEST_GRADE AND T6.DICT_CODE ='QMS_TEST_GRADE' " + " LEFT JOIN SY_DICT_VAL T7 "
                + " ON T.TEST_RESULT = T7.CODE AND T7.DICT_CODE = 'TEST_RESULT' "
                + " WHERE T.DOC_ID=? AND T.DATA_AUTH=? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});

        return list;

    }

    /**
     * @Description: 更新检验项目结果信息
     * @Param: InsMidItemInfo 检验项目结果信息表--实体类
     * @Author: yy
     * @ChangeLog: 2022-10-17 yy 创建方法
     */
    public static void getSchemeInfoSub(String docNo, String dataAuth, String userId) {
        try {
//			GB/T2828.1-2012 获取不良数量
            String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
            String schemeErrorSql = "";
            if (dbtype.equals("pg")) {
                schemeErrorSql = "SELECT TB1.TEST_ITEM_TYPE,\r\n"
                        + "				                   TB1.ERROR_LEVEL,\r\n"
                        + "				                   MAX(TB1.ERROR_QTY) ERROR_QTY\r\n"
                        + "				              FROM (SELECT TA1.TEST_ITEM_TYPE,\r\n"
                        + "				                           T2.ERROR_LEVEL,\r\n"
                        + "				                           TA1.TEST_ITEM_SN,\r\n"
                        + "				                           COUNT(TA1.ERROR_CODES) ERROR_QTY\r\n"
                        + "				                      FROM (SELECT DISTINCT T.TEST_ITEM_TYPE,\r\n"
                        + "				                                            T.TEST_ITEM_SN,\r\n"
                        + "				                                            regexp_split_to_table(T.ERROR_CODE,\r\n"
                        + "				                                                         ',') ERROR_CODES,\r\n"
                        + "				                                            T.TEST_QTY,\r\n"
                        + "				                                            T.ITEM_SN,\r\n"
                        + "				                                            T.DATA_AUTH\r\n"
                        + "				                              FROM (SELECT TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ? AND DATA_AUTH = ?  AND ITEM_SN IS NOT NULL ) T) TA1\r\n"
                        + "				                      LEFT JOIN T_CO_ERROR_CODE T2\r\n"
                        + "				                        ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH \r\n"
                        + "				                     GROUP BY T2.ERROR_LEVEL,\r\n"
                        + "				                              TA1.TEST_ITEM_TYPE,\r\n"
                        + "				                              TA1.TEST_ITEM_SN\r\n"
                        + "				                     ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL  \r\n"
                        + "				             GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE\r\n"
                        + "				             ORDER BY TB1.ERROR_LEVEL DESC ";

            } else {
                //2024.6.5 hesh 修复bug编号 39213
                schemeErrorSql = "SELECT TB1.TEST_ITEM_TYPE,\r\n" + "                   TB1.ERROR_LEVEL,\r\n"
                        + "                   MAX(TB1.ERROR_QTY) ERROR_QTY\r\n"
                        + "              FROM (SELECT TA1.TEST_ITEM_TYPE,\r\n"
                        + "                           T2.ERROR_LEVEL,\r\n"
                        + "                           TA1.TEST_ITEM_SN,\r\n"
                        + "                           COUNT(TA1.ERROR_CODES) ERROR_QTY\r\n"
                        + "                      FROM (SELECT T.ID, T.TEST_ITEM_TYPE,\r\n"
                        + "                                            T.TEST_ITEM_SN,\r\n"
                        + "                                            REGEXP_SUBSTR(T.ERROR_CODE,\r\n"
                        + "                                                          '[^,]+',\r\n"
                        + "                                                          1,\r\n"
                        + "                                                          LEVEL) ERROR_CODES,\r\n"
                        + "                                            T.TEST_QTY,\r\n"
                        + "                                            T.ITEM_SN,\r\n"
                        + "                                            T.DATA_AUTH,LEVEL\r\n"
                        + "                              FROM (SELECT ID,TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ?  AND DATA_AUTH = ? AND ITEM_SN IS NOT NULL ) T\r\n"
                        + "                            CONNECT BY LEVEL <=\r\n"
                        + "                                       LENGTH(T.ERROR_CODE) -\r\n"
                        + "                                       LENGTH(REPLACE(T.ERROR_CODE, ',', '')) + 1 AND PRIOR ID = ID AND PRIOR DBMS_RANDOM.VALUE IS NOT NULL) TA1\r\n"
                        + "                      LEFT JOIN T_CO_ERROR_CODE T2\r\n"
                        + "                        ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH \r\n"
                        + "                     GROUP BY T2.ERROR_LEVEL,\r\n"
                        + "                              TA1.TEST_ITEM_TYPE,\r\n"
                        + "                              TA1.TEST_ITEM_SN\r\n"
                        + "                     ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL \r\n"
                        + "             GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE\r\n"
                        + "             ORDER BY TB1.ERROR_LEVEL DESC ";
            }
            List<Map<String, Object>> errorList = ServiceFacade.getDaoSupport().queryForMapList(schemeErrorSql,
                    new Object[]{docNo, dataAuth});
            String updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = 0 \r\n"
                    + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                    + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                    + "                      WHERE TA1.DOC_ID = ?\r\n"
                    + "                        AND TA1.DATA_AUTH = ?)\r\n"
                    + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL IS NOT NULL";
            ServiceFacade.getDaoSupport().executeSQL(updateErrorSql, new Object[]{docNo, dataAuth, dataAuth});
            if (errorList != null && errorList.size() > 0) {

                for (int i = 0; i < errorList.size(); i++) {// 更新检验单抽样方案项目类型信息子表 不良数
                    String testItemType = StrKit.toString(errorList.get(i).get("TEST_ITEM_TYPE"));
                    String errorLevel = StrKit.toString(errorList.get(i).get("ERROR_LEVEL"));
                    BigDecimal errorQty = new BigDecimal((errorList.get(i).get("ERROR_QTY")).toString());
                    updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = ?\r\n"
                            + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                            + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                            + "                      WHERE TA1.DOC_ID = ?\r\n"
                            + "                        AND TA1.TEST_ITEM_TYPE = ?\r\n"
                            + "                        AND TA1.DATA_AUTH = ?)\r\n" + "    AND T.ERROR_LEVEL = ?\r\n"
                            + "    AND T.DATA_AUTH = ? ";
                    ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,
                            new Object[]{errorQty, docNo, testItemType, dataAuth, errorLevel, dataAuth});
                }
            }
            String schemeErrorSqlMIL = "";
            if (dbtype.equals("pg")) {
                // MIL-STD-1916 C=0抽样标准 获取不良数量
                schemeErrorSqlMIL = "SELECT TC1.TEST_ITEM_TYPE, \r\n"
                        + "					                           SUM(TC1.ERROR_QTY) ERROR_QTY FROM\r\n"
                        + "					                           (SELECT TB1.TEST_ITEM_TYPE, \r\n"
                        + "					                           TB1.ERROR_LEVEL, \r\n"
                        + "					                           MAX(TB1.ERROR_QTY) ERROR_QTY \r\n"
                        + "					                      FROM (SELECT TA1.TEST_ITEM_TYPE, \r\n"
                        + "					                                   T2.ERROR_LEVEL, \r\n"
                        + "					                                   TA1.TEST_ITEM_SN, \r\n"
                        + "					                                   COUNT(TA1.ERROR_CODES) ERROR_QTY \r\n"
                        + "					                              FROM (SELECT DISTINCT T.TEST_ITEM_TYPE,\r\n"
                        + "				                                            T.TEST_ITEM_SN,\r\n"
                        + "				                                            regexp_split_to_table(T.ERROR_CODE,\r\n"
                        + "				                                                         ',') ERROR_CODES,\r\n"
                        + "				                                            T.TEST_QTY,\r\n"
                        + "				                                            T.ITEM_SN,\r\n"
                        + "				                                            T.DATA_AUTH\r\n"
                        + "				                              FROM (SELECT TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ? AND DATA_AUTH = ?  AND ITEM_SN IS NOT NULL ) T) TA1\r\n"
                        + "					                              LEFT JOIN T_CO_ERROR_CODE T2 \r\n"
                        + "					                                ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH  \r\n"
                        + "					                             GROUP BY T2.ERROR_LEVEL, \r\n"
                        + "					                                      TA1.TEST_ITEM_TYPE, \r\n"
                        + "					                                      TA1.TEST_ITEM_SN \r\n"
                        + "					                             ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL AND TB1.ERROR_LEVEL IS NOT NULL  \r\n"
                        + "					                     GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE \r\n"
                        + "					                     ORDER BY TB1.ERROR_LEVEL DESC ) TC1\r\n"
                        + "					                     GROUP BY TC1.TEST_ITEM_TYPE ";
            } else {
                schemeErrorSqlMIL = "SELECT TC1.TEST_ITEM_TYPE, \r\n"
                        + "                           SUM(TC1.ERROR_QTY) ERROR_QTY FROM\r\n"
                        + "                           (SELECT TB1.TEST_ITEM_TYPE, \r\n"
                        + "                           TB1.ERROR_LEVEL, \r\n"
                        + "                           MAX(TB1.ERROR_QTY) ERROR_QTY \r\n"
                        + "                      FROM (SELECT TA1.TEST_ITEM_TYPE, \r\n"
                        + "                                   T2.ERROR_LEVEL, \r\n"
                        + "                                   TA1.TEST_ITEM_SN, \r\n"
                        + "                                   COUNT(TA1.ERROR_CODES) ERROR_QTY \r\n"
                        + "                              FROM (SELECT DISTINCT T.TEST_ITEM_TYPE, \r\n"
                        + "                                                    T.TEST_ITEM_SN, \r\n"
                        + "                                                    REGEXP_SUBSTR(T.ERROR_CODE, \r\n"
                        + "                                                                  '[^,]+', \r\n"
                        + "                                                                  1, \r\n"
                        + "                                                                  LEVEL) ERROR_CODES, \r\n"
                        + "                                                    T.TEST_QTY, \r\n"
                        + "                                                    T.ITEM_SN, \r\n"
                        + "                                                    T.DATA_AUTH,LEVEL \r\n"
                        + "                                      FROM (SELECT TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ?  AND DATA_AUTH = ? AND ITEM_SN IS NOT NULL ) T \r\n"
                        + "                                    CONNECT BY LEVEL <= \r\n"
                        + "                                               LENGTH(T.ERROR_CODE) - \r\n"
                        + "                                               LENGTH(REPLACE(T.ERROR_CODE, ',', '')) + 1) TA1 \r\n"
                        + "                              LEFT JOIN T_CO_ERROR_CODE T2 \r\n"
                        + "                                ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH  \r\n"
                        + "                             GROUP BY T2.ERROR_LEVEL, \r\n"
                        + "                                      TA1.TEST_ITEM_TYPE, \r\n"
                        + "                                      TA1.TEST_ITEM_SN \r\n"
                        + "                             ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL  \r\n"
                        + "                     GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE \r\n"
                        + "                     ORDER BY TB1.ERROR_LEVEL DESC ) TC1\r\n"
                        + "                     GROUP BY TC1.TEST_ITEM_TYPE ";
            }
            List<Map<String, Object>> errorListMIL = ServiceFacade.getDaoSupport().queryForMapList(schemeErrorSqlMIL,
                    new Object[]{docNo, dataAuth});
            if (dbtype.equals("pg")) {
                updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = 0 \r\n"
                        + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                        + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                        + "                      WHERE TA1.DOC_ID = ?\r\n"
                        + "                        AND TA1.DATA_AUTH = ? )\r\n"
                        + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL =''";
                ServiceFacade.getDaoSupport().executeSQL(updateErrorSql, new Object[]{docNo, dataAuth, dataAuth});
            } else {
                updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = 0 \r\n"
                        + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                        + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                        + "                      WHERE TA1.DOC_ID = ?\r\n"
                        + "                        AND TA1.DATA_AUTH = ? )\r\n"
                        + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL IS NULL";
                ServiceFacade.getDaoSupport().executeSQL(updateErrorSql, new Object[]{docNo, dataAuth, dataAuth});
            }
            if (errorListMIL != null && errorListMIL.size() > 0) {
                if (dbtype.equals("pg")) {
                    for (int i = 0; i < errorListMIL.size(); i++) {// 更新检验单抽样方案项目类型信息子表 不良数
                        String testItemType = StrKit.toString(errorListMIL.get(i).get("TEST_ITEM_TYPE"));
                        BigDecimal errorQty = new BigDecimal(errorListMIL.get(i).get("ERROR_QTY").toString());
                        updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = ?\r\n"
                                + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                                + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                                + "                      WHERE TA1.DOC_ID = ?\r\n"
                                + "                        AND TA1.TEST_ITEM_TYPE = ?\r\n"
                                + "                        AND TA1.DATA_AUTH = ?)\r\n"
                                + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL =''";
                        ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,
                                new Object[]{errorQty, docNo, testItemType, dataAuth, dataAuth});
                    }
                } else {

                    for (int i = 0; i < errorListMIL.size(); i++) {// 更新检验单抽样方案项目类型信息子表 不良数
                        String testItemType = StrKit.toString(errorListMIL.get(i).get("TEST_ITEM_TYPE"));
                        BigDecimal errorQty = new BigDecimal(errorListMIL.get(i).get("ERROR_QTY").toString());
                        updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = ?\r\n"
                                + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                                + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                                + "                      WHERE TA1.DOC_ID = ?\r\n"
                                + "                        AND TA1.TEST_ITEM_TYPE = ?\r\n"
                                + "                        AND TA1.DATA_AUTH = ?)\r\n"
                                + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL IS NULL";
                        ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,
                                new Object[]{errorQty, docNo, testItemType, dataAuth, dataAuth});
                    }
                }
            }
            // 已抽数
            String testQtySql = "SELECT TA1.TEST_ITEM_TYPE, SUM(TA1.TEST_QTY) TEST_QTY\r\n"
                    + "  FROM (SELECT T.TEST_ITEM_TYPE, MIN(COALESCE(T.TEST_QTY, 0)) TEST_QTY\r\n"
                    + "          FROM T_QM_INSPECT_ITEM_INFO T\r\n"
                    + "         WHERE T.DOC_ID = ? AND T.DATA_AUTH = ? \r\n"
                    + "           AND T.ITEM_SN IS NOT NULL\r\n"
                    + "         GROUP BY T.TEST_ITEM_TYPE, T.ITEM_SN) TA1 WHERE TA1.TEST_ITEM_TYPE IS NOT NULL \r\n"
                    + " GROUP BY TA1.TEST_ITEM_TYPE";
            List<Map<String, Object>> testList = ServiceFacade.getDaoSupport().queryForMapList(testQtySql,
                    new Object[]{docNo, dataAuth});

            String updateStatus = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + "     SET TEST_RESULT = '' \r\n"
                    + "   WHERE T.DOC_ID = ?\r\n" + "     AND T.DATA_AUTH = ?";
            ServiceFacade.getDaoSupport().executeSQL(updateStatus, new Object[]{docNo, dataAuth});

            if (testList != null) {
                for (int i = 0; i < testList.size(); i++) {

                    String testQty = StrKit.toString(testList.get(i).get("TEST_QTY"));
                    String testItemType = StrKit.toString(testList.get(i).get("TEST_ITEM_TYPE"));
                    String updateTestQty = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n"
                            + "     SET REAL_QTY = ?,TEST_RESULT = '' \r\n" + "   WHERE T.DOC_ID = ?\r\n"
                            + "     AND T.TEST_ITEM_TYPE = ?\r\n" + "     AND T.DATA_AUTH = ?";
                    ServiceFacade.getDaoSupport().executeSQL(updateTestQty,
                            new Object[]{Integer.valueOf(testQty), docNo, testItemType, dataAuth});

                    updateTestQty = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + "     SET TEST_RESULT = '1'\r\n"
                            + "   WHERE T.DOC_ID = ?\r\n" + "     AND T.TEST_ITEM_TYPE = ?\r\n"
                            + "     AND T.DATA_AUTH = ? AND T.PLAN_QTY <= T.REAL_QTY";
                    ServiceFacade.getDaoSupport().executeSQL(updateTestQty,
                            new Object[]{docNo, testItemType, dataAuth});

                    updateTestQty = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + "     SET TEST_RESULT = '2'\r\n"
                            + "   WHERE T.DOC_ID = ?\r\n" + "     AND T.TEST_ITEM_TYPE = ?\r\n"
                            + "     AND T.DATA_AUTH = ?\r\n"
                            + "     AND EXISTS(SELECT * FROM T_QM_INSPECT_SCHEME_INFO_SUB TA1 WHERE TA1.MAIN_ID = T.ID AND TA1.ERROR_QTY >= TA1.RE_VALUE AND TA1.ERROR_QTY >= TA1.AC_VALUE)";
                    ServiceFacade.getDaoSupport().executeSQL(updateTestQty,
                            new Object[]{docNo, testItemType, dataAuth});

                }
            }
            // 更新检验单数据
            // 更新实抽数 不良数
            String updateQtySql = "UPDATE T_QM_INSPECT_INFO T1\r\n"
                    + "         SET REAL_QTY = (SELECT SUM(COALESCE(T.TEST_QTY, 0)) TEST_QTY FROM T_QM_INSPECT_PARENT_INFO T\r\n"
                    + "         WHERE T.DOC_ID=? AND T.DATA_AUTH=?),\r\n"
                    + "             ERROR_QTY = (SELECT SUM(COALESCE(T.ERROR_QTY, 0)) ERROR_QTY FROM T_QM_INSPECT_PARENT_INFO T\r\n"
                    + "         WHERE T.DOC_ID=? AND T.DATA_AUTH=?),\r\n" + "             EDIT_TIME = ?,\r\n"
                    + "             EDIT_USER = ?\r\n" + "         WHERE T1.DOC_NO=? AND T1.DATA_AUTH=?";
            ServiceFacade.getDaoSupport().executeSQL(updateQtySql,
                    new Object[]{docNo, dataAuth, docNo, dataAuth, DateKit.currentTime(), userId, docNo, dataAuth});

            // 是否存在未检验完成数据
            int count = 0;
            String checkFinishSql = "SELECT ID FROM T_QM_INSPECT_SCHEME_INFO T1\r\n"
                    + "WHERE T1.TEST_RESULT IS NULL AND T1.DOC_ID = ? AND T1.DATA_AUTH = ?";
            count = ServiceFacade.getDaoSupport().queryForInt(checkFinishSql, new Object[]{docNo, dataAuth});
            String updateStartTimeSql = "";
            if (dbtype.equals("pg")) {
                updateStartTimeSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + "   SET TEST_START_TIME = now() \r\n"
                        + " WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ? AND T1.TEST_START_TIME IS NULL";
            } else {
                updateStartTimeSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + "   SET TEST_START_TIME = SYSDATE \r\n"
                        + " WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ? AND T1.TEST_START_TIME IS NULL";
            }

            ServiceFacade.getDaoSupport().executeSQL(updateStartTimeSql, new Object[]{docNo, dataAuth});
            if (count == 0) {
                // 是否存在NG数据
                String checkNgSql = "SELECT ID FROM T_QM_INSPECT_SCHEME_INFO T1\r\n"
                        + "WHERE T1.TEST_RESULT ='2' AND T1.DOC_ID = ? AND T1.DATA_AUTH = ?";
                count = ServiceFacade.getDaoSupport().queryForInt(checkNgSql, new Object[]{docNo, dataAuth});
                if (count > 0) {// 存在NG数据
                    String updateNgSql = "UPDATE T_QM_INSPECT_INFO T1\r\n"
                            + "   SET STATUS = '4', TEST_RESULT = '2',TEST_END_TIME = ?\r\n"
                            + " WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ?";
                    ServiceFacade.getDaoSupport().executeSQL(updateNgSql,
                            new Object[]{DateKit.currentTime(), docNo, dataAuth});
                } else {// 不存在NG数据
                    String updateNgSql = "UPDATE T_QM_INSPECT_INFO T1\r\n"
                            + "   SET STATUS = '4', TEST_RESULT = '1',TEST_END_TIME = ?\r\n"
                            + " WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ?";
                    ServiceFacade.getDaoSupport().executeSQL(updateNgSql,
                            new Object[]{DateKit.currentTime(), docNo, dataAuth});
                }
            } else {
                String updateNgSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + "   SET STATUS = '3', TEST_RESULT = ''\r\n"
                        + "   WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ?";
                ServiceFacade.getDaoSupport().executeSQL(updateNgSql, new Object[]{docNo, dataAuth});

            }
        } catch (Exception e) {
            // TODO: handle exception
            logging.error("更新检验项目结果信息错误：" + e);
        }
    }

    /**
     * @Description: 获取检验单 检测数量和不良数量
     * @Param: InsMidItemInfo 检验项目中间表--实体类
     * @Author: yy
     * @ChangeLog: 2022-10-21 yy 创建方法
     */
    public static Map<String, Object> getDocQtyMap(String docNo, String dataAuth) {
        Map<String, Object> docQtyMap = MapKit.newHashMap();
        ;
        String QtySql = "SELECT COALESCE(T1.REAL_QTY,0) maxTestQty, COALESCE(T1.ERROR_QTY,0) maxErrorQty,STATUS,TEST_RESULT "
                + "   FROM T_QM_INSPECT_INFO T1 " + "   WHERE T1.DOC_NO = ? " + "   AND T1.DATA_AUTH = ? ";
        docQtyMap = ServiceFacade.getDaoSupport().queryForMap(QtySql, new Object[]{docNo, dataAuth});
        return MapKeyToUpperCase.upperCaseMap(docQtyMap);
    }

    /**
     * @param docNo    单号
     * @param dataAuth 组织机构
     * @return int
     * @MethodName: getRecheckByDocNo
     * @Description: 关联单号是否为复检单
     * @author wangxiang
     * @date 2022-11-10 11:25:37
     */
    public static int getRecheckByDocNo(String docNo, String dataAuth) {

//        String selSql = " SELECT 1   FROM T_QM_RECHECK_DOC T   WHERE T.TEST_DOC =? AND T.DATA_AUTH= ? ";
    	// 2024/10/08 cqf 修改 bug#39552    开始
    	String selSql = " SELECT 1   FROM T_QM_RECHECK_DOC T   WHERE T.DOC_NO =? AND T.DATA_AUTH= ? ";
    	// 2024/10/08 cqf 修改 bug#39552    结束
    	
        int count = ServiceFacade.getDaoSupport().queryForInt(selSql, new Object[]{docNo, dataAuth});

        return count;
    }


    public static int getRecheckByDocNoAudit(String docId, String dataAuth) { 

        String selSql = " SELECT 1 FROM T_QM_RECHECK_DOC T   \n" +
                        "\tINNER JOIN T_QM_INSPECT_INFO T1\n" +
                        "\tON T1.CONNECT_DOC = T.DOC_NO \n" +
                        "\tAND T.DATA_AUTH = T1.DATA_AUTH\n" +
                        "\tWHERE T1.ID =? \n" +
                        "\tAND T1.DATA_AUTH= ? ";

        int count = ServiceFacade.getDaoSupport().queryForInt(selSql, new Object[]{docId, dataAuth});

        return count;
    }

    /**
     * @param docNo    单号
     * @param dataAuth 组织机构
     * @return int
     * @MethodName: getRecheckByDocNo
     * @Description: 关联单号是否为复检单
     * @author wangxiang
     * @date 2022-11-10 11:25:37
     */
    public static int getRecheckByDocNo(String sId) {

        String selSql = " SELECT 1\r\n" + "  FROM T_QM_RECHECK_DOC T\r\n" + "  LEFT JOIN T_QM_INSPECT_INFO T2\r\n"
                + "    ON T.DOC_NO = T2.CONNECT_DOC\r\n" + "   AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
                + "  LEFT JOIN T_QM_INSPECT_PARENT_INFO T3\r\n" + "    ON T2.ID = T3.DOC_ID\r\n" + " WHERE T3.ID = ? ";

        int count = ServiceFacade.getDaoSupport().queryForInt(selSql, new Object[]{sId});

        return count;
    }

    /**
     * @Description: 修改库存表信息 -出库情况
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-28 wzy 创建方法
     */
    public static void editStockInfoByNo(String docNo, String dataAuth) {
        editStockInfoByNo(docNo, dataAuth, "2");
    }

    public static void editStockInfoByNo(String docNo, String dataAuth, String status) {

        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            String sql = "	SELECT\r\n" + "		CASE\r\n" + "				WHEN A.TEST_RESULT = '1' THEN\r\n"
                    + "				 '0' ELSE'1' \r\n" + "		END TEST_RESULT,\r\n" + "		A.ITEM_SN \r\n"
                    + "	FROM\r\n" + "		(\r\n"
                    + "		SELECT AVG( to_number(B.TEST_RESULT,'99') ) TEST_RESULT,\r\n" + "			B.ITEM_SN \r\n"
                    + "		FROM\r\n" + "			T_QM_INSPECT_PARENT_INFO B \r\n" + "		WHERE\r\n"
                    + "			B.DOC_ID = ? \r\n" + "			AND B.DATA_AUTH = ? \r\n" + "		GROUP BY\r\n"
                    + "			B.ITEM_SN \r\n" + "		) A ";
            List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{docNo, dataAuth});
            for (Map map : list) {
                sql = "UPDATE T_WMS_STOCK_INFO\r\n" + "	SET IS_INSPECT = 'Y',\r\n" + "	QC_STATUS = ?,\r\n";
                if (!StrKit.isBlank(status)) {
                    sql += " STATUS = '" + status + "',\r\n";
                }
                sql += " INSPECT_TIME = NOW() \r\n" + "WHERE\r\n" + "	ITEM_SN = ? \r\n"
                        + "	AND DATA_AUTH = ?";
                ServiceFacade.getDaoSupport().executeSQL(sql,
                        new Object[]{map.get("TEST_RESULT"), map.get("ITEM_SN"), dataAuth});
            }
        } else {
            String editSql = " MERGE INTO T_WMS_STOCK_INFO T "
                    + " USING (SELECT  DECODE(A.TEST_RESULT,NULL,'0','1', '0', '1') TEST_RESULT, " + " A.ITEM_SN "
                    + " FROM (SELECT AVG(B.TEST_RESULT) TEST_RESULT, B.ITEM_SN " + " FROM T_QM_INSPECT_PARENT_INFO B "
                    + " WHERE B.DOC_ID = ? AND B.DATA_AUTH = ? " + " GROUP BY B.ITEM_SN) A) C "
                    + " ON (T.ITEM_SN = C.ITEM_SN) " + " WHEN MATCHED THEN " + " UPDATE " + " SET T.IS_INSPECT = 'Y', "
                    + " T.QC_STATUS = C.TEST_RESULT,";
            if (!StrKit.isBlank(status)) {
                editSql += " STATUS = '" + status + "',\r\n";
            }
            editSql += " T.INSPECT_TIME    = SYSDATE "
                    + " WHERE T.ITEM_SN = C.ITEM_SN " + " AND T.DATA_AUTH = ? ";
            ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[]{docNo, dataAuth, dataAuth});
        }
    }

    /**
     * @Description: 根据 OQC检验单号获取母本信息
     * @Param: itemCode 物料料号
     * @Param: dataAuth 组织机构
     * @Author: yy
     * @ChangeLog: 2021-7-5 yy 创建方法
     */
    public static List<Map<String, Object>> getOQCInspectErrorInfo(String docNo, String dataAuth) {
        String sql = "SELECT T1.DOC_ID AS DOC_NO,T1.ERROR_CODE,T1.DATA_AUTH,T2.ID,T2.ERROR_NAME,T2.ERROR_TYPE,t2.ERROR_LEVEL FROM T_QM_INSPECT_ITEM_INFO T1"
                + " LEFT JOIN T_CO_ERROR_CODE T2 ON T2.ERROR_CODE = T1.ERROR_CODE AND T2.DATA_AUTH=T1.DATA_AUTH"
                + " WHERE T1.ERROR_CODE IS NOT NULL AND T1.DOC_ID=? AND T1.DATA_AUTH=?";
        List<Map<String, Object>> ncrList = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});
        return MapKeyToUpperCase.upperCaseMapList(ncrList);
    }

    public static List<Map<String, Object>> getFQCInspectErrorInfo(String docNo, String dataAuth) {
        String sql = "SELECT\r\n" +
                "	T3.DOC_NO AS DOC_NO,\r\n" +
                "	T1.ERROR_CODE,\r\n" +
                "	T1.DATA_AUTH,\r\n" +
                "	T2.ID,\r\n" +
                "	T2.ERROR_NAME,\r\n" +
                "	T2.ERROR_TYPE,\r\n" +
                "	t2.ERROR_LEVEL\r\n" +
                "FROM\r\n" +
                "	T_QM_INSPECT_ITEM_INFO T1\r\n" +
                "	LEFT JOIN T_QM_INSPECT_INFO T3\r\n" +
                "	ON T1.DOC_ID = T3.ID \r\n" +
                "LEFT JOIN T_CO_ERROR_CODE T2 ON\r\n" +
                "	T2.ERROR_CODE = T1.ERROR_CODE\r\n" +
                "	AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" +
                "WHERE\r\n" +
                "	T1.ERROR_CODE IS NOT NULL\r\n" +
                "	AND T3.DOC_NO = ?\r\n" +
                "	AND T1.DATA_AUTH = ? ";
        List<Map<String, Object>> ncrList = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});
        return MapKeyToUpperCase.upperCaseMapList(ncrList);
    }

    /**
     * @Description: Oracle数据库根据 OQC,FQC检验单号获取母本信息
     * @Param: itemCode 物料料号
     * @Param: dataAuth 组织机构
     * @Author: gjx
     * @ChangeLog: 2024-7-1 gjx 创建方法
     */
    public static List<Map<String, Object>> getOracleInspectErrorInfo(String docNo, String dataAuth) {
        String sql = "WITH split_error_codes (DOC_NO, ERROR_CODE, DATA_AUTH, token, rn) AS (\n" +
                "    SELECT \n" +
                "        T3.DOC_NO,\n" +
                "        T1.ERROR_CODE,\n" +
                "        T1.DATA_AUTH,\n" +
                "        REGEXP_SUBSTR(T1.ERROR_CODE, '[^,]+', 1, 1),\n" +
                "        1\n" +
                "    FROM \n" +
                "        T_QM_INSPECT_ITEM_INFO T1\n" +
                "    LEFT JOIN T_QM_INSPECT_INFO T3 ON\n" +
                "        T1.DOC_ID = T3.ID\n" +
                "    WHERE \n" +
                "        T1.ERROR_CODE IS NOT NULL\n" +
                "        AND T3.DOC_NO = ?\n" +
                "        AND T1.DATA_AUTH=?\n" +
                "    UNION ALL\n" +
                "    SELECT \n" +
                "        si.DOC_NO,\n" +
                "        si.ERROR_CODE,\n" +
                "        si.DATA_AUTH,\n" +
                "        REGEXP_SUBSTR(si.ERROR_CODE, '[^,]+', 1, si.rn + 1),\n" +
                "        si.rn + 1\n" +
                "    FROM \n" +
                "        split_error_codes si\n" +
                "    WHERE \n" +
                "        REGEXP_SUBSTR(si.ERROR_CODE, '[^,]+', 1, si.rn + 1) IS NOT NULL\n" +
                ")\n" +
                "SELECT DISTINCT\n" +
                "    se.DOC_NO AS DOC_NO, \n" +
                "    se.token AS ERROR_CODE, \n" +
                "    se.DATA_AUTH, \n" +
                "    T2.ID, \n" +
                "    T2.ERROR_NAME, \n" +
                "    T2.ERROR_TYPE, \n" +
                "    T2.ERROR_LEVEL\n" +
                "FROM \n" +
                "    split_error_codes se\n" +
                "LEFT JOIN T_CO_ERROR_CODE T2 ON \n" +
                "    T2.ERROR_CODE = se.token\n" +
                "    AND T2.DATA_AUTH = se.DATA_AUTH\n";
        List<Map<String, Object>> ncrList = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});
        return MapKeyToUpperCase.upperCaseMapList(ncrList);
    }

    /**
     * @Description: PG数据库根据 OQC,FQC检验单号获取母本信息
     * @Param: itemCode 物料料号
     * @Param: dataAuth 组织机构
     * @Author: gjx
     * @ChangeLog: 2024-7-1 gjx 创建方法
     */
    public static List<Map<String, Object>> getPGInspectErrorInfo(String docNo, String dataAuth) {
        String sql = " SELECT distinct T1.DOC_NO,T1.ERROR_CODE ,T1.DATA_AUTH,T2.ID,\r\n" + "	T2.ERROR_NAME,\r\n"
                + "	T2.ERROR_TYPE,\r\n" + "	T2.ERROR_LEVEL FROM (\r\n"
                + "	select T3.DOC_NO,regexp_split_to_table(ERROR_CODE,',') AS ERROR_CODE ,T1.DATA_AUTH  from T_QM_INSPECT_ITEM_INFO t1 \r\n"
                + "	LEFT JOIN T_QM_INSPECT_INFO T3 ON T1.DOC_ID = T3.ID \r\n" + "	WHERE\r\n"
                + "		T1.ERROR_CODE IS NOT NULL\r\n" + "	 AND COALESCE(T1.ERROR_CODE,'') <> ''\r\n"
                + "		AND T3.DOC_NO = ? \r\n" + "		AND T1.DATA_AUTH =? \r\n" + "	) T1\r\n"
                + "	LEFT JOIN T_CO_ERROR_CODE T2 ON T2.ERROR_CODE = T1.ERROR_CODE \r\n"
                + "	AND T2.DATA_AUTH = T1.DATA_AUTH ";
        List<Map<String, Object>> ncrList = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});
        return MapKeyToUpperCase.upperCaseMapList(ncrList);
    }

    /**
     * @Description: DM数据库根据 OQC,FQC检验单号获取母本信息
     * @Param: itemCode 物料料号
     * @Param: dataAuth 组织机构
     * @Author: gjx
     * @ChangeLog: 2024-7-1 gjx 创建方法
     */
    public static List<Map<String, Object>> getDMInspectErrorInfo(String docNo, String dataAuth) {
        String sql = "SELECT DISTINCT\n" +
                "    T3.DOC_NO AS DOC_NO,\n" +
                "    REGEXP_SUBSTR(T1.ERROR_CODE, '[^,]+', 1, LEVEL) AS ERROR_CODE,\n" +
                "    T1.DATA_AUTH,\n" +
                "    T2.ID,\n" +
                "    T2.ERROR_NAME,\n" +
                "    T2.ERROR_TYPE,\n" +
                "    T2.ERROR_LEVEL\n" +
                "FROM \n" +
                "    T_QM_INSPECT_ITEM_INFO T1\n" +
                "LEFT JOIN \n" +
                "    T_QM_INSPECT_INFO T3 ON T1.DOC_ID = T3.ID\n" +
                "LEFT JOIN \n" +
                "    T_CO_ERROR_CODE T2 ON REGEXP_SUBSTR(T1.ERROR_CODE, '[^,]+', 1, LEVEL) = T2.ERROR_CODE\n" +
                "WHERE \n" +
                "    T1.ERROR_CODE IS NOT NULL\n" +
                "    AND T3.DOC_NO = ?\n" +
                "    AND T1.DATA_AUTH=?\n" +
                "CONNECT BY \n" +
                "    REGEXP_SUBSTR(T1.ERROR_CODE, '[^,]+', 1, LEVEL) IS NOT NULL\n";
        List<Map<String, Object>> ncrList = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});
        return MapKeyToUpperCase.upperCaseMapList(ncrList);
    }

    /**
     * @Description: 根据物料料号获取NCR生成配置
     * @Param: itemCode 物料料号
     * @Param: dataAuth 组织机构
     * @Author: yy
     * @ChangeLog: 2021-7-1 yy 创建方法
     */
    public static int getNCRConfigByItemCode(String itemCodeId, String dataAuth) {
        String sql = "select count(1)   from T_QM_NCR_ITEM T1"
                + " WHERE ((T1.ITEM_CODE_ID = ? AND T1.ADD_TYPE = '0' AND T1.DATA_AUTH = ?) OR"
                + "       (T1.ITEM_MODEL = (SELECT T3.ITEM_MODEL  FROM T_CO_ITEM T2  "
                + " 			LEFT JOIN T_CO_ITEM_EXTEND T3 ON T2.ID = T3.ITEM_ID  "
                + "                           WHERE T2.ID = ?"
                + "                           AND T2.DATA_AUTH = ?) AND T1.ADD_TYPE = '1')) AND T1.STATUS = '1' ";

        int ncrInt = ServiceFacade.getDaoSupport().queryForInt(sql,
                new Object[]{itemCodeId, dataAuth, itemCodeId, dataAuth});
        return ncrInt;
    }

    /**
     * @Description: 根据 OQC检验单号获取母本信息
     * @Param: docId 检验单id
     * @Param: dataAuth 组织机构
     * @Author: yy
     * @ChangeLog: 2021-7-5 yy 创建方法
     */
    public static List<Map<String, Object>> getOQCInspectParentInfo(String docId, String dataAuth) {
        String sql = "SELECT T1.DOC_ID DOC_NO,COALESCE(T2.SEND_QTY,0) AS ERROR_QTY,T1.ITEM_SN,COALESCE(T2.REAL_QTY,0) as SAMPLING_QTY,COALESCE(T2.ERROR_QTY,0) as TEST_QTY,T2.CONNECT_DOC,T4.id AS MO_NUMBER_ID,	"
                + "T2.ITEM_CODE_ID,T2.TEST_STEP,T3.ITEM_NAME,T3.ITEM_SPEC" + " FROM T_QM_INSPECT_PARENT_INFO T1 "
                + " LEFT JOIN T_QM_INSPECT_INFO T2 " + " ON T2.ID = T1.DOC_ID AND T1.DATA_AUTH = T2.DATA_AUTH "
                + " LEFT JOIN T_CO_ITEM T3" + " ON T3.ID = T2.ITEM_CODE_ID AND T3.DATA_AUTH = T2.DATA_AUTH "
                + " LEFT JOIN T_PM_MO_BASE T4  ON T2.CONNECT_DOC = T4.mo_number AND T4.DATA_AUTH = T2.DATA_AUTH "
                + " WHERE T1.DOC_ID=? AND T1.DATA_AUTH=?";
        List<Map<String, Object>> ncrList = new ArrayList<Map<String, Object>>();
        ncrList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docId, dataAuth});
        return MapKeyToUpperCase.upperCaseMapList(ncrList);
    }

    public static List<Map<String, Object>> getFQCInspectParentInfo(String docId, String dataAuth) {
        String sql = "SELECT\r\n" +
                "	T1.DOC_ID DOC_NO,\r\n" +
                "	COALESCE(T1.ERROR_QTY, 0) AS ERROR_QTY,\r\n" +
                "	T1.ITEM_SN,\r\n" +
                "	COALESCE(T2.REAL_QTY, 0) AS SAMPLING_QTY,\r\n" +
                "	COALESCE(T1.TEST_QTY, 0) AS TEST_QTY,\r\n" +
                "	T2.CONNECT_DOC,\r\n" +
                "	T4.id AS MO_NUMBER_ID,\r\n" +
                "	T4.MO_NUMBER,\r\n" +
                "	T3.ITEM_CODE ITEM_CODE_ID,\r\n" +
                "	T3.ID ITEM_ID,\r\n" +
                "	T2.TEST_STEP,\r\n" +
                "	T3.ITEM_NAME,\r\n" +
                "	T3.ITEM_SPEC\r\n" +
                "FROM\r\n" +
                "	T_QM_INSPECT_PARENT_INFO T1\r\n" +
                "LEFT JOIN T_QM_INSPECT_INFO T2 ON\r\n" +
                "	T2.ID = T1.DOC_ID\r\n" +
                "	AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                "LEFT JOIN T_CO_ITEM T3 ON\r\n" +
                "	T3.ID = T2.ITEM_CODE_ID\r\n" +
                "	AND T3.DATA_AUTH = T2.DATA_AUTH\r\n" +
                "LEFT JOIN T_PM_MO_BASE T4 ON\r\n" +
                "	T2.CONNECT_DOC = T4.mo_number\r\n" +
                "	AND T4.DATA_AUTH = T2.DATA_AUTH\r\n" +
//				"LEFT JOIN T_CO_BOM T5 ON\r\n" +
//				"	T3.ID = T5.ITEM_CODE_ID \r\n" +
//				"	AND T3.DATA_AUTH = T5.DATA_AUTH\r\n" +
                "WHERE\r\n" +
                "	T1.DOC_ID = ?\r\n" +
                "	AND T1.DATA_AUTH = ? ";
        List<Map<String, Object>> ncrList = new ArrayList<Map<String, Object>>();
        ncrList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docId, dataAuth});
        return MapKeyToUpperCase.upperCaseMapList(ncrList);
    }

    /**
     * @Description: 生成其他出库单(MRB评审)
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: userId 用户id
     * @Param: modelAction modelAction
     * @Param: request HttpServletRequest
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     * @ChangeLog: 2020-10-20 zqh 修改插入日志传参
     */
    public static String automaticAuditwhithMrb(String docNo, String dataAuth, String userId,
                                                HttpServletRequest request) {

        List<Map<String, Object>> vrList = CommonMethod.getParameterInfo("QM007", dataAuth);
        editStockInfoByNoWithAudi(docNo, dataAuth);

        String connectDoc;
        String testStep;
        String testResult;
        String whCode;
        String itemCode;
        String reviewResult;
        QmInspectInfo map = InspectionDao.selInsInfoByCode(docNo, dataAuth);

        testStep = map.getTestStep();
        testResult = map.getTestResult();
        reviewResult = map.getReviewResult();
        connectDoc = map.getConnectDoc();
        itemCode = map.getItemCodeId();
        Map<String, Object> whMap = InspectionDao.selWhCodeBySn(connectDoc, itemCode, dataAuth);
        if (null != whMap && whMap.size() > 0) {
            whCode = StrKit.toString(whMap.get("WH_CODE"));
        } else {
            whCode = "";
        }
        QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
        insParentInfo.setDataAuth(dataAuth);
        insParentInfo.setDocId(docNo);
        insParentInfo.setTestStatus("1");
        insParentInfo.setTestResult(testResult);
        insParentInfo.setEditTime(DateKit.currentTime());
        insParentInfo.setEditUser(userId);
        if ("2".equals(testStep) || "4".equals(testStep)) {
            InspectionDao.editParentByResult(insParentInfo);
        } else {
            Map<String, Object> OperMap = CommonMethod.getOperateTypeByDocNo(docNo, dataAuth);
            List<Map<String, Object>> selList = InspectionDao.selInsParentByNo(docNo, dataAuth);

            if (null != selList && selList.size() > 0) {

                GetSnService gss = new GetSnService();
                String docNo1 = gss.getSnForDocNum("DJ14", "", userId, dataAuth);
                if (docNo1.indexOf("NG") != -1) {
//					CommMethod.setFormTokenToSession(request);
//					return CommMethod.getText(docNo1);
                    return docNo1;
                }
                WmsOutstockDoc doc = new WmsOutstockDoc();
                doc.setId(IdKit.fastSimpleUUID());
                doc.setDataAuth(dataAuth);
                doc.setDocSource("2");
                doc.setDocNo(docNo1);
                doc.setDocType("DJ14");
                doc.setCreateUser(userId);
                doc.setDocStatus("3");
                doc.setCloseEmp(userId);
                doc.setIsUploadErp("N");
                doc.setIsRelease("N");
                doc.setIsUrgent("N");
                doc.setCloseTime(DateKit.currentTime());
                doc.setOutstockDate(DateKit.currentTime());
                BussOutStock.saveOtherOutStock(doc);
                WmsOutstockItem item = new WmsOutstockItem();
                String itemId = IdKit.fastSimpleUUID();
                item.setId(itemId);
                item.setDocNo(docNo1);
                item.setStatus("3");
                item.setDataAuth(dataAuth);
                item.setItemSeq(new BigDecimal(1));
                item.setItemCodeId(itemCode);
                List<Map<String, Object>> sumLossList = InspectionDao.selSumLossQty(docNo, dataAuth);
                item.setPlanQty(StrKit.isBlankIfStr(sumLossList.get(0).get("LOSS_QTY")) ? null
                        : new BigDecimal(sumLossList.get(0).get("LOSS_QTY").toString()));
                item.setOutQty(StrKit.isBlankIfStr(sumLossList.get(0).get("LOSS_QTY")) ? null
                        : new BigDecimal(sumLossList.get(0).get("LOSS_QTY").toString()));
                item.setConnectDoc(connectDoc);
                item.setWhId(whCode);
                item.setCreateUser(userId);

                BussOutStock.saveOtherOutStockItem(item);

                for (int i = 0; i < selList.size(); i++) {
                    if (vrList.get(0).get("VR_VALUE").toString().equals("0")) {
                        InspectionDao.editStockInfoBySn(selList.get(i).get("LOSS_QTY").toString(),
                                selList.get(i).get("ITEM_SN").toString(), dataAuth);
                    }
                    insertSnLog(docNo, dataAuth, selList.get(i).get("ITEM_SN").toString(),
                            selList.get(i).get("LOSS_QTY").toString(), itemCode, "检验审核", "DJ14", userId);
                    WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                    outstockDetail.setDataAuth(dataAuth);
                    outstockDetail.setDocNo(docNo1);
                    outstockDetail.setId(IdKit.fastSimpleUUID());
                    outstockDetail.setItemId(itemId);
                    outstockDetail.setItemSn(selList.get(i).get("ITEM_SN").toString());
                    outstockDetail.setWhId(whCode);
                    outstockDetail.setItemCodeId(itemCode);
                    outstockDetail.setItemLot(selList.get(i).get("ITEM_LOT").toString());
                    outstockDetail.setItemQty(new BigDecimal(selList.get(i).get("LOSS_QTY").toString()));
                    BussOutStock.saveDetailItem(outstockDetail);

                }
            }

        }

        return "OK";
    }

    /**
     * @Description: 添加日志表
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: itemSn 物料sn
     * @Param: itemQty 物料数量
     * @Param: itemCode 物料料号
     * @Author: wzy
     * @ChangeLog: 2020-9-8 wzy 创建方法 insertSnLog sr 添加pg判断 2021年8月9日
     */
    public static void insertSnLog(String docNo, String dataAuth, String itemSn, String itemQty, String itemCode,
                                   String operatetype, String docType, String userId) {

        String insSql = "";

        UserDetail user = ServiceFacade.getUserDetailService().getUserDetail(userId);

        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            insSql = "INSERT INTO T_CO_ITEM_SN_LOG(ID,DATA_AUTH,DEPT_ID,CREATE_USER,"
                    + "CREATE_TIME,EDIT_USER,EDIT_TIME,ITEM_SN,ITEM_QTY,ITEM_ID,"
                    + "OPERATE_CODE,OPERATE_TYPE,DOC_TYPE,EMP_NAME,DOC_NO,MEMO) "
                    + " VALUES (  F_C_GETNEWID(),?,?,?, NOW(),null,null,?,?,?,null,?,?,?,?,null ) ";
        } else {
            insSql = "INSERT INTO T_CO_ITEM_SN_LOG(ID,DATA_AUTH,DEPT_ID,CREATE_USER,"
                    + "CREATE_TIME,EDIT_USER,EDIT_TIME,ITEM_SN,ITEM_QTY,ITEM_ID,"
                    + "OPERATE_CODE,OPERATE_TYPE,DOC_TYPE,EMP_NAME,DOC_NO,MEMO) "
                    + " VALUES (  F_C_GETNEWID(),?,?,?, sysdate,null,null,?,?,?, null,?,?,?,?,null  ) ";
        }
        double itemQtyInt = (null != itemQty) && (!"".equals(itemQty)) ? Double.parseDouble(itemQty) : 0;
        ServiceFacade.getDaoSupport().executeSQL(insSql, new Object[]{dataAuth, dataAuth, userId, itemSn, itemQtyInt,
                itemCode, operatetype, docType, user.getName() + "(" + user.getLoginName() + ")", docNo});
    }

    /**
     * @Description: 修改库存物料信息
     * @Param: lossQty 损耗数量
     * @Param: itemSn 物料sn
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static void editStockInfoBySn(String lossQty, String itemSn, String dataAuth) {

        String selSql = " UPDATE T_WMS_STOCK_INFO A " + " SET ITEM_QTY = ITEM_QTY -? "
                + "  WHERE A.ITEM_SN = ?    AND A.DATA_AUTH = ? ";

        ServiceFacade.getDaoSupport().executeSQL(selSql, new Object[]{Double.valueOf(lossQty), itemSn, dataAuth});
    }

    /**
     * @Description:修改库存信息表 检验标志 良品
     * @Param: userId 用户id
     * @Param: auth 组织机构
     * @Param: itemSn 物料SN
     * @Return:
     * @Author: yy
     * @ChangeLog: 2022-11-22 yy 创建方法
     */
    public static void editStockBySn(String userId, String auth, String itemSn) {
        String updSql = " UPDATE T_WMS_STOCK_INFO   SET EDIT_USER = ?,EDIT_TIME = ?,QC_STATUS='0',IS_INSPECT = 'Y',STATUS = '2',OUT_DOC='' "
                + " WHERE DATA_AUTH=?   AND ITEM_SN =? ";
        ServiceFacade.getDaoSupport().executeSQL(updSql, new Object[]{userId, DateKit.currentTime(), auth, itemSn});
    }

    /**
     * @Description: 获取总的损耗数
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static List<Map<String, Object>> selSumLossQty(String docNo, String dataAuth) {

        String selSql = " SELECT sum(COALESCE(T.LOSS_QTY, 0)) LOSS_QTY" + " FROM T_QM_INSPECT_PARENT_INFO T "
                + "  LEFT JOIN T_QM_INSPECT_INFO T2 " + "  ON T.DOC_ID = T2.ID " + " WHERE T.DOC_ID = ? "
                + " AND T.DATA_AUTH = ? " + " AND T2.DATA_AUTH = ? " + " AND COALESCE(T.LOSS_QTY, 0) > 0 ";

        List<Map<String, Object>> selList = ServiceFacade.getDaoSupport().queryForMapList(selSql,
                new Object[]{docNo, dataAuth, dataAuth});

        return selList;
    }

    /**
     * @Description: 获取母本数据
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static List<Map<String, Object>> selInsParentByNo(String docNo, String dataAuth) {

        String selSql = "";
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            selSql = " SELECT T.*, T2.ITEM_CODE_ID ITEM_CODE,T3.ITEM_LOT " + " FROM T_QM_INSPECT_PARENT_INFO T "
                    + "  LEFT JOIN T_QM_INSPECT_INFO T2 " + "  ON T.DOC_ID = T2.ID "
                    + " LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_SN = T.ITEM_SN " + " AND T3.DATA_AUTH = T.DATA_AUTH "
                    + " WHERE T.DOC_ID = ? " + " AND T.DATA_AUTH = ? " + " AND T2.DATA_AUTH = ? "
                    + " AND COALESCE(T.LOSS_QTY, 0) > 0 ";
        } else {
            selSql = " SELECT T.*, T2.ITEM_CODE_ID ITEM_CODE,T3.ITEM_LOT " + " FROM T_QM_INSPECT_PARENT_INFO T "
                    + "  LEFT JOIN T_QM_INSPECT_INFO T2 " + "  ON T.DOC_ID = T2.ID "
                    + " LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_SN = T.ITEM_SN " + " AND T3.DATA_AUTH = T.DATA_AUTH "
                    + " WHERE T.DOC_ID = ? " + " AND T.DATA_AUTH = ? " + " AND T2.DATA_AUTH = ? "
                    + " AND COALESCE(T.LOSS_QTY, 0) > 0 ";
        }

        List<Map<String, Object>> selList = ServiceFacade.getDaoSupport().queryForMapList(selSql,
                new Object[]{docNo, dataAuth, dataAuth});

        return selList;
    }

    /**
     * @Description: 获取母本数据
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static List<Map<String, Object>> selInsParentByNo2(String docNo, String dataAuth) {

        String selSql = "";
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            selSql = " SELECT T.*, T2.ITEM_CODE_ID ITEM_CODE,T3.ITEM_LOT " + " FROM T_QM_INSPECT_PARENT_INFO T "
                    + "  LEFT JOIN T_QM_INSPECT_INFO T2 " + "  ON T.DOC_ID = T2.ID "
                    + " LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_SN = T.ITEM_SN " + " AND T3.DATA_AUTH = T.DATA_AUTH "
                    + " WHERE T.DOC_ID = ? " + " AND T.DATA_AUTH = ? " + " AND T2.DATA_AUTH = ? ";
        } else {
            selSql = " SELECT T.*, T2.ITEM_CODE_ID ITEM_CODE,T3.ITEM_LOT " + " FROM T_QM_INSPECT_PARENT_INFO T "
                    + "  LEFT JOIN T_QM_INSPECT_INFO T2 " + "  ON T.DOC_ID = T2.ID "
                    + " LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_SN = T.ITEM_SN " + " AND T3.DATA_AUTH = T.DATA_AUTH "
                    + " WHERE T.DOC_ID = ? " + " AND T.DATA_AUTH = ? " + " AND T2.DATA_AUTH = ? ";
        }

        List<Map<String, Object>> selList = ServiceFacade.getDaoSupport().queryForMapList(selSql,
                new Object[]{docNo, dataAuth, dataAuth});

        return selList;
    }

    /**
     * @Description: 检验单保存-修改母本信息数据
     * @Param: InsParentInfo 母本信息--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-28 wzy 创建方法
     */
    public static void editParentByResult(QmInspectParentInfo insParentInfo) {
//		List<Object> list = new ArrayList<Object>();
//		TableDataMapExt midItem = new TableDataMapExt();
//		midItem.setTableName("T_QM_INSPECT_PARENT_INFO");
//		midItem.getColMap().put("EDIT_TIME", insParentInfo.getCreateTime());
//		midItem.getColMap().put("EDIT_USER", insParentInfo.getCreateUser());
//		midItem.getColMap().put("DATA_AUTH", insParentInfo.getDataAuth());
//		midItem.getColMap().put("TEST_RESULT", insParentInfo.getTestResult());
//		midItem.getColMap().put("TEST_STATUS", insParentInfo.getTestStatus());
//		midItem.setSqlWhere(" AND DOC_NO=?  AND DATA_AUTH=? AND TEST_RESULT IS NULL ");
//		list.add(insParentInfo.getDocNo());
//		list.add(insParentInfo.getDataAuth());
//		midItem.setSqlWhereArgs(list);
//		modelService.edit(midItem);
//		TableOperateLoger.SaveTablerOperateLog(midItem.getTableName(), insParentInfo.getDataAuth(),
//				CommMethod.getSessionUser().getId(), CommMethod.getSessionUser().getName(), 2, midItem.getColMap(),
//				"com.more.mes.qm.inspection.InspectionDao", insParentInfo.getId());

        StringBuffer sb = new StringBuffer();
        sb.append(" UPDATE T_QM_INSPECT_PARENT_INFO  SET ");
        sb.append(" EDIT_TIME = ?, ");
        sb.append(" EDIT_USER = ?, ");
        sb.append(" DATA_AUTH = ?, ");
        sb.append(" TEST_RESULT = ?, ");
        sb.append(" TEST_STATUS = ? ");
        sb.append(" WHERE DOC_ID=?  AND DATA_AUTH=? AND TEST_RESULT IS NULL  AND TEST_QTY IS NOT NULL ");

        ServiceFacade.getDaoSupport().executeSQL(sb.toString(),
                new Object[]{insParentInfo.getCreateTime(), insParentInfo.getCreateUser(),
                        insParentInfo.getDataAuth(), insParentInfo.getTestResult(), insParentInfo.getTestStatus(),
                        insParentInfo.getDocId(), insParentInfo.getDataAuth()});
    }

    /**
     * @return
     * @Description: 获取仓库信息
     * @Param: docNo 单号
     * @Param: itemCode 料号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static Map<String, Object> selWhCodeBySn(String docNo, String itemCode, String dataAuth) {
        String selSql = "";
        // 2020- 11-26 zqh
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            selSql = "  SELECT WH_ID AS WH_CODE " + " FROM T_WMS_RECEIVE_ITEM T " + "  WHERE T.DOC_NO = ? "
                    + "  AND T.ITEM_CODE_ID = ? " + "  AND T.DATA_AUTH = ?  LIMIT  1 ";

        } else {
            selSql = "  SELECT WH_ID AS WH_CODE " + " FROM T_WMS_RECEIVE_ITEM T " + "  WHERE T.DOC_NO = ? "
                    + "  AND T.ITEM_CODE_ID = ? " + "  AND T.DATA_AUTH = ?  AND ROWNUM = 1";
        }

        Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(selSql,
                new Object[]{docNo, itemCode, dataAuth});
        if (null != map && map.size() > 0) {

        } else {
            if (dbtype.equals("pg")) {
                selSql = "  SELECT WH_ID AS WH_CODE " + " FROM T_WMS_OUTSTOCK_ITEM T " + "  WHERE T.DOC_NO = ? "
                        + "  AND T.ITEM_CODE_ID = ? " + "  AND T.DATA_AUTH = ?  LIMIT  1";

            } else {
                selSql = "  SELECT WH_ID AS WH_CODE " + " FROM T_WMS_OUTSTOCK_ITEM T " + "  WHERE T.DOC_NO = ? "
                        + "  AND T.ITEM_CODE_ID = ? " + "  AND T.DATA_AUTH = ?  AND ROWNUM = 1";
            }

            map = ServiceFacade.getDaoSupport().queryForMap(selSql, new Object[]{docNo, itemCode, dataAuth});
        }
        return map;
    }

//	/**
//	 * @Description: 获取检验单信息
//	 * @Param: docNo 单号
//	 * @Param: dataAuth 组织机构
//	 * @Author: wzy
//	 * @ChangeLog: 2020-9-1 wzy 创建方法
//	 */
//	public static Map<String, Object> selInsInfoByCode(String docNo, String dataAuth) {
//
//		String selSql = " SELECT T.CONNECT_DOC,T.TEST_RESULT,T.TEST_STEP,T.ITEM_CODE, "
//				+ " T.REVIEW_RESULT,T.CUST_CODE,T.SUPPLIER_CODE,T.INSEPCT_GRADE,t.SEND_QTY "
//				+ " FROM T_QM_INSPECT_INFO T " + " WHERE T.DOC_NO=? AND T.DATA_AUTH=? ";
//
//		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(selSql, new Object[] { docNo, dataAuth });
//
//
//		return map;
//	}

    /**
     * @Description: 获取检验单信息
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static QmInspectInfo selInsInfoByCode(String docNo, String dataAuth) {

//		String selSql = " SELECT T.CONNECT_DOC,T.TEST_RESULT,T.TEST_STEP,T.ITEM_CODE, "
//				+ " T.REVIEW_RESULT,T.CUST_CODE,T.SUPPLIER_CODE,T.INSEPCT_GRADE,t.SEND_QTY "
//				+ " FROM T_QM_INSPECT_INFO T   WHERE T.DOC_NO=? AND T.DATA_AUTH=? ";

        String sql = "SELECT * FROM T_QM_INSPECT_INFO WHERE DOC_NO=? AND DATA_AUTH=? ";
        QmInspectInfo bean = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[]{docNo, dataAuth},
                QmInspectInfo.class);

        return bean;
    }

    /**
     * @Description: 获取检验单信息
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static QmInspectInfo selInsInfoByDocId(String docId) {

//		String selSql = " SELECT T.CONNECT_DOC,T.TEST_RESULT,T.TEST_STEP,T.ITEM_CODE, "
//				+ " T.REVIEW_RESULT,T.CUST_CODE,T.SUPPLIER_CODE,T.INSEPCT_GRADE,t.SEND_QTY "
//				+ " FROM T_QM_INSPECT_INFO T   WHERE T.DOC_NO=? AND T.DATA_AUTH=? ";

        String sql = "SELECT * FROM T_QM_INSPECT_INFO WHERE Id =?   ";
        QmInspectInfo bean = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[]{docId},
                QmInspectInfo.class);

        return bean;
    }

    /**
     * @Description: 修改库存表信息 -出库情况(审核)
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: zqh
     * @ChangeLog: 2020-10-22 zqh 创建方法
     */
    public static void editStockInfoByNoWithAudi(String docNo, String dataAuth) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String editSql = "";
        if (dbtype.equals("pg")) {
            editSql = "UPDATE T_WMS_STOCK_INFO T1 \r\n" + "SET IS_INSPECT = 'Y',\r\n" + "QC_STATUS = C.TEST_RESULT,\r\n"
                    + "INSPECT_TIME = NOW( ) \r\n" + "FROM\r\n" + "  (\r\n" + "SELECT\r\n" + "	CASE \r\n"
                    + "			WHEN A.TEST_RESULT = '1' OR A.TEST_RESULT IS NULL  THEN\r\n"
                    + "			'0' ELSE'1' \r\n" + "		END TEST_RESULT,\r\n" + "  A.ITEM_SN \r\n" + "FROM\r\n"
                    + "  (\r\n" + "SELECT\r\n" + "  AVG( to_number ( B.TEST_RESULT, '9999.99' ) ) TEST_RESULT,\r\n"
                    + "  B.ITEM_SN \r\n" + "FROM\r\n" + "  T_QM_INSPECT_PARENT_INFO B \r\n" + "WHERE\r\n"
                    + "  B.DOC_ID = ?\r\n" + "  AND B.DATA_AUTH = ?\r\n" + "GROUP BY\r\n" + "  B.ITEM_SN \r\n"
                    + "  ) A \r\n" + "  ) C \r\n" + "WHERE\r\n" + "  T1.ITEM_SN = C.ITEM_SN \r\n"
                    + "  AND T1.DATA_AUTH = ?";
        } else {
            editSql = " MERGE INTO T_WMS_STOCK_INFO T "
                    + " USING (SELECT  DECODE(A.TEST_RESULT,NULL,'0','1', '0', '1') TEST_RESULT, " + " A.ITEM_SN "
                    + " FROM (SELECT AVG(B.TEST_RESULT) TEST_RESULT, B.ITEM_SN " + " FROM T_QM_INSPECT_PARENT_INFO B "
                    + " WHERE B.DOC_ID = ? AND B.DATA_AUTH = ? " + " GROUP BY B.ITEM_SN) A) C "
                    + " ON (T.ITEM_SN = C.ITEM_SN) " + " WHEN MATCHED THEN " + " UPDATE " + " SET T.IS_INSPECT = 'Y', "
                    + " T.QC_STATUS = C.TEST_RESULT, " + " T.INSPECT_TIME    = SYSDATE "
                    + " WHERE T.ITEM_SN = C.ITEM_SN " + " AND T.DATA_AUTH = ? ";
        }
        ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[]{docNo, dataAuth, dataAuth});
    }

    /**
     * OQC送检不交接 移除库存SN
     *
     * @param conDoc   关联单号
     * @param itemCode 物料料号
     * @param docNo    检验单
     * @return
     */
    public static void oqcExcuteDelStock(String conDoc, String dataAuth, String docNo) {
        // 判断销售发货是否交接
        List<Map<String, Object>> docTypeInfoList = getDocType(dataAuth, "DJ12");
        String isHandOver = StrKit.toString(docTypeInfoList.get(0).get("IS_HANDOVER"));
        if ("N".equals(isHandOver)) {
            String sql = " DELETE FROM T_WMS_STOCK_INFO  WHERE ITEM_SN "
                    + " IN ( SELECT ITEM_SN FROM T_QM_INSPECT_PARENT_INFO WHERE DOC_ID = ? AND DATA_AUTH = ? ) "
                    + " AND DATA_AUTH = ? ";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{docNo, dataAuth, dataAuth});

        }

    }

    public static List<Map<String, Object>> getDocType(String dataAuth, String typeSn) {
        String docTypeInfoSql = "SELECT IS_HANDOVER FROM T_WMS_DOC_TYPE T WHERE TYPE_SN=? AND DATA_AUTH=?";
        return ServiceFacade.getDaoSupport().queryForMapList(docTypeInfoSql, new Object[]{typeSn, dataAuth});
    }

    /**
     * 审核时判断当前检验单的关联单号的实抽数量是否达到采购入库单的计划数量
     *
     * @param conDoc   关联单号
     * @param itemCode 物料料号
     * @return
     */
    public static void excutePoReceive(String conDoc, String dataAuth, String itemCode, String docNo, String deptId,
                                       boolean updateNumFlag, String userId) {
        // 判断当前检验单号是不是采购入库单
        String sqlForExcutePoReceive = "select *\r\n" + "   from T_WMS_RECEIVE_DOC t\r\n" + "  where DOC_NO = ?\r\n"
                + "    and data_auth = ?\r\n" + "    and DOC_TYPE = 'DJ02'";
        List<Map<String, Object>> poReceiveList = ServiceFacade.getDaoSupport().queryForMapList(sqlForExcutePoReceive,
                new Object[]{conDoc, dataAuth});
        poReceiveList = MapKeyToUpperCase.upperCaseMapList(poReceiveList);
        if (poReceiveList.size() != 0) {
            // 获取采购入库单的是否交接标志和是否允许单据超收标志
            String docTypeInfoSql = "select * from T_WMS_DOC_TYPE t where TYPE_SN='DJ02' and data_auth=?";
            List<Map<String, Object>> docTypeInfoList = ServiceFacade.getDaoSupport().queryForMapList(docTypeInfoSql,
                    new Object[]{dataAuth});
            docTypeInfoList = MapKeyToUpperCase.upperCaseMapList(docTypeInfoList);
            String isHandOver = StrKit.toString(docTypeInfoList.get(0).get("IS_HANDOVER"));
            String isExcessReceive = StrKit.toString(docTypeInfoList.get(0).get("IS_EXCESS_RECEIVE"));
            if ("N".equals(isHandOver)) {
                // 根据检验单号从母本信息表中取得单号下所有物料SN的信息
                String sqlForQmParentInfo = "select t1.item_sn, t2.item_id,T3.ITEM_SEQ,t2.doc_no, t1.item_qty,T3.ITEM_CODE\r\n"
                        + "  from T_QM_INSPECT_PARENT_INFO t1\r\n" + "  left join T_WMS_RECEIVE_DETAIL t2\r\n"
                        + "    on t1.item_sn = t2.item_sn\r\n" + "   and T1.DATA_AUTH = T2.DATA_AUTH\r\n"
                        + "	 LEFT JOIN T_WMS_RECEIVE_ITEM T3\r\n" + "	 ON T2.ITEM_ID=T3.ID\r\n"
                        + "	 and T2.DATA_AUTH = T3.DATA_AUTH\r\n" + " where t1.doc_id = ?\r\n"
                        + "   AND T1.DATA_AUTH = ?\r\n" + " ";
                List<Map<String, Object>> itemSnList = ServiceFacade.getDaoSupport().queryForMapList(sqlForQmParentInfo,
                        new Object[]{docNo, dataAuth});
                itemSnList = MapKeyToUpperCase.upperCaseMapList(itemSnList);
                // 修改入库单物料料号表交接数量
                Map<String, List<Map<String, Object>>> ylist = itemSnList.stream().collect(
                        Collectors.groupingBy(e -> MapKeyToUpperCase.upperCaseMap(e).get("ITEM_ID").toString()));
                for (String key : ylist.keySet()) {
                    List itemIdList = ylist.get(key);
                    String itemId = key; // 入库物料表ID
                    double handOverQty = 0;
                    List detailSnList = new ArrayList();
                    for (int i = 0; i < itemIdList.size(); i++) {
                        Map itemMap = (Map) itemIdList.get(i);
                        itemMap = MapKeyToUpperCase.upperCaseMap(itemMap);
                        handOverQty = handOverQty + Double.valueOf(itemMap.get("ITEM_QTY").toString());
                        String detailSn = itemMap.get("ITEM_SN").toString();
                        detailSnList.add(detailSn);
                    }

                    String handOverQtyByItemId = "SELECT ITEM_SEQ,CONNECT_DOC,HANDOVER_QTY,PLAN_QTY,ITEM_CODE_ID,FIRST_TIME,RECEIVE_QTY\r\n"
                            + "  FROM T_WMS_RECEIVE_ITEM\r\n" + " WHERE ID = ?\r\n" + "   AND DATA_AUTH = ?";
                    List<Map<String, Object>> handOverQtyList = ServiceFacade.getDaoSupport()
                            .queryForMapList(handOverQtyByItemId, new Object[]{key, dataAuth});
                    handOverQtyList = MapKeyToUpperCase.upperCaseMapList(handOverQtyList);
                    String itemSeq = StrKit.toString(handOverQtyList.get(0).get("ITEM_SEQ")); // 项次
                    String itemCodeById = StrKit.toString(handOverQtyList.get(0).get("ITEM_CODE_ID")); // 物料料号
                    String connectDoc = StrKit.toString(handOverQtyList.get(0).get("CONNECT_DOC")); // 采购单号
                    int planQty = Integer.parseInt(StrKit.toString(handOverQtyList.get(0).get("PLAN_QTY"))); // 计划数量
                    String originhandOverQtyStr = handOverQtyList.get(0).get("HANDOVER_QTY") == null ? "0"
                            : handOverQtyList.get(0).get("HANDOVER_QTY").toString();
                    double originhandOverQty = Double.valueOf(originhandOverQtyStr);
                    double updatehandOverQty = originhandOverQty + handOverQty;
                    String firstTime = handOverQtyList.get(0).get("FIRST_TIME") == null ? ""
                            : handOverQtyList.get(0).get("FIRST_TIME").toString();// 首个交接时间
                    double receiveQty = Double.valueOf(handOverQtyList.get(0).get("HANDOVER_QTY") == null ? "0"
                            : handOverQtyList.get(0).get("RECEIVE_QTY").toString()); // 收料数量

                    if (updateNumFlag) {
                        // 修改入库单物料SN详情表交接信息
                        for (int i = 0; i < detailSnList.size(); i++) {
//							TableDataMapExt TitemDetail = new TableDataMapExt();
//							TitemDetail.setTableName("T_WMS_RECEIVE_DETAIL");
//							TitemDetail.getColMap().put("HANDOVER_EMP", CommMethod.getSessionUser().getId());
//							TitemDetail.getColMap().put("HANDOVER_TIME", DateUtil.getCurDate());
//							TitemDetail.getColMap().put("EDIT_USER", CommMethod.getSessionUser().getId());
//							TitemDetail.getColMap().put("EDIT_TIME", DateUtil.getCurDate());
//							TitemDetail.setSqlWhere(" and ITEM_SN= ? and DATA_AUTH=? ");
//							List<Object> itemDetailList = new ArrayList<Object>();
//							itemDetailList.add(detailSnList.get(i).toString());
//							itemDetailList.add(dataAuth);
//							TitemDetail.setSqlWhereArgs(itemDetailList);
//							modelService.edit(TitemDetail);
                            String sql = "UPDATE T_WMS_RECEIVE_DETAIL SET " + " HANDOVER_EMP =?," + " HANDOVER_TIME =?,"
                                    + " EDIT_USER = ? ," + " EDIT_TIME = ? " + " WHERE  ITEM_SN= ? AND DATA_AUTH= ? ";
                            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{userId, DateKit.currentTime(),
                                    userId, DateKit.currentTime(), detailSnList.get(i), dataAuth});
                        }
                        // 修改入库单物料料号表交接数量
//						TableDataMapExt Titem = new TableDataMapExt();
//						Titem.setTableName("T_WMS_RECEIVE_ITEM");
//						Titem.getColMap().put("HANDOVER_QTY", updatehandOverQty);
//						Titem.getColMap().put("EDIT_USER", CommMethod.getSessionUser().getId());
//						Titem.getColMap().put("EDIT_TIME", DateUtil.getCurDate());
//						if ("".equals(firstTime)) {
//							Titem.getColMap().put("FIRST_TIME", DateUtil.getCurDate());
//						}
//						if (receiveQty >= planQty) {
//							Titem.getColMap().put("FINISH_TIME", DateUtil.getCurDate());
//						}
//						Titem.setSqlWhere(" and ID= ? and DATA_AUTH=? ");
//						List<Object> itemList = new ArrayList<Object>();
//						itemList.add(itemId);
//						itemList.add(dataAuth);
//						Titem.setSqlWhereArgs(itemList);
//						modelService.edit(Titem);
                        Map<String, Object> params = new HashMap<String, Object>();
                        StringBuffer upsql = new StringBuffer(" update T_WMS_RECEIVE_ITEM set ");
                        upsql.append(" HANDOVER_QTY = ? , ");
                        upsql.append(" EDIT_USER = ? , ");
                        upsql.append(" EDIT_TIME = ?  ");
                        upsql.append(" where ID= ? and DATA_AUTH= ? ");
                        // ServiceFacade.getDaoSupport().executeSQL(upsql.toString(), params);
                        if ("".equals(firstTime) || receiveQty >= planQty) {
                            upsql.append(" AND FIRST_TIME = ? ");
                            params.put("firstTime", DateKit.currentTime());
                            ServiceFacade.getDaoSupport().executeSQL(upsql.toString(), new Object[]{updatehandOverQty,
                                    userId, DateKit.currentTime(), itemId, dataAuth, DateKit.currentTime()});
                        } else {
                            ServiceFacade.getDaoSupport().executeSQL(upsql.toString(), new Object[]{updatehandOverQty,
                                    userId, DateKit.currentTime(), itemId, dataAuth});
                        }

                        // 更新完入库单物料料号表交接数量后得到当前最新的交接数量
                        String newhandOverQtyByItemId = "SELECT ITEM_SEQ,CONNECT_DOC,HANDOVER_QTY,PLAN_QTY\r\n"
                                + "  FROM T_WMS_RECEIVE_ITEM\r\n" + " WHERE ID = ?\r\n" + "   AND DATA_AUTH = ?";
                        List<Map<String, Object>> newhandOverQtyList = ServiceFacade.getDaoSupport()
                                .queryForMapList(newhandOverQtyByItemId, new Object[]{key, dataAuth});
                        newhandOverQtyList = MapKeyToUpperCase.upperCaseMapList(newhandOverQtyList);
                        double lasthandOverQty = Double
                                .valueOf(newhandOverQtyList.get(0).get("HANDOVER_QTY").toString());

                        String upsql2 = " UPDATE T_WMS_PO_DETAIL SET  " + " RECEIVE_NUM = ? ," + " EDIT_USER = ?, "
                                + " EDIT_TIME = ?, " + " DEPT_ID =? "
                                + " WHERE PO_DOC= ? AND ITEM_CODE_ID=? AND ITEM_SEQ=? AND DATA_AUTH=?  ";

                        ServiceFacade.getDaoSupport().executeSQL(upsql2, new Object[]{lasthandOverQty, userId,
                                DateKit.currentTime(), deptId, connectDoc, itemCodeById, itemSeq, dataAuth});

                    }

                    String docStatus = "2";
                    String itemdocStatus = "2";
                    if ("N".equals(isExcessReceive)) { // 超收标志为N
                        String countForPodetail = "SELECT COUNT(*) COUNT\r\n" + "      FROM T_WMS_PO_DETAIL T\r\n"
                                + "     WHERE T.PO_DOC = ?\r\n"
                                + "       AND T.PLAN_NUM > COALESCE(T.RECEIVE_NUM, 0)\r\n"
                                + "       AND T.DATA_AUTH = ?\r\n" + "";

                        List<Map<String, Object>> countPodetailList = ServiceFacade.getDaoSupport()
                                .queryForMapList(countForPodetail, new Object[]{connectDoc, dataAuth});
                        countPodetailList = MapKeyToUpperCase.upperCaseMapList(countPodetailList);
                        int countPodetail = Integer.parseInt(countPodetailList.get(0).get("COUNT").toString());
                        if (countPodetail == 0) { // 当前不存在计划量大于接收数量，则修改采购为关结状态
                            docStatus = "3";
                        } else {
                            docStatus = "2";
                        }

                        // 判断采购入库物料表计划数量和交接数量
                        String countForItemdetail = "SELECT COUNT(*) COUNT\r\n" + "      FROM T_WMS_RECEIVE_ITEM T\r\n"
                                + "     WHERE T.PLAN_QTY > COALESCE(T.HANDOVER_QTY, 0)\r\n"
                                + "       AND T.DATA_AUTH = ?\r\n" + "       AND T.ID = ?\r\n" + "";

                        List<Map<String, Object>> countItemdetailList = ServiceFacade.getDaoSupport()
                                .queryForMapList(countForItemdetail, new Object[]{dataAuth, itemId});
                        countItemdetailList = MapKeyToUpperCase.upperCaseMapList(countItemdetailList);
                        int countItemdetail = Integer.parseInt(countItemdetailList.get(0).get("COUNT").toString());
                        if (countItemdetail == 0) { // 当前不存在计划量大于接收数量，则修改采购为关结状态
                            itemdocStatus = "3";
                        } else {
                            itemdocStatus = "2";
                        }
                    } else {
                        String sqlForExcessReceiveRate = "";
                        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
                            sqlForExcessReceiveRate = " SELECT COALESCE\r\n"
                                    + "	( T2.EXCESS_RECEIVE_RATE, 0 ) AS EXCESS_RECEIVE_RATE \r\n" + "FROM\r\n"
                                    + "	T_CO_ITEM\r\n"
                                    + "	T LEFT JOIN T_CO_ITEM_ABC T2 ON T.ABC_TYPE = T2.ABC_TYPE \r\n"
                                    + "	AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + "WHERE\r\n" + "	T.ID = ? \r\n"
                                    + "	AND T.DATA_AUTH = ? \r\n" + "	LIMIT 1 ";
                        } else {
                            sqlForExcessReceiveRate = "SELECT NVL(T2.EXCESS_RECEIVE_RATE, 0) AS EXCESS_RECEIVE_RATE \r\n"
                                    + "    FROM T_CO_ITEM T\r\n" + "    LEFT JOIN T_CO_ITEM_ABC T2\r\n"
                                    + "      ON T.ABC_TYPE = T2.ABC_TYPE\r\n"
                                    + "     AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + "   WHERE T.ID = ?\r\n"
                                    + "     AND T.DATA_AUTH = ?\r\n" + "     AND ROWNUM = 1";
                        }
                        List<Map<String, Object>> ReceiveRateList = ServiceFacade.getDaoSupport()
                                .queryForMapList(sqlForExcessReceiveRate, new Object[]{itemCodeById, dataAuth});
                        ReceiveRateList = MapKeyToUpperCase.upperCaseMapList(ReceiveRateList);
                        String excessReceiveRate = StrKit.toString(ReceiveRateList.get(0).get("EXCESS_RECEIVE_RATE")); // 获取超收比率

                        if ("".equals(excessReceiveRate)) {
                            docStatus = "2";
                            itemdocStatus = "2";
                        } else {
                            String sqlForItemCodeByConnectDoc = "SELECT ITEM_CODE_ID\r\n"
                                    + "  FROM T_WMS_PO_DETAIL T\r\n" + " WHERE T.PO_DOC = ?\r\n"
                                    + "   AND T.DATA_AUTH = ?\r\n" + "";

                            List<Map<String, Object>> poDetailItemCodeList = ServiceFacade.getDaoSupport()
                                    .queryForMapList(sqlForItemCodeByConnectDoc, new Object[]{connectDoc, dataAuth});
                            poDetailItemCodeList = MapKeyToUpperCase.upperCaseMapList(poDetailItemCodeList);
                            List poDetailItemCode = new ArrayList<>();
                            for (int i = 0; i < poDetailItemCodeList.size(); i++) {
                                String addItemCode = poDetailItemCodeList.get(i).get("ITEM_CODE_ID").toString();
                                poDetailItemCode.add(addItemCode);
                            }

                            for (int i = 0; i < poDetailItemCode.size(); i++) {
                                String eachItemCode = poDetailItemCode.get(i).toString();
                                String sqlForExcessReceiveRateByItemCode = "";
                                if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
                                    sqlForExcessReceiveRateByItemCode = "SELECT COALESCE\r\n"
                                            + "	( T2.EXCESS_RECEIVE_RATE, 0 ) AS EXCESS_RECEIVE_RATE \r\n" + "FROM\r\n"
                                            + "	T_CO_ITEM\r\n"
                                            + "	T LEFT JOIN T_CO_ITEM_ABC T2 ON T.ABC_TYPE = T2.ABC_TYPE \r\n"
                                            + "	AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + "WHERE\r\n" + "	T.ID = ? \r\n"
                                            + "	AND T.DATA_AUTH = ? \r\n" + "	LIMIT 1 ";
                                } else {
                                    sqlForExcessReceiveRateByItemCode = "SELECT NVL(T2.EXCESS_RECEIVE_RATE, 0) AS EXCESS_RECEIVE_RATE \r\n"
                                            + "    FROM T_CO_ITEM T\r\n" + "    LEFT JOIN T_CO_ITEM_ABC T2\r\n"
                                            + "      ON T.ABC_TYPE = T2.ABC_TYPE\r\n"
                                            + "     AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + "   WHERE T.ID = ?\r\n"
                                            + "     AND T.DATA_AUTH = ?\r\n" + "     AND ROWNUM = 1";
                                }
                                List<Map<String, Object>> eachReceiveRateList = ServiceFacade.getDaoSupport()
                                        .queryForMapList(sqlForExcessReceiveRateByItemCode,
                                                new Object[]{eachItemCode, dataAuth});
                                eachReceiveRateList = MapKeyToUpperCase.upperCaseMapList(eachReceiveRateList);
                                String eachexcessReceiveRate = StrKit
                                        .toString(eachReceiveRateList.get(0).get("EXCESS_RECEIVE_RATE")); // 获取超收比率
                                double eachexcessReceiveRateDl = Double.parseDouble(eachexcessReceiveRate)
                                        / Double.parseDouble("100");
                                String countIfExcessReceiveSql = "";
                                if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
                                    countIfExcessReceiveSql = "SELECT COUNT(*) COUNT\r\n"
                                            + "            FROM T_WMS_PO_DETAIL T\r\n"
                                            + "           WHERE T.PO_DOC = ?\r\n"
                                            + "             AND T.PLAN_NUM * (1 + ?) > COALESCE(T.RECEIVE_NUM,0)\r\n"
                                            + "             AND T.DATA_AUTH = ? AND ITEM_CODE_ID = ?";
                                } else {
                                    countIfExcessReceiveSql = "SELECT COUNT(*) COUNT\r\n"
                                            + "            FROM T_WMS_PO_DETAIL T\r\n"
                                            + "           WHERE T.PO_DOC = ?\r\n"
                                            + "             AND T.PLAN_NUM * (1 + ?) > NVL(T.RECEIVE_NUM,0)\r\n"
                                            + "             AND T.DATA_AUTH = ? AND ITEM_CODE_ID = ?";
                                }

                                List<Map<String, Object>> countExcessReceiveList = ServiceFacade.getDaoSupport()
                                        .queryForMapList(countIfExcessReceiveSql, new Object[]{connectDoc,
                                                eachexcessReceiveRateDl, dataAuth, eachItemCode});
                                countExcessReceiveList = MapKeyToUpperCase.upperCaseMapList(countExcessReceiveList);
                                int countExcessReceive = Integer
                                        .parseInt(countExcessReceiveList.get(0).get("COUNT").toString());
                                if (countExcessReceive == 0) { // 当前不存在计划量大于接收数量，则修改采购为关结状态
                                    docStatus = "3";
                                } else {
                                    docStatus = "2";
                                    break;
                                }
                            }

                            double excessReceiveRateDl = Double.parseDouble(excessReceiveRate)
                                    / Double.parseDouble("100");
                            // 判断采购入库物料表计划数量和交接数量
                            String countIfExcessReceiveItemSql = "SELECT COUNT(*) COUNT\r\n"
                                    + "            FROM T_WMS_RECEIVE_ITEM T\r\n"
                                    + "             where T.PLAN_QTY * (1 + ?) > COALESCE(T.HANDOVER_QTY,0)\r\n"
                                    + "             AND T.DATA_AUTH = ?\r\n" + "             AND T.ID = ? ";

                            List<Map<String, Object>> countItemExcessReceiveList = ServiceFacade.getDaoSupport()
                                    .queryForMapList(countIfExcessReceiveItemSql,
                                            new Object[]{excessReceiveRateDl, dataAuth, itemId});
                            countItemExcessReceiveList = MapKeyToUpperCase.upperCaseMapList(countItemExcessReceiveList);
                            int countItemExcessReceive = Integer
                                    .parseInt(countItemExcessReceiveList.get(0).get("COUNT").toString());
                            if (countItemExcessReceive == 0) { // 当前不存在计划量大于接收数量，则修改采购为关结状态
                                itemdocStatus = "3";
                            } else {
                                itemdocStatus = "2";
                            }
                        }
                    }

                    if ("3".equals(docStatus)) { // 如果单据状态需要关结
//						TableDataMapExt wmsPoInfo = new TableDataMapExt();
//						wmsPoInfo.setTableName("T_WMS_PO_INFO");
//						wmsPoInfo.getColMap().put("CLOSE_MAN", CommMethod.getSessionUser().getId());
//						wmsPoInfo.getColMap().put("CLOSE_TIME", DateUtil.getCurDate());
//						wmsPoInfo.getColMap().put("STATUS", docStatus);
//						wmsPoInfo.getColMap().put("EDIT_USER", CommMethod.getSessionUser().getId());
//						wmsPoInfo.getColMap().put("EDIT_TIME", DateUtil.getCurDate());
//						wmsPoInfo.getColMap().put("DEPT_ID", deptId);
//						wmsPoInfo.setSqlWhere(" and PO_DOC= ? and DATA_AUTH=? ");
//						List<Object> poInfoList = new ArrayList<Object>();
//						poInfoList.add(connectDoc);
//						poInfoList.add(dataAuth);
//						wmsPoInfo.setSqlWhereArgs(poInfoList);
//						modelService.edit(wmsPoInfo);
                        String usql = " UPDATE T_WMS_PO_INFO SET " + " CLOSE_MAN =? ," + " CLOSE_TIME =? ,"
                                + " STATUS =? ," + " EDIT_USER =? ," + " EDIT_TIME =? , DEPT_ID = ? "
                                + " WHERE PO_DOC= ? AND DATA_AUTH=? ";

                        ServiceFacade.getDaoSupport().executeSQL(usql, new Object[]{userId, DateKit.currentTime(),
                                docStatus, userId, DateKit.currentTime(), deptId, connectDoc, dataAuth});

                    } else {
//						TableDataMapExt wmsPoInfo = new TableDataMapExt();
//						wmsPoInfo.setTableName("T_WMS_PO_INFO");
//						wmsPoInfo.getColMap().put("STATUS", docStatus);
//						wmsPoInfo.getColMap().put("EDIT_USER", CommMethod.getSessionUser().getId());
//						wmsPoInfo.getColMap().put("EDIT_TIME", DateUtil.getCurDate());
//						wmsPoInfo.getColMap().put("DEPT_ID", deptId);
//						wmsPoInfo.setSqlWhere(" and PO_DOC= ? and DATA_AUTH=? ");
//						List<Object> poInfoList = new ArrayList<Object>();
//						poInfoList.add(connectDoc);
//						poInfoList.add(dataAuth);
//						wmsPoInfo.setSqlWhereArgs(poInfoList);
//						modelService.edit(wmsPoInfo);
                        String usql = " UPDATE T_WMS_PO_INFO SET " + " STATUS =? ," + " EDIT_USER =? ,"
                                + " EDIT_TIME =? , DEPT_ID = ? " + " WHERE PO_DOC= ? AND DATA_AUTH=? ";

                        ServiceFacade.getDaoSupport().executeSQL(usql, new Object[]{docStatus, userId,
                                DateKit.currentTime(), deptId, connectDoc, dataAuth});
                    }

                    if ("3".equals(itemdocStatus)) {
                        // 修改FM-采购入库单物料列表单据状态
//						TableDataMapExt docItem = new TableDataMapExt();
//						docItem.setTableName("T_WMS_RECEIVE_ITEM");
//						docItem.getColMap().put("STATUS", "3");
//						docItem.getColMap().put("CLOSE_TIME", DateUtil.getCurDate());
//						docItem.setSqlWhere(" and ID= ? and DATA_AUTH=? ");
//						List<Object> wListItem = new ArrayList<Object>();
//						wListItem.add(itemId);
//						wListItem.add(dataAuth);
//						docItem.setSqlWhereArgs(wListItem);
//						modelService.edit(docItem);
                        String usql = " update  T_WMS_RECEIVE_ITEM set " + " STATUS = '3' ," + " CLOSE_TIME = ? "
                                + " where  ID= ? and DATA_AUTH = ? ";
                        ServiceFacade.getDaoSupport().executeSQL(usql,
                                new Object[]{DateKit.currentTime(), itemId, dataAuth});

                    }

                }

//					String getDocItemInfo = "select t1.item_seq as ITEM_SEQ,t1.connect_doc as CONNECT_DOC,t1.RECEIVE_QTY,t1.PLAN_QTY \r\n" +
//							"  from T_WMS_RECEIVE_ITEM t1\r\n" +
//							"  left join T_WMS_RECEIVE_DETAIL t2\r\n" +
//							"    on t1.id = t2.item_id\r\n" +
//							" where t1.DOC_NO = ?\r\n" +
//							"   and t1.ITEM_CODE = ?\r\n" +
//							"   and t1.data_auth = ?\r\n" +
//							"";
//					List<Map<String, Object>> docItemInfoList=ServiceFacade.getDaoSupport().queryForMapList(getDocItemInfo,new Object[] {conDoc,itemCode,dataAuth} );
//					String itemSeq = StrKit.toString(docItemInfoList.get(0).get("ITEM_SEQ")); //项次
//					String connectDoc = StrKit.toString(docItemInfoList.get(0).get("CONNECT_DOC")); //采购单号
//					String receiveQty=StrKit.toString(docItemInfoList.get(0).get("RECEIVE_QTY")); //接收数量
//					String planQty=StrKit.toString(docItemInfoList.get(0).get("PLAN_QTY")); //计划数量

                String sqlForAllItemByConDoc = "SELECT COUNT(*) COUNT   FROM T_WMS_RECEIVE_ITEM  WHERE STATUS IN ('1','2')    AND DOC_NO = ?  ";
                List<Map<String, Object>> countItemList = ServiceFacade.getDaoSupport()
                        .queryForMapList(sqlForAllItemByConDoc, new Object[]{conDoc});
                countItemList = MapKeyToUpperCase.upperCaseMapList(countItemList);
                int countOpen = Integer.parseInt(countItemList.get(0).get("COUNT").toString());
                if (countOpen == 0) {
                    // 修改采购入库单主表单据状态
//					TableDataMapExt doc = new TableDataMapExt();
//					doc.setTableName("T_WMS_RECEIVE_DOC");
//					doc.getColMap().put("DOC_STATUS", "3");
//					doc.getColMap().put("CLOSE_TIME", DateUtil.getCurDate());
//					doc.getColMap().put("CLOSE_EMP", CommMethod.getSessionUser().getId());
//					doc.setSqlWhere(" and DOC_NO= ? and DATA_AUTH=? ");
//					List<Object> wList = new ArrayList<Object>();
//					wList.add(conDoc);
//					wList.add(dataAuth);
//					doc.setSqlWhereArgs(wList);
//					modelService.edit(doc);
                    String usql = " UPDATE T_WMS_RECEIVE_DOC SET " + " DOC_STATUS = '3' , " + " CLOSE_TIME = ?  , "
                            + " CLOSE_EMP = ? " + " WHERE DOC_NO= ? and DATA_AUTH=? ";

                    ServiceFacade.getDaoSupport().executeSQL(usql,
                            new Object[]{DateKit.currentTime(), userId, conDoc, dataAuth});
                }

            }
        }
    }

    /**
     * @Description: 获取检验等级
     * @Param: testResult 检验结果
     * @Param: insepctGrade 检验等级
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法 2020-10-20 wzy selInsGradeByGrade 调整sql
     */
    public static List<Map<String, Object>> selInsGradeByGrade(String testResult, String insepctGrade, String dataAuth,
                                                               String testStep, String supplierCode, String itemCode, String custCode) {
        Map<String, Object> map = MapKit.newHashMap();
        ;
        // String selSql = " SELECT ID,LOT_QTY " + " FROM T_QM_INSPECT_GRADE T "
        // + " WHERE T.TEST_RESULT=:testResult AND T.DATA_AUTH =:dataAuth AND
        // T.STATUS='1' "
        // + " AND T.TEST_STEP=:testStep " + " AND T.ITEM_CODE=:itemCode ";
        String selSql = " select ID,LOT_QTY from ( " + " select * from (  " + " SELECT * "
                + "  FROM T_QM_INSPECT_GRADE T  " + " WHERE DATA_AUTH=:dataAuth " + " AND  T.STATUS='1' "
                + " order by CREATE_TIME desc) T1 ";
        // 2020- 11-26 zqh
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            selSql += " LIMIT 1 ) T ";
        } else {
            selSql += " where rownum =1) T ";
        }

        selSql += "  where T.TEST_RESULT=:testResult AND T.DATA_AUTH =:dataAuth " + "  AND T.STATUS='1' "
                + " AND T.TEST_STEP=:testStep     AND T.ITEM_CODE_ID=:itemCode  ";
        map.put("testResult", testResult);
        map.put("dataAuth", dataAuth);
        map.put("testStep", testStep);
        map.put("itemCode", itemCode);
        if (StrKit.isNotBlank(insepctGrade)) {
            selSql += " AND T.INSEPCT_GRADE=:insepctGrade ";
            map.put("insepctGrade", insepctGrade);
        }
        if (StrKit.isNotBlank(supplierCode)) {
            selSql += " AND T.SUPPLIER_ID=:supplierCode ";
            map.put("supplierCode", supplierCode);
        }
        if (StrKit.isNotBlank(custCode)) {
            selSql += " AND T.CUST_ID=:custCode ";
            map.put("custCode", custCode);
        }
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(selSql, map);
        return MapKeyToUpperCase.upperCaseMapList(list);
    }

    /**
     * @Description: 获取检验等级
     * @Param: testResult 检验结果
     * @Param: insepctGrade 检验等级
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-10-19 wzy 创建方法 selGradeByGrade 2020-11-5 wzy selGradeByGrade
     * 调整sql
     */
    public static List<Map<String, Object>> selGradeByGrade(String insepctGrade, String dataAuth, String testStep,
                                                            String supplierCode, String itemCode, String custCode) {
        Map<String, Object> map = MapKit.newHashMap();
        ;
        /*
         * String selSql = " select * from ( " + "  select * from ( " + "  SELECT * " +
         * "  FROM T_QM_INSPECT_GRADE T  " + " WHERE DATA_AUTH=:dataAuth  " +
         * " order by CREATE_TIME desc) " + " where rownum =1) T " + " where 1=1 ";
         */
        String selSql = " SELECT T.* " + " FROM T_QM_INSPECT_GRADE T " + " WHERE T.STATUS='2' "
                + " AND T.DATA_AUTH=:dataAuth ";
        map.put("dataAuth", dataAuth);
        if (StrKit.isNotBlank(testStep)) {
            selSql += " AND T.TEST_STEP=:testStep ";
            map.put("testStep", testStep);
        }
        if (StrKit.isNotBlank(itemCode)) {
            selSql += " AND T.ITEM_CODE_ID=:itemCode ";
            map.put("itemCode", itemCode);
        }
        if (StrKit.isNotBlank(insepctGrade)) {
            selSql += " AND T.INSEPCT_GRADE=:insepctGrade ";
            map.put("insepctGrade", insepctGrade);
        }
        if (StrKit.isNotBlank(supplierCode)) {
            selSql += " AND T.SUPPLIER_ID=:supplierCode ";
            map.put("supplierCode", supplierCode);
        }
        if (StrKit.isNotBlank(custCode)) {
            selSql += " AND T.CUST_ID=:custCode ";
            map.put("custCode", custCode);
        }
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(selSql, map);
        return list;
    }

    /**
     * @Description: 修改检验等级记录
     * @Param: InsGradeInfo 检验检验等级记录--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static void editInsGrade(QmInspectGrade insGradeInfo) {

        ServiceFacade.getDaoSupport().update(insGradeInfo);

    }

    /**
     * @Description: 新增检验等级记录
     * @Param: InsGradeInfo 检验检验等级记录--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static void addInsGrade(QmInspectGrade insGradeInfo) {
        ServiceFacade.getDaoSupport().insert(insGradeInfo);

    }

    /**
     * @Description: 修改检验单信息-状态
     * @Param: InspectInfo 检验单信息--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-24 wzy 创建方法
     */
    public static void editInspectStatus(QmInspectInfo inspectInfo) {
        List<Object> list = new ArrayList<Object>();
        StringBuffer upsql = new StringBuffer(" UPDATE T_QM_INSPECT_INFO SET ");
        if (StrKit.isNotBlank(inspectInfo.getCreateUser())) {
            upsql.append(" CANCEL_TIME = ? , ");
            upsql.append(" CANCEL_USER = ?, ");
            list.add(inspectInfo.getCancelTime());
            list.add(inspectInfo.getCancelUser());
        }
        if (StrKit.isNotBlank(inspectInfo.getStatus())) {
            upsql.append(" STATUS = ?, ");
            list.add(inspectInfo.getStatus());
        }
        if (StrKit.isNotBlank(inspectInfo.getReviewResult())) {
            upsql.append(" REVIEW_RESULT = ?, ");
            list.add(inspectInfo.getReviewResult());
        }
        if (StrKit.isNotBlank(inspectInfo.getAuditUser())) {
            upsql.append(" AUDIT_USER = ?, ");
            upsql.append(" AUDIT_TIME = ?, ");
            list.add(inspectInfo.getAuditUser());
            list.add(inspectInfo.getAuditTime());
        }
        if (StrKit.isNotBlank(inspectInfo.getIsReview())) {
            upsql.append(" IS_REVIEW = ?, ");
            list.add(inspectInfo.getIsReview());
        }
//        if (StrKit.isNotBlank(inspectInfo.getMemo())) { 
            upsql.append(" MEMO = ?, ");
            list.add(inspectInfo.getMemo());
//        }
        if (StrKit.isNotBlank(inspectInfo.getTestResult())) {
            upsql.append(" TEST_RESULT = ?, ");
            list.add(inspectInfo.getTestResult());
        }
        if (StrKit.isNotBlank(inspectInfo.getHumidity())) {
            upsql.append(" HUMIDITY = ?, ");
            list.add(inspectInfo.getHumidity());
        }
        if (StrKit.isNotBlank(inspectInfo.getTemperature())) {
            upsql.append(" TEMPERATURE = ?, ");
            list.add(inspectInfo.getTemperature());
        }
        if (StrKit.isNotBlank(inspectInfo.getPressure())) {
            upsql.append(" PRESSURE = ?, ");
            list.add(inspectInfo.getPressure());
        }
        if (StrKit.isNotBlank(inspectInfo.getFilePath())) {
            upsql.append(" FILE_PATH = ?, ");
            list.add(inspectInfo.getFilePath());
        }
        // 2024/07/24 lj #39577 增加检验完成时间修改,检验人
        if (inspectInfo.getTestEndTime() != null) {
            upsql.append(" TEST_END_TIME = ?, ");
            list.add(inspectInfo.getTestEndTime());
        }
        if (StrKit.isNotBlank(inspectInfo.getTestUser())) {
            upsql.append(" TEST_USER = ?, ");
            list.add(inspectInfo.getTestUser());
        }

        upsql.append(" EDIT_TIME = ?, ");
        upsql.append(" EDIT_USER = ? ");
        list.add(inspectInfo.getEditTime());
        list.add(inspectInfo.getEditUser());

        upsql.append(" where DOC_NO= ?  AND DATA_AUTH=?  ");
        list.add(inspectInfo.getDocNo());
        list.add(inspectInfo.getDataAuth());

        ServiceFacade.getDaoSupport().executeSQL(upsql.toString(), list.toArray());
    }

    /**
     * @Description:关联单号是否为复检单
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @return:Map
     * @Author: CSJ
     * @ChangeLog: 2021-9-22 CSJ 创建方法
     */
    public static int getDocHandoverFlag(String docNo, String dataAuth) {

        String selSql = " SELECT 1\r\n" + "     FROM T_WMS_DOC_TYPE T1\r\n" + "     LEFT JOIN T_WMS_RECEIVE_DOC T2\r\n"
                + "       ON T1.TYPE_SN = T2.DOC_TYPE\r\n" + "      AND T1.DATA_AUTH = T2.DATA_AUTH\r\n"
                + "    WHERE T2.DOC_NO = ?\r\n" + "      AND T1.DATA_AUTH = ?\r\n" + "      AND T1.IS_HANDOVER = 'N' ";

        int count = ServiceFacade.getDaoSupport().queryForInt(selSql, new Object[]{docNo, dataAuth});

        return count;
    }

    /**
     * @Description: 修改库存表信息 -出库情况
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: csj
     * @ChangeLog: 2020-9-22 csj 创建方法
     */
    public static void editStockStatusByNo(String docNo, String dataAuth) {
        String sql = "UPDATE T_WMS_STOCK_INFO T\r\n" + "   SET STATUS = '2'\r\n" + " WHERE EXISTS (SELECT 1\r\n"
                + "          FROM T_QM_INSPECT_PARENT_INFO T2\r\n" + "         WHERE T.ITEM_SN = T2.ITEM_SN\r\n"
                + "           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + "           AND T2.DOC_ID = ?\r\n"
                + "           AND T2.HANDLE = '1'\r\n"
                + "		    AND (t2.TEST_RESULT is null or t2.TEST_RESULT<>'2'))\r\n" + "   AND T.DATA_AUTH = ?";

        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{docNo, dataAuth});
    }

    /**
     * @Description: 获取母本数据
     * @Param: docId 检验单id
     * @Param: dataAuth 组织机构
     * @Author: hys
     * @ChangeLog: 2022-7-15 wzy 创建方法 2021-5-14 WZY 修改方法
     */
    public static List<Map<String, Object>> selInsItemSnByNo(String docId, String dataAuth, String testResult) {
        Map<String, Object> map = MapKit.newHashMap();
        ;
        String selSql = " SELECT T.*, T2.ITEM_CODE_ID,T2.DOC_TYPE  FROM T_QM_INSPECT_PARENT_INFO T "
                + "  LEFT JOIN T_QM_INSPECT_INFO T2  ON T.DOC_ID = T2.ID AND T2.DATA_AUTH = T.DATA_AUTH  WHERE T.DOC_ID = :docId "
                + " AND T.DATA_AUTH =:dataAuth ";
        map.put("docId", docId);
        map.put("dataAuth", dataAuth);
        if (StrKit.isNotBlank(testResult)) {
            selSql += " AND T.TEST_RESULT = :testResult ";
            map.put("testResult", testResult);
        }
        List<Map<String, Object>> selList = ServiceFacade.getDaoSupport().queryForMapList(selSql, map);

        return selList;
    }

    /**
     * @Description: 修改下线表检验结果
     * @Param: itemSn 物料SN
     * @Param: dataAuth 组织机构
     * @Return:
     * @Author: zxm
     * @ChangeLog: 2022-4-21 zxm 创建方法 editOfflineTestStatus
     */
    public static void editProductOnlineTable(String itemSn, String ngQty, String dataAuth, String userId) {
        String sql = "";
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            sql = " UPDATE T_WIP_TRACKING\r\n" + "   SET REPAIR_STATUS = '1',\r\n" + "       ERROR_FLAG    = 1,\r\n"
                    + "       NG_QTY        = ?,\r\n" + "       EDIT_USER   = ?,\r\n" + "       EDIT_TIME   = NOW()\r\n"
                    + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ? ";
        } else {
            sql = " UPDATE T_WIP_TRACKING\r\n" + "   SET REPAIR_STATUS = '1',\r\n" + "       ERROR_FLAG    = '1',\r\n"
                    + "       NG_QTY        = ?,\r\n" + "       EDIT_USER   = ?,\r\n"
                    + "       EDIT_TIME   = SYSDATE\r\n" + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ? ";
        }
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ngQty, userId, itemSn, dataAuth});

    }

    /**
     * @Description:撤销修改库存信息表---库存复检品质检验单
     * @Param: dataAuth 组织机构
     * @Param: docNo 检验单号
     * @Return:
     * @Author: wzy
     * @ChangeLog: 2020- 11-2 WZY 创建方法 editStockForCancel 2020- 11-11 wzy
     * editStockForCancel 添加参数 status 修改库存状态
     */
    public static void editStockForCancel(String dataAuth, String docNo, String status) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            String sql = " SELECT A\r\n" + "	.ITEM_SN,\r\n" + "	A.IS_INSPECT,\r\n"
                    + "	DECODE( A.QC_STATUS, NULL, '', A.QC_STATUS ) QC_STATUS \r\n" + "FROM\r\n"
                    + "	T_QM_RECHECK_DETAIL A \r\n" + "WHERE\r\n"
                    + "	A.DOC_ID = ( SELECT ID FROM T_QM_RECHECK_DOC WHERE TEST_DOC = ? AND DATA_AUTH = ? ) ";
            List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{docNo, dataAuth});
            if (list != null && list.size() > 0) {
                sql = "UPDATE T_WMS_STOCK_INFO\r\n" + "     SET QC_STATUS    = ?,\r\n"
                        + "         INSPECT_TIME = NULL,\r\n" + "         STATUS       = ?,\r\n"
                        + "         IS_INSPECT   = ?\r\n" + "   WHERE ITEM_SN = ?\r\n" + "     AND DATA_AUTH = ?";
                for (Map<String, Object> map : list) {
                    ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{map.get("QC_STATUS"), status,
                            map.get("IS_INSPECT"), map.get("ITEM_SN"), dataAuth});
                }
            }
        } else {
            String updSql = " MERGE INTO T_WMS_STOCK_INFO T  " + " USING (SELECT A.ITEM_SN,A.IS_INSPECT, "
                    + " DECODE(A.QC_STATUS,NULL,'',A.QC_STATUS) QC_STATUS "
                    + " FROM T_QM_RECHECK_DETAIL A WHERE A.DOC_ID =( "
                    + " SELECT ID FROM T_QM_RECHECK_DOC WHERE TEST_DOC=? AND DATA_AUTH=? " + " )) C  "
                    + " ON (T.ITEM_SN = C.ITEM_SN)  WHEN MATCHED THEN  UPDATE SET "
                    + "  T.QC_STATUS = C.QC_STATUS ,T.INSPECT_TIME='', T.STATUS=?, T.IS_INSPECT=C.IS_INSPECT "
                    + "  WHERE T.ITEM_SN = C.ITEM_SN AND T.DATA_AUTH = ? ";
            ServiceFacade.getDaoSupport().executeSQL(updSql, new Object[]{docNo, dataAuth, status, dataAuth});
        }
    }

    /**
     * @param dataAuthNow 组织机构
     * @param docNo       检验单号
     * @param status      库存状态
     * @MethodName: editStockForRevoke
     * @Description:撤销修改库存信息表---库存复检品质检验单
     * @author panshaoping
     * @date 2023-09-26 15:17:40
     */
    public static void editStockForRevoke(String dataAuthNow, String docNo, String status) {
        // TODO Auto-generated method stub
        try {
            DaoSupport db = ServiceFacade.getDaoSupport();
            RecheckDoc recheckDoc = db.queryForBean(WrapperBuilder.create(RecheckDoc.class)
                    .eq(RecheckDoc::getTestDoc, docNo).eq(RecheckDoc::getDataAuth, dataAuthNow));
            if (ObjectKit.isEmpty(recheckDoc)) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("数据异常，库存复检单为空", "default_module"));
            }
            List<RecheckDetail> recheckDetaillList = db.queryForBeanList(WrapperBuilder.create(RecheckDetail.class).eq(RecheckDetail::getDocId, recheckDoc.getId()));
            if (recheckDetaillList.size() == 0) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("数据异常，库存复检单明细为空", "default_module"));
            }
            for (int i = 0; i < recheckDetaillList.size(); i++) {
                Object[] parameter = new Object[]{};
                RecheckDetail recheckDetail = recheckDetaillList.get(i);
                String sql = " update T_WMS_STOCK_INFO set STATUS = ? ,INSPECT_TIME = null ";
                parameter = addElement(parameter, status);
                if (StrKit.isNotEmpty(recheckDetail.getQcStatus())) {
                    sql += ", QC_STATUS= ?";
                    parameter = addElement(parameter, recheckDetail.getQcStatus());
                }
                if (StrKit.isNotEmpty(recheckDetail.getIsInspect())) {
                    sql += ", IS_INSPECT= ? ";
                    parameter = addElement(parameter, recheckDetail.getIsInspect());
                }
                sql += " where ITEM_SN = ? and DATA_AUTH = ?";
                parameter = addElement(parameter, recheckDetail.getItemSn());
                parameter = addElement(parameter, dataAuthNow);
                db.executeSQL(sql, parameter);
            }

        } catch (Exception e) {
            // TODO: handle exception
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
        }
    }

    /**
     * @param array
     * @param element
     * @return
     * @MethodName: addElement
     * @Description:添加元素到数组中
     * @author panshaoping
     * @date 2023-09-26 16:26:43
     */
    private static Object[] addElement(Object[] array, Object element) {
        Object[] newArray = new Object[array.length + 1];
        System.arraycopy(array, 0, newArray, 0, array.length);
        newArray[array.length] = element;
        return newArray;
    }

    public static void automaticAudit(String docNo, String dataAuth, String userId, String deptId, boolean isReject) {
        String whCode;
        QmInspectInfo map = InspectionDao.selInsInfoByCode(docNo, dataAuth);
//		String testStep = map.getTestStep();
//		String testResult = map.getTestResult();
//		String reviewResult = map.getReviewResult();
        String connectDoc = map.getConnectDoc();
        String itemCode = map.getItemCodeId();
        Map<String, Object> whMap = InspectionDao.selWhCodeBySn(connectDoc, itemCode, dataAuth);

        if (null != whMap && whMap.size() > 0) {
            whCode = StrKit.toString(whMap.get("WH_CODE"));
        } else {
            whCode = "";
        }

        GetSnService gss = new GetSnService();
        List<Map<String, Object>> selList = new ArrayList<Map<String, Object>>();
        if (isReject) {
            selList = InspectionDao.selInsItemSnByNo(docNo, dataAuth, "", "", "");
        } else {
            selList = InspectionDao.selInsItemSnByNo(docNo, dataAuth, "", "0", "2");
        }
        // 若是复检单 不生成采购退料单 2020- 10-30 zqh
        int count = InspectionDao.getRecheckByDocNo(connectDoc, dataAuth);
        if (count > 0) {
            for (int i = 0; i < selList.size(); i++) {
                delStockInfoBySn(selList.get(i).get("ITEM_SN").toString(), dataAuth);
            }
        } else {

            String docNo1 = gss.getSnForDocNum("DJ13", "", userId, dataAuth);
            if (docNo1.indexOf("NG") != -1) {
                // CommMethod.setFormTokenToSession(request);
            }
            editStockInfoByNo(docNo, dataAuth);
            WmsOutstockDoc doc = new WmsOutstockDoc();
            doc.setId(IdKit.fastSimpleUUID());
            doc.setDataAuth(dataAuth);
            doc.setDocSource("2");
            doc.setDocNo(docNo1);
            doc.setDocType("DJ13");
            doc.setCreateUser(userId);
            doc.setCreateTime(DateKit.currentTime());
            doc.setDocStatus("3");
            doc.setCloseEmp(userId);
            doc.setIsUploadErp("N");
            doc.setIsRelease("N");
            doc.setIsUrgent("N");
            doc.setOutstockDate(DateKit.currentTime());
            doc.setCloseTime(DateKit.currentTime());
            BussOutStock.saveOtherOutStock(doc);
            WmsOutstockItem item = new WmsOutstockItem();
            String itemId = IdKit.fastSimpleUUID();
            item.setId(itemId);
            item.setDocNo(docNo1);
            item.setDataAuth(dataAuth);
            item.setItemCode(itemCode);
            item.setItemCodeId(itemCode);
            BigDecimal lossqty = new BigDecimal(0);
            // 详情表 计划数和出库数减去损耗数 2020-10-23 zqh
            for (int i = 0; i < selList.size(); i++) {
                if (null != selList.get(i).get("LOSS_QTY")) {
                    lossqty = lossqty.add(new BigDecimal(selList.get(i).get("LOSS_QTY").toString()));
                }
            }

            item.setPlanQty(NumberKit.sub(map.getSendQty(), lossqty));
            item.setOutQty(NumberKit.sub(map.getSendQty(), lossqty));
            item.setWhId(whCode);
            item.setItemSeq(NumberKit.toBigDecimal(1));
            item.setStatus("3");
            item.setCreateUser(userId);
            item.setCreateTime(DateKit.currentTime());
            // 品质关联单号=采购入库单 此时退料单的关联单为入库单的关联单 2020-10-30 zqh
            List<Map<String, Object>> list = getReceiveDocInfo(connectDoc, itemCode, dataAuth);
            if (list.size() > 0) {
                item.setConnectDoc(list.get(0).get("CONNECT_DOC") + "");
            }
            BussOutStock.saveOtherOutStockItem(item);
            for (int i = 0; i < selList.size(); i++) {
                insertSnLog(docNo, dataAuth, selList.get(i).get("ITEM_SN").toString(),
                        selList.get(i).get("ITEM_QTY").toString(), itemCode, "品质单批退", "DJ13", userId);
                WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                outstockDetail.setDataAuth(dataAuth);
                outstockDetail.setDocNo(docNo1);
                outstockDetail.setId(IdKit.fastSimpleUUID());
                outstockDetail.setItemId(itemId);
                outstockDetail.setItemSn(selList.get(i).get("ITEM_SN").toString());
                outstockDetail.setWhId(whCode);
                outstockDetail.setItemCode(itemCode);
                outstockDetail.setItemCodeId(itemCode);
                outstockDetail.setItemLot("1");
                double newnum = 0;
                if (StrKit.isNotBlank(selList.get(i).get("LOSS_QTY"))) {
                    newnum = Double.valueOf(selList.get(i).get("ITEM_QTY").toString())
                            - Double.valueOf(selList.get(i).get("LOSS_QTY").toString());// 减去损耗数
                } else {
                    newnum = Double.valueOf(selList.get(i).get("ITEM_QTY").toString());
                }

                outstockDetail.setItemQty(NumberKit.toBigDecimal(newnum));
                BussOutStock.saveDetailItem(outstockDetail);

                addStockInfoHistory("品质单批退", selList.get(i).get("ITEM_SN").toString(), dataAuth, userId, deptId);
                delStockInfoBySn(selList.get(i).get("ITEM_SN").toString(), dataAuth);// 移除库存表信息

            }
        }
    }

    /**
     * @Description: 若将物料库存信息复制到库存日志表
     * @Param: remark 说明
     * @Param: item 物料sn
     * @Param: auth 组织机构
     * @Return:
     * @Author: wzy
     * @ChangeLog: 2020-3-15 wzy 创建方法
     */
    public static void addStockInfoHistory(String remark, String itemSn, String auth, String userId, String deptId) {
        String insSql = "INSERT INTO T_WMS_STOCK_INFO_HISTORY(" + "ITEM_SN,ITEM_QTY,ITEM_CODE,ITEM_CODE_ID,SUPPLIER_ID,"
                + "CUST_ID,ITEM_LOT,INVALID_DATE,MANUFACTURER,WH_ID,DISTRICT_ID,"
                + "STORAGE_ID,STATUS,QC_STATUS,LIGHT_DOC,IS_INSPECT,IS_FREEZE,"
                + "IS_RETURN,IS_SCRAP,PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,"
                + "PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,REMARK,ID,DEPT_ID,CREATE_USER,"
                + "CREATE_TIME,DATA_AUTH) " + "SELECT ITEM_SN,ITEM_QTY,ITEM_CODE,ITEM_CODE_ID,SUPPLIER_ID,"
                + "CUST_ID,ITEM_LOT,INVALID_DATE,MANUFACTURER,WH_ID,DISTRICT_ID,"
                + "STORAGE_ID,STATUS,QC_STATUS, LIGHT_DOC, IS_INSPECT,IS_FREEZE, "
                + " IS_RETURN, IS_SCRAP,PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,"
                + "PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,?," + " func_getuuid(),?,?,SYSDATE,? "
                + " FROM T_WMS_STOCK_INFO " + " WHERE ITEM_SN =? AND DATA_AUTH=? ";
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            insSql = "INSERT INTO T_WMS_STOCK_INFO_HISTORY(" + "ITEM_SN,ITEM_QTY,ITEM_CODE,ITEM_CODE_ID,SUPPLIER_ID,"
                    + "CUST_ID,ITEM_LOT,INVALID_DATE,MANUFACTURER,WH_ID,DISTRICT_ID,"
                    + "STORAGE_ID,STATUS,QC_STATUS,LIGHT_DOC,IS_INSPECT,IS_FREEZE,"
                    + "IS_RETURN,IS_SCRAP,PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,"
                    + "PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,REMARK,ID,DEPT_ID,CREATE_USER,"
                    + "CREATE_TIME,DATA_AUTH) " + "SELECT ITEM_SN,ITEM_QTY,ITEM_CODE,ITEM_CODE_ID,SUPPLIER_ID,"
                    + "CUST_ID,ITEM_LOT,INVALID_DATE,MANUFACTURER,WH_ID,DISTRICT_ID,"
                    + "STORAGE_ID,STATUS,QC_STATUS, LIGHT_DOC, IS_INSPECT,IS_FREEZE, "
                    + " IS_RETURN, IS_SCRAP,PRODUCT_DATE,INSPECT_TIME,INSTOCK_TIME,INSTOCK_EMP,"
                    + "PACK_FIRST,PACK_SECOND,PACK_THIRD,PACK_FORTH,MEMO,?," + " func_getuuid(),?,?,NOW(),? "
                    + " FROM T_WMS_STOCK_INFO " + " WHERE ITEM_SN =? AND DATA_AUTH=? ";
        }
        if (auth != null) {
            ServiceFacade.getDaoSupport().executeSQL(insSql,
                    new Object[]{remark, deptId, userId, auth, itemSn, auth});
        }
    }

    /**
     * @param docNum 入库单号 ,itemCode 物料料号
     * @return List<Map < String, Object>>
     * @Description: 根据入库单号获取关联单号
     * @Author: zqh
     * @ChangeLog: 2020-4-10 zqh 创建方法
     */
    public static List<Map<String, Object>> getReceiveDocInfo(String docNum, String itemCode, String dataAuth) {

		String sql = " SELECT  T.DOC_NO,T.CONNECT_DOC,t.item_code  FROM T_WMS_RECEIVE_ITEM T "
				+ " LEFT JOIN T_WMS_RECEIVE_DOC T2 ON T2.ID = T.RECEIVE_DOC_ID "
				+ " WHERE 1=1 AND T2.DOC_NO = ? AND T.ITEM_CODE_ID =? AND T.DATA_AUTH =? ";
        List<Map<String, Object>> map = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNum, itemCode, dataAuth});
        return map;
    }

    /**
     * @Description: 移除库存物料信息
     * @Param: itemSn 物料sn
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static void delStockInfoBySn(String itemSn, String dataAuth) {

        String selSql = " DELETE FROM  T_WMS_STOCK_INFO A " + "  WHERE A.ITEM_SN = ? " + "  AND A.DATA_AUTH = ? ";

        ServiceFacade.getDaoSupport().executeSQL(selSql, new Object[]{itemSn, dataAuth});
        selSql = " DELETE FROM  T_WMS_STOCK_INFO_HISTORY A " + "  WHERE A.ITEM_SN = ? " + "  AND A.DATA_AUTH = ? ";
        ServiceFacade.getDaoSupport().executeSQL(selSql, new Object[]{itemSn, dataAuth});
    }

    /**
     * @Description: 获取母本数据
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法 2021-5-14 WZY 修改方法
     */
    public static List<Map<String, Object>> selInsItemSnByNo(String docId, String dataAuth, String notHandle,
                                                             String eqHandle, String testResult) {
        Map<String, Object> map = MapKit.newHashMap();
        ;
        String selSql = " SELECT T.*, T2.ITEM_CODE_ID AS ITEM_CODE ,T2.DOC_TYPE " + " FROM T_QM_INSPECT_PARENT_INFO T "
                + "  LEFT JOIN T_QM_INSPECT_INFO T2 " + "  ON T.DOC_ID = T2.ID " + " WHERE T.DOC_ID = :docId "
                + " AND T.DATA_AUTH =:dataAuth " + " AND T2.DATA_AUTH =:dataAuth ";
        map.put("docId", docId);
        map.put("dataAuth", dataAuth);
        if (StrKit.isNotBlank(notHandle)) {
            selSql += " AND COALESCE(T.HANDLE,'0') <>:notHandle ";
            map.put("notHandle", notHandle);
        }
        if (StrKit.isNotBlank(eqHandle)) {
            selSql += " AND COALESCE(T.HANDLE,'0')  = :eqHandle ";
            map.put("eqHandle", eqHandle);
        }
        if (StrKit.isNotBlank(testResult)) {
            selSql += " AND T.TEST_RESULT = :testResult ";
            map.put("testResult", testResult);
        }
        List<Map<String, Object>> selList = ServiceFacade.getDaoSupport().queryForMapList(selSql, map);

        return selList;
    }

    /**
     * @param itemQty  物料数量
     * @param docNo    品质单号
     * @param itemCode 物料
     * @param dataAuth 组织机构
     * @return
     * @Description: 修改采购明细
     * @Author: wzy
     * @ChangeLog: 2020-9-8 wzy 创建方法 editPodetail 2022-10-25 yy 增加扣减采购入库单收料数量
     * BUG:26969
     */
    public static void editPoAndReceive(String itemQty, String docNo, String itemCode, String dataAuth, String docId) {
        String editReceiveSql = "SELECT T1.ITEM_ID, T1.ITEM_QTY\r\n" + "  FROM T_WMS_RECEIVE_DETAIL T1\r\n"
                + " WHERE (T1.ITEM_ID, T1.ITEM_SN) IN\r\n" + "       (SELECT TA3.ID AS DOC_NO, TA1.ITEM_SN\r\n"
                + "          FROM T_QM_INSPECT_PARENT_INFO TA1\r\n" + "          LEFT JOIN T_QM_INSPECT_INFO TA2\r\n"
                + "            ON TA2.ID = TA1.DOC_ID\r\n" + "           AND TA1.DATA_AUTH = TA2.DATA_AUTH\r\n"
                + "          LEFT JOIN T_WMS_RECEIVE_ITEM TA3\r\n" + "            ON TA3.DOC_NO = TA2.CONNECT_DOC\r\n"
                + "           AND TA2.ITEM_CODE_ID = TA3.ITEM_CODE_ID\r\n"
                + "           AND TA3.DATA_AUTH = TA2.DATA_AUTH\r\n" + "         WHERE TA1.DOC_ID = ?\r\n"
                + "           AND TA1.HANDLE = '2')";
        List<Map<String, Object>> resList = ServiceFacade.getDaoSupport().queryForMapList(editReceiveSql,
                new Object[]{docId});
        if (resList != null && resList.size() > 0) {
            for (int i = 0; i < resList.size(); i++) {
                String itemId = StrKit.toString(resList.get(i).get("ITEM_ID"));
                String itemSnQty = StrKit.toString(resList.get(i).get("ITEM_QTY"));
                String updateSql = "UPDATE T_WMS_RECEIVE_ITEM T\r\n"
                        + "SET RECEIVE_QTY = RECEIVE_QTY - ?,PLAN_QTY = CASE WHEN PLAN_QTY - ? < 0 THEN 0 ELSE PLAN_QTY - ? END \r\n"
                        + "WHERE T.ID = ? ";
                ServiceFacade.getDaoSupport().executeSQL(updateSql,
                        new Object[]{new BigDecimal(itemSnQty), new BigDecimal(itemSnQty), new BigDecimal(itemSnQty),
                                itemId});
            }
        }
        editReceiveSql = "DELETE FROM T_WMS_RECEIVE_DETAIL T \r\n"
                + "                    WHERE (T.ITEM_ID, T.ITEM_SN) IN \r\n"
                + "                          (SELECT TA3.ID AS DOC_NO,TA1.ITEM_SN \r\n"
                + "                             FROM T_QM_INSPECT_PARENT_INFO TA1 \r\n"
                + "                             LEFT JOIN T_QM_INSPECT_INFO TA2 \r\n"
                + "                             ON TA2.ID = TA1.DOC_ID \r\n"
                + "                             AND TA1.DATA_AUTH = TA2.DATA_AUTH \r\n"
                + "                             LEFT JOIN T_WMS_RECEIVE_ITEM TA3\r\n"
                + "                             ON TA3.DOC_NO = TA2.CONNECT_DOC\r\n"
                + "                             AND TA2.ITEM_CODE_ID = TA3.ITEM_CODE_ID \r\n"
                + "                             AND TA3.DATA_AUTH = TA2.DATA_AUTH\r\n"
                + "                            WHERE TA1.DOC_ID = ?\r\n"
                + "                              AND TA1.HANDLE = '2' \r\n"
                + "                              AND TA1.DATA_AUTH = ?) \r\n"
                + "                    AND T.DATA_AUTH = ?";
        ServiceFacade.getDaoSupport().executeSQL(editReceiveSql, new Object[]{docId, dataAuth, dataAuth});

        editReceiveSql = "   UPDATE T_WMS_PO_INFO T\r\n";
        if (ServiceFacade.getDaoSupport().getDbType().getName().equals("pg")) {
            editReceiveSql += "      SET STATUS = '2'\r\n";
        } else {
            editReceiveSql += "      SET T.STATUS = '2'\r\n";
        }
        editReceiveSql += "    WHERE T.ID IN (SELECT TA2.PO_ID\r\n"
                + "                     FROM T_WMS_PO_DETAIL TA2\r\n" + "                    WHERE TA2.ID IN\r\n"
                + "                          (SELECT TA1.PO_DETAIL_ID\r\n"
                + "                             FROM T_WMS_RECEIVE_ITEM TA1\r\n"
                + "                            WHERE TA1.ID IN\r\n"
                + "                                  (SELECT TA3.ID\r\n"
                + "                                     FROM T_QM_INSPECT_PARENT_INFO TA1\r\n"
                + "                                     LEFT JOIN T_QM_INSPECT_INFO TA2\r\n"
                + "                                       ON TA2.ID = TA1.DOC_ID\r\n"
                + "                                      AND TA1.DATA_AUTH = TA2.DATA_AUTH\r\n"
                + "                                     LEFT JOIN T_WMS_RECEIVE_ITEM TA3\r\n"
                + "                                       ON TA3.DOC_NO = TA2.CONNECT_DOC\r\n"
                + "                                      AND TA2.ITEM_CODE_ID = TA3.ITEM_CODE_ID\r\n"
                + "                                      AND TA3.DATA_AUTH = TA2.DATA_AUTH\r\n"
                + "                                    WHERE TA1.DOC_ID = ?\r\n"
                + "                                      AND TA1.HANDLE = '2'\r\n"
                + "                                      AND TA1.DATA_AUTH = ?)))";
        ServiceFacade.getDaoSupport().executeSQL(editReceiveSql, new Object[]{docId, dataAuth});

    }

    /**
     * @Description: 生成其他出库单(批退拒收有损耗时)
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: userId 用户id
     * @Param: modelAction modelAction
     * @Param: request HttpServletRequest
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     * @ChangeLog: 2020-10-20 zqh 修改插入日志传参
     */
    public static String automaticAuditOther(String docNo, String dataAuth, String userId, HttpServletRequest request) {
        List<Map<String, Object>> vrList = CommonMethod.getParameterInfo("QM007", dataAuth);

        String connectDoc;
        String testStep;
        String testResult;
        String whCode;
        String itemCode;
        String reviewResult;
        QmInspectInfo map = InspectionDao.selInsInfoByCode(docNo, dataAuth);
        testStep = map.getTestStep();
        testResult = map.getTestResult();
        reviewResult = map.getReviewResult();
        connectDoc = map.getConnectDoc();
        itemCode = map.getItemCodeId();

        Map<String, Object> whMap = InspectionDao.selWhCodeBySn(connectDoc, map.getItemCodeId(), dataAuth);
        if (null != whMap && whMap.size() > 0) {
            whCode = StrKit.toString(whMap.get("WH_CODE"));
        } else {
            whCode = "";
        }
        List<Map<String, Object>> selList = InspectionDao.selInsParentByNo(docNo, dataAuth);
        if (null != selList && selList.size() > 0) {

            GetSnService gss = new GetSnService();
            String docNo1 = gss.getSnForDocNum("DJ14", "", userId, dataAuth);
            if (docNo1.indexOf("NG") != -1) {
//				CommMethod.setFormTokenToSession(request);
//				return CommMethod.getText(docNo1);
                return docNo1;
            }
            WmsOutstockDoc doc = new WmsOutstockDoc();
            doc.setId(IdKit.fastSimpleUUID());
            doc.setDataAuth(dataAuth);
            doc.setDocSource("2");
            doc.setDocNo(docNo1);
            doc.setDocType("DJ14");
            doc.setCreateUser(userId);
            doc.setCreateTime(DateKit.currentTime());
            doc.setDocStatus("3");
            doc.setCloseEmp(userId);
            doc.setIsUploadErp("N");
            doc.setIsRelease("N");
            doc.setIsUrgent("N");
            doc.setCloseTime(DateKit.currentTime());
            doc.setOutstockDate(DateKit.currentTime());
            BussOutStock.saveOtherOutStock(doc);
            WmsOutstockItem item = new WmsOutstockItem();
            String itemId = IdKit.fastSimpleUUID();
            item.setId(itemId);
            item.setDocNo(docNo1);
            item.setStatus("3");
            item.setDataAuth(dataAuth);
            item.setItemSeq(new BigDecimal(1));
            item.setItemCode(itemCode);
            item.setItemCodeId(itemCode);
            List<Map<String, Object>> sumLossList = InspectionDao.selSumLossQty(docNo, dataAuth);
            item.setPlanQty(sumLossList.get(0).get("LOSS_QTY") == null ? null
                    : NumberKit.toBigDecimal(sumLossList.get(0).get("LOSS_QTY").toString()));
            item.setOutQty(sumLossList.get(0).get("LOSS_QTY") == null ? null
                    : NumberKit.toBigDecimal(sumLossList.get(0).get("LOSS_QTY").toString()));
            item.setConnectDoc(connectDoc);
            item.setWhId(whCode);
            item.setCreateUser(userId);
            item.setCreateTime(DateKit.currentTime());
            BussOutStock.saveOtherOutStockItem(item);

            for (int i = 0; i < selList.size(); i++) {
                if (vrList.get(0).get("VR_VALUE").toString().equals("0")) {
                    InspectionDao.editStockInfoBySn(selList.get(i).get("LOSS_QTY").toString(),
                            selList.get(i).get("ITEM_SN").toString(), dataAuth);
                }
                insertSnLog(docNo, dataAuth, selList.get(i).get("ITEM_SN").toString(),
                        selList.get(i).get("LOSS_QTY").toString(), itemCode, "检验审核", "DJ14", userId);
                WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                outstockDetail.setDataAuth(dataAuth);
                outstockDetail.setDocNo(docNo1);
                outstockDetail.setId(IdKit.fastSimpleUUID());
                outstockDetail.setItemId(itemId);
                outstockDetail.setItemSn(selList.get(i).get("ITEM_SN").toString());
                outstockDetail.setWhId(whCode);
                outstockDetail.setItemCode(itemCode);
                outstockDetail.setItemCodeId(itemCode);
                outstockDetail.setItemLot(StrKit.toString(selList.get(i).get("ITEM_LOT")));
                outstockDetail.setItemQty(NumberKit.toBigDecimal(selList.get(i).get("LOSS_QTY").toString()));
                BussOutStock.saveDetailItem(outstockDetail);

            }
        }
        return "OK";
    }

    /**
     * @Description: 移除物料信息
     * @Param: itemSn 物料sn
     * @Param: dataAuth 组织机构
     * @Author: zqh
     * @ChangeLog: 2020-11-13 zqh 创建方法
     */
    public static void delItemSnBySn(String itemSn, String dataAuth) {

        String selSql = " DELETE FROM  T_CO_ITEM_SN_INFO A " + "  WHERE A.ITEM_SN = ? " + "  AND A.DATA_AUTH = ? ";

        ServiceFacade.getDaoSupport().executeSQL(selSql, new Object[]{itemSn, dataAuth});
    }

    public static List<Map<String, Object>> selInsItemSnByNo(String docId, String dataAuth) {
        List<Map<String, Object>> selList = selInsItemSnByNo(docId, dataAuth, null, null, null);
        return selList;
    }

    /**
     * @Description: 重新生成品质检验单
     * @Param: testStep 阶别
     * @Param: sendDept 送检部门
     * @Param: itemCode 料号
     * @Param: itemSn 物料SN
     * @Param: itemQty 物料数量
     * @Param: sourceDoc 来源单号
     * @Param: mEmp 员工号
     * @Param: dataAuth 组织机构
     * @Param: areaSn 区域
     * @Param: docType 单据类型
     * @Param: mLang 语种代码
     * @Author: wzy
     * @ChangeLog: 2020-10-14 wzy 创建方法 addNewDocNo
     */
    public static List<Object> addNewDocNo(String testStep, String sendDept, String itemCode, String itemCoedId,
                                           String itemSn, String itemQty, String sourceDoc, String mEmp, String dataAuth, String deptId, String areaSn,
                                           String docType, String mLang) {
        String trackingSql = "SELECT T2.ID\r\n" +
                "  FROM T_WIP_TRACKING T1\r\n" +
                "  LEFT JOIN T_CO_GROUP T2\r\n" +
                "    ON T1.GROUP_CODE = T2.GROUP_CODE\r\n" +
                "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                " WHERE T1.PRO_SN = ?\r\n" +
                "   AND T1.DATA_AUTH = ?";
        List<Map<String, Object>> trackCountList = ServiceFacade.getDaoSupport().queryForMapList(trackingSql, new Object[]{itemSn, dataAuth});
        String groupId = "";
        if (null != trackCountList && trackCountList.size() > 0) {
            Map<String, Object> trackMap = ServiceFacade.getDaoSupport().queryForMap(trackingSql, new Object[]{itemSn, dataAuth});
            groupId = String.valueOf(trackMap.get("ID"));
        }
        // 检验审核修改仓库库存物料状态
        String dataSource = "P_QM_SAVE_BATCH";
        int[] outMap = new int[]{Types.VARCHAR, Types.VARCHAR};
        Object[] paramArray = new Object[]{};
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            paramArray = new Object[]{testStep, sendDept, itemCode, itemCoedId, itemSn, itemQty, sourceDoc, mEmp,
                    dataAuth, areaSn, docType, groupId, mLang};
        } else {
            paramArray = new Object[]{testStep, sendDept, itemCode, itemCoedId, itemSn, itemQty, sourceDoc, mEmp,
                    dataAuth, areaSn, docType, groupId, mLang};
        }
        Object[] executeProcedure = null;
        executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray, outMap);

        return ListKit.toList(executeProcedure);
    }

    /**
     * @Description:二次送检-修改库存复检的关联品质单号
     * @Return:
     * @Author: zqh
     * @ChangeLog: 2020- 11-12 zqh 创建方法 updaterecheckIqc
     */
    public static void updaterecheckIqc(String userId, String testDoc, String auth, String docNo) {
        String updSql = "";
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            updSql = " UPDATE T_QM_RECHECK_DOC " + " SET EDIT_USER = ?,EDIT_TIME =now(),TEST_DOC= ? "
                    + " WHERE DATA_AUTH=?  AND DOC_NO =?";
        } else {
            updSql = " UPDATE T_QM_RECHECK_DOC " + " SET EDIT_USER = ?,EDIT_TIME =SYSDATE,TEST_DOC= ? "
                    + " WHERE DATA_AUTH=?  AND DOC_NO =?";
        }

        ServiceFacade.getDaoSupport().executeSQL(updSql, new Object[]{userId, testDoc, auth, docNo});
    }

    /**
     * @Description:二次送检-修改库存信息表
     * @Param: userId 用户id
     * @Param: qcStatus 品质状态
     * @Param: isInspect 是否检验
     * @Param: auth 组织机构
     * @Param: docNo 检验单号
     * @Return:
     * @Author: wzy
     * @ChangeLog: 2020- 10-21 wzy 创建方法 updateStockForSecond
     */
    public static void updateStockForSecond(String userId, String qcStatus, String isInspect, String auth,
                                            String docNo) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String updSql = "";
        if (dbtype.equals("pg")) {
            updSql = " UPDATE T_WMS_STOCK_INFO  SET EDIT_USER = ?,EDIT_TIME = NOW() ,QC_STATUS=?,IS_INSPECT=?"
                    + " WHERE DATA_AUTH=?  AND ITEM_SN IN ( " + " SELECT ITEM_SN " + " FROM T_QM_INSPECT_PARENT_INFO T "
                    + " WHERE T.DOC_ID = ? AND DATA_AUTH=? " + " ) ";
        } else {
            updSql = " UPDATE T_WMS_STOCK_INFO  SET EDIT_USER = ?,EDIT_TIME =SYSDATE,QC_STATUS=?,IS_INSPECT=?"
                    + " WHERE DATA_AUTH=?   AND ITEM_SN IN ( " + " SELECT ITEM_SN "
                    + " FROM T_QM_INSPECT_PARENT_INFO T " + " WHERE T.DOC_ID = ? AND DATA_AUTH=? " + " ) ";
        }
        ServiceFacade.getDaoSupport().executeSQL(updSql,
                new Object[]{userId, qcStatus, isInspect, auth, docNo, auth});
    }

    /**
     * @Description: 获取流水号
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: newDocNo 新单号
     * @Author: wzy
     * @ChangeLog: 2020-8-31 wzy 创建方法
     */
    public static int selInsSumDocNo(String docNo, String dataAuth) {

        String insSql = " SELECT COUNT(1) " + " FROM T_QM_INSPECT_INFO "
                + " WHERE DOC_NO like '%' || ? || '%' AND DATA_AUTH=? ";

        int count = ServiceFacade.getDaoSupport().queryForInt(insSql, new Object[]{docNo, dataAuth});

        return count;
    }

    /**
     * @Description: 新增品质检验单
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: newDocNo 新单号
     * @Author: wzy
     * @ChangeLog: 2020-8-31 wzy 创建方法
     */
    public static void insertInsPect(String docId, String dataAuth, String newDocNo, String userId) {
        String insSql = "";
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            insSql = "INSERT INTO T_QM_INSPECT_INFO("
                    + " id,data_auth,CREATE_TIME,CREATE_USER,CUST_ID,DOC_NO,DOC_SOURCE,"
                    + " DOC_TYPE,HUMIDITY,ITEM_CODE_ID,PLAN_ID,PLAN_QTY,PRESSURE,SAMPLE_TYPE,"
                    + " SEND_DEPT,STATUS,SUPPLIER_ID,TEMPERATURE,TEST_STEP,INSEPCT_GRADE,"
                    + " SEND_QTY,IS_URGENT,SEND_END_TIME,SEND_USER," + " TYPE_SETTING_ID,CONFIG_ID,CONNECT_DOC,SCHEME_ID) "
                    + "SELECT F_C_GETNEWID(),data_auth,now(),?,CUST_ID,?,'1', "
                    + " '2',HUMIDITY,ITEM_CODE_ID,PLAN_ID,PLAN_QTY,PRESSURE,SAMPLE_TYPE, "
                    + " SEND_DEPT,'2',SUPPLIER_ID,TEMPERATURE,TEST_STEP,INSEPCT_GRADE,"
                    + " SEND_QTY,IS_URGENT,now(),?,TYPE_SETTING_ID,CONFIG_ID,CONNECT_DOC,SCHEME_ID" + " FROM T_QM_INSPECT_INFO "
                    + " WHERE ID=? ";
        } else {
            insSql = "INSERT INTO T_QM_INSPECT_INFO("
                    + " id,data_auth,CREATE_TIME,CREATE_USER,CUST_ID,DOC_NO,DOC_SOURCE,"
                    + " DOC_TYPE,HUMIDITY,ITEM_CODE_ID,PLAN_ID,PLAN_QTY,PRESSURE,SAMPLE_TYPE,"
                    + " SEND_DEPT,STATUS,SUPPLIER_ID,TEMPERATURE,TEST_STEP,INSEPCT_GRADE,"
                    + " SEND_QTY,IS_URGENT,SEND_END_TIME,SEND_USER," + " TYPE_SETTING_ID,CONFIG_ID,CONNECT_DOC,SCHEME_ID) "
                    + "SELECT F_C_GETNEWID(),data_auth,sysdate,?,CUST_ID,?,'1', "
                    + " '2',HUMIDITY,ITEM_CODE_ID,PLAN_ID,PLAN_QTY,PRESSURE,SAMPLE_TYPE, "
                    + " SEND_DEPT,'2',SUPPLIER_ID,TEMPERATURE,TEST_STEP,INSEPCT_GRADE,"
                    + " SEND_QTY,IS_URGENT,sysdate,?,TYPE_SETTING_ID,CONFIG_ID,CONNECT_DOC,SCHEME_ID" + " FROM T_QM_INSPECT_INFO "
                    + " WHERE ID=?  ";
        }
        ServiceFacade.getDaoSupport().executeSQL(insSql, new Object[]{userId, newDocNo, userId, docId});
    }

    /**
     * @Description: 新增品质检验单-检验项目中间表
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: newDocNo 新单号
     * @Author: wzy
     * @ChangeLog: 2020-8-31 wzy 创建方法
     */
    public static void insertMidItem(String docNo, String dataAuth, String newDocNo, String userId) {
        String insSql = "";
        String sql = "SELECT ID FROM T_QM_INSPECT_INFO T WHERE T.DOC_NO = ?";
        Map<String, Object> newMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{newDocNo});
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            insSql = "INSERT INTO T_QM_INSPECT_MID_ITEM_INFO("
                    + " id,data_auth,CREATE_TIME,CREATE_USER,DOC_ID,MAX_VALUE,MIN_VALUE, "
                    + " TEST_CONTENT,TEST_DEVICE,TEST_ITEM_NAME,TEST_ITEM_SN,TEST_ITEM_TYPE,"
                    + " TEST_ORDER,TEST_RANGE,TEST_UNIT,TEST_WAY ) "
                    + "SELECT F_C_GETNEWID(),data_auth,now(),?,?,MAX_VALUE,MIN_VALUE, "
                    + " TEST_CONTENT,TEST_DEVICE,TEST_ITEM_NAME,TEST_ITEM_SN,TEST_ITEM_TYPE, "
                    + " TEST_ORDER,TEST_RANGE,TEST_UNIT,TEST_WAY " + " FROM T_QM_INSPECT_MID_ITEM_INFO "
                    + " WHERE DOC_ID=? AND DATA_AUTH=? ";
        } else {
            insSql = "INSERT INTO T_QM_INSPECT_MID_ITEM_INFO("
                    + " id,data_auth,CREATE_TIME,CREATE_USER,DOC_ID,MAX_VALUE,MIN_VALUE, "
                    + " TEST_CONTENT,TEST_DEVICE,TEST_ITEM_NAME,TEST_ITEM_SN,TEST_ITEM_TYPE,"
                    + " TEST_ORDER,TEST_RANGE,TEST_UNIT,TEST_WAY ) "
                    + "SELECT F_C_GETNEWID(),data_auth,sysdate,?,?,MAX_VALUE,MIN_VALUE, "
                    + " TEST_CONTENT,TEST_DEVICE,TEST_ITEM_NAME,TEST_ITEM_SN,TEST_ITEM_TYPE, "
                    + " TEST_ORDER,TEST_RANGE,TEST_UNIT,TEST_WAY " + " FROM T_QM_INSPECT_MID_ITEM_INFO "
                    + " WHERE DOC_ID=? AND DATA_AUTH=? ";
        }

        ServiceFacade.getDaoSupport().executeSQL(insSql,
                new Object[]{userId, StrKit.toString(newMap.get("ID")), docNo, dataAuth});
    }

    /**
     * @Description: 新增品质检验单-检验母本信息
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: newDocNo 新单号
     * @Author: wzy
     * @ChangeLog: 2020-8-31 wzy 创建方法
     */
    public static void insertParentInfo(String docNo, String dataAuth, String newDocNo, String userId) {
        String insSql = "";
        String sql = "SELECT ID FROM T_QM_INSPECT_INFO T WHERE T.DOC_NO = ?";
        Map<String, Object> newMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{newDocNo});
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            insSql = "INSERT INTO T_QM_INSPECT_PARENT_INFO(" + " id,data_auth,CREATE_TIME,CREATE_USER,DOC_ID,ITEM_QTY, "
                    + " ITEM_SN,MEMO,SAMPLING_FLAG,SAMPLING_HO_USER,SAMPLING_QTY,SAMPLING_TIME,"
                    + " SAMPLING_USER,TEST_STATUS ) " + " SELECT F_C_GETNEWID(),data_auth,now(),?,?,ITEM_QTY, "
                    + " ITEM_SN,MEMO,SAMPLING_FLAG,SAMPLING_HO_USER,SAMPLING_QTY,SAMPLING_TIME," + " SAMPLING_USER,'2' "
                    + " FROM T_QM_INSPECT_PARENT_INFO " + " WHERE DOC_ID=? AND DATA_AUTH=? ";
        } else {
            insSql = "INSERT INTO T_QM_INSPECT_PARENT_INFO(" + " id,data_auth,CREATE_TIME,CREATE_USER,DOC_ID,ITEM_QTY, "
                    + " ITEM_SN,MEMO,SAMPLING_FLAG,SAMPLING_HO_USER,SAMPLING_QTY,SAMPLING_TIME,"
                    + " SAMPLING_USER,TEST_STATUS ) " + " SELECT F_C_GETNEWID(),data_auth,sysdate,?,?,ITEM_QTY, "
                    + " ITEM_SN,MEMO,SAMPLING_FLAG,SAMPLING_HO_USER,SAMPLING_QTY,SAMPLING_TIME," + " SAMPLING_USER,'2' "
                    + " FROM T_QM_INSPECT_PARENT_INFO " + " WHERE DOC_ID=? AND DATA_AUTH=? ";
        }
        ServiceFacade.getDaoSupport().executeSQL(insSql,
                new Object[]{userId, StrKit.toString(newMap.get("ID")), docNo, dataAuth});
    }

    /**
     * @Description: 新增品质检验单-检验单抽样方案项目类型信息表
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: newDocNo 新单号
     * @Author: wzy
     * @ChangeLog: 2020-8-31 wzy 创建方法 2022-10-25 yy 增加子表复制
     */
    public static void insertschemeInfo(String docNo, String dataAuth, String newDocNo, String userId) {
        String insSql = "";
        String subSql = "";
        String mainId = IdKit.fastSimpleUUID();
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();

        String mainSql = "SELECT ID,DATA_AUTH,AC_VALUE,AQL_VALUE,ERROR_LEVEL,PLAN_ID,PLAN_QTY,RE_VALUE,TEST_GRADE,   TEST_ITEM_TYPE,TEST_LEVEL \r\n"
                + "           FROM T_QM_INSPECT_SCHEME_INFO   WHERE DOC_ID=? AND DATA_AUTH=?";
        List<Map<String, Object>> mainList = ServiceFacade.getDaoSupport().queryForMapList(mainSql,
                new Object[]{docNo, dataAuth});
        String sql = "SELECT ID FROM T_QM_INSPECT_INFO T WHERE T.DOC_NO = ?";
        Map<String, Object> newMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{newDocNo});
        if (mainList != null) {
            for (int i = 0; i < mainList.size(); i++) {
                String newMainId = IdKit.fastSimpleUUID();
                String oldMainId = StrKit.toString(mainList.get(i).get("ID"));
                String planId = StrKit.toString(mainList.get(i).get("PLAN_ID"));
                String planQty = StrKit.toString(mainList.get(i).get("PLAN_QTY"));
                String testGrade = StrKit.toString(mainList.get(i).get("TEST_GRADE"));
                String testItemType = StrKit.toString(mainList.get(i).get("TEST_ITEM_TYPE"));
                String testLevel = StrKit.toString(mainList.get(i).get("TEST_LEVEL"));

                if (dbtype.equals("pg")) {
                    insSql = "INSERT INTO T_QM_INSPECT_SCHEME_INFO(\r\n"
                            + "              id,data_auth,CREATE_TIME,CREATE_USER, \r\n"
                            + "              DOC_ID,PLAN_ID,PLAN_QTY,TEST_GRADE,TEST_ITEM_TYPE,TEST_LEVEL ) \r\n"
                            + "             VALUES( ?,?,now(),?,?,?, \r\n" + "              ?,?,?,?) ";
                } else {
                    insSql = "INSERT INTO T_QM_INSPECT_SCHEME_INFO(\r\n"
                            + "              id,data_auth,CREATE_TIME,CREATE_USER, \r\n"
                            + "              DOC_ID,PLAN_ID,PLAN_QTY,TEST_GRADE,TEST_ITEM_TYPE,TEST_LEVEL ) \r\n"
                            + "             VALUES( ?,?,sysdate,?,?,?, \r\n" + "              ?,?,?,?) ";
                }
                ServiceFacade.getDaoSupport().executeSQL(insSql,
                        new Object[]{newMainId, dataAuth, userId, StrKit.toString(newMap.get("ID")), planId,
                                Double.parseDouble(planQty), testGrade, testItemType, testLevel});

                if (dbtype.equals("pg")) {
                    subSql = "INSERT INTO T_QM_INSPECT_SCHEME_INFO_SUB\r\n"
                            + "      (ID,CREATE_USER,CREATE_TIME, DATA_AUTH,MAIN_ID,\r\n"
                            + "       ERROR_LEVEL,AQL_VALUE,RE_VALUE,AC_VALUE)\r\n"
                            + "   SELECT F_C_GETNEWID(),?,now(),data_auth,?,ERROR_LEVEL,AQL_VALUE,RE_VALUE,AC_VALUE\r\n"
                            + "   FROM T_QM_INSPECT_SCHEME_INFO_SUB\r\n" + "   WHERE MAIN_ID = ?";
                } else {
                    subSql = "INSERT INTO T_QM_INSPECT_SCHEME_INFO_SUB\r\n"
                            + "      (ID,CREATE_USER,CREATE_TIME, DATA_AUTH,MAIN_ID,\r\n"
                            + "       ERROR_LEVEL,AQL_VALUE,RE_VALUE,AC_VALUE)\r\n"
                            + "   SELECT F_C_GETNEWID(),?,sysdate,data_auth,?,ERROR_LEVEL,AQL_VALUE,RE_VALUE,AC_VALUE\r\n"
                            + "   FROM T_QM_INSPECT_SCHEME_INFO_SUB\r\n" + "   WHERE MAIN_ID = ?";
                }

                ServiceFacade.getDaoSupport().executeSQL(subSql, new Object[]{userId, newMainId, oldMainId});
            }
        }

    }

    /**
     * @Description: 修改检验单信息-状态--送检完成
     * @Param: InspectInfo 检验单信息--实体类
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static void editInsStatusById(QmInspectInfo inspectInfo, String userId) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        List<Object> paramList = new ArrayList<Object>();
        StringBuffer upsql = new StringBuffer("");
        if (dbtype.equals("pg")) {
            upsql = new StringBuffer(" UPDATE T_QM_INSPECT_INFO SET ");
            upsql.append(" SEND_END_TIME = now() , ");
            upsql.append(" SEND_USER = ? , ");
            upsql.append(" TEST_START_TIME = now() , ");
            upsql.append(" STATUS = ? ,");
            upsql.append(" EDIT_TIME = now() , ");
            upsql.append(" EDIT_USER = ? ");
            upsql.append(" WHERE DATA_AUTH = ?  ");
        } else {
            upsql = new StringBuffer(" UPDATE T_QM_INSPECT_INFO SET ");
            upsql.append(" SEND_END_TIME = sysdate , ");
            upsql.append(" SEND_USER = ? , ");
            upsql.append(" TEST_START_TIME = sysdate , ");
            upsql.append(" STATUS = ? ,");
            upsql.append(" EDIT_TIME = sysdate , ");
            upsql.append(" EDIT_USER = ? ");
            upsql.append(" WHERE DATA_AUTH = ?  ");
        }

        String docNo = "";
        if (StrKit.isNotBlank(inspectInfo.getDocNo())) {
            upsql.append(" AND  DOC_NO = ?  ");
            docNo = inspectInfo.getDocNo();
        } else {
            upsql.append(" AND  ID = ? ");
            docNo = inspectInfo.getId();
        }

        ServiceFacade.getDaoSupport().executeSQL(upsql.toString(), new Object[]{userId, inspectInfo.getStatus(),
                inspectInfo.getCreateUser(), inspectInfo.getDataAuth(), docNo});
    }

    /**
     * @Description: 获取默认判定结果和自动审核标志, 替换方式
     * @Param: testStep 检验阶别
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static Map<String, Object> getToExamineBystep(String testStep, String dataAuth) {
        String sql = "SELECT T.JUDGE_MODE, T.IS_AUTO_AUDIT,T.PRICESS_MODE   FROM T_QM_SAMPLE_CONFIG T "
                + " WHERE T.TEST_STEP = ? AND T.DATA_AUTH=? AND T.IS_DETAULT='Y' ";
        Map<String, Object> map = ServiceFacade.getDaoSupport().convertMapKey(
                ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{testStep, dataAuth}),
                MapKeyCaseType.UPPER);
        ;
        return map;
    }

    /**
     * @Description: 获取默认判定结果和自动审核标志, 替换方式
     * @Param: testStep 检验阶别
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static List<Map<String, Object>> getToExamineBystepValue(String testStep, String dataAuth) {
        String sql = "SELECT   T.PRICESS_MODE,T1.VALUE   FROM T_QM_SAMPLE_CONFIG T "
                + " LEFT JOIN SY_DICT_VAL T1 ON T.PRICESS_MODE = T1.CODE AND T1.DICT_CODE = 'PRICESS_MODE' "
                + " WHERE T.TEST_STEP = ? AND T.DATA_AUTH=? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{testStep, dataAuth});
        return list;
    }

    /**
     * @Description: 不良处理-获取不良数据
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     * @ChangeLog: 2020-10-13 zqh 修改SQL
     */
    public static List<Map<String, Object>> getInsItemInfoByNo(String docNo, String itemSn, String dataAuth) {
        String sql = " SELECT T.ID,T2.VALUE AS ITEM_TYPE_NAME,T5.TEST_ITEM_NAME, "
                + " T4.VALUE AS TEST_RESULT, T.ERROR_CODE,T1.ERROR_NAME,T3.VALUE AS LEVEL_VALUE "
                + " FROM T_QM_INSPECT_ITEM_INFO T  "
                + " LEFT JOIN T_CO_ERROR_CODE T1 ON T.ERROR_CODE = T1.ERROR_CODE and t.data_auth =t1.data_auth "
                + " LEFT JOIN SY_DICT_VAL T2 " + " ON T2.CODE=T.TEST_ITEM_TYPE AND T2.DICT_CODE='TEST_ITEM_TYPE' "
                + " LEFT JOIN SY_DICT_VAL T3 " + " ON T3.CODE=T1.ERROR_LEVEL AND T3.DICT_CODE='ERROR_LEVEL' "
                + " LEFT JOIN SY_DICT_VAL T4 " + " ON T4.CODE=T.TEST_RESULT AND T4.DICT_CODE='TEST_RESULT' \r\n"
                + "  LEFT JOIN T_QM_TEST_ITEM T5 ON T.TEST_ITEM_SN = T5.TEST_ITEM_SN AND T.DATA_AUTH = T5.DATA_AUTH "
                + " WHERE T.DOC_ID=? AND T.DATA_AUTH=? AND T.ITEM_SN=? AND T.ERROR_CODE IS NOT NULL ";

        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth, itemSn});

        return list;
    }

    /**
     * @Description: 不良处理是否存在
     * @Param: docNo 单号
     * @Param: itemSn 物料sn
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static int getInsErrorInfo(String docNo, String itemSn, String dataAuth) {
        String sql = " SELECT 1  FROM T_QM_INSPECT_ERROR_INFO  WHERE ITEM_SN=? AND DATA_AUTH = ? AND DOC_ID= ? ";

        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{itemSn, dataAuth, docNo});

        return count;
    }

    /**
     * @Description: 获取替代料
     * @Param: itemCode 物料
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-3 wzy 创建方法
     * @ChangeLog: 2020-9-23 zqh 修改传参为替代料 添加传出字段 getItemReplaceInfo
     */
    public static List<Map<String, Object>> getItemReplaceInfo(String replaceCode, String dataAuth) {
        String sql = "SELECT MAIN_ITEM_ID MAIN_ITEM, MODEL_CODE_ID MODEL_CODE\r\n" + "  FROM T_CO_ITEM_REPLACE\r\n"
                + " WHERE REPLACE_ITEM_ID = (SELECT ID\r\n" + "                            FROM T_CO_ITEM TA1\r\n"
                + "                           WHERE TA1.ITEM_CODE = ?\r\n"
                + "                             AND TA1.DATA_AUTH = ?)\r\n" + "   AND DATA_AUTH = ?\r\n"
                + "   AND IS_VALID = ? ";

        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{replaceCode, dataAuth, dataAuth, "Y"});

        return list;
    }

    /**
     * @Description: 查询产品中间表
     * @Param: itemSN 产品SN
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     */
    public static int selTracking(String itemSN, String dataAuth) {
        String sql = " SELECT 1   FROM T_WIP_TRACKING   WHERE PRO_SN=? AND DATA_AUTH =? ";

        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{itemSN, dataAuth});

        return count;
    }

    /**
     * @Description: 不良处理-替换的SN不能是批退的SN
     * @Param: itemSn 替换物料sn
     * @Param: dataAuth 组织机构
     * @Author: zxm
     * @ChangeLog: 2022-9-22 zxm 创建方法
     */
    public static int getInsRejectInfo(String itemSn, String dataAuth) {
        String sql = " SELECT T.ID\r\n" + "  FROM T_QM_INSPECT_PARENT_INFO T\r\n"
                + "  LEFT JOIN T_QM_INSPECT_INFO T1\r\n" + "    ON T.DOC_ID = T1.ID\r\n"
                + "   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + " WHERE 1 = 1\r\n" + "   AND T.ITEM_SN = ?\r\n"
                + "   AND T.DATA_AUTH = ?\r\n" + "   AND T1.STATUS = '7' ";

        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{itemSn, dataAuth});

        return count;
    }

    /**
     * @Description: 根据物料SN获取单号
     * @Param: itemSn 物料SN
     * @Param: dataAuth 组织机构
     * @Author: zb
     * @ChangeLog: 2021-3-29 zb 创建方法
     */
    public static String getItemDocNo(String itemSn, String dataAuth) {
        String sql = " SELECT T3.DOC_NO\r\n" + "  FROM T_WMS_RECEIVE_DETAIL T1\r\n"
                + "  LEFT JOIN T_WMS_RECEIVE_ITEM T2\r\n" + "    ON T2.ID = T1.ITEM_ID\r\n"
                + "  LEFT JOIN T_WMS_RECEIVE_DOC T3\r\n" + "    ON T2.RECEIVE_DOC_ID = T3.ID\r\n"
                + " WHERE T1.ITEM_SN = ?\r\n" + "   AND T1.DATA_AUTH = ? ";

        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{itemSn, dataAuth});
        String docNo = null;
        if (null != list && list.size() > 0) {
            docNo = list.get(0).get("DOC_NO").toString();
        }
        return docNo;
    }

    /**
     * @Description: 获取母本数据(维修查询)
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: zqh
     * @ChangeLog: 2020-11-12 zqh 创建方法
     */
    public static List<Map<String, Object>> selInsParentByNoAll(String docNo, String dataAuth) {

        String selSql = " SELECT T.*, T2.ITEM_CODE_ID AS ITEM_CODE " + " FROM T_QM_INSPECT_PARENT_INFO T "
                + "  LEFT JOIN T_QM_INSPECT_INFO T2 " + "  ON T.DOC_ID = T2.ID " + " WHERE T.DOC_ID = ? "
                + " AND T.DATA_AUTH = ? " + " AND T2.DATA_AUTH = ?  ";

        List<Map<String, Object>> selList = ServiceFacade.getDaoSupport().queryForMapList(selSql,
                new Object[]{docNo, dataAuth, dataAuth});

        return selList;
    }

    /**
     * @Description: 修改母本信息数据-不良处理
     * @Param: InsParentInfo 母本信息--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-21 wzy 创建方法
     * @ChangeLog: 2021-9-27 twq 修改为不良处理还是保留旧样本SN的信息以及检验结果
     */
    public static void editInsParByReplaceSn(QmInspectParentInfo insParentInfo, String replaceSn) {

        Map<String, Object> param = MapKit.newHashMap();

        StringBuffer sb = new StringBuffer(" UPDATE  T_QM_INSPECT_PARENT_INFO SET ");
        if (StrKit.isNotBlank(insParentInfo.getHandle())) {
            sb.append(" HANDLE = ? ,");
        }
        sb.append(" EDIT_TIME = ? , ");
        sb.append(" EDIT_USER = ?  ");
        sb.append(" WHERE DOC_ID= ?  AND ITEM_SN =? AND DATA_AUTH=?  ");
        if (StrKit.isNotBlank(insParentInfo.getHandle())) {
            ServiceFacade.getDaoSupport().executeSQL(sb.toString(),
                    new Object[]{insParentInfo.getHandle(), DateKit.currentTime(), insParentInfo.getCreateUser(),
                            insParentInfo.getDocId(), insParentInfo.getItemSn(), insParentInfo.getDataAuth()});
        } else {
            ServiceFacade.getDaoSupport().executeSQL(sb.toString(),
                    new Object[]{DateKit.currentTime(), insParentInfo.getCreateUser(), insParentInfo.getDocId(),
                            insParentInfo.getItemSn(), insParentInfo.getDataAuth()});
        }
    }

    /**
     * @Description: 新增不良处理信息
     * @Param: InsErrorInfo 不良处理信息--实体类
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     */
    public static void addInsError(QmInspectErrorInfo insErrorInfo) {

        ServiceFacade.getDaoSupport().insert(insErrorInfo);
    }

    public static void editOfflineTestStatus(String itemSn, String errorFlag, String dataAuth, String userId) {
        String sql = "";
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            sql = " UPDATE T_WIP_PRODUCT_OFFLINE \r\n" + "   SET ERROR_FLAG = ?, EDIT_TIME = now(), EDIT_USER = ?\r\n"
                    + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ? ";
        } else {
            sql = " UPDATE T_WIP_PRODUCT_OFFLINE \r\n" + "   SET ERROR_FLAG = ?, EDIT_TIME = sysdate, EDIT_USER = ?\r\n"
                    + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ? ";
        }
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{new BigDecimal(errorFlag), userId, itemSn, dataAuth});

    }

    /**
     * @Description: 判断是否已经还样
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-21 wzy 创建方法
     */
    public static int checkReturnUser(String docNo, String dataAuth) {
        String sql = " SELECT 1   FROM T_QM_INSPECT_PARENT_INFO T   WHERE T.DOC_ID=? AND T.DATA_AUTH = ? "
                + " AND RETURN_USER IS  NULL  AND TEST_STATUS ='1' ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{docNo, dataAuth});
        return count;
    }

    public static void editInspectSnStatus(String reviewResult, String docId, String dataAuth, String userId) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        // 获取样本信息
        String upsql = "";
        if (dbtype.equals("pg")) {
            if (reviewResult.equals("3")) {
                // 拒收
                upsql = "update T_QM_INSPECT_PARENT_INFO set HANDLE = '2', EDIT_TIME = NOW(), EDIT_USER = ? where  data_auth=? and doc_Id=? ";
                ServiceFacade.getDaoSupport().executeSQL(upsql, new Object[]{userId, dataAuth, docId});
            } else {
                // 让步接收或部分接收里的NG
                upsql = "update T_QM_INSPECT_PARENT_INFO set HANDLE = '2', EDIT_TIME = NOW(), EDIT_USER = ? where  coalesce(HANDLE ::text, '') = '' and  data_auth=? and doc_Id=? ";
                ServiceFacade.getDaoSupport().executeSQL(upsql, new Object[]{userId, dataAuth, docId});
            }
        } else {
            if (reviewResult.equals("3")) {
                if (dbtype.equals("pg")) {
                    // 拒收
                    upsql = "update T_QM_INSPECT_PARENT_INFO set HANDLE = '2' , EDIT_TIME = now(), EDIT_USER = ?where  data_auth=? and doc_Id=? ";
                } else {
                    upsql = "update T_QM_INSPECT_PARENT_INFO set HANDLE = '2' , EDIT_TIME = SYSDATE, EDIT_USER = ?where  data_auth=? and doc_Id=? ";
                }
                ServiceFacade.getDaoSupport().executeSQL(upsql, new Object[]{userId, dataAuth, docId});
            } else {
                if (dbtype.equals("pg")) {
                    // 让步接收或部分接收里的NG
                    upsql = "update T_QM_INSPECT_PARENT_INFO set HANDLE = '2', EDIT_TIME =now(), EDIT_USER = ?  where HANDLE IS NULL  and  data_auth=? and doc_Id=? ";
                } else {
                    upsql = "update T_QM_INSPECT_PARENT_INFO set HANDLE = '2', EDIT_TIME =SYSDATE, EDIT_USER = ?  where HANDLE IS NULL  and  data_auth=? and doc_Id=? ";
                }

                ServiceFacade.getDaoSupport().executeSQL(upsql, new Object[]{userId, dataAuth, docId});
            }
        }
    }

    /**
     * @Description: 修改库存表信息在库及已检验信息 ，撤销销售信息
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: zxm
     * @ChangeLog: 2022-9-26 zxm 创建方法
     */
    public static String editStockCancleInfo(String docNo, String dataAuth, String userId,
                                             ModelRequestContext context) {

        String mLang = context.getUserPrincipal().getLocale();
//		String mLang=request.getSession().getAttribute("WW_TRANS_I18N_LOCALE").toString();

        String dataSource = "P_W_PICK_QM_CANCEL_SN";
        int[] outMap = new int[]{Types.VARCHAR, Types.VARCHAR};
        Object[] paramArray = new Object[]{dataAuth, userId, docNo, mLang};
        Object[] executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray, outMap);

        // 结果
        String res = (String) executeProcedure[1];
//		return ListKit.toList(executeProcedure);

        return res;
    }

    /**
     * 查询检验母本信息 获取数据用来拆分用
     *
     * @param sId      数据id
     * @param dataAuth 组织机构
     * @return 返回获取到的检验母本信息
     */
    public static List<QmInspectParentInfo> getInspectParentInfo(String sId, String dataAuth, String itemSn) {
        String sql = "	SELECT * FROM T_QM_INSPECT_PARENT_INFO";
        String value = "";
        if (StrKit.isNotEmpty(sId)) {
            sql = sql + " WHERE ID = ? AND DATA_AUTH = ?";
            value = sId;
        } else {
            sql = sql + " WHERE ITEM_SN=? AND DATA_AUTH = ?";
            value = itemSn;
        }
        return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[]{value, dataAuth},
                QmInspectParentInfo.class);
    }

    /**
     * 校验库存中是否存在 产品SN
     *
     * @param itemSn   产品SN
     * @param dataAuth 组织机构
     * @return
     */
    public static List<Map<String, Object>> getWmsStockInfoList(String itemSn, String dataAuth) {
        String sql = "SELECT ITEM_SN,ITEM_CODE_ID,ITEM_CODE FROM T_WMS_STOCK_INFO WHERE ITEM_SN = ? AND DATA_AUTH = ?";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{itemSn, dataAuth});
    }

    /**
     * @param sId
     * @param itemQty
     * @param dataAuth void
     * @MethodName: editInspectParentInfo
     * @Description: 母本数据修改
     * @author wangxiang
     * @date 2022-11-16 19:42:17
     */
    public static void editInspectParentInfo(String sId, BigDecimal itemQty, String dataAuth) {

        String sql = " UPDATE  T_QM_INSPECT_PARENT_INFO SET  ITEM_QTY = ? WHERE ID = ? AND DATA_AUTH=? ";

        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{itemQty, sId, dataAuth});
    }

    /**
     * @param itemSn
     * @param itemSnNew
     * @param dataAuth
     * @param itemQty
     * @param userId
     * @param itemQ     void
     * @MethodName: addWmsReceiveDetail
     * @Description: 拆分出来的采购库中新增拆分出来的SN数据-更新原SN的数据
     * @author wangxiang
     * @date 2022-11-16 19:43:52
     */
    public static void addWmsReceiveDetail(String itemSn, String itemSnNew, String dataAuth, BigDecimal itemQty,
                                           String userId, BigDecimal itemQ) {

        String sql = "SELECT * FROM T_WMS_RECEIVE_DETAIL WHERE ITEM_SN = ? AND DATA_AUTH = ?";

        WmsReceiveDetail detail = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[]{itemSn, dataAuth},
                WmsReceiveDetail.class);

        // 新增拆分数据
        String detailIdString = IdKit.fastSimpleUUID();
        detail.setId(detailIdString);
        detail.setDataAuth(dataAuth);
        detail.setCreateTime(DateKit.currentTime());
        detail.setCreateUser(userId);
        detail.setDeptId(dataAuth);
        detail.setItemSn(itemSnNew);
        detail.setItemQty(itemQty);
        ServiceFacade.getDaoSupport().insert(detail);

        // 更新原数据
        String upsql = " update T_WMS_RECEIVE_DETAIL set ITEM_QTY = ? where ITEM_SN=? AND DATA_AUTH=?  ";
        ServiceFacade.getDaoSupport().executeSQL(upsql, itemQ, itemSn, dataAuth);

    }

    /**
     * @param itemSn
     * @param itemSnNew
     * @param dataAuth
     * @param itemQty
     * @param userId
     * @param itemQ     void
     * @MethodName: addWmsStock
     * @Description: 拆分出来的物料SN创建新的SN数据到库存中然后更新原SN的数据
     * @author wangxiang
     * @date 2022-11-16 19:55:26
     */
    public static void addWmsStock(String itemSn, String itemSnNew, String dataAuth, BigDecimal itemQty, String userId,
                                   BigDecimal itemQ) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String sql = "SELECT * FROM T_WMS_STOCK_INFO WHERE ITEM_SN = ? AND DATA_AUTH = ?";
        WmsStock stock = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[]{itemSn, dataAuth},
                WmsStock.class);

        /*
         * stock.setId(IdKit.fastSimpleUUID()); stock.setDataAuth(dataAuth);
         * stock.setDeptId(dataAuth); stock.setCreateTime(DateKit.currentTime());
         * stock.setCreateUser(userId); stock.setItemSn(itemSnNew);
         * stock.setItemQty(itemQty); //良品数据 stock.setQcStatus("0"); //待入库
         * stock.setStatus("1"); ServiceFacade.getDaoSupport().insert(stock);
         */
        String insertSql = "";
        if (dbtype.equals("pg")) {
            insertSql = " INSERT INTO T_WMS_STOCK_INFO\r\n" + "           (ID,\r\n" + "            DATA_AUTH,\r\n"
                    + "            DEPT_ID,\r\n" + "            CREATE_TIME,\r\n" + "            CREATE_USER,\r\n"
                    + "            ITEM_SN,\r\n" + "            ITEM_QTY,\r\n" + "            QC_STATUS,\r\n"
                    + "            STATUS)\r\n" + "         VALUES\r\n" + "           (?, ?, ?, now(), ?, ?, ?, ?, ?)";
        } else {
            insertSql = " INSERT INTO T_WMS_STOCK_INFO\r\n" + "           (ID,\r\n" + "            DATA_AUTH,\r\n"
                    + "            DEPT_ID,\r\n" + "            CREATE_TIME,\r\n" + "            CREATE_USER,\r\n"
                    + "            ITEM_SN,\r\n" + "            ITEM_QTY,\r\n" + "            QC_STATUS,\r\n"
                    + "            STATUS)\r\n" + "         VALUES\r\n"
                    + "           (?, ?, ?, SYSDATE, ?, ?, ?, ?, ?)";
        }

        ServiceFacade.getDaoSupport().executeSQL(insertSql, IdKit.fastSimpleUUID(), dataAuth, dataAuth, userId,
                itemSnNew, itemQty, "0", "1");

        String upsql = " update T_WMS_STOCK_INFO set  ITEM_QTY = ? where ITEM_SN=? AND DATA_AUTH=? ";

        ServiceFacade.getDaoSupport().executeSQL(upsql, itemQ, itemSn, dataAuth);
    }

    /**
     * @param infoMap void
     * @MethodName: addInspectParentInfo
     * @Description: 新增检验母本数据
     * @author wangxiang
     * @date 2022-11-17 14:58:47
     */
    public static void addInspectParentInfo(QmInspectParentInfo infoMap) {

        ServiceFacade.getDaoSupport().insert(infoMap);
    }

    /**
     * @Description: 品质筛选-拆分sn 写入sn信息表
     * @Param: dataAuth 组织机构
     * @Param: oldItemSn 旧物料sn
     * @Param: itemSn 拆分的物料sn'
     * @Param: itemQty 拆分sn 的数量
     * @Param: userId 用户id
     * @Author: wzy
     * @ChangeLog: 2022-7-13 wzy
     */
    public static void addItemSnInfo(String dataAuth, String oldItemSn, String itemSn, String itemQty, String userId) {
        String sql = " INSERT INTO T_CO_ITEM_SN_INFO\r\n" + "  (ID,\r\n" + "   CREATE_USER,\r\n" + "   CREATE_TIME,\r\n"
                + "   DATA_AUTH,\r\n" + "   ITEM_SN,\r\n" + "   ITEM_INIT_QTY,\r\n" + "   STATUS,\r\n"
                + "   SUPPLIER_ID,\r\n" + "   CUST_ID,\r\n" + "   TRACE_CODE,\r\n" + "   ITEM_LOT,\r\n"
                + "   INVALID_DATE,\r\n" + "   MANUFACTURER,\r\n" + "   ITEM_SN_SOURCE,\r\n" + "   ITEM_LOCATION,\r\n"
                + "   PRODUCT_DATE,\r\n" + "   FIRST_INSTOCK_TIME,\r\n" + "   MEMO,\r\n" + "   PROJECT_NO,\r\n"
                + "   MODEL_VER,\r\n" + "   DATA_CODE,\r\n" + "   PO_DOC_NO,\r\n" + "   ORIGINAL_SN,MODEL_CODE_ID)\r\n"
                + "  SELECT ?,\r\n" + "         ?,\r\n" + "         ?,\r\n" + "         ?,\r\n" + "         ?,\r\n"
                + "         ?,\r\n" + "         STATUS,\r\n" + "				 SUPPLIER_ID,\r\n"
                + "				 CUST_ID,\r\n" + "				 TRACE_CODE,\r\n" + "				 ITEM_LOT,\r\n"
                + "				 INVALID_DATE,\r\n" + "				 MANUFACTURER,\r\n"
                + "				 ITEM_SN_SOURCE,\r\n" + "				 ITEM_LOCATION,\r\n"
                + "				 PRODUCT_DATE,\r\n" + "				 FIRST_INSTOCK_TIME,\r\n"
                + "				 MEMO,\r\n" + "				 PROJECT_NO,\r\n" + "				 MODEL_VER,\r\n"
                + "				 DATA_CODE,\r\n" + "				 PO_DOC_NO,\r\n"
                + "				 ORIGINAL_SN,\r\n" + "				 MODEL_CODE_ID\r\n"
                + "    FROM T_CO_ITEM_SN_INFO\r\n" + "   WHERE DATA_AUTH = ?\r\n" + "     AND ITEM_SN = ? ";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{IdKit.fastSimpleUUID(), userId,
                DateKit.currentTime(), dataAuth, itemSn, Double.parseDouble(itemQty), dataAuth, oldItemSn});
    }

    /**
     * @Description: 获取母本信息(无处理方式的)
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Param: itemSn 物料SN
     * @Author: yy
     * @ChangeLog: 2022-11-03 yy 创建方法
     */
    public static List<Map<String, Object>> getParentInfoNoHandele(String docId, String dataAuth) {
        Map<String, String> map = new HashMap<String, String>();
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String sql = "";
        // 2024.4.29 hesh 修复bug编号 35149
        if (dbtype.equals("pg")) {
            /*
             * sql =
             * "  SELECT T.ID,T.ITEM_SN,T.TEST_RESULT,T1.value AS RESULT_VAL,TA4.DOC_NO," +
             * " T.ITEM_QTY,T3.ITEM_CODE_ID AS ITEM_CODE,T.SAMPLING_FLAG,T2.NAME USERNAME, "
             * + " to_char(t.TEST_TIME,'yyyy-mm-dd hh24:mi:ss') TEST_TIME, " +
             * " T.SAMPLING_QTY,T5.ID AS MODEL_CODE_ID " +
             * " FROM T_QM_INSPECT_PARENT_INFO T  " + " LEFT JOIN SY_DICT_VAL T1 " +
             * " ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT' " +
             * " LEFT JOIN SY_USER T2 " + " ON T2.ID = T.TEST_USER " +
             * " LEFT JOIN T_QM_INSPECT_INFO T3  " +
             * " ON T3.ID = T.DOC_ID AND T.DATA_AUTH = T3.DATA_AUTH " +
             * "          LEFT JOIN T_QM_INSPECT_INFO TA4 ON TA4.ID = T.DOC_ID " +
             * " LEFT JOIN T_CO_BOM T5 ON T5.ITEM_CODE_ID = T3.ITEM_CODE_ID AND T5.DATA_AUTH = T3.DATA_AUTH "
             * + " WHERE T.DOC_ID=:docId AND T.DATA_AUTH=:dataAuth AND T.HANDLE is NULL ";
             */
            sql = "  SELECT T.ID,T.ITEM_SN,T.TEST_RESULT,T1.value AS RESULT_VAL,TA4.DOC_NO,"
                    + " T.ITEM_QTY,T3.ITEM_CODE_ID AS ITEM_CODE,T.SAMPLING_FLAG,T2.NAME USERNAME, "
                    + " to_char(t.TEST_TIME,'yyyy-mm-dd hh24:mi:ss') TEST_TIME, " + " T.SAMPLING_QTY, "
                    + " (SELECT T5.MODEL_CODE_ID FROM T_CO_MATERIAL_TABLE T5 LEFT JOIN T_CO_MATERIAL_DETAIL T6 ON T5.ID = T6.MT_ID WHERE T6.ITEM_CODE_ID = T3.ITEM_CODE_ID AND T3.TEST_STEP <> '1') MODEL_CODE_ID "
                    + " FROM T_QM_INSPECT_PARENT_INFO T  " + " LEFT JOIN SY_DICT_VAL T1 "
                    + " ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT' " + " LEFT JOIN SY_USER T2 "
                    + " ON T2.ID = T.TEST_USER " + " LEFT JOIN T_QM_INSPECT_INFO T3  "
                    + " ON T3.ID = T.DOC_ID AND T.DATA_AUTH = T3.DATA_AUTH "
                    + "          LEFT JOIN T_QM_INSPECT_INFO TA4 ON TA4.ID = T.DOC_ID " + ""
                    + " WHERE T.DOC_ID=:docId AND T.DATA_AUTH=:dataAuth AND T.HANDLE is NULL ";
        } else {
            /*
             * sql =
             * "  SELECT T.ID,T.ITEM_SN,T.TEST_RESULT,T1.value AS RESULT_VAL,T.DOC_ID,TA4.DOC_NO,\r\n"
             * +
             * "              T.ITEM_QTY,T3.ITEM_CODE_ID ITEM_CODE,T.SAMPLING_FLAG,T2.NAME USERNAME, \r\n"
             * +
             * "              to_char(t.TEST_TIME,'yyyy-mm-dd hh24:mi:ss') TEST_TIME,    T.SAMPLING_QTY,T5.ID AS MODEL_CODE_ID \r\n"
             * +
             * "              FROM T_QM_INSPECT_PARENT_INFO T     LEFT JOIN SY_DICT_VAL T1 \r\n"
             * +
             * "              ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT'    LEFT JOIN SY_USER T2 \r\n"
             * +
             * "              ON T2.ID = T.TEST_USER    LEFT JOIN T_QM_INSPECT_INFO T3  \r\n"
             * + "              ON T3.ID = T.DOC_ID AND T.DATA_AUTH = T3.DATA_AUTH \r\n" +
             * "              LEFT JOIN T_QM_INSPECT_INFO TA4 ON TA4.ID = T.DOC_ID\r\n" +
             * " LEFT JOIN T_CO_BOM T5 ON T5.ITEM_CODE_ID = T3.ITEM_CODE_ID AND T5.DATA_AUTH = T3.DATA_AUTH "
             * +
             * "              WHERE T.DOC_ID=:docId AND T.DATA_AUTH=:dataAuth AND T.HANDLE IS NULL "
             * ;
             */
            sql = "  SELECT T.ID,T.ITEM_SN,T.TEST_RESULT,T1.value AS RESULT_VAL,T.DOC_ID,TA4.DOC_NO,\r\n"
                    + "              T.ITEM_QTY,T3.ITEM_CODE_ID ITEM_CODE,T.SAMPLING_FLAG,T2.NAME USERNAME, \r\n"
                    + "              to_char(t.TEST_TIME,'yyyy-mm-dd hh24:mi:ss') TEST_TIME,    T.SAMPLING_QTY, \r\n"
                    + "              (SELECT T5.MODEL_CODE_ID FROM T_CO_MATERIAL_TABLE T5 LEFT JOIN T_CO_MATERIAL_DETAIL T6 ON T5.ID = T6.MT_ID WHERE T6.ITEM_CODE_ID = T3.ITEM_CODE_ID AND T3.TEST_STEP <> '1') MODEL_CODE_ID "
                    + "              FROM T_QM_INSPECT_PARENT_INFO T     LEFT JOIN SY_DICT_VAL T1 \r\n"
                    + "              ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT'    LEFT JOIN SY_USER T2 \r\n"
                    + "              ON T2.ID = T.TEST_USER    LEFT JOIN T_QM_INSPECT_INFO T3  \r\n"
                    + "              ON T3.ID = T.DOC_ID AND T.DATA_AUTH = T3.DATA_AUTH \r\n"
                    + "              LEFT JOIN T_QM_INSPECT_INFO TA4 ON TA4.ID = T.DOC_ID\r\n" + ""
                    + "              WHERE T.DOC_ID=:docId AND T.DATA_AUTH=:dataAuth AND T.HANDLE IS NULL ";
        }
        map.put("docId", docId);
        map.put("dataAuth", dataAuth);
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, map);
        list = MapKeyToUpperCase.upperCaseMapList(list);
        return list;

    }

    /**
     * @Description: 获取母本信息(所有)
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Param: itemSn 物料SN
     * @Author: yy
     * @ChangeLog: 2022-11-03 yy 创建方法
     */
    public static List<Map<String, Object>> getParentInfoAll(String docId, String dataAuth) {
        Map<String, String> map = new HashMap<String, String>();
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String sql = "";
        if (dbtype.equals("pg")) {

            sql = "  SELECT T.ID,T.ITEM_SN,T.TEST_RESULT,T1.value AS RESULT_VAL,TA4.DOC_NO,"
                    + " T.ITEM_QTY,T3.ITEM_CODE_ID AS ITEM_CODE,T.SAMPLING_FLAG,T2.NAME USERNAME, "
                    + " to_char(t.TEST_TIME,'yyyy-mm-dd hh24:mi:ss') TEST_TIME, " + " T.SAMPLING_QTY "
                    + " FROM T_QM_INSPECT_PARENT_INFO T  " + " LEFT JOIN SY_DICT_VAL T1 "
                    + " ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT' " + " LEFT JOIN SY_USER T2 "
                    + " ON T2.ID = T.TEST_USER " + " LEFT JOIN T_QM_INSPECT_INFO T3  "
                    + " ON T3.ID = T.DOC_ID AND T.DATA_AUTH = T3.DATA_AUTH "
                    + "          LEFT JOIN T_QM_INSPECT_INFO TA4 ON TA4.ID = T.DOC_ID " + ""
                    + " WHERE T.DOC_ID=:docId AND T.DATA_AUTH=:dataAuth  ";

        } else {

            sql = "  SELECT T.ID,T.ITEM_SN,T.TEST_RESULT,T1.value AS RESULT_VAL,T.DOC_ID,TA4.DOC_NO,\r\n"
                    + "              T.ITEM_QTY,T3.ITEM_CODE_ID ITEM_CODE,T.SAMPLING_FLAG,T2.NAME USERNAME, \r\n"
                    + "              to_char(t.TEST_TIME,'yyyy-mm-dd hh24:mi:ss') TEST_TIME,    T.SAMPLING_QTY \r\n"
                    + "              FROM T_QM_INSPECT_PARENT_INFO T     LEFT JOIN SY_DICT_VAL T1 \r\n"
                    + "              ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT'    LEFT JOIN SY_USER T2 \r\n"
                    + "              ON T2.ID = T.TEST_USER    LEFT JOIN T_QM_INSPECT_INFO T3  \r\n"
                    + "              ON T3.ID = T.DOC_ID AND T.DATA_AUTH = T3.DATA_AUTH \r\n"
                    + "              LEFT JOIN T_QM_INSPECT_INFO TA4 ON TA4.ID = T.DOC_ID\r\n" + ""
                    + "              WHERE T.DOC_ID=:docId AND T.DATA_AUTH=:dataAuth  ";
        }
        map.put("docId", docId);
        map.put("dataAuth", dataAuth);
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, map);
        list = MapKeyToUpperCase.upperCaseMapList(list);
        return list;

    }

    /**
     * @Description: 检验单保存-修改母本信息数据
     * @Param: InsParentInfo 母本信息--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-28 wzy 创建方法
     */
    public static void editParentById(QmInspectParentInfo insParentInfo) {
        ServiceFacade.getDaoSupport().update(insParentInfo);
    }

    /**
     * @param sId
     * @param dataAuth
     * @param itemSn   void
     * @MethodName: editWmsDocType
     * @Description: 筛选功能出来的数据来通过单据类型来更新库存信息中的在库状态
     * @author wangxiang
     * @date 2022-11-17 15:47:08
     */
    public static void editWmsDocType(String sId, String dataAuth, String[] itemSn) {
        // 获取检验单中的关联单据
        String sql = "SELECT CONNECT_DOC FROM T_QM_INSPECT_INFO WHERE ID = ? AND DATA_AUTH = ?";
        List<Map<String, Object>> itemList = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{sId, dataAuth});
        if (itemList.size() > 0) {
            // 获取关联单据
            String docNo = itemList.get(0).get("CONNECT_DOC").toString();
            // 判断当前检验单号是不是采购入库单
            String sqlForExcutePoReceive = "SELECT * FROM T_WMS_RECEIVE_DOC WHERE DOC_NO=? AND data_auth=? AND DOC_TYPE = 'DJ02'\r\n";
            List<Map<String, Object>> poReceiveList = ServiceFacade.getDaoSupport()
                    .queryForMapList(sqlForExcutePoReceive, new Object[]{docNo, dataAuth});
            if (poReceiveList.size() > 0) {
                String docTypeInfoSql = "select * from T_WMS_DOC_TYPE t where TYPE_SN='DJ02' and data_auth=?";
                List<Map<String, Object>> docTypeInfoList = ServiceFacade.getDaoSupport()
                        .queryForMapList(docTypeInfoSql, new Object[]{dataAuth});
                String isHandOver = StrKit.toString(docTypeInfoList.get(0).get("IS_HANDOVER"));
                if ("N".equals(isHandOver)) {
                    for (int i = 0; i < itemSn.length; i++) {
                        String upsql = " update  T_WMS_STOCK_INFO set status ='2'  where ITEM_SN= ? AND DATA_AUTH= ? ";
                        ServiceFacade.getDaoSupport().executeSQL(upsql, new Object[]{itemSn[i], dataAuth});
                    }

                }
            }
        }

    }

    /**
     * @Description: 获取不良代码列表（维修信息）
     * @Param: errorCodeListString 不良代码列表
     * @Param: dataAuth 组织机构
     * @Author: yy
     * @ChangeLog: 2022-11-08 yy 创建方法
     */
    public static List<Map<String, Object>> getRepariError(String docId, String itemSn, String dataAuth) {
        String sql = "";
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
        if (dbtype.equals("pg")) {
            sql = "  SELECT regexp_split_to_table(T.ERROR_CODE, ',') ERROR_CODES\r\n"
                    + "            FROM T_QM_INSPECT_ITEM_INFO T\r\n" + "           WHERE T.DOC_ID = ?\r\n"
                    + "             AND T.ITEM_SN = ?\r\n" + "             AND T.ERROR_CODE <> ''\r\n"
                    + "             AND T.DATA_AUTH = ?";
            resList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docId, itemSn, dataAuth});
        } else {
            sql = "SELECT DISTINCT ERRORCODE AS ERROR_CODES\r\n"
                    + "                     FROM (SELECT REGEXP_SUBSTR(T.ERROR_CODE,\r\n"
                    + "                                                '[^,]+',\r\n"
                    + "                                                1,\r\n"
                    + "                                                LEVEL) ERRORCODE\r\n"
                    + "                             FROM (SELECT TC1.ERROR_CODE                   \r\n"
                    + "                             FROM T_QM_INSPECT_ITEM_INFO TC1\r\n"
                    + "                            WHERE TC1.DOC_ID = ?\r\n"
                    + "                              AND TC1.ITEM_SN = ?\r\n"
                    + "                              AND TC1.DATA_AUTH = ?) T\r\n"
                    + "                           CONNECT BY LEVEL <=\r\n"
                    + "                                      LENGTH(T.ERROR_CODE) -\r\n"
                    + "                                      LENGTH(REPLACE(T.ERROR_CODE, ',', '')) + 1) TA1\r\n"
                    + "                    WHERE TA1.ERRORCODE IS NOT NULL";
            resList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docId, itemSn, dataAuth});
        }
        return resList;
    }

    /**
     * @Description:修改tracking产品为不良 待维修SN
     * @Author: yy
     * @ChangeLog: 2022-11-09 yy 创建方法
     */
    public static void editTrackingErrorFlag(String errorFlag, String proSn, String dataAuth, String userId) {
        String editSql = "";
        editSql = "UPDATE T_WIP_TRACKING\r\n"
                + "   SET ERROR_FLAG = ?,REPAIR_STATUS = '1',NG_QTY=1,EDIT_USER = ?, EDIT_TIME = ?\r\n"
                + " WHERE PRO_SN = ? " + "   AND DATA_AUTH = ? ";
        ServiceFacade.getDaoSupport().executeSQL(editSql,
                new Object[]{errorFlag, userId, DateKit.currentTime(), proSn, dataAuth});
    }

    /**
     * @param docNo    检验单号
     * @param dataAuth 组织机构
     * @param handle   处理方式 1接收 2 退料
     * @Description: 修改品质检验单母本信息
     * @Author: yy
     * @ChangeLog: 2022-11-03 yy 创建方法
     */
    public static void editInspectionparentNoHandleResult(String docNo, String dataAuth, String handle, String userId,
                                                          String result) {

        String sql = " UPDATE T_QM_INSPECT_PARENT_INFO  set EDIT_TIME = ? , EDIT_USER =? ,HANDLE =?  "
                + " WHERE  DOC_ID = ? AND DATA_AUTH =?  AND COALESCE(HANDLE,'0') = '0' ";

        if ("2".equals(result)) {
            sql += " AND  TEST_RESULT = '2' ";
        } else {
            sql += " AND  (TEST_RESULT = '1' OR TEST_RESULT IS NULL OR TEST_RESULT ='' ) ";
        }

        ServiceFacade.getDaoSupport().executeSQL(sql,
                new Object[]{DateKit.currentTime(), userId, handle, docNo, dataAuth});
    }

    /**
     * @param docNo    检验单号
     * @param dataAuth 组织机构
     * @Description: 修改品质检验单状态
     * @Author: yy
     * @ChangeLog: 2022-11-03 yy 创建方法
     */
    public static void editInspectDocStatuts(String docNo, String dataAuth, String userId, String status) {
        String sql = " update T_QM_INSPECT_INFO set EDIT_TIME = ? , EDIT_USER =? ,STATUS =?  "
                + " where DOC_NO = ? AND DATA_AUTH =? ";

        ServiceFacade.getDaoSupport().executeSQL(sql,
                new Object[]{DateKit.currentTime(), userId, status, docNo, dataAuth});
    }

    /**
     * @param docNo    检验单号
     * @param dataAuth 组织机构
     * @Description: 修改品质检验单状态
     * @Author: yy
     * @ChangeLog: 2022-11-03 yy 创建方法
     */
    public static void editInspectDocStatuts(String docId, String userId, String status) {
        String sql = " update T_QM_INSPECT_INFO set EDIT_TIME = ? , EDIT_USER =? ,STATUS =?  " + " where ID = ?   ";

        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{DateKit.currentTime(), userId, status, docId});
    }

    /**
     * @param docNo    单号
     * @param dataAuth 组织机构
     * @return
     * @Description: 获取检验单没有处理结果的不良品进行批退
     * @Author: twq
     * @ChangeLog: 2021-9-30 twq 创建方法
     */
    public static List<Map<String, Object>> getRejectItemList(String docNo, String dataAuth) {
        List<Map<String, Object>> rejectItemList = new ArrayList<Map<String, Object>>();
        String sql = " SELECT SUM(TAB.ITEM_QTY) AS ITEM_QTY,\r\n" + "       TAB.ITEM_CODE,\r\n"
                + "       TAB.DOC_NO,\r\n" + "       TAB.CONNECT_DOC\r\n"
                + "  FROM (SELECT T.ITEM_QTY,\r\n" + "               T1.ITEM_CODE_ID AS ITEM_CODE,\r\n"
                + "               T.DOC_ID        AS DOC_NO,\r\n" + "               T1.CONNECT_DOC,\r\n"
                + "               T.ITEM_SN\r\n" + "          FROM T_QM_INSPECT_PARENT_INFO T\r\n"
                + "          LEFT JOIN T_QM_INSPECT_INFO T1\r\n" + "            ON T.DOC_ID = T1.ID\r\n"
                + "           AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + "         WHERE T.DOC_ID = ?\r\n"
                + "           AND T.DATA_AUTH = ?\r\n" + "           AND T.HANDLE IS NULL) TAB\r\n"
                + " GROUP BY TAB.ITEM_CODE, TAB.DOC_NO, TAB.CONNECT_DOC\r\n";
        rejectItemList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo, dataAuth});
        return rejectItemList;
    }

    /**
     * @param docNo    检验单号
     * @param dataAuth 组织机构
     * @param handle   处理方式 1接收 2 退料
     * @Description: 修改品质检验单母本信息
     * @Author: yy
     * @ChangeLog: 2022-11-03 yy 创建方法
     */
    public static void editInspectionparentNoHandle(String docId, String dataAuth, String handle, String userId) {

        String upsql = "UPDATE T_QM_INSPECT_PARENT_INFO  SET EDIT_TIME =? , EDIT_USER =? , HANDLE =?  "
                + " WHERE  DOC_ID = ? AND DATA_AUTH =?  AND COALESCE(HANDLE,'0') = '0' ";
        ServiceFacade.getDaoSupport().executeSQL(upsql,
                new Object[]{DateKit.currentTime(), userId, handle, docId, dataAuth});
    }

    /**
     * @Description: 生成采购退料单(无检验结果区分)
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: userId 用户id
     * @Author: yy
     * @ChangeLog: 2020-10-20 zqh 修改时间格式
     * @ChangeLog:品质关联单号=采购入库单 此时退料单的关联单为入库单的关联单 2020-10-30 zqh
     * @ChangeLog:若是复检单 不生成采购退料单 2020- 10-30 zqh
     */
    public static String automaticAuditNoHandle(String docNo, String dataAuth, String userId, String deptId,
                                                String docId) {
        String connectDoc;
        String testStep;
        String testResult;
        String whCode;
        String itemCode;
        String reviewResult;
        QmInspectInfo map = InspectionDao.selInsInfoByCode(docNo, dataAuth);

        testStep = map.getTestStep();
        testResult = map.getTestResult();
        reviewResult = map.getReviewResult();
        connectDoc = map.getConnectDoc();
        itemCode = map.getItemCodeId();
        Map<String, Object> whMap = InspectionDao.selWhCodeBySn(connectDoc, itemCode, dataAuth);
        if (null != whMap && whMap.size() > 0) {
            whCode = StrKit.toString(whMap.get("WH_CODE"));
        } else {
            whCode = "";
        }
        GetSnService gss = new GetSnService();
        List<Map<String, Object>> selList = new ArrayList<Map<String, Object>>();
        selList = InspectionDao.selInsItemSnByNo(docId, dataAuth, "", "0", "");

        int count = InspectionDao.getRecheckByDocNo(connectDoc, dataAuth);// 若是复检单 不生成采购退料单 2020- 10-30 zqh
        if (count > 0) {
            // 若是复检单 将整单下的所有SN都走其他出库单出库
            String res = InspectionDao.automaticAuditOther(docNo, dataAuth, userId, docId);
            if (!"OK".equals(res)) {
                return "NG:生成其他出库单失败" + res;
            }
            for (int i = 0; i < selList.size(); i++) {
                delStockInfoBySn(selList.get(i).get("ITEM_SN").toString(), dataAuth);
            }
        } else {

            String docNo1 = gss.getSnForDocNum("DJ13", "", userId, dataAuth);
            if (docNo1.indexOf("NG") != -1) {
//				CommMethod.setFormTokenToSession(request);
                return docNo1;
            }
            //2024.4.23 hesh 修复bug37471
            editStockInfoByNo(docId, dataAuth, "");
            WmsOutstockDoc doc = new WmsOutstockDoc();
            String outDocId = IdKit.fastSimpleUUID();
            doc.setId(outDocId);
            doc.setDataAuth(dataAuth);
            doc.setDocSource("2");
            doc.setDocNo(docNo1);
            doc.setDocType("DJ13");
            doc.setCreateUser(userId);
            doc.setCreateTime(DateKit.currentTime());
            doc.setDocStatus("3");
            doc.setCloseEmp(userId);
            doc.setIsUploadErp("N");
            doc.setIsRelease("N");
            doc.setIsUrgent("N");
            doc.setOutstockDate(DateKit.currentTime());
            doc.setCloseTime(DateKit.currentTime());
            BussOutStock.saveOtherOutStock(doc);
            WmsOutstockItem item = new WmsOutstockItem();
            String itemId = IdKit.fastSimpleUUID();
            item.setId(itemId);
            item.setDocNo(docNo1);
            item.setDataAuth(dataAuth);
            item.setItemCode(itemCode);
            item.setItemCodeId(itemCode);
            item.setOutstockDocId(outDocId);
            BigDecimal lossqty = NumberKit.toBigDecimal(0);
            BigDecimal outPlanQty = NumberKit.toBigDecimal(0);
            // 详情表 计划数和出库数减去损耗数 2020-10-23 zqh

            for (int i = 0; i < selList.size(); i++) {
//				outPlanQty += StringUtils.toDouble(selList.get(i).get("ITEM_QTY"));
//				if (StringUtils.isNotBlank(selList.get(i).get("LOSS_QTY"))) {
//					lossqty += StringUtils.toDouble(selList.get(i).get("LOSS_QTY"));
//				}

                outPlanQty = NumberKit.add(outPlanQty,
                        NumberKit.toBigDecimal(selList.get(i).get("ITEM_QTY").toString()));
                if (null == selList.get(i).get("LOSS_QTY") || "".equals(selList.get(i).get("LOSS_QTY"))) {
                    String lossQtyString = StrKit.toString(selList.get(i).get("LOSS_QTY"));
                    if (lossQtyString.equals("")) {
                        lossQtyString = "0";
                    }
                    lossqty = NumberKit.add(lossqty, NumberKit.toBigDecimal(lossQtyString));
                }
            }

            item.setPlanQty(NumberKit.sub(outPlanQty, lossqty));
            item.setOutQty(NumberKit.sub(outPlanQty, lossqty));
            item.setHandoverQty(NumberKit.sub(outPlanQty, lossqty));
            item.setWhId(whCode);
            item.setItemSeq(NumberKit.toBigDecimal(0));
            item.setStatus("3");
            item.setCreateUser(userId);
            item.setCreateTime(DateKit.currentTime());

            // 品质关联单号=采购入库单 此时退料单的关联单为入库单的关联单 2020-10-30 zqh
            List<Map<String, Object>> list = getReceiveDocInfo(connectDoc, itemCode, dataAuth);
            if (list.size() > 0) {
                item.setConnectDoc(list.get(0).get("CONNECT_DOC") + "");
            }
            BussOutStock.saveOtherOutStockItem(item);
            for (int i = 0; i < selList.size(); i++) {
                insertSnLog(docNo, dataAuth, selList.get(i).get("ITEM_SN").toString(),
                        selList.get(i).get("ITEM_QTY").toString(), itemCode, "品质单批退", "DJ13", userId);
                WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                outstockDetail.setDataAuth(dataAuth);
                outstockDetail.setDocNo(docNo1);
                outstockDetail.setId(IdKit.fastSimpleUUID());
                outstockDetail.setItemId(itemId);
                outstockDetail.setItemSn(selList.get(i).get("ITEM_SN").toString());
                outstockDetail.setWhId(whCode);
                outstockDetail.setItemCode(itemCode);
                outstockDetail.setItemCodeId(itemCode);

                outstockDetail.setItemLot(findItemLot(selList.get(i).get("ITEM_SN").toString()));
                outstockDetail.setCreateUser(userId);
                outstockDetail.setCreateTime(DateKit.currentTime());
                outstockDetail.setHandoverEmp(userId);
                outstockDetail.setHandoverTime(DateKit.currentTime());

                BigDecimal newnum = NumberKit.toBigDecimal(0);
                if (null != selList.get(i).get("LOSS_QTY") || !"".equals(selList.get(i).get("LOSS_QTY"))) {
//					newnum = StringUtils.toDouble(selList.get(i).get("ITEM_QTY"))
//							- StringUtils.toDouble(selList.get(i).get("LOSS_QTY"));// 减去损耗数
                    String lossQtyString = StrKit.toString(selList.get(i).get("LOSS_QTY"));
                    if (lossQtyString.equals("")) {
                        lossQtyString = "0";
                    }
                    //2024.4.22 hesh 修复bug37561
                    newnum = NumberKit.sub(NumberKit.toBigDecimal(StrKit.toString(selList.get(i).get("ITEM_QTY"))),
                            NumberKit.toBigDecimal(lossQtyString)).abs();
                } else {
                    newnum = NumberKit.toBigDecimal(StrKit.toString(selList.get(i).get("ITEM_QTY")));
                }
                outstockDetail.setItemQty(newnum);
                BussOutStock.saveDetailItem(outstockDetail);
//                BussOutStock.saveOutstockDetail(outstockDetail);

                addStockInfoHistory("品质单批退", selList.get(i).get("ITEM_SN").toString(), dataAuth, userId, deptId);
                delStockInfoBySn(selList.get(i).get("ITEM_SN").toString(), dataAuth);// 移除库存表信息
            }
        }
        return "OK";
    }

    /**
     * @param inspectInfo void
     * @MethodName: editInspectCancelStatus
     * @Description: 撤销修改状态
     * @author wangxiang
     * @date 2022-11-18 14:53:40
     */
    public static void editInspectCancelStatus(QmInspectInfo inspectInfo) {
        ServiceFacade.getDaoSupport().update(inspectInfo);
    }

    /**
     * @param id
     * @return QmInspectInfo
     * @MethodName: queryCurrentInspectInfoById
     * @Description: 根据主键id，获取当前检验单信息
     * @author wangxiang
     * @date 2022-11-18 15:11:52
     */
    public static QmInspectInfo queryCurrentInspectInfoById(String id) {
        // TODO Auto-generated method stub
        return ServiceFacade.getDaoSupport().find(id, QmInspectInfo.class);
    }

    /**
     * @Description: 物料sn 是否存在母本数据中
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: itemSn 物料sn
     * @Author: wzy
     * @ChangeLog: 2020-9-18 wzy 创建方法 selItemSnByNo
     */
    public static int selItemSnByNo(String docNo, String dataAuth, String itemSn) {

        String selSql = " SELECT COUNT(1)  FROM T_QM_INSPECT_PARENT_INFO T   WHERE T.DOC_ID = ? "
                + " AND T.DATA_AUTH = ?   AND T.ITEM_SN = ? ";
        return ServiceFacade.getDaoSupport().queryForInt(selSql, new Object[]{docNo, dataAuth, itemSn});
    }

    /**
     * @param docNo    检验单号
     * @param dataAuth 组织机构
     * @Description: 校验检验配置回流工序是否存在于产品工艺流程工序
     * @Author: yy
     * @ChangeLog: 2022-11-07 yy 创建方法
     */
    public static int checkFqcConfigGroup(String docNo, String dataAuth, String itemSn) {
        String countSql = "SELECT COUNT(T1.ID)\r\n" + "  FROM T_QM_FQC_SCHEME T1\r\n"
                + " WHERE T1.ID IN (SELECT TA1.SCHEME_ID\r\n" + "                   FROM T_QM_INSPECT_INFO TA1\r\n"
                + "                  WHERE TA1.DOC_NO = ?\r\n" + "                    AND TA1.DATA_AUTH = ?)\r\n"
                + "   AND (T1.OK_REFLOW_GROUP IN\r\n" + "       (SELECT TA2.GROUP_ID\r\n"
                + "          FROM T_CO_TECHNICS_ROUTE_GROUP TA2\r\n"
                + "         WHERE TA2.TECH_ID IN (SELECT TB1.TECH_ID\r\n"
                + "                                 FROM T_WIP_TRACKING TB1\r\n"
                + "                                WHERE TB1.PRO_SN = ?\r\n"
                + "                                  AND TB1.DATA_AUTH = ?)) OR  (T1.OK_REFLOW_GROUP IS NULL OR T1.OK_REFLOW_GROUP =''))";
        int checkCount = ServiceFacade.getDaoSupport().queryForInt(countSql,
                new Object[]{docNo, dataAuth, itemSn, dataAuth});
        return checkCount;
    }

    /**
     * @param docNo    检验单号
     * @param dataAuth 组织机构
     * @Description: 校验检验配置关联产品是否维护产品
     * @Author: yy
     * @ChangeLog: 2022-11-07 yy 创建方法
     */
    public static int checkFqcConfigProExist(String docNo, String dataAuth) {
        String countSql = "SELECT COUNT(T1.ID)\r\n" + "  FROM T_QM_FQC_SCHEME T1\r\n"
                + "  JOIN T_QM_FQC_SCHEME_ITEM T2\r\n" + "    ON T1.ID = T2.SCHEME_ID\r\n"
                + " WHERE T1.ID IN (SELECT TA1.SCHEME_ID\r\n" + "                   FROM T_QM_INSPECT_INFO TA1\r\n"
                + "                  WHERE TA1.DOC_NO = ?\r\n" + "                    AND TA1.DATA_AUTH = ?)";
        int checkCount = ServiceFacade.getDaoSupport().queryForInt(countSql, new Object[]{docNo, dataAuth});
        return checkCount;
    }

    /**
     * @param docNo    检验单号
     * @param dataAuth 组织机构
     * @Description: 校验检验配置关联产品是否存在该产品
     * @Author: yy
     * @ChangeLog: 2022-11-07 yy 创建方法
     */
    public static int checkFqcConfigPro(String docNo, String dataAuth, String itemSn) {
        String countSql = "SELECT COUNT(T1.ID)\r\n" + "  FROM T_QM_FQC_SCHEME T1\r\n"
                + "  LEFT JOIN T_QM_FQC_SCHEME_ITEM T2\r\n" + "    ON T1.ID = T2.SCHEME_ID\r\n"
                + " WHERE T1.ID IN (SELECT TA1.SCHEME_ID\r\n" + "                   FROM T_QM_INSPECT_INFO TA1\r\n"
                + "                  WHERE TA1.DOC_NO = ?\r\n" + "                    AND TA1.DATA_AUTH = ?)\r\n"
                + "   AND T2.MODEL_CODE_ID IN (SELECT TB1.MODEL_CODE_ID\r\n"
                + "                          FROM T_WIP_TRACKING TB1\r\n"
                + "                         WHERE TB1.PRO_SN = ?\r\n"
                + "                           AND TB1.DATA_AUTH = ?)";
        int checkCount = ServiceFacade.getDaoSupport().queryForInt(countSql,
                new Object[]{docNo, dataAuth, itemSn, dataAuth});
        return checkCount;
    }

    /**
     * @Description: 获取检验项目结果表信息
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-13 wzy 创建方法
     */
    public static List<Map<String, Object>> getInsItemInfo(String docNo, String dataAuth, String itemSn,
                                                           String subItemSn) {
        Map<String, Object> map = new HashMap<String, Object>();
        String sql = "";
        // 2020- 11-26 zqh
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            sql = " SELECT  row_number() over() as rownum , ";
        } else {
            sql = " SELECT ROWNUM, ";
        }
        // 2024年4月22日 ztf 增加显示ERROR_CODE_NUM_LIST
        sql += " T.ID,T.TEST_ITEM_SN, T.TEST_ITEM_TYPE,T1.VALUE AS ITEM_TYPE_NAME,T.TEST_ITEM_NAME,T.ERROR_CODE_LIST,T.ERROR_CODE_NUM_LIST,T.TEST_QTY,T.TEST_VALUE_LIST, "
                + "	T.TEST_RANGE,T2.VALUE AS RANGE,T.TEST_UNIT, T3.VALUE AS UNIT, "
                + " T.MAX_VALUE,T.MIN_VALUE,T.TEST_VALUE,T.TEST_RESULT,T.ERROR_CODE,"
                + " T4.ERROR_NAME,T6.VALUE AS ERROR_LEVEL,T4.ERROR_LEVEL AS ERROR_GRADE,COALESCE(T.TEST_QTY,0) TEST_QTY,"
                + " T.ERROR_QTY,T.TEST_DEVICE,T7.DEVICE_NAME,T.TEST_WAY,  T5.VALUE AS WAY,T.TEST_CONTENT,T.MEMO,T.TEST_ORDER,T.IMG_LIST,T.FILE_LIST "
                + " FROM  T_QM_INSPECT_ITEM_INFO T "
                + " LEFT JOIN SY_DICT_VAL T1  ON T1.CODE = T.TEST_ITEM_TYPE AND T1.DICT_CODE = 'TEST_ITEM_TYPE' "
                + " LEFT JOIN SY_DICT_VAL T2  ON T2.CODE = T.TEST_RANGE AND T2.DICT_CODE = 'TEST_RANGE' "
                + " LEFT JOIN SY_DICT_VAL T3  ON T3.CODE = T.TEST_UNIT AND T3.DICT_CODE = 'TEST_UNIT' "
                + " LEFT JOIN T_CO_ERROR_CODE T4  ON T4.ERROR_CODE = T.ERROR_CODE AND T4.DATA_AUTH = T.DATA_AUTH "
                + " LEFT JOIN SY_DICT_VAL T5  ON T5.CODE = T.TEST_WAY AND T5.DICT_CODE='TEST_WAY' "
                + " LEFT JOIN SY_DICT_VAL T6  ON T6.CODE = T4.ERROR_LEVEL AND T6.DICT_CODE='ERROR_LEVEL'  "
                + " LEFT JOIN T_CO_DEVICE T7  ON T.TEST_DEVICE = T7.DEVICE_SN AND T.DATA_AUTH = T7.DATA_AUTH  "
                + " WHERE T.DOC_ID=:docNo  AND T.DATA_AUTH=:dataAuth ";
        map.put("docNo", docNo);
        map.put("dataAuth", dataAuth);

        if (StrKit.isNotBlank(itemSn) && StrKit.isBlank(subItemSn)) {
            sql += " AND T.ITEM_SN=:itemSn AND ITEM_SUB_SN IS NULL";
            map.put("itemSn", itemSn);
        }
        if (StrKit.isNotBlank(subItemSn)) {
            sql += " AND ITEM_SUB_SN =:subItemSn";
            map.put("subItemSn", subItemSn);
        }
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, map);
        return list;
    }

    /**
     * @Description: 获取检验项目中间表信息
     * @Param: docId 检验单Id
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-11 wzy 创建方法
     */
    public static List<Map<String, Object>> getMidItemInfo(String docId, String dataAuth) {
        String sql = "";
        // 2020- 11-26 zqh
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            sql = " SELECT  row_number() over() as rownum ,";
        } else {
            sql = " SELECT ROWNUM,";
        }

        if (dbtype.equals("pg")) {
            sql = sql + "T.ID,	T.TEST_ITEM_SN,	T.TEST_ITEM_TYPE,	T1.VALUE "
                    + "	AS ITEM_TYPE_NAME,	T.TEST_ITEM_NAME,	T.TEST_RANGE,	T2.VALUE "
                    + "	AS RANGE,T.TEST_UNIT,T3.VALUE 	AS UNIT,T.MAX_VALUE,"
                    + "	T.MIN_VALUE,T.TEST_WAY,T4.VALUE	AS WAY,"
                    + "	COALESCE ( T.TEST_CONTENT, '' ) AS TEST_CONTENT,T.TEST_ORDER,T.TEST_DEVICE,T5.DEVICE_NAME, '0' AS TEST_QTY "
                    + " FROM T_QM_INSPECT_MID_ITEM_INFO T "
                    + "	LEFT JOIN SY_DICT_VAL T1 ON T.TEST_ITEM_TYPE = T1.CODE 	AND T1.DICT_CODE = 'TEST_ITEM_TYPE'"
                    + "	LEFT JOIN SY_DICT_VAL T2 ON T2.CODE = T.TEST_RANGE 	AND T2.DICT_CODE = 'TEST_RANGE'"
                    + "	LEFT JOIN SY_DICT_VAL T3 ON T3.CODE = T.TEST_UNIT 	AND T3.DICT_CODE = 'TEST_UNIT'"
                    + "	LEFT JOIN SY_DICT_VAL T4 ON T4.CODE = T.TEST_WAY AND T4.DICT_CODE = 'TEST_WAY' "
                    + " LEFT JOIN T_CO_DEVICE T5 ON T.TEST_DEVICE = T5.DEVICE_SN AND T.DATA_AUTH = T5.DATA_AUTH  "
                    + " WHERE 	T.DOC_ID = ?  	AND T.DATA_AUTH = ? ";
        } else {
            sql = sql + "T.ID,T.TEST_ITEM_SN, T.TEST_ITEM_TYPE, T1.VALUE AS ITEM_TYPE_NAME, T.TEST_ITEM_NAME, "
                    + " T.TEST_RANGE,T2.VALUE AS RANGE,T.TEST_UNIT,T3.VALUE AS UNIT,T.MAX_VALUE,T.MIN_VALUE, "
                    + " T.TEST_WAY,T4.VALUE AS WAY,COALESCE(T.TEST_CONTENT,'') AS TEST_CONTENT,T.TEST_ORDER,T.TEST_DEVICE,T5.DEVICE_NAME,"
                    + " '0' AS TEST_QTY " + " FROM T_QM_INSPECT_MID_ITEM_INFO T "
                    + " LEFT JOIN SY_DICT_VAL T1  ON T.TEST_ITEM_TYPE = T1.CODE AND T1.DICT_CODE='TEST_ITEM_TYPE' "
                    + " LEFT JOIN SY_DICT_VAL T2  ON T2.CODE = T.TEST_RANGE AND T2.DICT_CODE='TEST_RANGE' "
                    + " LEFT JOIN SY_DICT_VAL T3  ON T3.CODE = T.TEST_UNIT AND T3.DICT_CODE = 'TEST_UNIT' "
                    + " LEFT JOIN SY_DICT_VAL T4  ON T4.CODE=T.TEST_WAY AND T4.DICT_CODE='TEST_WAY' "
                    + " LEFT JOIN T_CO_DEVICE T5  ON T.TEST_DEVICE = T5.DEVICE_SN AND T.DATA_AUTH = T5.DATA_AUTH  "
                    + " WHERE T.DOC_ID=? AND T.DATA_AUTH=? ";
        }

        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docId, dataAuth});

        return list;

    }

    /**
     * @Description: 判断检验项目是否存在
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Param: testItemSn 检验项目代码
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static int checkMidItemInfo(String docNo, String dataAuth, String testItemSn) {
        String sql = "SELECT COUNT(1) " + " FROM T_QM_INSPECT_MID_ITEM_INFO T "
                + " WHERE T.DOC_ID = ? AND T.DATA_AUTH=? AND TEST_ITEM_SN=? ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{docNo, dataAuth, testItemSn});
        return count;
    }

    /**
     * @Description: 通过品质单号校验类型
     * @Param: docNo 品质单号
     * @Param: dataAuth 组织机构
     * @Param: sampleType 检验项目类型
     * @Author: wzy
     * @ChangeLog: 2020-9-17 wzy 创建方法
     */
    public static int checkSampleType(String docNo, String dataAuth, String sampleType) {

        String sql = "SELECT COUNT(1) FROM T_QM_SAMPLE_TYPE_SETTING_SUB  T " + "  WHERE T.TYPE_SETTING_ID = ("
                + "  SELECT TYPE_SETTING_ID " + "  FROM T_QM_INSPECT_INFO " + "  WHERE DOC_NO =? AND DATA_AUTH = ? ) "
                + "  AND T.DATA_AUTH = ? AND TEST_ITEM_TYPE =? ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql,
                new Object[]{docNo, dataAuth, dataAuth, sampleType});
        return count;
    }

    /**
     * @param insMidItemInfo void
     * @MethodName: addInsMidItem
     * @Description: 新增检验项目中间表
     * @author wangxiang
     * @date 2022-11-23 16:58:00
     */
    public static void addInsMidItem(QmInspectMidItemInfo insMidItemInfo) {
        ServiceFacade.getDaoSupport().insert(insMidItemInfo);
    }

    /**
     * @Description: 获取检验单项目最大应抽数 赋值给检验单应抽数
     * @Author: yy
     * @ChangeLog: 2022-10-21 yy 创建方法
     */
    public static String getMaxDocQty(String docNo, String dataAuth, String docId) {
        Map<String, Object> docQtyMap = new HashMap<String, Object>();
        String maxQty = "";
        String QtySql = "SELECT coalesce(MAX(PLAN_QTY), 0) PLAN_QTY " + "FROM T_QM_INSPECT_SCHEME_INFO\r\n"
                + "   WHERE DOC_ID = ?\r\n" + "     AND DATA_AUTH = ?";

        docQtyMap = ServiceFacade.getDaoSupport().queryForMap(QtySql, new Object[]{docId, dataAuth});
        if (docQtyMap != null) {
            maxQty = StrKit.toString(docQtyMap.get("PLAN_QTY"));
        } else {
            maxQty = "0";
        }
        String updateSql = "UPDATE T_QM_INSPECT_INFO\r\n" + "     SET PLAN_QTY = ?\r\n" + "   WHERE DOC_NO = ?\r\n"
                + "     AND DATA_AUTH = ? ";
        ServiceFacade.getDaoSupport().executeSQL(updateSql,
                new Object[]{Double.parseDouble(maxQty), docNo, dataAuth});
        return maxQty;
    }

    /**
     * @Description: 删除检验项目中间表
     * @Param: InsMidItemInfo 检验项目中间表--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static void delInsMidItems(String docNo, String testItemSn, String dataAuth) {

        String sql = " DELETE FROM  T_QM_INSPECT_MID_ITEM_INFO  WHERE  DOC_ID=? AND TEST_ITEM_SN=? AND DATA_AUTH=?  ";

        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{docNo, testItemSn, dataAuth});
    }

    /**
     * @Description: 删除检验项目中间表
     * @Param: InsMidItemInfo 检验项目中间表--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static void delInsItembyTestSn(String docNo, String testItemSn, String dataAuth) {
        String sql = " DELETE FROM  T_QM_INSPECT_ITEM_INFO  WHERE  DOC_ID=? AND TEST_ITEM_SN=? AND DATA_AUTH=?  ";

        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{docNo, testItemSn, dataAuth});
    }

    /**
     * @Description: 删除不存在项目的项目类型
     * @Param: InsMidItemInfo 检验项目中间表--实体类
     * @Author: yy
     * @ChangeLog: 2022-10-21 yy 创建方法
     */
    public static void delInsSchemeItem(String docNo, String dataAuth) {

        String delSqlString = "DELETE FROM T_QM_INSPECT_SCHEME_INFO T\r\n" + " WHERE T.ID IN (SELECT T1.ID\r\n"
                + "                  FROM T_QM_INSPECT_SCHEME_INFO T1\r\n"
                + "                  LEFT JOIN T_QM_INSPECT_MID_ITEM_INFO T2\r\n"
                + "                    ON T1.DOC_ID = T2.DOC_ID\r\n"
                + "                   AND T1.TEST_ITEM_TYPE = T2.TEST_ITEM_TYPE\r\n"
                + "                   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + "                 WHERE T2.ID IS NULL\r\n"
                + "                   AND T1.DOC_ID = ?\r\n" + "                   AND T1.DATA_AUTH = ?)";
        ServiceFacade.getDaoSupport().executeSQL(delSqlString, new Object[]{docNo, dataAuth});

        String delSubString = "DELETE FROM T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + " WHERE T.MAIN_ID IN (SELECT T1.ID\r\n"
                + "                       FROM T_QM_INSPECT_SCHEME_INFO T1\r\n"
                + "                       LEFT JOIN T_QM_INSPECT_MID_ITEM_INFO T2\r\n"
                + "                         ON T1.DOC_ID = T2.DOC_ID\r\n"
                + "                        AND T1.TEST_ITEM_TYPE = T2.TEST_ITEM_TYPE\r\n"
                + "                        AND T1.DATA_AUTH = T2.DATA_AUTH\r\n"
                + "                      WHERE T2.ID IS NULL\r\n" + "                        AND T1.DOC_ID = ?\r\n"
                + "                        AND T1.DATA_AUTH = ?)";
        ServiceFacade.getDaoSupport().executeSQL(delSubString, new Object[]{docNo, dataAuth});

    }

    /**
     * @Description:删除检验项目调用方法-调整木本信息
     * @Param: docNo d单号
     * @Param: dataAuth 组织机构
     * @Return:
     * @Author: wzy
     * @ChangeLog: 2020- 11-11 wzy 创建方法 updateParentInfo 2021-5-13 yy 获取剩余检验项目不良总数
     */
    public static void updateParentInfo(String docNo, String dataAuth) {
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            String sql = "SELECT SUM\r\n" + "	( COALESCE ( ERROR_QTY, 0 ) ) AS ERROR_QTY,\r\n" + "CASE\r\n"
                    + "		WHEN MAX (  COALESCE ( ERROR_QTY, 0 ) ) = 0 THEN\r\n" + "		'1' ELSE'2' \r\n"
                    + "	END TEST_RESULT,\r\n" + "	ITEM_SN,\r\n" + "	DOC_NO \r\n" + "FROM\r\n"
                    + "	T_QM_INSPECT_ITEM_INFO \r\n" + "WHERE\r\n" + "	DOC_NO = ? \r\n" + "	AND DATA_AUTH = ? \r\n"
                    + "GROUP BY\r\n" + "	DOC_NO,\r\n" + "	ITEM_SN";
            List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{docNo, dataAuth});
            for (Map map : list) {
                sql = "UPDATE T_QM_INSPECT_PARENT_INFO T \r\n" + "SET TEST_RESULT = ?,\r\n" + "ERROR_QTY = ? \r\n"
                        + "WHERE\r\n" + "	T.ITEM_SN = ? AND DOC_NO = ? \r\n" + "	AND DATA_AUTH = ?";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{map.get("TEST_RESULT"),
                        map.get("ERROR_QTY"), map.get("ITEM_SN"), docNo, dataAuth});
            }
        } else {
            String updSql = " MERGE INTO T_QM_INSPECT_PARENT_INFO T "
                    + " USING (select SUM(COALESCE(ERROR_QTY, 0)) AS ERROR_QTY, "
                    + " DECODE(MAX(COALESCE(ERROR_QTY, 0)), '', '1', '0', '1', '2') AS TEST_RESULT, "
                    + " item_sn,DOC_NO " + " from T_QM_INSPECT_ITEM_INFO " + " where DOC_NO = ? "
                    + " AND DATA_AUTH = ? " + " GROUP BY DOC_NO,item_sn) C " + " ON (T.DOC_NO = C.DOC_NO) "
                    + " WHEN MATCHED THEN " + " UPDATE " + " SET T.TEST_RESULT    = C.TEST_RESULT, "
                    + " T.ERROR_QTY = C.ERROR_QTY " + " WHERE T.ITEM_SN = C.ITEM_SN " + " AND T.DATA_AUTH = ? ";
            ServiceFacade.getDaoSupport().executeSQL(updSql, new Object[]{docNo, dataAuth, dataAuth});
        }
    }

    /**
     * @Description: 修改检验单信息
     * @Param: InspectInfo 检验单信息--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-24 wzy 创建方法
     * @ChangeLog: 2020-10-22 zqh 添加送检完成时间 审核人审核时间字段
     */
    public static void editInspectInfo(QmInspectInfo inspectInfo) {

        String sql = " UPDATE T_QM_INSPECT_INFO SET  " + " EDIT_TIME = ? , " + " EDIT_USER = ? , " + " DATA_AUTH = ? , "
                + " ERROR_QTY = ? , " + " REAL_QTY = ?  " + " WHERE  DOC_NO=?  AND DATA_AUTH=?  ";

        ServiceFacade.getDaoSupport().executeSQL(sql,
                new Object[]{inspectInfo.getEditTime(), inspectInfo.getEditUser(), inspectInfo.getDataAuth(),
                        inspectInfo.getErrorQty(), inspectInfo.getRealQty(), inspectInfo.getDocNo(),
                        inspectInfo.getDataAuth()});

    }

    /**
     * @Description: 获取子集Sn
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Param: itemSn 物料SN
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法 2021-8-14lhy添加pgsql
     */
    public static List<Map<String, Object>> getSampleSn(String itemSn, String docNo, String dataAuth) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String sql = "";
        if (dbtype.equals("pg")) {
            sql = "SELECT\r\n" + "	T.ID,\r\n" + "	T.ITEM_SUB_SN,\r\n"
                    + "	decode( to_char ( avg( to_number ( T.TEST_RESULT, '9999999999999999999' ) ), '0' ), '1', '1', '2' ) TEST_RESULT \r\n"
                    + "FROM\r\n" + "	T_QM_INSPECT_ITEM_INFO T \r\n" + "WHERE\r\n" + "	T.ITEM_SN = ? \r\n"
                    + "	AND T.DOC_NO = ? \r\n" + "	AND T.DATA_AUTH = ? \r\n" + "GROUP BY\r\n" + "	T.ITEM_SUB_SN,\r\n"
                    + "	T.ID \r\n" + "ORDER BY\r\n" + "	T.ITEM_SUB_SN";
        } else {
            sql = " SELECT T.ID, T.ITEM_SUB_SN, DECODE(AVG(T.TEST_RESULT), '1', '1', '2') TEST_RESULT "
                    + " FROM T_QM_INSPECT_ITEM_INFO T " + " WHERE T.ITEM_SN = ? AND T.DOC_NO = ? AND T.DATA_AUTH = ? "
                    + " GROUP BY T.ITEM_SUB_SN,T.ID ORDER BY T.ITEM_SUB_SN ";
        }
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{itemSn, docNo, dataAuth});
        return list;
    }

    /**
     * @Description:检验编辑多样本保存 修改检验项目结果信息
     * @Param: InsMidItemInfo 检验项目结果信息表--实体类
     * @Author: ZQH
     * @ChangeLog: 2020-10-14 zqh 创建方法
     */
    public static void editItemInfos(QmInspectItemInfo insItemInfo, String subItemSn) {
        List<Object> list = new ArrayList<Object>();
        StringBuffer sb = new StringBuffer();
        sb.append(" UPDATE T_QM_INSPECT_ITEM_INFO SET  ");
        sb.append(" EDIT_TIME = ? , ");
        list.add(insItemInfo.getEditTime());
        sb.append(" EDIT_USER = ? , ");
        list.add(insItemInfo.getEditUser());
        sb.append(" DATA_AUTH = ? , ");
        list.add(insItemInfo.getDataAuth());
        sb.append(" DEPT_ID = ? , ");
        list.add(insItemInfo.getDeptId());
        sb.append(" DOC_NO = ? , ");
        list.add(insItemInfo.getDocId());
        sb.append(" ITEM_SN = ? , ");
        list.add(insItemInfo.getItemSn());
        sb.append(" ITEM_SUB_SN =?, ");
        list.add(insItemInfo.getItemSubSn());
        sb.append(" TEST_RESULT = ?, ");
        list.add(insItemInfo.getTestResult());
        sb.append(" TEST_TIME =? , ");
        list.add(insItemInfo.getTestTime());
        sb.append(" TEST_WAY =? , ");
        list.add(insItemInfo.getTestWay());
        sb.append(" TEST_USER = ? , ");
        list.add(insItemInfo.getTestUser());
        sb.append(" TEST_VALUE = ? , ");
        if (insItemInfo.getTestValue() == null || "".equals(insItemInfo.getTestValue())) {
            list.add(0);
        } else {
            list.add(insItemInfo.getTestValue());
        }

        sb.append(" TEST_ORDER = ? , ");
        list.add(insItemInfo.getTestOrder());
        sb.append(" MAX_VALUE = ?, ");
        if (insItemInfo.getMaxValue() == null || "".equals(insItemInfo.getMaxValue())) {
            list.add(0);
        } else {
            list.add(insItemInfo.getMaxValue());
        }
        sb.append(" MIN_VALUE = ? , ");

        if (insItemInfo.getMinValue() == null || "".equals(insItemInfo.getMinValue())) {
            list.add(0);
        } else {
            list.add(insItemInfo.getMinValue());
        }
        sb.append(" TEST_CONTENT = ? , ");
        list.add(insItemInfo.getTestContent());
        sb.append(" TEST_DEVICE = ? , ");
        list.add(insItemInfo.getTestDevice());
        sb.append(" TEST_ITEM_NAME = ? , ");
        list.add(insItemInfo.getTestItemName());
        sb.append(" TEST_ITEM_SN = ? , ");
        list.add(insItemInfo.getTestItemSn());
        sb.append(" TEST_ITEM_TYPE = ? , ");
        list.add(insItemInfo.getTestItemType());
        sb.append(" TEST_ORDER = ? , ");
        list.add(insItemInfo.getTestOrder());
        sb.append(" TEST_RANGE = ? , ");
        list.add(insItemInfo.getTestRange());
        sb.append(" TEST_UNIT = ? , ");
        list.add(insItemInfo.getTestUnit());
        sb.append(" ERROR_CODE = ? , ");
        list.add(insItemInfo.getErrorCode());
        sb.append(" ERROR_QTY = ? , ");
        list.add(insItemInfo.getErrorQty());
        sb.append(" MEMO = ?  ");
        list.add(insItemInfo.getMemo());

        sb.append(" WHERE TEST_ITEM_SN=? AND DOC_NO = ? AND DATA_AUTH=? AND ITEM_SUB_SN =? ");
        list.add(insItemInfo.getTestItemSn());
        list.add(insItemInfo.getDocId());
        list.add(insItemInfo.getDataAuth());
        list.add(subItemSn);

        ServiceFacade.getDaoSupport().executeSQL(sb.toString(), list.toArray());
    }

    /**
     * @Description: 获取不良数总数
     * @Param: itemSn 物料sn
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-21 wzy 创建方法
     */
    public static Map<String, Object> getSumErrorQty(String itemSn, String docNo, String dataAuth) {
        String sql = " SELECT SUM(COALESCE(ERROR_QTY,0)) ERROR_QTY " + " FROM T_QM_INSPECT_ITEM_INFO T  "
                + " WHERE  ITEM_SN=? AND T.DOC_NO=? AND T.DATA_AUTH =? ";
        Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql,
                new Object[]{itemSn, docNo, dataAuth});
        return map;
    }

    /**
     * @Description: 获取不良数和检验数
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-21 wzy 创建方法
     */
    public static Map<String, Object> getParentbyItemSn(String docNo, String dataAuth) {
        String sql = "  SELECT COALESCE(SUM(TEST_QTY),0) AS TEST_QTY,COALESCE(SUM(TEST_QTY),0) AS ERROR_QTY "
                + " FROM T_QM_INSPECT_PARENT_INFO T  WHERE T.DOC_NO= ? AND T.DATA_AUTH = ? ";
        Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{docNo, dataAuth});
        return map;
    }

    /**
     * @Description: 获取抽样方案
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-21 wzy 创建方法
     */
    public static List<Map<String, Object>> getSampleInfo(String docNo, String dataAuth) {
        String sql = " SELECT T.ID, TEST_ITEM_TYPE, T2.RE_VALUE, PLAN_QTY, REAL_QTY, T2.ERROR_LEVEL\r\n"
                + "  FROM T_QM_INSPECT_SCHEME_INFO T\r\n" + "  LEFT JOIN T_QM_INSPECT_SCHEME_INFO_SUB T2\r\n"
                + "    ON T.ID = T2.MAIN_ID\r\n" + " WHERE T.DOC_NO = ?\r\n" + "   AND T.DATA_AUTH = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});
        return list;
    }

    /**
     * @Description: 获取不良数总数
     * @Param: itemSn 物料sn
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-21 wzy 创建方法 sr 添加pg判断 2021年8月9日
     */
    public static List<Map<String, Object>> getErrAndType(String docNo, String dataAuth) {
        String sql = "";
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            sql = "SELECT SUM(COALESCE(V.ERROR_QTY,0)) ERROR_QTY, V.TEST_ITEM_TYPE, SUM(COALESCE(V.TEST_QTY,0)) TEST_QTY,ERROR_LEVEL"
                    + " FROM (SELECT A.ERROR_QTY,A.TEST_ITEM_TYPE,   (1 * T.TEST_QTY) AS TEST_QTY,T.ITEM_SN ,A.ERROR_LEVEL"
                    + " FROM (SELECT MAX(COALESCE(T.ERROR_QTY, 0)) ERROR_QTY,"
                    + " T.TEST_ITEM_TYPE,T.DOC_NO,T.ITEM_SN,T.DATA_AUTH ,T2.ERROR_LEVEL  "
                    + " FROM T_QM_INSPECT_ITEM_INFO T "
                    + " LEFT JOIN T_CO_ERROR_CODE T2 ON T2.ERROR_CODE = T.ERROR_CODE "
                    + " AND T2.DATA_AUTH = T.DATA_AUTH " + " WHERE T.DOC_NO =? AND T.DATA_AUTH = ?  "
                    + " GROUP BY T.DOC_NO, T.TEST_ITEM_TYPE, T.ITEM_SN, T.DATA_AUTH,T2.ERROR_LEVEL ) A  "
                    + " LEFT JOIN T_QM_INSPECT_PARENT_INFO T   "
                    + " ON A.DOC_NO = T.DOC_NO AND A.DATA_AUTH = T.DATA_AUTH  " + " AND A.ITEM_SN = T.ITEM_SN ) V  "
                    + " GROUP BY ERROR_LEVEL ,TEST_ITEM_TYPE ORDER BY ERROR_LEVEL DESC";
        } else {
            sql = "SELECT SUM(COALESCE(V.ERROR_QTY,0)) ERROR_QTY, V.TEST_ITEM_TYPE, SUM(COALESCE(V.TEST_QTY,0)) TEST_QTY,ERROR_LEVEL"
                    + " FROM (SELECT A.ERROR_QTY,A.TEST_ITEM_TYPE,   (1 * T.TEST_QTY) AS TEST_QTY,T.ITEM_SN ,A.ERROR_LEVEL"
                    + " FROM (SELECT MAX(COALESCE(T.ERROR_QTY, 0)) ERROR_QTY,"
                    + " T.TEST_ITEM_TYPE,T.DOC_NO,T.ITEM_SN,T.DATA_AUTH ,T2.ERROR_LEVEL  "
                    + " FROM T_QM_INSPECT_ITEM_INFO T "
                    + " LEFT JOIN T_CO_ERROR_CODE T2 ON T2.ERROR_CODE = T.ERROR_CODE "
                    + " AND T2.DATA_AUTH = T.DATA_AUTH " + " WHERE T.DOC_NO =? AND T.DATA_AUTH = ?  "
                    + " GROUP BY T.DOC_NO, T.TEST_ITEM_TYPE, T.ITEM_SN, T.DATA_AUTH,T2.ERROR_LEVEL ) A  "
                    + " LEFT JOIN T_QM_INSPECT_PARENT_INFO T   "
                    + " ON A.DOC_NO = T.DOC_NO AND A.DATA_AUTH = T.DATA_AUTH  " + " AND A.ITEM_SN = T.ITEM_SN ) V  "
                    + " GROUP BY ERROR_LEVEL ,TEST_ITEM_TYPE ORDER BY ERROR_LEVEL DESC";
        }

        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});
        return list;
    }

    /**
     * @Description: 获取实抽数
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-21 wzy 创建方法 sr 添加pg判断 2021年8月9日
     */
    public static List<Map<String, Object>> getRealNum(String docNo, String dataAuth) {

        String sql = "";
        if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            sql = " SELECT  TEST_ITEM_TYPE,SUM(COALESCE(TEST_QTY,0)) TEST_QTY FROM ( "
                    + "SELECT A.TEST_ITEM_TYPE,MAX(COALESCE(T.TEST_QTY,0)) TEST_QTY ,T.ITEM_SN "
                    + "FROM T_QM_INSPECT_ITEM_INFO A " + "left join T_QM_INSPECT_PARENT_INFO T "
                    + "  ON A.DOC_NO = T.DOC_NO " + "AND A.DATA_AUTH = T.DATA_AUTH " + "AND A.ITEM_SN = T.ITEM_SN "
                    + "WHERE T.DOC_NO = ? " + "AND T.DATA_AUTH = ? " + "GROUP BY TEST_ITEM_TYPE,T.ITEM_SN ) V "
                    + "GROUP BY  TEST_ITEM_TYPE ";
        } else {
            sql = " SELECT  TEST_ITEM_TYPE,SUM(COALESCE(TEST_QTY,0)) TEST_QTY FROM ( "
                    + "SELECT A.TEST_ITEM_TYPE,MAX(COALESCE(T.TEST_QTY,0)) TEST_QTY ,T.ITEM_SN "
                    + "FROM T_QM_INSPECT_ITEM_INFO A " + "left join T_QM_INSPECT_PARENT_INFO T "
                    + "  ON A.DOC_NO = T.DOC_NO " + "AND A.DATA_AUTH = T.DATA_AUTH " + "AND A.ITEM_SN = T.ITEM_SN "
                    + "WHERE T.DOC_NO = ? " + "AND T.DATA_AUTH = ? " + "GROUP BY TEST_ITEM_TYPE,T.ITEM_SN ) V "
                    + "GROUP BY  TEST_ITEM_TYPE ";
        }

        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{docNo, dataAuth});
        return list;
    }

    /**
     * @Description:修改抽样方案
     * @Param: docNo d单号
     * @Param: dataAuth 组织机构
     * @Return:
     * @Author: wzy
     * @ChangeLog: 2020- 11-11 wzy 创建方法 editSampleInfo
     */
    public static Map<String, Object> editSampleInfo(String docNo, String dataAuth, String userId) {
        Map<String, Object> reMap = new HashMap<String, Object>();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Double maxErrorQty = 0.0;
        Double maxTestQty = 0.0;
        boolean checkFlag = true;
        String result = "OKO";
        // 获取品质抽样信息
        List<Map<String, Object>> sampleList = InspectionDao.getSampleInfo(docNo, dataAuth);
        // 获取不良数量，根据项目类型分组
        List<Map<String, Object>> itemInfoList = InspectionDao.getErrAndType(docNo, dataAuth);
        List<Map<String, Object>> typeList = InspectionDao.getRealNum(docNo, dataAuth);
        Map<Object, DoubleSummaryStatistics> collectGroupBySex = typeList.stream()
                .collect(Collectors.groupingBy(map -> map.get("TEST_ITEM_TYPE"),
                        Collectors.summarizingDouble(map -> Double.valueOf(map.get("TEST_QTY").toString()))));
        for (Map<String, Object> sampleMap : sampleList) {
            for (Map<String, Object> itemMap : itemInfoList) {
                Map<String, Object> map = new HashMap<String, Object>();
                // 修改抽样方案信息
                QmInspectSchemeInfo insSchemeInfo = new QmInspectSchemeInfo();
                insSchemeInfo.setEditTime(DateKit.currentTime());
                insSchemeInfo.setEditUser(userId);
                insSchemeInfo.setId(StrKit.toString(sampleMap.get("ID")));
                insSchemeInfo.setDataAuth(dataAuth);
                String testResult = null;
                String resultValue = null;
                if (StrKit.toString(sampleMap.get("TEST_ITEM_TYPE"))
                        .equals(StrKit.toString(itemMap.get("TEST_ITEM_TYPE")))
                        && StrKit.toString(sampleMap.get("ERROR_LEVEL"))
                        .equals(StrKit.toString(itemMap.get("ERROR_LEVEL")))) {
                    insSchemeInfo.setErrorQty(NumberKit.toBigDecimal(StrKit.toString(itemMap.get("ERROR_QTY"))));
                    if (Double.valueOf(StrKit.toString(itemMap.get("ERROR_QTY"))) >= Double
                            .valueOf(StrKit.toString(sampleMap.get("RE_VALUE")))) {
                        insSchemeInfo.setTestResult("2");
                        testResult = "2";
                        resultValue = "NG";
                        checkFlag = false;
                    }
                    map.put("errorQty", itemMap.get("ERROR_QTY"));

                    if (collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum() > 0
                            && Double.valueOf(StrKit.toString(sampleMap.get("PLAN_QTY"))) <= collectGroupBySex
                            .get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum()
                            && StrKit.isBlank(testResult)) {
                        insSchemeInfo.setTestResult("1");
                        testResult = "1";
                        resultValue = "OK";
                    } else if (StrKit.isBlank(testResult)) {
                        testResult = "";
                        resultValue = "";
                        insSchemeInfo.setTestResult("");
                    }
                    if (maxTestQty < Double
                            .valueOf(collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum())) {
                        maxTestQty = Double
                                .valueOf(collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum());
                    }
                    if (maxErrorQty < Double.valueOf(itemMap.get("ERROR_QTY").toString())) {
                        maxErrorQty = Double.valueOf(itemMap.get("ERROR_QTY").toString());
                    }
                    map.put("testResult", testResult);
                    map.put("resultValue", resultValue);
                    map.put("ID", sampleMap.get("ID"));
                    map.put("testQty", collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum());
                    insSchemeInfo.setRealQty(NumberKit
                            .toBigDecimal(collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum()));
                    InspectionDao.editInsSchemeInfo(insSchemeInfo);
                    list.add(map);
                } else {
                    int count = 0;
                    for (Map<String, Object> idMap : list) {
                        if (StrKit.toString(sampleMap.get("ID")).equals(StrKit.toString(idMap.get("ID")))) {
                            count++;
                        }
                    }
                    if (count == 0 && StrKit.toString(sampleMap.get("TEST_ITEM_TYPE"))
                            .equals(StrKit.toString(itemMap.get("TEST_ITEM_TYPE")))) {
                        if (collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum() > 0
                                && Double.valueOf(StrKit.toString(sampleMap.get("PLAN_QTY"))) <= collectGroupBySex
                                .get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum()) {
                            insSchemeInfo.setTestResult("1");
                            testResult = "1";
                            resultValue = "OK";
                        } else if (StrKit.isBlank(testResult)) {
                            testResult = "";
                            resultValue = "";
                            insSchemeInfo.setTestResult("");
                        }
                        if (maxTestQty < Double
                                .valueOf((collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum()))) {
                            maxTestQty = Double
                                    .valueOf(collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum());
                        }
                        map.put("testResult", testResult);
                        map.put("resultValue", resultValue);
                        map.put("ID", sampleMap.get("ID"));
                        map.put("testQty", collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum());
                        insSchemeInfo.setRealQty(NumberKit.toBigDecimal(
                                collectGroupBySex.get(itemMap.get("TEST_ITEM_TYPE").toString()).getSum()));
                        InspectionDao.editInsSchemeInfo(insSchemeInfo);
                        list.add(map);
                    }
                }

            }
        }
        reMap.put("list", list);
        reMap.put("maxTestQty", maxTestQty);
        reMap.put("maxErrorQty", maxErrorQty);
        reMap.put("result", result);
        reMap.put("checkFlag", checkFlag);
        return reMap;
    }

    /**
     * @Description: 修改母本信息数据
     * @Param: InsParentInfo 母本信息--实体类
     * @Author: wzy
     * @ChangeLog: 2020-8-21 wzy 创建方法
     */

    public static void editInsSchemeInfo(QmInspectSchemeInfo insSchemeInfo) {
        List<Object> list = new ArrayList<>();
        StringBuffer sb = new StringBuffer(" UPDATE T_QM_INSPECT_SCHEME_INFO SET  ");
        sb.append(" EDIT_TIME = ? ,  ");
        list.add(insSchemeInfo.getEditTime());
        sb.append(" EDIT_USER = ? ,  ");
        list.add(insSchemeInfo.getEditUser());
        sb.append(" DATA_AUTH = ? ,  ");
        list.add(insSchemeInfo.getDataAuth());

        if (StrKit.isNotBlank(insSchemeInfo.getErrorQty())) {
            sb.append(" ERROR_QTY = ?,  ");
            list.add(insSchemeInfo.getErrorQty());
        }
        if (StrKit.isNotBlank(insSchemeInfo.getRealQty())) {
            sb.append(" REAL_QTY = ?,  ");
            list.add(insSchemeInfo.getRealQty());
        }
        sb.append(" TEST_RESULT = ?   ");
        list.add(insSchemeInfo.getTestResult());

        sb.append(" WHERE  ID=?  AND DATA_AUTH=?  ");
        list.add(insSchemeInfo.getId());
        list.add(insSchemeInfo.getDataAuth());

        ServiceFacade.getDaoSupport().executeSQL(sb.toString(), list.toArray());
    }

    /**
     * @Description: 校验单号是否是第一次检验
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-9-16 wzy 创建方法 getInsTestUserByDocNo
     */
    public static int getInsTestUserByDocNo(String docNo, String dataAuth) {
        Map<String, String> map = new HashMap<String, String>();
        String sql = " SELECT 1 " + " FROM T_QM_INSPECT_INFO " + " WHERE DOC_NO=? AND DATA_AUTH=? "
                + " AND TEST_USER IS NOT NULL ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{docNo, dataAuth});
        return count;

    }

    /**
     * @Description: 修改检验单抽样方案信息
     * @Param: docNo 品质单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-28 wzy 创建方法
     * @ChangeLog: 2020-10-22 zqh 添加送检完成时间 审核人审核时间字段
     * @ChangeLog: 2020-10-26 zqh 已审核时 调
     * InspectionDao.editStockInfoByNoWithAudi(docNo, dataAuth); //2020
     * 11 -16 zqh 当设置规则MRB评审生成方式为人工开立时 IsReview 也应该为Y //2021-10-21 cly
     * 增加自动审核自动审核，物料品质、检验状态都正常的情况下物料状态改为在库
     */
    public static Map<String, Object> editInsSchemeInfo(String docNo, String dataAuth, String itemSn, String itemQty,
                                                        String itemCode, String planQty, String autoFlag, String judgeMode, String mrbGenType,
                                                        HttpServletRequest request, String conDoc, String userId) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Map<String, Object> reMap = new HashMap<String, Object>();
        Map<String, Object> parentMap = InspectionDao.getParentbyItemSn(docNo, dataAuth);
        Double maxErrorQty = 0.0;
        Double maxTestQty = 0.0;
        boolean checkFlag = true;
        String result = "OKO";
        /*
         * if(StringUtils.isNotBlank(autoFlag)&& autoFlag.equals("Y")) {
         * List<Map<String, Object>> vrList = CommonMethod.getParameterInfo("QM007",
         * dataAuth); if (vrList.get(0).get("VR_VALUE").toString().equals("1")) { int
         * count=InspectionDao.checkReturnUser(docNo, dataAuth); if (count>0) {
         *
         * result=CommMethod.getText("单号物料SN未还样"); reMap.put("list", list);
         * reMap.put("maxErrorQty", maxErrorQty); reMap.put("maxTestQty", maxTestQty);
         * reMap.put("result",result ); return reMap; } } }
         */
        Map<String, Object> editMap = editSampleInfo(docNo, dataAuth, userId);
        maxErrorQty = Double.valueOf(editMap.get("maxErrorQty").toString());
        maxTestQty = Double.valueOf(editMap.get("maxTestQty").toString());
        result = (String) editMap.get("result");
        list = (List<Map<String, Object>>) editMap.get("list");
        checkFlag = (boolean) editMap.get("checkFlag");
        // 修改检验单信息
        QmInspectInfo inspectInfo = new QmInspectInfo();
        inspectInfo.setDataAuth(dataAuth);
        inspectInfo.setDocNo(docNo);
        inspectInfo.setEditUser(userId);
        inspectInfo.setEditTime(DateKit.currentTime());
        inspectInfo.setErrorQty(NumberKit.toBigDecimal(maxErrorQty));
        inspectInfo.setRealQty(NumberKit.toBigDecimal(maxTestQty));
        inspectInfo.setIsReview("N");

        if (maxTestQty >= Double.valueOf(planQty) && autoFlag.equals("Y") && judgeMode.equals("2")) {
            /*
             * inspectInfo.setStatus("5");
             * inspectInfo.setTestEndTime(DateUtil.getCurDate());
             * inspectInfo.setAuditTime(DateUtil.getCurDate());
             * inspectInfo.setAuditUser(CommMethod.getSessionUser().getId());
             * InspectionDao.editStockInfoByNoWithAudi(docNo, dataAuth);
             */
        } else if (maxTestQty >= Double.valueOf(planQty)) {
            inspectInfo.setStatus("4");
            inspectInfo.setTestEndTime(DateKit.currentTime());
        } else {
            inspectInfo.setStatus("3");
            inspectInfo.setTestEndTime(null);
        }
        String testResult = null;
        if (judgeMode.equals("2") && !checkFlag && maxTestQty >= Double.valueOf(planQty)) {
            testResult = "2";
            inspectInfo.setTestResult("2");
        } else if (judgeMode.equals("2") && checkFlag && maxTestQty >= Double.valueOf(planQty)) {
            inspectInfo.setTestResult("1");
            testResult = "1";
        }
        if (InspectionDao.getInsTestUserByDocNo(docNo, dataAuth) < 1) {
            inspectInfo.setTestStartTime(DateKit.currentTime());
            inspectInfo.setTestUser(userId);
        }

        /*
         * if (mrbGenType.equals("1") && judgeMode.equals("2") && maxTestQty >=
         * StringUtils.toDouble(planQty) && testResult.equals("2") &&
         * autoFlag.equals("Y")) { int count =
         * BussMRBConfig.selMrbInfoByItemCode(itemCode, dataAuth); if (count > 0) {
         * inspectInfo.setIsReview("Y"); GetSnService gss = new GetSnService(); String
         * createId = StringUtils.toString(CommMethod.getSessionUser().getId()); String
         * mrbDocNo = gss.getMRBDocNum("", "", createId, dataAuth);// 获取MRB单据号 if
         * (mrbDocNo.indexOf("NG") != -1) { CommMethod.setFormTokenToSession(request);
         * result = CommMethod.getText(mrbDocNo); reMap.put("list", null);
         * reMap.put("maxErrorQty", 0.0); reMap.put("maxTestQty", 0.0);
         * reMap.put("result", result); return reMap; } ModelMRBInfo modelMRBInfo = new
         * ModelMRBInfo(); modelMRBInfo.setDataAuth(dataAuth);
         * modelMRBInfo.setQmDocNo(docNo); modelMRBInfo.setDocNo(mrbDocNo);
         * modelMRBInfo.setId(StringUtils.getUUID()); modelMRBInfo.setStatus("0");
         * modelMRBInfo.setDocSource("2");
         * modelMRBInfo.setUserId(CommMethod.getSessionUser().getId());
         * modelMRBInfo.setUserName(CommMethod.getSessionUser().getName());
         * BussMRBInfo.saveMRBInfo(modelMRBInfo);
         *
         * String sqlForItemCode =
         * "select t.Item_Code as itemCode from T_QM_MRB_ITEM t where status=1";
         * List<Map<String, Object>> listForItemCode =
         * modelService.listDataSql(sqlForItemCode, new Object[] {});
         *
         * // for (int j = 0; j < listForItemCode.size(); j++) { // Object
         * itemCodeForAudit = listForItemCode.get(j).get("ITEMCODE"); // if
         * (itemCodeForAudit != null) { // if
         * (itemCodeForAudit.toString().equals(itemCodes)) { List<Map<String, Object>>
         * defaultAuditUser = BussMRBConfig.getAuditUser(modelMRBInfo.getDataAuth());
         * for (int k = 0; k < defaultAuditUser.size(); k++) { String uid =
         * StringUtils.getUUID(); ModelMRBAuditInfo modelMRBAuditInfo = new
         * ModelMRBAuditInfo(uid, modelMRBInfo.getDataAuth(),
         * CommMethod.getSessionUser().getId(), CommMethod.getSessionUser().getName(),
         * modelMRBInfo.getId(), defaultAuditUser.get(k).get("USER_ID").toString(),
         * null, null);// 新增 BussMRBInfo.saveMRBAuditUser(modelMRBAuditInfo); } // } //
         * } // } } else { inspectInfo.setIsReview("N"); }
         *
         * } else if (judgeMode.equals("2") && maxTestQty >=
         * StringUtils.toDouble(planQty) && testResult.equals("1") &&
         * autoFlag.equals("Y")) { // 2020 11 -16 zqh 当设置规则MRB评审生成方式为人工开立时 IsReview
         * 也应该为Y //人工开立MRB时，在开立的时候设置状态 //inspectInfo.setIsReview("Y");
         * BussMRBInfo.editInspectionparent(docNo, dataAuth, "1",
         * CommMethod.getSessionUser().getId()); result =
         * InspectionDao.automaticAuditwhithMrb(docNo, dataAuth,
         * CommMethod.getSessionUser().getId(), request);
         *
         * } else { // 2020 11 -16 zqh 当设置规则MRB评审生成方式为人工开立时 IsReview 也应该为Y
         * //人工开立MRB时，在开立的时候设置状态 //inspectInfo.setIsReview("Y"); }
         */

        InspectionDao.editInspectInfo(inspectInfo);
        /*
         * if (maxTestQty >= StringUtils.toDouble(planQty) && autoFlag.equals("Y") &&
         * judgeMode.equals("2")) { int count = InspectionDao.getRecheckByDocNo(conDoc,
         * dataAuth); if (count > 0) { InspectionDao.editStockInfoByNo(docNo, dataAuth);
         * } Map<String, Object> map = InspectionDao.selInsInfoByCode(docNo, dataAuth);
         * List<Map<String, Object>> gradeList = InspectionDao.selGradeByGrade(
         * StringUtils.isBlank(map.get("INSEPCT_GRADE")) ? "" :
         * StringUtils.toString(map.get("INSEPCT_GRADE")), dataAuth,
         * StringUtils.toString(map.get("TEST_STEP")),
         * StringUtils.isBlank(map.get("SUPPLIER_CODE")) ? "" :
         * StringUtils.toString(map.get("SUPPLIER_CODE")),
         * StringUtils.toString(map.get("ITEM_CODE")),
         * StringUtils.isBlank(map.get("CUST_CODE")) ? "" :
         * StringUtils.toString(map.get("CUST_CODE"))); InsGradeInfo insGradeInfo = new
         * InsGradeInfo();
         * insGradeInfo.setItemCode(StringUtils.toString(map.get("ITEM_CODE")));
         * insGradeInfo.setDataAuth(dataAuth);
         * insGradeInfo.setTestStep(StringUtils.toString(map.get("TEST_STEP")));
         * insGradeInfo.setCustCode(StringUtils.toString(map.get("CUST_CODE")));
         * insGradeInfo.setSupplierCode(StringUtils.toString(map.get("SUPPLIER_CODE")));
         * insGradeInfo.setStatus(1);
         * insGradeInfo.setInsepctGrade(StringUtils.isBlank(map.get("INSEPCT_GRADE")) ?
         * "" : StringUtils.toString(map.get("INSEPCT_GRADE")));
         * insGradeInfo.setTestResult(StringUtils.toString(map.get("TEST_RESULT")));
         * insGradeInfo.setDeptId(dataAuth); if (null != gradeList && gradeList.size() >
         * 0) { gradeList =
         * InspectionDao.selInsGradeByGrade(StringUtils.toString(map.get("TEST_RESULT"))
         * , StringUtils.isBlank(map.get("INSEPCT_GRADE")) ? "" :
         * StringUtils.toString(map.get("INSEPCT_GRADE")), dataAuth,
         * StringUtils.toString(map.get("TEST_STEP")),
         * StringUtils.isBlank(map.get("SUPPLIER_CODE")) ? "" :
         * StringUtils.toString(map.get("SUPPLIER_CODE")),
         * StringUtils.toString(map.get("ITEM_CODE")),
         * StringUtils.isBlank(map.get("CUST_CODE")) ? "" :
         * StringUtils.toString(map.get("CUST_CODE")));
         *
         * if (null != gradeList && gradeList.size() > 0) {
         * insGradeInfo.setEditTime(DateUtil.getCurDate());
         * insGradeInfo.setEditUser(CommMethod.getSessionUser().getId());
         * insGradeInfo.setId(StringUtils.toString(gradeList.get(0).get("ID")));
         * insGradeInfo.setLotQty(StringUtils.toInteger(gradeList.get(0).get("LOT_QTY"))
         * + 1);
         *
         * InspectionDao.editInsGrade(insGradeInfo); } else {
         * insGradeInfo.setCreateTime(DateUtil.getCurDate());
         * insGradeInfo.setCreateUser(CommMethod.getSessionUser().getId());
         * insGradeInfo.setId(StringUtils.getUUID()); insGradeInfo.setLotQty(1);
         * InspectionDao.addInsGrade(insGradeInfo); } } /* else {
         * InspectionDao.updataInsGrade(insGradeInfo);
         * insGradeInfo.setCreateTime(DateUtil.getCurDate());
         * insGradeInfo.setCreateUser(CommMethod.getSessionUser().getId());
         * insGradeInfo.setId(StringUtils.getUUID()); insGradeInfo.setLotQty(1);
         * InspectionDao.addInsGrade(insGradeInfo);
         *
         * }
         */

        /*
         * count = InspectionDao.getDocHandoverFlag(conDoc, dataAuth); if (count > 0) {
         * // 修改库存状态 InspectionDao.editStockStatusByNo(docNo, dataAuth); } result =
         * "OK";
         *
         * }
         */
        // 查询样本信息信息数据。传回前台.
        // InspectionDao.insertSnLog(docNo, dataAuth, itemSn, itemQty, itemCode, "检验编辑",
        // "DJ26");
        reMap.put("list", list);
        reMap.put("maxErrorQty", maxErrorQty);
        reMap.put("maxTestQty", maxTestQty);
        reMap.put("result", result);
        return reMap;
    }

    /**
     * @Description: 生成其他出库单(MRB评审)
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: userId 用户id
     * @Param: modelAction modelAction
     * @Param: request HttpServletRequest
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     * @ChangeLog: 2020-10-20 zqh 修改插入日志传参
     */
    public static String automaticAuditwhithMrb(String docNo, String dataAuth, String userId,
                                                HttpServletRequest request, String docId) {

        List<Map<String, Object>> vrList = CommonMethod.getParameterInfo("QM007", dataAuth);
        editStockInfoByNoWithAudi(docId, dataAuth);

        String connectDoc;
        String testStep;
        String testResult;
        String whCode;
        String itemCode;
        String reviewResult;
        QmInspectInfo map = InspectionDao.selInsInfoByDocId(docId);

        testStep = map.getTestStep();
        testResult = map.getTestResult();
        reviewResult = map.getReviewResult();
        connectDoc = map.getConnectDoc();
        itemCode = map.getItemCodeId();
        Map<String, Object> whMap = InspectionDao.selWhCodeBySn(connectDoc, itemCode, dataAuth);
        if (null != whMap && whMap.size() > 0) {
            whCode = StrKit.toString(whMap.get("WH_CODE"));
        } else {
            whCode = "";
        }
        QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
        insParentInfo.setDataAuth(dataAuth);
        insParentInfo.setDocId(docId);
        insParentInfo.setTestStatus("1");
        insParentInfo.setTestResult(testResult);
        insParentInfo.setEditTime(DateKit.currentTime());
        insParentInfo.setEditUser(userId);
        if ("2".equals(testStep) || "4".equals(testStep)) {
            InspectionDao.editParentByResult(insParentInfo);
        } else {
            Map<String, Object> OperMap = CommonMethod.getOperateTypeByDocNo(docNo, dataAuth);
            List<Map<String, Object>> selList = InspectionDao.selInsParentByNo(docId, dataAuth);

            if (null != selList && selList.size() > 0) {

                GetSnService gss = new GetSnService();
                String docNo1 = gss.getSnForDocNum("DJ14", "", userId, dataAuth);
                if (docNo1.indexOf("NG") != -1) {
//					CommMethod.setFormTokenToSession(request);
//					return CommMethod.getText(docNo1);
//					return docNo1;

                }
                WmsOutstockDoc doc = new WmsOutstockDoc();
                String outstockDocId = IdKit.fastSimpleUUID();
                doc.setId(outstockDocId);
                doc.setDataAuth(dataAuth);
                doc.setDocSource("2");
                doc.setDocNo(docNo1);
                doc.setDocType("DJ14");
                doc.setCreateUser(userId);
                doc.setDocStatus("3");
                doc.setCloseEmp(userId);
                doc.setIsUploadErp("N");
                doc.setIsRelease("N");
                doc.setIsUrgent("N");
                doc.setCloseTime(DateKit.currentTime());
                doc.setOutstockDate(DateKit.currentTime());
                BussOutStock.saveOtherOutStock(doc);
                WmsOutstockItem item = new WmsOutstockItem();
                String itemId = IdKit.fastSimpleUUID();
                item.setId(itemId);
                item.setDocNo(docNo1);
                item.setStatus("3");
                item.setDataAuth(dataAuth);
                item.setItemSeq(new BigDecimal(1));
                item.setItemCode(itemCode);
                item.setItemCodeId(itemCode);
                List<Map<String, Object>> sumLossList = InspectionDao.selSumLossQty(docId, dataAuth);
                item.setPlanQty(StrKit.isBlankIfStr(sumLossList.get(0).get("LOSS_QTY")) ? null
                        : new BigDecimal(sumLossList.get(0).get("LOSS_QTY").toString()));
                item.setOutQty(StrKit.isBlankIfStr(sumLossList.get(0).get("LOSS_QTY")) ? null
                        : new BigDecimal(sumLossList.get(0).get("LOSS_QTY").toString()));
                item.setConnectDoc(connectDoc);
                item.setWhId(whCode);
                item.setCreateUser(userId);
                item.setOutstockDocId(outstockDocId);
                BussOutStock.saveOtherOutStockItem(item);

                for (int i = 0; i < selList.size(); i++) {
                    if (vrList.get(0).get("VR_VALUE").toString().equals("0")) {
                        InspectionDao.editStockInfoBySn(selList.get(i).get("LOSS_QTY").toString(),
                                selList.get(i).get("ITEM_SN").toString(), dataAuth);
                    }
                    insertSnLog(docNo, dataAuth, selList.get(i).get("ITEM_SN").toString(),
                            selList.get(i).get("LOSS_QTY").toString(), itemCode, "检验审核", "DJ14", userId);
                    WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                    outstockDetail.setDataAuth(dataAuth);
                    outstockDetail.setDocNo(docNo1);
                    outstockDetail.setId(IdKit.fastSimpleUUID());
                    outstockDetail.setItemId(itemId);
                    outstockDetail.setItemSn(selList.get(i).get("ITEM_SN").toString());
                    outstockDetail.setWhId(whCode);
                    outstockDetail.setItemCode(itemCode);
                    outstockDetail.setItemCodeId(itemCode);
                    outstockDetail.setItemLot(selList.get(i).get("ITEM_LOT").toString());
                    outstockDetail.setItemQty(new BigDecimal(selList.get(i).get("LOSS_QTY").toString()));
                    BussOutStock.saveDetailItem(outstockDetail);

                }
            }

        }

        return "OK";
    }

    public static void automaticAudit(String docNo, String dataAuth, String userId, String deptId, boolean isReject,
                                      String docId, String supplierId) {
        String whCode;
        QmInspectInfo map = InspectionDao.selInsInfoByCode(docNo, dataAuth);
//		String testStep = map.getTestStep();
//		String testResult = map.getTestResult();
//		String reviewResult = map.getReviewResult();
        String connectDoc = map.getConnectDoc();
        String itemCode = map.getItemCodeId();
        Map<String, Object> whMap = InspectionDao.selWhCodeBySn(connectDoc, itemCode, dataAuth);

        if (null != whMap && whMap.size() > 0) {
            whCode = StrKit.toString(whMap.get("WH_CODE"));
        } else {
            whCode = "";
        }

        GetSnService gss = new GetSnService();
        List<Map<String, Object>> selList = new ArrayList<Map<String, Object>>();
        if (isReject) {
            selList = InspectionDao.selInsItemSnByNo(docId, dataAuth, "", "", "");
        } else {
            selList = InspectionDao.selInsItemSnByNo(docId, dataAuth, "", "0", "2");
        }
        // 若是复检单 不生成采购退料单 2020- 10-30 zqh
        int count = InspectionDao.getRecheckByDocNo(connectDoc, dataAuth);
        if (count == 0) {

            String docNo1 = gss.getSnForDocNum("DJ13", "", userId, dataAuth);
            if (docNo1.indexOf("NG") != -1) {
                // CommMethod.setFormTokenToSession(request);
            }
            editStockInfoByNo(docId, dataAuth);
            WmsOutstockDoc doc = new WmsOutstockDoc();
            String outDocId = IdKit.fastSimpleUUID();
            doc.setId(outDocId);
            doc.setDataAuth(dataAuth);
            doc.setDocSource("2");
            doc.setDocNo(docNo1);
            doc.setDocType("DJ13");
            doc.setCreateUser(userId);
            doc.setCreateTime(DateKit.currentTime());
            doc.setDocStatus("3");
            doc.setCloseEmp(userId);
            doc.setIsUploadErp("N");
            doc.setIsRelease("N");
            doc.setIsUrgent("N");
            doc.setPlanOutstockDate(DateKit.currentTime());
            doc.setOutstockDate(DateKit.currentTime());
            doc.setCloseTime(DateKit.currentTime());
            doc.setSupplierId(supplierId);
            BussOutStock.saveOtherOutStock(doc);
            WmsOutstockItem item = new WmsOutstockItem();
            String itemId = IdKit.fastSimpleUUID();
            item.setId(itemId);
            item.setDocNo(docNo1);
            item.setDataAuth(dataAuth);
            item.setItemCode(itemCode);
            item.setItemCodeId(itemCode);
            item.setOutstockDocId(outDocId);
            item.setConnectDoc(connectDoc);
            BigDecimal lossqty = new BigDecimal(0);
            // 详情表 计划数和出库数减去损耗数 2020-10-23 zqh
            for (int i = 0; i < selList.size(); i++) {
                if (null != selList.get(i).get("LOSS_QTY")) {
                    lossqty = lossqty.add(new BigDecimal(selList.get(i).get("LOSS_QTY").toString()));
                }
            }

            item.setPlanQty(NumberKit.sub(map.getSendQty(), lossqty));
            item.setOutQty(NumberKit.sub(map.getSendQty(), lossqty));
            item.setHandoverQty(NumberKit.sub(map.getSendQty(), lossqty));
            item.setRequestQty(NumberKit.sub(map.getSendQty(), lossqty));
            item.setWhId(whCode);
            item.setItemSeq(NumberKit.toBigDecimal(1));
            item.setStatus("3");
            item.setCreateUser(userId);
            item.setCreateTime(DateKit.currentTime());
            // 品质关联单号=采购入库单 此时退料单的关联单为入库单的关联单 2020-10-30 zqh
            List<Map<String, Object>> list = getReceiveDocInfo(connectDoc, itemCode, dataAuth);
            if (list.size() > 0) {
                item.setConnectDoc(list.get(0).get("CONNECT_DOC") + "");
            }
            BussOutStock.saveOtherOutStockItem(item);
            for (int i = 0; i < selList.size(); i++) {
                insertSnLog(docNo, dataAuth, selList.get(i).get("ITEM_SN").toString(),
                        selList.get(i).get("ITEM_QTY").toString(), itemCode, "品质单批退", "DJ13", userId);
                WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                outstockDetail.setDataAuth(dataAuth);
                outstockDetail.setDocNo(docNo1);
                outstockDetail.setId(IdKit.fastSimpleUUID());
                outstockDetail.setItemId(itemId);
                outstockDetail.setItemSn(selList.get(i).get("ITEM_SN").toString());
                outstockDetail.setWhId(whCode);
                outstockDetail.setItemCode(itemCode);
                outstockDetail.setItemCodeId(itemCode);
                outstockDetail.setItemLot("1");
                outstockDetail.setHandoverEmp(userId);
                outstockDetail.setHandoverTime(DateKit.currentTime());
                double newnum = 0;
                if (StrKit.isNotBlank(selList.get(i).get("LOSS_QTY"))) {
                    newnum = Double.valueOf(selList.get(i).get("ITEM_QTY").toString())
                            - Double.valueOf(selList.get(i).get("LOSS_QTY").toString());// 减去损耗数
                } else {
                    newnum = Double.valueOf(selList.get(i).get("ITEM_QTY").toString());
                }

                outstockDetail.setItemQty(NumberKit.toBigDecimal(newnum));
                BussOutStock.saveDetailItem(outstockDetail);

                // 2024/07/23 lj #38674 确定sn加组织机构的唯一性，且日志表只保存最新记录，更改addStockInfoHistory和delStockInfoBySn的执行顺序
                delStockInfoBySn(selList.get(i).get("ITEM_SN").toString(), dataAuth);// 移除库存表信息
                addStockInfoHistory("品质单批退", selList.get(i).get("ITEM_SN").toString(), dataAuth, userId, deptId);


            }
        }
    }

    /**
     * @Description: 生成其他出库单(批退拒收有损耗时)
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: userId 用户id
     * @Param: modelAction modelAction
     * @Param: request HttpServletRequest
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     * @ChangeLog: 2020-10-20 zqh 修改插入日志传参
     */
    public static String automaticAuditOther(String docNo, String dataAuth, String userId, HttpServletRequest request,
                                             String docId, String supplierId) {
        List<Map<String, Object>> vrList = CommonMethod.getParameterInfo("QM007", dataAuth);

        String connectDoc;
        String testStep;
        String testResult;
        String whCode;
        String itemCode;
        String reviewResult;
        QmInspectInfo map = InspectionDao.selInsInfoByCode(docNo, dataAuth);
        testStep = map.getTestStep();
        testResult = map.getTestResult();
        reviewResult = map.getReviewResult();
        connectDoc = map.getConnectDoc();
        itemCode = map.getItemCodeId();

        Map<String, Object> whMap = InspectionDao.selWhCodeBySn(connectDoc, map.getItemCodeId(), dataAuth);
        if (null != whMap && whMap.size() > 0) {
            whCode = StrKit.toString(whMap.get("WH_CODE"));
        } else {
            whCode = "";
        }
        String aaa = "aaa";
        try {
            List<Map<String, Object>> selList = InspectionDao.selInsParentByNo(docId, dataAuth);
            if (null != selList && selList.size() > 0) {
                GetSnService gss = new GetSnService();
                String docNo1 = gss.getSnForDocNum("DJ14", "", userId, dataAuth);
                if (docNo1.indexOf("NG") != -1) {
//				CommMethod.setFormTokenToSession(request);
//				return CommMethod.getText(docNo1);
                    return docNo1;
                }
                aaa = "bbb";
                WmsOutstockDoc doc = new WmsOutstockDoc();
                String outDocId = IdKit.fastSimpleUUID();
                doc.setId(outDocId);
                doc.setDataAuth(dataAuth);
                doc.setDocSource("2");
                doc.setDocNo(docNo1);
                doc.setDocType("DJ14");
                doc.setCreateUser(userId);
                doc.setCreateTime(DateKit.currentTime());
                doc.setDocStatus("3");
                doc.setCloseEmp(userId);
                doc.setIsUploadErp("N");
                doc.setIsRelease("N");
                doc.setIsUrgent("N");
                doc.setCloseTime(DateKit.currentTime());
                doc.setOutstockDate(DateKit.currentTime());
                doc.setSupplierId(supplierId);
                BussOutStock.saveOtherOutStock(doc);
                aaa = "ccc";
                WmsOutstockItem item = new WmsOutstockItem();
                String itemId = IdKit.fastSimpleUUID();
                item.setId(itemId);
                item.setDocNo(docNo1);
                item.setStatus("3");
                item.setDataAuth(dataAuth);
                item.setItemSeq(new BigDecimal(1));
                item.setItemCode(itemCode);
                item.setItemCodeId(itemCode);
                List<Map<String, Object>> sumLossList = InspectionDao.selSumLossQty(docId, dataAuth);
                item.setPlanQty(sumLossList.get(0).get("LOSS_QTY") == null ? null
                        : NumberKit.toBigDecimal(sumLossList.get(0).get("LOSS_QTY").toString()));
                item.setOutQty(sumLossList.get(0).get("LOSS_QTY") == null ? null
                        : NumberKit.toBigDecimal(sumLossList.get(0).get("LOSS_QTY").toString()));
                item.setConnectDoc(connectDoc);
                item.setWhId(whCode);
                item.setCreateUser(userId);
                item.setCreateTime(DateKit.currentTime());
                item.setOutstockDocId(outDocId);
                aaa = "ddd";
                BussOutStock.saveOtherOutStockItem(item);
                for (int i = 0; i < selList.size(); i++) {
                    if (vrList.get(0).get("VR_VALUE").toString().equals("0")) {
                        InspectionDao.editStockInfoBySn(
                                selList.get(i).get("LOSS_QTY") == null ? "0"
                                        : selList.get(i).get("LOSS_QTY").toString(),
                                selList.get(i).get("ITEM_SN").toString(), dataAuth);
                    }
                    aaa = "eee";
                    insertSnLog(docNo, dataAuth, selList.get(i).get("ITEM_SN").toString(),
                            selList.get(i).get("LOSS_QTY") == null ? null : selList.get(i).get("LOSS_QTY").toString(),
                            itemCode, "检验审核", "DJ14", userId);
                    WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                    outstockDetail.setDataAuth(dataAuth);
                    outstockDetail.setDocNo(docNo1);
                    outstockDetail.setId(IdKit.fastSimpleUUID());
                    outstockDetail.setItemId(itemId);
                    outstockDetail.setItemSn(selList.get(i).get("ITEM_SN").toString());
                    outstockDetail.setWhId(whCode);
                    outstockDetail.setItemCode(itemCode);
                    outstockDetail.setItemCodeId(itemCode);
                    outstockDetail.setItemLot(StrKit.toString(selList.get(i).get("ITEM_LOT")));
                    outstockDetail.setItemQty(selList.get(i).get("LOSS_QTY") == null ? null
                            : NumberKit.toBigDecimal(selList.get(i).get("LOSS_QTY").toString()));
                    BussOutStock.saveDetailItem(outstockDetail);
                    aaa = "fff";
                }
            }
        } catch (Exception e) {
            // 事务回滚
            return "NG" + e.toString() + "  " + aaa;
        }
        return "OK" + aaa;
    }

    /**
     * @Description: 生成其他出库单(批退拒收有损耗时)
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: userId 用户id
     * @Param: modelAction modelAction
     * @Param: request HttpServletRequest
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     * @ChangeLog: 2020-10-20 zqh 修改插入日志传参
     */
    public static String automaticAuditOther2(String docNo, String dataAuth, String userId, HttpServletRequest request,
                                              String docId, String supplierId) {
        List<Map<String, Object>> vrList = CommonMethod.getParameterInfo("QM007", dataAuth);

        String connectDoc;
        String testStep;
        String testResult;
        String whCode;
        String itemCode;
        String reviewResult;
        String aaa = "AAA";
        try {
            QmInspectInfo map = InspectionDao.selInsInfoByCode(docNo, dataAuth);
            testStep = map.getTestStep();
            testResult = map.getTestResult();
            reviewResult = map.getReviewResult();
            connectDoc = map.getConnectDoc();
            itemCode = map.getItemCodeId();
            Map<String, Object> whMap = InspectionDao.selWhCodeBySn(connectDoc, map.getItemCodeId(), dataAuth);
            if (null != whMap && whMap.size() > 0) {
                whCode = StrKit.toString(whMap.get("WH_CODE"));
            } else {
                whCode = "";
            }
            List<Map<String, Object>> selList = InspectionDao.selInsItemSnByNo(docId, dataAuth, "", "", "");
            if (null != selList && selList.size() > 0) {
                GetSnService gss = new GetSnService();
                String docNo1 = gss.getSnForDocNum("DJ14", "", userId, dataAuth);
                if (docNo1.indexOf("NG") != -1) {
//				CommMethod.setFormTokenToSession(request);
//				return CommMethod.getText(docNo1);
                    return docNo1;
                }
                aaa = "BBB";
                WmsOutstockDoc doc = new WmsOutstockDoc();
                String outDocId = IdKit.fastSimpleUUID();
                doc.setId(outDocId);
                doc.setDataAuth(dataAuth);
                doc.setDocSource("2");
                doc.setDocNo(docNo1);
                doc.setDocType("DJ14");
                doc.setCreateUser(userId);
                doc.setCreateTime(DateKit.currentTime());
                doc.setDocStatus("3");
                doc.setCloseEmp(userId);
                doc.setIsUploadErp("N");
                doc.setIsRelease("N");
                doc.setIsUrgent("N");
                doc.setCloseTime(DateKit.currentTime());
                doc.setOutstockDate(DateKit.currentTime());
                doc.setSupplierId(supplierId);
                BussOutStock.saveOtherOutStock(doc);
                aaa = "CCC";
                WmsOutstockItem item = new WmsOutstockItem();
                String itemId = IdKit.fastSimpleUUID();
                item.setId(itemId);
                item.setDocNo(docNo1);
                item.setStatus("3");
                item.setDataAuth(dataAuth);
                item.setItemSeq(new BigDecimal(1));
                item.setItemCode(itemCode);
                item.setItemCodeId(itemCode);
                item.setPlanQty(map.getSendQty() == null ? null : NumberKit.toBigDecimal(map.getSendQty().toString()));
                item.setOutQty(map.getSendQty() == null ? null : NumberKit.toBigDecimal(map.getSendQty().toString()));
                item.setConnectDoc(connectDoc);
                item.setWhId(whCode);
                item.setCreateUser(userId);
                item.setCreateTime(DateKit.currentTime());
                item.setOutstockDocId(outDocId);
                aaa = "DDD";
                BussOutStock.saveOtherOutStockItem(item);
                for (int i = 0; i < selList.size(); i++) {
                    insertSnLog(docNo, dataAuth, selList.get(i).get("ITEM_SN").toString(),
                            selList.get(i).get("ITEM_QTY") == null ? null : selList.get(i).get("ITEM_QTY").toString(),
                            itemCode, "检验审核", "DJ14", userId);
                    aaa = "FFF";
                    WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                    outstockDetail.setDataAuth(dataAuth);
                    outstockDetail.setDocNo(docNo1);
                    outstockDetail.setId(IdKit.fastSimpleUUID());
                    outstockDetail.setItemId(itemId);
                    outstockDetail.setItemSn(selList.get(i).get("ITEM_SN").toString());
                    outstockDetail.setWhId(whCode);
                    outstockDetail.setItemCode(itemCode);
                    outstockDetail.setItemCodeId(itemCode);
                    outstockDetail.setItemLot(StrKit.toString(selList.get(i).get("ITEM_LOT")));
                    outstockDetail.setItemQty(selList.get(i).get("ITEM_QTY") == null ? null
                            : NumberKit.toBigDecimal(selList.get(i).get("ITEM_QTY").toString()));
                    BussOutStock.saveDetailItem(outstockDetail);
                    aaa = "EEE";
                }
            }
        } catch (Exception e) {
            // 事务回滚
            return "NG" + e.toString() + "  " + aaa;
        }
        return "OK" + aaa;
    }

    /**
     * @Description: 生成其他出库单(筛选时)
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: userId 用户id
     * @Param: modelAction modelAction
     * @Param: request HttpServletRequest
     * @Author: wzy
     * @ChangeLog: 2020-9-4 wzy 创建方法
     * @ChangeLog: 2020-10-20 zqh 修改插入日志传参
     */
    public static String automaticAuditOther(String docNo, String dataAuth, String userId, String docId) {
        List<Map<String, Object>> vrList = CommonMethod.getParameterInfo("QM007", dataAuth);

        String connectDoc;
        String testStep;
        String testResult;
        String whCode;
        String itemCode;
        String reviewResult;
        QmInspectInfo map = InspectionDao.selInsInfoByCode(docNo, dataAuth);
        testStep = map.getTestStep();
        testResult = map.getTestResult();
        reviewResult = map.getReviewResult();
        connectDoc = map.getConnectDoc();
        itemCode = map.getItemCodeId();

        Map<String, Object> whMap = InspectionDao.selWhCodeBySn(connectDoc, map.getItemCodeId(), dataAuth);
        if (null != whMap && whMap.size() > 0) {
            whCode = StrKit.toString(whMap.get("WH_CODE"));
        } else {
            whCode = "";
        }
        String aaa = "000";
        try {
            List<Map<String, Object>> selList = InspectionDao.getRejectItemList(docId, dataAuth);
            if (null != selList && selList.size() > 0) {
                GetSnService gss = new GetSnService();
                String docNo1 = gss.getSnForDocNum("DJ14", "", userId, dataAuth);
                if (docNo1.indexOf("NG") != -1) {
//				CommMethod.setFormTokenToSession(request);
//				return CommMethod.getText(docNo1);
                    return docNo1;
                }
                aaa = "111";
                WmsOutstockDoc doc = new WmsOutstockDoc();
                String outDocId = IdKit.fastSimpleUUID();
                doc.setId(outDocId);
                doc.setDataAuth(dataAuth);
                doc.setDocSource("2");
                doc.setDocNo(docNo1);
                doc.setDocType("DJ14");
                doc.setCreateUser(userId);
                doc.setCreateTime(DateKit.currentTime());
                doc.setDocStatus("3");
                doc.setCloseEmp(userId);
                doc.setIsUploadErp("N");
                doc.setIsRelease("N");
                doc.setIsUrgent("N");
                doc.setCloseTime(DateKit.currentTime());
                doc.setOutstockDate(DateKit.currentTime());
                BussOutStock.saveOtherOutStock(doc);
                aaa = "222";
                WmsOutstockItem item = new WmsOutstockItem();
                String itemId = IdKit.fastSimpleUUID();
                item.setId(itemId);
                item.setDocNo(docNo1);
                item.setStatus("3");
                item.setDataAuth(dataAuth);
                item.setItemSeq(new BigDecimal(1));
                item.setItemCode(itemCode);
                item.setItemCodeId(itemCode);
                aaa = "333";
                List<Map<String, Object>> sumLossList = InspectionDao.selSumLossQty(docId, dataAuth);
                item.setPlanQty(map.getSendQty() == null ? null : NumberKit.toBigDecimal(map.getSendQty().toString()));
                item.setOutQty(map.getSendQty() == null ? null : NumberKit.toBigDecimal(map.getSendQty().toString()));
                item.setConnectDoc(connectDoc);
                item.setWhId(whCode);
                item.setCreateUser(userId);
                item.setCreateTime(DateKit.currentTime());
                item.setOutstockDocId(outDocId);
                BussOutStock.saveOtherOutStockItem(item);
                aaa = "444";
                for (int i = 0; i < selList.size(); i++) {
                    /*
                     * if (vrList != null && vrList.size() > 0 &&
                     * vrList.get(0).get("VR_VALUE").toString().equals("0")) {
                     * InspectionDao.editStockInfoBySn( selList.get(i).get("LOSS_QTY") == null ? "0"
                     * : selList.get(i).get("LOSS_QTY").toString(),
                     * selList.get(i).get("ITEM_SN").toString(), dataAuth); }
                     */
                    aaa = "555";
                    insertSnLog(docNo, dataAuth, selList.get(i).get("ITEM_SN").toString(),
                            selList.get(i).get("ITEM_QTY").toString(), itemCode, "检验审核", "DJ14", userId);
                    WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                    outstockDetail.setDataAuth(dataAuth);
                    outstockDetail.setDocNo(docNo1);
                    outstockDetail.setId(IdKit.fastSimpleUUID());
                    outstockDetail.setItemId(itemId);
                    outstockDetail.setItemSn(selList.get(i).get("ITEM_SN").toString());
                    outstockDetail.setWhId(whCode);
                    outstockDetail.setItemCode(itemCode);
                    outstockDetail.setItemCodeId(itemCode);
                    outstockDetail.setItemLot(StrKit.toString(selList.get(i).get("ITEM_LOT")));
                    outstockDetail.setItemQty(selList.get(i).get("ITEM_QTY").toString() == null ? null
                            : NumberKit.toBigDecimal(selList.get(i).get("ITEM_QTY").toString()));
                    BussOutStock.saveDetailItem(outstockDetail);
                    aaa = "666";
                }
            }
        } catch (Exception e) {
            // 事务回滚
            return "NG" + e.toString() + "  " + aaa;
        }
        return "OK";
    }

    /**
     * @Description: 更新检验项目结果信息
     * @Param: InsMidItemInfo 检验项目结果信息表--实体类
     * @Author: yy
     * @ChangeLog: 2022-10-17 yy 创建方法
     */
    public static void getSchemeInfoSub(String docNo, String dataAuth, String userId, String docId) {
        try {
//				GB/T2828.1-2012 获取不良数量
            // 2024/08/19 lj #39812 查询结果更改为不良代码数量
            String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
            String schemeErrorSql = "";
            if (dbtype.equals("pg")) {
                schemeErrorSql = "SELECT TB1.TEST_ITEM_TYPE,\r\n"
                        + "				                   TB1.ERROR_LEVEL,\r\n"
                        + "				                   MAX(TB1.ERROR_QTY) ERROR_QTY\r\n"
                        + "				              FROM (SELECT TA1.TEST_ITEM_TYPE,\r\n"
                        + "				                           T2.ERROR_LEVEL,\r\n"
                        + "				                           TA1.TEST_ITEM_SN,\r\n"
//                        + "				                           COUNT(TA1.ERROR_CODES) ERROR_QTY\r\n"
                        + "				                           SUM (CASE WHEN TA1.ERROR_CODE_NUM = '' OR TA1.ERROR_CODE_NUM IS NULL THEN 0 ELSE TA1.ERROR_CODE_NUM::NUMERIC END) ERROR_QTY\r\n"
                        + "				                      FROM (SELECT  T.TEST_ITEM_TYPE,\r\n"
                        + "				                                            T.TEST_ITEM_SN,\r\n"
                        + "				                                            regexp_split_to_table(T.ERROR_CODE,\r\n"
                        + "				                                                         ',') ERROR_CODES,\r\n"
                        + "				                                            regexp_split_to_table( T.ERROR_CODE_NUM_LIST, ',' ) ERROR_CODE_NUM,\r\n"
                        + "				                                            T.TEST_QTY,\r\n"
                        + "				                                            T.ITEM_SN,\r\n"
                        + "				                                            T.DATA_AUTH\r\n"
                        + "				                              FROM (SELECT TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,ERROR_CODE_NUM_LIST,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ? AND DATA_AUTH = ?  AND ITEM_SN IS NOT NULL ) T) TA1\r\n"
                        + "				                      LEFT JOIN T_CO_ERROR_CODE T2\r\n"
                        + "				                        ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH \r\n"
                        + "				                     GROUP BY T2.ERROR_LEVEL,\r\n"
                        + "				                              TA1.TEST_ITEM_TYPE,\r\n"
                        + "				                              TA1.TEST_ITEM_SN\r\n"
                        + "				                     ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL  \r\n"
                        + "				             GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE\r\n"
                        + "				             ORDER BY TB1.ERROR_LEVEL DESC ";

            } else {
                //2024.6.5 hesh 修复bug编号 39213
                schemeErrorSql = "SELECT TB1.TEST_ITEM_TYPE,\r\n" + "                   TB1.ERROR_LEVEL,\r\n"
                        + "                   MAX(TB1.ERROR_QTY) ERROR_QTY\r\n"
                        + "              FROM (SELECT TA1.TEST_ITEM_TYPE,\r\n"
                        + "                           T2.ERROR_LEVEL,\r\n"
                        + "                           TA1.TEST_ITEM_SN,\r\n"
//                        + "                           COUNT(TA1.ERROR_CODES) ERROR_QTY\r\n"
                        + "                           SUM( TA1.ERROR_CODE_NUM ) ERROR_QTY\r\n"
                        + "                      FROM (SELECT  T.ID,T.TEST_ITEM_TYPE,\r\n"
                        + "                                            T.TEST_ITEM_SN,\r\n"
                        + "                                            REGEXP_SUBSTR(T.ERROR_CODE,\r\n"
                        + "                                                          '[^,]+',\r\n"
                        + "                                                          1,\r\n"
                        + "                                                          LEVEL) ERROR_CODES,\r\n"
                        + "                                            REGEXP_SUBSTR( T.ERROR_CODE_NUM_LIST, '[^,]+', 1, LEVEL ) ERROR_CODE_NUM,\r\n"
                        + "                                            T.TEST_QTY,\r\n"
                        + "                                            T.ITEM_SN,\r\n"
                        + "                                            T.DATA_AUTH,LEVEL\r\n"
                        + "                              FROM (SELECT ID,TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,ERROR_CODE_NUM_LIST,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ?  AND DATA_AUTH = ? AND ITEM_SN IS NOT NULL ) T\r\n"
                        + "                            CONNECT BY LEVEL <=\r\n"
                        + "                                       LENGTH(T.ERROR_CODE) -\r\n"
                        + "                                       LENGTH(REPLACE(T.ERROR_CODE, ',', '')) + 1 AND PRIOR ID = ID AND PRIOR DBMS_RANDOM.VALUE IS NOT NULL) TA1\r\n"
                        + "                      LEFT JOIN T_CO_ERROR_CODE T2\r\n"
                        + "                        ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH \r\n"
                        + "                     GROUP BY T2.ERROR_LEVEL,\r\n"
                        + "                              TA1.TEST_ITEM_TYPE,\r\n"
                        + "                              TA1.TEST_ITEM_SN\r\n"
                        + "                     ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL \r\n"
                        + "             GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE\r\n"
                        + "             ORDER BY TB1.ERROR_LEVEL DESC ";
            }
            List<Map<String, Object>> errorList = ServiceFacade.getDaoSupport().queryForMapList(schemeErrorSql,
                    new Object[]{docId, dataAuth});

            errorList = MapKeyToUpperCase.upperCaseMapList(errorList);
            String updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = 0 \r\n"
                    + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                    + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                    + "                      WHERE TA1.DOC_ID = ?\r\n"
                    + "                        AND TA1.DATA_AUTH = ?)\r\n"
                    + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL IS NOT NULL";
            ServiceFacade.getDaoSupport().executeSQL(updateErrorSql, new Object[]{docId, dataAuth, dataAuth});
            if (errorList != null && errorList.size() > 0) {

                for (int i = 0; i < errorList.size(); i++) {// 更新检验单抽样方案项目类型信息子表 不良数
                    String testItemType = StrKit.toString(errorList.get(i).get("TEST_ITEM_TYPE"));
                    String errorLevel = StrKit.toString(errorList.get(i).get("ERROR_LEVEL"));
                    BigDecimal errorQty = new BigDecimal(MapKit.getStr(errorList.get(i), "ERROR_QTY", "0"));
                    updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = ?\r\n"
                            + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                            + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                            + "                      WHERE TA1.DOC_ID = ?\r\n"
                            + "                        AND TA1.TEST_ITEM_TYPE = ?\r\n"
                            + "                        AND TA1.DATA_AUTH = ?)\r\n" + "    AND T.ERROR_LEVEL = ?\r\n"
                            + "    AND T.DATA_AUTH = ? ";
                    ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,
                            new Object[]{errorQty, docId, testItemType, dataAuth, errorLevel, dataAuth});
                }
            }
            String schemeErrorSqlMIL = "";
            if (dbtype.equals("pg")) {
                // MIL-STD-1916 C=0抽样标准 获取不良数量
                schemeErrorSqlMIL = "SELECT\n" +
                        "\tTB1.TEST_ITEM_TYPE,\n" +
                        "\tMAX ( TB1.ERROR_QTY ) ERROR_QTY \n" +
                        "FROM\n" +
                        "\t(\n" +
                        "\tSELECT\n" +
                        "\t\tTA1.TEST_ITEM_TYPE,\n" +
                        "\t\tTA1.TEST_ITEM_SN,\n" +
                        "\t\tSUM ( COALESCE( NULLIF ( TA1.ERROR_CODE_NUM, '' ), '0' ) :: NUMERIC ) ERROR_QTY \n" +
                        "\tFROM\n" +
                        "\t\t(\n" +
                        "\t\tSELECT DISTINCT T\n" +
                        "\t\t\t.TEST_ITEM_TYPE,\n" +
                        "\t\t\tT.TEST_ITEM_SN,\n" +
                        "\t\t\tregexp_split_to_table( T.ERROR_CODE, ',' ) ERROR_CODES,\n" +
                        "\t\t\tregexp_split_to_table( T.ERROR_CODE_NUM_LIST, ',' ) ERROR_CODE_NUM,\n" +
                        "\t\t\tT.TEST_QTY,\n" +
                        "\t\t\tT.ITEM_SN,\n" +
                        "\t\t\tT.DATA_AUTH \n" +
                        "\t\tFROM\n" +
                        "\t\t\t( SELECT TEST_ITEM_TYPE, TEST_ITEM_SN, ERROR_CODE, ERROR_CODE_NUM_LIST, TEST_QTY, ITEM_SN, DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ? AND DATA_AUTH = ? AND ITEM_SN IS NOT NULL ) T \n" +
                        "\t\t) TA1\n" +
                        "\t\tLEFT JOIN T_CO_ERROR_CODE T2 ON T2.ERROR_CODE = TA1.ERROR_CODES \n" +
                        "\t\tAND T2.DATA_AUTH = TA1.DATA_AUTH \n" +
                        "\t\tAND T2.ERROR_LEVEL IS NOT NULL \n" +
                        "\tGROUP BY\n" +
                        "\t\tTA1.TEST_ITEM_TYPE,\n" +
                        "\t\tTA1.TEST_ITEM_SN \n" +
                        "\t) TB1 \n" +
                        "WHERE\n" +
                        "\tTB1.TEST_ITEM_TYPE IS NOT NULL \n" +
                        "GROUP BY\n" +
                        "\tTB1.TEST_ITEM_TYPE";
            } else {
                schemeErrorSqlMIL = "SELECT\n" +
                        "\t\tTB1.TEST_ITEM_TYPE,\n" +
                        "\t\tMAX( TB1.ERROR_QTY ) ERROR_QTY \n" +
                        "\tFROM\n" +
                        "\t\t(\n" +
                        "\t\tSELECT\n" +
                        "\t\t\tTA1.TEST_ITEM_TYPE,\n" +
                        "\t\t\tTA1.TEST_ITEM_SN,\n" +
                        "\t\t\tSUM ( TA1.ERROR_CODE_NUM ) ERROR_QTY \n" +
                        "\t\tFROM\n" +
                        "\t\t\t(\n" +
                        "\t\t\tSELECT\n" +
                        "\t\t\t\tT.ID,\n" +
                        "\t\t\t\tT.TEST_ITEM_TYPE,\n" +
                        "\t\t\t\tT.TEST_ITEM_SN,\n" +
                        "\t\t\t\tREGEXP_SUBSTR( T.ERROR_CODE, '[^,]+', 1, LEVEL ) ERROR_CODES,\n" +
                        "\t\t\t\tREGEXP_SUBSTR( T.ERROR_CODE_NUM_LIST, '[^,]+', 1, LEVEL ) ERROR_CODE_NUM,\n" +
                        "\t\t\t\tT.TEST_QTY,\n" +
                        "\t\t\t\tT.ITEM_SN,\n" +
                        "\t\t\t\tT.DATA_AUTH,\n" +
                        "\t\t\tLEVEL \n" +
                        "\t\t\tFROM\n" +
                        "\t\t\t\t(\n" +
                        "\t\t\t\tSELECT\n" +
                        "\t\t\t\t\tID,\n" +
                        "\t\t\t\t\tTEST_ITEM_TYPE,\n" +
                        "\t\t\t\t\tTEST_ITEM_SN,\n" +
                        "\t\t\t\t\tERROR_CODE,\n" +
                        "\t\t\t\t\tERROR_CODE_NUM_LIST,\n" +
                        "\t\t\t\t\tTEST_QTY,\n" +
                        "\t\t\t\t\tITEM_SN,\n" +
                        "\t\t\t\t\tDATA_AUTH \n" +
                        "\t\t\t\tFROM\n" +
                        "\t\t\t\t\tT_QM_INSPECT_ITEM_INFO \n" +
                        "\t\t\t\tWHERE\n" +
                        "\t\t\t\t\tDOC_ID = ? \n" +
                        "\t\t\t\t\tAND DATA_AUTH = ? \n" +
                        "\t\t\t\t\tAND ITEM_SN IS NOT NULL \n" +
                        "\t\t\t\t) T CONNECT BY LEVEL <= LENGTH( T.ERROR_CODE ) - LENGTH( REPLACE ( T.ERROR_CODE, ',', '' ) ) + 1 \n" +
                        "\t\t\t\tAND PRIOR ID = ID \n" +
                        "\t\t\t\tAND PRIOR DBMS_RANDOM.VALUE IS NOT NULL \n" +
                        "\t\t\t) TA1\n" +
                        "\t\t\tLEFT JOIN T_CO_ERROR_CODE T2 ON T2.ERROR_CODE = TA1.ERROR_CODES \n" +
                        "\t\t\tAND T2.DATA_AUTH = TA1.DATA_AUTH \n" +
                        "\t\t\tAND T2.ERROR_LEVEL IS NOT NULL \n" +
                        "\t\tGROUP BY\n" +
                        "\t\t\tTA1.TEST_ITEM_TYPE,\n" +
                        "\t\t\tTA1.TEST_ITEM_SN \n" +
                        "\t\t) TB1 \n" +
                        "\tGROUP BY\n" +
                        "\t\tTB1.TEST_ITEM_TYPE ";
            }
            List<Map<String, Object>> errorListMIL = ServiceFacade.getDaoSupport().queryForMapList(schemeErrorSqlMIL,
                    new Object[]{docId, dataAuth});
            errorListMIL = MapKeyToUpperCase.upperCaseMapList(errorListMIL);
            if (dbtype.equals("pg")) {
                updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = 0 \r\n"
                        + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                        + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                        + "                      WHERE TA1.DOC_ID = ?\r\n"
                        + "                        AND TA1.DATA_AUTH = ? )\r\n"
                        + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL =''";
                ServiceFacade.getDaoSupport().executeSQL(updateErrorSql, new Object[]{docId, dataAuth, dataAuth});
            } else {
                updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = 0 \r\n"
                        + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                        + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                        + "                      WHERE TA1.DOC_ID = ?\r\n"
                        + "                        AND TA1.DATA_AUTH = ? )\r\n"
                        + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL IS NULL";
                ServiceFacade.getDaoSupport().executeSQL(updateErrorSql, new Object[]{docId, dataAuth, dataAuth});
            }
            if (errorListMIL != null && errorListMIL.size() > 0) {
                if (dbtype.equals("pg")) {
                    for (int i = 0; i < errorListMIL.size(); i++) {// 更新检验单抽样方案项目类型信息子表 不良数
                        String testItemType = StrKit.toString(errorListMIL.get(i).get("TEST_ITEM_TYPE"));
                        BigDecimal errorQty = new BigDecimal(MapKit.getStr(errorListMIL.get(i), "ERROR_QTY", "0"));
                        updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = ?\r\n"
                                + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                                + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                                + "                      WHERE TA1.DOC_ID = ?\r\n"
                                + "                        AND TA1.TEST_ITEM_TYPE = ?\r\n"
                                + "                        AND TA1.DATA_AUTH = ?)\r\n"
                                + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL =''";
                        ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,
                                new Object[]{errorQty, docId, testItemType, dataAuth, dataAuth});
                    }
                } else {

                    for (int i = 0; i < errorListMIL.size(); i++) {// 更新检验单抽样方案项目类型信息子表 不良数
                        String testItemType = StrKit.toString(errorListMIL.get(i).get("TEST_ITEM_TYPE"));
                        BigDecimal errorQty = new BigDecimal(MapKit.getStr(errorListMIL.get(i), "ERROR_QTY", "0"));
                        updateErrorSql = " UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + "    SET ERROR_QTY = ?\r\n"
                                + "  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n"
                                + "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n"
                                + "                      WHERE TA1.DOC_ID = ?\r\n"
                                + "                        AND TA1.TEST_ITEM_TYPE = ?\r\n"
                                + "                        AND TA1.DATA_AUTH = ?)\r\n"
                                + "    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL IS NULL";
                        ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,
                                new Object[]{errorQty, docId, testItemType, dataAuth, dataAuth});
                    }
                }
            }
            // 已抽数
            String testQtySql = "SELECT TA1.TEST_ITEM_TYPE, SUM(TA1.TEST_QTY) TEST_QTY\r\n"
                    + "  FROM (SELECT T.TEST_ITEM_TYPE, MIN(COALESCE(T.TEST_QTY, 0)) TEST_QTY\r\n"
                    + "          FROM T_QM_INSPECT_ITEM_INFO T\r\n"
                    + "         WHERE T.DOC_ID = ? AND T.DATA_AUTH = ? \r\n"
                    + "           AND T.ITEM_SN IS NOT NULL\r\n"
                    + "         GROUP BY T.TEST_ITEM_TYPE, T.ITEM_SN) TA1 WHERE TA1.TEST_ITEM_TYPE IS NOT NULL \r\n"
                    + " GROUP BY TA1.TEST_ITEM_TYPE";
            List<Map<String, Object>> testList = ServiceFacade.getDaoSupport().queryForMapList(testQtySql,
                    new Object[]{docId, dataAuth});

            testList = MapKeyToUpperCase.upperCaseMapList(testList);
            String updateStatus = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + "     SET TEST_RESULT = '' \r\n"
                    + "   WHERE T.DOC_ID = ?\r\n" + "     AND T.DATA_AUTH = ?";
            ServiceFacade.getDaoSupport().executeSQL(updateStatus, new Object[]{docId, dataAuth});

            if (testList != null) {
                for (int i = 0; i < testList.size(); i++) {

                    BigDecimal testQty = new BigDecimal(StrKit.toString(testList.get(i).get("TEST_QTY")));
                    String testItemType = StrKit.toString(testList.get(i).get("TEST_ITEM_TYPE"));
                    String updateTestQty = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n"
                            + "     SET REAL_QTY = ?,TEST_RESULT = '' \r\n" + "   WHERE T.DOC_ID = ?\r\n"
                            + "     AND T.TEST_ITEM_TYPE = ?\r\n" + "     AND T.DATA_AUTH = ?";
                    ServiceFacade.getDaoSupport().executeSQL(updateTestQty,
                            new Object[]{testQty, docId, testItemType, dataAuth});

                    updateTestQty = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + "     SET TEST_RESULT = '1'\r\n"
                            + "   WHERE T.DOC_ID = ?\r\n" + "     AND T.TEST_ITEM_TYPE = ?\r\n"
                            + "     AND T.DATA_AUTH = ? AND T.PLAN_QTY <= T.REAL_QTY";
                    ServiceFacade.getDaoSupport().executeSQL(updateTestQty,
                            new Object[]{docId, testItemType, dataAuth});

                    updateTestQty = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + "     SET TEST_RESULT = '2'\r\n"
                            + "   WHERE T.DOC_ID = ?\r\n" + "     AND T.TEST_ITEM_TYPE = ?\r\n"
                            + "     AND T.DATA_AUTH = ?\r\n"
                            + "     AND EXISTS(SELECT * FROM T_QM_INSPECT_SCHEME_INFO_SUB TA1 WHERE TA1.MAIN_ID = T.ID AND TA1.ERROR_QTY >= TA1.RE_VALUE AND TA1.ERROR_QTY >= TA1.AC_VALUE)";
                    ServiceFacade.getDaoSupport().executeSQL(updateTestQty,
                            new Object[]{docId, testItemType, dataAuth});

                }
            }
            // 更新检验单数据
            // 更新实抽数 不良数
            String updateQtySql = "UPDATE T_QM_INSPECT_INFO T1\r\n"
                    + "         SET REAL_QTY = (SELECT SUM(COALESCE(T.TEST_QTY, 0)) TEST_QTY FROM T_QM_INSPECT_PARENT_INFO T\r\n"
                    + "         WHERE T.DOC_ID=? AND T.DATA_AUTH=?),\r\n"
                    + "             ERROR_QTY = (SELECT SUM(COALESCE(T.ERROR_QTY, 0)) ERROR_QTY FROM T_QM_INSPECT_PARENT_INFO T\r\n"
                    + "         WHERE T.DOC_ID=? AND T.DATA_AUTH=?),\r\n" + "             EDIT_TIME = ?,\r\n"
                    + "             EDIT_USER = ?\r\n" + "         WHERE T1.DOC_NO=? AND T1.DATA_AUTH=?";
            ServiceFacade.getDaoSupport().executeSQL(updateQtySql,
                    new Object[]{docId, dataAuth, docId, dataAuth, DateKit.currentTime(), userId, docNo, dataAuth});

            // 是否存在未检验完成数据
            int count = 0;
            String checkFinishSql = "SELECT COUNT(1) FROM T_QM_INSPECT_SCHEME_INFO T1 \r\n"
                    + " WHERE (T1.TEST_RESULT IS NULL OR T1.TEST_RESULT='' ) AND T1.DOC_ID = ? AND T1.DATA_AUTH = ?";
            count = ServiceFacade.getDaoSupport().queryForInt(checkFinishSql, new Object[]{docId, dataAuth});
            String updateStartTimeSql = "";
            if (dbtype.equals("pg")) {
                updateStartTimeSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + "   SET TEST_START_TIME = now() \r\n"
                        + " WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ? AND T1.TEST_START_TIME IS NULL";
            } else {
                updateStartTimeSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + "   SET TEST_START_TIME = SYSDATE \r\n"
                        + " WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ? AND T1.TEST_START_TIME IS NULL";
            }

            ServiceFacade.getDaoSupport().executeSQL(updateStartTimeSql, new Object[]{docNo, dataAuth});
            if (count == 0) {
                // 是否存在NG数据
                String checkNgSql = "SELECT COUNT(1) FROM T_QM_INSPECT_SCHEME_INFO T1\r\n"
                        + "WHERE T1.TEST_RESULT ='2' AND T1.DOC_ID = ? AND T1.DATA_AUTH = ?";
                count = ServiceFacade.getDaoSupport().queryForInt(checkNgSql, new Object[]{docId, dataAuth});
                // 2024/07/25 lj #37618 增加检验人（TEST_USER）
                if (count > 0) {// 存在NG数据
                    String updateNgSql = "UPDATE T_QM_INSPECT_INFO T1\r\n"
                            + "   SET STATUS = '4', TEST_RESULT = '2',TEST_END_TIME = ?,TEST_USER = ?\r\n"
                            + " WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ?";
                    ServiceFacade.getDaoSupport().executeSQL(updateNgSql,
                            new Object[]{DateKit.currentTime(), userId, docNo, dataAuth});
                } else {// 不存在NG数据
                    String updateNgSql = "UPDATE T_QM_INSPECT_INFO T1\r\n"
                            + "   SET STATUS = '4', TEST_RESULT = '1',TEST_END_TIME = ?,TEST_USER = ?\r\n"
                            + " WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ?";
                    ServiceFacade.getDaoSupport().executeSQL(updateNgSql,
                            new Object[]{DateKit.currentTime(), userId, docNo, dataAuth});
                }
            } else {
                // 2024/07/24 #39577 #37618 将检验中的单据检验完成时间（TEST_END_TIME），检验人（TEST_USER）置空
                String updateNgSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + "   SET STATUS = '3', TEST_RESULT = '', TEST_END_TIME = NULL, TEST_USER = NULL \r\n"
                        + "   WHERE T1.DOC_NO = ?\r\n" + "   AND T1.DATA_AUTH = ?";
                ServiceFacade.getDaoSupport().executeSQL(updateNgSql, new Object[]{docNo, dataAuth});

            }
        } catch (Exception e) {
            logging.error("更新检验项目结果信息错误：", e);
        }
    }

    /**
     * @Description: 校验是否进行抽样
     * @Author: yy
     * @ChangeLog: 2022-12-16 yy 创建方法
     */
    public static int checkSampleFlag(String dataAuth) {
        String sql = "SELECT COUNT(1) FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS = 'QM007' AND T.DATA_AUTH = ? AND T.VR_VALUE = '1'";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataAuth});
        return count;
    }

    /**
     * @Description: 当前sn是否已经抽样
     * @Author: yy
     * @ChangeLog: 2022-12-16 yy 创建方法
     */
    public static int checkItemSnSampleFlag(String docId, String dataAuth, String itemSn) {
        String sql = "SELECT COUNT(1) FROM T_QM_INSPECT_PARENT_INFO T WHERE T.DOC_ID = ? AND T.DATA_AUTH = ? AND T.ITEM_SN = ? AND T.SAMPLING_FLAG='Y'";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{docId, dataAuth, itemSn});
        return count;
    }

    /**
     * @param docId
     * @return int
     * @MethodName: checkItemSnSampleFlag
     * @Description: 当前检验单是否存在已抽样的SN
     * @author wangxiang
     * @date 2023-05-09 10:18:50
     */
    public static int checkItemSnSampleFlag(String docId) {
        String sql = "SELECT COUNT(1) FROM T_QM_INSPECT_PARENT_INFO T WHERE T.DOC_ID = ? AND T.SAMPLING_FLAG='Y'";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{docId});
        return count;
    }

    /**
     * @Description: 让步接收 处理方式标记为接收
     * @Author: yy
     * @ChangeLog: 2022-12-16 yy 创建方法
     */
    public static void editParentHandleWithRBJS(String docId, String dataAuth) {
        String sql = "UPDATE T_QM_INSPECT_PARENT_INFO T\r\n" + "   SET HANDLE = '1'\r\n" + " WHERE T.DOC_ID = ?\r\n"
                + "   AND T.DATA_AUTH = ?";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{docId, dataAuth});

        sql = "UPDATE T_WMS_STOCK_INFO T\r\n" + "      SET IS_INSPECT = 'Y',QC_STATUS = '0' \r\n"
                + "    WHERE T.ITEM_SN IN (SELECT TA1.ITEM_SN\r\n"
                + "                          FROM T_QM_INSPECT_PARENT_INFO TA1\r\n"
                + "                         WHERE TA1.DOC_ID = ?)\r\n" + "      AND T.DATA_AUTH = ?";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{docId, dataAuth});

        sql = " UPDATE T_WIP_TRACKING SET ERROR_FLAG = 0  WHERE DATA_AUTH = ? AND  PRO_SN IN \r\n" +
                "				 ( SELECT ITEM_SN FROM T_QM_INSPECT_PARENT_INFO WHERE DOC_ID = ? )  ";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{dataAuth, docId});


    }

    /**
     * @Description: 部分接收 筛选
     * @Author: yy
     * @ChangeLog: 2022-12-16 yy 创建方法
     */
    public static void editStockInspectFlag(String itemSn, String dataAuth) {
        String sql = " UPDATE T_WMS_STOCK_INFO T\r\n" + "    SET IS_INSPECT = 'Y'\r\n" + "  WHERE T.ITEM_SN = ?\r\n"
                + "    AND T.DATA_AUTH = ?";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{itemSn, dataAuth});
    }

    /**
     * @Description: 获取不良代码 名称 等级
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-14 wzy 创建方法
     */
    public static Map<String, Object> getErrorInfo(String itemId, String dataAuth) {
        Map<String, Object> map;
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String sql = "";
        //2024.4.17 hesh 修复bug38464
        if (!"pg".equals(dbtype)) {
            sql = " SELECT DISTINCT listagg(ERRORCODE, ',') within group(ORDER BY ERRORCODE) AS ERROR_CODE, \r\n"
                    + "                                   listagg(ERROR_NAME, ',') within group(ORDER BY ERRORCODE) AS ERROR_NAME, \r\n"
                    + "                                   listagg(ERROR_LEVEL, ',') within group(ORDER BY ERRORCODE) AS ERROR_GRADE, \r\n"
                    + "                                   listagg(TA3.VALUE, ',') within group(ORDER BY ERRORCODE) AS ERROR_LEVEL \r\n"
                    + "                     FROM (SELECT REGEXP_SUBSTR(T.ERROR_CODE, '[^,]+', 1, LEVEL) ERRORCODE \r\n"
                    + "                             FROM (SELECT CASE WHEN TC1.ERROR_CODE_LIST IS NULL THEN TC1.ERROR_CODE ELSE TC1.ERROR_CODE_LIST END AS ERROR_CODE \r\n"
                    + "                                     FROM T_QM_INSPECT_ITEM_INFO TC1 \r\n"
                    + "                                    WHERE TC1.ID = ?) T \r\n"
                    + "                           CONNECT BY LEVEL <= \r\n"
                    + "                                      LENGTH(T.ERROR_CODE) - \r\n"
                    + "                                      LENGTH(REPLACE(T.ERROR_CODE, ',', '')) + 1) TA1 \r\n"
                    + "                     LEFT JOIN T_CO_ERROR_CODE TA2 \r\n"
                    + "                       ON TA2.ERROR_CODE = TA1.ERRORCODE \r\n"
                    + "                      AND TA2.DATA_AUTH = ? \r\n"
                    + "                     LEFT JOIN SY_DICT_VAL TA3\r\n"
                    + "                       ON TA2.ERROR_LEVEL = TA3.CODE\r\n"
                    + "                      AND TA3.DICT_CODE = 'ERROR_LEVEL'\r\n"
                    + "                    WHERE TA1.ERRORCODE IS NOT NULL";
        } else {
//				 sql = " SELECT DISTINCT string_agg(ERRORCODE:: TEXT, ',') AS ERROR_CODE, \r\n" +
//						"                                   string_agg(ERROR_NAME:: TEXT, ',')  AS ERROR_NAME, \r\n" +
//						"                                   string_agg(ERROR_LEVEL:: TEXT, ',')  AS ERROR_GRADE, \r\n" +
//						"                                   string_agg(TA3.VALUE:: TEXT, ',')  AS ERROR_LEVEL \r\n" +
//						"                     FROM (SELECT REGEXP_SUBSTR(T.ERROR_CODE, '[^,]+', 1, LEVEL) ERRORCODE \r\n" +
//						"                             FROM (SELECT TC1.ERROR_CODE \r\n" +
//						"                                     FROM T_QM_INSPECT_ITEM_INFO TC1 \r\n" +
//						"                                    WHERE TC1.ID = ?) T \r\n" +
//						"                           CONNECT BY LEVEL <= \r\n" +
//						"                                      LENGTH(T.ERROR_CODE) - \r\n" +
//						"                                      LENGTH(REPLACE(T.ERROR_CODE, ',', '')) + 1) TA1 \r\n" +
//						"                     LEFT JOIN T_CO_ERROR_CODE TA2  ON TA2.ERROR_CODE = TA1.ERRORCODE  AND TA2.DATA_AUTH = ? \r\n" +
//						"                     LEFT JOIN SY_DICT_VAL TA3  ON TA2.ERROR_LEVEL = TA3.CODE AND TA3.DICT_CODE = 'ERROR_LEVEL'\r\n" +
//						"                    WHERE TA1.ERRORCODE IS NOT NULL";
            sql = "SELECT\r\n" + "string_agg(TA2.ERROR_CODE, ',' ORDER BY TA2.ERROR_CODE) AS ERROR_CODE,\r\n"
                    + "string_agg(TA2.ERROR_NAME, ',' ORDER BY TA2.ERROR_CODE) AS ERROR_NAME,\r\n"
                    + "string_agg(TA2.ERROR_LEVEL, ',' ORDER BY TA2.ERROR_CODE) AS ERROR_GRADE,\r\n"
                    + "string_agg(TA3.VALUE, ',' ORDER BY TA2.ERROR_CODE) AS ERROR_LEVEL\r\n" + "FROM (\r\n"
                    + "SELECT REGEXP_SPLIT_TO_TABLE(CASE WHEN TC1.ERROR_CODE_LIST IS NULL THEN TC1.ERROR_CODE ELSE TC1.ERROR_CODE_LIST END, ',') AS ERRORCODE\r\n"
                    + "FROM T_QM_INSPECT_ITEM_INFO TC1\r\n" + "WHERE TC1.ID = ?\r\n" + ") TA1\r\n"
                    + "LEFT JOIN T_CO_ERROR_CODE TA2 ON TA2.ERROR_CODE = TA1.ERRORCODE AND TA2.DATA_AUTH = ? \r\n"
                    + "LEFT JOIN SY_DICT_VAL TA3 ON TA2.ERROR_LEVEL = TA3.CODE AND TA3.DICT_CODE = 'ERROR_LEVEL'\r\n"
                    + "WHERE TA1.ERRORCODE IS NOT NULL\r\n";
        }
        map = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{itemId, dataAuth});
        return map;
    }

    /**
     * @Description: 让步接收 处理方式标记为接收
     * @Author: yy
     * @ChangeLog: 2022-12-16 yy 创建方法
     */
    public static void editPoQty(String itemSn, String dataAuth) {
        // crx bug：37551 修改采购单下达数量
        // 2024.4.24 hesh 修复bug 38674
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        String sql = "UPDATE T_WMS_PO_DETAIL \n" +
                "SET ALREADY_NUM =\n" +
                "CASE\n" +
                "\t\t\n" +
                "\t\tWHEN ALREADY_NUM > ( SELECT ITEM_QTY FROM T_QM_INSPECT_PARENT_INFO T1 WHERE T1.ITEM_SN = ? AND T1.DATA_AUTH = ? " +
                (StrKit.equals(EnumDbType.PG_DB_TYPE.getDbType(), dbtype) ? "\t\tLIMIT 1 \n" : "\t\tAND ROWNUM = 1 \n")
                + ") THEN\n" +
                "\t\tALREADY_NUM - ( SELECT ITEM_QTY FROM T_QM_INSPECT_PARENT_INFO T1 WHERE T1.ITEM_SN = ? AND T1.DATA_AUTH = ? " +
                (StrKit.equals(EnumDbType.PG_DB_TYPE.getDbType(), dbtype) ? "\t\tLIMIT 1 \n" : "\t\tAND ROWNUM = 1 \n")
                + ") ELSE 0 \n" +
                "\tEND \n" +
                "\tWHERE\n" +
                "\t\tID = (\n" +
                "\t\tSELECT TEMP\n" +
                "\t\t\t.PO_DETAIL_ID \n" +
                "\t\tFROM\n" +
                "\t\t\t(\n" +
                "\t\t\tSELECT\n" +
                "\t\t\t\tT4.PO_DETAIL_ID \n" +
                "\t\t\tFROM\n" +
                "\t\t\t\tT_QM_INSPECT_PARENT_INFO T1\n" +
                "\t\t\t\tLEFT JOIN T_QM_INSPECT_INFO T2 ON T1.DOC_ID = T2.\n" +
                "\t\t\t\tID LEFT JOIN T_WMS_RECEIVE_DOC T3 ON T2.CONNECT_DOC = T3.DOC_NO \n" +
                "\t\t\t\tAND T2.DATA_AUTH = T3.DATA_AUTH\n" +
                "\t\t\t\tLEFT JOIN T_WMS_RECEIVE_ITEM T4 ON T3.ID = T4.RECEIVE_DOC_ID \n" +
                "\t\t\t\tAND T2.ITEM_CODE_ID = T4.ITEM_CODE_ID \n" +
                "\t\t\tWHERE\n" +
                "\t\t\t\tT1.ITEM_SN = ? \n" +
                "\t\t\t\tAND T1.DATA_AUTH = ? \n" +
                "\t\t\tORDER BY\n" +
                "\t\t\t\tT1.CREATE_TIME DESC \n" +
                "\t\t\t) TEMP \n" +
                (StrKit.equals(EnumDbType.PG_DB_TYPE.getDbType(), dbtype) ? "\t\tLIMIT 1 \n" : "\t\tWHERE ROWNUM = 1 \n") +
                "\t)";
        ServiceFacade.getDaoSupport().executeSQL(sql, itemSn, dataAuth, itemSn, dataAuth, itemSn, dataAuth);
    }

    public static List<Map<String, Object>> getInspectErrorSn(String docId) {
        List<Map<String, Object>> itemSnList = new ArrayList<Map<String, Object>>();
        String sqlString = "SELECT T.ITEM_SN \r\n" + "          FROM T_QM_INSPECT_PARENT_INFO T \r\n"
                + "          LEFT JOIN T_QM_INSPECT_INFO T2 \r\n"
                + "          ON T.DOC_ID = T2.ID AND T.DATA_AUTH = T2.DATA_AUTH \r\n"
                + "          WHERE ((T.TEST_RESULT='2' AND T2.TEST_STEP = '1') OR (T2.TEST_STEP = '3' AND COALESCE(T.HANDLE,'0') <> '1') ) \r\n"
                + "          AND T.DOC_ID= ? \r\n"
                + "          AND COALESCE(T.HANDLE,'0')<>'2' AND (T.ITEM_SN,T.DOC_ID) NOT IN (SELECT ITEM_SN,DOC_ID FROM T_QM_INSPECT_ERROR_INFO)  ";
        itemSnList = ServiceFacade.getDaoSupport().queryForMapList(sqlString, new Object[]{docId});
        return MapKeyToUpperCase.upperCaseMapList(itemSnList);
    }

    /**
     * @param itemSn
     * @param itemSnNew
     * @param dataAuth
     * @param itemQty
     * @param userId
     * @param itemQ     void
     * @MethodName: addWmsStock
     * @Description: 拆分出来的物料SN创建新的SN数据到库存中然后更新原SN的数据
     * @author wangxiang
     * @date 2022-11-16 19:55:26
     */
    public static void addWmsStock(String itemSn, String itemSnNew, String dataAuth, BigDecimal itemQty, String userId,
                                   BigDecimal itemQ, String itemCodeId) {
        String sql = "SELECT * FROM T_WMS_STOCK_INFO WHERE ITEM_SN = ? AND DATA_AUTH = ?";
        WmsStockInfo stock = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[]{itemSn, dataAuth},
                WmsStockInfo.class);

        stock.setId(IdKit.fastSimpleUUID());
        stock.setDataAuth(dataAuth);
        stock.setDeptId(dataAuth);
        stock.setCreateTime(DateKit.currentTime());
        stock.setCreateUser(userId);
        stock.setItemSn(itemSnNew);
        stock.setItemQty(itemQty);
        // 良品数据
        stock.setQcStatus("0");
        // 待入库
        stock.setStatus("1");
        stock.setItemCodeId(itemCodeId);
        ServiceFacade.getDaoSupport().insert(stock);

//		String dbtype =  ServiceFacade.getDaoSupport().getDbType().getName();
//		String insertSql = "";
//		if (dbtype.equals("pg")) {
//			insertSql = " INSERT INTO T_WMS_STOCK_INFO\r\n" +
//					"           (ID,\r\n" +
//					"            DATA_AUTH,\r\n" +
//					"            DEPT_ID,\r\n" +
//					"            CREATE_TIME,\r\n" +
//					"            CREATE_USER,\r\n" +
//					"            ITEM_SN,\r\n" +
//					"            ITEM_QTY,\r\n" +
//					"            QC_STATUS,\r\n" +
//					"            STATUS,ITEM_CODE_ID)\r\n" +
//					"         VALUES\r\n" +
//					"           (?, ?, ?, now(), ?, ?, ?, ?, ?,?)";
//		}else {
//			insertSql = " INSERT INTO T_WMS_STOCK_INFO\r\n" +
//					"           (ID,\r\n" +
//					"            DATA_AUTH,\r\n" +
//					"            DEPT_ID,\r\n" +
//					"            CREATE_TIME,\r\n" +
//					"            CREATE_USER,\r\n" +
//					"            ITEM_SN,\r\n" +
//					"            ITEM_QTY,\r\n" +
//					"            QC_STATUS,\r\n" +
//					"            STATUS,ITEM_CODE_ID)\r\n" +
//					"         VALUES\r\n" +
//					"           (?, ?, ?, SYSDATE, ?, ?, ?, ?, ?,?)";
//		}
//
//			ServiceFacade.getDaoSupport().executeSQL(insertSql,IdKit.fastSimpleUUID(),dataAuth,dataAuth,userId,itemSnNew,itemQty,"0","1",itemCodeId);

        String upsql = " UPDATE T_WMS_STOCK_INFO SET  ITEM_QTY = ? WHERE ITEM_SN=? AND DATA_AUTH=? ";

        ServiceFacade.getDaoSupport().executeSQL(upsql, itemQ, itemSn, dataAuth);
    }

    /**
     * @param itemSn
     * @param itemSnNew
     * @param dataAuth
     * @param itemQty
     * @param userId
     * @param itemQ     void
     * @MethodName: addWmsStock
     * @Description: 拆分出来的物料SN创建新的SN数据到库存中然后更新原SN的数据
     * @author wangxiang
     * @date 2022-11-16 19:55:26
     */
    public static void addWmsStock(String itemSn, String itemSnNew, String dataAuth, BigDecimal itemQty, String userId,
                                   BigDecimal itemQ, String itemCodeId, String status) {
        String sql = "SELECT * FROM T_WMS_STOCK_INFO WHERE ITEM_SN = ? AND DATA_AUTH = ?";
        WmsStockInfo stock = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[]{itemSn, dataAuth},
                WmsStockInfo.class);

        stock.setId(IdKit.fastSimpleUUID());
        stock.setDataAuth(dataAuth);
        stock.setDeptId(dataAuth);
        stock.setCreateTime(DateKit.currentTime());
        stock.setCreateUser(userId);
        stock.setItemSn(itemSnNew);
        stock.setItemQty(itemQty);
        // 良品数据
        stock.setQcStatus("0");
        // 待入库
        stock.setStatus(status);
        stock.setItemCodeId(itemCodeId);
        ServiceFacade.getDaoSupport().insert(stock);

//		String dbtype =  ServiceFacade.getDaoSupport().getDbType().getName();
//		String insertSql = "";
//		if (dbtype.equals("pg")) {
//			insertSql = " INSERT INTO T_WMS_STOCK_INFO\r\n" +
//					"           (ID,\r\n" +
//					"            DATA_AUTH,\r\n" +
//					"            DEPT_ID,\r\n" +
//					"            CREATE_TIME,\r\n" +
//					"            CREATE_USER,\r\n" +
//					"            ITEM_SN,\r\n" +
//					"            ITEM_QTY,\r\n" +
//					"            QC_STATUS,\r\n" +
//					"            STATUS,ITEM_CODE_ID)\r\n" +
//					"         VALUES\r\n" +
//					"           (?, ?, ?, now(), ?, ?, ?, ?, ?,?)";
//		}else {
//			insertSql = " INSERT INTO T_WMS_STOCK_INFO\r\n" +
//					"           (ID,\r\n" +
//					"            DATA_AUTH,\r\n" +
//					"            DEPT_ID,\r\n" +
//					"            CREATE_TIME,\r\n" +
//					"            CREATE_USER,\r\n" +
//					"            ITEM_SN,\r\n" +
//					"            ITEM_QTY,\r\n" +
//					"            QC_STATUS,\r\n" +
//					"            STATUS,ITEM_CODE_ID)\r\n" +
//					"         VALUES\r\n" +
//					"           (?, ?, ?, SYSDATE, ?, ?, ?, ?, ?,?)";
//		}
//
//			ServiceFacade.getDaoSupport().executeSQL(insertSql,IdKit.fastSimpleUUID(),dataAuth,dataAuth,userId,itemSnNew,itemQty,"0","1",itemCodeId);

        String upsql = " UPDATE T_WMS_STOCK_INFO SET  ITEM_QTY = ? WHERE ITEM_SN=? AND DATA_AUTH=? ";

        ServiceFacade.getDaoSupport().executeSQL(upsql, itemQ, itemSn, dataAuth);
    }

    public static Map<String, Object> getQmTestItem(String testItemSn, String dataAuth) {
        Map<String, Object> itemMap = new HashMap<String, Object>();
        String sqlString = "SELECT * FROM T_QM_TEST_ITEM T1 WHERE T1.TEST_ITEM_SN = ? AND T1.DATA_AUTH = ? ";
        itemMap = ServiceFacade.getDaoSupport().queryForMap(sqlString, new Object[]{testItemSn, dataAuth});
        return itemMap;
    }

    /**
     * @Description: 获取物料料号
     * @Author: yy
     * @ChangeLog: 2022-01-04 yy 创建方法
     */
    public static Map<String, Object> getItemCodeById(String itemId, String dataAuth) {
        Map<String, Object> itemMap = new HashMap<String, Object>();
        String sqlString = "SELECT * FROM T_CO_ITEM T1 WHERE T1.ID = ? AND T1.DATA_AUTH = ? ";
        itemMap = ServiceFacade.getDaoSupport().queryForMap(sqlString, new Object[]{itemId, dataAuth});
        return itemMap;
    }

    /**
     * @param docNo
     * @param dataAuth
     * @param dataId
     * @return List<Map < String, Object>>
     * @MethodName: getRecheckDetailByDocNo
     * @Description: 获取复检单详情数据
     * @author wangxiang
     * @date 2022-11-07 18:00:14
     */
    public static List<Map<String, Object>> getRecheckDetailByTestNo(String dataId) {
        String sql = "SELECT T.* FROM T_QM_RECHECK_DETAIL T" + "  WHERE T.DOC_ID = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataId});
        return list;
    }

    /**
     * @param docNo
     * @param dataAuth
     * @param dataId
     * @return List<Map < String, Object>>
     * @MethodName: getRecheckDetailByDocNo
     * @Description: 获取复检单详情数据
     * @author wangxiang
     * @date 2022-11-07 18:00:14
     */
    public static List<Map<String, Object>> getCodeByValueDict(String dictCode, String value) {
        String sql = "  SELECT T.CODE FROM SY_DICT_VAL T\r\n" + "           WHERE T.DICT_CODE = ? AND T.VALUE = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{dictCode, value});
        return list;
    }

    /**
     * @return
     * @Description: 根据料号获取检验文档的 文档数据
     * @Author: lh
     * @ChangeLog: 2021-11-8 17:08:26 lh 创建此方法 2021-11-12 11:40:29 lh 修改此方法
     * 区分料号与主表查询检验文档的方法
     */
    public static List<Map<String, Object>> showWord(String itemCode, String testStep, String dataAuth) {
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> list2 = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> listArray = new ArrayList<Map<String, Object>>();
        String sql = "";
        if (dbtype.equals("pg")) {
            // 料号查询文档
            sql = " SELECT DISTINCT regexp_split_to_table(T.FILE_NAME, ',' ) FILE_NAME,\r\n"
                    + "                 regexp_split_to_table(T.FILE_PATH, ',') FILE_PATH,\r\n"
                    + "                 regexp_split_to_table(T.FILE_URL, ',') FILE_URL,\r\n"
                    + "                 regexp_split_to_table(T.FILE_ID, ',') FILE_ID\r\n" + "   FROM T_QM_FILE T\r\n"
                    + "   LEFT JOIN T_QM_FILE_ITEM T1\r\n" + "     ON T1.FILE_ID = T.ID\r\n"
                    + "  WHERE T1.ITEM_CODE_ID = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{itemCode});
            if (list.size() < 1 && list != null) {
                sql = " SELECT DISTINCT regexp_split_to_table(T.FILE_NAME,',') FILE_NAME,\r\n"
                        + "                 regexp_split_to_table(T.FILE_PATH, ',') FILE_PATH,\r\n"
                        + "                 regexp_split_to_table(T.FILE_URL, ',') FILE_URL,\r\n"
                        + "                 regexp_split_to_table(T.FILE_ID, ',') FILE_ID\r\n"
                        + "   FROM T_QM_FILE T\r\n"
                        + "  WHERE T.IS_DEFAULT='Y' AND T.TEST_STEP = ?  AND T.DATA_AUTH = ?  ";
                list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{testStep, dataAuth});
            }
        } else {
            // 料号查询文档
            sql = " SELECT DISTINCT REGEXP_SUBSTR(T.FILE_NAME, '[^,]+', 1, LEVEL) FILE_NAME,\r\n"
                    + "                 REGEXP_SUBSTR(T.FILE_PATH, '[^,]+', 1, LEVEL) FILE_PATH,\r\n"
                    + "                 REGEXP_SUBSTR(T.FILE_URL, '[^,]+', 1, LEVEL) FILE_URL,\r\n"
                    + "                 REGEXP_SUBSTR(T.FILE_ID, '[^,]+', 1, LEVEL) FILE_ID\r\n"
                    + "   FROM T_QM_FILE T\r\n" + "   LEFT JOIN T_QM_FILE_ITEM T1\r\n" + "     ON T1.FILE_ID = T.ID\r\n"
                    + "  WHERE T1.ITEM_CODE_ID = ?\r\n" + " CONNECT BY LEVEL <=\r\n"
                    + "            LENGTH(T.FILE_NAME) - LENGTH(REPLACE(T.FILE_NAME, ',', '')) + 1 ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{itemCode});
            if (list.size() < 1 && list != null) {
                sql = " SELECT DISTINCT REGEXP_SUBSTR(T.FILE_NAME, '[^,]+', 1, LEVEL) FILE_NAME,\r\n"
                        + "                 REGEXP_SUBSTR(T.FILE_PATH, '[^,]+', 1, LEVEL) FILE_PATH,\r\n"
                        + "                 REGEXP_SUBSTR(T.FILE_URL, '[^,]+', 1, LEVEL) FILE_URL,\r\n"
                        + "                 REGEXP_SUBSTR(T.FILE_ID, '[^,]+', 1, LEVEL) FILE_ID\r\n"
                        + "   FROM T_QM_FILE T\r\n"
                        + "  WHERE T.IS_DEFAULT='Y' AND T.TEST_STEP = ?  AND T.DATA_AUTH = ?\r\n"
                        + " CONNECT BY LEVEL <=\r\n"
                        + "            LENGTH(T.FILE_NAME) - LENGTH(REPLACE(T.FILE_NAME, ',', '')) + 1 ";
                list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{testStep, dataAuth});
            }
        }
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        return list;
    }

    /**
     * @param userId
     * @param dataAuth
     * @param itemSn   void
     * @MethodName: editStockForErrorBySn
     * @Description: 修改库存信息表 检验标志
     * @author wangxiang
     * @date 2023-02-08 15:49:40
     */
    public static void editStockForErrorBySn(String userId, String dataAuth, String itemSn) {
        String updSql = " UPDATE T_WMS_STOCK_INFO   SET EDIT_USER = ?,EDIT_TIME = ?,QC_STATUS='1'"
                + " WHERE DATA_AUTH =?   AND ITEM_SN =? ";
        ServiceFacade.getDaoSupport().executeSQL(updSql,
                new Object[]{userId, DateKit.currentTime(), dataAuth, itemSn});
    }

    /**
     * @param userId   用户id
     * @param dataAuth 组织机构
     * @param itemSn   void
     * @MethodName: editStockForError
     * @Description: 不良修改库存信息表
     * @author wangxiang
     * @date 2023-02-13 17:22:54
     */
    public static void editStockForError(String userId, String dataAuth, String itemSn) {
        String updSql = " UPDATE T_WMS_STOCK_INFO   SET EDIT_USER = ?,EDIT_TIME = ?,QC_STATUS='0'"
                + " WHERE DATA_AUTH =?   AND ITEM_SN =? ";
        ServiceFacade.getDaoSupport().executeSQL(updSql,
                new Object[]{userId, DateKit.currentTime(), dataAuth, itemSn});
    }

    /**
     * @param proSn
     * @param dataAuth
     * @return Map<String, Object>
     * @MethodName: getTrackingInfo
     * @Description: 获取产品信息
     * @author wangxiang
     * @date 2023-02-08 16:00:51
     */
    public static Map<String, Object> getTrackingInfo(String proSn, String dataAuth) {
        String trackSql = "SELECT T1.*,T2.MODEL_CODE_ID, T3.MODEL_VER,T2.PROJECT_ID,T2.PLAN_QTY "
                + "   FROM T_WIP_TRACKING T1 "
                + "   LEFT JOIN T_PM_MO_BASE T2  ON T1.MO_NUMBER = T2.MO_NUMBER AND T1.DATA_AUTH = T2.DATA_AUTH  "
                + "   LEFT JOIN T_CO_BOM T3 ON  T2.MODEL_CODE_ID = T3.ID "
                + "	WHERE T1.PRO_SN = ?  AND T1.DATA_AUTH = ? ";
        Map<String, Object> trackMap = ServiceFacade.getDaoSupport().queryForMap(trackSql,
                new Object[]{proSn, dataAuth});
        return trackMap;
    }

    /**
     * @param docId    品质单ID
     * @param dataAuth 组织机构
     * @MethodName: editOutStockError
     * @Description: 修改采购明细
     * @author wangxiang
     * @date 2023-02-08 17:18:06
     */
    public static void editOutStockError(String docId, String dataAuth) {
        String backSnSql = "SELECT T1.ITEM_ID, T1.ITEM_QTY " + "  FROM T_WMS_OUTSTOCK_DETAIL T1   "
                + "  WHERE (T1.DOC_NO, T1.ITEM_SN) IN  " + "       (SELECT TA2.CONNECT_DOC AS DOC_NO, TA1.ITEM_SN "
                + "          FROM T_QM_INSPECT_PARENT_INFO TA1 "
                + "          LEFT JOIN T_QM_INSPECT_INFO TA2  ON TA2.ID = TA1.DOC_ID   AND TA1.DATA_AUTH = TA2.DATA_AUTH  "
                + "          WHERE TA1.DOC_ID = ? "
                + "          AND  (TA1.HANDLE <> '1' OR TA1.HANDLE IS NULL OR TA1.HANDLE = '' ) "
                + "          AND TA1.DATA_AUTH = ?)";
        List<Map<String, Object>> resList = ServiceFacade.getDaoSupport().queryForMapList(backSnSql,
                new Object[]{docId, dataAuth});
        if (resList != null && resList.size() > 0) {
            for (int i = 0; i < resList.size(); i++) {
                String itemId = StrKit.toString(resList.get(i).get("ITEM_ID"));
                BigDecimal itemSnQty = NumberKit.toBigDecimal(StrKit.toString(resList.get(i).get("ITEM_QTY")));
                String updateSql = "UPDATE T_WMS_OUTSTOCK_ITEM T SET OUT_QTY = OUT_QTY - ?  WHERE T.ID = ? ";
                ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[]{itemSnQty, itemId});
                updateSql = "UPDATE T_WMS_OUTSTOCK_ITEM T SET STATUS = '1'  WHERE T.ID = ? AND OUT_QTY = 0";
                ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[]{itemId});
            }
        }
        // 删除详情表退料的SN
        String editReceiveSql = "DELETE FROM T_WMS_OUTSTOCK_DETAIL T " + "           WHERE (T.DOC_NO, T.ITEM_SN) IN  "
                + "                (SELECT TA2.CONNECT_DOC AS DOC_NO,TA1.ITEM_SN  "
                + "                   FROM T_QM_INSPECT_PARENT_INFO TA1 "
                + "                   LEFT JOIN T_QM_INSPECT_INFO TA2  ON TA2.ID = TA1.DOC_ID  AND TA1.DATA_AUTH = TA2.DATA_AUTH "
                + "                   WHERE TA1.DOC_ID = ?  "
                + "                    AND (TA1.HANDLE <> '1' OR TA1.HANDLE IS NULL OR TA1.HANDLE = '' ) "
                + "                    AND TA1.DATA_AUTH = ?) " + "          AND T.DATA_AUTH = ?";
        ServiceFacade.getDaoSupport().executeSQL(editReceiveSql, new Object[]{docId, dataAuth, dataAuth});

        String stockSql = " UPDATE T_WMS_STOCK_INFO\r\n" + "    SET STATUS = '2', OUT_DOC = ''\r\n"
                + "  WHERE ITEM_SN IN\r\n" + "        (SELECT TA1.ITEM_SN\r\n"
                + "           FROM T_QM_INSPECT_PARENT_INFO TA1\r\n"
                + "           LEFT JOIN T_QM_INSPECT_INFO TA2  ON TA2.ID = TA1.DOC_ID\r\n"
                + "            AND TA1.DATA_AUTH = TA2.DATA_AUTH\r\n" + "          WHERE TA1.DOC_ID = ?\r\n"
                + "            AND (TA1.HANDLE <> '1' OR TA1.HANDLE IS NULL OR TA1.HANDLE = '')\r\n"
                + "            AND TA1.DATA_AUTH = ?)\r\n" + "    AND DATA_AUTH = ?";
        ServiceFacade.getDaoSupport().executeSQL(stockSql, new Object[]{docId, dataAuth, dataAuth});
    }

    /**
     * @param docId
     * @param dataAuth
     * @return Map<String, Object>
     * @MethodName: getDocProGroup
     * @Description: 获取当前单据产品的所在工序
     * @author wangxiang
     * @date 2023-02-08 19:26:37
     */
    public static Map<String, Object> getDocProGroup(String docId, String dataAuth) {
        String sql = "";
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        Map<String, Object> proGroupMap = new HashMap<String, Object>();
        if (dbtype.equals("pg")) {
            sql = "SELECT T1.ID, T1.GROUP_REAL_SEQ, T1.TECH_ID \r\n"
                    + "			 		          FROM T_CO_TECHNICS_ROUTE_GROUP T1 \r\n"
                    + "			 		         WHERE T1.ID IN \r\n"
                    + "			 		               (SELECT TA1.GROUP_ID \r\n"
                    + "			 		                  FROM T_WIP_TRACKING TA1 \r\n"
                    + "			 		                 WHERE TA1.PRO_SN IN (SELECT TB1.ITEM_SN \r\n"
                    + "			 		                                        FROM T_QM_INSPECT_PARENT_INFO TB1 \r\n"
                    + "			 		                                       WHERE TB1.DOC_ID = ? \r\n"
                    + "			 		                                         AND TB1.DATA_AUTH = ? \r\n"
                    + "			 		                                         LIMIT 1) \r\n"
                    + "			 		                   AND TA1.DATA_AUTH = ?)";
        } else {
            sql = "SELECT T1.ID, NVL(T1.GROUP_REAL_SEQ,T1.GROUP_SEQ) AS GROUP_REAL_SEQ, T1.TECH_ID\r\n"
                    + "          FROM T_CO_TECHNICS_ROUTE_GROUP T1\r\n" + "         WHERE T1.ID IN\r\n"
                    + "               (SELECT TA1.GROUP_ID\r\n" + "                  FROM T_WIP_TRACKING TA1\r\n"
                    + "                 WHERE TA1.PRO_SN IN (SELECT TB1.ITEM_SN\r\n"
                    + "                                        FROM T_QM_INSPECT_PARENT_INFO TB1\r\n"
                    + "                                       WHERE TB1.DOC_ID = ?\r\n"
                    + "                                         AND TB1.DATA_AUTH = ?\r\n"
                    + "                                         AND ROWNUM = 1)\r\n"
                    + "                   AND TA1.DATA_AUTH = ?)";
        }
        proGroupMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{docId, dataAuth, dataAuth});
        return proGroupMap;
    }

    /**
     * @param techId
     * @param groupSeq
     * @param dataAuth
     * @return List<Map < String, Object>>
     * @MethodName: getDocProBackGroup
     * @Description: 获取当前单据产品的可回流工序
     * @author wangxiang
     * @date 2023-02-08 19:29:35
     */
    public static List<Map<String, Object>> getDocProBackGroup(String techId, String groupSeq, String dataAuth) {
        String sql = "";
        List<Map<String, Object>> backGroupList = new ArrayList<Map<String, Object>>();
        sql = "SELECT\r\n" + "	T1.GROUP_CODE,\r\n" + "	T1.GROUP_NAME \r\n" + "FROM\r\n"
                + "	T_CO_TECHNICS_ROUTE_GROUP T1\r\n"
                + "	LEFT JOIN T_CO_GROUP T2 ON T2.GROUP_CODE = T1.GROUP_CODE \r\n"
                + "	AND T1.DATA_AUTH = T2.DATA_AUTH \r\n" + "WHERE\r\n" + "	T1.TECH_ID = ? \r\n"
                + "	AND NVL(T1.GROUP_REAL_SEQ,T1.GROUP_SEQ) <= ? \r\n" + "	AND T1.DATA_AUTH = ? \r\n" + "	AND T1.GROUP_TYPE <> '3' \r\n"
                + "	AND T2.GROUP_TYPE <> '3' ";
        backGroupList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{techId, Integer.valueOf(groupSeq), dataAuth});
        backGroupList = ServiceFacade.getDaoSupport().convertMapKey(backGroupList, MapKeyCaseType.UPPER);
        return backGroupList;
    }

    /**
     * @param dataAuth
     * @param itemSn   void
     * @MethodName: editEndRoute
     * @Description: 修改产品在制表 将结束流程改为N,制令单 工单 状态修改为投产
     * @author wangxiang
     * @date 2023-02-08 19:49:59
     */
    public static void editEndRoute(String auth, String itemSn) {
        String updSql = " UPDATE T_WIP_TRACKING\r\n" + "   SET ROUTE_END = 'N', SC_END = 'N'\r\n"
                + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ? ";
        ServiceFacade.getDaoSupport().executeSQL(updSql, new Object[]{itemSn, auth});

        updSql = "UPDATE T_PM_MO_BASE T1\r\n" + "   SET STATUS = '2'\r\n"
                + " WHERE MO_NUMBER IN (SELECT TA1.MO_NUMBER\r\n"
                + "                          FROM T_WIP_TRACKING TA1\r\n"
                + "                         WHERE TA1.PRO_SN = ?\r\n"
                + "                           AND TA1.DATA_AUTH = ?)\r\n" + "   AND DATA_AUTH = ?";
        ServiceFacade.getDaoSupport().executeSQL(updSql, new Object[]{itemSn, auth, auth});

        updSql = "UPDATE T_PM_PROJECT_BASE T1\r\n" + "   SET STATUS = '2'\r\n" + " WHERE ID IN\r\n"
                + "       (SELECT TC1.PROJECT_ID\r\n" + "          FROM T_PM_MO_BASE TC1\r\n"
                + "         WHERE TC1.MO_NUMBER IN (SELECT TA1.MO_NUMBER\r\n"
                + "                                   FROM T_WIP_TRACKING TA1\r\n"
                + "                                  WHERE TA1.PRO_SN = ?\r\n"
                + "                                    AND TA1.DATA_AUTH = ?)\r\n"
                + "           AND TC1.DATA_AUTH = ?)\r\n" + "   AND DATA_AUTH = ?";
        ServiceFacade.getDaoSupport().executeSQL(updSql, new Object[]{itemSn, auth, auth, auth});
    }

    /**
     * @Description:校验当前FQC校验单是否对FQC必检SN进行校验
     * @Author: yy
     * @ChangeLog: 2022-11-09 yy 创建方法
     */
    public static int getFqcCheckNotInspectCount(String docId, String dataAuth) {
        String sql = "SELECT T.ITEM_SN\r\n" + "  FROM T_QM_INSPECT_PARENT_INFO T\r\n" + "  WHERE T.DOC_ID = ?\r\n"
                + "   AND T.IS_FQC_CHECK = 'Y'\r\n" + "   AND (T.TEST_RESULT IS NULL OR T.TEST_RESULT = '')\r\n"
                + "   AND T.DATA_AUTH = ?";
        List<Map<String, Object>> snRelidList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docId, dataAuth});
        return snRelidList == null ? 0 : snRelidList.size();
    }

    /**
     * @param docId    检验单Id
     * @param dataAuth 组织机构
     * @Description: 获取校验方案信息
     * @Author: yy
     * @ChangeLog: 2022-11-07 yy 创建方法
     */
    public static Map<String, Object> getFqcSchemeInfo(String docId, String dataAuth) {
        String countSql = "SELECT T1.OK_REFLOW_GROUP\r\n" + "          FROM T_QM_FQC_SCHEME T1 \r\n"
                + "         WHERE T1.ID IN (SELECT TA1.SCHEME_ID \r\n"
                + "                           FROM T_QM_INSPECT_INFO TA1 \r\n"
                + "                          WHERE TA1.ID = ? \r\n"
                + "                            AND TA1.DATA_AUTH = ?) ";
        Map<String, Object> schemeMap = ServiceFacade.getDaoSupport().queryForMap(countSql,
                new Object[]{docId, dataAuth});
        return schemeMap;
    }

    /**
     * @Description:获取同组别 未处理的SN
     * @Author: yy
     * @ChangeLog: 2022-11-18 yy 创建方法
     */
    public static List<Map<String, Object>> getSnRelidList(String proSn, String docId, String dataAuth) {
        String sql = "SELECT *\r\n" + "                FROM T_QM_INSPECT_PARENT_INFO T1\r\n"
                + "               WHERE T1.ITEM_SN IN\r\n" + "                     (SELECT PRO_SN\r\n"
                + "                        FROM T_WIP_TRACKING TA1\r\n"
                + "                       WHERE TA1.SN_RELID IN\r\n"
                + "                             (SELECT TB1.SN_RELID\r\n"
                + "                                FROM T_WIP_TRACKING TB1\r\n"
                + "                               WHERE TB1.PRO_SN = ?\r\n"
                + "								  AND TB1.DATA_AUTH = ?))\r\n"
                + "                AND (T1.HANDLE IS NULL OR T1.HANDLE = '' OR T1.HANDLE = '1' OR T1.HANDLE = '0')\r\n"
                + "                AND T1.DATA_AUTH = ?\r\n"
                + "								AND T1.ITEM_SN NOT IN (?)\r\n"
                + "								AND T1.DOC_ID = ? ";
        List<Map<String, Object>> snRelidList = ServiceFacade.getDaoSupport().queryForMapList(sql,
                new Object[]{proSn, dataAuth, dataAuth, proSn, docId});
        return snRelidList;
    }

    /**
     * @Description: 添加库存复检明细
     * @Param: docNo 单号
     * @Param: dataAuth 组织机构
     * @Param: itemSn 物料sn
     * @Param: itemQty 物料数量
     * @Param: itemCode 物料料号
     * @Author: wzy
     * @ChangeLog: 2020-9-8 wzy 创建方法 insertSnLog sr 添加pg判断 2021年8月9日
     */
    public static void insertRecheckDetail(String itemSn, String oldItemSn, String itemQty, String userId,
                                           String dataAuth) {

        String insSql = "";

        UserDetail user = ServiceFacade.getUserDetailService().getUserDetail(userId);

        insSql = "INSERT INTO T_QM_RECHECK_DETAIL\r\n" + "  (ID,\r\n" + "   DATA_AUTH,\r\n" + "   DEPT_ID,\r\n"
                + "   CREATE_USER,\r\n" + "   CREATE_TIME,\r\n" + "   DOC_ID,\r\n" + "   IN_TIME,\r\n"
                + "   IN_USER,\r\n" + "   IS_INSPECT,\r\n" + "   ITEM_LOT,\r\n" + "   ITEM_QTY,\r\n" + "   ITEM_SN,\r\n"
                + "   QC_STATUS,\r\n" + "   DISTRICT_ID,\r\n" + "   STORAGE_ID,\r\n" + "   WH_ID)\r\n"
                + "  SELECT F_C_GETNEWID(),\r\n" + "         ?,\r\n" + "         DEPT_ID,\r\n" + "         ?,\r\n"
                + "         ?,\r\n" + "         DOC_ID,\r\n" + "         ?,\r\n" + "         ?,\r\n"
                + "         IS_INSPECT,\r\n" + "         ITEM_LOT,\r\n" + "         ?,\r\n" + "         ?,\r\n"
                + "         QC_STATUS,\r\n" + "         DISTRICT_ID,\r\n" + "         STORAGE_ID,\r\n"
                + "         WH_ID\r\n" + "    FROM T_QM_RECHECK_DETAIL\r\n" + "   WHERE ITEM_SN = ?\r\n"
                + "     AND DATA_AUTH = ?\r\n";
        double itemQtyInt = (null != itemQty) && (!"".equals(itemQty)) ? Double.parseDouble(itemQty) : 0;
        ServiceFacade.getDaoSupport().executeSQL(insSql, new Object[]{dataAuth, userId, DateKit.currentTime(),
                DateKit.currentTime(), userId, itemQtyInt, itemSn, oldItemSn, dataAuth});
    }

    public static String findItemLot(String itemSn) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        IWrapper<WmsStockInfo> queryWrapper = WrapperBuilder.create(WmsStockInfo.class);
        queryWrapper = queryWrapper.eq(WmsStockInfo::getItemSn, itemSn);
        WmsStockInfo wmsStockInfo = daoSupport.queryForBean(queryWrapper);


        return wmsStockInfo.getItemLot();

    }

    /**
     * 判断检验单是否已开出库单
     *
     * @param dataAuth
     * @param docNo
     * @return
     */
    public static Boolean checkReviewLog(String docNo, String dataAuth) {
        String sql = "SELECT COUNT(1) FROM T_CO_ITEM_SN_LOG\n" +
                "WHERE DOC_TYPE = 'DJ14'\n" +
                "AND OPERATE_TYPE = '检验审核'\n" +
                "AND DOC_NO = ?\n" +
                "AND DATA_AUTH = ? ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, docNo, dataAuth);
        if (count > 0) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 根据产品SN和组织机构获取库存数量
     *
     * @param dataAuth 组织机构
     * @param proSn    产品SN
     * @return
     */
    public static Map<String, Object> getProQty(String proSn, String dataAuth) {
        String sql = "SELECT\n" +
                "\tSUM(ITEM_QTY) AS PRO_QTY\n" +
                "FROM\n" +
                "\tT_WMS_STOCK_INFO T \n" +
                "WHERE\n" +
                "\t(\n" +
                "\t\tT.ITEM_SN = :proSn \n" +
                "\t\tOR T.PACK_FIRST = :proSn \n" +
                "\t\tOR T.PACK_SECOND = :proSn \n" +
                "\t\tOR T.PACK_THIRD = :proSn \n" +
                "\t\tOR T.PACK_FORTH = :proSn \n" +
                "\t) \n" +
                "\tAND DATA_AUTH = :dataAuth";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("proSn", proSn);
        paramMap.put("dataAuth", dataAuth);
        Map<String, Object> resultMap = daoSupport.queryForMap(sql, paramMap);
        resultMap = ServiceFacade.getDaoSupport().convertMapKey(resultMap, MapKeyCaseType.UPPER);
        return resultMap;
    }

    public static void editInvalidDateByNo(String docNo, String dataAuth) { 
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        // 更改查询sql语句 修改条件增加保质期与当前时间比较 2025/03/07 lj #41285  
        String sql = "SELECT\n" +
                "\tT2.ITEM_SN,\n" +
                "\tT5.CYCLE AS STOCK_CYCLE\n" +
                "FROM\n" +
                "\tT_QM_INSPECT_INFO T1\n" +
                "\tINNER JOIN T_QM_INSPECT_PARENT_INFO T2 ON T1.ID = T2.DOC_ID\n" +
                "\tINNER JOIN T_CO_ITEM T3 ON T1.ITEM_CODE_ID = T3.ID\n" +
                "\tLEFT JOIN T_CO_ITEM_EXTEND T4 ON T3.ID = T4.ITEM_ID \n" +
                "\tINNER JOIN T_WMS_RECHECK_SCHEME T5 ON T5.ID = T4.RECHECK_ID\n" +
                "WHERE\n" +
                "\tT1.ID = ? \n" +
                "\tAND T1.DATA_AUTH = ? \n" +
                "\tAND T2.HANDLE = '1' ";
        List<Map<String, Object>> mapList = daoSupport.queryForMapList(sql, docNo, dataAuth);
        for (Map<String, Object> map : mapList) {
            Map<String, Object> convertMap = MapKit.convertMapKey(map, MapKeyCaseEnum.UPPER);
            if (StrKit.isBlank(MapKit.getStr(convertMap, "STOCK_CYCLE"))) {
                sql = "UPDATE T_WMS_STOCK_INFO \n" +
                        "SET INVALID_DATE = NULL \n" +
                        "WHERE\n" +
                        "\tITEM_SN = ? \n" +
                        "\tAND DATA_AUTH = ?";
                daoSupport.executeSQL(sql, convertMap.get("ITEM_SN"), dataAuth);
            } else {
                sql = "UPDATE T_WMS_STOCK_INFO \n" +
                        (EnumDbType.PG_DB_TYPE.getDbType().equals(daoSupport.getDbType().getName()) ?
                                "SET INVALID_DATE = NOW( ) + ( ? || ' day' ) :: INTERVAL \n" :
                                "SET INVALID_DATE = SYSDATE + ? \n") +
                        "WHERE\n" +
                        "\tITEM_SN = ? \n" +
                        "\tAND DATA_AUTH = ?" +
                        (EnumDbType.PG_DB_TYPE.getDbType().equals(daoSupport.getDbType().getName()) ?
                                " AND COALESCE(INVALID_DATE::TEXT) <> '' AND INVALID_DATE < NOW( )  \n" :
                                " AND INVALID_DATE IS NOT NULL AND INVALID_DATE < SYSDATE  \n") ;


//                t. < (SELECT sysdate
                daoSupport.executeSQL(sql, convertMap.get("STOCK_CYCLE"), convertMap.get("ITEM_SN"), dataAuth);
            }
        }
    }

}
