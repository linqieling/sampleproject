package moredev.agv.agvinfo.web.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.agvdelivery.model.entity.AgvTaskInfo;
import moredev.agv.agvinfo.model.entity.AgvDocDispatch;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AGVProcessCallService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVProcessCallService.class);

    private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     *
     * @param proSn
     * @param workStationId
     * @return
     */
    public Response getInfoBySnAndWorkStationId(String proSn, String workStationId) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();

        // 判断输入的产品SN是否在当前工作中心下
        String getWipInfoSql = " SELECT T1.WORK_STATIONID, T2.AREA_SN AS WORK_STATION_SN, T1.MODEL_CODE_ID, " +
                " T3.ID AS GROUP_ID, T1.PRO_SN, T1.MO_NUMBER, T2.AREA_NAME, T3.GROUP_NAME, T1.MODEL_CODE, T5.ITEM_CODE, " +
                " T5.ITEM_NAME, T5.ITEM_SPEC FROM T_WIP_TRACKING T1 " +
                " LEFT JOIN T_CO_AREA T2 ON T1.WORK_STATIONID = T2.ID " +
                " LEFT JOIN T_CO_GROUP T3 ON T1.GROUP_CODE = T3.GROUP_CODE AND T1.DATA_AUTH = T3.DATA_AUTH " +
                " LEFT JOIN T_CO_BOM T4 ON T1.MODEL_CODE_ID = T4.ID " +
                " LEFT JOIN T_CO_ITEM T5 ON T4.ITEM_CODE_ID = T5.ID " +
                " WHERE T1.PRO_SN = ? AND T1.WORK_STATIONID = ? AND T1.DATA_AUTH = ? ";
        Map<String, Object> wipTracking = daoSupport.queryForMap(getWipInfoSql, new Object[]{proSn, workStationId, dataAuth});
        if (wipTracking == null) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("当前工作中心下没有找到该产品SN信息", "default_module"));
        } else {
            return Result.success(ServiceFacade.getMessageSource().getProText("获取成功", "default_module"), MapKeyToUpperCase.upperCaseMap(wipTracking));
        }
    }
}

