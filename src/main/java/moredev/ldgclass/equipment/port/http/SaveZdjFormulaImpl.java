package moredev.ldgclass.equipment.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;

import moredev.ldgclass.equipment.model.entity.ScZdjpfEm;
import moredev.ldgclass.equipment.model.entity.ScZdjWorkcs;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Result;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import sync.SyncBase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.*;

/**
 *
 * @author 林茄玲2
 * 2025-08-31
 */
public class SaveZdjFormulaImpl  implements IHttpService<Object> {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override

    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        String dataList = context.parseRequestBodyAsJson();
        JSONObject jsonObject = JSONObject.parseObject(dataList);

        String deviceNo = jsonObject.getString("device_no");
        String methodNo = jsonObject.getString("method_no");

        if (deviceNo == null || deviceNo.isEmpty()) {
            resultMap.put("code","2");
            resultMap.put("msg","设备号不能为空");
            return Result.success(resultMap);
        }
        // 查询设备ID
        deviceNo = "博之旺-"+deviceNo;
        String deviceId = getDeviceId(deviceNo);
        if (deviceId == null || deviceId.isEmpty()) {
            resultMap.put("code","2");
            resultMap.put("msg","设备号不存在");
            return Result.success(resultMap);
        }

        if (methodNo == null || methodNo.isEmpty()) {
            resultMap.put("code","2");
            resultMap.put("msg","配方号不能为空");
            return Result.success(resultMap);
        }
        String methodName = "配方"+methodNo;

        // 数据库事务
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        try {
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction();

            // 更新其他配方状态
            updateMethodStatus(deviceId, methodNo);

            ScZdjpfEm scZdjpfEm = new ScZdjpfEm();
            String methodId = SyncBase.GetUUid();
            scZdjpfEm.setId(methodId);
            scZdjpfEm.setDeptId("5f374e50f4b14de2b43227335901bbf2");
            scZdjpfEm.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
            scZdjpfEm.setCreateTime(new Date());
            scZdjpfEm.setDataAuth("FA174AFF136D496A87B65443D22357E3");
            scZdjpfEm.setDataVersion(new Long("0"));

            scZdjpfEm.setDevice(deviceId);
            scZdjpfEm.setMethodNo(new BigDecimal(methodNo));
            scZdjpfEm.setMethodName(methodName);
            scZdjpfEm.setStatus("0");
            scZdjpfEm.setContent(jsonObject.getString("data"));

            ServiceFacade.getDaoSupport().insert(scZdjpfEm);

            JSONArray methodDataArray = JSONArray.parseArray(jsonObject.getString("data"));
            insertMethodDataList(methodDataArray, methodId);

        } catch (Exception e) {
            resultMap.put("code","2");
            resultMap.put("msg","数据库事务异常");
            logger.error("[保存配方信息接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
            transactionManager.rollback(transactionStatus);
            return Result.success(resultMap);
        }
        transactionManager.commit(transactionStatus);

        resultMap.put("code", "1");
        resultMap.put("msg", "保存成功！");
        return Result.success(resultMap);
    }

    // 查询设备ID
    private String getDeviceId(String deviceNo) {
        String sql = "SELECT id FROM t_co_device WHERE device_name = ? LIMIT 1";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceNo});
        if (list == null || list.isEmpty()) {
            return "";
        }
        return list.get(0).get("id").toString();
    }
    // 插入方法数据
    private void insertMethodDataList(JSONArray methodDataArray, String methodId) throws Exception {
        List<ScZdjWorkcs> methodDataList = new ArrayList<ScZdjWorkcs>();
        ScZdjWorkcs scZdjWorkcs;
        String stationNo;
        String stationName;
        JSONObject methodContent;

        for (Object methodDataObject : methodDataArray) {
            methodContent = (JSONObject) JSONObject.parse(methodDataObject.toString());
            stationNo = methodContent.getString("station_no");
            stationName = getStationName(stationNo);
            scZdjWorkcs = new ScZdjWorkcs();

            scZdjWorkcs.setId(SyncBase.GetUUid());
            scZdjWorkcs.setDeptId("5f374e50f4b14de2b43227335901bbf2");
            scZdjWorkcs.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
            scZdjWorkcs.setCreateTime(new Date());
            scZdjWorkcs.setDataAuth("FA174AFF136D496A87B65443D22357E3");
            scZdjWorkcs.setDataVersion(new Long("0"));

            scZdjWorkcs.setZdjMethod(methodId);
            scZdjWorkcs.setWorkstationNo(new BigDecimal(stationNo));
            scZdjWorkcs.setWorkstationName(stationName);
            scZdjWorkcs.setCsName(methodContent.getString("name"));
            scZdjWorkcs.setCsCode(methodContent.getString("address"));
            scZdjWorkcs.setCsValue(methodContent.getString("value"));
            scZdjWorkcs.setIsKeycs("1");

            methodDataList.add(scZdjWorkcs);
        }
        ServiceFacade.getDaoSupport().insertBatch(methodDataList);
    }

    // 更新其他配方状态
    private void updateMethodStatus(String deviceId, String methodNo) throws Exception {
        String sql = "UPDATE t_sc_zdjpf_em SET status = '2', edit_time = ? WHERE device = ? AND method_no = ? AND status <> '2'";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{new Date(), deviceId, new BigDecimal(methodNo)});
    }

    // 查询工位名称
    private String getStationName(String stationNo) {
        String sql = "SELECT work_name FROM t_sc_zdjwork_em " +
                "WHERE work_code = ? AND zdj_id = 'bcfefb130bb44224a05778f3b76e46ee' LIMIT 1";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{new BigDecimal(stationNo)});
        if (list == null || list.isEmpty()) {
            return "";
        }
        return list.get(0).get("work_name").toString();
    }
}