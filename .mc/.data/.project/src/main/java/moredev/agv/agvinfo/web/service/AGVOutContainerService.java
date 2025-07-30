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
import moredev.agv.agvinfo.dto.AgvForWCSInContainerDto;
import moredev.agv.agvinfo.dto.AgvForWCSOutboundDto;
import moredev.agv.agvinfo.model.entity.AgvContainer;
import moredev.agv.agvinfo.model.entity.AgvStorageStatus;
import moredev.agv.agvinfo.vo.AGVContainerBaseVo;
import moredev.agv.agvinfo.vo.AGVContainerOutVo;
import moredev.agv.agvinfo.vo.AGVInContainerVo;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * AGV容器出库配送
 */
@Service
public class AGVOutContainerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVOutContainerService.class);

    private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    // 判断正整数正则
    private static final Pattern patternTemp = Pattern.compile("^[1-9]\\d*$");


    /**
     * AGV容器出库配送
     * @param type          仓库-1/库区-2/库位-3/工作中心-4
     * @param toOutId       仓库/库区/库位/工作中心 ID
     * @param itemCodeId    容器料号ID
     * @param num           数量-容器个数
     * @deprecated
     * 1.选择仓库/库位/工作中心带出AGV属性为Y的数据。
     * 2.选择容器料号，按拣货策略配置的顺序(管控类型为库位类型)显示容器库存列表，若配送仓下没有找到容器则找总仓容器。
     * 4.绑定库位为当前容器的存放库位。
     * 5.输入数量，输入数量为容器个数，按个数分配每个容器的库位。若库位个数不满足容器个数，则满足的先分配，不满足的做提示。
     * 6.分配库位为当前选择的仓库/库区/工作中心下的库位，若选择为工作中心，则根据线体对应库位信息获取工作中心对应的库位，
     * 按容器料号配置的优先级获取分配库位，先根据配置选择优先级库位，如最高级别（优先级）库位没有空余，分配次级（次优先）库位，
     * 如都没有，提示信息 例如：该容器没有剩余对应库位。如容器没有配置与容器及库位类型优先级，提示信息 例如：该容器未配置容器与库位类型优先级配置。
     * 7.新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
     * 8.将绑定库位，分配库位，容器SN发送任务到AGV。
     * 9.任务完成后，AGV回传任务完成数据，将容器SN的库位修改为分配库位，并删除表T_AGV_STORAGE_STATUS的库位信息。
     * 10.新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
     * @return Response
     */
    public Map<String, Object> outDelivery(String type, String toOutId, String itemCodeId, int num) {
        Map<String, Object> rsMap = new HashMap<>();
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        // 权限
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        // 需要配送的数组
        List<AgvForWCSOutboundDto> agvForWCSOutboundDtos = new ArrayList<>();
        // 前端所需展示数组
        List<AGVContainerOutVo> agvContainerOutVos = new ArrayList<>();
        // TODO 添加事务信息
        try {
            // 校验容器个数
            if (!patternTemp.matcher(StrKit.toString(num)).matches()) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("输入的容器数量有误,请输入正整数", "default_module"));
            }
            // 若type == 4 即为工作中心的话
            if ("4".equals(type)) {
                // 根据toOutId 获取工作中心ID下所有可配送的库位
                CoArea coArea = daoSupport.find(toOutId, CoArea.class);
                if (coArea == null) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("工作中心对应线体或车间获取失败", "default_module"));
                }
            }
            // 根据料号获取对应容器SN
            String getContainerInfoByItemCodeIdSql = "SELECT * FROM T_AGV_CONTAINER WHERE CONTAINER_CODE_ID = ?";
            List<AgvContainer> agvContainers = daoSupport.queryForBeanList(getContainerInfoByItemCodeIdSql, new Object[]{itemCodeId}, AgvContainer.class);
            if (agvContainers.isEmpty()) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("没有找到该料号对应的容器SN信息", "default_module"));
            }
            // 找到了的话 根据当前料号对应的SN和工作中心开始分配数量 若库位个数不满足容器个数，则满足的先分配，不满足的做提示
            AGVBussService agvBussService = new AGVBussService();
            for (AgvContainer agvContainer : agvContainers) {
                // 判断当前num是否有剩余
                if (num <= 0) {
                    break;
                }
                AGVContainerBaseVo agvContainerBaseVo = null;
                if ("4".equals(type)) {
                    // 按照工作中心区选目标库位
                    agvContainerBaseVo = agvBussService.getStorageIdByWorkStationIdForItem(agvContainer.getContainerSn(), dataAuth, toOutId);
                } else {
                    // 按照仓库/库区/库位选目标库位
                    agvContainerBaseVo = agvBussService.getStorageIdByWhIdForItem(agvContainer.getContainerSn(), dataAuth, toOutId);
                }
                if (agvContainerBaseVo == null) {
                    break;
                }
                // 计算分配了多少容器到这个点位
                int usageNum = Integer.parseInt(agvContainerBaseVo.getUsageNum());
                int storageCapacity = Integer.parseInt(agvContainerBaseVo.getStorageCapacity());
                int toNum = 0;
                if (storageCapacity == 0) {
                    // 若库位容量为0，则不能存入
                    continue;
                }
                if (storageCapacity - usageNum < num) {
                    // 当前这个库位所要配送的容器数量小于剩余需要配送的容器数量NUM，说明还需要继续配送，此时NUM应该>0
                    num = num - storageCapacity + usageNum;
                    toNum = storageCapacity - usageNum;
                } else {
                    // 当前这个库位所需配送容器数量大于或者等于要配送的容器数量NUM，说明配送完成，此时NUM即为所需配送的数量
                    num = 0;
                    toNum = num;
                }
                // 获取前端所需数据
                CoItem coItem = daoSupport.find(itemCodeId, CoItem.class);
                AGVContainerOutVo agvContainerOutVo = new AGVContainerOutVo();
                agvContainerOutVo.setItemCode(coItem.getItemCode());
                agvContainerOutVo.setItemName(coItem.getItemName());
                agvContainerOutVo.setItemSpec(coItem.getItemSpec());
                agvContainerOutVo.setSn(agvContainer.getContainerSn());
                agvContainerOutVo.setStorageName(agvContainerBaseVo.getStorageName());
                agvContainerOutVos.add(agvContainerOutVo);

                // 新增配送库位信息（表T_AGV_STORAGE_STATUS），状态为占用
                AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
                agvStorageStatus.setItemSn(agvContainer.getContainerSn());
                agvStorageStatus.setStatus("1");
                agvStorageStatus.setStorageId(agvContainerBaseVo.getWhId());
                daoSupport.insert(agvStorageStatus);

                // 获取绑定库位，分配库位，物料SN，发送任务到AGV
                AgvForWCSOutboundDto agvForWCSOutboundDto = new AgvForWCSOutboundDto();
                agvForWCSOutboundDto.setITEM_SN(agvContainer.getContainerSn());
                // TODO 选择容器料号，按拣货策略配置的顺序(管控类型为库位类型)显示容器库存列表，若配送仓下没有找到容器则找总仓容器
                agvForWCSOutboundDto.setFROM(null);
                agvForWCSOutboundDto.setTO(agvContainerBaseVo.getWhId());
                // TODO 容器料号/类型
                agvForWCSOutboundDto.setTYPE(null);
                // TODO 产生任务的请求ID
                agvForWCSOutboundDto.setREQUESTID(null);
                // TODO 配送顺序
                agvForWCSOutboundDto.setPRIORITY(null);
                agvForWCSOutboundDtos.add(agvForWCSOutboundDto);
            }
            // 若为空，说明没有可分配的库位
            if (agvContainerOutVos.isEmpty()) {
                // 若一次都没有分配，则抛异常
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("没有找到可分配库位", "default_module"));
            } else {
                HashMap<String, Object> dataMap = new HashMap<>();
                dataMap.put("containerInfo", agvContainerOutVos);
                if (num != 0) {
                    dataMap.put("tips", ServiceFacade.getMessageSource().getProText("存在部分数量没有对应的分配库位", "default_module"));
                    dataMap.put("num", num);
                }
                rsMap.put("code", ResponseCode.SUCCESS.getCode());
                rsMap.put("msg", ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));
                rsMap.put("data", dataMap);
                rsMap.put("successStatus", true);
                return rsMap;
            }
        } catch (Throwable e) {
            LOGGER.error(e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw e;
        }
    }
}
