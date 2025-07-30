package moredev.mesinfo.subsidiaryrewarming.dao;

import java.util.Date;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceStockInfo;

/**
 *
 * @ClassName: BussAcceItemDao
 * @Description: 辅料建档
 * @author nyj
 * @date 2023-03-23 17:39:12
 */
@Component
public class BussAcceItemDao {
    /**
     * @Description: 根据id获取辅料库存信息
     * @Param: id 辅料库存信息id
     * @Param: map 辅料料号信息
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2020-10-16 csj 创建方法
     *
     */
    public static Map getAcceStockInfoById(String id) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT T.*, T3.SAFTY_STOCK, T3.SAFTY_STOCK_UNIT, T12.LABEL_NAME, "
                + "       T4.VALUE STATUS_NAME, T5.SUPPLIER_NAME, T8.AREA_NAME,\r\n"
                + "       T2.ITEM_CODE, T11.PO_DOC, T2.ITEM_NAME,\r\n" + "       T2.ITEM_SPEC,\r\n"
                + "       T6.VALUE            ITEM_TYPE_SHOW\r\n" + "  FROM T_ACCE_STOCK_INFO T\r\n"
                + "  LEFT JOIN T_ACCE_ITEM T3\r\n  ON T.ITEM_CODE_ID = T3.ID\r\n"
                + "  LEFT JOIN T_CO_ITEM T2\r\n" + "    ON T3.ITEM_CODE_ID = T2.ID\r\n"
                + "  LEFT JOIN SY_DICT_VAL T6\r\n" + "    ON T3.ITEM_TYPE = T6.CODE\r\n"
                + "   AND T6.DICT_CODE = 'ACCE_ITEM_TYPE'\r\n" + "  LEFT JOIN SY_DICT_VAL T4\r\n"
                + "    ON T.STATUS = T4.CODE\r\n" + "   AND T4.DICT_CODE = 'ACCE_STATUS'\r\n"
                + "  LEFT JOIN T_CO_SUPPLIER T5\r\n" + "    ON T.SUPPLIER_ID = T5.ID\r\n"
                + "   AND T.DATA_AUTH = T4.DATA_AUTH\r\n" + "  LEFT JOIN T_CO_AREA T8\r\n"
                + "    ON T.STORAGE_ID = T8.ID\r\n" + "   AND T.DATA_AUTH = T8.DATA_AUTH\r\n"
                + "  LEFT JOIN T_WMS_PO_DETAIL T10 ON T10.ID = T.PO_DETAIL_ID\r\n "
                + "  LEFT JOIN T_WMS_PO_INFO T11 ON T10.PO_ID = T11.ID\r\n "
                + "  LEFT JOIN ML_TEMPLATE T12 ON T12.ID = T.TEMPLATE_ID\r\n "
                + " WHERE T.ID = ? ";
        Map map = daoSupport.queryForMap(sql, new Object[] { id });
		return daoSupport.convertMapKey(map, MapKeyCaseType.UPPER);
    }

    public void editAcceThawingPass(String flag, String memo, String itemId) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String editSql = "UPDATE T_ACCE_THAWING_LOG T1 \r\n" + "   SET THAWING_PASS      = ?,\r\n"
                + "       THAWING_PASS_TIME = ?,\r\n" + "       THAWING_PASS_MEMO = ?\r\n"
                + " WHERE EXISTS (SELECT T2.ID\r\n" + "          FROM T_ACCE_STOCK_INFO T2\r\n"
                + "         WHERE T2.ID = ?\r\n" + "           AND T1.ID = T2.THAWING_ID\r\n"
                + "           AND T1.DATA_AUTH = T2.DATA_AUTH) ";
        daoSupport.executeSQL(editSql, new Object[] { flag, new Date(), memo, itemId });
    }

    public void editAcceMixingPass(String flag, String memo, String itemId) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String editSql = "UPDATE T_ACCE_MIXING_LOG T1\r\n" + "   SET MIXING_PASS      = ?,\r\n"
                + "       MIXING_PASS_TIME = ?,\r\n" + "       MIXING_PASS_MEMO = ?\r\n"
                + " WHERE EXISTS (SELECT T2.ID\r\n" + "          FROM T_ACCE_STOCK_INFO T2\r\n"
                + "         WHERE T2.ID = ?\r\n" + "           AND T1.ID = T2.MIXING_ID\r\n"
                + "           AND T1.DATA_AUTH = T2.DATA_AUTH) ";
        daoSupport.executeSQL(editSql, new Object[] { flag, new Date(), memo, itemId });
    }

    public void editAcceStockStatus(String flag, String id) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        AcceStockInfo acceStockInfo = daoSupport.find(id, AcceStockInfo.class);
        acceStockInfo.setStatus(flag);
        daoSupport.update(acceStockInfo);
    }

    /**
     * @Description: 根据SN获取辅料库存信息
     * @Param: id 辅料库存信息id
     * @Param: map 辅料料号信息
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2020-10-16 csj 创建方法
     *
     */
    public static Map getAcceStockInfoById(String itemSn, String dataAuth) {
        // kzt 20210922
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT T.ID,\n" +
                "       T.DATA_AUTH,\n" +
                "       T9.NAME             DATA_AUTH_NAME,\n" +
                "       T.CREATE_USER,\n" +
                "       T2.NAME             CREATE_USER_NAME,\n" +
                "       T.CREATE_TIME,\n" +
                "       T.EDIT_USER,\n" +
                "       T3.NAME             EDIT_USER_NAME,\n" +
                "       T.EDIT_TIME,\n" +
                "       T11.ITEM_CODE,\n" +
                "       T.ITEM_SN,\n" +
                "       T.STATUS,\n" +
                "       T4.VALUE            STATUS_NAME,\n" +
                "       T.SUPPLIER_ID,\t\t\t\tT5.SUPPLIER_CODE,\n" +
                "       T5.SUPPLIER_NAME,\n" +
                "       T.WEIGHT,\n" +
                "       T.INSTOCK_TIME,\n" +
                "       T.INSTOCK_EMP,\n" +
                "       T6.NAME             INSTOCK_EMP_NAME,\n" +
                "       T.OPEN_TIME,\n" +
                "       T.OPEN_EMP,\n" +
                "       T7.NAME             OPEN_EMP_NAME,\n" +
                "       T.PRODUCT_LOT,\n" +
                "       T.STORAGE_ID, \t\t\tT8.AREA_SN,\n" +
                "       T8.AREA_NAME,\n" +
                "       T.CONTROL_TYPE,\n" +
                "       T.THAWING_MIN,\n" +
                "       T.THAWING_MAX,\n" +
                "       T.THAWING_COUNT_MAX,\n" +
                "       T.MIXING_MIN,\n" +
                "       T.MIXING_MAX,\n" +
                "       T.OPEN_CYCLE,\n" +
                "       T.OPEN_REMIND,\n" +
                "       T.THAWING_DECAY,\n" +
                "       T.IS_ROHS,\n" +
                "       T.IS_MIXING,\n" +
                "       T.IS_VISCOSITY,\n" +
                "       T.VISCOSITY_MIN,\n" +
                "       T.VISCOSITY_MAX,\n" +
                "       T.TEMPLATE_ID,\n" +
                "       T.IS_RETURN,\n" +
                "       T.THAWING_COUNT,\n" +
                "       T.THAWING_ID,\n" +
                "       T.MIXING_ID,\n" +
                "       T.VISCOSITY_ID,\n" +
                "       T.MEMO,\n" +
                "       T14.PO_DOC,\n" +
                "       T.STOCK_CYCLE,\n" +
                "       T.CYCLE_REMIND,\n" +
                "       T.REFLOW_TIME,\n" +
                "       T11.ITEM_SPEC,\n" +
                "       T11.ITEM_NAME,\n" +
				"       T12.VALUE ITEM_TYPE_SHOW, " + "     T10.ID AS ITEM_CODE_ID \n" +
                "  FROM T_ACCE_STOCK_INFO T\n" +
                "  LEFT JOIN SY_USER T2\n" +
                "    ON T.CREATE_USER = T2.ID\n" +
                "  LEFT JOIN SY_USER T3\n" +
                "    ON T.EDIT_USER = T3.ID\n" +
                "  LEFT JOIN SY_DICT_VAL T4\n" +
                "    ON T.STATUS = T4.CODE\n" +
                "   AND T4.DICT_CODE = 'ACCE_STATUS'\n" +
                "  LEFT JOIN T_CO_SUPPLIER T5\n" +
                "    ON T.SUPPLIER_ID = T5.ID\n" +
                "  LEFT JOIN SY_USER T6\n" +
                "    ON T.INSTOCK_EMP = T6.ID\n" +
                "  LEFT JOIN SY_USER T7\n" +
                "    ON T.OPEN_EMP = T7.ID\n" +
                "  LEFT JOIN T_CO_AREA T8\n" +
                "    ON T.STORAGE_ID = T8.ID\n" +
                "  LEFT JOIN SY_DEPT T9\n" +
                "    ON T.DATA_AUTH = T9.ID\n" +
                "  LEFT JOIN T_ACCE_ITEM T10\n" +
                "    ON T.ITEM_CODE_ID = T10.ID\n" +
                "  LEFT JOIN T_CO_ITEM T11\n" +
                "    ON T10.ITEM_CODE_ID = T11.ID\n" +
                "   AND T.DATA_AUTH = T11.DATA_AUTH\n" +
                "  LEFT JOIN SY_DICT_VAL T12\n" +
                "    ON T10.ITEM_TYPE = T12.CODE\n" +
                "   AND T12.DICT_CODE = 'ACCE_ITEM_TYPE' \n" +
                "\t LEFT JOIN T_WMS_PO_DETAIL T13\n" +
                "\t ON T.PO_DETAIL_ID = T13.ID\n" +
                "\t LEFT JOIN T_WMS_PO_INFO T14\n" +
                "\t ON T13.PO_ID = T14.ID\n" +
                "\t WHERE T.ITEM_SN = ? AND T.DATA_AUTH=? ";// 2021-09-27 cxp 去掉''
        Map map = daoSupport.queryForMap(sql, new Object[] { itemSn, dataAuth });
		map = daoSupport.convertMapKey(map, MapKeyCaseType.UPPER);
        return map;
    }

    /**
     * @Description: 判断辅料库存状态
     * @Param: itemSn 辅料SN
     * @Param: status 状态
     * @param: dataAuth
     * @Author: csj
     * @ChangeLog: 2020-10-26 csj 创建方法
     */
    public static Map getAcceStatus(String itemSn, String status, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = " SELECT T.ID FROM T_ACCE_STOCK_INFO T WHERE T.ITEM_SN=? AND T.STATUS=? AND T.DATA_AUTH=?";
        Map map = daoSupport.queryForMap(sql, new Object[] { itemSn, status, dataAuth });
        return map;
    }

    /**
     * @Description: 修改辅料库存状态
     * @param status   状态
     * @param itemSn   辅料SN
     * @param dataAuth 组织机构
     * @return
     * @Author: csj
     * @ChangeLog: 2020-10-16 csj 创建方法
     *
     */
    public static void editAcceStockStatusBySn(String status, String itemSn, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String editSql = "SELECT * FROM T_ACCE_STOCK_INFO WHERE ITEM_SN=? AND DATA_AUTH=?";
        AcceStockInfo acceStockInfo = daoSupport.queryForBean(editSql, new Object[]{itemSn, dataAuth}, AcceStockInfo.class);
        acceStockInfo.setStatus(status);
        daoSupport.update(acceStockInfo);
    }
}
