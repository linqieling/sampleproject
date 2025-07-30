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
import moredev.agv.agvinfo.dto.AgvForWCSManualSchedulingDto;
import moredev.agv.agvinfo.dto.AgvForWCSOutboundDto;
import moredev.agv.agvinfo.model.entity.AgvContainer;
import moredev.agv.agvinfo.model.entity.AgvLineStorage;
import moredev.agv.agvinfo.model.entity.AgvStorageStatus;
import moredev.agv.agvinfo.vo.AGVContainerBaseVo;
import moredev.agv.agvinfo.vo.AGVInVo;
import moredev.agv.agvinfo.vo.AGVManualSchedulingVo;
import moredev.agv.agvinfo.web.error.BussCheck;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AGV入库配送逻辑
 */
@Service
public class AGVInDeliveryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVInDeliveryService.class);

    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * AGV入库配送
     * @param originSn 物料/容器/AGV库位SN
     * @param snList   物料SN列表
     * @deprecated
     * 1.判断输入值为物料SN，容器SN还是AGV库位，若输入值为物料SN，带出物料SN信息，配送时需校验物料是否绑定容器，若没有则报错提示，可扫多个SN；若输入值为容器SN，则带出容器SN下的所有物料信息；若输入值为AGV库位则将列表的SN绑定AGV库位。
     * 2.若输入值为AGV库位，校验库位是否空闲，并校验库位是否是AGV库位，校验通过修改SN库位为输入的AGV库位。
     * 3.按容器配置的优先级获取分配库位（容器料号配置的入库仓下的库位），先根据配置选择优先级库位，如最高级别（优先级）库位没有空余，分配次级（次优先）库位，如都没有，提示信息 例如：该物料没有剩余对应库位。如物料没有配置与容器及库位类型优先级，提示信息  例如：该物料未配置容器与库位类型优先级配置。
     * 4.新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
     * 5.获取绑定库位，分配库位，物料SN，单据号，发送任务到AGV。
     * 6.任务完成后，AGV回传任务完成数据，将物料SN的库位修改为分配库位，并删除表T_AGV_STORAGE_STATUS的库位信息。
     * 7.若物料原库位无物料并且是AB类库位，则自动补充物料到AB类库位。
     * 8.新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
     * @return
     */
    public Map<String, Object> inDelivery(String originSn, List<String> snList, String dataAuth) {
        Map<String, Object> rsMap = new HashMap<>();
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        // 需要配送的数组
        List<AgvForWCSOutboundDto> agvForWCSOutboundDtos = new ArrayList<>();
        // 是否可配送标志
        Boolean isDelivery = false;
        // AGV
        List<AGVInVo> agvInVos = new ArrayList<>();
        // TODO 添加事务信息
        try {
            /* 判断输入值为物料SN，容器SN还是AGV库位，若输入值为物料SN，带出物料SN信息，配送时需校验物料是否绑定容器，若没有则报错提示，可扫多个SN；
               若输入值为容器SN，则带出容器SN下的所有物料信息；若输入值为AGV库位则将列表的SN绑定AGV库位。 */
            // 1.1 判断是否为物料SN
            String getItemSnSql = "SELECT * FROM T_WMS_STOCK_INFO WHERE ITEM_SN = ? AND DATA_AUTH = ?";
            WmsStockInfo wmsStockInfo = daoSupport.queryForBean(getItemSnSql, new Object[]{originSn, dataAuth}, WmsStockInfo.class);
            // 1.2 判断是否为容器SN
            String getContainerSnSql = "SELECT * FROM T_AGV_CONTAINER WHERE CONTAINER_SN = ? AND DATA_AUTH = ?";
            AgvContainer agvContainer = daoSupport.queryForBean(getContainerSnSql, new Object[]{originSn, dataAuth}, AgvContainer.class);
            // 1.3 判断是否为AGV库位
            String getAgvSnSql = "SELECT T1.* FROM T_WMS_AREA T1 LEFT JOIN T_AGV_ATTR T2 ON T1.ID = T2.WH_ID " +
                    " WHERE T1.AREA_SN = ? AND T1.AREA_TYPE = '3' AND T1.DATA_AUTH = ? AND T2.IS_AGV_OPERATE = '1' AND T2.IS_AGV = '1'";
            WmsArea wmsArea = daoSupport.queryForBean(getAgvSnSql, new Object[]{originSn, dataAuth}, WmsArea.class);
            // 判断是否都为NULL, 则输入的是无效的SN信息
            if (wmsStockInfo == null && agvContainer == null && wmsArea == null) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("该SN不存在对应的物料/容器/AGV库位信息", "default_module"));
            }
            // 根据SN执行各自逻辑
            if (wmsStockInfo != null) {
                // 若为物料SN
                AGVInVo agvInVo = getAGVInfoByItemSn(wmsStockInfo, dataAuth);
                agvInVos.add(agvInVo);
                rsMap.put("code", ResponseCode.SUCCESS.getCode());
                rsMap.put("msg", ServiceFacade.getMessageSource().getProText("物料SN录入成功", "default_module"));
                rsMap.put("data", agvInVos);
                return rsMap;
            } else if (agvContainer != null) {
                // 若为容器SN
                agvInVos = getAGVInfoByContainerSn(originSn, dataAuth);
                rsMap.put("code", ResponseCode.SUCCESS.getCode());
                rsMap.put("msg", ServiceFacade.getMessageSource().getProText("容器SN录入成功", "default_module"));
                rsMap.put("data", agvInVos);
                return rsMap;
            }
            if (wmsArea != null) {
                // 若为库位SN
                if (snList.isEmpty()) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("没有入库的SN信息无法入库", "default_module"));
                } else {
                    List<AgvForWCSManualSchedulingDto> agvTaskList = new ArrayList<>();
                    // 若不为空，则开始执行入库
                    for(String sn : snList) {
                        // 获取产品SN对应信息
                        wmsStockInfo = daoSupport.queryForBean(getItemSnSql, new Object[]{originSn, dataAuth}, WmsStockInfo.class);
                        AGVInVo agvInVo = getAGVInfoByItemSn(wmsStockInfo, dataAuth);

                        Map<String, String> pramsMaps = new HashMap<>();
                        WmsStockInfo wmsStockInfoTemp = daoSupport.find(agvInVo.getId(), WmsStockInfo.class);

                        // 修改SN库位为输入的AGV库位
                        wmsStockInfoTemp.setStorageId(wmsArea.getId());
                        daoSupport.update(wmsStockInfoTemp);

                        // 新增配送库位信息（表T_AGV_STORAGE_STATUS），状态为占用
                        AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
                        agvStorageStatus.setItemSn(wmsStockInfo.getItemSn());
                        agvStorageStatus.setStatus("1");
                        agvStorageStatus.setStorageId(agvInVo.getToAgvStorageId());
                        daoSupport.insert(agvStorageStatus);

                        // 获取绑定库位，分配库位，物料SN，发送任务到AGV
                        AgvForWCSManualSchedulingDto agvForWCSManualSchedulingDto = new AgvForWCSManualSchedulingDto();
                        agvForWCSManualSchedulingDto.setITEM_SN(sn);
                        agvForWCSManualSchedulingDto.setFROM(wmsArea.getId());
                        agvForWCSManualSchedulingDto.setTO(agvInVo.getToAgvStorageId());
                        // TODO 单据号是ID还是docNum 非必填
                        agvForWCSManualSchedulingDto.setDOC_NUM(agvInVo.getDocNo());
                        // TODO 容器
                        agvForWCSManualSchedulingDto.setTYPE(null);
                        // TODO 产生任务的请求ID
                        agvForWCSManualSchedulingDto.setREQUESTID(null);
                        // TODO 配送顺序
                        agvForWCSManualSchedulingDto.setPRIORITY(null);
                        agvTaskList.add(agvForWCSManualSchedulingDto);
                    }
                    // TODO 执行请求
                    // TODO 任务完成后，AGV回传任务完成数据，将物料SN的库位修改为配送库位，并删除表T_AGV_STORAGE_STATUS的库位信息。
                    // TODO 若物料原库位空闲并且是AB类库位，则自动补充物料到AB类库位。
                    // TODO 新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
                    rsMap.put("code", ResponseCode.SUCCESS.getCode());
                    rsMap.put("msg", ServiceFacade.getMessageSource().getProText("配送完成", "default_module"));
                    rsMap.put("successStatus", true);
                    return rsMap;
                }
            } else {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("该SN不存在对应的物料/容器/AGV库位信息", "default_module"));
            }
        } catch (Throwable e) {
            LOGGER.error(e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw e;
        }
    }

    /**
     * 根据容器SN获取VO对象
     * @param sn
     * @param dataAuth
     * @return
     */
    public List<AGVInVo> getAGVInfoByContainerSn(String sn, String dataAuth) {
        // 若为容器SN，则需要找到容器SN下的所有物料信息
        String getSnInfoSql = "SELECT * FROM T_WMS_STOCK_INFO WHERE AGV_CONTAINER_ID = " +
                "(SELECT T2.ID FROM T_AGV_CONTAINER T2 WHERE T2.CONTAINER_SN = ? AND T2.DATA_AUTH = ?) ";
        List<WmsStockInfo> wmsStockInfos = daoSupport.queryForBeanList(getSnInfoSql, new Object[]{sn, dataAuth}, WmsStockInfo.class);
        if (wmsStockInfos.isEmpty()) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("该容器SN下未找到物料信息", "default_module"));
        }
        List<AGVInVo> agvInVos = new ArrayList<>();
        for (WmsStockInfo wmsStockInfo : wmsStockInfos) {
            AGVInVo agvInVo = getAGVInfoByItemSn(wmsStockInfo, dataAuth);
            agvInVos.add(agvInVo);
        }
        return agvInVos;
    }

    /**
     * 根据物料SN对象获取VO对象
     * @param wmsStockInfo
     * @param dataAuth
     * @return
     */
    public AGVInVo getAGVInfoByItemSn(WmsStockInfo wmsStockInfo, String dataAuth) {
        // 1. 判断物料SN是否绑定容器
        if (StrKit.isBlank(wmsStockInfo.getAgvContainerId())) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("该物料SN未绑定容器", "default_module"));
        }
        // 根据容器ID获取对应容器信息SN
        AgvContainer agvContainer = daoSupport.find(wmsStockInfo.getAgvContainerId(), AgvContainer.class);
        if (agvContainer == null) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("没有找到该物料SN绑定的容器信息", "default_module"));
        }
        AGVBussService agvBussService = new AGVBussService();
        AGVContainerBaseVo agvContainerBaseVo = agvBussService.getStorageObjectByContainerSnAndDataAuthForItem(agvContainer.getContainerSn(), dataAuth);
        String whId = agvContainerBaseVo.getWhId();
        String storageName = agvContainerBaseVo.getStorageName();
        String getSnInfoSql = "SELECT T1.ID, T1.ITEM_SN, T1.ITEM_QTY, T1.ITEM_LOT, T1.AGV_CONTAINER_ID, T1.DATA_AUTH, T2.ITEM_CODE, T3.DOC_NO, T4.TYPE_NAME, " +
                " T5.AREA_NAME AS WH_NAME, T6.AREA_NAME AS DISTRICT_NAME, T7.AREA_NAME AS STORAGE_NAME, T10.CONNECT_DOC " +
                " FROM T_WMS_STOCK_INFO T1 " +
                " LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID " +
                " LEFT JOIN T_WMS_RECEIVE_DOC T3 ON T1.IN_DOC = T3.DOC_NO AND T1.DATA_AUTH = T3.DATA_AUTH " +
                " LEFT JOIN T_WMS_DOC_TYPE T4 ON T4.TYPE_SN = T3.DOC_TYPE AND T1.DATA_AUTH = T4.DATA_AUTH " +
                " LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID " +
                " LEFT JOIN T_WMS_AREA T6 ON T6.ID = T1.DISTRICT_ID " +
                " LEFT JOIN T_WMS_AREA T7 ON T7.ID = T1.STORAGE_ID " +
                " LEFT JOIN T_WMS_RECEIVE_DETAIL T9 ON T9.ITEM_SN = T1.ITEM_SN AND T9.DOC_NO = T3.DOC_NO AND T9.DATA_AUTH = T3.DATA_AUTH " +
                " LEFT JOIN T_WMS_RECEIVE_ITEM T10 ON T10.ID = T9.ITEM_ID ";
        String getItemSnInfoWhereSql = " WHERE T1.ITEM_SN = ? AND T1.DATA_AUTH = ? AND T1.STATUS = '2'";
        // 若为物料SN
        AGVInVo agvInVo = daoSupport.queryForBean(getSnInfoSql + getItemSnInfoWhereSql,
                new Object[]{wmsStockInfo.getItemSn(), dataAuth}, AGVInVo.class);
        if (agvInVo == null) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("未获取到物料SN对应的信息", "default_module"));
        }
        agvInVo.setToAgvStorageId(whId);
        agvInVo.setToAgvStorageName(storageName);
        return agvInVo;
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
