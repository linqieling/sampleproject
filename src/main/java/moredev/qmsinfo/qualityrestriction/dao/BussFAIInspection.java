package moredev.qmsinfo.qualityrestriction.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.log.TableOperateLoger;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.qmsinfo.faimodule.model.entity.QmFaiDocInfo;
import moredev.qmsinfo.faimodule.model.entity.QmFaiSnInfo;
import moredev.qmsinfo.faimodule.model.entity.QmFaiSnItem;
import net.bytebuddy.asm.Advice.This;

/**
 * @author wangxiang
 * @ClassName: BussFAIInspection
 * @Description: 首件检验信息管理进行操作，增删改查
 * @date 2022-11-17 16:11:12
 */
@Component
public class BussFAIInspection {
    private static Logger logger = LoggerFactory.getLogger(This.class);

    /**
     * @Description: 获取产品在制信息
     * @Param: proSn 产品SN dataAuth 组织机构
     * @Return: Map
     * @Author: zxm
     * @ChangeLog: 2022-10-31 zxm 创建方法
     */
    public static Map<String, Object> getTrackingInfo(String proSn, String dataAuth) {
        String sql = " SELECT *\r\n" +
                "  FROM (SELECT T2.ID AS DETAIL_ID, T.*, T1.PARENT_SN\r\n" +
                "          FROM T_WIP_TRACKING T\r\n" +
                "          left join t_wip_detail t2\r\n" +
                "            on t.id = t2.wt_id\r\n" +
                "          LEFT JOIN T_CO_AREA T1\r\n" +
                "            ON T.WORK_STATIONID = T1.ID\r\n" +
                "         WHERE T.PRO_SN = ? \r\n" +
                "           AND T.DATA_AUTH = ? \r\n" +
                "         ORDER BY T2.CREATE_TIME DESC) A \r\n";

        if ("oracle".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            sql += " WHERE ROWNUM = 1 ";
        } else {
            sql += " LIMIT 1 ";
        }
        Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{proSn, dataAuth});
        return map;
    }


    /**
     * @Description:修改tracking产品的良品回流工序
     * @Author: zxm
     * @ChangeLog: 2022-5-19 zxm 创建方法
     */
    public static void editTrackingNextGroup(String proSn, String dataAuth, String nextGroupCode, String nextGroupSeq, String userId) {
        String editSql = "";
        editSql = "UPDATE T_WIP_TRACKING\r\n"
                + "   SET NEXT_GROUP_CODE = ?, NEXT_GROUP_SEQ=?, EDIT_USER = ?, EDIT_TIME = ?,ROUTE_END = 'N'\r\n"
                + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ?\r\n";
        ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[]{nextGroupCode, StrKit.isNotBlank(nextGroupSeq) ? Double.valueOf(nextGroupSeq) : null, userId,
                DateKit.currentTime(), proSn, dataAuth});
    }

    /**
     * @Description:修改tracking产品的良品回流工序
     * @Author: zxm
     * @ChangeLog: 2022-5-19 zxm 创建方法
     */
    public static void editTrackingNextGroupAndRouteEnd(String proSn, String dataAuth, String userId) {
        String editSql = "";
        editSql = "UPDATE T_WIP_TRACKING\r\n"
                + "   SET   EDIT_USER = ?, EDIT_TIME = ?,ROUTE_END = 'N'\r\n"
                + " WHERE PRO_SN = ?\r\n" + "   AND DATA_AUTH = ?\r\n";
        ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[]{userId, DateKit.currentTime(), proSn, dataAuth});
    }

    /**
     * @Description: 首检新增是选择工序要存在于制令单工艺钟
     * @Author: zxm
     * @ChangeLog: 2022-10-28 zxm 创建方法
     */
    public static int checkFAIGroupInMoTe(String qcGroupFlag, String groupId, String moNumber, String dataAuth) {
        int count = 0;

        String sql = " SELECT 1\r\n" +
                "  FROM T_CO_TECHNICS_ROUTE_GROUP T\r\n" +
                "  LEFT JOIN T_PM_MO_BASE T4\r\n" +
                "    ON T4.TECH_ID = T.TECH_ID\r\n" +
                " WHERE T4.MO_NUMBER = ?\r\n" +
                "   AND T4.DATA_AUTH = ?\r\n" +
                "   AND T.GROUP_ID = ?  ";
        if (qcGroupFlag.equals("Y")) {
            List<Map<String, Object>> maps = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{moNumber, dataAuth, groupId});
            count = maps.size();
        } else {
            sql = "   SELECT 1\r\n" +
                    "  FROM T_CO_TECHNICS_ROUTE_GROUP T\r\n" +
                    "  LEFT JOIN T_PM_MO_BASE T4\r\n" +
                    "    ON T4.TECH_ID = T.TECH_ID\r\n" +
                    " WHERE T4.MO_NUMBER = ?\r\n" +
                    "   AND T4.DATA_AUTH = ?\r\n" +
                    "   AND T.GROUP_ID = ? \r\n" +
                    " AND EXISTS (SELECT T1.GROUP_SEQ\r\n" +
                    "          FROM T_CO_TECHNICS_ROUTE_GROUP T1\r\n" +
                    "          LEFT JOIN T_PM_MO_BASE T3\r\n" +
                    "            ON T3.TECH_ID = T1.TECH_ID\r\n" +
                    "         WHERE T3.MO_NUMBER = ?\r\n" +
                    "           AND T3.DATA_AUTH = ?\r\n" +
                    "           AND T1.GROUP_SEQ >= T.GROUP_SEQ) ";
            List<Map<String, Object>> maps = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{moNumber, dataAuth, groupId, moNumber, dataAuth});
            count = maps.size();
        }
        return count;
    }

    /**
     * @Description: 获取配置中的抽检工序，维修工序，良品工序
     * @Param: schemeId 方案Id
     * @Return: Map
     * @Author: zxm
     * @ChangeLog: 2022-10-31 zxm 创建方法
     */
    public static Map checkFAIGroupInMo(String schemeId) {
        // 获取配置中的抽检工序，维修工序，良品工序
        String sqlSe = " SELECT * FROM T_QM_FAI_SCHEME T  WHERE ID = ?  ";
        Map map = ServiceFacade.getDaoSupport().queryForMap(sqlSe, new Object[]{schemeId});
        return map;
    }


    /**
     * @Description: 获取检验方案
     * @Author: yy
     * @ChangeLog: 2021-7-21 yy 创建方法
     */
    public static Map<String, Object> getItemCodeInfo(String itemCodeId, String dataAuth) {
        Map<String, Object> ItemModelMap = new HashMap<String, Object>();
        String sql = " SELECT T.*\r\n" +
                "  FROM T_CO_ITEM T\r\n" +
                " WHERE 1 = 1\r\n" +
                "   AND T.ID = ?  AND T.DATA_AUTH = ?";

        ItemModelMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{itemCodeId, dataAuth});

        return ItemModelMap;
    }

    /**
     * @Description: 获取检验方案
     * @Author: yy
     * @ChangeLog: 2021-7-21 yy 创建方法
     */
    public static CoItemExtend getCoItemExtendInfo(String bomId) {
        Map<String, Object> ItemModelMap = new HashMap<String, Object>();
        String sql = " SELECT T1.* " + "   FROM T_CO_ITEM T " + " left join t_co_item_extend t1 "
                + " on t.id = t1.item_id " + " left join t_co_bom t2  " + " on t2.ITEM_CODE_ID =t.id "
                + " WHERE T2.ID = ? OR T.ID = ?   ";

        List<CoItemExtend> coItemExtendList = ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[]{bomId, bomId},
                CoItemExtend.class);

//		CoItemExtend coItemExtend = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { bomId, bomId },
//				CoItemExtend.class);

        return coItemExtendList.get(0);
    }

    /**
     * @Description: 获取检验方案
     * @Author: yy
     * @ChangeLog: 2021-7-21 yy 创建方法
     */
    public static Map<String, Object> getSchemeInfo(String schemeId, String itemCodeId, String dataAuth) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> schemeMap = new HashMap<String, Object>();
        String sql = "SELECT T.ID,\r\n" +
                "       T2.CODE                FAI_TYPE,\r\n" +
                "       T2.VALUE               AS FAI_TYPE_NAME,\r\n" +
                "       T.SCHEME_NAME,\r\n" +
                "       --T5.ITEM_MODEL,\r\n" +
                "       T5.ITEM_CODE,\r\n" +
                "       T.QC_GROUP,\r\n" +
                "       T3.GROUP_NAME          AS QC_GROUP_NAME,\r\n" +
                "       T.OK_REFLOW_GROUP,\r\n" +
                "       T4.GROUP_CODE          AS OK_REFLOW_GROUP_CODE,\r\n" +
                "       T4.GROUP_NAME          AS OK_REFLOW_GROUP_NAME,\r\n" +
                "       T.REPAIRE_REFLOW_GROUP,\r\n" +
                "       T6.GROUP_CODE          AS REPAIRE_REFLOW_GROUP_CODE,\r\n" +
                "       T6.GROUP_NAME          AS REPAIRE_REFLOW_GROUP_NAME,\r\n" +
                "       T.QC_QTY,\r\n" +
                "       T.IS_VALID,\r\n" +
                "       T.PASS_QTY             PRO_PASS_QTY,\r\n" +
                "       T.PRODUCT_STEP,\r\n" +
                "       T7.VALUE               AS PRODUCT_STEP_NAME,\r\n" +
                "       T.PRODUCT_SIDE,\r\n" +
                "       T8.VALUE               AS PRODUCT_SIDE_NAME,\r\n" +
                "		T.TRRIG_SHIFT\r\n" +
                "  FROM T_QM_FAI_SCHEME T\r\n" +
                "  LEFT JOIN T_QM_FAI_SCHEME_ITEM T1\r\n" +
                "    ON T.ID = T1.SCHEME_ID\r\n" +
                "  LEFT JOIN SY_DICT_VAL T2\r\n" +
                "    ON T2.DICT_CODE = 'FAI_TYPE'\r\n" +
                "   AND T2.CODE = '1'\r\n" +
                "  LEFT JOIN T_CO_GROUP T3\r\n" +
                "    ON T3.ID = T.QC_GROUP\r\n" +
                "  LEFT JOIN T_CO_GROUP T4\r\n" +
                "    ON T4.ID = T.OK_REFLOW_GROUP\r\n" +
                "  LEFT JOIN T_CO_ITEM T5\r\n" +
                "    ON T1.ITEM_CODE_ID = T5.ID\r\n" +
                "   AND T1.DATA_AUTH = T5.DATA_AUTH\r\n" +
                "  LEFT JOIN T_CO_GROUP T6\r\n" +
                "    ON T6.ID = T.REPAIRE_REFLOW_GROUP\r\n" +
                "  LEFT JOIN SY_DICT_VAL T7\r\n" +
                "    ON T7.DICT_CODE = 'PRODUCT_STEP'\r\n" +
                "   AND T7.CODE = T.PRODUCT_STEP\r\n" +
                "  LEFT JOIN SY_DICT_VAL T8\r\n" +
                "    ON T8.DICT_CODE = 'PRODUCT_SIDE'\r\n" +
                "   AND T8.CODE = T.PRODUCT_SIDE\r\n" +
                " WHERE T.ID = ? \r\n" +
                " AND T1.ITEM_CODE_ID= ? AND T1.DATA_AUTH = ?";
        String dbType = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbType.equals("pg")) {
            sql += " LIMIT 1 ";
        }else {
            sql += " AND ROWNUM = 1 "; 
        }
        schemeMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{schemeId, itemCodeId, dataAuth});
        ServiceFacade.getDaoSupport().convertMapKey(schemeMap, MapKeyCaseType.UPPER);
        return schemeMap;
    }

    /**
     * @Description: 是否存在产品sn信息
     * @Author: zxm
     * @Editer YJH | 2023/12/12 | 根据业务需求，将dataAuth改为手动传参
     * @ChangeLog: 2022-10-26 zxm 创建方法
     */
    public static int checkTestProSnDetailInfo(String moNumber, String proSn, String dataAuth) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String sql = "SELECT count(1) FROM T_WIP_TRACKING T LEFT JOIN T_PM_MO_BASE T1 ON T1.MO_NUMBER = T.MO_NUMBER " +
                " AND T1.DATA_AUTH = T.DATA_AUTH  WHERE 1 = 1  AND T1.MO_NUMBER =? AND T.PRO_SN=? AND T1.DATA_AUTH = ?";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{moNumber, proSn, dataAuth});
        return count;
    }

    /**
     * @Description: 是否存在产品sn信息
     * @Author: zxm
     * @ChangeLog: 2022-10-26 zxm 创建方法
     */
    public static int checkTestFAIProSn(String dataId, String proSn, String dataAuth) {
        String sql = " SELECT count(1)\r\n" +
                "  FROM T_QM_FAI_SN_INFO T\r\n" +
                "  LEFT JOIN T_QM_FAI_DOC_INFO T1\r\n" +
                "    ON T1.ID = T.DOC_ID\r\n" +
                " WHERE 1 = 1\r\n" +
                "   AND T.DOC_ID <> ?\r\n" +
                "   AND T.PRO_SN = ?\r\n" +
                "   AND T.DATA_AUTH = ?\r\n" +
                "   AND T1.DOC_STATUS <> '4' ";

        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataId, proSn, dataAuth});
        return count;
    }
    public static int checkTestFAIProSn1(String dataId, String proSn, String dataAuth,String testType) {
        String sql = " SELECT count(1)\r\n" +
                "  FROM T_QM_FAI_SN_INFO T\r\n" +
                "  LEFT JOIN T_QM_FAI_DOC_INFO T1\r\n" +
                "    ON T1.ID = T.DOC_ID\r\n" +
                " WHERE 1 = 1\r\n" +
                "   AND T.DOC_ID <> ?\r\n" +
                "   AND T.PRO_SN = ?\r\n" +
                "   AND T.DATA_AUTH = ?\r\n" +
                "   AND T1.TEST_TYPE = ?\r\n" +
                "   AND T1.DOC_STATUS <> '4' ";  

        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataId, proSn, dataAuth,testType});
        return count;
    }

    /**
     * @Description: 产品sn信息是否已经维修
     * @Author: zxm
     * @ChangeLog: 2022-10-26 zxm 创建方法
     */
    public static int checkTestFAINgProSn(String dataId, String proSn, String dataAuth) {
        String sql = " SELECT count(1)\r\n" +
                "  FROM T_QM_FAI_SN_INFO T\r\n" +
                "  LEFT JOIN T_QM_FAI_DOC_INFO T1\r\n" +
                "    ON T1.ID = T.DOC_ID\r\n" +
                " WHERE 1 = 1\r\n" +
                "   AND T.DOC_ID <> ?\r\n" +
                "   AND T.PRO_SN = ?\r\n" +
                "   AND T.DATA_AUTH = ?\r\n" +
                "   AND T1.DOC_STATUS = '4'\r\n" +
                "   AND IS_REPAIRED = 'N'\r\n" +
                "   AND t.TEST_RESULT = '2' ";

        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataId, proSn, dataAuth});
        return count;
    }

    /**
     * @Description: 检验单中是否存在产品sn信息
     * @Author: zxm
     * @ChangeLog: 2022-10-26 zxm 创建方法
     */
    public static int checkTestFAISourceProSn(String dataId, String proSn, String dataAuth) {
        String sql = "SELECT count(1) " +
                " FROM T_QM_FAI_DOC_INFO T1 " +
                " WHERE 1 = 1 " +
                " AND T1.ID = ? " +
                " AND T1.DATA_SOURCE = '1' ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataId});
        if (count > 0) {
            sql = "SELECT count(1) FROM T_QM_FAI_SN_INFO T  WHERE 1 = 1 " +
                    " AND T.DOC_ID = ? AND T.PRO_SN=? and T.DATA_AUTH=? ";
            count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataId, proSn, dataAuth});
        } else {
            count = 1;
        }
        return count;
    }

    /**
     * @Description: 该产品sn的当前工序是否与抽检工序一致
     * @Author: zxm
     * @ChangeLog: 2022-10-28 zxm 创建方法
     */
    public static int checkTestFAIQcGroupProSn(String dataId, String proSn, String dataAuth) {
        String sql = " SELECT count(1)\r\n" +
                "    FROM T_QM_FAI_SCHEME T1\r\n" +
                "   WHERE T1.ID =\r\n" +
                "         (SELECT T2.SCHEME_ID\r\n" +
                "            FROM T_QM_FAI_DOC_INFO T2\r\n" +
                "           WHERE T2.ID = ? )\r\n" +
                "     AND T1.QC_GROUP = (SELECT T4.ID\r\n" +
                "                          FROM T_WIP_TRACKING T3\r\n" +
                "                          LEFT JOIN T_CO_GROUP T4\r\n" +
                "                            ON T3.GROUP_CODE = T4.GROUP_CODE\r\n" +
                "                           AND T3.DATA_AUTH = T4.DATA_AUTH\r\n" +
                "                         WHERE 1 = 1\r\n" +
                "                           AND T3.PRO_SN = ?\r\n" +
                "                           AND T3.DATA_AUTH = ? ) ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataId, proSn, dataAuth});
        return count;
    }

    /**
     * @Description: 校验SN是否存在检验项目
     * @Author: yy
     * @ChangeLog: 2021-7-22 yy 创建方法
     */
    public static int checkFAITestItem(String dataId, String proSn) {
        String sql = "SELECT count(1) FROM T_QM_FAI_SN_ITEM WHERE DOC_ID=? AND PRO_SN=?";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataId, proSn});
        return count;
    }

    /**
     * @Description: 获取FAI默认项目（工序+产品料号）
     * @Author: yy
     * @ChangeLog: 2021-7-22 yy 创建方法
     */
    public static List<Map<String, Object>> getFAIDefaultTestItemInfo(String groupCodeId, String dataAuth, String itemCodeId) {
        String sql = "select \r\n" +
                "       T2.TEST_ITEM_TYPE,\r\n" +
                "       T4.VALUE          AS TEST_ITEM_TYPE_NAME,\r\n" +
                "       T1.TEST_ITEM_SN,\r\n" +
                "       T2.TEST_ITEM_NAME,\r\n" +
                "       T1.TEST_RANGE,\r\n" +
                "       T5.VALUE          AS TEST_RANGE_NAME,\r\n" +
                "       T1.TEST_UNIT,\r\n" +
                "       T6.VALUE          AS TEST_UNIT_NAME,\r\n" +
                "       T1.MAX_VALUE,\r\n" +
                "       T1.MIN_VALUE,\r\n" +
                "       COALESCE(T2.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG \r\n" +
                "  from T_QM_TEST_ITEM_SETTING_SUB T1\r\n" +
                "  LEFT JOIN T_QM_TEST_ITEM T2\r\n" +
                "    ON T1.TEST_ITEM_SN = T2.TEST_ITEM_SN\r\n" +
                "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                "  LEFT JOIN T_QM_TEST_ITEM_SETTING t3\r\n" +
                "    on t1.ITEM_SETTING_ID = t3.id\r\n" +
                "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                "    ON T4.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                "   AND T4.CODE = T2.TEST_ITEM_TYPE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T5\r\n" +
                "    ON T5.DICT_CODE = 'TEST_RANGE'\r\n" +
                "   AND T5.CODE = T1.TEST_RANGE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T6\r\n" +
                "    ON T6.DICT_CODE = 'TEST_UNIT'\r\n" +
                "   AND T6.CODE = T1.TEST_UNIT \r\n" +
                "  LEFT JOIN T_CO_GROUP T7\r\n" +
                "    ON T7.GROUP_CODE = T3.GROUP_CODE\r\n" +
                "   AND T7.DATA_AUTH = T3.DATA_AUTH\r\n" +
                " WHERE T3.TEST_STEP = '4'\r\n" +
                "   AND T3.DATA_AUTH = ? \r\n" +
                " AND T7.ID = ? \r\n" +
                "   AND T3.ITEM_CODE_ID = ? ";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new
                Object[]{dataAuth, groupCodeId, itemCodeId});
        //return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, itemCodeId });
    }

    /**
     * @Description: 获取FAI默认项目（机型+产品料号）
     * @Author: yy
     * @ChangeLog: 2021-7-22 yy 创建方法
     */
    public static List<Map<String, Object>> getFAIDefaultTestModelInfo(String groupCode, String dataAuth, String itemCodeId) {
        List<Map<String, Object>> proList = new ArrayList<Map<String, Object>>();
        Map<String, Object> proMap = new HashMap<String, Object>();

        String sql = " SELECT T.*\r\n" +
                "  FROM T_CO_ITEM T\r\n" +
                " WHERE 1 = 1\r\n" +
                "   AND T.ID = ?  AND T.DATA_AUTH = ?";
        proMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{itemCodeId, dataAuth});
        String itemModel = proMap.get("ITEM_MODEL") != null ? proMap.get("ITEM_MODEL").toString() : "";
        if (!itemModel.equals("")) {
            sql = "select \r\n" +
                    "       T2.TEST_ITEM_TYPE,\r\n" +
                    "       T4.VALUE          AS TEST_ITEM_TYPE_NAME,\r\n" +
                    "       T1.TEST_ITEM_SN,\r\n" +
                    "       T2.TEST_ITEM_NAME,\r\n" +
                    "       T1.TEST_RANGE,\r\n" +
                    "       T5.VALUE          AS TEST_RANGE_NAME,\r\n" +
                    "       T1.TEST_UNIT,\r\n" +
                    "       T6.VALUE          AS TEST_UNIT_NAME,\r\n" +
                    "       T1.MAX_VALUE,\r\n" +
                    "       T1.MIN_VALUE,\r\n" +
                    "       COALESCE(T2.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG \r\n" +
                    "  from T_QM_TEST_ITEM_SETTING_SUB T1\r\n" +
                    "  LEFT JOIN T_QM_TEST_ITEM T2\r\n" +
                    "    ON T1.TEST_ITEM_SN = T2.TEST_ITEM_SN\r\n" +
                    "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_QM_TEST_ITEM_SETTING t3\r\n" +
                    "    on t1.ITEM_SETTING_ID = t3.id\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                    "    ON T4.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                    "   AND T4.CODE = T2.TEST_ITEM_TYPE\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T5\r\n" +
                    "    ON T5.DICT_CODE = 'TEST_RANGE'\r\n" +
                    "   AND T5.CODE = T1.TEST_RANGE\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T6\r\n" +
                    "    ON T6.DICT_CODE = 'TEST_UNIT'\r\n" +
                    "   AND T6.CODE = T1.TEST_UNIT\r\n" +
                    " WHERE T3.TEST_STEP = '4'\r\n" +
                    "   AND T3.DATA_AUTH = ? \r\n" +
                    "   AND T3.ITEM_MODEL = ? \r\n" +
                    "   AND T3.ITEM_CODE_ID = ? ";
            proList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataAuth, itemModel, itemCodeId});
        }
        return proList;
    }

    /**
     * @Description: 获取FAI默认项目（产品料号/物料料号）
     * @Author: yy
     * @ChangeLog: 2021-7-22 yy 创建方法
     */
    public static List<Map<String, Object>> getFAIDefaultTestItemIdInfo(String dataAuth, String itemCodeId) {
        List<Map<String, Object>> proList = new ArrayList<Map<String, Object>>();

        String sql = "select \r\n" +
                "       T2.TEST_ITEM_TYPE,\r\n" +
                "       T4.VALUE          AS TEST_ITEM_TYPE_NAME,\r\n" +
                "       T1.TEST_ITEM_SN,\r\n" +
                "       T2.TEST_ITEM_NAME,\r\n" +
                "       T1.TEST_RANGE,\r\n" +
                "       T5.VALUE          AS TEST_RANGE_NAME,\r\n" +
                "       T1.TEST_UNIT,\r\n" +
                "       T6.VALUE          AS TEST_UNIT_NAME,\r\n" +
                "       T1.MAX_VALUE,\r\n" +
                "       T1.MIN_VALUE,\r\n" +
                "       COALESCE(T2.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG \r\n" +
                "  from T_QM_TEST_ITEM_SETTING_SUB T1\r\n" +
                "  LEFT JOIN T_QM_TEST_ITEM T2\r\n" +
                "    ON T1.TEST_ITEM_SN = T2.TEST_ITEM_SN\r\n" +
                "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                "  LEFT JOIN T_QM_TEST_ITEM_SETTING t3\r\n" +
                "    on t1.ITEM_SETTING_ID = t3.id\r\n" +
                "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                "    ON T4.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                "   AND T4.CODE = T2.TEST_ITEM_TYPE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T5\r\n" +
                "    ON T5.DICT_CODE = 'TEST_RANGE'\r\n" +
                "   AND T5.CODE = T1.TEST_RANGE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T6\r\n" +
                "    ON T6.DICT_CODE = 'TEST_UNIT'\r\n" +
                "   AND T6.CODE = T1.TEST_UNIT\r\n" +
                " WHERE T3.TEST_STEP = '4'\r\n" +
                "   AND T3.DATA_AUTH = ? \r\n" +
                "   AND T3.SETTING_TYPE IN ('4','0') \r\n" +
                "   AND T3.ITEM_CODE_ID = ? ";
        proList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataAuth, itemCodeId});

        return proList;
    }

    /**
     * @Description: 获取FAI默认项目
     * @Author: yy
     * @ChangeLog: 2021-7-22 yy 创建方法
     */
    public static List<Map<String, Object>> getFAIDefaultTestItem(String dataAuth) {
        String sql = "SELECT T.TEST_ITEM_TYPE,\r\n" +
                "       T2.VALUE         AS TEST_ITEM_TYPE_NAME,\r\n" +
                "       T.TEST_ITEM_SN,\r\n" +
                "       T.TEST_ITEM_NAME,\r\n" +
                "       T.TEST_RANGE,\r\n" +
                "       T3.VALUE         AS TEST_RANGE_NAME,\r\n" +
                "       T.TEST_UNIT,\r\n" +
                "       T4.VALUE         AS TEST_UNIT_NAME,\r\n" +
                "       T.MAX_VALUE,\r\n" +
                "       T.MIN_VALUE,\r\n" +
                "       COALESCE(T.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG\r\n" +
                "  FROM T_QM_TEST_ITEM T\r\n" +
                "  LEFT JOIN SY_DICT_VAL T2\r\n" +
                "    ON T2.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                "   AND T2.CODE = T.TEST_ITEM_TYPE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T3\r\n" +
                "    ON T3.DICT_CODE = 'TEST_RANGE'\r\n" +
                "   AND T3.CODE = T.TEST_RANGE\r\n" +
                "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                "    ON T4.DICT_CODE = 'TEST_UNIT'\r\n" +
                "   AND T4.CODE = T.TEST_UNIT\r\n" +
                " WHERE T.TEST_STEP = '4'\r\n" +
                "   AND T.DATA_AUTH = ?\r\n" +
                "   AND T.IS_DEFAULT='Y'";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataAuth});
    }

    /**
     * @Description: 获取FAI prosn项目
     * @Author: yy
     * @ChangeLog: 2021-7-22 yy 创建方法
     */
    public static List<Map<String, Object>> getFAIProSnTestItemInfo(String dataId, String proSn) {
        String sql = "SELECT T.DATA_AUTH,T.DEPT_ID,T.CREATE_USER,T.CREATE_TIME,"
                + " T1.ID,T.TEST_ITEM_TYPE,T2.VALUE AS TEST_ITEM_TYPE_NAME,T.TEST_ITEM_SN,"
                +
                " T.TEST_ITEM_NAME,T.TEST_RANGE,T3.VALUE AS TEST_RANGE_NAME,T.TEST_UNIT,T4.VALUE AS TEST_UNIT_NAME," +
                " T.MAX_VALUE,T.MIN_VALUE,T.TEST_FILE,T.TEST_IMAGE, \r\n" +
                "        T.TEST_VALUE,T.ERROR_CODE,T.TEST_RESULT,T5.ERROR_NAME,\r\n" +
                "       COALESCE(T1.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG \r\n" +
                "                FROM T_QM_FAI_SN_ITEM T  " +
                "                LEFT JOIN T_QM_TEST_ITEM T1\r\n" +
                "                ON T.TEST_ITEM_SN = T1.TEST_ITEM_SN\r\n" +
                "                AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
                "                LEFT JOIN SY_DICT_VAL T2  \r\n" +
                "                ON T2.DICT_CODE='TEST_ITEM_TYPE'  \r\n" +
                "                AND T2.CODE=T.TEST_ITEM_TYPE  \r\n" +
                "                LEFT JOIN SY_DICT_VAL T3  \r\n" +
                "                ON T3.DICT_CODE='TEST_RANGE'  \r\n" +
                "                AND T3.CODE=T.TEST_RANGE  \r\n" +
                "                LEFT JOIN SY_DICT_VAL T4  \r\n" +
                "                ON T4.DICT_CODE='TEST_UNIT'  \r\n" +
                "                AND T4.CODE=T.TEST_UNIT \r\n" +
                "                LEFT JOIN T_CO_ERROR_CODE T5 \r\n" +
                "                ON T5.ERROR_CODE=T.ERROR_CODE \r\n" +
                "                AND T5.DATA_AUTH=T.DATA_AUTH \r\n" +
                "                 WHERE T.DOC_ID=? AND T.PRO_SN=?";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataId, proSn});
    }

    /**
     * @Description:校验首件检验单产品SN是否存在NG
     * @Author: yy
     * @ChangeLog: 2021-7-27 yy 创建方法
     */
    public static int checkFAISnNG(String docId) {
        int count;
        String sql = "SELECT count(1) FROM T_QM_FAI_SN_INFO WHERE  DOC_ID=? AND TEST_RESULT='2'";
        count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{docId});
        return count;
    }

	/**
	 * @Description:校验首件检验单产品SN是否存在NG
	 * @Author: yy
	 * @ChangeLog: 2021-7-27 yy 创建方法
	 */
	public static int checkFAISn(String docId) {
		int count;
		String sql = "SELECT count(1) FROM T_QM_FAI_SN_INFO WHERE  DOC_ID=? AND TEST_RESULT IS NULL";
		count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { docId });
		return count;
	}

    /**
     * @Description:修改首件检验单信息
     * @Author: yy
     * @ChangeLog: 2021-7-27 yy 创建方法
     */
    public static void editExamineFAIInfo(String dataId, String status, String testResult) throws JsonProcessingException {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String sql = "SELECT count(1) FROM T_QM_FAI_SN_INFO WHERE  DOC_ID=? AND TEST_RESULT IS NOT NULL";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { dataId });
        QmFaiDocInfo qmFaiDocInfo = ServiceFacade.getDaoSupport().find(dataId, QmFaiDocInfo.class);
        qmFaiDocInfo.setTestResult(testResult);
        qmFaiDocInfo.setDocStatus(status);
		qmFaiDocInfo.setQcQty(BigDecimal.valueOf(count));
        ServiceFacade.getDaoSupport().update(qmFaiDocInfo);
    }

    /**
     * @return
     * @Description: 获取抽检产品信息
     * @Author: yy
     * @ChangeLog: 2021-7-22 yy 创建方法
     */
    public static List<Map<String, Object>> getTestProInfo(String dataId) {
        String sql = "SELECT " +
                " T.ID, " +
                " T.PRO_SN AS PRODUCT_SN, " +
                " T.PROJECT_NO, " +
                " T2.PROJECT_NO AS PROJECT_NUMBER, " +
                " T.QC_TIME, " +
                " T.TEST_TIME, " +
                " T.TEST_RESULT, " +
                " T.MO_NUMBER " +
                "FROM " +
                " T_QM_FAI_SN_INFO T " +
                " LEFT JOIN T_PM_PROJECT_BASE T2 ON T2.ID = T.PROJECT_NO " +
                "WHERE " +
                " T.DOC_ID = ?";
        List<Map<String, Object>> lists = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataId});
        lists = ServiceFacade.getDaoSupport().convertMapKey(lists, MapKeyCaseType.UPPER);
        return lists;
    }

    /**
     * @Description:保存产品检验项目
     * @Author: yy
     * @ChangeLog: 2021-7-26 yy 创建方法
     */
    public static void saveFAIInspectionExamineItem(QmFaiSnItem qmFaiSnItem) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        try {
            QmFaiSnItem insert = ServiceFacade.getDaoSupport().insert(qmFaiSnItem);
            TableOperateLoger.SaveTablerOperateLog(insert.getClass().getAnnotation(Table.class).value(), userPrincipal.getDataAuth(),
                    userPrincipal.getUserId(), userPrincipal.getUserDetails().getName(), "2", JsonKit.toJson(insert),
                    "com.more.mes.qm.faiinspection.BussFAIInspection", insert.getId(), "1");
        } catch (Exception e) {
            // TODO: handle exception
            logger.error("保存产品检验项目：" + e);
        }
    }

    /**
     * @Description: 校验SN是否在当前工序检验单
     * @Author: yy
     * @ChangeLog: 2021-7-21 yy 创建方法
     */
    public static int checkFAIOutSn(String dataId, String proSn) {
        String sql = "SELECT count(1) FROM T_QM_FAI_SN_INFO WHERE  DOC_ID=? AND PRO_SN=?";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataId, proSn});
        return count;
    }

    /**
     * @Description: 获取准备检验的产品sn信息
     * @Author: zxm
     * @ChangeLog: 2021-10-26 zxm 创建方法
     */

    public static Map<String, Object> getFAIDocInfoBak(String dataId) {
        String sql = "SELECT " +
                " T.*, T1.AREA_SN, T2.MO_NUMBER " +
                "FROM " +
                " T_QM_FAI_DOC_INFO T " +
                " LEFT JOIN T_CO_AREA T1 ON T1.ID = T.AREA_ID " +
                " LEFT JOIN T_PM_MO_BASE T2 ON T2.ID = T.MO_NUMBER_ID " +
                "WHERE " +
                " 1 = 1  " +
                " AND T.ID = ?";
        return ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{});
    }

    /**
     * @Description: 获取准备检验的产品sn信息
     * @Author: zxm
     * @ChangeLog: 2021-10-26 zxm 创建方法
     */

    public static QmFaiDocInfo getFAIDocInfo(String dataId) {
        return ServiceFacade.getDaoSupport().find(dataId, QmFaiDocInfo.class);
    }

    /**
     * @Description:保存首件检验单产品SN信息
     * @Author: yy
     * @ChangeLog: 2021-9-30 yy 创建方法
     */
    public static void saveFAISnInfo(QmFaiSnInfo qmFaiSnInfo) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        try {
            QmFaiSnInfo insert = ServiceFacade.getDaoSupport().insert(qmFaiSnInfo);
            TableOperateLoger.SaveTablerOperateLog(insert.getClass().getAnnotation(Table.class).value(), userPrincipal.getDataAuth(),
                    userPrincipal.getUserId(), userPrincipal.getUserDetails().getName(), "2", JsonKit.toJson(insert),
                    "com.more.mes.qm.faiinspection.BussFAIInspection", insert.getId(), "1");
        } catch (Exception e) {
            // TODO: handle exception
            logger.error("保存首件检验单产品SN信息错误：" + e);
        }
    }

    /**
     * @Description: 删除首件检验单产品SN项目信息
     * @Author: yy
     * @ChangeLog: 2021-10-09 yy 创建方法
     */
    public static void delFAIInspectionSnItemInfo(String docId, String proSn) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT * FROM T_QM_FAI_SN_ITEM WHERE DOC_ID= ? and PRO_SN=?";
        List<QmFaiSnItem> qmFaiSnItems = daoSupport.queryForBeanList(sql, new Object[]{docId, proSn}, QmFaiSnItem.class);
        if (qmFaiSnItems != null && qmFaiSnItems.size() > 0) {
            for (int i = 0; i < qmFaiSnItems.size(); i++) {
                daoSupport.delete(qmFaiSnItems.get(i));
            }

        }
    }

    /**
     * @Description:修改产品SN信息 检验结果
     * @Author: yy
     * @ChangeLog: 2021-7-26 yy 创建方法
     */
    public static void editFAIInspectionSnInfo(String docId, String proSn, String testResult) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        try {
            DaoSupport daoSupport = ServiceFacade.getDaoSupport();
            String sql = "SELECT * FROM T_QM_FAI_SN_INFO WHERE DOC_ID= ? and PRO_SN=?";
            QmFaiSnInfo qmFaiSnInfo = daoSupport.queryForBean(sql, new Object[]{docId, proSn}, QmFaiSnInfo.class);
            qmFaiSnInfo.setTestUser(userPrincipal.getUserId());
            qmFaiSnInfo.setTestTime(new Date());
            qmFaiSnInfo.setTestResult(testResult);
            daoSupport.update(qmFaiSnInfo);
        } catch (Exception e) {
            // TODO: handle exception
            logger.error("修改产品SN信息  检验结果错误：" + e);
        }
    }

    /**
     * @Description: 获取检验产品sn信息 状态
     * @Author: yy
     * @ChangeLog: 2021-7-23 yy 创建方法
     */
    public static Map<String, Object> getTestResultInfo(String dataId) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT T.DOC_STATUS,T.TEST_RESULT,T.DATA_SOURCE,T.DOC_NO,T.QC_QTY,IS_STOP   \r\n" +
                "					     FROM T_QM_FAI_DOC_INFO T \r\n" +
                "					     WHERE T.ID=?";
        return daoSupport.queryForMap(sql, new Object[]{dataId});
    }

    /**
     * @Description: 获取检验产品sn信息
     * @Author: yy
     * @ChangeLog: 2021-7-23 yy 创建方法
     */
    public static Map<String, Object> getTestProSnInfo(String dataId, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT T.ID, \r\n" +
                "                 T.PRO_SN, \r\n" +
                "                 T.PROJECT_NO, \r\n" +
                "                 T2.PROJECT_NO AS PROJECT_NUMBER, \r\n" +
                "                 T.QC_TIME, \r\n" +
                "                 T.TEST_TIME, \r\n" +
                "                 T.TEST_RESULT, \r\n" +
                "                 T.MEMO, \r\n" +
                "                 T.MO_NUMBER \r\n" +
                "            FROM T_QM_FAI_SN_INFO T \r\n" +
                "           LEFT JOIN T_PM_PROJECT_BASE T2 \r\n" +
                "           ON T2.ID=T.PROJECT_NO \r\n" +
                "            WHERE T.DOC_ID = ? AND T.PRO_SN=?";
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql, new Object[]{dataId, dataAuth});
        return null != list && list.size() > 0 ? list.get(0) : new HashMap<String, Object>();

    }

    /**
     * @Description: 获取检验产品sn信息
     * @Author: yy
     * @ChangeLog: 2021-7-23 yy 创建方法
     */
    public static Map<String, Object> getTestProSnInfoByTrick(String dataId, String proSn) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "  SELECT T4.ID,T.PRO_SN,T6.PROJECT_NO,T6.PROJECT_NO AS PROJECT_NUMBER, "
                + "  T4.QC_TIME,T4.TEST_TIME,T4.TEST_RESULT,T4.MEMO,T.MO_NUMBER " + "  FROM T_WIP_TRACKING T "
                + "  LEFT JOIN T_CO_AREA T1  " + " ON T.WORK_STATIONID =T1.ID " + "  LEFT JOIN T_CO_GROUP T2  "
                + "  ON T1.GROUP_CODE = T2.GROUP_CODE " + "  AND T1.DATA_AUTH = T2.DATA_AUTH "
                + "  LEFT JOIN T_QM_FAI_DOC_INFO T3  " + "  ON T.MO_NUMBER = T3.MO_NUMBER  "
                + "  AND T2.ID = T3.QC_GROUP " + "  AND T.DATA_AUTH = T3.DATA_AUTH  "
                + "  LEFT JOIN T_QM_FAI_SN_INFO T4  " + "  ON T4.DOC_ID = T3.ID  " + "  LEFT JOIN T_PM_MO_BASE T5  "
                + "  ON T.MO_NUMBER = T5.MO_NUMBER   " + "   AND T.DATA_AUTH = T5.DATA_AUTH "
                + "  LEFT JOIN T_PM_PROJECT_BASE T6  " + "  ON T6.ID = T5.PROJECT_ID " + "  WHERE T.PRO_SN=?  "
                + "  AND T3.ID=?  ";
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql, new Object[]{proSn, dataId});
        return null != list && list.size() > 0 ? list.get(0) : new HashMap<String, Object>();

    }

    /**
     * @Description:审核
     * @Author: yy
     * @ChangeLog: 2021-7-27 yy 创建方法
     */
    public static void editVerifyFAI(String dataId, String status, String isStop) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        try {
            // 首件检验项目结果信息
            QmFaiDocInfo qmFaiDocInfo = daoSupport.find(dataId, QmFaiDocInfo.class);
            if (status.equals("2")) {
                qmFaiDocInfo.setTestResult("");
            }
            qmFaiDocInfo.setIsStop(isStop);
            qmFaiDocInfo.setDocStatus(status);
            qmFaiDocInfo.setCheckTime(new Date());
            qmFaiDocInfo.setCheckUser(userPrincipal.getUserId());
            daoSupport.update(qmFaiDocInfo);
            TableOperateLoger tableOperateLoger = new TableOperateLoger();
            TableOperateLoger.SaveTablerOperateLog(qmFaiDocInfo.getClass().getAnnotation(Table.class).value(), userPrincipal.getDataAuth(),
                    userPrincipal.getUserId(), userPrincipal.getUserDetails().getName(), "2", JsonKit.toJson(qmFaiDocInfo),
                    "com.more.mes.qm.faiinspection.BussFAIInspection", qmFaiDocInfo.getId(), "1");
        } catch (Exception e) {
            // TODO: handle exception
            logger.error("审核错误：" + e);
        }
    }

    /**
     * @Description:校验首件检验单产品SN是否为NG
     * @Author: zxm
     * @ChangeLog: 2022-10-27 zxm 创建方法
     */
    public static int checkFAISnNG(String docId, String proSn) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT count(1) FROM T_QM_FAI_SN_INFO WHERE  DOC_ID=? AND PRO_SN=? AND TEST_RESULT='2'";
        int count = daoSupport.queryForInt(sql, new Object[]{docId, proSn});
        return count;
    }

    /**
     * @Description:校验首件检验单产品SN不良数据
     * @Author: zxm
     * @ChangeLog: 2022-10-27 zxm 创建方法
     */
    public static List<Map<String, Object>> getFAIErrorInfo(String docId, String proSn) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = " SELECT T1.*\r\n" +
                "  FROM T_QM_FAI_SN_ITEM T1\r\n" +
                " WHERE 1 = 1\r\n" +
                "   and t1.DOC_ID = ? \r\n" +
                "   AND t1.PRO_SN = ? \r\n" +
                "   AND t1.TEST_RESULT = '2'  ";
        List<Map<String, Object>> proSnErrorList = daoSupport.queryForMapList(sql, new Object[]{docId, proSn});
        return proSnErrorList;
    }

    /**
     * @Description:修改tracking产品为不良SN
     * @Author: zxm
     * @ChangeLog: 2022-5-19 zxm 创建方法
     */
    public static void editTrackingErrorFlag(String errorFlag, String proSn, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String editSql = "SELECT * FROM T_WIP_TRACKING WHERE PRO_SN = ? AND  DATA_AUTH = ?";
        WipTracking wipTracking = daoSupport.queryForBean(editSql, new Object[]{proSn, dataAuth}, WipTracking.class);
        wipTracking.setErrorFlag(errorFlag);
        wipTracking.setNgQty(new BigDecimal(1));
        daoSupport.update(wipTracking);
    }

    /**
     * @Description:通过产品sn获取产品抽检工序前的良品回流工序
     * @Author: zxm
     * @ChangeLog: 2022-5-19 zxm 创建方法
     */
    public static List<Map<String, Object>> getWipTrackingGroup(String moNumber, String dataAuth, String proSn, String groupId) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String codeSql = " SELECT T.GROUP_ID, T.ID, T.GROUP_CODE, T.GROUP_SEQ AS GROUP_SEQ, T.GROUP_NAME\r\n" +
                "  FROM T_CO_TECHNICS_ROUTE_GROUP T\r\n" +
                "  LEFT JOIN T_WIP_TRACKING T4\r\n" +
                "    ON T4.TECH_ID = T.TECH_ID\r\n" +
                " WHERE T4.MO_NUMBER = ? \r\n" +
                "   AND T4.DATA_AUTH = ?\r\n" +
                "   AND T4.PRO_SN = ?\r\n" +
                "   AND EXISTS\r\n" +
                " (SELECT T1.GROUP_REAL_SEQ\r\n" +
                "          FROM T_CO_TECHNICS_ROUTE_GROUP T1\r\n" +
                "          LEFT JOIN T_WIP_TRACKING T3\r\n" +
                "            ON T3.TECH_ID = T1.TECH_ID\r\n" +
                "           AND T1.ID = T3.GROUP_ID\r\n" +
                "         WHERE T3.MO_NUMBER = ?\r\n" +
                "           AND T3.DATA_AUTH = ?\r\n" +
                "           AND T3.PRO_SN = ?\r\n" +
                "           AND T1.GROUP_REAL_SEQ >= T.GROUP_REAL_SEQ)\r\n" +
                "   AND T.GROUP_ID = ?";
        List<Map<String, Object>> resultList = daoSupport.queryForMapList(codeSql, new Object[]{moNumber, dataAuth, proSn, moNumber, dataAuth, proSn, groupId});
        return resultList;
    }

    public static QmFaiDocInfo getQmFaiDocInfoById(String id) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String codeSql = "select * from T_QM_FAI_DOC_INFO where id = ?";
        QmFaiDocInfo resultList = daoSupport.queryForBean(codeSql, new Object[]{id}, QmFaiDocInfo.class);
        return resultList;
    }

    /**
     * 根据条件获取方案信息
     *
     * @param itemCodeId  物料ID
     * @param productSide 生产面别
     * @param qcGroup     抽检工序
     * @param productStep 生产阶别
     * @param dataAuth    组织机构
     * @return 方案信息
     */
    public static Map<String, Object> getSchemeInfoByCondition(String itemCodeId, String productSide, String qcGroup, String productStep, String dataAuth) {
        String sql = "SELECT\n" +
                "\tT1.SCHEME_ID,\n" +
                "\tT2.OK_REFLOW_GROUP,\n" +
                "\tT2.REPAIRE_REFLOW_GROUP,\n" +
                "\tT2.QC_QTY,\n" +
                "\tT2.PASS_QTY\n" +
                "FROM\n" +
                "\tT_QM_FAI_SCHEME_ITEM T1\n" +
                "\tLEFT JOIN T_QM_FAI_SCHEME T2 ON T1.SCHEME_ID = T2.ID \n" +
                "\tAND T1.DATA_AUTH = T2.DATA_AUTH \n" +
                "WHERE\n" +
                "\t1 = 1 \n" +
                "\tAND T1.ITEM_CODE_ID = ? \n" +
                "\tAND T1.DATA_AUTH =\t?\n" +
                "\tAND T2.PRODUCT_SIDE = ? \n" +
                "\tAND T2.QC_GROUP = ? \n" +
                "\tAND T2.PRODUCT_STEP = ? \n" +
                "\tAND T2.IS_VALID = 'Y'";
        if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            sql += "	LIMIT 1";
        } else {
            sql += "AND ROWNUM=1";
        }
        Map<String, Object> schemeMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{itemCodeId, dataAuth, productSide, qcGroup, productStep});
        ServiceFacade.getDaoSupport().convertMapKey(schemeMap, MapKeyCaseType.UPPER);
        return schemeMap;
    }
}
