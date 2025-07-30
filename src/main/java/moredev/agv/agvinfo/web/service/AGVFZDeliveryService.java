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
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.agvdelivery.model.entity.AgvTaskInfo;
import moredev.agv.agvinfo.model.entity.AgvContainer;
import moredev.agv.agvinfo.model.entity.AgvDocDispatch;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AGVFZDeliveryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVFZDeliveryService.class);

    private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 修改领料FZ的配送顺序
     * @param areaId
     * @param moNumberId
     * @param itemCodeIds
     * @return
     */
    public Response manualForItem(String areaId, String moNumberId, JSONArray itemCodeIds) {
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        JdbcTransactionDefinition transactionDefinition = null;
        transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
        transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        StringBuilder sb = new StringBuilder();
        if (itemCodeIds != null) {
            for (Object itemCodeIdObject : itemCodeIds) {
                sb.append(itemCodeIdObject + "','");
            }
            if (!itemCodeIds.isEmpty()) {
                sb = sb.delete(sb.length() - 3, sb.length());
            }
        }
        try {
            Map<String, String> paramsMaps = new HashMap<>();
            paramsMaps.put("areaId", areaId);
            paramsMaps.put("status", "0");

            String getAgvTaskInfoList = "SELECT T1.* FROM T_AGV_TASK_INFO T1 " +
                    " LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER AND T1.DATA_AUTH = T2.DATA_AUTH " +
                    " WHERE T1.AREA_ID = :areaId AND T1.STATUS = :status ";
            if (StrKit.isNotBlank(sb.toString())) {
                getAgvTaskInfoList += " AND T1.ITEM_CODE_ID IN ('" + sb + "') ";
            }
            if (StrKit.isNotBlank(moNumberId)) {
                getAgvTaskInfoList += " AND T2.ID = :moNumberId ";
                paramsMaps.put("moNumberId", moNumberId);
            }
            List<AgvTaskInfo> agvTaskInfos = daoSupport.queryForBeanList(getAgvTaskInfoList, paramsMaps, AgvTaskInfo.class);
            if (agvTaskInfos.isEmpty()) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("没有找到可修改的对应生产物料!", "default_module"));
            }

            // 根据线体和制令单号获取AGV生产任务信息表的数据
            BigDecimal bigDecimal = new BigDecimal(1);
            StringBuilder notIds = new StringBuilder();
            for (AgvTaskInfo agvTaskInfo : agvTaskInfos) {
                agvTaskInfo.setItemSeq(bigDecimal);
                bigDecimal.add(new BigDecimal(1));
                daoSupport.update(agvTaskInfo);
                notIds.append(agvTaskInfo.getId() + "','");
            }
            notIds = notIds.delete(notIds.length() - 3, notIds.length());

            // 修改其他数据顺序
            String getOtherInfosSql = "SELECT * FROM T_AGV_TASK_INFO WHERE STATUS = ? AND ID NOT IN('" + notIds + "') ORDER BY ITEM_SEQ ASC ";
            List<AgvTaskInfo> otherAgvTaskInfos = daoSupport.queryForBeanList(getOtherInfosSql, new Object[]{"0"}, AgvTaskInfo.class);
            for (AgvTaskInfo agvTaskInfo : otherAgvTaskInfos) {
                agvTaskInfo.setItemSeq(bigDecimal);
                bigDecimal.add(new BigDecimal(1));
                daoSupport.update(agvTaskInfo);
            }
            transactionManager.commit(transactionStatus);
            return Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
        } catch (Throwable e) {
            LOGGER.error(e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw e;
        }
    }

    /**
     * 人工补料
     * @param itemList
     * @return
     */
    public Response manualSupplement(String itemType, JSONArray itemList) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        // 事务
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        JdbcTransactionDefinition transactionDefinition = null;
        transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
        transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        transactionStatus = transactionManager.getTransaction(transactionDefinition);
        try {
            // 获取收发类型来源
            String getAgvDocDispatchSql = "SELECT * FROM T_AGV_DOC_DISPATCH WHERE DATA_AUTH = ? AND CREATE_TYPE = ?";
            String createType = "Z".equals(itemType) ? "4" : "3";
            AgvDocDispatch agvDocDispatch = daoSupport.queryForBean(getAgvDocDispatchSql, new Object[]{dataAuth, createType}, AgvDocDispatch.class);
            String dispatchSn = "";
            if (agvDocDispatch == null) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("未配置物料的收发类型来源!", "default_module"));
            } else {
                dispatchSn = agvDocDispatch.getDispatchType();
            }

            // 获取当前最大的配送顺序
            String getMaxSeqSql = "SELECT coalesce(MAX(ITEM_SEQ), 0) FROM T_AGV_TASK_INFO WHERE DATA_AUTH = ?";
            int maxSeq = daoSupport.queryForInt(getMaxSeqSql, dataAuth);

            GetSnService gss = new GetSnService();
            String DOC_TYPE = "DJ12";
            // 新增新的生产领料单
            String docNo = gss.getSnForDocNum(DOC_TYPE, dispatchSn,
                    userPrincipal.getUserId(), userPrincipal.getDataAuth());
            if (docNo.indexOf("NG") != -1) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), docNo);
            }
            String employeeId = IdKit.fastSimpleUUID();
            WmsOutstockDoc WmsOutstockDoc = new WmsOutstockDoc();
            WmsOutstockDoc.setId(employeeId);
            // 出库单
            WmsOutstockDoc.setDocNo(docNo);
            // 单据类型
            WmsOutstockDoc.setDocType(DOC_TYPE);
            // 收发类型
            WmsOutstockDoc.setDispatchSn(dispatchSn);
            // 单据状态 1-开立
            WmsOutstockDoc.setDocStatus("1");
            daoSupport.insert(WmsOutstockDoc);

            for (int i = 0; i < itemList.size(); i++) {
                JSONObject itemObject = itemList.getJSONObject(i);
                // 线体
                String areaId = itemObject.getString("areaId");
                // 制令单
                String moNumber = itemObject.getString("moNumber");
                // 物料料号ID
                String itemCodeId = itemObject.getString("itemCodeId");
                // 项次
                BigDecimal itemSeq = itemObject.getBigDecimal("itemSeq");
                // 计划数量
                BigDecimal planQty = itemObject.getBigDecimal("planQty");
                // 物料料号
                String itemCode = itemObject.getString("coItem#itemCode");
                // 关联单号
                String connectDoc = itemObject.getString("wsmOut#docNo");
                // 所在仓库代码
                String whId = itemObject.getString("whId");
                // 批次号
                // String batchNumber = "";
                // 状态
                String status = "1";

                WmsOutstockItem WmsOutstockItem = new WmsOutstockItem();
                WmsOutstockItem.setId(IdKit.fastSimpleUUID());
                // 关联主表id
                WmsOutstockItem.setOutstockDocId(employeeId);
                WmsOutstockItem.setDocNo(docNo);
                WmsOutstockItem.setItemSeq(itemSeq);
                WmsOutstockItem.setItemCode(itemCode);
                WmsOutstockItem.setPlanQty(planQty);
                WmsOutstockItem.setWhId(whId);
                WmsOutstockItem.setStatus(status);
                if(StrKit.isNotBlank(connectDoc)) {
                    WmsOutstockItem.setConnectDoc(connectDoc);
                }
                daoSupport.insert(WmsOutstockItem);

                // 新增AGV生产任务
                AgvTaskInfo agvTaskInfo = new AgvTaskInfo();
                // 设置制令单号
                if (StrKit.isNotBlank(moNumber)) {
                    agvTaskInfo.setMoNumber(moNumber);
                }
                // 设置生产领料单号
                agvTaskInfo.setOutDocId(employeeId);
                // 设置物料料号ID
                agvTaskInfo.setItemCodeId(itemCodeId);
                // 设置配送顺序
                agvTaskInfo.setItemSeq(itemSeq.add(new BigDecimal(maxSeq)));
                // 设置分拣区
                agvTaskInfo.setWhId(whId);
                // 设置线体
                if (StrKit.isNotBlank(areaId)) {
                    agvTaskInfo.setAreaId(areaId);
                }
                // 设置配送状态
                agvTaskInfo.setStatus("0");
                // 设置已配送数量
                agvTaskInfo.setItemQty(new BigDecimal(0));
                // 设置需求数量
                agvTaskInfo.setPlanQty(planQty);
                daoSupport.insert(agvTaskInfo);
            }
            transactionManager.commit(transactionStatus);
            return Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
        } catch (Throwable e) {
            transactionManager.rollback(transactionStatus);
            throw e;
        }
    }
}
