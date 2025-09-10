package moredev.zcclass.equipment;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.http.IHttpService;
import com.more.fw.sdk.ServiceFacade;
import com.alibaba.fastjson.JSONObject;
import moredev.ldgclass.prod.model.entity.AndonInfo;
import sync.SyncBase;

/**
 * 设备停机数据保存实现类
 * @author 李帝光
 * 2025-08-19
 */
@RestController
public class SaveOutageEquipmentDataImpl implements IHttpService<Object> {
    private static final Logger logger = LoggerFactory.getLogger(SaveOutageEquipmentDataImpl.class);
    // 时间格式常量（统一复用）
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> resultMap = new HashMap<>();
        String dataList = context.parseRequestBodyAsJson();
        logger.info("[保存自动机信息接口] 进入接口，参数信息 ---------------》{}", dataList);

        try {
            // 校验请求参数非空
            if (dataList == null || dataList.trim().isEmpty()) {
                resultMap.put("code", "-1");
                resultMap.put("msg", "请求参数不能为空");
                return Result.success(resultMap);
            }

            JSONObject jsonObject = JSONObject.parseObject(dataList);
            String emType = jsonObject.getString("EmType");

            if ("1".equals(emType)) {
                resultMap = saveBzwOutageEquipmentInfo(jsonObject);
            } else {
                resultMap.put("code", "0");
                resultMap.put("msg", "EmType不匹配，无需处理");
            }
        } catch (Exception e) {
            resultMap.put("code", "-1");
            resultMap.put("msg", "接口处理异常：" + e.getMessage());
            logger.error("[保存自动机信息接口] 接口处理异常", e);
        }

        logger.info("[保存自动机信息接口] 返回信息 ------------------》{}", resultMap);
        return Result.success(resultMap);
    }

    /**
     * 保存设备停机信息，添加事务管理
     */
    @Transactional(rollbackFor = Exception.class)
    private Map<String, Object> saveBzwOutageEquipmentInfo(JSONObject jsonObject) {
        Map<String, Object> resultMap = new HashMap<>();
        try {
            // 1. 完整参数校验
            String deviceNoInput = jsonObject.getString("device_no_input");
            if (isInvalidParam(deviceNoInput)) {
                resultMap.put("code", "-1");
                resultMap.put("msg", "设备编号(device_no_input)不能为空");
                return resultMap;
            }

            String endTimeStr = jsonObject.getString("EndTime");
            String area = jsonObject.getString("Area");
            if (isInvalidParam(area)) {
                resultMap.put("code", "-1");
                resultMap.put("msg", "区域(Area)不能为空");
                return resultMap;
            }

            String deviceNo = jsonObject.getString("DeviceNo");
            if (isInvalidParam(deviceNo)) {
                resultMap.put("code", "-1");
                resultMap.put("msg", "设备编号(DeviceNo)不能为空");
                return resultMap;
            }

            // 2. 检查结束时间合法性
            String finalEndTimeStr = checkEndTime(deviceNoInput, endTimeStr);
            if (finalEndTimeStr == null) {
                resultMap.put("code", "-1");
                resultMap.put("msg", "结束时间校验失败");
                return resultMap;
            }

            // 3. 时间处理
            LocalDateTime startTime = LocalDateTime.now();
            LocalDateTime endTime;
            try {
                endTime = LocalDateTime.parse(finalEndTimeStr, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                resultMap.put("code", "-1");
                resultMap.put("msg", "结束时间格式错误，请使用yyyy-MM-dd HH:mm:ss");
                logger.error("[保存自动机信息接口] 结束时间解析失败: {}", finalEndTimeStr, e);
                return resultMap;
            }

            // 校验结束时间是否晚于开始时间（根据业务需求决定是否允许）
            if (endTime.isBefore(startTime)) {
                logger.warn("[保存自动机信息接口] 结束时间早于开始时间，设备编号: {}", deviceNoInput);
            }

            // 4. 计算时间差
            Duration duration = Duration.between(startTime, endTime);
            long minutes = duration.abs().toMinutes();
            BigDecimal totalTime = BigDecimal.valueOf(minutes);

            // 5. 构建并保存数据
            AndonInfo andonInfo = new AndonInfo();
            andonInfo.setId(SyncBase.GetUUid());
            andonInfo.setDeptId("5f374e50f4b14de2b43227335901bbf2"); // 建议配置化
            andonInfo.setCreateUser("92cb9e0ea164219de0530c05a0bec331"); // 建议从上下文获取当前用户
            andonInfo.setCreateTime(Date.from(Instant.now())); // 与startTime时间一致
            andonInfo.setEditUser(andonInfo.getCreateUser());
            andonInfo.setEditTime(Date.from(Instant.now())); 
            andonInfo.setDataAuth("FA174AFF136D496A87B65443D22357E3"); // 建议配置化
            andonInfo.setDataVersion(0L);

            andonInfo.setStartTime(java.sql.Timestamp.valueOf(startTime));
            andonInfo.setEndTime(java.sql.Timestamp.valueOf(endTime));
            andonInfo.setArea(area);
            andonInfo.setDeviceNo(deviceNo);
            andonInfo.setTotalTime(totalTime);
            andonInfo.setPeople(jsonObject.getBigDecimal("People")); // 允许为null时可加默认值
            andonInfo.setProblem(jsonObject.getString("Problem"));
            andonInfo.setSolution(jsonObject.getString("Solution"));

            ServiceFacade.getDaoSupport().insert(andonInfo);
            resultMap.put("code", "1");
            resultMap.put("msg", "保存成功！");

        } catch (Exception e) {
            resultMap.put("code", "-1");
            resultMap.put("msg", "保存出现异常，请联系MES人员！");
            logger.error("[保存自动机信息接口] 保存异常", e);
            // 事务会自动回滚（因@Transactional注解）
        }
        return resultMap;
    }

    /**
     * 检查结束时间：校验格式并判断是否存在未结束的停机记录
     * @return 合法的结束时间字符串，或null（校验失败）
     */
    public String checkEndTime(String deviceNo, String EndTime) {
        // 1. 校验时间格式
        try {
            LocalDateTime.parse(EndTime, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            logger.error("[checkEndTime] 结束时间格式错误，设备编号: {}, 时间: {}", deviceNo, EndTime, e);
            return null;
        }

        // 2. 查询是否存在未结束的停机记录（end_time为null表示未结束）
        String sql = "SELECT id FROM t_andon_info WHERE device_no = ? AND end_time IS NULL ORDER BY create_time DESC LIMIT 1";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceNo});

        // 3. 如果不存在未结束的记录，则进行处理
        if (list == null || list.isEmpty()) {
            // 可以在此添加EndTime的比较逻辑
            return EndTime; // 校验通过，返回EndTime
        } else {
            logger.warn("[checkEndTime] 设备存在未结束的停机记录，设备编号: {}", deviceNo);
            return null; // 校验失败
        }
    }

    /**
     * 工具方法：判断参数是否为空（null或空字符串）
     */
    private boolean isInvalidParam(String param) {
        return param == null || param.trim().isEmpty();
    }
}