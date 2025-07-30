
package com.more.mes.base.label.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @Title 新建模板--预览等
 * @Description 新建模板--预览等
 * @ClassName SessionedReportCacheServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-27 yuqian 创建类
 */
public class SessionedReportCacheServiceImpl
{

	/**
	 * @Description: 预览模板信息
	 * @Param: session session
	 * @Param: report 预览信息
	 * @Param: type 预览类型
	 * @Return: Map 生成的html
	 * @Author: yuqian
	 * @ChangeLog: 2022-10-27 yuqian 创建方法
	 */
	public static synchronized Map<String, Object> set(String report, String scope, String type) {

		Map<String, Object> resMap = new HashMap<String, Object>();
		// 1==>report需要进行转换
		if ("1".equals(type)) {
			report = SimpleEncryptServiceImpl.decryptCodes(report);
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
		String pageHTML = headString(obj.get("pageHTML").toString(), "</div>");
		pageHTML = replaceFields(new StringBuilder(pageHTML), null, "1");
		pageOut.append(pageHTML);
		// html中的数据--div等
		JSONArray children = obj.getJSONArray("children");
		String html = "";
		Map<JSONObject, Integer> tableRepeats = new HashMap<JSONObject, Integer>();
		boolean breakable = false;
		String breakableTable = null;
		for (int i = 0;i < children.length();i++) {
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
						breakableTable = "#" + objd.getString("id");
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
				if(objd.has("html")) {
					html = replaceFields(new StringBuilder(objd.getString("html")), null, "");
				}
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

	/**
	 * @Description: 移除
	 * @Param: text 移除的数据
	 * @Param: end 要移除的数据
	 * @Return: String 移除完后的数据
	 * @Author: wzy
	 * @ChangeLog: 2021-1-26 wzy 创建方法
	 */
	private static String headString(String text, String end) {
		return text.substring(0, text.toLowerCase().indexOf(end));
	}

	/**
	 * @Description: 替换${xxx}
	 * @param string 替换完后的数据
	 * @return 返回模板内容
	 */
	public static String replaceFields(StringBuilder text, Map<String, Object> mDataMap, String pageIndex) {
		// 设当前页面编号
		// 拼出 page div的html,凡是${}，都用实际数据代替
		Pattern p = Pattern.compile("\\$\\{([^}]*)\\}");
		Matcher m = p.matcher(text);
		StringBuffer html = new StringBuffer();

		while (m.find()) {
			String expr = m.group(1);
			Object value = expr;
			if (value == null || StringUtils.isBlank(value.toString())) {
				value = "";
			}else if (value.toString().equals("pageNo")) {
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
