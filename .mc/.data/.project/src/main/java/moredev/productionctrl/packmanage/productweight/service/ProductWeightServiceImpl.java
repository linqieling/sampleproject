package moredev.productionctrl.packmanage.productweight.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.mes.common.utils.print.PrintHelper;

import moredev.common.cls.ScmTempPrint;
import moredev.common.cls.command.CommandMessage;
import moredev.common.cls.command.CommandPrintMessage;
import moredev.productionctrl.packmanage.productweight.dao.ProductWeightDaoImpl;
import net.bytebuddy.asm.Advice.This;

@Service
public class ProductWeightServiceImpl extends BaseServiceImpl implements IProductWeightService {
	private static Logger logging = LoggerFactory.getLogger(This.class);
	private ProductWeightDaoImpl productWeightDaoImpl = new ProductWeightDaoImpl();
	
	@Override
	public Object productWeightCheck(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String proSn = data.optString("proSn");
		String workStationId = data.optString("workStationId");
		String workStationSn = data.optString("workStationSn");
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String msg;
		try {
			Map<String, Object> map = new HashMap<String, Object>();
			Object[] result = productWeightDaoImpl.checkSnAct(userPrincipal, proSn, workStationId, workStationSn);
			logging.info("result::" + JsonKit.toJson(result));
			if (result.length > 0 && StrKit.toString(result[7]).substring(0, 2).equals("OK")) {
				String moNumber = StrKit.toString(result[2]) ;//获取制令单SN
				if(StrKit.isNotBlank(moNumber)) {
					map = productWeightDaoImpl.getMoNumByProductSn(userPrincipal, moNumber);
					if(map!=null) {
						
						Double weight=StrKit.isNotBlank(map.get("WEIGHT"))?Double.valueOf(map.get("WEIGHT").toString()):null;
						Double weightRange=StrKit.isNotBlank(map.get("WEIGHT_RANGE"))?Double.valueOf(map.get("WEIGHT_RANGE").toString()):null;
						if(weight != null && weightRange != null) {
							double weightsUp = weight *(1 + weightRange / 100);
							double weightsDown = weight * (1 - weightRange/ 100);
							weightsUp = new BigDecimal(weightsUp).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
							weightsDown = new BigDecimal(weightsDown).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
							map.put("WEIGHTUP", weightsUp);
							map.put("WEIGHTLOW", weightsDown);
						}
						
						//zy 把map的键值转为驼峰，避免ORCL和PG差异
						Map<String, Object> tempMap;
						map = ServiceFacade.getDaoSupport().convertMapKey(map, MapKeyCaseType.UPPER);
						
						CommandMessage mMessage = new CommandMessage();
						mMessage.setReturnMessage(StrKit.toString(result[7]));
						result[7] = mMessage.getReturnMessage() + "请放置产品进行称重操作";
					}else {
						result[7] = "NG:产品属性未配置";
					}
				}
			}
			resultMap.put("map", map);
			resultMap.put("rccList", result);
		}catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.toString(), e);
			// return Result.fail(e.toString());
		}
		return Result.success(resultMap);
	}

	@Override
	@Transactional
	public Object productWeightSave(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		
		String proSn = data.optString("proSn");
		String workStationId = data.optString("workStationId");
		String workStationSn = data.optString("workStationSn");
		String moNumber = data.optString("moNumber");
		String isInout = data.optString("isInput");
		String nextGroupId = data.optString("nextGroupId");
		
		Map<String,Object> result = productWeightDaoImpl.saveSnAct(userPrincipal, proSn, workStationId, workStationSn, moNumber, isInout, nextGroupId);
		CommandMessage mMessage = new CommandMessage();
		mMessage.setExpandMessage(StrKit.toString(result.get("RES")));
		String res = mMessage.getReturnMessage();
		if(!res.startsWith("OK")) {
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),res);
		}
		List<CommandPrintMessage> msgList = mMessage.getPrintMessage();
		Map<String,Object> msgMap = new HashMap<String, Object>();
		msgMap.put("msgList", msgList);
		msgMap.put("result", result);
		return Result.success(msgMap);
	}

	@Override
	@Transactional
	public Object productWeightPrint(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JSONArray printJSONArray = data.optJSONArray("printList");
		List<Map<String,Object>> resultList = new ArrayList<Map<String,Object>>();
		PrintHelper printHelper = new PrintHelper();
		for(int i=0;i<printJSONArray.length();i++) {
			JSONObject printObject = printJSONArray.optJSONObject(i);
			String templateId = printObject.optString("template");
			String inputStr = printObject.optString("inputString");
			List<Map<String, Object>> slist = productWeightDaoImpl.getPrintLable(templateId);
			Map printMap = printHelper.getLabelDetailInfo(templateId, inputStr);
			if (printMap != null) {
				printMap.put("template", templateId);
				printMap.put("inputStr", inputStr);
				ScmTempPrint stp = new ScmTempPrint();
				Map finalPrintMap = stp.generateHtml(printMap, 1, 1);
				resultList.add(finalPrintMap);
			}
		}
		return Result.success(resultList);
	}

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
		for (int i = 0; i < children.length();i++) {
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

//		StringBuffer out = new StringBuffer();
//		// JSONObject scopedresult = null;
//		// if (StringUtils.isBlank(scope)) {
//		// out.append("<!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 4.01
//		// Transitional//EN\">\n");
//		out.append("<html>");
//		out.append("<head>");//
//		out.append("<META HTTP-EQUIV=\"X-UA-Compatible\" CONTENT='IE=8' />");
//		out.append("<title>jatoolsPrinter打印</title>");//
//		out.append("<meta http-equiv=\"Content-Type\" content=\"text/html;charset=UTF-8\">");
//		out.append("<style>");
//		out.append(styleInfos + styleInfo);
//		out.append("</style>");
//		out.append("</head>");
//		out.append("<body>");
//		/*
//		 * } else { scopedresult = new JSONObject(); scopedresult.put("style",
//		 * styleInfos+styleInfo); }
//		 */
//		// modelService.getFiledsBySJdbc(labelSql, null)
//		out.append(bodyList.get(0));
//		out.append("</body></html>");
//		resMap.put("bodyInfo", bodyList);
//		resMap.put("thumbInfo", out.toString().replaceAll("\\_\\_\\_\\_pageTotals\\_\\_\\_", (1 - 1) + ""));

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
