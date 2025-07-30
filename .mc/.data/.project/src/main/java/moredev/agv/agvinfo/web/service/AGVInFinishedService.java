package moredev.agv.agvinfo.web.service;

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
import moredev.agv.agvinfo.dto.AgvForWCSManualSchedulingDto;
import moredev.agv.agvinfo.model.entity.AgvContainer;
import moredev.agv.agvinfo.model.entity.AgvStorageStatus;
import moredev.agv.agvinfo.vo.AGVInFinishedVo;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AGV完工入库配送
 */
@Service
public class AGVInFinishedService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVInFinishedService.class);

    private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * AGV完工入库配送
     * @param originSn 物料/容器/AGV库位SN
     * @param snList   物料SN列表 其中MAP KEY1:containerSn VALUE1:容器SN KEY2:volume VALUE2:配送数量 KEY3:whId VALUE3:仓库ID
     * @param dataAuth 组织机构
     * @deprecated
     * 1.判断输入值为产品SN还是AGV库位，若输入值为产品SN，带出产品SN信息（表T_WIP_TRACKING），配送时需校验产品是否绑定容器，
     *   若没有则报错提示，可扫多个SN；若输入值为容器SN，则带出容器SN下的所有产品信息；若输入值为AGV库位则将列表的SN绑定AGV库位。
     * 2.若输入值为AGV库位，校验库位是否空闲，并校验库位是否是AGV库位。
     * 3.按容器配置的优先级获取分配库位（容器料号配置的入库仓下的库位），先根据配置选择优先级库位，如最高级别（优先级）库位没有空余，
     *   分配次级（次优先）库位，如都没有，提示信息 例如：该物料没有剩余对应库位。如物料没有配置与容器及库位类型优先级，提示信息
     *   例如：该物料未配置容器与库位类型优先级配置。
     * 4.调用完工入库校验和保存SN存储，自动生成完工入库单，仓库为AGV配送基础数据配置的入库仓库，库位为绑定库位，
     *   可能会有多笔不同制令单的物料一起入库，需重写完工入库存储。
     * 5.新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
     * 6.获取绑定库位，分配库位，物料SN，单据号，发送任务到AGV。
     * 7.任务完成后，AGV回传任务完成数据，将物料SN的库位修改为分配库位，并删除表T_AGV_STORAGE_STATUS的库位信息。
     * 8.若物料原库位无物料并且是AB类库位，则自动补充物料到AB类库位。
     * 9.新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
     * @return
     */
    public Map<String, Object> inFinished(String originSn, List<String> snList, String dataAuth) {
        Map<String, Object> rsMap = new HashMap<>();
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        // 权限
//        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//        String dataAuth = userPrincipal.getDataAuth();
        // 需要配送的数组
        // TODO 添加事务信息
        try {
            /* 判断输入值为产品SN还是AGV库位，若输入值为产品SN，带出产品SN信息（表T_WIP_TRACKING），配送时需校验产品是否绑定容器，
               若没有则报错提示，可扫多个SN；若输入值为容器SN，则带出容器SN下的所有产品信息；若输入值为AGV库位则将列表的SN绑定AGV库位。 */
            // 1.1 判断是否为产品SN
            String getItemSnSql = "SELECT * FROM T_WIP_TRACKING WHERE PRO_SN = ? AND DATA_AUTH = ?";
            WipTracking wipTracking = daoSupport.queryForBean(getItemSnSql, new Object[]{originSn, dataAuth}, WipTracking.class);
            // 1.2 判断是否为容器SN
            String getContainerSnSql = "SELECT * FROM T_AGV_CONTAINER WHERE CONTAINER_SN = ? AND DATA_AUTH = ?";
            AgvContainer agvContainer = daoSupport.queryForBean(getContainerSnSql, new Object[]{originSn, dataAuth}, AgvContainer.class);
            // 1.3 判断是否为AGV库位
            String getAgvSnSql = "SELECT T1.* FROM T_WMS_AREA T1 LEFT JOIN T_AGV_ATTR T2 ON T1.ID = T2.WH_ID " +
                    " WHERE T1.AREA_SN = ? AND T1.AREA_TYPE = '3' AND T1.DATA_AUTH = ? AND T2.IS_AGV_OPERATE = '1' AND T2.IS_AGV = '1'";
            WmsArea wmsArea = daoSupport.queryForBean(getAgvSnSql, new Object[]{originSn, dataAuth}, WmsArea.class);
            // 判断是否都为NULL, 则输入的是无效的SN信息
            if (wipTracking == null && agvContainer == null && wmsArea == null) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("该SN不存在对应的物料/容器/AGV库位信息", "default_module"));
            }
            // 根据SN执行各自逻辑
            if (wipTracking != null) {
                // 若为产品SN的话
                AGVInFinishedVo agvInFinishedVo = getAGVInfoByWipTracking(wipTracking, dataAuth);
                List<AGVInFinishedVo> rsList = new ArrayList<>();
                rsList.add(agvInFinishedVo);
                rsMap.put("code", ResponseCode.SUCCESS.getCode());
                rsMap.put("msg", ServiceFacade.getMessageSource().getProText("物料SN录入成功", "default_module"));
                rsMap.put("data", agvInFinishedVo);
                return rsMap;
//                return Result.success(agvInFinishedVo);
            } else if (agvContainer != null) {
                // 若为容器SN的话
                List<AGVInFinishedVo> agvInFinishedVos = getAGVInfoByContainerSn(agvContainer.getId(), originSn, dataAuth);
                rsMap.put("code", ResponseCode.SUCCESS.getCode());
                rsMap.put("msg", ServiceFacade.getMessageSource().getProText("物料SN录入成功", "default_module"));
                rsMap.put("data", agvInFinishedVos);
                return rsMap;
//                return Result.success(agvInFinishedVos);
            }
            if (wmsArea != null) {
                // 若为库位SN
                if (snList.isEmpty()) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("没有入库的SN信息无法入库", "default_module"));
                } else {
                    List<AgvForWCSManualSchedulingDto> agvTaskList = new ArrayList<>();
                    // 若不为空，则开始执行入库
                    List<AGVInFinishedVo> rsList = new ArrayList<>();
                    for(String sn : snList) {
                        // 获取产品SN对应信息
                        wipTracking = daoSupport.queryForBean(getItemSnSql, new Object[]{sn, dataAuth}, WipTracking.class);
                        AGVInFinishedVo agvInFinishedVo = getAGVInfoByWipTracking(wipTracking, dataAuth);
                        String toAgvWhId = agvInFinishedVo.getToAgvWhId();
                        rsList.add(agvInFinishedVo);

                        // 新增配送库位信息（表T_AGV_STORAGE_STATUS），状态为占用
                        AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
                        agvStorageStatus.setItemSn(sn);
                        agvStorageStatus.setStatus("1");
                        agvStorageStatus.setStorageId(toAgvWhId);
                        daoSupport.insert(agvStorageStatus);

                        // 获取绑定库位，分配库位，物料SN，发送任务到AGV
                        AgvForWCSManualSchedulingDto agvForWCSManualSchedulingDto = new AgvForWCSManualSchedulingDto();
                        agvForWCSManualSchedulingDto.setITEM_SN(sn);
                        agvForWCSManualSchedulingDto.setFROM(wmsArea.getId());
                        agvForWCSManualSchedulingDto.setTO(toAgvWhId);
                        // TODO 单据号是ID还是docNum 非必填
                        agvForWCSManualSchedulingDto.setDOC_NUM(agvInFinishedVo.getMoNumber());
                        // TODO 容器
                        agvForWCSManualSchedulingDto.setTYPE(null);
                        // TODO 产生任务的请求ID
                        agvForWCSManualSchedulingDto.setREQUESTID(null);
                        // TODO 配送顺序
                        agvForWCSManualSchedulingDto.setPRIORITY(null);
                        agvTaskList.add(agvForWCSManualSchedulingDto);
                    }
                    // TODO 执行请求
                    // TODO 任务完成后，AGV回传任务完成数据，将物料SN的库位修改为分配库位，并删除表T_AGV_STORAGE_STATUS的库位信息。
                    // TODO 若物料原库位空闲并且是AB类库位，则自动补充物料到AB类库位。
                    // TODO 新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
                    rsMap.put("code", ResponseCode.SUCCESS.getCode());
                    rsMap.put("msg", ServiceFacade.getMessageSource().getProText("配送完成", "default_module"));
                    rsMap.put("successStatus", true);
                    rsMap.put("data", rsList);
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
     * @param containerSn
     * @param dataAuth
     * @return
     */
    public List<AGVInFinishedVo> getAGVInfoByContainerSn(String containerId, String containerSn, String dataAuth) {
        // 列表
        List<AGVInFinishedVo> agvInFinishedVos = new ArrayList<>();
        // 根据容器SN获取所有产品信息
        String getProInfoSql = "SELECT * FROM T_WIP_TRACKING WHERE AGV_CONTAINER_ID = ?";
        List<WipTracking> wipTrackingList = daoSupport.queryForBeanList(getProInfoSql, new Object[]{containerId}, WipTracking.class);
        if (wipTrackingList.isEmpty()) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("该容器SN未绑定产品", "default_module"));
        }
        AGVBussService agvBussService = new AGVBussService();
        for (WipTracking wipTracking : wipTrackingList) {
            // 获取容器SN下所有的产品信息
            String whId = agvBussService.getStorageIdByContainerSnAndDataAuthForItem(containerSn, dataAuth, wipTracking.getProQty().intValue());
            // 获取库位信息
            WmsArea wmsArea = daoSupport.find(whId, WmsArea.class);
            if (wmsArea == null) {
                // 应该不会出现这个情况，容错一下好了
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("没有获取到库位信息:", "default_module") + whId);
            }
            // 获取到配送库位后返回VO给前端
            AGVInFinishedVo agvInFinishedVo = new AGVInFinishedVo();
            agvInFinishedVo.setProSn(wipTracking.getProSn());
            agvInFinishedVo.setModelCode(wipTracking.getModelCode());
            agvInFinishedVo.setProQty(wipTracking.getProQty());
            agvInFinishedVo.setMoNumber(wipTracking.getMoNumber());
            agvInFinishedVo.setWorkStationsn(wipTracking.getWorkStationsn());
            agvInFinishedVo.setProLot(wipTracking.getProLot());
            agvInFinishedVo.setToAgvWhId(whId);
            agvInFinishedVo.setToAgvWhName(wmsArea.getAreaName());
            agvInFinishedVos.add(agvInFinishedVo);
        }
        return agvInFinishedVos;
    }

    /**
     * 根据产品对象获取VO对象
     *
     * @param wipTracking
     * @param dataAuth
     * @return
     */
    public AGVInFinishedVo getAGVInfoByWipTracking(WipTracking wipTracking, String dataAuth) {
        String agvContainerId = wipTracking.getAgvContainerId();
//        String agvContainerId = "";
        // 校验产品SN是否绑定容器
        if (StrKit.isBlank(agvContainerId)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("该产品SN未绑定容器", "default_module"));
        }
        // 根据产品SN绑定的容器获取配送库位
        AgvContainer agvContainer = daoSupport.find(agvContainerId, AgvContainer.class);
        AGVBussService agvBussService = new AGVBussService();
        String whId = agvBussService.getStorageIdByContainerSnAndDataAuthForItem(agvContainer.getContainerSn(), dataAuth);
        // 获取库位信息
        WmsArea wmsArea = daoSupport.find(whId, WmsArea.class);
        if (wmsArea == null) {
            // 应该不会出现这个情况，容错一下好了
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("没有获取到库位信息:", "default_module") + whId);
        }
        // 获取到配送库位后返回VO给前端
        AGVInFinishedVo agvInFinishedVo = new AGVInFinishedVo();
        agvInFinishedVo.setProSn(wipTracking.getProSn());
        agvInFinishedVo.setModelCode(wipTracking.getModelCode());
        agvInFinishedVo.setProQty(wipTracking.getProQty());
        agvInFinishedVo.setMoNumber(wipTracking.getMoNumber());
        agvInFinishedVo.setWorkStationsn(wipTracking.getWorkStationsn());
        agvInFinishedVo.setProLot(wipTracking.getProLot());
        agvInFinishedVo.setToAgvWhId(whId);
        agvInFinishedVo.setToAgvWhName(wmsArea.getAreaName());
        return agvInFinishedVo;
    }
}
