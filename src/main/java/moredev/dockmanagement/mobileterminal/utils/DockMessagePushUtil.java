package moredev.dockmanagement.mobileterminal.utils;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年12月20日 下午2:00:14
 */
public class DockMessagePushUtil {
//	private static List<Map<String, String>> messageList = new LinkedList<Map<String, String>>();
//
//	private static Queue<Map<String, String>> messagetQueue = new LinkedList<Map<String, String>>();
//	
//	private static ExecutorService  executorService = Executors.newFixedThreadPool(10);
//	
//	private static ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(10);
	
	public static void push(String docId, String status) {

	}
	
//	public static void 
	
	
//	private List<DockMessage> dockMessages;
//
//	public PushMsgToWXThread(List<DockMessage> dockMessages) {
//        this.dockMessages = dockMessages;
//    }
//
//	@Override
//	public void run() {
//		try {
//			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
//			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//			for (DockMessage dockMessage : dockMessages) {
//				List<DockMessageTemplateBase> dockMessageTemplateBases = null;
//				List<DockMessageTemplateBase> dockMessageTemplateBaseNews = new ArrayList<DockMessageTemplateBase>();
//				List<DockMessageTemplateDetail> dockMessageTemplateDetails = null;
//				// 获取审核通过的模板
//				String getPushMsgTempBaseStr = "SELECT * FROM T_DOCK_MESSAGE_TEMPLATE_BASE WHERE IS_ENABLE = '1' ";
//				dockMessageTemplateBases = daoSupport.queryForBeanList(getPushMsgTempBaseStr, new Object[] {},
//						DockMessageTemplateBase.class);
//				if (dockMessageTemplateBases.isEmpty()) {
//					// 未配置模板
//					dockMessage.setSendStatus("-2");
//					daoSupport.update(dockMessage);
//					continue;
//				}
//				// 过滤dockMessageTemplateBases中BIND包含dockMessage.getMsgType()的数据
//				for (int i = 0; i < dockMessageTemplateBases.size(); i++) {
//					String bind = dockMessageTemplateBases.get(i).getBind();
//					List<String> bindList = Stream.of(bind.split(",")).collect(Collectors.toList());
//					if (bindList.contains(dockMessage.getMsgType())) {
//						dockMessageTemplateBaseNews.add(dockMessageTemplateBases.get(i));
//					}
//				}
//
//				for (DockMessageTemplateBase dockMessageTemplateBase : dockMessageTemplateBaseNews) {
//					// 配置了就获取模板相关详情
//					String getPushMsgTempDetailsStr = "SELECT * FROM T_DOCK_MESSAGE_TEMPLATE_DETAIL WHERE TEMPLATE_BASE_ID = ? ";
//					dockMessageTemplateDetails = daoSupport.queryForBeanList(getPushMsgTempDetailsStr,
//							new Object[] { dockMessageTemplateBase.getId() }, DockMessageTemplateDetail.class);
//					if (dockMessageTemplateDetails.isEmpty()) {
//						// 未配置模板详情
//						dockMessage.setSendStatus("-3");
//						daoSupport.update(dockMessage);
//						continue;
//					}
//					// 判断类型
//					// 获取预约单详情
//					AppMsgPushService appMsgPushService = new AppMsgPushService();
//					Map<String, Object> messageDetailsServer = appMsgPushService
//							.getMessageDetailsServer(dockMessage.getId(), null, null);
//					Map<String, Object> mapData = new HashMap<String, Object>();
//					// 是否需要发送标志
//					boolean isPush = false;
//					for (DockMessageTemplateDetail dockMessageTemplateDetail : dockMessageTemplateDetails) {
//						Map<String, Object> filedMap = new HashMap<>();
//						// 具体数据从数据字典APP_TEMPLATE_KEY_FIELD来
//						if ("1".equals(dockMessageTemplateDetail.getData())) {
//							// 预约单号
//							filedMap.put("value", messageDetailsServer.get("APPOINT_DOC_NUM"));
//						} else if ("2".equals(dockMessageTemplateDetail.getData())) {
//							// 预约结果
//							if ("2".equals(messageDetailsServer.get("STATUS"))) {
//								filedMap.put("value", "预约成功");
//							} else if ("9".equals(messageDetailsServer.get("STATUS"))) {
//								filedMap.put("value", "预约拒绝");
//							} else {
//								continue;
//							}
//						} else if ("3".equals(dockMessageTemplateDetail.getData())) {
//							// 预约时间
//							filedMap.put("value", String.valueOf(messageDetailsServer.get("APPOINT_BEGIN")));
//						} else if ("5".equals(dockMessageTemplateDetail.getData())) {
//							// 车牌号
//							filedMap.put("value", messageDetailsServer.get("CAR_NUMBER"));
//						} else if ("6".equals(dockMessageTemplateDetail.getData())) {
//							// 车位
//							filedMap.put("value", messageDetailsServer.get("PARKING_PLACE_NAME"));
//						} else if ("7".equals(dockMessageTemplateDetail.getData())) {
//							// 预约人
//							filedMap.put("value", messageDetailsServer.get("NAME"));
//						} else if ("9".equals(dockMessageTemplateDetail.getData())) {
//							// 单据号
//							filedMap.put("value", messageDetailsServer.get("DOC_NUM"));
//						} else if ("11".equals(dockMessageTemplateDetail.getData())) {
//							// 代码自定义信息
//							filedMap.put("value", "车位：" + messageDetailsServer.get("PARKING_PLACE_NAME"));
//						} else {
//							continue;
//						}
//						isPush = true;
//						mapData.put(dockMessageTemplateDetail.getValue(), filedMap);
//					}
//					if (isPush) {
//						String openId = Objects.toString(messageDetailsServer.get("OPEN_ID"), null);
//						if (StrKit.isNotBlank(openId)) {
//							DockMessage res = pushMsg(dockMessage, dockMessageTemplateBase.getAppTemplateId(), openId,
//									mapData, dockMessageTemplateBase.getGoToUrl());
//							daoSupport.update(res);
//						} else {
//							dockMessage.setSendStatus("-3");
//							daoSupport.update(dockMessage);
//							continue;
//						}
//					}
//
//				}
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		} finally {
//			// 释放
//			dockMessages.clear();
//			dockMessages = null;
//		}
//	}
//
//	/**
//	 * 推送消息
//	 * 
//	 * @param dockMessage
//	 * @param tempId
//	 * @param openId
//	 * @param mapData
//	 * @param gotoUrl
//	 * @return
//	 * @throws IOException
//	 */
//	public DockMessage pushMsg(DockMessage dockMessage, String tempId, String openId, Map<String, Object> mapData,
//			String gotoUrl) throws IOException {
//		// 获取token
//		CachingService cachingService = ServiceFacade.getCachingService();
//		String token = WeChatRequestUtil.getToken();
//		if (StrKit.isBlank(token)) {
//			dockMessage.setSendStatus("-4");
//			return dockMessage;
//		}
//		// 获取基础数据
//		Map<String, String> data = WeChatRequestUtil.getDataAuthIdAndDeptIdAndUserId();
//		String miniprogramState = data.get("MINIPROGRAM_STATE");
//		if (StrKit.isBlank(miniprogramState)) {
//			// 未配置小程序版本是体验版还是正式版
//			dockMessage.setSendStatus("-5");
//			return dockMessage;
//		}
//		CloseableHttpClient httpClient = HttpClientBuilder.create().build();
//		// 模板 id
//		Map<String, Object> params = new HashMap<String, Object>();
//		params.put("template_id", tempId);
//		// open id
//		params.put("touser", openId);
//		// 数据
//		params.put("data", mapData);
//		// 点击模板卡片后的跳转页面，仅限本小程序内的页面。支持带参数,（示例index?foo=bar）。该字段不填则模板无跳转
//		params.put("page", gotoUrl);
//		// developer为开发版；trial为体验版；formal为正式版；默认为正式版
//		params.put("miniprogram_state", miniprogramState);
//		params.put("lang", "zh_CN");
//
//		HttpPost httpPost = new HttpPost(
//				"https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=" + token);
//		httpPost.addHeader("ContentTyp", "application/json");
//		// 参数转 JSON 格式
//		String json = JsonKit.toJson(params);
//		StringEntity stringEntity = new StringEntity(json, "UTF-8");
//		stringEntity.setContentEncoding("UTF-8");
//		httpPost.setEntity(stringEntity);
//		CloseableHttpResponse response = httpClient.execute(httpPost);
//		// 响应结果
//		HttpEntity entity = response.getEntity();
//		String s = EntityUtils.toString(entity, "UTF-8");
//		dockMessage.setSendStatus("1");
//		dockMessage.setMsgRequestJson(json);
//		dockMessage.setMsgResponseJson(s);
//		return dockMessage;
//	}


}

