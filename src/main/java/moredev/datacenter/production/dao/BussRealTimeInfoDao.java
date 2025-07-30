package moredev.datacenter.production.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonDao;

/**
 * @author ZXM
 * @ClassName: BussRealTimeInfoDao
 * @Description:生产实时信息公用类
 * @date 2023-4-3 10:02:23
 */
public class BussRealTimeInfoDao extends CommonDao {
 
    /**
     * @Description: 生产实时信息--根据产品SN获取制令单，工序，工序顺序
     * @Param: itemSn 产品SN
     * @Param: dataAuth 组织机构
     * @Param: whereSql1 若为选择组织机构，则自动带入
     * @Return: List
     * @Author: zxm1
     * @ChangeLog: 2021-3-24 zxm 创建方法
     */
    public static List<Map<String, Object>> getTrackingSnMsg(String itemSn, String whereSql, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        // ZTF_TODO:2023/9/7 去除组织机构
        // 获取组织机构
//        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//        String dataAuth = userPrincipal.getDataAuth();
        Map<String, String> paramsMap = new HashMap<String, String>();
        paramsMap.put("itemSn", itemSn);
        paramsMap.put("dataAuth", dataAuth);
        String sql = "SELECT ROUTE_END,\r\n" +
                    "       T.ID,\r\n" +
                    "       T.DATA_AUTH,\r\n" +
                    "       T.MO_NUMBER,\r\n" +
                    "       T.GROUP_CODE,\r\n" +
                    "       T3.GROUP_NAME,\r\n" +
                    "       T.GROUP_SEQ,\r\n" +
                    "       T2.AREA_NAME AREA_SN,\r\n" +
                    "       T.PRO_SN ITEM_SN,\r\n" +
                    "       T.PRO_QTY ITEM_QTY,\r\n" +
                    "       COALESCE(T.NG_QTY, 0) AS NG_QTY,\r\n" +
                    "       T.SCRAP_QTY SCRAP_NUM,\r\n" +
                    "       T.IN_TIME,\r\n" +
                    "       T.PRO_LOT,\r\n" +
                    "       T.ERROR_FLAG,\r\n" +
                    "       A.NAME EMP_NAME,\r\n" +
                    "       T3.GROUP_TYPE\r\n" +
                    "  FROM T_WIP_TRACKING T\r\n" +
                    "  LEFT JOIN SY_USER A\r\n" +
                    "    ON (A.LOGIN_NAME = T.OPERATOR OR A.ID = T.OPERATOR)\r\n" +
                    "  LEFT JOIN T_CO_AREA T1\r\n" +
                    "    ON T.WORK_STATIONID = T1.ID\r\n" +
                    "   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_CO_AREA T2\r\n" +
                    "    ON T1.PARENT_SN = T2.AREA_SN\r\n" +
                    "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_CO_GROUP T3\r\n" +
                    "    ON T.GROUP_CODE = T3.GROUP_CODE\r\n" +
                    "   AND T.DATA_AUTH = T3.DATA_AUTH\r\n" +
                    " WHERE 1 = 1\r\n"
                    + "   AND T.PRO_SN=:itemSn AND T.DATA_AUTH=:dataAuth \r\n" + whereSql;
        return daoSupport.queryForMapList(sql, paramsMap);
    }

    /**
     * @Description: 生产实时信息--根据制令单获取工序
     * @Param: moNumberId 制令单
     * @Return: List
     * @Author: zxm1
     * @ChangeLog: 2021-3-24 zxm 创建方法
     */
    public static List<Map<String, Object>> getGroupMsg2(String moNumber, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        // ZTF_TODO:2023/9/7 去除组织机构
        // 获取组织机构
//        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//        String dataAuth = userPrincipal.getDataAuth();
        String sql = "SELECT T2.GROUP_CODE,\r\n" +
                "       T2.ID GROUP_ID,\r\n" +
                "       T3.GROUP_NAME,\r\n" +
                "       T2.GROUP_SEQ,\r\n" +
                "       T1.TECHNICS_NAME,\r\n" +
                "       T.TECH_ID,\r\n" +
                "       T.MO_NUMBER,\r\n" +
                "       T.DATA_AUTH,\r\n" +
                "       T3.GROUP_TYPE\r\n" +
                "  FROM T_PM_MO_BASE T\r\n" +
                "  LEFT JOIN T_CO_TECHNICS T1\r\n" +
                "    ON T.TECH_ID = T1.ID\r\n" +
//                "   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
                "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2\r\n" +
                "    ON T1.ID = T2.TECH_ID\r\n" +
//                "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                "  LEFT JOIN T_CO_GROUP T3\r\n" +
                "    ON T2.GROUP_ID = T3.ID\r\n" +
                " WHERE t.MO_NUMBER = ?\r\n" +
                "   AND T.DATA_AUTH = ?\r\n" +
                " ORDER BY T2.GROUP_REAL_SEQ\r\n" ;
        return daoSupport.queryForMapList(sql, new Object[] { moNumber, dataAuth });
    }

    /**
     * @Description: 生产实时信息--该制令单是否为返工制令单
     * @Param: moNumber 制令单
     * @Param: groupCode 工序
     * @Param: dataAuth 组织机构
     * @Return: List
     * @Author: zxm1
     * @ChangeLog: 2021-3-24 zxm 创建方法
     */
    public static int getReworkFlagMsg(String moNumber, String groupCode, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        // 获取组织机构
        // ZTF_TODO:2023/9/7
//        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//        String dataAuth = userPrincipal.getDataAuth();
        String sql = "SELECT COUNT(1) NUM  FROM T_PM_REWORK_INFO T WHERE T.MO_NUMBER =?   AND T.REWORK_GROUP = ?  AND T.DATA_AUTH =?  ";
        return daoSupport.queryForInt(sql, new Object[]{moNumber, groupCode, dataAuth});
    }

    /**
     * @Description: 生产实时信息--根据制令单\工序id获取工序在制的数量
     * @Param: moNumber 制令单
     * @Param: groupId 工序ID
     * @Param: groupSeq 工序顺序
     * @Param: dataAuth 组织机构
     * @Return: List
     * @Author: zxm1
     * @ChangeLog: 2021-3-24 zxm 创建方法
     */
    public static List<Map<String, Object>> getGroupWipQtyMsg(String moNumber, String groupId, Integer groupSeq, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        // 获取组织机构
        // ZTF_TODO:2023/9/7
//        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//        String dataAuth = userPrincipal.getDataAuth();
        String sql = "SELECT COALESCE(SUM(PRO_QTY), 0) WIP_NUM\r\n" +
                "  FROM T_WIP_TRACKING B\r\n" +
                " WHERE B.MO_NUMBER = ?\r\n" +
                "   AND B.GROUP_CODE = ?\r\n" +
                "   AND B.GROUP_SEQ = ?\r\n" +
                "   AND B.DATA_AUTH = ?";
        return daoSupport.queryForMapList(sql, new Object[]{moNumber, groupId, groupSeq, dataAuth});
    }

    /**
     * @Description: 生产实时信息--根据制令单\工序id获取各个工序的数量
     * @Param: moNumber 制令单
     * @Param: groupId 工序ID
     * @Param: dataAuth 组织机构
     * @Return: List
     * @Author: zxm1
     * @ChangeLog: 2021-3-24 zxm 创建方法
     */
    public static List<Map<String, Object>> getGroupQtyMsg(String moNumber, String groupId, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        // 获取组织机构
        // ZTF_TODO:2023/9/7
//        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//        String dataAuth = userPrincipal.getDataAuth();
        String sql = " SELECT \r\n" + 
        		" CASE \r\n" + 
        		"   WHEN COALESCE(SUM(T.OK_QTY + T.NG_QTY), 0) > 0 \r\n" + 
        		"   THEN COALESCE(SUM(T.OK_QTY + T.NG_QTY), 0) \r\n" + 
        		" ELSE COALESCE(SUM(T.NG_QTY), 0) END  PASSNUM,\r\n" + 
        		"                               COALESCE(SUM(T.OK_QTY_2), 0) T_OK_PCS,\r\n" + 
        		"                               COALESCE(SUM(T.NG_QTY), 0) NG_PCS,\r\n" + 
        		"                               COALESCE(SUM(T.NG_QTY_2), 0) T_NG_PCS,\r\n" + 
        		"                               COALESCE(SUM(T.SCRAP_QTY), 0) SCRAP_QTY\r\n" + 
        		"                          FROM T_MID_GROUP_STATISTIC T \r\n" +
                "         WHERE T.MO_NUMBER = ?\r\n" +
                "           AND T.GROUP_ID = ?\r\n" +
                "           AND T.DATA_AUTH = ? ";
        return daoSupport.queryForMapList(sql, new Object[] { moNumber, groupId, dataAuth });
    }

    /**
     * @Description: 生产实时信息--根据制令单、工序、工序顺序或者产品信息
     * @Param: moNumber 制令单
     * @Param: groupCode 工序
     * @Param: groupSeq 工序顺序
     * @Param: dataAuth 组织机构
     * @Return: List
     * @Author: zxm1
     * @ChangeLog: 2021-3-24 zxm 创建方法
     */
//    public static PagingResult<Map<String, Object>> getTrackingMsg(String moNumber, String groupCode, String groupSeq,
//                                                                   String querySn, Pager pager) {
//        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
//        // 获取组织机构
//        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//        String dataAuth = userPrincipal.getDataAuth();
//
//        String whereSql = "";
//        List listParam = new ArrayList();
//        listParam.add(moNumber);
//        listParam.add(groupCode);
//        listParam.add(groupSeq);
//        listParam.add(dataAuth);
//        if (querySn != null && !StrKit.isEmpty(querySn)) {
//            whereSql += " AND T.PRO_SN= ? ";
//            listParam.add(querySn);
//        }
//
//        String sql = " SELECT ROUTE_END,\r\n" +
//                "               T.ID,\r\n" +
//                "               T.MO_NUMBER,\r\n" +
//                "               T.GROUP_CODE,\r\n" +
//                "               T.GROUP_SEQ,\r\n" +
//                "               T2.AREA_NAME AREA_SN,\r\n" +
//                "               T.PRO_SN ITEM_SN,\r\n" +
//                "               T.PRO_QTY ITEM_QTY,\r\n" +
//                "               COALESCE(T.NG_QTY, 0) AS NG_QTY,\r\n" +
//                "               T.SCRAP_QTY SCRAP_NUM,\r\n" +
//                "               T.IN_TIME,\r\n" +
//                "               T.PRO_LOT,\r\n" +
//                "               T.ERROR_FLAG,\r\n" +
//                "               A.NAME EMP_NAME\r\n" +
//                "          FROM T_WIP_TRACKING T\r\n" +
//                "          LEFT JOIN SY_USER A\r\n" +
//                "            ON (A.LOGIN_NAME = T.OPERATOR OR A.ID = T.OPERATOR)\r\n" +
//                "          LEFT JOIN T_CO_AREA T1\r\n" +
//                "            ON T.WORK_STATIONID = T1.ID\r\n" +
//                "           AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
//                "          LEFT JOIN T_CO_AREA T2\r\n" +
//                "            ON T1.PARENT_SN = T2.AREA_SN\r\n" +
//                "           AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
//                "         WHERE 1 = 1\r\n" +
//                "           AND T.MO_NUMBER = ?\r\n" +
//                "           AND T.GROUP_CODE = ?\r\n" +
//                "           AND T.GROUP_SEQ = ?\r\n" +
//                "           AND T.DATA_AUTH = ?  " + whereSql + " order by T.IN_TIME ";
//        return daoSupport.pageForMapList(sql, pager, listParam);
//    }
}
