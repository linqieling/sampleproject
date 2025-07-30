package moredev.qualitycenter.mrbreview;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import moredev.common.alarm.AlarmSendMsgCommon;


@RestController
@RequestMapping("/webmvc/api/mrbmsg")
public class MRBMsgController {
	@PostMapping("/senddingtalkmsg")
	public String sendDingTalkMsg() {
		String titleString = "测试标题";	//消息标题
		int msgType = 1; 	//消息类型 平台设置
		String sendMsgCode;				//邮件发送人编码
		String filePathString="";//文件路径
		String templateCode;//消息模板编码
		String containMsg;//消息内容
		String appId;//应用id
		
		AlarmSendMsgCommon alarmSendMsgCommon = new AlarmSendMsgCommon();
		List<String> receiveUserIdList = new ArrayList<String>();
		receiveUserIdList.add("6cf6322cdab64c7c9818c83eddc93819");//用户ID集合
		templateCode = "templateDingTalk";//消息模板编码
		sendMsgCode= "MSG"; //邮件发送人编码
		containMsg="消息内容";//消息内容
		Map<String, Object> resultMap = new HashMap<String, Object>();
		Map<String, Object> innerResultMap = new HashMap<String, Object>();
		
		innerResultMap = alarmSendMsgCommon.alarmMsgByDingTakl(receiveUserIdList, templateCode, containMsg);//钉钉接口测试
		resultMap.put("DingTalk", innerResultMap);
		
		innerResultMap = alarmSendMsgCommon.alarmMsgByEMail(receiveUserIdList, sendMsgCode, containMsg, titleString,filePathString);//邮件接口测试
		resultMap.put("Email", innerResultMap);
		
		innerResultMap = alarmSendMsgCommon.alarmMsgBySystem(receiveUserIdList, containMsg, titleString, msgType, "");//站内消息提醒
		resultMap.put("System", innerResultMap);
		return "OK";
	}

}
