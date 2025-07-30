package moredev.dockmanagement.mobileterminal.utils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;

import com.more.fw.api.cache.CachingService;
import com.more.fw.api.enums.Scope;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.instrument.json.JSONObject;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;

import moredev.dockmanagement.baseinfo.model.vo.WeChatRequestVo;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年12月19日 下午3:27:30
 */
public class WeChatRequestUtil {

	/**
	 * 获取UNIONID
	 * 
	 * @param code
	 * @return
	 * @throws IOException
	 */
	public static Response getWXUnionId(String code) throws IOException {
		WeChatRequestVo weChatRequestVo = initWeChatRequestVo();
		// 获取小程序基础配置数据
		if (weChatRequestVo != null) {
			String appId = weChatRequestVo.getAppId();
			String secret = weChatRequestVo.getSecret();
			if (StrKit.isBlank(appId)) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("获取失败,appId未配置", "default_module"));
			}
			if (StrKit.isBlank(secret)) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("获取失败,secret未配置", "default_module"));
			}
			CloseableHttpClient httpClient = HttpClientBuilder.create().build();
			Map<String, Object> params = new HashMap<>();
			params.put("appid", appId);
			params.put("secret", secret);
			params.put("js_code", code);
			params.put("grant_type", "authorization_code");

			String url = handleParams("https://api.weixin.qq.com/sns/jscode2session", params);
			HttpGet httpGet = new HttpGet(url);
			CloseableHttpResponse response = httpClient.execute(httpGet);
			HttpEntity entity = response.getEntity(); // 响应结果
			String s = EntityUtils.toString(entity, "UTF-8");
			Map<String, Object> objectMap = JsonKit.jsonToMap(s, String.class, Object.class);
			String unionid = Objects.toString(objectMap.get("unionid"), null);
			String openid = Objects.toString(objectMap.get("openid"), null);
			Map<String, String> rsMap = new HashMap<>();
			if (StrKit.isBlank(unionid)) {
				unionid = openid;
			}
			rsMap.put("unionid", unionid);
			rsMap.put("openid", openid);
			rsMap.put("code", code);
			if (StrKit.isBlank(openid)) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("获取失败,没有获取到openid", "default_module"), s);
			}
			return Result.success(ServiceFacade.getMessageSource().getProText("获取成功", "default_module"), rsMap);
		} else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("获取失败,小程序配置数据未找到", "default_module"));
		}
	}

	/**
	 * 小程序获取基础配置数据
	 * 
	 * @Title getDataAuthIdAndDeptIdAndUserId
	 * @author hqj
	 * @date 2023年12月19日15:27:58
	 * @Description: 小程序获取基础配置数据
	 */
	public static WeChatRequestVo initWeChatRequestVo() {
		String appId = ServiceFacade.getAppParamService().getStringValue("WECHAT_RAILWAY_APPID", Scope.PRODUCT,
				"dock_management", "");
		String secret = ServiceFacade.getAppParamService().getStringValue("WECHAT_RAILWAY_SECRET", Scope.PRODUCT,
				"dock_management", "");
		String programState = ServiceFacade.getAppParamService().getStringValue("WECHAT_RAILWAY_STATE", Scope.PRODUCT,
				"dock_management", "developer");
		if (StrKit.isBlank(appId)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取失败,appId未配置", "default_module"));
		}
		if (StrKit.isBlank(secret)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取失败,secret未配置", "default_module"));
		}

		WeChatRequestVo weChatRequestVo = new WeChatRequestVo();
		weChatRequestVo.setAppId(appId);
		weChatRequestVo.setSecret(secret);
		weChatRequestVo.setState(programState);
		return weChatRequestVo;
	}

	/**
	 * 小程序获取基础配置数据
	 * 
	 * @Title getDataAuthIdAndDeptIdAndUserId
	 * @author hqj
	 * @date 2023年12月19日15:27:47
	 * @Description: 小程序获取基础配置数据
	 */
	public static String getToken() {
		// 获取小程序基础配置数据
		CachingService cachingService = ServiceFacade.getCachingService();
		String token = cachingService.getValue("weChat", "token", String.class);
		Long timeout = cachingService.getValue("weChat", "token_timeout", Long.class);
		if (StrKit.isBlank(token) || DateKit.currentSeconds() > timeout) {
			WeChatRequestVo weChatRequestVo = initWeChatRequestVo();
			if (weChatRequestVo != null) {
				String appId = weChatRequestVo.getAppId();
				String secret = weChatRequestVo.getSecret();
				if (StrKit.isBlank(appId)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("获取失败,appId未配置", "default_module"));
				}
				if (StrKit.isBlank(secret)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("获取失败,secret未配置", "default_module"));
				}
				CloseableHttpClient httpClient = HttpClientBuilder.create().build();
				Map<String, Object> params = new HashMap<>();
				params.put("appid", appId);
				params.put("secret", secret);
				params.put("grant_type", "client_credential");
				String url = handleParams("https://api.weixin.qq.com/cgi-bin/token", params);
				HttpGet httpGet = new HttpGet(url);
				CloseableHttpResponse response = null;
				try {
					response = httpClient.execute(httpGet);
					// 响应结果
					HttpEntity entity = response.getEntity();
					String s = EntityUtils.toString(entity, "UTF-8");
					HashMap hashMap = JsonKit.fromJson(s, HashMap.class);
					token = String.valueOf(hashMap.get("access_token"));
					cachingService.put("weChat", "token", token);
					Long timeOut = DateKit.currentSeconds() + 29 * 60;
					cachingService.put("weChat", "token_timeout", timeOut);
					return token;
				} catch (IOException e) {
					cachingService.clear("weChat");
					e.printStackTrace();
					throw new RuntimeException(e);
				}
			} else {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("获取失败,小程序配置数据未找到", "default_module"));
			}
		} else {
			return token;
		}

	}

	public static String getTemplateList() {
		String token = getToken();
		CloseableHttpClient httpClient = HttpClientBuilder.create().build();
		Map<String, Object> params = new HashMap<>();
		params.put("access_token", token);
		String url = handleParams("https://api.weixin.qq.com/wxaapi/newtmpl/gettemplate", params);
		HttpGet httpGet = new HttpGet(url);
		CloseableHttpResponse response = null;
		try {
			response = httpClient.execute(httpGet);
			// 响应结果
			HttpEntity entity = response.getEntity();
			String s = EntityUtils.toString(entity, "UTF-8");
			return s;
		} catch (IOException e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}


	/**
	 * map 转 URL 地址拼接
	 * 
	 * @param url
	 * @param params
	 * @return
	 */
	public static String handleParams(String url, Map<String, Object> params) {
		if (params.size() != 0) {
			Set<Map.Entry<String, Object>> entries = params.entrySet();
			String paramsString = entries.stream().map((e) -> {
				try {
					StringBuilder sb = new StringBuilder();
					sb.append(URLEncoder.encode(e.getKey(), "UTF-8"));
					sb.append("=");
					if (Objects.nonNull(e.getValue())) {
						sb.append(URLEncoder.encode(e.getValue().toString(), "UTF-8"));
					}

					return sb.toString();
				} catch (UnsupportedEncodingException var2) {
					var2.printStackTrace();
					return null;
				}
			}).collect(Collectors.joining("&"));
			return url + "?" + paramsString;
		}
		return url;
	}

	public String sendMsg(JSONObject wechatJson, String openId, String appTemplateId) throws Exception {
		WeChatRequestVo initWeChatRequestVo = initWeChatRequestVo();
		CloseableHttpClient httpClient = HttpClientBuilder.create().build();
		HttpPost httpPost = new HttpPost(
				"https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=" + getToken());
		httpPost.addHeader("ContentTyp", "application/json");
		wechatJson.put("touser", openId);
		wechatJson.put("template_id", appTemplateId);
		wechatJson.put("miniprogram_state", initWeChatRequestVo.getState());
		String appId = initWeChatRequestVo.getAppId();
		// 参数转 JSON 格式
		String json = wechatJson.toString();
		StringEntity stringEntity = new StringEntity(json, "UTF-8");
		stringEntity.setContentEncoding("UTF-8");
		httpPost.setEntity(stringEntity);
		CloseableHttpResponse response = httpClient.execute(httpPost);
		// 响应结果
		HttpEntity entity = response.getEntity();
		String resp = EntityUtils.toString(entity, "UTF-8");
		BussLogger.productInfo(this.getClass(), json);
		BussLogger.productInfo(this.getClass(), resp);
		return resp;
	}
}
