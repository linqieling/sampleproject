package moredev.ldgclass.prod.dao;

import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;

import moredev.ldgclass.equipment.SaveAutoEquipmentDataImpl;
import moredev.productionctrl.packagemanage.productworkreport.service.ProductWorkReportServiceImpl;
import moredev.qmsinfo.faimodule.web.service.FAIservice;

import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import com.more.fw.common.tools.JsonKit;


/**
 * @author 李帝光
 * 2025-09-22
 */

@Service
public class zdjApiSendDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(manTestDao.class);

    // 关闭批次
    public Map<String, Object> sendZdjCloseLot(Map<String, Object> map) {
        Map<String, Object> resMap = new HashMap<>();
        String lotNo = map.get("lotNo").toString();
        String moNo = map.get("moNo").toString();

        SaveAutoEquipmentDataImpl saveAutoEquipmentDataImpl = new SaveAutoEquipmentDataImpl();
        saveAutoEquipmentDataImpl.postZdjFinishWorkOrder(lotNo,moNo);

        resMap.put("code","1");
        resMap.put("msg","关结成功");
        return resMap;
    }

    // 发送工单
    public Map<String, Object> sendZdjLotInfo(Map<String, Object> map) {
        Map<String, Object> resMap = new HashMap<>();
        ProductWorkReportServiceImpl productWorkReportServiceImpl = new ProductWorkReportServiceImpl();
        productWorkReportServiceImpl.postAutoMachineApi(map);
        resMap.put("code","1");
        resMap.put("msg","发送工单成功");
        return resMap;
    }

    // 发送质检
     public Map<String, Object> sendZdjQcInfo(Map<String, Object> map) {
        Map<String, Object> resMap = new HashMap<>();
        String lotNo = map.get("lotNo").toString();

        String sql = "SELECT fsi.doc_id,fdi.test_result\n" +
                "FROM T_QM_FAI_SN_INFO fsi \n" +
                "LEFT JOIN T_QM_FAI_DOC_INFO fdi ON fdi.id = fsi.doc_id\n" +
                "WHERE fsi.pro_sn = ? LIMIT 1";
        Map<String, Object> sqlMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{lotNo});
        if (sqlMap == null || sqlMap.isEmpty()) {
            resMap.put("code","2");
            resMap.put("msg","未查询到质检信息");
            return resMap;
        }
        String docId = sqlMap.get("doc_id").toString();
        String testResult = sqlMap.get("test_result").toString();
        FAIservice fAIservice = new FAIservice();
        fAIservice.automata(docId,testResult);

        resMap.put("code","1");
        resMap.put("msg","发送质检成功");
        return resMap;
    }

    // 发送质检结果
    public Map<String, Object> sendZdjQcOk(Map<String, Object> map) {
        Map<String, Object> resMap = new HashMap<>();
        String lotNo = map.get("lotNo").toString();
        String moNo = map.get("moNo").toString();

        // 查询工单信息是否绑定设备
        String sql = "SELECT dv.device_sn\n" +
                "FROM t_pm_mo_base mb\n" +
                "LEFT JOIN t_pm_project_base pb ON pb.id = mb.project_id\n" +
                "LEFT JOIN t_co_device dv ON dv.id = pb.prod_device\n" +
                "WHERE mb.mo_number = ? ";
        Map<String, Object> projectDeviceInfo = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{moNo});
        if (projectDeviceInfo == null || projectDeviceInfo.isEmpty()) {
            resMap.put("code", "2");
            resMap.put("msg", "未查询到工单绑定设备");
            return resMap;
        }
        if (projectDeviceInfo.get("device_sn") == null) {
            resMap.put("code", "2");
            resMap.put("msg", "未查询到工单绑定设备");
            return resMap;
        }
        String deviceIp = projectDeviceInfo.get("device_sn").toString();

        CloseableHttpClient httpClient = HttpClientBuilder.create().build();
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("Status", 1);
        params.put("Msg", "检验完成");
        params.put("MoNumber", moNo);
        params.put("LotNo", lotNo);
        params.put("Type", 1);
        String url = "http://" + deviceIp + ":3333/Common/ReceiverCheck";
        HttpPost httpPost = new HttpPost(url);
        CloseableHttpResponse response = null;

        try {
            httpPost.addHeader("Content-Type", "application/json; charset=utf-8");
            httpPost.addHeader("Accept", "application/json");
            // 参数转 JSON 格式
            String json = JsonKit.toJson(params);
            // 设置超时配置
            RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(5000).setSocketTimeout(5000).build();
            httpPost.setConfig(requestConfig);
            StringEntity stringEntity = new StringEntity(json, "UTF-8");
            stringEntity.setContentEncoding("UTF-8");
            httpPost.setEntity(stringEntity);
            response = httpClient.execute(httpPost);

            //响应结果
            HttpEntity entity = response.getEntity();
            String resp = EntityUtils.toString(entity, "UTF-8");
        } catch (Exception e) {
            // 关键：捕获HTTP请求所有异常，仅记录日志，不抛出
            LOGGER.info("[博之旺质保请求]第三方URL请求失败" + e.getMessage(), e);
        } finally {
            // 安全关闭资源，避免泄漏
            if (response != null) {
                try {
                    response.close();
                } catch (Exception e) {
                    LOGGER.info("关闭响应失败", e);
                }
            }
            if (httpClient != null) {
                try {
                    httpClient.close();
                } catch (Exception e) {
                    LOGGER.info("关闭HttpClient失败", e);
                }
            }
        }
        resMap.put("code", "1");
        resMap.put("msg", "发送质检结果成功");
        return resMap;
    }
}
