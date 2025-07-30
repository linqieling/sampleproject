package moredev.common.alarm;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.more.fw.api.msg.MsgService;
import com.more.fw.api.msg.model.CorpWxMessage;
import com.more.fw.api.msg.model.DingMessage;
import com.more.fw.api.msg.model.EmailMessage;
import com.more.fw.api.msg.model.EmailMessageAttachment;
import com.more.fw.api.msg.model.NtalkMessage;
import com.more.fw.api.msg.model.NtalkMessageData;
import com.more.fw.api.msg.model.SendMsgResult;
import com.more.fw.api.msg.model.WeChatMessage;
import com.more.fw.api.msg.model.WebMessage;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.FileKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * @ClassName: AlarmSendMsgCommon
 * @Description: 消息推送封装服务
 * @author LZQ
 * @return String
 * @date 2023-06-28
 */
@Service
public class AlarmSendMsgCommon {

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private static final Logger log = LoggerFactory.getLogger(AlarmSendMsgCommon.class);

	/**
	 * 
	 * @MethodName: alarmMsgByDingTakl
	 * @Description: 钉钉消息推送封装
	 * @author LZQ
	 * @return String
	 * @date 2023-06-28
	 */
	public Map<String, Object> alarmMsgByDingTakl(List<String> receiveUserIdS, //
			String templateCode, //
			String containMsg //
	) {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String resultMsgString = "OK:钉钉消息推送成功！";

		DingMessage message = new DingMessage();
		MsgService msgService = ServiceFacade.getMsgService();
		List<String> listUserIds = new ArrayList<>();
		Map<String, Object> paramTemplate = new HashMap<>();
		SendMsgResult sendMsgResult;
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh-MM-ss");
		for (String userIdString : receiveUserIdS) {// 判断用户是否以配置钉钉编码
			Map<String, Object> checkResultMap = checkUserHaveDingTalk(userIdString);
			if (!(boolean) (checkResultMap.get("flag"))) {
				resultMsgString = checkResultMap.get("badName").toString() + "用户未配置钉钉企业组织";
				resultMap.put("msg", "NG:" + resultMsgString);
				resultMap.put("flag", false);
				return resultMap;
			}
			listUserIds.add(userIdString);
		}
		paramTemplate.put("keyword1", containMsg);// 传入自定义消息参数
		paramTemplate.put("keyword2", simpleDateFormat.format(new Date()).toString());// 传入自定义消息参数
		message.setCode(templateCode);// 消息模板编码
		message.setUserIds(receiveUserIdS);// 接收消息用户集合
		message.setParam(paramTemplate);
		try {
			sendMsgResult = msgService.sendDing(message);
			log.info("钉钉消息推送成功：", paramTemplate.toString() + ">>>>>>>" + sendMsgResult.getSubmitTotal());
			resultMap.put("flag", true);
			resultMap.put("msg", resultMsgString);
		} catch (Exception e) {
			// TODO: handle exception
			log.error("钉钉消息推送成功", e);
			e.printStackTrace();
			resultMap.put("flag", false);
			resultMap.put("msg", "NG:钉钉消息推送失败");
			return resultMap;
		}
		return resultMap;
	}

	/**
	 * 
	 * @MethodName: alarmMsgByEMail
	 * @Description: 邮件消息推送封装
	 * @author LZQ
	 * @return String
	 * @date 2023-06-28
	 */
	public Map<String, Object> alarmMsgByEMail(List<String> receiveUserIdS, // 邮件接收对象
			String sendUserCode, // 发件人编码
			String containMsg, // 邮件消息内容
			String title, // 邮件标题
			String filePath // 附件地址
	) {
		String resultMsgString = "OK:邮件消息推送成功！"; // 设置默认消息返回值
		List<String> userEmailACList = new ArrayList<String>(); // 接收者邮箱地址
		Map<String, Object> resultMap = new HashMap<String, Object>();

		MsgService msgService = ServiceFacade.getMsgService();
		EmailMessage eMailMessage = new EmailMessage(); // 邮件发送消息整体对象
		for (String userIdString : receiveUserIdS) { // 遍历查找用户是否配置邮件信息
			Map<String, Object> checkResultMap = checkUserHaveEmailAc(userIdString);
			if (!(boolean) (checkResultMap.get("flag"))) {
				resultMsgString = checkResultMap.get("badName").toString() + "用户未配置邮件信息！";
				resultMap.put("msg", "NG:" + resultMsgString);
				resultMap.put("flag", false);
				return resultMap;
			}

			// 添加邮箱账户信息
			userEmailACList.add(checkResultMap.get("email").toString());
		}

		// 设置平台邮箱编码（邮箱配置）
		eMailMessage.setCode(sendUserCode);

		// 设置邮件主题
		eMailMessage.setTitle(title);

		// 设置发送的邮件内容信息
		eMailMessage.setContent(containMsg);

		try {

			// 邮件附件列表
			if (!StrKit.isEmpty(filePath)) {
				File file = new File(filePath);
				if (FileKit.isFile(file)) {
					List<EmailMessageAttachment> listAttachments = new ArrayList<>();
					// 根据文件路径获取文件字节码
					byte[] bytes = FileKit.readBytes(file);
					EmailMessageAttachment emailMessageAttachment = new EmailMessageAttachment();
					// 附件文件名称
					emailMessageAttachment.setName(file.getName());
					// 将字节码转为base64字符串
					emailMessageAttachment.setFile(Base64.getEncoder().encodeToString(bytes));
					eMailMessage.setAttachments(listAttachments);
				}
			}

			for (String amailACString : userEmailACList) {

				// 向用户账户amailACString发送邮件信息
				eMailMessage.setToMails(amailACString);
				msgService.sendEmail(eMailMessage);
			}
			log.info("邮件消息推送成功：", eMailMessage.toString());
			resultMap.put("flag", true);
			resultMap.put("msg", resultMsgString);
		} catch (Exception e) {
			e.printStackTrace();
			resultMap.put("flag", false);
			resultMap.put("msg", "NG:邮件消息推送失败");
			return resultMap;
		}
		return resultMap;
	}

	/**
	 * 
	 * @MethodName: alarmMsgBySystem
	 * @Description: 站内消息推送封装
	 * @author LZQ
	 * @return String
	 * @date 2023-06-28
	 */
	public Map<String, Object> alarmMsgBySystem(List<String> receiveUserIdS, // 接收对象
			String containMsg, // 消息内容
			String title, // 标题
			int msgType, // 消息类型（平台数据字典配置：1、2、3）
			String appId // 应用编码
	) {
		String idString;
		String resultMsgString = "OK:站内消息推送成功！";
		Map<String, Object> resultMap = new HashMap<String, Object>();

		MsgService msgService = ServiceFacade.getMsgService();
		WebMessage webMessage = new WebMessage();
		Map<String, Object> checkResultMap = new HashMap<String, Object>();

		for (String userIdString : receiveUserIdS) {
			checkResultMap = checkUserExist(userIdString);
			if (!(boolean) (checkResultMap.get("flag"))) {
				resultMsgString = checkResultMap.get("badName").toString() + "用户不存在";
				resultMap.put("msg", "NG:" + resultMsgString);
				resultMap.put("flag", false);
				return resultMap;
			}
		}
		try {
			webMessage.setTitle(title);
			webMessage.setContent(containMsg);
			webMessage.setType(msgType);
			// 2023.11.08 设置接收者类型为人员
			webMessage.setReceiverType(3);
			webMessage.setReceiverIds(receiveUserIdS);
			msgService.sendWebMsg(webMessage);
			log.info("站内消息推送成功：", webMessage.getContent().toString());
			resultMap.put("flag", true);
			resultMap.put("msg", resultMsgString);
		} catch (Exception e) {
			e.printStackTrace();
			resultMap.put("flag", false);
			resultMap.put("msg", "NG:站内消息推送失败");
			return resultMap;
		}

		return resultMap;
	}

	/**
	 * 待测试
	 * 
	 * @MethodName: alarmMsgByWX
	 * @Description: 微信公众号消息推送封装
	 * @author LZQ
	 * @return String
	 * @date 2023-06-28
	 */
	public Map<String, Object> alarmMsgByWX(List<String> receiveUserIdS,
			String templateCode,
			String containMsg) {
		// TODO Auto-generated method stub
		String resultMsgString = "OK:微信公众号消息推送成功！";
		Map<String, Object> resultMap = new HashMap<String, Object>();

		WeChatMessage message = new WeChatMessage();
		MsgService msgService = ServiceFacade.getMsgService();
		List listUserIds = new ArrayList<>();// 接收预警消息对象ID
		Map paramTemplate = new HashMap<>();// 预警消息内容设置
		SendMsgResult sendMsgResult;
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");

		// 判断用户是否已配置企业微信
		for (String userIdString : receiveUserIdS) {
			Map<String, Object> checkResultMap = checkUserSetWeChat(userIdString);
			if (!(boolean) (checkResultMap.get("flag"))) {
				resultMsgString = checkResultMap.get("badName").toString() + "用户未配置微信公众号信息";
				resultMap.put("msg", "NG:" + resultMsgString);
				resultMap.put("flag", false);
				return resultMap;
			}
			listUserIds.add(userIdString);
		}
		paramTemplate.put("keyword1", containMsg);// 传入自定义消息参数
		paramTemplate.put("keyword2", simpleDateFormat.format(new Date()).toString());
		message.setCode(templateCode);
		message.setUserIds(receiveUserIdS);
		message.setParam(paramTemplate);
		try {
			sendMsgResult = msgService.sendWeChat(message);
			log.info("微信公众号消息推送成功：", paramTemplate.toString() + ">>>>>>>" + sendMsgResult.getSubmitTotal());
			resultMap.put("flag", true);
			resultMap.put("msg", resultMsgString);
		} catch (Exception e) {
			// TODO: handle exception
			log.error("微信公众号消息推送成功", e);
			e.printStackTrace();
		}
		return resultMap;
	}

	/**
	 * 待测试
	 * 
	 * @MethodName: alarmMsgByWeChatMsg
	 * @Description: 企业微信消息推送封装
	 * @author LZQ
	 * @return String
	 * @date 2023-06-28
	 */
	public Map<String, Object> alarmMsgByWeChatMsg(List<String> receiveUserIdS,
			String templateCode,
			String containMsg) {
		// TODO Auto-generated method stub
		String resultMsgString = "OK:企业微信消息推送成功！";
		Map<String, Object> resultMap = new HashMap<String, Object>();

		CorpWxMessage message = new CorpWxMessage();
		MsgService msgService = ServiceFacade.getMsgService();
		List listUserIds = new ArrayList<>();// 接收预警消息对象ID
		Map paramTemplate = new HashMap<>();// 预警消息内容设置
		SendMsgResult sendMsgResult;
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");

		// 判断用户是否已配置企业微信
		for (String userIdString : receiveUserIdS) {
			Map<String, Object> checkResultMap = checkUserSetCorpWeChat(userIdString);
			if (!(boolean) (checkResultMap.get("flag"))) {
				resultMsgString = checkResultMap.get("badName").toString() + "用户未配置企业微信";
				resultMap.put("msg", "NG:" + resultMsgString);
				resultMap.put("flag", false);
				return resultMap;
			}
			listUserIds.add(userIdString);
		}
		paramTemplate.put("keyword1", containMsg);// 传入自定义消息参数
		paramTemplate.put("keyword2", simpleDateFormat.format(new Date()).toString());
		message.setCode(templateCode);
		message.setUserIds(receiveUserIdS);
		message.setParam(paramTemplate);
		try {
			sendMsgResult = msgService.sendCorpWx(message);
			log.info("企业微信消息推送成功：", paramTemplate.toString() + ">>>>>>>" + sendMsgResult.getSubmitTotal());
			resultMap.put("flag", true);
			resultMap.put("msg", resultMsgString);
		} catch (Exception e) {
			// TODO: handle exception
			log.error("企业微信消息推送失败", e);
			e.printStackTrace();
			resultMap.put("flag", false);
			resultMap.put("msg", "NG:企业微信消息推送失败");
			return resultMap;
		}
		return resultMap;
	}

	/**
	 * 待测试
	 * 
	 * @MethodName: alarmMsgNTalk
	 * @Description: 工壹号消息推送封装
	 * @author LZQ
	 * @return String
	 * @date 2023-06-28
	 */
	public Map<String, Object> alarmMsgNTalk(String docNo, String dataAuth, String[] receiveUserIdS,
			String templateCode) {
		// TODO Auto-generated method stub
		String resultMsgString = "OK:钉钉消息推送成功！";
		MsgService msgService = ServiceFacade.getMsgService();
		NtalkMessage ntalkMessage = new NtalkMessage();
		Map<String, Object> resultMap = new HashMap<String, Object>();

		// 平台账户配置编码
		ntalkMessage.setCode("NEW_UC");

		List listUserIds = new ArrayList<>(); // MC平台用户ID

		// 校验用户是否配置了工壹号信息
		for (String userIdString : receiveUserIdS) {
			Map<String, Object> checkResultMap = checkUserHaveDingTalk(userIdString);
			if (!(boolean) (checkResultMap.get("flag"))) {
				resultMsgString = checkResultMap.get("badName").toString() + "用户未配置钉钉企业组织";
				resultMap.put("msg", "NG:" + resultMsgString);
				resultMap.put("flag", false);
				return resultMap;
			}
			listUserIds.add(userIdString);
		}

		ntalkMessage.setUserIds(listUserIds);
		NtalkMessageData paramTemplate = new NtalkMessageData();
		// 可选，wisAppId未配置,系统将取配置在部门下的工壹号配置

		paramTemplate.setWisAppId("wisAppId");// 可选

		paramTemplate.setPagePath("pagePath");// 可选

		paramTemplate.setUrl("url");// 可选

		paramTemplate.setContent("content");

		paramTemplate.setTemplateId("templateId");

		paramTemplate.setTitle("title");

		ntalkMessage.setData(paramTemplate);
		try {
			SendMsgResult sendMsgResult = msgService.sendNtalk(ntalkMessage);

			log.info("工壹号消息推送成功", sendMsgResult.getFailList());
			resultMap.put("flag", true);
			resultMap.put("msg", resultMsgString);

		} catch (Exception e) {

			log.info("发送异常", e);
			resultMap.put("flag", false);
			resultMap.put("msg", "工壹号消息推送失败");
			return resultMap;
		}
		return resultMap;
	}

	// 校验用户是否配置了钉钉组织
	private Map<String, Object> checkUserHaveDingTalk(String userIdString) {
		// TODO Auto-generated method stub
		boolean flag;
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String queryUserString = "SELECT DING_USER_ID , LOGIN_NAME FROM SY_USER WHERE ID =? ";
		List<Map<String, Object>> userListMap = daoSupport.queryForMapList(queryUserString,
				new Object[] { userIdString });
		System.out.println(userListMap.size());
		if (userListMap.size() >= 1 && !StrKit.isEmpty(userListMap.get(0).get("DING_USER_ID").toString())) {
			flag = true;
		} else {
			flag = false;
		}
		resultMap.put("flag", flag);
		if (userListMap.size() >= 1) {
			resultMap.put("badName", userListMap.get(0).get("LOGIN_NAME").toString());
		} else {
			resultMap.put("badName", userIdString);
		}
		return resultMap;
	}

	// 校验用户是否配置了邮箱信息
	private Map<String, Object> checkUserHaveEmailAc(String userIdString) {
		// TODO Auto-generated method stub
		boolean flag;
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String queryUserString = "SELECT EMAIL , LOGIN_NAME FROM SY_USER WHERE ID =? AND EMAIL IS NOT NULL ";
		List<Map<String, Object>> userListMap = daoSupport.queryForMapList(queryUserString,
				new Object[] { userIdString });
		System.out.println(userListMap.size());
		if (userListMap.size() >= 1 && !StrKit.isEmpty(userListMap.get(0).get("EMAIL").toString())) {
			flag = true;
			resultMap.put("email", userListMap.get(0).get("EMAIL").toString());
		} else {
			flag = false;
		}
		resultMap.put("flag", flag);
		if (userListMap.size() >= 1) {
			resultMap.put("badName", userListMap.get(0).get("LOGIN_NAME").toString());
		} else {
			resultMap.put("badName", userIdString);
		}
		return resultMap;
	}

	// 校验用户是否存在
	private Map<String, Object> checkUserExist(String userIdString) {
		// TODO Auto-generated method stub
		boolean flag;
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String queryUserString = "SELECT COUNT(LOGIN_NAME) COUNT ,LOGIN_NAME FROM SY_USER WHERE ID =? GROUP BY LOGIN_NAME ";
		List<Map<String, Object>> userListMap = daoSupport.queryForMapList(queryUserString,
				new Object[] { userIdString });
		System.out.println(userListMap.size());
		if (userListMap.size() >= 1 && !StrKit.isEmpty(userListMap.get(0).get("COUNT").toString())) {
			flag = true;

		} else {
			flag = false;
		}
		resultMap.put("flag", flag);
		if (userListMap.size() >= 1) {
			resultMap.put("badName", userListMap.get(0).get("LOGIN_NAME").toString());
		} else {
			resultMap.put("badName", userIdString);
		}
		return resultMap;
	}

	// 校验用户是否配置了企业微信
	private Map<String, Object> checkUserSetCorpWeChat(String userIdString) {
		// TODO Auto-generated method stub
		boolean flag;
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String queryUserString = "SELECT CORP_WX_ID , LOGIN_NAME FROM SY_USER WHERE ID =? ";
		List<Map<String, Object>> userListMap = daoSupport.queryForMapList(queryUserString,
				new Object[] { userIdString });
		System.out.println(userListMap.size());
		if (userListMap.size() >= 1 && !StrKit.isEmpty(userListMap.get(0).get("CORP_WX_ID").toString())) {
			flag = true;
		} else {
			flag = false;
		}
		resultMap.put("flag", flag);
		if (userListMap.size() >= 1) {
			resultMap.put("badName", userListMap.get(0).get("LOGIN_NAME").toString());
		} else {
			resultMap.put("badName", userIdString);
		}
		return resultMap;
	}

	// 校验用户是否配置了微信公众号
	private Map<String, Object> checkUserSetWeChat(String userIdString) {
		// TODO Auto-generated method stub
		boolean flag;
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String queryUserString = "SELECT WX_USER_ID , LOGIN_NAME FROM SY_USER WHERE ID =? ";
		List<Map<String, Object>> userListMap = daoSupport.queryForMapList(queryUserString,
				new Object[] { userIdString });
		System.out.println(userListMap.size());
		if (userListMap.size() >= 1 && !StrKit.isEmpty(userListMap.get(0).get("WX_USER_ID").toString())) {
			flag = true;
		} else {
			flag = false;
		}
		resultMap.put("flag", flag);
		if (userListMap.size() >= 1) {
			resultMap.put("badName", userListMap.get(0).get("LOGIN_NAME").toString());
		} else {
			resultMap.put("badName", userIdString);
		}
		return resultMap;
	}

}
