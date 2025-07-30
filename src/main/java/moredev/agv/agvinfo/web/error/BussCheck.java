package moredev.agv.agvinfo.web.error;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

/**
 * 校验业务的基础逻辑
 */
public class BussCheck {
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static String GET_AGV_ATTR_SQL = "SELECT COUNT(1) FROM T_AGV_ATTR T1 LEFT JOIN T_WMS_AREA T2 ON T1.WH_ID = T2.ID " +
            " WHERE T1.IS_AGV_OPERATE = '1' AND T1.IS_AGV = '1' AND T2.AREA_TYPE = '3' AND (T1.WH_ID = ? OR T2.AREA_SN = ?)";
    private static String GET_STORAGE_STATUS_SQL = "SELECT COUNT(1) FROM T_AGV_STORAGE_STATUS T1 LEFT JOIN T_WMS_AREA T2 " +
            "ON T1.STORAGE_ID = T2.ID WHERE (T1.STORAGE_ID = ? OR T2.AREA_SN = ?) AND T1.STATUS = '1'";
    private static String GET_STORAGE_QTY_SQL = "SELECT COALESCE(ITEM_QTY, 0) FROM T_WMS_STOCK_INFO WH_ID = ?";
    private static String GET_CONTAINER_SQL = "SELECT COUNT(1) FROM T_AGV_CONTAINER WHERE CONTAINER_SN = ? AND DATA_AUTH = ?";

    /**
     * 校验点位是否为AGV库位
     * @param storageIdOrSn 库位ID/SN
     * @return
     */
    public static boolean isAgvPointByStorageIdOrSn(String storageIdOrSn) {
        int count = daoSupport.queryForInt(GET_AGV_ATTR_SQL, storageIdOrSn, storageIdOrSn);
        if(count == 0) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * 校验点位是否被占用
     * @param storageIdOrSn 库位/SN
     * @return
     */
    public static boolean isOccupyByStorageIdOrSn(String storageIdOrSn) {
        int count = daoSupport.queryForInt(GET_STORAGE_STATUS_SQL, storageIdOrSn, storageIdOrSn);
        if(count == 0) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * 校验点位是否为空闲状态
     * @param whId 仓库/库区/库位ID
     * @return
     */
    public static boolean isQtyEmptyByWhId(String whId) {
        int count = daoSupport.queryForInt(GET_STORAGE_QTY_SQL, whId);
        if(count == 0) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 校验SN是否为容器SN
     * @param sn 容器SN
     * @return
     */
    public static boolean isContainerBySn(String sn, String dataAuth) {
        int count = daoSupport.queryForInt(GET_CONTAINER_SQL, sn, dataAuth);
        if(count == 0) {
            return false;
        } else {
            return true;
        }
    }
}
