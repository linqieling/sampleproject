package moredev.agv.agvinfo.web.service;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.agv.agvinfo.vo.AGVContainerBaseVo;
import moredev.common.cls.commonmode.PagingUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 基础业务Service
 */
@Component
public class AGVBussService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AGVBussService.class);

    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 通过容器SN和组织机构，获取物料的优先级库位或者次优先级库位信息
     *
     * @param containerSn 容器SN
     * @param dataAuth  组织机构
     * @return whId 对应仓库ID
     */
    public String getStorageIdByContainerSnAndDataAuthForItem(String containerSn, String dataAuth) {
        AGVContainerBaseVo storageIdForItem = getStorageIdForItem(containerSn, dataAuth, null, null, 0, true);
        return String.valueOf(storageIdForItem.getWhId());
    }

    /**
     * 通过容器SN和组织机构，获取物料的优先级库位或者次优先级库位信息Object
     *
     * @param containerSn 容器SN
     * @param dataAuth  组织机构
     * @return whId 对应仓库ID
     */
    public AGVContainerBaseVo getStorageObjectByContainerSnAndDataAuthForItem(String containerSn, String dataAuth) {
        AGVContainerBaseVo storageIdForItem = getStorageIdForItem(containerSn, dataAuth, null, null, 0, true);
        return storageIdForItem;
    }

    /**
     * 通过容器SN和组织机构和配送数量，获取物料的优先级库位或者次优先级库位信息
     *
     * @param containerSn 容器SN
     * @param dataAuth  组织机构
     * @param deliveryNum  配送数量
     * @return whId 对应仓库ID
     */
    public String getStorageIdByContainerSnAndDataAuthForItem(String containerSn, String dataAuth, int deliveryNum) {
        AGVContainerBaseVo storageIdForItem = getStorageIdForItem(containerSn, dataAuth, null, null, deliveryNum, true);
        return String.valueOf(storageIdForItem.getWhId());
    }

    /**
     * 通过容器SN和组织机构和工作中心，获取物料的优先级库位或者次优先级库位信息
     *
     * @param containerSn 容器SN
     * @param dataAuth  组织机构
     * @param workStationId  工作中心ID
     * @return whId 对应仓库ID
     */
    public AGVContainerBaseVo getStorageIdByWorkStationIdForItem(String containerSn, String dataAuth, String workStationId) {
        return getStorageIdForItem(containerSn, dataAuth, workStationId, null, 0, false);
    }

    /**
     * 通过容器SN和组织机构和仓库/库位/库区ID，获取物料的优先级库位或者次优先级库位信息
     *
     * @param containerSn 容器SN
     * @param dataAuth  组织机构
     * @param whId  仓库/库位/库区ID
     * @return whId 对应仓库ID
     */
    public AGVContainerBaseVo getStorageIdByWhIdForItem(String containerSn, String dataAuth, String whId) {
        return getStorageIdForItem(containerSn, dataAuth, null, whId, 0, false);
    }

    /**
     * 通过容器SN和组织机构和需要配送的数量，获取物料的优先级库位或者次优先级库位信息
     *
     * @param containerSn 容器SN
     * @param dataAuth  组织机构ID
     * @param workStationId 工作中心ID
     * @param deliveryNum 配送数量
     * @param flag true--抛出异常 false--返回NULL
     * @return whId 对应仓库ID
     */
    public AGVContainerBaseVo getStorageIdForItem(String containerSn, String dataAuth, String workStationId, String whId, int deliveryNum, boolean flag) {
        Map<String, String> paramsMap = new HashMap<>();
        paramsMap.put("containerSn", containerSn);
        paramsMap.put("dataAuth", dataAuth);
        // 判断该容器Sn是否配置容器与库位类型优先级
        String getContainerPrioritySql = "SELECT COUNT(1) AS TOTAL FROM T_AGV_CONTAINER T1 " +
                " LEFT JOIN T_AGV_CONTAINER_PRIORITY T2 ON T1.CONTAINER_CODE_ID = T2.CONTAINER_CODE_ID " +
                " WHERE T1.CONTAINER_SN = :containerSn AND T1.DATA_AUTH = :dataAuth AND T2.FIRST_STORAGE_TYPE IS NOT NULL";
        Map<String, Object> objectMap = MapKeyToUpperCase.upperCaseMap(daoSupport.queryForMap(getContainerPrioritySql, paramsMap));
        if (((BigDecimal)objectMap.get("TOTAL")).intValue() == 0) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("该容器未配置容器与库位类型优先级:", "default_module") + containerSn);
        }
        // 根据容器Sn和组织机构获取优先级仓库列表信息
        String getStorageIdByContainerSnAndDataAuthSql = " SELECT * FROM ( " +
                " SELECT '2' AS STORAGE_TYPE, T4.ID AS WH_ID, T4.AREA_NAME AS STORAGE_NAME, COALESCE(T4.STORAGE_CAPACITY, 0) AS STORAGE_CAPACITY, " +
                " COUNT(T6.ITEM_QTY) AS USAGE_NUM " +
                " FROM T_AGV_CONTAINER T1  " +
                " LEFT JOIN T_AGV_CONTAINER_PRIORITY T2 ON T1.CONTAINER_CODE_ID = T2.CONTAINER_CODE_ID  " +
                " LEFT JOIN T_AGV_ATTR T3 ON T3.AREA_TYPE = T2.FIRST_STORAGE_TYPE AND T3.DATA_AUTH = T2.DATA_AUTH  " +
                " LEFT JOIN T_WMS_AREA T4 ON T3.WH_ID = T4.ID " +
                " LEFT JOIN T_AGV_STORAGE_STATUS T5 ON T3.WH_ID = T5.STORAGE_ID " +
                " LEFT JOIN T_WMS_STOCK_INFO T6 ON T4.ID = T6.STORAGE_ID " +
                " WHERE T3.IS_AGV_OPERATE = '1' AND T3.IS_AGV = '1' AND (T5.STATUS != '1' OR T5.STATUS IS NULL)  " +
                " AND T4.AREA_TYPE = '3' AND T1.CONTAINER_SN = :containerSn AND T1.DATA_AUTH = :dataAuth " +
                " GROUP BY T4.ID, T4.AREA_NAME, T4.STORAGE_CAPACITY " +
                " UNION " +
                " SELECT '1' AS STORAGE_TYPE, T4.ID AS WH_ID, T4.AREA_NAME AS STORAGE_NAME, COALESCE(T4.STORAGE_CAPACITY, 0) AS STORAGE_CAPACITY, " +
                " COUNT(T6.ITEM_QTY) AS USAGE_NUM " +
                " FROM T_AGV_CONTAINER T1  " +
                " LEFT JOIN T_AGV_CONTAINER_PRIORITY T2 ON T1.CONTAINER_CODE_ID = T2.CONTAINER_CODE_ID  " +
                " LEFT JOIN T_AGV_ATTR T3 ON T3.AREA_TYPE = T2.SECOND_STORAGE_TYPE AND T3.DATA_AUTH = T2.DATA_AUTH  " +
                " LEFT JOIN T_WMS_AREA T4 ON T3.WH_ID = T4.ID " +
                " LEFT JOIN T_AGV_STORAGE_STATUS T5 ON T3.WH_ID = T5.STORAGE_ID " +
                " LEFT JOIN T_WMS_STOCK_INFO T6 ON T4.ID = T6.STORAGE_ID " +
                " WHERE T3.IS_AGV_OPERATE = '1' AND T3.IS_AGV = '1' AND (T5.STATUS != '1' OR T5.STATUS IS NULL)  " +
                " AND T4.AREA_TYPE = '3' AND T1.CONTAINER_SN = :containerSn AND T1.DATA_AUTH = :dataAuth " +
                " GROUP BY T4.ID, T4.AREA_NAME, T4.STORAGE_CAPACITY ) WHERE STORAGE_CAPACITY >= USAGE_NUM + " + deliveryNum;
        // 若输入了线体ID，则需要取该线体下的所有库位
        if (StrKit.isNotBlank(workStationId)) {
            paramsMap.put("workStationId", workStationId);
            getStorageIdByContainerSnAndDataAuthSql += " AND WH_ID IN (SELECT STORAGE_ID FROM T_AGV_LINE_STORAGE WHERE WORKSTATION_ID = :workStationId) ";
        }
        if (StrKit.isNotBlank(whId)) {
            paramsMap.put("whId", whId);
            getStorageIdByContainerSnAndDataAuthSql += " AND WH_ID IN (SELECT ID FROM T_WMS_AREA WHERE ID = :whId AND AREA_TYPE = '3' UNION " +
                    " SELECT ID FROM T_WMS_AREA WHERE SUPERIOR_ID = :whId AND AREA_TYPE = '3' UNION " +
                    " SELECT ID FROM T_WMS_AREA WHERE SUPERIOR_ID IN (SELECT ID FROM T_WMS_AREA WHERE SUPERIOR_ID = :whId) AND AREA_TYPE = '3') ";
        }
        getStorageIdByContainerSnAndDataAuthSql += " ORDER BY STORAGE_TYPE, STORAGE_CAPACITY-USAGE_NUM";
        List<AGVContainerBaseVo> agvContainerBaseVos = daoSupport.queryForBeanList(getStorageIdByContainerSnAndDataAuthSql, paramsMap, AGVContainerBaseVo.class);
        if (flag && agvContainerBaseVos.isEmpty()) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("该容器没有剩余对应库位:", "default_module") + containerSn);
        }
        if (!flag && agvContainerBaseVos.isEmpty()) {
            return null;
        }
        // TODO 可以增加如何取配送仓库
        return agvContainerBaseVos.get(0);
    }

    /**
     * 获取仓库_库区_库位_工作中心
     *
     * @param index
     * @param pageSize
     * @param queryPager
     * @return
     */
    public List<Map<String, Object>> getWhAndAreaList(String index, String pageSize, PagingUtils queryPager) {
        // 权限
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        Map<String, String> paramsMap = new HashMap<>();
        paramsMap.put("dataAuth", dataAuth);
        String sql = " SELECT T2.ID, T2.AREA_SN, T2.AREA_NAME, T2.AREA_TYPE FROM T_AGV_ATTR T1 LEFT JOIN T_WMS_AREA T2 " +
                " ON T2.ID = T1.WH_ID WHERE T1.IS_AGV_OPERATE = '1' AND T1.IS_AGV = '1' AND T1.DATA_AUTH = :dataAuth " +
                " UNION " +
                " SELECT ID, AREA_SN, AREA_NAME, AREA_TYPE FROM T_CO_AREA WHERE DATA_AUTH = :dataAuth ";
        queryPager.setSql(sql);
        queryPager.setParaMap(paramsMap);
        List<Map<String, Object>> maps = queryPager.queryInfoList();
        maps = daoSupport.convertMapKey(maps, MapKeyCaseType.UPPER);
        return maps;
    }

    /**
     * 获取容器料号
     *
     * @param index
     * @param pageSize
     * @param queryPager
     * @return
     */
    public List<Map<String, Object>> getContainerList(String index, String pageSize, PagingUtils queryPager) {
        // 权限
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        Map<String, String> paramsMap = new HashMap<>();
        paramsMap.put("dataAuth", dataAuth);
        String sql = " SELECT T1.CONTAINER_SN, T2.ID, T2.ITEM_CODE, T2.ITEM_NAME, T2.ITEM_SPEC FROM T_AGV_CONTAINER T1 " +
                " LEFT JOIN T_CO_ITEM T2 ON T1.CONTAINER_CODE_ID = T2.ID WHERE T1.DATA_AUTH = :dataAuth";
        queryPager.setSql(sql);
        queryPager.setParaMap(paramsMap);
        List<Map<String, Object>> maps = queryPager.queryInfoList();
        maps = daoSupport.convertMapKey(maps, MapKeyCaseType.UPPER);
        return maps;
    }
}
