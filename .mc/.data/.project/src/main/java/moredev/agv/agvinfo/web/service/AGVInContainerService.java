package moredev.agv.agvinfo.web.service;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.agvinfo.dto.AgvForWCSInContainerDto;
import moredev.agv.agvinfo.model.entity.AgvContainer;
import moredev.agv.agvinfo.model.entity.AgvStorageStatus;
import moredev.agv.agvinfo.vo.AGVInContainerVo;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * AGV容器入库配送逻辑
 */
@Service
public class AGVInContainerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVInContainerService.class);

    private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * AGV容器入库
     *
     * @param originSn 物料/容器/AGV库位SN
     * @param snList   物料SN列表
     * @return Response
     * @deprecated 1.判断输入值为容器SN还是AGV库位，若输入值为容器SN，带出容器SN信息（表T_AGV_CONTAINER），若输入值为AGV库位则将列表的SN绑定AGV库位。
     * 2.判断容器是否有绑定物料，若有并且物料数量大于0则提示容器已有绑定物料，需先解绑并将物料移至新容器；如容器绑定剩余物料为0，在容器入库时，
     * 系统自动对物料与容器进行解绑
     * 3.若输入值为AGV库位，校验库位是否空闲，并校验库位是否是AGV库位，校验判断库存是否有该容器信息，若没有则新增容器SN的库存信息，
     * 库位为输入的AGV库位，若有则修改容器库位为输入的AGV库位。
     * 4.按容器配置的优先级获取分配库位（容器料号配置的入库仓下的库位），先根据配置选择优先级库位，如最高级别（优先级）库位没有空余，
     * 分配次级（次优先）库位，如都没有，提示信息 例如：该容器没有剩余对应库位。如容器没有配置与容器及库位类型优先级，提示信息
     * 例如：该容器未配置容器与库位类型优先级配置。
     * 5.新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
     * 6.获取绑定库位，分配库位，容器SN发送任务到AGV。
     * 7.任务完成后，AGV回传任务完成数据，将容器SN的库位修改为分配库位，并删除表T_AGV_STORAGE_STATUS的库位信息。
     * 8.若容器原库位无容器并且是AB类库位，则自动补充容器到AB类库位。
     * 9.新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
     */
    public Map<String, Object> inDelivery(String originSn, List<String> snList, String dataAuth) {
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        Map<String, Object> rsMap = new HashMap<>();
        List<AGVInContainerVo> rsList = new ArrayList<>();
        // TODO 添加事务信息
        try {
            /* 判断输入值为容器SN还是AGV库位，若输入值为容器SN，带出容器SN信息（表T_AGV_CONTAINER），若输入值为AGV库位则将列表的SN绑定AGV库位 */
            // 1.1 判断是否为容器SN
            String getContainerSnSql = "SELECT * FROM T_AGV_CONTAINER WHERE CONTAINER_SN = ? AND DATA_AUTH = ?";
            AgvContainer agvContainer = daoSupport.queryForBean(getContainerSnSql, new Object[]{originSn, dataAuth}, AgvContainer.class);
            // 1.3 判断是否为AGV库位
            String getAgvSnSql = "SELECT T1.* FROM T_WMS_AREA T1 LEFT JOIN T_AGV_ATTR T2 ON T1.ID = T2.WH_ID " +
                    " WHERE T1.AREA_SN = ? AND T1.AREA_TYPE = '3' AND T1.DATA_AUTH = ? AND T2.IS_AGV_OPERATE = '1' AND T2.IS_AGV = '1'";
            WmsArea wmsArea = daoSupport.queryForBean(getAgvSnSql, new Object[]{originSn, dataAuth}, WmsArea.class);
            // 判断是否都为NULL, 则输入的是无效的SN信息
            if (agvContainer == null && wmsArea == null) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("该SN不存在对应的容器/AGV库位信息", "default_module"));
            }
            // 根据容器SN执行逻辑
            if (agvContainer != null) {
                AGVInContainerVo agvInfoByContainerSn = getAGVInfoByContainerSn(agvContainer, dataAuth);
                rsMap.put("code", ResponseCode.SUCCESS.getCode());
                rsMap.put("msg", "AGV容器录入成功");
                rsMap.put("data", agvInfoByContainerSn);
                return rsMap;
            } else {
                // 若为库位SN
                if (snList.isEmpty()) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("没有入库的SN信息无法入库", "default_module"));
                } else {
                    List<AgvForWCSInContainerDto> agvTaskList = new ArrayList<>();
                    // 若不为空，则开始执行入库
                    for(String sn : snList) {
                        // TODO 提交的时候重新再取一下库位信息，避免长时间未提交导致库位已经被其他功能占用？
//                        AGVBussService agvBussService = new AGVBussService();
//                        String whId = agvBussService.getStorageIdByContainerSnAndDataAuthForItem(sn, dataAuth);
                        AgvContainer listContainerSn = daoSupport.queryForBean(getContainerSnSql, new Object[]{sn, dataAuth}, AgvContainer.class);
                        AGVInContainerVo agvInfoByContainerSn = getAGVInfoByContainerSn(listContainerSn, dataAuth);
                        rsList.add(agvInfoByContainerSn);
                        // 如容器绑定剩余物料为0，在容器入库时，系统自动对物料与容器进行解绑
                        String updateStockInfoSql = "UPDATE T_WMS_STOCK_INFO SET AGV_CONTAINER_ID = null WHERE " +
                                " AGV_CONTAINER_ID = (SELECT ID FROM T_AGV_CONTAINER WHERE CONTAINER_SN = ? " +
                                " AND DATA_AUTH = ?) AND ITEM_QTY = '0'";
                        daoSupport.executeSQL(updateStockInfoSql, sn, dataAuth);

                        // 新增配送库位信息（表T_AGV_STORAGE_STATUS），状态为占用
                        AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
                        agvStorageStatus.setItemSn(sn);
                        agvStorageStatus.setStatus("1");
                        agvStorageStatus.setStorageId(wmsArea.getId());
                        daoSupport.insert(agvStorageStatus);

                        // 获取绑定库位，分配库位，物料SN，发送任务到AGV
                        AgvForWCSInContainerDto agvForWCSInContainerDto = new AgvForWCSInContainerDto();
                        agvForWCSInContainerDto.setITEM_SN(sn);
                        agvForWCSInContainerDto.setFROM(wmsArea.getId());
                        agvForWCSInContainerDto.setTO(agvInfoByContainerSn.getWhId());
                        // TODO 单据号是ID还是docNum 非必填
                        agvForWCSInContainerDto.setDOC_NUM(null);
                        // TODO 容器
                        agvForWCSInContainerDto.setTYPE(null);
                        // TODO 产生任务的请求ID
                        agvForWCSInContainerDto.setREQUESTID(null);
                        // TODO 配送顺序
                        agvForWCSInContainerDto.setPRIORITY(null);
                        agvTaskList.add(agvForWCSInContainerDto);
                    }
                }
                // TODO 配送agvForWCSOutboundDtos
                // TODO 任务完成后，AGV回传任务完成数据，将容器SN的库位修改为分配库位，并删除表T_AGV_STORAGE_STATUS的库位信息。
                // TODO 若容器原库位无容器并且是AB类库位，则自动补充容器到AB类库位。
                // TODO 新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
                rsMap.put("code", ResponseCode.SUCCESS.getCode());
                rsMap.put("msg", "AGV容器入库成功");
                rsMap.put("successStatus", true);
                return rsMap;
            }
        } catch (Throwable e) {
            LOGGER.error(e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw e;
        }
    }

    /**
     * 根据容器SN获取VO对象
     * @param agvContainer AgvContainer对象
     * @return AGVInContainerVo
     */
    public AGVInContainerVo getAGVInfoByContainerSn(AgvContainer agvContainer, String dataAuth) {
        // 判断容器是否有绑定物料，若有并且物料数量大于0则提示容器已有绑定物料，需先解绑并将物料移至新容器；如容器绑定剩余物料为0，在容器入库时，系统自动对物料与容器进行解绑
//        String getContainerBindInfoSql = "SELECT COUNT(NUM) FROM ( " +
        String getContainerBindInfoSql = " SELECT coalesce(ITEM_QTY, 0) AS NUM FROM T_WMS_STOCK_INFO WHERE AGV_CONTAINER_ID = :agvContainerId " +
                " UNION SELECT coalesce(PRO_QTY, 0) AS NUM FROM T_WIP_TRACKING WHERE AGV_CONTAINER_ID = :agvContainerId";
        Map<String, String> paramsMaps = new HashMap<>();
        paramsMaps.put("agvContainerId", agvContainer.getId());
        List<Map<String, Object>> maps = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(getContainerBindInfoSql, paramsMaps));
        BigDecimal sum = maps.stream().map(x -> new BigDecimal(String.valueOf(x.get("NUM")))).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.intValue() > 0) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("容器已有绑定物料，需先解绑并将物料移至新容器！", "default_module"));
        } else {
            // 计算配送库位
            AGVBussService agvBussService = new AGVBussService();
            String whId = agvBussService.getStorageIdByContainerSnAndDataAuthForItem(agvContainer.getContainerSn(), dataAuth);
            // 获取库位信息
            WmsArea wmsArea = daoSupport.find(whId, WmsArea.class);
            if (wmsArea == null) {
                // 应该不会出现这个情况，容错一下好了
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("没有获取到库位信息:", "default_module") + whId);
            }
            // 获取到配送库位后返回给前端需要的字段信息
            String getVoInfoSql = "SELECT T1.ID, T1.DATA_AUTH, T1.CONTAINER_SN, T2.VOLUME, T3.ITEM_CODE, " +
                    " T3.ITEM_NAME, T3.ITEM_SPEC FROM T_AGV_CONTAINER T1 " +
                    " LEFT JOIN T_AGV_CONTAINER_PRIORITY T2 ON T1.CONTAINER_CODE_ID = T2.CONTAINER_CODE_ID " +
                    " LEFT JOIN T_CO_ITEM T3 ON T3.ID = T1.CONTAINER_CODE_ID WHERE T1.ID = ?";
            AGVInContainerVo agvInContainerVo = daoSupport.queryForBean(getVoInfoSql, new Object[]{agvContainer.getId()},
                    AGVInContainerVo.class);
            agvInContainerVo.setWhId(whId);
            agvInContainerVo.setToStorageName(wmsArea.getAreaName());
            return agvInContainerVo;
        }
    }
}
