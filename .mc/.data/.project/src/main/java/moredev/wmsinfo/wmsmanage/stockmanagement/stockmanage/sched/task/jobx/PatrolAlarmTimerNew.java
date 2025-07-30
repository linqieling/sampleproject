
package moredev.wmsinfo.wmsmanage.stockmanagement.stockmanage.sched.task.jobx;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.ipqcinspection.model.entity.QcWarningLog;
import moredev.datacenter.quality.model.entity.QcInspeLog;
import moredev.mesinfo.productionplan.productiontasks.model.entity.CoMaterialOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;

/**
 * SMT巡检对料-4.0触发器
 * <a href="https://kdocs.cn/l/cpNH1Axv8lXI">【金山文档】 SMT巡检需求流程图</a>
 * <a href="https://kdocs.cn/l/cq5ylQPYxshD">【金山文档】 SMT巡检细节信息</a>
 *
 * @author ztf
 * @date 2024/03/04
 */
public class PatrolAlarmTimerNew implements Job {

    /**
     * 数据库连接对象
     */
    private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * db类型
     */
    private final String dbType = ServiceFacade.getDaoSupport().getDbType().getName();

    /**
     * Log打印对象
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(PatrolAlarmTimerNew.class);

    /**
     * 时段巡检
     */
    public static final String TYPE_TIME_PERIOD_INSPECTION = "1";

    /**
     * 投产后巡检
     */
    public static final String TYPE_POST_PRODUCTION_INSPECTION = "2";

    /**
     * 判断抽检是否需要预警/报警, 存放制令单是否存在巡检的Map
     */
    private final ThreadLocal<Map<String, Boolean>> hasPatrolToMap = ThreadLocal.withInitial(HashMap::new);

    @Override
    public void execute(ExecutionWorkContext context) {
        LOGGER.error("-----开始执行SMT巡检对料-4.0触发器-----");
        try {
            Date date = DateKit.currentTime();
            // 1.获取在线料表 -> 全部上料 + 无跳过标志
            List<CoMaterialOnline> coMaterialOnlineDbList = getCoMaterialOnlineDbList();
            // 2.获取SMT巡检设置+方案 -> 抽检+全检
            List<Map<String, Object>> smtQcSettingDbList = getSmtQcSettingList(null);
            if (CollKit.isNotEmpty(smtQcSettingDbList) && CollKit.isNotEmpty(coMaterialOnlineDbList)) {
                LOGGER.error("获取在线料表={}", coMaterialOnlineDbList.size());
                // 3.映射巡检设置和在线上料表 -> 优先级: 制令单->产品->线体
                for (Map<String, Object> smtQcSetting : smtQcSettingDbList) {
                    String settingType = StrKit.toString(smtQcSetting.get("SETTING_TYPE"));
                    String qcType = StrKit.toString(smtQcSetting.get("QC_TYPE"));
                    String dataAuth = StrKit.toString(smtQcSetting.get("DATA_AUTH"));
                    String param = getSmtQcSettingParam(smtQcSetting, settingType);
                    List<CoMaterialOnline> mapToCoMaterialOnlineList
                            = getMapTocoMaterialOnlineList(coMaterialOnlineDbList, settingType, param, dataAuth);
                    // 从旧集合中移除已筛选的数据
                    coMaterialOnlineDbList.removeAll(mapToCoMaterialOnlineList);
                    if (TYPE_TIME_PERIOD_INSPECTION.equals(qcType)) {
                        LOGGER.error("时段巡检.size={}, ", mapToCoMaterialOnlineList.size());
//                        LOGGER.error("时段巡检.json={}, ", JsonKit.toJson(mapToCoMaterialOnlineList));
                        // 4.1.时段巡检
                        timePeriodInspection(smtQcSetting, mapToCoMaterialOnlineList, date);
                    } else if (TYPE_POST_PRODUCTION_INSPECTION.equals(qcType)) {
                        LOGGER.error("投产后巡检.size={}, ", mapToCoMaterialOnlineList.size());
//                        LOGGER.error("投产后巡检.json={}, ", JsonKit.toJson(mapToCoMaterialOnlineList));
                        // 4.2.投产后巡检
                        postProductionInspection(smtQcSetting, mapToCoMaterialOnlineList, date);
                    }
                }
                if (CollKit.isEmpty(coMaterialOnlineDbList)) {
                    return;
                }
                // 5.新增需求: 当没匹配上任何方案时, 寻找默认方案
                List<Map<String, Object>> smtQcSettingDefaultList = getSmtQcSettingList(" AND T1.IS_DEFAULT = 'Y' ");
                if (CollKit.isNotEmpty(smtQcSettingDefaultList)) {
                    Map<String, Object> smtQcSettingDefault = smtQcSettingDefaultList.get(0);
                    String settingType = StrKit.toString(smtQcSettingDefault.get("SETTING_TYPE"));
                    String qcType = StrKit.toString(smtQcSettingDefault.get("QC_TYPE"));
                    String dataAuth = StrKit.toString(smtQcSettingDefault.get("DATA_AUTH"));
                    String param = getSmtQcSettingParam(smtQcSettingDefault, settingType);
                    if (TYPE_TIME_PERIOD_INSPECTION.equals(qcType)) {
                        LOGGER.error("时段巡检.默认方案.size={}, ", coMaterialOnlineDbList.size());
//                        LOGGER.error("时段巡检.默认方案.json={}, ", JsonKit.toJson(coMaterialOnlineDbList));
                        // 4.1.时段巡检
                        timePeriodInspection(smtQcSettingDefault, coMaterialOnlineDbList, date);
                    } else if (TYPE_POST_PRODUCTION_INSPECTION.equals(qcType)) {
                        LOGGER.error("投产后巡检.默认方案.size={}, ", coMaterialOnlineDbList.size());
//                        LOGGER.error("投产后巡检.默认方案.json={}, ", JsonKit.toJson(coMaterialOnlineDbList));
                        // 4.2.投产后巡检
                        postProductionInspection(smtQcSettingDefault, coMaterialOnlineDbList, date);
                    }
                }
            } else {
                LOGGER.error("没有需要巡检的在线料表数据");
            }
        } 
//        catch (JsonProcessingException e) {
//            throw new RuntimeException(e);
//        } 
        finally {
            // 释放ThreadLocal
            hasPatrolToMap.remove();
        }
    }
 
    /**
     * 获取在线料表 -> 全部上料 + 无跳过标志
     *
     * @return {@link List }<{@link CoMaterialOnline }>
     * @author ztf
     * @date 2024/03/05
     */
    private List<CoMaterialOnline> getCoMaterialOnlineDbList() {
        String sql = "SELECT\n" +
                "\tTCMO.*,\n" +
                "\tT4.DEVICE_SN AS DEVICE_SN\n" +
                "FROM\n" +
                "\tT_CO_MATERIAL_ONLINE TCMO\n" +
                "LEFT JOIN (\n" +
                "\tSELECT\n" +
                "\t\tTCMO.MO_NUMBER,\n" +
                "\t\tCASE\n" +
                "\t\t\tWHEN COUNT(*) = COUNT(CASE WHEN TCMO.IS_LOAD = 'Y' THEN 1 END) THEN 'Y'\n" +
                "\t\t\tELSE 'N'\n" +
                "\t\tEND AS IS_ALL_LOAD\n" +
                "\tFROM\n" +
                "\t\tT_CO_MATERIAL_ONLINE TCMO\n" +
                "\tWHERE\n" +
                "\t\tTCMO.IS_SKIP = 'N'\n" +
                "\tGROUP BY\n" +
                "\t\tTCMO.MO_NUMBER) T ON\n" +
                "\tT.MO_NUMBER = TCMO.MO_NUMBER \n" +
                "LEFT JOIN T_PM_DEVICE_ONLINE T3\n" +
                "    ON\n" +
                "\tTCMO.DEVICE_SEQ = (T3.DEVICE_SEQ || '')\n" +
                "\tAND TCMO.AREA_ID = T3.AREA_ID\n" +
                "LEFT JOIN T_CO_DEVICE T4\n" +
                "    ON\n" +
                "\tT3.DEVICE_ID = T4.ID\n" +
                "WHERE\n" +
                "\tTCMO.IS_SKIP = 'N'\n" +
				"\tAND T.IS_ALL_LOAD = 'Y' ";
        return daoSupport.queryForBeanList(sql, CoMaterialOnline.class);
    }


    /**
     * 获取SMT巡检设置+方案
     *
     * @param sqlParam sql参数
     * @return {@link List }<{@link Map }<{@link String }, {@link Object }>>
     * @author ztf
     * @date 2024/03/19
     */
    private List<Map<String, Object>> getSmtQcSettingList(String sqlParam) {
        String sql = "SELECT\n" +
                "\tT1.DATA_AUTH,\n" +
                "\tT1.QC_MODE,\n" +
                "\tT1.QC_TYPE,\n" +
                "\tT1.BEFORE_TIME,\n" +
                "\tT1.AFTER_TIME,\n" +
                "\tT2.BEGIN_TIME,\n" +
                "\tT2.END_TIME,\n" +
                "\tT1.IS_DEFAULT,\n" +
                "\tT1.IS_TRANSFER,\n" +
                "\tT3.ID, \n" +
                "\tT3.SETTING_TYPE,\n" +
                "\tT3.MO_NUMBER, \n" +
                "\tT3.MODULE_CODE_ID,\n" +
                "\tT3.AREA_ID \n" +
                "FROM\n" +
                "\tT_QM_SMT_QC_SETTING T3\n" +
                "LEFT JOIN T_QM_SMT_QC_SCHEME T1\n" +
                "    ON\n" +
                "\tT3.SCHEME_ID = T1.ID\n" +
                "LEFT JOIN T_QM_SMT_QC_SCHEME_TIME T2\n" +
                "    ON\n" +
                "\tT1.ID = T2.SCHEME_ID\n" +
                "WHERE\n" +
                "\tT3.ID IS NOT NULL\n" +
                "\tAND T1.ID IS NOT NULL\n" +
                "\tAND T3.SETTING_TYPE IS NOT NULL \n" +
				"\tAND T1.QC_MODE IN ('2', '3') " 
				+
                StrKit.toString(sqlParam) +
                "ORDER BY T3.SETTING_TYPE ASC ";
        List<Map<String, Object>> mapList = daoSupport.queryForMapList(sql);
        return daoSupport.convertMapKey(mapList, MapKeyCaseType.UPPER);
    }

    /**
     * 获取映射在线料表集合 通过类型+参数
     *
     * @param coMaterialOnlineDbList 在线料表
     * @param settingType            设置类型
     * @param param                  参数
     * @param dataAuth               组织机构
     * @return {@link List }<{@link CoMaterialOnline }>
     * @author ztf
     * @date 2024/03/05
     * @Exception {@link IllegalArgumentException}
     */
    private List<CoMaterialOnline> getMapTocoMaterialOnlineList(List<CoMaterialOnline> coMaterialOnlineDbList, String settingType, String param, String dataAuth) {
        // 初始化新的在线料表集合
        List<CoMaterialOnline> mappedList = new ArrayList<>();

        switch (settingType) {
            case "1":
                for (CoMaterialOnline material : coMaterialOnlineDbList) {
                    if (param.equals(material.getMoNumber()) && dataAuth.equals(material.getDataAuth())) {
                        mappedList.add(material);
                    }
                }
                break;
            case "2":
                for (CoMaterialOnline material : coMaterialOnlineDbList) {
                    if (param.equals(material.getModelCodeId()) && dataAuth.equals(material.getDataAuth())) {
                        mappedList.add(material);
                    }
                }
                break;
            case "3":
                for (CoMaterialOnline material : coMaterialOnlineDbList) {
                    if (param.equals(material.getAreaId()) && dataAuth.equals(material.getDataAuth())) {
                        mappedList.add(material);
                    }
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid settingType provided.");
        }
        return mappedList;
    }

    /**
     * 获取巡检设置类型参数(制令单/产品/线体)
     *
     * @param smtQcSetting SMT巡检设置+方案
     * @param settingType  设置类型
     * @return {@link String }
     * @author ztf
     * @date 2024/03/04
     */
    private String getSmtQcSettingParam(Map<String, Object> smtQcSetting, String settingType) {
        switch (settingType) {
            case "1":
                return StrKit.toString(smtQcSetting.get("MO_NUMBER"));
            case "2":
                return StrKit.toString(smtQcSetting.get("MODULE_CODE_ID"));
            case "3":
                return StrKit.toString(smtQcSetting.get("AREA_ID"));
        }
        throw new ExtApiException();
    }

    /**
     * 时段巡检
     *
     * @param smtQcSetting              SMT巡检设置+方案
     * @param mapToCoMaterialOnlineList 在线料表
     * @param date                      当前时间
     * @author ztf
     * @date 2024/03/04
     */
    private void timePeriodInspection(Map<String, Object> smtQcSetting, List<CoMaterialOnline> mapToCoMaterialOnlineList, Date date) {
        String qwlType;// 报警类型（0-未在时间范围, 1-预警, 2-报警）
        // 巡检模式 (2-抽检, 3-全检)
        String qcMode = StrKit.toString(smtQcSetting.get("QC_MODE"));
        // 获取提前预警时间(min) 转秒数
        int beforeTime = StrKit.toInt(StrKit.toString(smtQcSetting.get("BEFORE_TIME")), 0) * 60;
        // 获取(>=)开始时间
        int beginTime = StrKit.toInt(StrKit.toString(smtQcSetting.get("BEGIN_TIME")), 0);
        // 获取(<)结束时间
        int endTime = StrKit.toInt(StrKit.toString(smtQcSetting.get("END_TIME")), 0);
        // 提前预警的时间
        String advanceTimeFormat = TimeAndDateConversion(beginTime - beforeTime, date);
        // 开始时间
        String beginTimeFormat = TimeAndDateConversion(beginTime, date);
        // 结束时间
        String endTimeFormat = TimeAndDateConversion(endTime, date);
        //判断是否在时间区间
//        LOGGER.error("提前预警的时间={}, 开始时间={}, 结束时间={}",
//                advanceTimeFormat, beginTimeFormat, endTimeFormat);
//        LOGGER.error("报警时间比较={}, 预警时间比较1={}, 预警时间比较2={}",
//                DateKit.compare(date, DateKit.parse(beginTimeFormat)) > 0,
//                DateKit.compare(date, DateKit.parse(beginTimeFormat)) < 0,
//                DateKit.compare(date, DateKit.parse(advanceTimeFormat)) > 0);
        // 现在大于开始时间 返回 大于0
        if (DateKit.compare(date, DateKit.parse(beginTimeFormat)) > 0
                && DateKit.compare(date, DateKit.parse(endTimeFormat)) < 0) {
            qwlType = "2";
        }
        // 现在小于开始时间 返回 小于0
        else if (DateKit.compare(date, DateKit.parse(beginTimeFormat)) < 0
                && DateKit.compare(date, DateKit.parse(advanceTimeFormat)) > 0) {
            qwlType = "1";
        } else {
            qwlType = "0";
        }
        // 判空或者不需要预警/报警提前结果
        if ("0".equals(qwlType) || CollKit.isEmpty(mapToCoMaterialOnlineList)) {
            return;
        }
//        LOGGER.error("qwlType={}", qwlType);
        // 全检类型
        if ("3".equals(qcMode)) {
            // 判断哪些需要生产预警/报警
            List<CoMaterialOnline> coMaterialOnlineListToSendAlerts = new ArrayList<>();
            List<QcWarningLog> updateAlerts = new ArrayList<>();

            for (CoMaterialOnline coMaterialOnline : mapToCoMaterialOnlineList) {
                // 判断是否全检(是否有对应的巡检对料记录)
                IWrapper<QcInspeLog> qcInspeLogIWrapper = WrapperBuilder.create(QcInspeLog.class)
                        .eq(QcInspeLog::getMoNumber, coMaterialOnline.getMoNumber())
                        .eq(QcInspeLog::getAreaId, coMaterialOnline.getAreaId())
                        .eq(QcInspeLog::getDeviceSeq, coMaterialOnline.getDeviceSeq())
                        .eq(QcInspeLog::getTableNo, coMaterialOnline.getTableNo())
                        .eq(QcInspeLog::getLoadpoint, coMaterialOnline.getLoadpoint())
                        .gte(QcInspeLog::getCreateTime, DateKit.parse(advanceTimeFormat))
                        .lt(QcInspeLog::getCreateTime, DateKit.parse(endTimeFormat));
                long count = daoSupport.count(qcInspeLogIWrapper);
                if (count <= 0) {
                    // 判断是否已经预警/报警过了
                    List<QcWarningLog> hasSendAlerts = hasSendAlerts(qwlType, advanceTimeFormat, beginTimeFormat, endTimeFormat, coMaterialOnline);
                    if (CollKit.isEmpty(hasSendAlerts)) {
                        coMaterialOnlineListToSendAlerts.add(coMaterialOnline);
                    }
                    // 更新预警/报警时间
                    else {
                        updateAlerts.addAll(hasSendAlerts);
                    }
                }
            }
            LOGGER.error("时段-全检-发送预警/报警.size{}", coMaterialOnlineListToSendAlerts.size());
            sendAlerts(coMaterialOnlineListToSendAlerts, qwlType);
            updateAlerts(updateAlerts);

        } else {
            List<CoMaterialOnline> coMaterialOnlineArrayListToSendAlerts = new ArrayList<>();
            List<QcWarningLog> updateAlerts = new ArrayList<>();


            for (CoMaterialOnline coMaterialOnline : mapToCoMaterialOnlineList) {
                // 判断抽检是否存在巡检 -> (需要预警/报警)
                // 1.先从hasPatrolToMap获取
                Boolean hasPatrol = hasPatrolToMap.get().get(coMaterialOnline.getMoNumber());
                if (null == hasPatrol) {
                    // 2.从数据库获取
                    hasPatrol = getHasPatrol(qwlType, advanceTimeFormat, beginTimeFormat, endTimeFormat, coMaterialOnline);
                    // 3.存入hasPatrolToMap
                    Map<String, Boolean> map = hasPatrolToMap.get();
                    map.put(coMaterialOnline.getMoNumber(), hasPatrol);
                    hasPatrolToMap.set(map);
                }
                if (!hasPatrol) {
                    // 判断是否已经预警/报警过了
                    List<QcWarningLog> hasSendAlerts = hasSendAlerts(qwlType, advanceTimeFormat, beginTimeFormat, endTimeFormat, coMaterialOnline);
                    if (CollKit.isEmpty(hasSendAlerts)) {
                        coMaterialOnlineArrayListToSendAlerts.add(coMaterialOnline);
                    }
                    // 更新预警/报警时间
                    else {
                        updateAlerts.addAll(hasSendAlerts);
                    }
                }
            }
            LOGGER.error("时段-抽检-发送预警/报警.size{}", coMaterialOnlineArrayListToSendAlerts.size());
            sendAlerts(coMaterialOnlineArrayListToSendAlerts, qwlType);
            updateAlerts(updateAlerts);
        }
    }

    /**
     * 投产后巡检
     *
     * @param smtQcSetting              SMT巡检设置+方案
     * @param mapToCoMaterialOnlineList 在线料表
     * @param date                      当前时间
     * @author ztf
     * @date 2024/03/07
     */
    private void postProductionInspection(Map<String, Object> smtQcSetting, List<CoMaterialOnline> mapToCoMaterialOnlineList, Date date) {
        String qwlType;// 报警类型（0-未在时间范围, 1-预警, 2-报警）
        // 巡检模式 (2-抽检, 3-全检)
        String qcMode = StrKit.toString(smtQcSetting.get("QC_MODE"));
        // 投产后时间(min) 转秒数
        int afterTime = StrKit.toInt(StrKit.toString(smtQcSetting.get("AFTER_TIME")), 0) * 60;
        // 当前时间
        LocalDateTime localDateTime = DateKit.toLocalDateTime(date);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (CoMaterialOnline coMaterialOnline : mapToCoMaterialOnlineList) {
            // 投产时间
            LocalDateTime productionTime = getProductionTime(coMaterialOnline.getMoNumber(), coMaterialOnline.getDataAuth());
            if (null == productionTime) {
                continue;
            }
            // 预警时间点
            LocalDateTime warningTime = productionTime.minusSeconds(afterTime);
            // 现在时间 > 预警时间
            if (localDateTime.isAfter(warningTime)) {
                qwlType = "2";
            }
            // 投产时间 < 现在时间 < 预警时间
            else if (localDateTime.isBefore(warningTime)
                    && localDateTime.isAfter(productionTime)) {
                qwlType = "1";
            } else {
                qwlType = "0";
            }
            // 判空或者不需要预警/报警提前结果
            if ("0".equals(qwlType) || CollKit.isEmpty(mapToCoMaterialOnlineList)) {
                return;
            }
//            LOGGER.error("qwlType={}", qwlType);
            // 全检
            if ("3".equals(qcMode)) {
                // 判断哪些需要生产预警/报警
                List<CoMaterialOnline> coMaterialOnlineListToSendAlerts = new ArrayList<>();
                List<QcWarningLog> updateAlerts = new ArrayList<>();

                // 判断是否全检(是否有对应的巡检对料记录)
                IWrapper<QcInspeLog> qcInspeLogIWrapper = WrapperBuilder.create(QcInspeLog.class)
                        .eq(QcInspeLog::getMoNumber, coMaterialOnline.getMoNumber())
                        .eq(QcInspeLog::getAreaId, coMaterialOnline.getAreaId())
                        .eq(QcInspeLog::getDeviceSeq, coMaterialOnline.getDeviceSeq())
                        .eq(QcInspeLog::getTableNo, coMaterialOnline.getTableNo())
                        .eq(QcInspeLog::getLoadpoint, coMaterialOnline.getLoadpoint())
                        .gte(QcInspeLog::getCreateTime, productionTime.format(formatter))
                        .lt(QcInspeLog::getCreateTime, warningTime.format(formatter));
                long count = daoSupport.count(qcInspeLogIWrapper);
                if (count <= 0) {
                    // 判断是否已经预警/报警过了
                    List<QcWarningLog> hasSendAlerts = hasSendAlerts(qwlType,
                            productionTime.format(formatter),
                            warningTime.format(formatter),
                            localDateTime.format(formatter),
                            coMaterialOnline);
                    if (CollKit.isEmpty(hasSendAlerts)) {
                        coMaterialOnlineListToSendAlerts.add(coMaterialOnline);
                    }
                    // 更新预警/报警时间
                    else {
                        updateAlerts.addAll(hasSendAlerts);
                    }
                }
                LOGGER.error("投产后-全检-发送预警/报警.size{}", coMaterialOnlineListToSendAlerts.size());
                sendAlerts(coMaterialOnlineListToSendAlerts, qwlType);
                updateAlerts(updateAlerts);
            } else {
                List<CoMaterialOnline> coMaterialOnlineArrayListToSendAlerts = new ArrayList<>();
                List<QcWarningLog> updateAlerts = new ArrayList<>();
                // 判断抽检是否存在巡检 -> (需要预警/报警)
                // 1.先从hasPatrolToMap获取
                Boolean hasPatrol = hasPatrolToMap.get().get(coMaterialOnline.getMoNumber());
                if (null == hasPatrol) {
                    // 2.从数据库获取
                    hasPatrol = getHasPatrol(qwlType,
                            productionTime.format(formatter),
                            warningTime.format(formatter),
                            localDateTime.format(formatter),
                            coMaterialOnline);
                    // 3.存入hasPatrolToMap
                    Map<String, Boolean> map = hasPatrolToMap.get();
                    map.put(coMaterialOnline.getMoNumber(), hasPatrol);
                    hasPatrolToMap.set(map);
                }
                if (!hasPatrol) {
                    // 判断是否已经预警/报警过了
                    List<QcWarningLog> hasSendAlerts = hasSendAlerts(qwlType,
                            productionTime.format(formatter),
                            warningTime.format(formatter),
                            localDateTime.format(formatter),
                            coMaterialOnline);
                    if (CollKit.isEmpty(hasSendAlerts)) {
                        coMaterialOnlineArrayListToSendAlerts.add(coMaterialOnline);
                    }
                    // 更新预警/报警时间
                    else {
                        updateAlerts.addAll(hasSendAlerts);
                    }
                }
                LOGGER.error("投产后-抽检-发送预警/报警.size{}", coMaterialOnlineArrayListToSendAlerts.size());
                sendAlerts(coMaterialOnlineArrayListToSendAlerts, qwlType);
                updateAlerts(updateAlerts);
            }
        }

    }

    /**
     * 获取投产时间(second)
     * 如果返回null->制令单还未投产
     *
     * @param moNumber 制令单号
     * @param dataAuth 组织机构
     * @return {@link LocalDateTime }
     * @author ztf
     * @date 2024/03/07
     */
    private LocalDateTime getProductionTime(String moNumber, String dataAuth) {
        if (StrKit.isBlank(moNumber) || StrKit.isBlank(dataAuth)) {
            return null;
        }
        IWrapper<PmMoBase> pmMoBaseIWrapper = WrapperBuilder.create(PmMoBase.class)
                .eq(PmMoBase::getMoNumber, moNumber)
                .eq(PmMoBase::getDataAuth, dataAuth);
        PmMoBase pmMoBase = daoSupport.queryForBean(pmMoBaseIWrapper);
        if (null == pmMoBase || null == pmMoBase.getActualStartTime()) {
            return null;
        }
        Date actualStartTime = pmMoBase.getActualStartTime();
        return DateKit.toLocalDateTime(actualStartTime);
    }

    /**
     * 判断抽检是否需要预警/报警
     *
     * @param qwlType          报警类型（0-未在时间范围, 1-预警, 2-报警）
     * @param firstTimeFormat  时间1
     * @param secondTimeFormat 时间2
     * @param thirdTimeFormat  时间3
     * @param coMaterialOnline 在线料表
     * @return {@link Boolean }
     * @author ztf
     * @date 2024/03/06
     */
    private Boolean getHasPatrol(String qwlType, String firstTimeFormat, String secondTimeFormat, String thirdTimeFormat, CoMaterialOnline coMaterialOnline) {
        boolean hasPatrol = false;
        String sql;
        if ("pg".equals(dbType)) {
            sql = "SELECT\n" +
                    "\tCOUNT(*) \"COUNT\"\n" +
                    "FROM\n" +
                    "\tT_QC_INSPE_LOG T\n" +
                    "WHERE\n" +
                    "\t1 = 1\n" +
                    "\tAND T.CREATE_TIME >= TO_TIMESTAMP(:firstTime, 'yyyy-MM-dd HH24:MI:SS')\n" +
                    "\tAND T.CREATE_TIME < TO_TIMESTAMP(:secondTime, 'yyyy-MM-dd HH24:MI:SS')\n" +
                    "\tAND T.MO_NUMBER = :moNumber\n" +
                    "\tAND T.DATA_AUTH = :dataAuth ";
        } else {
            sql = "SELECT\n" +
                    "\tCOUNT(*) \"COUNT\"\n" +
                    "FROM\n" +
                    "\tT_QC_INSPE_LOG T\n" +
                    "WHERE\n" +
                    "\t1 = 1\n" +
                    "\tAND T.CREATE_TIME >= TO_DATE(:firstTime, 'yyyy-MM-dd HH24:MI:SS')\n" +
                    "\tAND T.CREATE_TIME < TO_DATE(:secondTime, 'yyyy-MM-dd HH24:MI:SS')\n" +
                    "\tAND T.MO_NUMBER = :moNumber\n" +
                    "\tAND T.DATA_AUTH = :dataAuth ";
        }
        HashMap<String, String> paramMap = new HashMap<>();
        paramMap.put("moNumber", coMaterialOnline.getMoNumber());
        paramMap.put("dataAuth", coMaterialOnline.getDataAuth());
        // 预警 -> firstTimeFormat<= time < secondTimeFormat
        // 预警 -> 投产时间 <= time < 预警时间
        // 预警 -> 提前预警的时间<= time < 开始时间
        if ("1".equals(qwlType)) {
            paramMap.put("firstTime", firstTimeFormat);
            paramMap.put("secondTime", secondTimeFormat);
        } else {
            // 报警 -> secondTimeFormat<= time < thirdTimeFormat
            // 报警 -> 开始时间<= time < 结束时间
            // 报警 -> 预警时间<= time < 现在时间
            paramMap.put("firstTime", secondTimeFormat);
            paramMap.put("secondTime", thirdTimeFormat);
        }
        Map<String, Object> sqlMap = daoSupport.queryForMap(sql, paramMap);
        int count = StrKit.toInt(StrKit.toString(sqlMap.get("COUNT")), 0);
        if (count > 0) {
            hasPatrol = true;
        }
        return hasPatrol;
    }

    /**
     * 发送预警/报警
     *
     * @param coMaterialOnlineArrayList 在线料表
     * @param qwlType                   报警类型（0-未在时间范围, 1-预警, 2-报警）
     * @author ztf
     * @date 2024/03/05
     */
    private void sendAlerts(List<CoMaterialOnline> coMaterialOnlineArrayList, String qwlType) {
        if (CollKit.isEmpty(coMaterialOnlineArrayList)) {
            return;
        }
        LOGGER.error("发送预警/报警.size{}", coMaterialOnlineArrayList.size());
        try {
            LOGGER.error("发送预警/报警.json{}", JsonKit.toJson(coMaterialOnlineArrayList));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        for (CoMaterialOnline coMaterialOnline : coMaterialOnlineArrayList) {
            // 保存巡检报警信息
            QcWarningLog qcWarningLog = new QcWarningLog();
            qcWarningLog.setId(IdKit.fastSimpleUUID());
            qcWarningLog.setDataAuth(coMaterialOnline.getDataAuth());
            qcWarningLog.setDeptId(coMaterialOnline.getDeptId());
            qcWarningLog.setCreateTime(DateKit.currentTime());
            qcWarningLog.setCreateUser(coMaterialOnline.getCreateUser());
            // QC巡检
            qcWarningLog.setEvent("2");
            qcWarningLog.setStatus("Y");
            qcWarningLog.setAlarmType(qwlType);
            qcWarningLog.setAlarmTime(DateKit.currentTime());
            qcWarningLog.setMoNumber(coMaterialOnline.getMoNumber());
            qcWarningLog.setAreaId(coMaterialOnline.getAreaId());
            qcWarningLog.setModelCodeId(coMaterialOnline.getModelCodeId());
            qcWarningLog.setItemCodeId(coMaterialOnline.getItemCodeId());
            // 加工面(0:单面，1:正面，2:反面，3:阴阳面)
            qcWarningLog.setProductSide(coMaterialOnline.getProductSide());
            qcWarningLog.setContent("巡检未完成");
            // 预警内容
            qcWarningLog.setDeviceSn(coMaterialOnline.getDeviceSn());
            qcWarningLog.setDeviceSeq(new BigDecimal(coMaterialOnline.getDeviceSeq()));
            qcWarningLog.setLoadpoint(coMaterialOnline.getLoadpoint());
            qcWarningLog.setTableNo(coMaterialOnline.getTableNo());
            qcWarningLog.setChanelSn(coMaterialOnline.getChanelSn());
            daoSupport.insert(qcWarningLog);
        }
    }

    /**
     * 更新预警/报警
     *
     * @param updateAlerts 预警信息
     * @author ztf
     * @date 2024/03/05
     */
    private void updateAlerts(List<QcWarningLog> updateAlerts) {
        if (CollKit.isEmpty(updateAlerts)) {
            return;
        }
        for (QcWarningLog updateAlert : updateAlerts) {
            // 更新预警时间
            updateAlert.setAlarmTime(DateKit.currentTime());
        }
        daoSupport.updateBatch(updateAlerts);
    }

    /**
     * 判断是否已经预警/报警过了
     *
     * @param qwlType          报警类型（0-未在时间范围, 1-预警, 2-报警）
     * @param firstTimeFormat  时间1
     * @param secondTimeFormat 时间2
     * @param thirdTimeFormat  时间3
     * @param coMaterialOnline 在线料表
     * @return {@link List }<{@link QcWarningLog }>
     * @author ztf
     * @date 2024/03/07
     */
    private List<QcWarningLog> hasSendAlerts(String qwlType, String firstTimeFormat, String secondTimeFormat, String thirdTimeFormat, CoMaterialOnline coMaterialOnline) {
        String sql;

        if ("pg".equals(dbType)) {
            sql = "SELECT\n" +
                    "*\n" +
                    "FROM\n" +
                    "\tT_QC_WARNING_LOG T\n" +
                    "WHERE\n" +
                    "\tT.STATUS = 'Y'\n" +
                    "\tAND T.CREATE_TIME >= TO_TIMESTAMP(:firstTime, 'yyyy-MM-dd HH24:MI:SS')\n" +
                    "\tAND T.CREATE_TIME < TO_TIMESTAMP(:secondTime, 'yyyy-MM-dd HH24:MI:SS')\n" +
                    "\tAND T.ALARM_TYPE = :qwlType\n" +
                    "\tAND T.DATA_AUTH = :dataAuth \n" +
                    "\tAND T.MO_NUMBER = :moNumber \n" +
                    "\tAND T.AREA_ID = :areaId \n" +
                    "\tAND T.DEVICE_SEQ = :deviceSeq \n" +
                    "\tAND T.TABLE_NO = :table \n" +
                    "\tAND T.LOADPOINT = :loadPoint ";
        } else {
            sql = "SELECT\n" +
                    "*\n" +
                    "FROM\n" +
                    "\tT_QC_WARNING_LOG T\n" +
                    "WHERE\n" +
                    "\tT.STATUS = 'Y'\n" +
                    "\tAND T.CREATE_TIME >= TO_DATE(:firstTime, 'yyyy-MM-dd HH24:MI:SS')\n" +
                    "\tAND T.CREATE_TIME < TO_DATE(:secondTime, 'yyyy-MM-dd HH24:MI:SS')\n" +
                    "\tAND T.ALARM_TYPE = :qwlType\n" +
                    "\tAND T.DATA_AUTH = :dataAuth \n" +
                    "\tAND T.MO_NUMBER = :moNumber \n" +
                    "\tAND T.AREA_ID = :areaId \n" +
                    "\tAND T.DEVICE_SEQ = :deviceSeq \n" +
                    "\tAND T.TABLE_NO = :table \n" +
                    "\tAND T.LOADPOINT = :loadPoint ";
        }
		HashMap<String, Object> paramMap = new HashMap<>();
        paramMap.put("moNumber", coMaterialOnline.getMoNumber());
        paramMap.put("areaId", coMaterialOnline.getAreaId());
		paramMap.put("deviceSeq", BigDecimal.valueOf(Integer.valueOf(coMaterialOnline.getDeviceSeq())));
        paramMap.put("table", coMaterialOnline.getTableNo());
        paramMap.put("loadPoint", coMaterialOnline.getLoadpoint());
        paramMap.put("dataAuth", coMaterialOnline.getDataAuth());
        // 预警 -> firstTimeFormat<= time < secondTimeFormat
        // 预警 -> 投产时间 <= time < 预警时间
        // 预警 -> 提前预警的时间<= time < 开始时间
        if ("1".equals(qwlType)) {
            // 类型（1-预警 2-报警）
            paramMap.put("qwlType", qwlType);
            paramMap.put("firstTime", firstTimeFormat);
            paramMap.put("secondTime", secondTimeFormat);
        } else {
            // 报警 -> secondTimeFormat<= time < thirdTimeFormat
            // 报警 -> 开始时间<= time < 结束时间
            // 报警 -> 预警时间<= time < 现在时间
            // 类型（1-预警 2-报警）
            paramMap.put("qwlType", qwlType);
            paramMap.put("firstTime", secondTimeFormat);
            paramMap.put("secondTime", thirdTimeFormat);
        }
        return daoSupport.queryForBeanList(sql, paramMap, QcWarningLog.class);
    }

    /**
     * 时间转换
     *
     * @param timeInt 时间int
     * @param date    日期
     * @return {@link String }
     * @author ztf
     * @date 2024/03/05
     */
    private String TimeAndDateConversion(int timeInt, Date date) {
    	 // 取绝对值,防止报错
        int absTimeInt = Math.abs(timeInt);
        // 将秒数转换为小时、分钟和秒
        int hours = absTimeInt / 3600;
        int minutes = (absTimeInt % 3600) / 60;
        int secondsPart = absTimeInt % 60;

        // 创建LocalTime对象表示这个时间
        LocalTime time = LocalTime.of(hours, minutes, secondsPart);

        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        // 获取今天的日期
        LocalDate specificDate = LocalDate.of(localDate.getYear(), localDate.getMonth().getValue(), localDate.getDayOfMonth());

        // 合并日期和时间到一个LocalDateTime对象
        LocalDateTime dateTime ;
        if (timeInt >= 0) {
            dateTime = LocalDateTime.of(specificDate, time);
        } else {
            // 将日期往前推移
            dateTime = specificDate.atStartOfDay().minusSeconds(absTimeInt);
        }
        // 创建一个DateTimeFormatter用于格式化输出
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return dateTime.format(formatter);
    }
}