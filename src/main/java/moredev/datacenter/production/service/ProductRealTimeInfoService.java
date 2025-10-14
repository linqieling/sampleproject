package moredev.datacenter.production.service;

import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.datacenter.production.dao.BussRealTimeInfoDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.more.fw.sdk.ServiceFacade;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author nyj
 * @Date 2023-04-03
 */
@Service
public class ProductRealTimeInfoService {
	
    private static final Logger log = LoggerFactory.getLogger(ProductRealTimeInfoService.class);

    @Autowired
    BussRealTimeInfoDao bussRealTimeInfoDao;

    /**
     * 根据制令单获取工序
     *
     * @param moNumber
     * @param queryFlag
     * @param querySn
     * @return
     */
    public Object queryGroupQty(String moNumber, String queryFlag, String querySn, String dataAuth,String areaName) {
        // ZTF_TODO:2023/9/7
        MessageSource messageSource = ServiceFacade.getMessageSource();
        List<Map> resList = new ArrayList<Map>();
        List<Map<String, Object>> groupList = new ArrayList<Map<String, Object>>();
        try {
            if ("Y".equals(queryFlag)) {
                groupList = bussRealTimeInfoDao.getTrackingSnMsg(querySn, "", dataAuth);
            } else {
                groupList = bussRealTimeInfoDao.getGroupMsg2(moNumber, dataAuth);
            }
            if (groupList == null || groupList.size() <= 0) {
                return Result.success(messageSource.getProText("获取成功", "default_module"), groupList);
            }

            for (Map<String, Object> groupMap : groupList) {
                Map<String, Object> resMap = new HashMap<String, Object>();
                resMap.put("MO_NUMBER", moNumber);// 制令单号
                resMap.put("GROUP_CODE", groupMap.get("GROUP_CODE")); // 工序
                resMap.put("GROUP_NAME", groupMap.get("GROUP_NAME")); // 工序名称
                resMap.put("GROUP_SEQ", groupMap.get("GROUP_SEQ")); // 工序顺序
                // 判断是否为返工制令单的投入工序
                int rwCount = bussRealTimeInfoDao.getReworkFlagMsg(moNumber, StrKit.toString(groupMap.get("GROUP_CODE")), dataAuth);
                if (rwCount != 0) {
                    resMap.put("RW_FLAG", "Y");
                } else {
                    resMap.put("RW_FLAG", "N");
                }
                // 根据制令单\工序id获取工序在制的数量
                List<Map<String, Object>> WipData = bussRealTimeInfoDao.getGroupWipQtyMsg(moNumber,
                        StrKit.toString(groupMap.get("GROUP_CODE")),
                        StrKit.toInt(StrKit.toString(groupMap.get("GROUP_SEQ")), 0),
                        dataAuth);
                if (WipData != null && WipData.size() > 0) {
                    resMap.put("WIP_NUM", WipData.get(0).get("WIP_NUM")); // WIP数量
                } else {
                    resMap.put("WIP_NUM", 0); // WIP数量
                }
                List<Map<String, Object>> sticData = bussRealTimeInfoDao.getGroupQtyMsg(moNumber, StrKit.toString(groupMap.get("GROUP_ID")), dataAuth);
                if (sticData != null && sticData.size() > 0) {
                    resMap.put("PASSNUM", sticData.get(0).get("PASSNUM"));// 过站数量
                    resMap.put("T_OK_PCS", sticData.get(0).get("T_OK_PCS"));// 二次过站数量
                    resMap.put("NG_PCS", sticData.get(0).get("NG_PCS"));// 一次不良数量
                    resMap.put("T_NG_PCS", sticData.get(0).get("T_NG_PCS"));// 二次不良数量
                    resMap.put("SCRAP_QTY", sticData.get(0).get("SCRAP_QTY"));// 报废数量
                } else {
                    resMap.put("PASSNUM", 0);// 过站数量
                    resMap.put("T_OK_PCS", 0);// 二次过站数量
                    resMap.put("NG_PCS", 0);// 一次不良数量
                    resMap.put("T_NG_PCS", 0);// 二次不良数量
                    resMap.put("SCRAP_QTY", 0);// 报废数量
                }
                resMap.put("GROUP_TYPE", groupMap.get("GROUP_TYPE"));
                resMap.put("DATA_AUTH", groupMap.get("DATA_AUTH"));

                // 添加区域ID,250916 ldg
                String areaId = getAreaIdBygroup(StrKit.toString(groupMap.get("GROUP_CODE")),areaName);
                resMap.put("AREA_ID", areaId);
                resList.add(resMap);
            }
            return Result.success(messageSource.getProText("获取成功", "default_module"), resList);
        } catch (Exception ex) {
            log.error("【ProductRealTimeInfoService】查询失败，失败原因：" + ex.getMessage(), ex);
            return Result.fail(messageSource.getProText("获取失败", "default_module") + ":" + ex.getMessage());
        }
    }

    /**
     * 生产实时信息 根据制令单、工序、工序顺序或者产品信息
     * @param moNumber
     * @param groupCode
     * @param groupSeq
     * @param querySn
     * @return
     */
//	public Object queryTracking(String moNumber, String groupCode, String groupSeq, String querySn, int offset, int ) {
//		int offset = (int) map.get("offset");
//		int limit = (int) map.get("limit");
//		Pager pager = Pager.byPage(offset, limit);
//		PagingResult<Map<String, Object>> trackingMsg = bussRealTimeInfoDao.getTrackingMsg(moNumber, groupCode, groupSeq, querySn);
//	}

    /**
     * 根据线体名称和工序代码获取区域ID
     * @param areaName
     * @return
     */
    private String getAreaIdBygroup(String groupCode,String areaName){
        String sql = "SELECT ca1.id \n" +
                "FROM t_co_area ca1\n" +
                "LEFT JOIN t_co_area ca2 ON ca2.area_sn = ca1.parent_sn\n" +
                "WHERE ca1.group_code = ?\n" +
                "AND ca2.area_name = ?";
        List<Map<String,Object>> resList = ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[] {groupCode,areaName});
        if(resList != null && !resList.isEmpty()){
            return resList.get(0).get("id").toString();
        }
        return null;
    }
}
