package moredev.agv.agvinfo.web.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.agvinfo.model.entity.AgvContainer;
import moredev.agv.agvinfo.model.entity.AgvLineItem;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.sql.Types;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Service
public class AGVOutSortingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVOutSortingService.class);

    private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 获取AGV出库分拣的物料信息
     * @param workstationId
     * @param outDocId
     * @param itemCodeId
     * @return
     */
    public Response getItemListInfo(String workstationId, String outDocId, String itemCodeId) {
        Map<String, String> paramsMap = new HashMap<>();
        String getInfoSql = " SELECT T1.ID, T1.DATA_AUTH, T1.STORAGE_ID, T3.AREA_NAME AS STORAGE_NAME, T1.ITEM_SN, T4.ITEM_NAME, " +
                " T1.ITEM_QTY, T6.EXCESS_PICK_RATE, T5.ID AS OUT_DOC_ID, T1.ITEM_CODE_ID " +
                " FROM T_WMS_STOCK_INFO T1 " +
                " LEFT JOIN T_AGV_LINE_STORAGE T2 ON T1.STORAGE_ID = t2.STORAGE_ID " +
                " LEFT JOIN T_WMS_AREA T3 ON T2.STORAGE_ID = T3.ID " +
                " LEFT JOIN T_CO_ITEM T4 ON T1.ITEM_CODE_ID = T4.ID " +
                " LEFT JOIN T_WMS_OUTSTOCK_DOC T5 ON T1.OUT_DOC = T5.DOC_NO AND T1.DATA_AUTH = T5.DATA_AUTH " +
                " LEFT JOIN T_WMS_DOC_TYPE T6 ON T5.DOC_TYPE = T6.TYPE_SN AND T5.DATA_AUTH = T6.DATA_AUTH " +
                " WHERE T2.WORKSTATION_ID = :workstationId ";
        paramsMap.put("workstationId", workstationId);
        if (StrKit.isNotBlank(outDocId)) {
            getInfoSql += " AND T5.ID = :outDocId ";
            paramsMap.put("outDocId", outDocId);
        }

        if (StrKit.isNotBlank(itemCodeId)) {
            getInfoSql += " AND T1.ITEM_CODE_ID = :itemCodeId ";
            paramsMap.put("itemCodeId", itemCodeId);
        }

        try {
            List<Map<String, Object>> rsMaps = daoSupport.queryForMapList(getInfoSql, paramsMap);
            return Result.success(ServiceFacade.getMessageSource().getProText("获取成功", "default_module"), MapKeyToUpperCase.upperCaseMapList(rsMaps));
        } catch (Exception ex) {
            LOGGER.error("AGVOutSortingService.getItemListInfo func exception:" + ex.toString());
            return Result.fail(ServiceFacade.getMessageSource().getProText("获取失败", "default_module"));
        }
    }

    /**
     * 拆分 P_W_PICK_SPLIT_SAVE_SN
     * @param workstationId
     * @param isOrigin
     * @param isPrint
     * @param printNum
     * @param itemInfoList
     * @return
     */
    public Response doSorting(String workstationId, boolean isOrigin, boolean isPrint, int printNum, JSONArray itemInfoList) {
        //
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        JdbcTransactionDefinition transactionDefinition = null;

        // 权限
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        // 根据物料SN获取出库单单据号
        String getOutDockInfo = "SELECT T2.* FROM T_WMS_STOCK_INFO T1 LEFT JOIN T_WMS_OUTSTOCK_DOC T2 " +
                "ON T1.OUT_DOC = T2.DOC_NO AND T1.DATA_AUTH = T2.DATA_AUTH WHERE T1.ITEM_SN = ? AND T1.DATA_AUTH = ?";
        String getWmsStockInfoSql = "SELECT * FROM T_WMS_STOCK_INFO WHERE ITEM_SN = ? AND DATA_AUTH = ?";
        transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
//        transactionDefinition.setPropagationBehavior(PropagationBehavior.NESTED);
        transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        try {
            AGVBussService agvBussService = new AGVBussService();
            // 校验
            for (int i = 0; i < itemInfoList.size(); i++) {
                JSONObject itemInfoListJSONObject = itemInfoList.getJSONObject(i);
                String storageId = itemInfoListJSONObject.getString("STORAGE_ID");
                String itemSn = itemInfoListJSONObject.getString("ITEM_SN");
                WmsStockInfo wmsStockInfo = daoSupport.queryForBean(getWmsStockInfoSql, new Object[]{itemSn, dataAuth}, WmsStockInfo.class);
                if (wmsStockInfo == null) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("该物料SN未获取到库存信息:", "default_module") + itemSn);
                }
                if (StrKit.isBlank(wmsStockInfo.getAgvContainerId())) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("该物料SN未绑定容器:", "default_module") + itemSn);
                }
                AgvContainer agvContainer = daoSupport.find(wmsStockInfo.getAgvContainerId(), AgvContainer.class);
                String whId = agvBussService.getStorageIdByContainerSnAndDataAuthForItem(agvContainer.getContainerSn(), dataAuth);

                // AGV任务
                // TODO 触发器(任务完成后，AGV回传任务完成数据，将物料SN的库位修改为分配库位，并删除表T_AGV_STORAGE_STATUS的库位信息)
                // TODO 触发器(新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG))
                // TODO 新增AGV配送日志信息 T_AGV_ALLOCATION_LOG
                // TODO 新增AGV接口日志信息 T_AGV_HTTP_LOG

            }
            for (int i = 0; i < itemInfoList.size(); i++) {
                JSONObject itemInfoListJSONObject = itemInfoList.getJSONObject(i);
                String itemSn = itemInfoListJSONObject.getString("ITEM_SN");
                int itemQty = itemInfoListJSONObject.getInteger("ITEM_QTY");
                int splitQuantity = itemInfoListJSONObject.getInteger("SPLIT_QUANTITY");
                String storageId = itemInfoListJSONObject.getString("STORAGE_ID");
                Integer excessPickRate = itemInfoListJSONObject.getInteger("EXCESS_PICK_RATE");
                WmsOutstockDoc wmsOutstockDoc = daoSupport.queryForBean(getOutDockInfo, new Object[]{itemSn, dataAuth}, WmsOutstockDoc.class);
                if (wmsOutstockDoc == null) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("物料关联出库单信息获取失败", "default_module"));
                }
                // 判断库存数量和拆分数量
                if (splitQuantity <= 0 || splitQuantity > itemQty) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("物料拆分数量有误", "default_module"));
                }
                if(splitQuantity == itemQty) {
                    // TODO 直接出库

                } else {
                    // TODO 走拆分存储
                    Map<Integer, Object> params = new HashMap<>();
                    Map<Integer, Integer> outParams = new HashMap<>();
                    String proc = "P_W_OUT_MO_INFO_TIME";
                    // 调用存储过程
                    params = new HashMap<>();
                    params.put(1, dataAuth);
                    params.put(2, wmsOutstockDoc.getDocNo());
                    params.put(3, proc);
                    params.put(4, storageId);
                    params.put(5, "");
                    params.put(6, itemSn);
                    params.put(7, "0");
                    params.put(8, "");
                    params.put(9, isPrint ? "1" : "0");
                    params.put(10, printNum + "");
                    params.put(11, isOrigin ? "1" : "0");
                    params.put(12, splitQuantity + "");
                    params.put(13, excessPickRate != null ? "1" : "0");
                    params.put(14, "");
                    params.put(15, userPrincipal.getLocale());
                    outParams.put(16, Types.VARCHAR);
                    outParams.put(17, Types.VARCHAR);
                    Object[] result = daoSupport.executeProcedure(proc, params, outParams);
                    if(result.length > 0 && StrKit.toString(result[6]).substring(0,2).equals("OK")) {
                        //
                    } else {
                        transactionManager.rollback(transactionStatus);
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                ServiceFacade.getMessageSource().getProText("物料拆分存储过程异常:", "default_module") + StrKit.toString(result[6]));
                    }
                }
            }
            transactionManager.commit(transactionStatus);
            return Result.success(ServiceFacade.getMessageSource().getProText("分拣成功", "default_module"));
        } catch (Throwable e) {
            transactionManager.rollback(transactionStatus);
            throw e;
        }
    }
}
