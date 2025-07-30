
package moredev.mesinfo.smtmanage.smtstock.sched.task.jobx;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;
import moredev.common.alarm.AlarmSendMsgCommon;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupErroeTrigLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 工序同个不良预警
 *
 * @author 张庭枫
 * 2023-07-31
 */
public class SendGroupErrorTrig implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SendGroupErrorTrig.class);

    /**
     * ExecutionWorkContext 任务执行上下文
     * Map<String,Object> params 传人参数
     * Object result 返回内容
     */
    @Override
    public void execute(ExecutionWorkContext context) throws JobExecutionException {
        List<Map<String, String>> listLog = new ArrayList<>();
        try {
            //获取工序超过同种不良连续次数预警信息
            List<Map<String, Object>> listInfo = getLastErrorTrig();
            listInfo = listInfo.stream().map(item -> MapKit.convertMapKey(item, MapKeyCaseEnum.UPPER)).collect(Collectors.toList());

            //定义变量
            String userId;
            String title = "同种不良连续最大次数预警";
            String message = "发送所有消息渠道内容" + System.currentTimeMillis();
            List<String> list;
            String dataAuth;

            //判断是否存在需要预警
            if (listInfo != null && listInfo.size() > 0) {
                for (int i = 0; i < listInfo.size(); i++) {
                    dataAuth = StrKit.toString(listInfo.get(i).get("DATA_AUTH"));
                    userId = StrKit.toString(listInfo.get(i).get("EMP_ID"));

                    // 发送预警的具体内容
                    message = "制令单【" + StrKit.toString(listInfo.get(i).get("MO_NUMBER")) + "】在工序【"
                            + StrKit.toString(listInfo.get(i).get("GROUP_NAME")) + "】存在不良【"
                            + StrKit.toString(listInfo.get(i).get("ERROR_NAME")) + "】连续次数/预警次数【"
                            + StrKit.toString(listInfo.get(i).get("NG_QTY")) + "/"
                            + StrKit.toString(listInfo.get(i).get("BAD_COUNT")) + "】";
                    list = new ArrayList<>();

                    String[] idArray = new String[]{};
                    if (StrKit.isNotBlank(listInfo.get(i).get("ALARM_TYPE"))) {
                        idArray = StrKit.toString(listInfo.get(i).get("ALARM_TYPE")).split(",");
                    }

                    if (idArray.length > 0) {
                        Collections.addAll(list, idArray);
                    }

                    // 暂存发送日志信息
                    Map<String, String> logMap = new HashMap<>();
                    // 制令单
                    logMap.put("MO_NUMBER", StrKit.toString(listInfo.get(i).get("MO_NUMBER")));
                    // 组织机构
                    logMap.put("DATA_AUTH", dataAuth);
                    // 工序id
                    logMap.put("ID", StrKit.toString(listInfo.get(i).get("ID")));
                    // 不良代码
                    logMap.put("ERROR_CODE", StrKit.toString(listInfo.get(i).get("ERROR_CODE")));
                    // 连续不良次数
                    logMap.put("NG_QTY", StrKit.toString(listInfo.get(i).get("NG_QTY")));
                    // 预警配置次数
                    logMap.put("BAD_COUNT", StrKit.toString(listInfo.get(i).get("BAD_COUNT")));
                    // 发送方式
                    logMap.put("ALARM_TYPE", StrKit.toString(listInfo.get(i).get("ALARM_TYPE")));
                    // 发送人
                    logMap.put("EMP_ID", StrKit.toString(listInfo.get(i).get("EMP_ID")));
                    // 发送内容
                    logMap.put("MESSAGE", StrKit.toString(message));
                    // 返回结果暂时为空
                    logMap.put("RESULT", StrKit.toString(""));
                    listLog.add(logMap);

                    //发送预警信息, 接收返回结果
                    List<Map<String, Object>> listResult = sendMessage(list, title, message,
                            userId);
                    LOGGER.info("发送预警信息, 接收返回结果=={}", listResult);

                    // 存入返回结果
                    listLog.get(i).put("RESULT", JsonKit.toJson(listResult));
                }
            }
        } catch (Exception e) {
            BussLogger.productError(this.getClass(), e);
        } finally {
            if (listLog.size() > 0) {
                for (Map<String, String> map : listLog) {
                    CoGroupErroeTrigLog coGroupErroeTrigLog = new CoGroupErroeTrigLog();
                    coGroupErroeTrigLog.setDataAuth(map.get("DATA_AUTH"));
                    coGroupErroeTrigLog.setId(IdKit.simpleUUID());
                    // 发送方式
                    coGroupErroeTrigLog.setAlarmType(map.get("ALARM_TYPE"));
                    // 预警配置次数
                    coGroupErroeTrigLog.setBadCount(new BigDecimal(map.get("BAD_COUNT")));
                    // 发送人
                    coGroupErroeTrigLog.setEmpId(map.get("EMP_ID"));
                    // 不良代码
                    coGroupErroeTrigLog.setErrorCode(map.get("ERROR_CODE"));
                    // 工序id
                    coGroupErroeTrigLog.setGroupId(map.get("ID"));
                    // 发送结果
                    coGroupErroeTrigLog.setMemo(map.get("RESULT"));
                    // 制令单
                    coGroupErroeTrigLog.setMoNumber(map.get("MO_NUMBER"));
                    // 连续不良次数
                    coGroupErroeTrigLog.setNgQty(new BigDecimal(map.get("NG_QTY")));
                    // 发送内容
                    coGroupErroeTrigLog.setSendInfo(map.get("MESSAGE"));
                    ServiceFacade.getDaoSupport().insert(coGroupErroeTrigLog);
                }
            }
        }
    }

    /**
     * 发送消息
     *
     * @param msgTypes msg类型
     * @param title     标题
     * @param message   消息
     * @param userId    用户id
     * @return List<Map < String, String>>
     */
    public static List<Map<String, Object>> sendMessage(List<String> msgTypes, String title, String message, String userId) {
        List<Map<String, Object>> returnMessage = new ArrayList<>();
        if (StrKit.isNotBlank(msgTypes) && msgTypes.size() > 0) {
            AlarmSendMsgCommon sendMsg = new AlarmSendMsgCommon();
            for (String msgType : msgTypes) {
                String templateCode = "templateDingTalk";
                List<String> userIdList = Collections.singletonList(userId);
                switch (msgType) {
                    // 邮箱
                    case "0":
                        /*
                         List<String> 	receiveUserIdS,	//邮件接收对象
                         String 	sendUserCode,	//发件人编码
                         String 	containMsg,		//邮件消息内容
                         String		title,			//邮件标题
                         String		filePath		//附件地址
                         */
                        //邮件发送人编码
                        String sendMsgCode = "MSG";
                        Map<String, Object> result0 = sendMsg.alarmMsgByEMail(userIdList, sendMsgCode, message, title, "");
                        returnMessage.add(result0);
                        break;
                    // 微信
                    case "1":
                        /*
                         List<String> 	receiveUserIdS,
                         String 	templateCode,
                         String 	containMsg
                         */
                        Map<String, Object> result1 = sendMsg.alarmMsgByWX(userIdList, message, message);
                        returnMessage.add(result1);
                        break;
                    // 钉钉
                    case "2":
                        /*
                         List<String> 	receiveUserIdS,	//邮件接收对象
                         String 		templateCode,	//消息模板编码
                         String 		containMsg		//消息
                         */
                        Map<String, Object> result2 = sendMsg.alarmMsgByDingTakl(userIdList, templateCode, message);
                        returnMessage.add(result2);
                        break;
                    // 系统消息
                    case "3":
                        /*
                         List<String> receiveUserIdS,	//接收对象
                         String 		containMsg,		//消息内容
                         String		title,			//标题
                         int		msgType,		//消息类型（平台数据字典配置：1、2、3）
                         String 		appId			//应用编码
                         */
                        Map<String, Object> result3 = sendMsg.alarmMsgBySystem(userIdList, title, message, Integer.parseInt(msgType), "");
                        returnMessage.add(result3);
                        break;
                    default:
                        LOGGER.info("预警消息发送异常, msg_type=={}", msgType);
                        break;
                }
            }
        }
        return returnMessage;
    }

    private List<Map<String, Object>> getLastErrorTrig() {
        String sql = " SELECT T.MO_NUMBER,\r\n" + 
        		"                       T.ERROR_CODE,\r\n" + 
        		"                       T.DATA_AUTH,\r\n" + 
        		"                       t4.error_name,\r\n" + 
        		"                       T2.GROUP_NAME,\r\n" + 
        		"                       T2.ALARM_TYPE,\r\n" + 
        		"                       T2.ID,\r\n" + 
        		"                       T3.EMP_ID,\r\n" + 
        		"                       T.NG_QTY,\r\n" + 
        		"                       T2.BAD_COUNT\r\n" + 
        		"                  FROM T_WIP_LAST_ERROR T\r\n" + 
        		"                  LEFT JOIN T_CO_AREA T1\r\n" + 
        		"                    ON T.WORK_STATIONID = T1.ID\r\n" + 
        		"                   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
        		"                  LEFT JOIN T_CO_GROUP T2\r\n" + 
        		"                    ON T1.GROUP_CODE = T2.GROUP_CODE\r\n" + 
        		"                   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
        		"                  LEFT JOIN T_CO_GROUP_EMP T3\r\n" + 
        		"                    ON T3.GROUP_CODE = T2.GROUP_CODE\r\n" + 
        		"                    AND T3.DATA_AUTH = T2.DATA_AUTH\r\n" + 
        		"                  LEFT JOIN T_CO_ERROR_CODE T4\r\n" + 
        		"                    ON T4.ERROR_CODE = T.ERROR_CODE\r\n" + 
        		"                   AND T4.DATA_AUTH = T.DATA_AUTH\r\n" + 
        		"                 WHERE T.NG_QTY >= T2.BAD_COUNT \r\n" + 
        		"                   AND T2.BAD_COUNT > 0\r\n" + 
        		"                   AND T2.ALARM_TYPE IS NOT NULL\r\n" + 
        		"                   AND T3.EMP_ID IS NOT NULL";
        return ServiceFacade.getDaoSupport().queryForMapList(sql);
    }
}
