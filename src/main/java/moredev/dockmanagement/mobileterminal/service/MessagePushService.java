package moredev.dockmanagement.mobileterminal.service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.more.fw.api.dict.model.DictData;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.instrument.json.JSONObject;
import com.more.fw.sdk.ServiceFacade;

import moredev.dockmanagement.baseinfo.model.entity.DockMessageTemplateBase;
import moredev.dockmanagement.baseinfo.model.entity.DockMessageTemplateDetail;
import moredev.dockmanagement.business.model.entity.DockCarAppoint;
import moredev.dockmanagement.business.model.entity.DockMessage;
import moredev.dockmanagement.business.service.impl.DockCarAppointServiceImpl;
import moredev.dockmanagement.mobileterminal.utils.WeChatRequestUtil;

/**
 * @Description: 消息推送服务
 * @version 1.0
 * @author hqj
 * @date 2023年12月28日 下午5:05:30
 */
public class MessagePushService {
	/**
	 * 
	 * @Description: 消息推送服务入口方法
	 * @author hqj
	 * @date 2024年1月25日 上午9:28:49
	 * @param id     单据Id
	 * @param status 推送状态
	 * @throws Exception
	 */
	public void pushMessage(String id, String status) throws Exception {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		DictData productDictData = ServiceFacade.getDictSource().getProductDictData("RAILWAY_PUSH_NODE", status,
				"dock_management");
		String dictVal = "";
		if (null != productDictData) {
			dictVal = productDictData.getValue();
		}
		DockCarAppointServiceImpl dockCarAppointServiceImpl = new DockCarAppointServiceImpl();
		WeChatRequestUtil weChatRequestUtil = new WeChatRequestUtil();
		final DockCarAppoint dockCarAppoint = daoSupport.find(id, DockCarAppoint.class);

		Map<String, Object> fieldMap = getFieldMap(dockCarAppoint);
		// 模糊查询，单据状态符合条件的数据 （粗筛）
		String selectSql = "SELECT * FROM T_DOCK_MESSAGE_TEMPLATE_BASE T WHERE T.PUSH_NODE LIKE '%" + status
				+ "%' AND DATA_AUTH = ?";
		List<DockMessageTemplateBase> dockMessageTemplateBaseList = daoSupport.queryForBeanList(selectSql,
				new Object[] { dockCarAppoint.getDataAuth() },
				DockMessageTemplateBase.class);
		// 避免存在模糊查询错误查询的情况 再次筛选
		List<DockMessageTemplateBase> finalDockMessageTemplateBaseList = new ArrayList<DockMessageTemplateBase>();
		for (DockMessageTemplateBase dockMessageTemplateBase : dockMessageTemplateBaseList) {
			String pushNode = dockMessageTemplateBase.getPushNode();
			List<String> pushNodes = Arrays.asList(pushNode.split(","));
			if (pushNodes.contains(status)) {
				finalDockMessageTemplateBaseList.add(dockMessageTemplateBase);
			}
		}
		// 通用详情查询SQL
		String selDtSql = "SELECT * FROM T_DOCK_MESSAGE_TEMPLATE_DETAIL WHERE TEMPLATE_BASE_ID = ?";
		for (int i = 0; i < finalDockMessageTemplateBaseList.size(); i++) {
			DockMessageTemplateBase dockMessageTemplateBase = finalDockMessageTemplateBaseList.get(i);
			String wechatTemplateContent = dockMessageTemplateBase.getAppTemplateContent();
			String appTemplateContent = dockMessageTemplateBase.getTemplateContent();
			// 小程序端模板为空时，使用微信模板
			if (StrKit.isBlank(appTemplateContent)) {
				appTemplateContent = wechatTemplateContent;
			}
			// 解析微信模板内容的key
			List<String> wechatTmplAnalysis = dockCarAppointServiceImpl.analysisTmplContent(wechatTemplateContent);
			String dmtbId = dockMessageTemplateBase.getId();
			List<DockMessageTemplateDetail> dockMessageTemplateDetailList = daoSupport.queryForBeanList(selDtSql,
					new Object[] { dmtbId }, DockMessageTemplateDetail.class);
			JSONObject wechatJson = new JSONObject();
			JSONObject wechatDataJson = new JSONObject();
			Map<String, String> tmplMap = new HashMap<String, String>();
			for (int j = 0; j < dockMessageTemplateDetailList.size(); j++) {
				DockMessageTemplateDetail dockMessageTemplateDetail = dockMessageTemplateDetailList.get(j);
				String templateValType = dockMessageTemplateDetail.getTemplateValType();
				String templateKey = dockMessageTemplateDetail.getTemplateKey();
				JSONObject tmpJo = new JSONObject();
				// 类型为代码转换时 获取实现类，将单据对象传入，接收返回值（字符串）
				if ("2".equals(templateValType)) {
					TemplateValTranceService templateValTranceService = (TemplateValTranceService) Class
							.forName(dockMessageTemplateDetail.getTemplateTranCode()).newInstance();
					String dataTrance = templateValTranceService.dataTrance(dockCarAppoint, status);
					if (wechatTmplAnalysis.contains(templateKey)) {
						tmpJo.put("value", dataTrance);
						wechatDataJson.put(templateKey.replace(".DATA", ""), tmpJo);
					}
					tmplMap.put(templateKey, dataTrance);
				} else {
					String templateVal = dockMessageTemplateDetail.getTemplateVal();
					if (wechatTmplAnalysis.contains(templateKey)) {
						tmpJo.put("value", StrKit.toString(fieldMap.get(templateVal)));
						// 微信传入参数需要去除模板字段的.DATA
						wechatDataJson.put(templateKey.replace(".DATA", ""), tmpJo);
					}
					tmplMap.put(templateKey, StrKit.toString(fieldMap.get(templateVal)));
				}

			}
			String openId = dockCarAppoint.getOpenId();
			String appTemplateId = dockMessageTemplateBase.getAppTemplateId();
			wechatJson.put("data", wechatDataJson);
			wechatJson.put("touser", dockCarAppoint.getOpenId());
			wechatJson.put("template_id", dockMessageTemplateBase.getAppTemplateId());
			// 模板字段替换
			String appTmplString = contentReplace(tmplMap, appTemplateContent);
			// 向微信发出请求，无论成功与否，将微信推送返回存入消息通知表方便后续查看
			String response = "";
			if (StrKit.isNotBlank(openId)) {
				weChatRequestUtil.sendMsg(wechatJson, openId, appTemplateId);
			} else {
				response = "系统内创建，没有向微信发送请求";
			}
			DockMessage dockMessage = new DockMessage();
			dockMessage.setPushNode(status);
			// 默认以字典 ：推送节点 （RAILWAY_PUSH_NODE） 拼接通知 作为小程序端的标题；
			dockMessage.setTitle(dictVal + "通知");
			dockMessage.setAppointPeople(dockCarAppoint.getName());
			dockMessage.setAppointId(dockCarAppoint.getId());
			dockMessage.setContent(appTmplString);
			dockMessage.setUnionId(dockCarAppoint.getUnionId());
			dockMessage.setOpenId(dockCarAppoint.getOpenId());
			dockMessage.setMsgRequestJson(wechatJson.toString());
			dockMessage.setMsgResponseJson(response);
			daoSupport.insert(dockMessage);
		}

	}

	/**
	 * 
	 * @Description:根据传入MAP的Key 进行文本替换
	 * @author hqj
	 * @date 2024年1月27日 下午2:22:14
	 * @param tmplMap
	 * @param wechatTemplateContent
	 * @return
	 */
	private String contentReplace(Map<String, String> tmplMap, String wechatTemplateContent) {
		Set<String> keySet = tmplMap.keySet();
		for (String key : keySet) {
			wechatTemplateContent = wechatTemplateContent.replace("{{" + key + "}}", tmplMap.get(key));
		}
		return wechatTemplateContent;
	}

	/**
	 * 
	 * @Description: dockCarAppoint 对象数据库字段与值的映射map
	 * @author hqj
	 * @date 2024年1月27日 下午2:22:38
	 * @param dockCarAppoint
	 * @return
	 * @throws IllegalArgumentException
	 * @throws IllegalAccessException
	 */
	private Map<String, Object> getFieldMap(DockCarAppoint dockCarAppoint)
			throws IllegalArgumentException, IllegalAccessException {
		Map<String, Object> res = new HashMap<String, Object>();
		Field[] declaredFields = dockCarAppoint.getClass().getDeclaredFields();
		for (Field field : declaredFields) {
			field.setAccessible(true);
			String dbName = field.getAnnotation(Column.class).name();
			Object object = field.get(dockCarAppoint);
			if (null != object) {
				if (object instanceof Date) {
					res.put(dbName, DateKit.formatDateTime((Date) object));
				} else {
					res.put(dbName, StrKit.toString(object));
				}
			} else {
				res.put(dbName, null);
			}
		}
		return res;
	}

//	public static void main(String[] args) throws IllegalArgumentException, IllegalAccessException {
//		DockCarAppoint dockCarAppoint = new DockCarAppoint();
//		dockCarAppoint.setId("111");
//		dockCarAppoint.setAppointBegin(DateKit.currentTime());
//		Map<String, Object> fieldMap = getFieldMap(dockCarAppoint);
//		System.out.println(fieldMap);
//	}

}

