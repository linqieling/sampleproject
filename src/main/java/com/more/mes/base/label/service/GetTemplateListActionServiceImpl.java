
package com.more.mes.base.label.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 标签模板预览
 * @Description 标签模板预览 
 *              ID 294dac066f5f43ae89d82625fa38fec5
 * @ClassName GetTemplateListActionServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetTemplateListActionServiceImpl implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			if (dataMap == null || StringUtils.isBlank(DataUtils.getString(dataMap, "type"))) {
				return DataUtils.fail("必传参数为空");
			}
			String type = DataUtils.getString(dataMap, "type");
			if ("listTemplate".equals(type)) {
				return DataUtils.success(listTemplate(dataMap, context));
			} else if ("printLable".equals(type)) {
				Map<String, Object> map = printLable(dataMap, context);
				if (!map.get("res").toString().trim().equals("success")) {
					return (T) Result.fail(map.get("msg").toString());
				}
				return (T) Result.success(map);
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("标签模板预览失败，失败原因为：" + e.getMessage());
		}

		return null;
	}

	private Map<String, Object> printLable(Map<String, String> dataMap, ModelRequestContext context) {
		Map<String, Object> ajaxMap = new HashMap<String, Object>();
		String id = DataUtils.getString(dataMap, "dataId");
		String pageType = DataUtils.getString(dataMap, "pageType");
		List<Map<String, Object>> slist = new BussTemplateDao().getPrintLable(id, context);
		String labelcss = "";
		if (slist == null || slist.size() == 0 || slist.get(0).get("labelcss") == null) {
			ajaxMap.put("res", "error");
			ajaxMap.put("msg", "标签模板未编辑 ");
		} else {
			labelcss = slist.get(0).get("labelcss").toString();
		}
		if (StringUtils.isBlank(labelcss)) {
			ajaxMap.put("res", "error");
			ajaxMap.put("msg", "标签模板未编辑 ");
		} else {
			if (pageType.equals("more")) {
				Map<String, Object> resMap = set(labelcss, null, "2");
				// Editer: YJH | 2023/12/22 | 【36684】 【标签打印】标签模板未编辑的情况下，预期点击打印按钮后，不能记录在已打印明细中；预期点击重新打印按钮，也不能重新打印
				// 要对里面的div进行解析，div内为空就是未编辑
				if(((List<String>) resMap.get("bodyInfo")).size() >0) {
					String html = ((List<String>) resMap.get("bodyInfo")).get(0);
					Document doc = Jsoup.parse(html);
			        Element div = doc.select("div").first();
			        //进行判断
			        if (div != null) {
			           
							ajaxMap.put("styleInfo", resMap.get("styleInfo"));
							ajaxMap.put("bodyInfo", (List<String>) resMap.get("bodyInfo"));
			        } else {
			            // 没有找到div标签
						ajaxMap.put("res", "error");
						ajaxMap.put("msg", "标签模板未编辑 ");
						return ajaxMap;
			        }
				}

			}
			ajaxMap.put("res", "success");
			ajaxMap.put("labelcss", labelcss);
		}
		return ajaxMap;

	}

	/**
	 * @Description:获取模板数据
	 * @Param: labelId 模板id
	 * @return:
	 * @Author:wzy
	 * @Date: 2021-2-5
	 */
	private String listTemplate(Map<String, String> map, ModelRequestContext context) {
		List<Map<String, Object>> templateList = new BussTemplateDao().getListTemplate(context);
		// Map<String, Object> ajaxMap = new HashMap<String, Object>();
		// modelAction.setAjaxPage(modelAction.getPage());
		// CommMethod.listToEscapeJs(templateList);
		// modelAction.getAjaxPage().setDataList(templateList);
		// ajaxMap.put("templateList", templateList);
		//
		// CommMethod.mapToEscapeJs(ajaxMap);
		// modelAction.setAjaxMap(ajaxMap);
		return new JSONObject(templateList).toString();
	}

	/**
	 * @Description: 预览模板信息
	 * @Param: session session
	 * @Param: report 预览信息
	 * @Param: type 预览类型
	 * @Return: Map 生成的html
	 * @Author: wzy
	 * @ChangeLog: 2021-1-26 wzy 创建方法
	 */
	public synchronized Map<String, Object> set(String report, String scope, String type) {

		Map<String, Object> resMap = new HashMap<String, Object>();
		// 1==>report需要进行转换
		if ("1".equals(type)) {
			report = decryptCodes(report);
		}
		/*
		 * Map<String, String> cache = CACHE;// getSessionReportCache(session); String
		 * key = "sessioned" + (cache.size() + 1); cache.put(key, report);
		 */
		JSONObject obj = new JSONObject(report);
		String styleInfos = (String) obj.get("styles-global");
		String styleInfo = (String) obj.get("styles-local");
		resMap.put("styleInfo", "<style>" + styleInfos + styleInfo + "</style>");
		// 获取div
		StringBuilder pageOut = new StringBuilder(1048576);
		;
		String pageHTML = headString(obj.get("pageHTML").toString(), "</div>");
		pageHTML = replaceFields(new StringBuilder(pageHTML), null, "1");
		pageOut.append(pageHTML);
		// html中的数据--div等
		JSONArray children = obj.getJSONArray("children");
		String html = "";
		Map<JSONObject, Integer> tableRepeats = new HashMap<JSONObject, Integer>();
		boolean breakable = false;
		for (int i = 0; i < children.length(); i++) {
			JSONObject objd = children.getJSONObject(i);
			// 是否存在数据源（单据打印）
			if (objd.has("type") && objd.getString("type").equals("table") && objd.has("tableHTML")) {
				boolean hasBody = false;
				if (objd.has("dataset")) {
					hasBody = objd.has("bodyHTML");// 是否存在
				}
				// max：生成的tr行数
				int max = objd.getJSONObject("options").getInt("body-rows");
				if (hasBody) {
					boolean auto = objd.getJSONObject("options").optString("break", "").equals("auto");
					if (auto) {
						max = 1;
						breakable = true;
					}
				}
				StringBuffer tableOut = new StringBuffer();
				int repeats = tableRepeats.containsKey(objd) ? tableRepeats.get(objd).intValue() + 1 : 0;
				tableRepeats.put(objd, repeats);
				// 添加表头，移除尾缀--为了后续添加表身tr
				tableOut.append(headString(objd.get("tableHTML").toString(), "</tbody>"));
				if (objd.has("headerHTML")
						&& !(repeats > 0 && !objd.getJSONObject("options").optBoolean("header-repeat", true))) {
					tableOut.append(replaceFields(new StringBuilder(objd.getString("headerHTML")), null, "1"));
				}
				if (hasBody) {
					// 遍历生成表身
					int repeats2 = 0;
					while (hasBody && repeats2 < max) {
						String replaced = replaceFields(new StringBuilder(objd.getString("bodyHTML")), null, "1");
						tableOut.append(replaced);
						repeats2++;
					}
				} else {
					tableOut.append(objd.getString("bodyHTML"));
				}
				if (objd.has("pageFooterHTML")) {

					if (breakable) {
						tableOut.append("<tbody class='every-footer' style='display2: none'>");
						tableOut.append(replaceFields(new StringBuilder(objd.getString("pageFooterHTML")), null, ""));
						tableOut.append("</tbody>");
					} else {
						tableOut.append(replaceFields(new StringBuilder(objd.getString("pageFooterHTML")), null, ""));
					}

				}
				if (hasBody) {
					if (objd.has("footerHTML")) {
						if (breakable) {
							tableOut.append("<tbody class='last-footer' style='display2: none'>");
							tableOut.append(replaceFields(new StringBuilder(objd.getString("footerHTML")), null, ""));
							tableOut.append("</tbody>");
						} else
							tableOut.append(replaceFields(new StringBuilder(objd.getString("footerHTML")), null, ""));
					}
					tableRepeats.put(objd, -1);
				}
				// 添加</tbody>等尾缀
				tableOut.append("</tbody></table></div>");
				html = tableOut.toString();
			} else {
				html = replaceFields(new StringBuilder(objd.getString("html")), null, "");
			}
			pageOut.append(html);
		}
		pageOut.append("</div>");
		// 模板div 集合
		List<String> bodyList = new ArrayList<String>();
		bodyList.add(pageOut.toString().replaceAll("\"", "\'"));
		// String info =pageOut.toString().replaceAll("\"", "\'");
		resMap.put("bodyInfo", bodyList);

		StringBuffer out = new StringBuffer();
		// JSONObject scopedresult = null;
		// if (StringUtils.isBlank(scope)) {
		// out.append("<!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 4.01
		// Transitional//EN\">\n");
		out.append("<html>");
		out.append("<head>");//
		out.append("<META HTTP-EQUIV=\"X-UA-Compatible\" CONTENT='IE=8' />");
		out.append("<title>jatoolsPrinter打印</title>");//
		out.append("<meta http-equiv=\"Content-Type\" content=\"text/html;charset=UTF-8\">");
		out.append("<style>");
		out.append(styleInfos + styleInfo);
		out.append("</style>");
		out.append("</head>");
		out.append("<body>");
		/*
		 * } else { scopedresult = new JSONObject(); scopedresult.put("style",
		 * styleInfos+styleInfo); }
		 */
		// modelService.getFiledsBySJdbc(labelSql, null)
		out.append(bodyList.get(0));
		out.append("</body></html>");
		resMap.put("bodyInfo", bodyList);
		resMap.put("thumbInfo", out.toString().replaceAll("\\_\\_\\_\\_pageTotals\\_\\_\\_", (1 - 1) + ""));

		return resMap;
	}

	public String decryptCodes(String content) {
		// content = ""
		JSONArray chars = new JSONArray(content);
		char[] decodes = new char[chars.length()];
		String passcode = "TB1372501";
		int passLen = passcode.length();
		for (int i = 0; i < chars.length(); i++) {
			int passOffset = i % passLen;
			int calAscii = (chars.getInt(i) - passcode.charAt(passOffset));
			decodes[i] = (char) calAscii;
		}
		return new String(decodes);
	}

	/**
	 * @Description: 移除
	 * @Param: text 移除的数据
	 * @Param: end 要移除的数据
	 * @Return: String 移除完后的数据
	 * @Author: wzy
	 * @ChangeLog: 2021-1-26 wzy 创建方法
	 */
	private String headString(String text, String end) {
		return text.substring(0, text.toLowerCase().indexOf(end));
	}

	/**
	 * @Description: 替换${xxx}
	 * @param string 替换完后的数据
	 * @return 返回模板内容
	 */
	public String replaceFields(StringBuilder text, Map<String, Object> mDataMap, String pageIndex) {
		// 设当前页面编号
		// 拼出 page div的html,凡是${}，都用实际数据代替
		Pattern p = Pattern.compile("\\$\\{([^}]*)\\}");
		Matcher m = p.matcher(text);
		StringBuffer html = new StringBuffer();

		while (m.find()) {
			String expr = m.group(1);
			Object value = expr;
			if (value == null) {
				value = "";
			}
			if (value.equals("pageNo")) {
				value = pageIndex;
			}
			if (text.indexOf("jatools-coder") != -1) {
				value = String.valueOf("1234567890123");
			}
			m.appendReplacement(html, "");
			html.append(value + "");
		}
		m.appendTail(html);

		return html.toString();
	}
}
