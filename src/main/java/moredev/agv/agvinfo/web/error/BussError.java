package moredev.agv.agvinfo.web.error;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;

public class BussError {
    /**
     *
     * @Title: isExistItemCodeIdAndAreaId
     * @author nyj
     * @date 2023年06月06日 10:24:43
     * @Description: 线体物料分类-区域物料重复性校验
     */
    public static void isExistItemCodeIdAndAreaId(String dataAuth, String itemCodeId, String areaId) {
        // TODO Auto-generated method stub
        String sql = "SELECT COUNT(1) FROM T_AGV_LINE_ITEM WHERE ITEM_CODE_ID = ? AND AREA_ID = ? AND DATA_AUTH = ? ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        int count = daoSupport.queryForInt(sql, itemCodeId, areaId, dataAuth);
        if(count > 0 ) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("所选区域和所选物料组合已存在", "default_module"));
        }
    }

    /**
     *
     * @Title: isExistItemCodeIdAndAreaId 
     * @author nyj
     * @date 2023年06月06日 10:24:43
     * @Description: 线体物料分类-区域物料重复性校验
     */
    public static void isExistItemCodeIdAndAreaId(String dataAuth, String itemCodeId, String areaId, String notId) {
        // TODO Auto-generated method stub
        String sql = "SELECT COUNT(1) FROM T_AGV_LINE_ITEM WHERE ITEM_CODE_ID = ? AND AREA_ID = ? AND DATA_AUTH = ? AND ID != ? ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        int count = daoSupport.queryForInt(sql, itemCodeId, areaId, dataAuth, notId);
        if(count > 0 ) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("所选区域和所选物料组合已存在", "default_module"));
        }
    }

    /**
     *
     * @Title: isExistItemCodeAndAreaSn
     * @author nyj
     * @date 2023年06月06日 10:24:43
     * @Description: 线体物料分类-区域物料重复性校验
     */
    public static void isExistItemCodeAndAreaSn(String dataAuth, String itemCode, String areaSn) {
        // TODO Auto-generated method stub
        String sql = "SELECT COUNT(1) FROM T_AGV_LINE_ITEM T1 LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID "
                    + " LEFT JOIN T_CO_AREA T3 ON T1.AREA_ID = T3.ID WHERE T1.DATA_AUTH = ? AND T2.ITEM_CODE = ? AND T3.AREA_SN = ?";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        int count = daoSupport.queryForInt(sql, dataAuth, itemCode, areaSn);
        if(count > 0 ) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("所选区域和所选物料组合已存在", "default_module"));
        }
    }

    /**
     *
     * @Title: isExistItemCode
     * @author nyj
     * @date 2023年06月06日 10:24:43
     * @Description: 判断当前组织机构下是否存在ITEM_CODE
     */
    public static void isExistItemCode(String dataAuth, String itemCode) {
        // TODO Auto-generated method stub
        String sql = "SELECT COUNT(1) FROM T_CO_ITEM WHERE DATA_AUTH = ? AND ITEM_CODE = ?";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        int count = daoSupport.queryForInt(sql, dataAuth, itemCode);
        if(count == 0 ) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("当前组织机构下不存在该物料", "default_module") + ":" + itemCode);
        }
    }

    /**
     *
     * @Title: isExistAreaSn
     * @author nyj
     * @date 2023年06月06日 10:24:43
     * @Description: 判断当前组织机构下是否存在AREA_SN
     */
    public static void isExistAreaSn(String dataAuth, String areaSn) {
        // TODO Auto-generated method stub
        String sql = "SELECT COUNT(1) FROM T_CO_AREA WHERE DATA_AUTH = ? AND AREA_SN = ?";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        int count = daoSupport.queryForInt(sql, dataAuth, areaSn);
        if(count == 0 ) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("当前组织机构下不存在该区域", "default_module") + ":" + areaSn);
        }
    }
}
