package moredev.agv.agvinfo.web.service;

import cn.hutool.core.convert.Convert;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.dto.AgvForWCSManualSchedulingDto;
import moredev.agv.agvinfo.dto.AgvForWCSOutboundDto;
import moredev.agv.agvinfo.model.entity.AgvHttpLog;
import moredev.agv.agvinfo.model.entity.AgvStorageStatus;
import moredev.agv.agvinfo.vo.AGVManualSchedulingVo;
import moredev.agv.agvinfo.web.error.BussCheck;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 人工调度配送
 */
@Service
public class AGVManualSchedulingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVManualSchedulingService.class);

    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 人工调度配送
     * 1.输入起始点，校验是否为AGV库位。
     * 2.输入终点，校验库位是否空闲，并校验库位是否是AGV库位。
     * 3.输入物料SN，带出物料SN信息，配送时需校验物料是否绑定容器，若没有则报错提示，可扫多个SN；若输入值为容器SN，则带出容器SN下的所有物料信息。
     * 4.修改物料库位为输入的起始点，起始点为绑定库位，终点为配送库位。
     * 5.新增配送库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
     * 6.获取绑定库位，分配库位，物料SN，发送任务到AGV。
     * 7.任务完成后，AGV回传任务完成数据，将物料SN的库位修改为配送库位，并删除表T_AGV_STORAGE_STATUS的库位信息。
     * 7.若物料原库位空闲并且是AB类库位，则自动补充物料到AB类库位。
     * 8.新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
     * @param from  起始点库位SN
     * @param to    终点库位SN
     * @param sn    物料或者容器SN
     * @return
     */
    public Map<String, Object> manualScheduling(String from, String to, String sn, String dataAuth){
        Map<String, Object> rsMap = new HashMap<>();
        // TODO 事务
        List<AGVManualSchedulingVo> agvManualSchedulingVos = new ArrayList<>();
        // 1. 校验起始点是否为AGV库位
        if (!BussCheck.isAgvPointByStorageIdOrSn(from)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("起始点不存在或不为AGV操作点库位", "default_module"));
        }

        // 2. 校验终点是否为AGV库位
        if (!BussCheck.isAgvPointByStorageIdOrSn(to)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("终点不存在或不为AGV操作点库位", "default_module"));
        }


        // 3. 校验起始点库位是否为占用状态
        if (BussCheck.isOccupyByStorageIdOrSn(from)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("起始点库位已被占用", "default_module"));
        }

        // 4. 校验终点库位是否为占用状态
        if (BussCheck.isOccupyByStorageIdOrSn(to)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("终点库位已被占用", "default_module"));
        }

        // 5. 终点校验是否为空闲状态 TODO 不知道是否需要校验此步骤
//        if (BussCheck.isQtyEmptyByWhId(to)) {
//            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//                    ServiceFacade.getMessageSource().getProText("终点库位的库存存在物料", "default_module"));
//        }

        // 6. 校验物料SN信息
        String getSnInfoSql = "SELECT T1.ID, T1.ITEM_SN, T1.ITEM_QTY, T1.ITEM_LOT, T1.AGV_CONTAINER_ID, T1.DATA_AUTH, T2.ITEM_CODE, T3.DOC_NO, T4.TYPE_NAME, " +
                " T5.AREA_NAME AS WH_NAME, T6.AREA_NAME AS DISTRICT_NAME, T7.AREA_NAME AS STORAGE_NAME, T10.CONNECT_DOC " +
                " FROM T_WMS_STOCK_INFO T1 " +
                " LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID " +
                " LEFT JOIN T_WMS_RECEIVE_DOC T3 ON T1.IN_DOC = T3.DOC_NO AND T1.DATA_AUTH = T3.DATA_AUTH " +
                " LEFT JOIN T_WMS_DOC_TYPE T4 ON T4.TYPE_SN = T3.DOC_TYPE AND T1.DATA_AUTH = T4.DATA_AUTH " +
                " LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID " +
                " LEFT JOIN T_WMS_AREA T6 ON T6.ID = T1.DISTRICT_ID " +
                " LEFT JOIN T_WMS_AREA T7 ON T7.ID = T1.STORAGE_ID " +
                " LEFT JOIN T_AGV_CONTAINER T8 ON T8.ID = T1.AGV_CONTAINER_ID " +
                " LEFT JOIN T_WMS_RECEIVE_DETAIL T9 ON T9.ITEM_SN = T1.ITEM_SN AND T9.DOC_NO = T3.DOC_NO AND T9.DATA_AUTH = T3.DATA_AUTH " +
                " LEFT JOIN T_WMS_RECEIVE_ITEM T10 ON T10.ID = T9.ITEM_ID ";
        String getItemSnInfoWhereSql = " WHERE T1.ITEM_SN = ? AND T1.DATA_AUTH = ? AND T1.STATUS = '2'";
        agvManualSchedulingVos = daoSupport.queryForBeanList(getSnInfoSql + getItemSnInfoWhereSql,
                new Object[]{sn, dataAuth}, AGVManualSchedulingVo.class);
        if (agvManualSchedulingVos != null && !agvManualSchedulingVos.isEmpty()) {
            // 若存在物料SN信息，校验物料是否绑定容器
            if (StrKit.isBlank(agvManualSchedulingVos.get(0).getAgvContainerId())) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("该物料SN未绑定容器", "default_module"));
            }
        } else {
            // 若不存在物料SN信息，则可能为容器SN信息，走容器
            if (!BussCheck.isContainerBySn(sn, dataAuth)) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("该SN不存在", "default_module"));
            } else {
                // 若为容器SN，则需要找到容器SN下的所有物料信息
                String getContainerSnInfoWhereSql = " WHERE T1.AGV_CONTAINER_ID = " +
                        "(SELECT T2.ID FROM T_AGV_CONTAINER T2 WHERE T2.CONTAINER_SN = ? AND T2.DATA_AUTH = ?) AND T1.STATUS = '2'";
                agvManualSchedulingVos = daoSupport.queryForBeanList(getSnInfoSql + getContainerSnInfoWhereSql,
                        new Object[]{sn, dataAuth}, AGVManualSchedulingVo.class);
                if (agvManualSchedulingVos == null || agvManualSchedulingVos.isEmpty()) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("该容器SN下未找到物料信息", "default_module"));
                }
            }
        }
        // 获取库位ID
        String getWhInfoStr = "SELECT * FROM T_WMS_AREA WHERE DATA_AUTH = ? AND AREA_SN = ?";
        WmsArea wmsAreaFrom = daoSupport.queryForBean(getWhInfoStr, new Object[]{dataAuth, from}, WmsArea.class);
        WmsArea wmsAreaTo = daoSupport.queryForBean(getWhInfoStr, new Object[]{dataAuth, to}, WmsArea.class);
        from = wmsAreaFrom.getId();
        to = wmsAreaTo.getId();

        // 7. 修改物料库位为输入的起始点，起始点为绑定库位，终点为配送库位
        for (AGVManualSchedulingVo agvManualSchedulingVo : agvManualSchedulingVos) {
            agvManualSchedulingVo.setToWhName(wmsAreaTo.getAreaName());
            WmsStockInfo wmsStockInfo = daoSupport.find(agvManualSchedulingVo.getId(), WmsStockInfo.class);
            // TODO 是否只需要修改为物料库存信息表的库位ID字段
            wmsStockInfo.setStorageId(from);
            daoSupport.update(wmsStockInfo);

            // 新增配送库位信息（表T_AGV_STORAGE_STATUS），状态为占用
            AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
            agvStorageStatus.setItemSn(wmsStockInfo.getItemSn());
            agvStorageStatus.setStatus("1");
            agvStorageStatus.setStorageId(to);
            daoSupport.insert(agvStorageStatus);

            // 获取绑定库位，分配库位，物料SN，发送任务到AGV
            AgvForWCSManualSchedulingDto agvForWCSManualSchedulingDto = new AgvForWCSManualSchedulingDto();
            agvForWCSManualSchedulingDto.setITEM_SN(sn);
            agvForWCSManualSchedulingDto.setFROM(from);
            agvForWCSManualSchedulingDto.setTO(to);
            // TODO 单据号是ID还是docNum 非必填
            agvForWCSManualSchedulingDto.setDOC_NUM(agvManualSchedulingVo.getDocNo());
            // TODO 容器
            agvForWCSManualSchedulingDto.setTYPE(null);
            // TODO 产生任务的请求ID
            agvForWCSManualSchedulingDto.setREQUESTID(null);
            // TODO 配送顺序
            agvForWCSManualSchedulingDto.setPRIORITY(null);
            // TODO 执行请求
            // TODO 任务完成后，AGV回传任务完成数据，将物料SN的库位修改为配送库位，并删除表T_AGV_STORAGE_STATUS的库位信息。
            // TODO 若物料原库位空闲并且是AB类库位，则自动补充物料到AB类库位。
            // TODO 新增AGV配送库位日志信息（T_AGV_ALLOCATION_LOG）
        }
        rsMap.put("code", ResponseCode.SUCCESS.getCode());
        rsMap.put("msg", ServiceFacade.getMessageSource().getProText("配送完成", "default_module"));
        rsMap.put("successStatus", true);
        rsMap.put("data", agvManualSchedulingVos);
        return rsMap;
    }
}
