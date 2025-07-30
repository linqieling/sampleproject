package moredev.agv.agvinfo.web.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.agvinfo.dto.AgvForWCSOutboundDto;
import moredev.agv.agvinfo.model.entity.*;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AGVOutDeliveryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVOutDeliveryService.class);

    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * AGV出库配送-获取物料明细
     * ***按单据或单据类型配置的策略顺序-暂未实现*** 2023-06-08
     * @param docNo
     * @param itemCodeId
     * @param dataAuth
     * @return
     */
    public Response getItemDetails(String docNo, String itemCodeId, String dataAuth) {
        try {
            // 构造sql参数
            Map<String, String> paramsMap = new HashMap<String, String>();
            paramsMap.put("docNo", docNo);
            paramsMap.put("itemCodeId", itemCodeId);
            paramsMap.put("dataAuth", dataAuth);
            // 获取数据
            String sqlStr = "SELECT T1.ID, T1.STORAGE_ID, T1.WH_ID, T1.ITEM_SN, T1.ITEM_LOT AS ITEM_BATCH, T1.ITEM_QTY AS ITEM_NUM, " +
                    "T2.AREA_NAME AS WAREHOUSE_LOCATION_NAME, T3.AREA_NAME AS WAREHOUSE_NAME FROM T_WMS_OUTSTOCK_DETAIL T1 " +
                    "LEFT JOIN T_WMS_AREA T2 ON T1.STORAGE_ID = T2.ID LEFT JOIN T_WMS_AREA T3 ON T1.WH_ID = T2.ID " +
                    "WHERE T1.DOC_NO = :docNo AND T1.DATA_AUTH = :dataAuth AND T1.ITEM_CODE_ID = :itemCodeId";
            List<Map<String, Object>> rsList = daoSupport.queryForMapList(sqlStr, paramsMap);
            return Result.success(ServiceFacade.getMessageSource().getProText("获取成功", "default_module"), rsList);
        } catch (Exception ex) {
            //事务回滚
            LOGGER.error("AGVOutDeliveryService.getItemDetails func exception:" + ex.toString());
            return Result.fail(ServiceFacade.getMessageSource().getProText("获取失败", "default_module"));
        }
    }

    /**
     * 出库配送
     * @param docId 出库单ID
     * @param outboundPointId AGV出库点位
     * @param itemInfoList 配送的物料信息
     * @deprecated 分配库位为当前选择的仓库/库区/工作中心下的库位，若选择为工作中心，
     * 则根据线体对应库位信息获取工作中心对应的库位，按物料料号配置的优先级获取分配库位，
     * 先根据配置选择优先级库位，如最高级别（优先级）库位没有空余，分配次级（次优先）库位，
     * 如都没有，提示信息 例如：该物料没有剩余对应库位。如物料没有配置与容器及库位类型优先级，
     * 提示信息  例如：该物料未配置容器与库位类型优先级配置
     * @return
     */
    public Response outDelivery(String docId, String outboundPointId, JSONArray itemInfoList) {
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        // 权限
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        // 需要配送的数组
        List<AgvForWCSOutboundDto> agvForWCSOutboundDtos = new ArrayList<>();
        // 是否可配送标志
        Boolean isDelivery = false;
        // TODO 添加事务信息
        try {
            // 1. 获取基础数据
            // 1.1 根据docId获取出库单数据
            WmsOutstockDoc wmsOutstockDoc = daoSupport.find(docId, WmsOutstockDoc.class);
            if (wmsOutstockDoc == null) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("出库单获取失败", "default_module"));
            }
            // 1.2 获取出库点信息
            AgvLineStorage agvLineStorage = daoSupport.find(outboundPointId, AgvLineStorage.class);
            if (agvLineStorage == null) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("线边仓库位分类信息获取失败", "default_module"));
            }
            // 1.3 若选择为工作中心
            String workstationId = agvLineStorage.getWorkstationId();
            if (StrKit.isNotBlank(workstationId)) {
                // 1.3.1 获取当前工作中心对应的线体or车间
                CoArea coArea = daoSupport.find(workstationId, CoArea.class);
                if (coArea == null) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("工作中心对应线体或车间获取失败", "default_module"));
                }
                // 1.3.2 找到优先级的库位ID
                Map<String, String> paramsMap = new HashMap<>();
                paramsMap.put("workstationId", workstationId);
                String getWhIdSql = "SELECT T1.VOLUME, T2.WH_ID AS FIRST_STORAGE_WH_ID, T3.WH_ID AS SECOND_STORAGE_WH_ID " +
                        "FROM T_AGV_CONTAINER_PRIORITY T1 " +
                        "LEFT JOIN T_AGV_ATTR T2 ON T1.FIRST_STORAGE_TYPE = T2.AREA_TYPE " +
                        "AND T2.WH_ID IN (SELECT STORAGE_ID FROM T_AGV_LINE_STORAGE WHERE WORKSTATION_ID = :workstationId) " +
                        "AND T2.IS_AGV_OPERATE = '1' AND T2.IS_AGV = '1' " +
                        "LEFT JOIN T_AGV_ATTR T3 ON T1.SECOND_STORAGE_TYPE = T3.AREA_TYPE " +
                        "AND T3.WH_ID IN (SELECT STORAGE_ID FROM T_AGV_LINE_STORAGE WHERE WORKSTATION_ID = :workstationId) " +
                        "AND T3.IS_AGV_OPERATE = '1' AND T3.IS_AGV = '1' " +
                        "WHERE T1.CONTAINER_CODE_ID = :containerCodeId ";
                for(int i = 0; i < itemInfoList.size(); i++) {
                    isDelivery = false;
                    // 获取物料ID
                    JSONObject itemInfo = itemInfoList.getJSONObject(i);
                    String itemCodeId = itemInfo.getString("itemCodeId");
                    int deliveryNum = itemInfo.getInteger("deliveryNum");
                    // 获取物料明细，进行配送
                    JSONArray itemDetails = itemInfo.getJSONArray("itemDetails");
                    paramsMap.put("containerCodeId", itemCodeId);
                    Map<String, Object> toWhIdList = MapKeyToUpperCase.upperCaseMap(daoSupport.queryForMap(getWhIdSql, paramsMap));

                    // 查找最高级优先仓库是否满足需求
                    if (toWhIdList.get("FIRST_STORAGE_WH_ID") != null) {
                        // 分配库位（AGV终点）
                        String to = String.valueOf(toWhIdList.get("FIRST_STORAGE_WH_ID"));
                        List<WmsStockInfo> wmsStockInfos = checkWhIsDelivery(to, workstationId, deliveryNum, itemDetails);
                        if (!wmsStockInfos.isEmpty()) {
                            // 满足 设置为可配送
                            isDelivery = true;
                            // 设置为占用状态
                            boolean setStatus = addDeliveryStorageStatus(to, wmsStockInfos);
                            if (!setStatus) {
                                // 若设置失败返回异常
                                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                        ServiceFacade.getMessageSource().getProText("该库位已被占用，无法配送", "default_module"));
                            }
                            // 添加到AGV待发送请求列表中
                            addWmsStockInfo(agvForWCSOutboundDtos, to, docId, wmsStockInfos);
                        }
                    }
                    // 若次优先级库位没有配置且主优先级库位也无法配送，返回报错
                    if (toWhIdList.get("SECOND_STORAGE_WH_ID") == null && !isDelivery) {
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                ServiceFacade.getMessageSource().getProText("没有可配送的主/次优先级库位", "default_module"));
                    }
                    // 若有次优先级库位且主优先级库位不能配送的情况，这个时候需要获取次优先级库位查看是否可配送
                    if (toWhIdList.get("SECOND_STORAGE_WH_ID") != null && !isDelivery) {
                        // 分配库位（AGV终点）
                        String to = String.valueOf(toWhIdList.get("SECOND_STORAGE_WH_ID"));
                        List<WmsStockInfo> wmsStockInfos = checkWhIsDelivery(to, workstationId, deliveryNum, itemDetails);
                        if (!wmsStockInfos.isEmpty()) {
                            // 满足 设置为可配送
                            isDelivery = true;
                            // 设置为占用状态
                            boolean setStatus = addDeliveryStorageStatus(to, wmsStockInfos);
                            if (!setStatus) {
                                // 若设置失败返回异常
                                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                        ServiceFacade.getMessageSource().getProText("该库位已被占用，无法配送", "default_module"));
                            }
                            // 添加到AGV待发送请求列表中
                            addWmsStockInfo(agvForWCSOutboundDtos, to, docId, wmsStockInfos);
                        }
                    }
                    // 最后进行判断是否可配送，如果不可配送就返回错误
                    if (!isDelivery) {
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                ServiceFacade.getMessageSource().getProText("没有可配送的主/次优先级库位", "default_module"));
                    }
                }
            } else {
                /* 1.5
                    按物料料号配置的 获取物料料号绑定的容器SN 然后根据容器SN获取优先库位信息
                    再从AGV属性中根据优先库位类型查找对应的库位信息 同时还要根据分配库位的物料剩余库存信息进行判断 T_AGV_CONTAINER
                */
                // 获取仓库/库区/库位对应的所有库位信息SQL
                String subSql = " (SELECT ID FROM T_WMS_AREA WHERE ID = :whId AND AREA_TYPE = '3' UNION " +
                        " SELECT ID FROM T_WMS_AREA WHERE SUPERIOR_ID = :whId AND AREA_TYPE = '3' UNION " +
                        " SELECT ID FROM T_WMS_AREA WHERE SUPERIOR_ID IN (SELECT ID FROM T_WMS_AREA WHERE SUPERIOR_ID = :whId) AND AREA_TYPE = '3') ";
                // 获取对应的库位信息SQL
                String getAvailableInfoSql = " SELECT T4.WH_ID AS FIRST_STORAGE_ID, T5.WH_ID AS SECOND_STORAGE_ID FROM T_WMS_STOCK_INFO T1 " +
                        " LEFT JOIN T_AGV_CONTAINER T2 ON T1.AGV_CONTAINER_ID = T2.ID " +
                        " LEFT JOIN T_AGV_CONTAINER_PRIORITY T3 WHERE T2.CONTAINER_CODE_ID = T3.CONTAINER_CODE_ID " +
                        " LEFT JOIN T_AGV_ATTR T4 ON T4.AREA_TYPE = T3.FIRST_STORAGE_TYPE AND T4.DATA_AUTH = T3.DATA_AUTH " +
                        " AND T4.WH_ID IN " + subSql + " AND T4.IS_AGV_OPERATE = '1' AND T4.IS_AGV = '1' " +
                        " LEFT JOIN T_AGV_ATTR T5 ON T5.AREA_TYPE = T3.SECOND_STORAGE_TYPE AND T5.DATA_AUTH = T3.DATA_AUTH " +
                        " AND T5.WH_ID IN " + subSql + "AND T5.IS_AGV_OPERATE = '1' AND T5.IS_AGV = '1' " +
                        " LEFT JOIN T_AGV_STORAGE_STATUS T6 ON T4.WH_ID = T6.STORAGE_ID " +
                        " LEFT JOIN T_AGV_STORAGE_STATUS T7 ON T4.WH_ID = T7.STORAGE_ID " +
                        " WHERE T6.STATUS <> '1' AND T7.STATUS <> '1' AND T1.ID = :id AND (T4.WH_ID IS NOT NULL OR T5.WH_ID IS NOT NULL) ";
                Map<String, String> pramsMaps = new HashMap<>();
                // 获取所有可配送的仓库信息
                for(int i = 0; i < itemInfoList.size(); i++) {
                    JSONObject deliveryInfoObj = itemInfoList.getJSONObject(i);
                    String itemInfoId = deliveryInfoObj.getString("itemInfoId");
                    String itemSn = deliveryInfoObj.getString("itemSn");
                    pramsMaps.put("id", itemInfoId);
                    pramsMaps.put("whId", outboundPointId);
                    List<Map<String, Object>> whIdList = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(getAvailableInfoSql, pramsMaps));
                    // 判断是否存在数据
                    if(whIdList.isEmpty()) {
                        // 若没有找到物料对应容器的在所选出库点上的可出库库位
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                ServiceFacade.getMessageSource().getProText("没有找到物料SN对应容器的在所选出库点上的可出库库位:", "default_module")+itemSn);
                    } else {
                        isDelivery = false;
                        // 遍历可以AGV配送的库位数据
                        for (Map<String, Object> whInfo : whIdList) {
                            Object firstStorageId = whInfo.get("FIRST_STORAGE_ID");
                            Object secondStorageId = whInfo.get("SECOND_STORAGE_ID");
                            if (StrKit.isNotBlank(firstStorageId)) {
                                isDelivery = true;
                                // 设置为占用状态
                                addDeliveryStorageStatus(String.valueOf(firstStorageId), itemSn);
                                // 添加到AGV待发送请求列表中
                                WmsStockInfo wmsStockInfo = daoSupport.find(itemInfoId, WmsStockInfo.class);
                                agvForWCSOutboundDtos = addWmsStockInfo(agvForWCSOutboundDtos, String.valueOf(firstStorageId), docId, wmsStockInfo);
                                break;
                            }
                            if (StrKit.isNotBlank(secondStorageId)){
                                isDelivery = true;
                                // 设置为占用状态
                                addDeliveryStorageStatus(String.valueOf(secondStorageId), itemSn);
                                // 添加到AGV待发送请求列表中
                                WmsStockInfo wmsStockInfo = daoSupport.find(itemInfoId, WmsStockInfo.class);
                                agvForWCSOutboundDtos = addWmsStockInfo(agvForWCSOutboundDtos, String.valueOf(secondStorageId), docId, wmsStockInfo);
                                break;
                            }
                        }
                        // 若不存在可配送的点位，报错
                        if (isDelivery) {
                            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                    ServiceFacade.getMessageSource().getProText("没有符合物料SN对应容器的在所选出库点上的可出库库位:", "default_module")+itemSn);
                        }
                    }
                }
            }
            if (agvForWCSOutboundDtos.isEmpty()) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("没有可执行的AGV任务", "default_module"));
            } else {
                // TODO 触发器(任务完成后，AGV回传任务完成数据，将物料SN的库位修改为分配库位，并删除表T_AGV_STORAGE_STATUS的库位信息)
                // TODO 触发器(新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG))
                // TODO 新增AGV配送日志信息 T_AGV_ALLOCATION_LOG
                // TODO 新增AGV接口日志信息 T_AGV_HTTP_LOG
            }
        } catch (Throwable e) {
            transactionManager.rollback(transactionStatus);
            throw e;
        }
        return null;
    }


    /**
     * 校验/新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。 0空闲 1占用
     * @param toStorageId
     * @param wmsStockInfos
     */
    private boolean addDeliveryStorageStatus(String toStorageId, List<WmsStockInfo> wmsStockInfos){
        if (wmsStockInfos.isEmpty()) {
            return false;
        }
        List<String> snList = wmsStockInfos.stream().map(WmsStockInfo::getItemSn).collect(Collectors.toList());
        String snsStr = snList.stream().map(s -> "'" + s + "'").collect(Collectors.joining(", "));
        String getStorageStatusSql = "SELECT COUNT(1) FROM T_AGV_STORAGE_STATUS WHERE STORAGE_ID = ? AND ITEM_SN in (" +
                snsStr + ") AND STATUS = '1'";
        int count = daoSupport.queryForInt(getStorageStatusSql, toStorageId);
        if (count > 0) {
            // >0的情况返回-1 抛异常存在占用的分配库位
            return false;
        } else {
            // <=0的情况 写入到数据库中
            for (WmsStockInfo wmsStockInfo : wmsStockInfos) {
                addDeliveryStorageStatus(toStorageId, wmsStockInfo.getItemSn());
            }
            return true;
        }
    }

    /**
     * 写入当前库位状态到数据库
     * @param toStorageId
     * @param itemSn
     */
    public void addDeliveryStorageStatus(String toStorageId, String itemSn){
        AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
        agvStorageStatus.setStorageId(toStorageId);
        agvStorageStatus.setItemSn(itemSn);
        agvStorageStatus.setStatus("1");
        daoSupport.insert(agvStorageStatus);
    }

    /**
     * 根据工作中心ID和库位ID和配送物料的数量判断是否可进行配送
     * @param storageId
     * @param workstationId
     * @param deliveryNum
     * @param itemDetails
     * @return
     */
    private List<WmsStockInfo> checkWhIsDelivery(String storageId, String workstationId, int deliveryNum, JSONArray itemDetails){
        String getWhVolumeSql = "SELECT COALESCE(T1.VOLUME, 0) VOLUME, COALESCE(T2.ITEM_QTY, 0) ITEM_QTY " +
                "FROM T_AGV_LINE_STORAGE T1 " +
                "LEFT JOIN T_WMS_STOCK_INFO T2 ON T2.WH_ID = T1.STORAGE_ID " +
                "WHERE T1.WORKSTATION_ID = :workstationId AND T1.STORAGE_ID = :storageId ";
        Map<String, String> paramsMap = new HashMap<>();
        List<WmsStockInfo> wmsStockInfos = new ArrayList<>();
        // 分配库位（AGV终点）
        paramsMap.put("storageId", storageId);
        paramsMap.put("workstationId", workstationId);
        Map<String, Object> whStockInfo = MapKeyToUpperCase.upperCaseMap(daoSupport.queryForMap(getWhVolumeSql, paramsMap));
        int volume = Integer.parseInt(String.valueOf(whStockInfo.get("VOLUME")));
        int itemQty = Integer.parseInt(String.valueOf(whStockInfo.get("ITEM_QTY")));
        // 当线边仓容量 >= 仓库的库存 + 需要配送的库存的时候 即可配送
        if (volume >= itemQty + deliveryNum) {
            for (int j = 0; j < itemDetails.size(); j++) {
                String detailId = itemDetails.getString(j);
                WmsStockInfo wmsStockInfo = daoSupport.find(detailId, WmsStockInfo.class);
                if (wmsStockInfo == null) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("未获取到物料库存信息", "default_module"));
                } else {
                    wmsStockInfos.add(wmsStockInfo);
                }
            }
        }
        return wmsStockInfos;
    }

    /**
     * 生成配送逻辑
     * @param agvForWCSOutboundDtos 需要向AGV发送配送请求的数据列表
     * @param to AGV请求的配送库位
     * @param docId 单据号
     * @param wmsStockInfos 仓库的库存信息对象列表
     * @return
     */
    private List<AgvForWCSOutboundDto> addWmsStockInfo(List<AgvForWCSOutboundDto> agvForWCSOutboundDtos, String to,
                                                       String docId, List<WmsStockInfo> wmsStockInfos){
        for (WmsStockInfo wmsStockInfo : wmsStockInfos) {
            agvForWCSOutboundDtos = addWmsStockInfo(agvForWCSOutboundDtos, to, docId, wmsStockInfo);
        }
        return agvForWCSOutboundDtos;
    }

    /**
     * 生成配送逻辑
     * @param agvForWCSOutboundDtos 需要向AGV发送配送请求的数据列表
     * @param to AGV请求的配送库位
     * @param docId 单据号
     * @param wmsStockInfo 仓库的库存信息对象
     * @return
     */
    private List<AgvForWCSOutboundDto> addWmsStockInfo(List<AgvForWCSOutboundDto> agvForWCSOutboundDtos, String to,
                                                       String docId, WmsStockInfo wmsStockInfo){
        // 绑定库位（AGV起点）
        String from = wmsStockInfo.getStorageId();
        // 物料SN
        String itemSn = wmsStockInfo.getItemSn();
        AgvForWCSOutboundDto agvForWCSOutboundDto = new AgvForWCSOutboundDto();
        agvForWCSOutboundDto.setITEM_SN(itemSn);
        agvForWCSOutboundDto.setFROM(from);
        agvForWCSOutboundDto.setTO(to);
        // TODO 单据号是ID还是docNum 非必填
        agvForWCSOutboundDto.setDOC_NUM(docId);
        // TODO 容器
        agvForWCSOutboundDto.setTYPE(null);
        // TODO 产生任务的请求ID
        agvForWCSOutboundDto.setREQUESTID(null);
        // TODO 配送顺序
        agvForWCSOutboundDto.setPRIORITY(null);
        agvForWCSOutboundDtos.add(agvForWCSOutboundDto);
        return agvForWCSOutboundDtos;
    }
}
