package com.more.mes.common.utils.tools;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.msg.MsgService;
import com.more.fw.api.msg.model.DingMessage;
import com.more.fw.api.msg.model.SendMsgResult;
import com.more.fw.api.msg.model.WebMessage;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.BeanKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.enums.WipBussEnumsContains.OrderResultEnum;

import cn.hutool.core.util.StrUtil;

public class DataUtils{
	private static final Logger log = LoggerFactory.getLogger(DataUtils.class);

	public static final String yyyyMMdd = "yyyy-MM-dd";

	public static void main(String args[]) {
		String[] fields = new String[] { "id", "name" };
		StringBuilder sb = new StringBuilder();
		sb = createInsertSql(sb, "t_table", fields, true);

//		System.out.println(list.size());
		System.out.println(NumberKit.formatPercent(0.09090909, 2));
		System.out.println(NumberKit.decimalFormat("#", 0.9090909 * 100));
	}

	/**
	 * @Description: 获取表单提交数据
	 * @Param: request
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */

	public static String getPostData(HttpServletRequest request) {
		try {
			int contentLength = request.getContentLength();
			if (contentLength < 0) {
				return null;
			}
			byte bf[] = new byte[contentLength];
			for (int i = 0; i < contentLength;) {
				int len = request.getInputStream().read(bf, i, contentLength - i);
				if (len == -1) {
					break;
				}
				i += len;
			}
			return new String(bf, "utf-8");
		} catch (Exception e) {

		}
		return "";
	}

	/**
	 * @Description: 根据键值从map获取字符串
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static String getString(Map<String, String> map, String key) {
		return map.get(key) == null ? null : map.get(key);
	}

	/**
	 * @Description: 根据键值从map获取字符串
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static String getString(Map<String, String> map, String key, String defaultValue) {
		return StrKit.isEmpty(map.get(key)) ? defaultValue : map.get(key);
	}

	/**
	 * @Description: 根据键值从object-map获取字符串
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static String getStringFormObjMap(Map<String, Object> map, String key) {
		return map.get(key) == null ? null : map.get(key).toString();
	}

	/**
	 * @Description: 根据键值从object-map获取对象
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static Object getObject(Map<String, Object> map, String key) {
		return map.get(key) == null ? null : map.get(key);
	}

	/**
	 * @Description: 根据键值从map获取int
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static int getInt(Map<String, String> map, String key) {
		String number = StrKit.isEmpty(map.get(key)) ? "0" : map.get(key);
		return NumberKit.parseInt(number);
	}

	/**
	 * @Description: 根据键值从map获取int
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static int getInt(Map<String, String> map, String key, int defaultValue) {
		String number = StrKit.isEmpty(map.get(key)) ? defaultValue + "" : map.get(key);
		return NumberKit.parseInt(number);
	}

	/**
	 * @Description: 根据键值从map获取int
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static int getMapInt(Map<String, Object> map, String key) {
		String number = map.get(key) == null ? "0" : map.get(key).toString();
		return NumberKit.parseInt(number);
	}

	/**
	 * @Description: 根据键值从map获取字符串
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static String getMapString(Map<String, Object> map, String key) {
		return map.get(key) == null ? "" : map.get(key).toString();
	}

	/**
	 * @Description: 根据键值从map获取int
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static int getIntFormObjMap(Map<String, Object> map, String key) {
		String number = map.get(key) == null ? "0" : map.get(key).toString();
		return NumberKit.parseInt(number);
	}

	/**
	 * @Description: 返回成功json
	 * @Param: msg
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static <T> T success(String msg) {
		String result = "{\"code\":\"200\",\"msg\":\"" + msg + "\"}";
		return (T) result;
	}

	/**
	 * @Description: 返回失败json
	 * @Param: msg
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static <T> T fail(String msg) {
		String result = "{\"code\":\"405\",\"msg\":\"" + msg + "\"}";
		return (T) result;
	}

	/**
	 * @Description: 返回成功json,返回列表数据
	 * @Param: list
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static <T> T CommonData(List<Map<String, Object>> list) {
		Map<String, Object> data = new HashMap<String, Object>();
		data.put("code", "200");
		data.put("msg", "");
		data.put("data", list);
		String result = "";
		try {
			result = JsonKit.toJson(data);
			return (T) result;
		} catch (Exception ex) {
			return fail("返回数据转换错误");
		}

	}

	/**
	 * @Description: 返回成功json，返回对象
	 * @Param: list
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static <T> T CommonData(Map<String, Object> obj) {
		Map<String, Object> data = new HashMap<String, Object>();
		data.put("code", "200");
		data.put("msg", "");
		data.put("data", obj);
		String result = "";
		try {
			result = JsonKit.toJson(data);
			return (T) result;
		} catch (Exception ex) {
			return fail("返回数据转换错误");
		}

	}

	/**
	 * @Description: 格式化日期
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static String formatDate(String str) {
		String strDate = "";
		try {
			if (!StrKit.isBlank(str)) {
				Date date = DateKit.parse(str);
				strDate = DateKit.format(date, "yyyy-MM-dd HH:mm:ss");
			}
		} catch (Exception ex) {

		}

		return strDate;
	}

	public static void SendWebMessage(String title, String content, String uid) {
		MsgService msgService = ServiceFacade.getMsgService();
		List<String> receiverIds = new ArrayList<String>();
		receiverIds.add(uid);
		WebMessage webMessage = new WebMessage();
		webMessage.setType(2);
		webMessage.setReceiverType(3);
		webMessage.setContent(content);
		webMessage.setTitle(title);
		webMessage.setReceiverIds(receiverIds);
		msgService.sendWebMsg(webMessage);
	}

	public static <T> T SendDingMessage(String code, String uid, Map<String, Object> param) {
		// 发送钉钉
		DingMessage message = new DingMessage();
		MsgService msgService = ServiceFacade.getMsgService();
		List<String> listUserIds = new ArrayList<>();
		// MC平台用户ID
		listUserIds.add(uid);
		// 模版替换参数
		message.setParam(param);
		// 平台模版ID
		message.setCode(code);
		message.setUserIds(listUserIds);

		try {
			log.info("{}本次提交数据{}", uid, JsonKit.toJson(message));
			SendMsgResult sendMsgResult = msgService.sendDing(message);
			log.info("{}本次返回数据{}", uid, JsonKit.toJson(sendMsgResult));
			return (T) Result.success("发送成功", sendMsgResult.getFailList());
		} catch (Exception e) {
			log.error(uid + "发送异常", e);
			return (T) Result.fail("发送异常", e.getMessage());
		}
	}

	/**
	 * @Description: 创建插入查询语句
	 * @Param: sb
	 * @Return: StringBuilder
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static StringBuilder createInsertSql(StringBuilder sb, String tableName, String[] fields,
			boolean insertBaseFields) {
		if (sb == null) {
			sb = new StringBuilder();
		}
		sb.setLength(0);
		List<String> list = new ArrayList<String>();
		for (int i = 0; i < fields.length; i++) {
			list.add(fields[i]);
		}
		if (insertBaseFields) {
			list.add("DATA_AUTH");
			list.add("CREATE_USER");
			list.add("CREATE_TIME");
		}
		sb.append("insert into " + tableName + " (");
		for (int i = 0; i < list.size(); i++) {
			if (i == 0) {
				sb.append(list.get(i));
			} else {
				sb.append("," + list.get(i));
			}
		}
		sb.append(") values (");
		for (int i = 0; i < list.size(); i++) {
			if (i == 0) {
				sb.append("?");
			} else {
				sb.append(",?");
			}
		}
		sb.append(")");
		return sb;
	}

	/**
	 * 自定义查询列表时插入的数据
	 * 
	 * @param whereType 字段比较方式 例如 =、like、<等
	 * @param values    比较的值
	 * @ChangeLog: 2022-3-21 yuqian 创建方法
	 * @return
	 */
	public static String getWhereCase(String whereType, Object values) {
		String whereCase = "";
		switch (whereType) {
		case "like":
			whereCase = " like '%" + values + "%'";
			break;
		case "<=":
			whereCase = " <= '" + values + "'";
			break;
		case "left_like":
			whereCase = " like '%" + values + "'";
			break;
		case ">=":
			whereCase = " >= '" + values + "'";
			break;
		case "right_like":
			whereCase = " like '" + values + "%'";
			break;
		case ">":
			whereCase = " > '" + values + "'";
			break;
		case "<":
			whereCase = " < '" + values + "'";
			break;
		case "=":
			whereCase = " = '" + values + "'";
			break;
		case "<>":
			whereCase = " != '" + values + "'";
			break;
		case "in":
			if (values instanceof ArrayList) {
				List<String> list = (List<String>) values;
				String join = StringUtils.join(list, "','");
				whereCase = " in ('" + join + "')";
			} else if (values.getClass().isArray()) {
				List<String> list = Arrays.asList((String[]) values);
				String join = StringUtils.join(list, "','");
				whereCase = " in ('" + join + "')";
			} else {
				whereCase = " in ('')";
			}

			break;
		}
		return whereCase;
	}

	/**
	 * 自定义查询列表时插入的数据
	 * 
	 * @param whereType 字段比较方式 例如 =、like、<等
	 * @param values    比较的值
	 * @ChangeLog: 2022-3-21 yuqian 创建方法
	 * @return
	 */
	public static String getWhereCaseByMap(WhereDto whereDto, Map<String, Object> paramMap) {
		String whereCase = "";
		String searchCol = whereDto.getPageSearchColNo();
		String whereType = whereDto.getPageSearchCom();
		Object values = whereDto.getPageSearchValue();
		String repStr = ":" + searchCol;
		switch (whereType) {
		case "like":
			whereCase = " like " + repStr;
			values = "%" + values + "%";
			break;
		case "<=":
			whereCase = " <= " + repStr;
			break;
		case "left_like":
			whereCase = " like " + repStr;
			values = "%" + values;
			break;
		case ">=":
			whereCase = " >= " + repStr;
			break;
		case "right_like":
			whereCase = " like " + repStr;
			values = values + "%";
			break;
		case ">":
			whereCase = " > " + repStr;
			break;
		case "<":
			whereCase = " < " + repStr;
			break;
		case "=":
			whereCase = " = " + repStr;
			break;
		case "<>":
			whereCase = " != " + repStr;
			break;
		case "in":
		case "not in":
			if (values.getClass().isArray() || values instanceof ArrayList) {
				List<Object> list = new ArrayList<Object>();
				if (values.getClass().isArray()) {
					Object[] arr = (Object[]) values;
					for (Object i : arr) {
						if (i instanceof String) {
							list.add(i);
						}
					}
					values = list;
				} else {
					list = (List<Object>) values;
				}
				if (CollectionUtils.isEmpty(list)) {
					whereCase = " " + whereType + " ('')";
				} else {
					whereCase = " " + whereType + " (" + repStr + ")";
				}
			} else {
				whereCase = " " + whereType + " ('')";
			}

			break;
		}
		paramMap.put(searchCol, values);
		return whereCase;
	}

	/**
	 * 自定义查询分页列表返回给前端的数据(分页)
	 * 
	 * @param pagingResult 查询的参数
	 * @ChangeLog: 2022-3-21 yuqian 创建方法
	 * @return
	 */
	public static String resultPage(PagingResult pagingResult, List<Map<String, Object>> list,
			Map<String, Object> map) {
		JSONObject jsonObject = new JSONObject();
		Map<String, Object> mapUiTxt = new HashMap<String, Object>();
		mapUiTxt.put("uiTxt", pagingResult.getItems());
		if (list != null && list.size() > 0) {
			jsonObject.put("title", list);
		}
		if (map != null) {
			jsonObject.put("dataSource", map);
		}
		jsonObject.put("data", mapUiTxt);
		jsonObject.put("page", new JSONObject(pagingResult));
		Map<String, Object> data = new HashMap<String, Object>();
		data.put("code", "200");
		data.put("msg", "");
		data.put("data", jsonObject);
		return new JSONObject(data).toString();
	}

	/**
	 * 自定义查询列表返回给前端的数据(不分页)
	 * 
	 * @param <T>
	 * 
	 * @param titleList 数据表头
	 * @param dataList  数据列表
	 * 
	 * @ChangeLog: 2022-3-21 zhoujun 创建方法
	 * @return
	 */
	public static <T> Map<String, Object> resultList(String[] titleHeader, String[] titleField, List<T> dataList) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		for (int i = 0; i < titleHeader.length; i++) {
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("headerName", titleHeader[i]);
			map.put("field", titleField[i]);
			listMap.add(map);
		}
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("title", listMap);
		map.put("dataList", dataList);
		map.put("code", "200");
		map.put("mes", "");
		return map;
	}

	/**
	 * 自定义查询列表返回给APP前端的数据(分页列表)
	 * 
	 * @param <T>
	 * 
	 * 
	 * @ChangeLog: 2022-6-29 zhoujun 创建方法
	 * @return
	 */
	public static <T> List<Map<String, Object>> resultList(List<T> resultList, BigDecimal index) {
		List<Map<String, Object>> resultMapList = new ArrayList<Map<String, Object>>();
		if (CollectionUtils.isEmpty(resultList)) {
			return resultMapList;
		}

		for (int i = 0; i < resultList.size(); i++) {
			Object object = resultList.get(i);

			Map<String, Object> beanToMap = BeanKit.beanToMap(object);
			beanToMap.put("index", index.intValue() + i);
			resultMapList.add(beanToMap);
		}
		return resultMapList;
	}

	/**
	 * 组装批量查询 id
	 * 
	 * @param strArray id数组
	 * @ChangeLog: 2022-3-23 yuqian 创建方法
	 * @return
	 */
	public static String getString(String[] strArray) {
		if (strArray == null || strArray.length == 0) {
			return "";
		}
		// 如果只有一个，则直接返回第一个字符串
		if (strArray.length == 1) {
			return "'" + strArray[0] + "'";
		}
		String ids = "";
		for (int i = 0; i < strArray.length; i++) {
			ids += "'" + strArray[i] + "',";
		}
		return ids.substring(0, ids.lastIndexOf(","));
	}

	/**
	 * @Description: 前端参数接收与转译(不分页)
	 * @Param: context 前端参数集合
	 * @Return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-12 yuqian 创建方法
	 */
	public static Map<String, String> getDataByWeb(ModelRequestContext context) {
		Map<String, String> map = new HashMap<String, String>();
		try {
			// 获取前端传的数据 JSON格式
			String parStr = context.getRequestPostData(context.getRequest());
			if (StrUtil.isBlank(parStr)) {
				log.error("参数为空");
				return map;
			}
			// json格式转map
			map = JsonKit.jsonToMap(parStr, String.class, String.class);
			if (map == null || map.size() == 0) {
				log.error("参数为空");
				return map;
			}
			if (DataUtils.getString(map, "dataAuth") == null) {
				map.put("dataAuth", context.getUserPrincipal().getDataAuth());
			}
			map.put("userId", context.getUserPrincipal().getUserId());
			return map;
		} catch (Exception e) {
			e.printStackTrace();
			return map;
		}
	}

	/**
	 * @Description: 前端参数接收与转译(分页)
	 * @Param: context 前端参数集合
	 * @Return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-12 yuqian 创建方法
	 */
	public static Map<String, Object> getDataByWebPage(ModelRequestContext context) {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			HttpServletRequest request = context.getRequest();
			CommModelService commModelService = context.getCommModelService();
			// 前端的查询条件对象
			CommSearchDto commSearchDto = commModelService.getCommSearch(request);
			// 查询条件
			List<WhereDto> list = commSearchDto.getSearchParaList();
			// 分页对象
			McPager page = commSearchDto.getMcPager();
			map.put("list", list);
			map.put("page", page);
			return map;
		} catch (Exception e) {
			e.printStackTrace();
			return map;
		}
	}

	/**
	 * @Description: 前端参数接收与转译(新增数据)
	 * @Param: context 前端参数集合
	 * @Return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-12 yuqian 创建方法
	 */
	public static Map<String, Object> getAddData(ModelRequestContext context) {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			// 获取前端传的数据 JSON格式
			String parStr = context.getRequestPostData(context.getRequest());
			// 组织机构
			String dataAuth = context.getUserPrincipal().getDataAuth();
			if (StringUtils.isBlank(parStr)) {
				return DataUtils.fail("参数缺失");
			}
			// json格式转map
			map = JsonKit.jsonToMap(parStr, String.class, Object.class);
			if (map.get("formData") != null) {
				Map<String, Object> formData = (Map<String, Object>) map.get("formData");
				if (formData.get("dataAuth") == null) {
					formData.put("dataAuth", dataAuth);
				}
				formData.put("userId", context.getUserPrincipal().getUserId());
			}
			return map;
		} catch (Exception e) {
			e.printStackTrace();
			return map;
		}
	}

	/**
	 * 校验指令返回格式是否符合 （必须以OK/NG开头）
	 * 
	 * @param res
	 * @return
	 */
	public static String validOrderResultString(String res) throws Exception {
		if (StringUtils.isBlank(res)) {
			throw new Exception("调用指令返回信息异常，信息为空");
		}
		String trim = res.trim();
		List<String> orderResultCodes = OrderResultEnum.getOrderResultCodes();

		if (trim.length() < 2) {
			throw new Exception("调用指令返回信息异常，信息长度不足");
		}

		String substring = trim.substring(0, 2);
		if (!orderResultCodes.contains(substring)) {
			throw new Exception("调用指令返回信息【" + trim + "】异常，信息必须以OK/NG开头");
		}
		return substring;
	}

	/**
	 * @Description: 根据键值从object-map获取字符串
	 * @Param: map
	 * @Param: key
	 * @Return: String
	 * @Author: admin
	 * @ChangeLog: 2021-11-30 admin 创建方法
	 */
	public static Object getObjectFormObjMap(Map<Integer, Object> map, Integer key) {
		if (map.get(key) == null || map.get(key).toString().trim().equals("")) {
			return null;
		}
		return map.get(key);
	}
	
	/**
	 * @Description: 组装查询条件
	 * @param name
	 * @param value
	 * @return
	 */
	public WhereDto getWhereDto(String name,String value) {
		if(StringUtils.isNotBlank(name)) {
			WhereDto whereDto = new WhereDto();
			whereDto.setPageSearchColNo(value);
			whereDto.setPageSearchCom("=");
			whereDto.setPageSearchValue(name);
			return whereDto;
		}
		return null;
	}
	
	
	/**
	 * 自定义查询列表返回给APP前端的数据(分页列表)
	 * 
	 * @param <T>
	 * 
	 * 
	 * @ChangeLog: 2022-6-30 yuqian 创建方法
	 * @return
	 */
	public static <T> Map<String, Object> resultListAndCount(Map<String, Object> map, BigDecimal index) {
		Map<String, Object> result = new HashMap<String, Object>();
		List<Map<String, Object>> resultMapList = new ArrayList<Map<String, Object>>();
		List<T> resultList = (List<T>) map.get("list");
		result.put("size", map.get("size"));
		if (CollectionUtils.isEmpty(resultList)) {
			result.put("list", resultMapList);
			return result;
		}

		for (int i = 0; i < resultList.size(); i++) {
			Object object = resultList.get(i);

			Map<String, Object> beanToMap = BeanKit.beanToMap(object);
			beanToMap.put("index", index.intValue() + i);
			resultMapList.add(beanToMap);
		}
		result.put("list", resultMapList);
		return result;
	}
	
	/**
	 * @Description: APP前端参数接收与转译
	 * @Param: context 前端参数集合
	 * @Return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-7-4 yuqian 创建方法
	 */
	public static Map<String, Object> AppGetAddData(IHttpServiceContext context) {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			// 获取前端传的数据 JSON格式
			String strJson = context.parseRequestBodyAsJson();
			if (StringUtils.isBlank(strJson)) {
				map.put("msg", "参数缺失");
				return map;
			}
			// json格式转map
			map = JsonKit.jsonToMap(strJson, String.class, Object.class);
			// 组织机构
			String dataAuth = DataUtils.getMapString(map, "dataAuth");
			if (StringUtils.isBlank(dataAuth)) {
				map = new HashMap<String, Object>();
				map.put("msg", "未指定组织机构");
				return map;
			}
			return map;
		} catch (Exception e) {
			e.printStackTrace();
			return map;
		}
	}
}