package moredev.common.cls;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang.math.NumberUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.more.fw.common.tools.StrKit;
import com.sun.deploy.net.URLEncoder;

public class ScmTempPrint{
	private String rotateStyle;
	// 获取当前循环的集合下标
	private int maxSize = 0;
	// 获取上次的合计数
	private int maxSumCount = 0;
	// 合计数 
	private int maxSizeCount = 0;
	//
	private double rulerlWidth=1.0;
	public Map<String, Object> generateHtml(Map<String, Object> map, int sheet, int diskNum) {
		return generateHtml(map, sheet, diskNum,"1");
	}
	
	@SuppressWarnings("rawtypes")
	public Map<String, Object> generateHtml(Map<String, Object> map, int sheet, int diskNum,String systemType) {

		// 获取模板
		Map mMainInfo = (Map) map.get("labelData");
		
	      JSONObject object = new JSONObject(mMainInfo.get("LABELCSS").toString());
		// 模板样式
		StringBuilder styleInfo = new StringBuilder(1048576);
		// 模板div
		StringBuilder bodyout = new StringBuilder(1048576);
		// 模板div 集合
		List<String> bodyList = new ArrayList<String>();
		// 返回数据
		Map<String, Object> resMap = new HashMap<String, Object>();
		// div id索引
		int pageIndex = 1;
		// 每次打印张数
		int printSheet = 200;
		// 打印总数
		int num = 1;
		
		
		//尺子宽度
		rulerlWidth = StrKit.isBlank(mMainInfo.get("rulerl_width").toString()) ? 1.0
				: Double.valueOf(mMainInfo.get("rulerl_width").toString());
		// 页面宽度
		BigDecimal tempPageWidth = new BigDecimal(mMainInfo.get("label_width").toString());// (BigDecimal)mMainInfo.get("label_width");
		int pageWidth =StrKit.isBlank(mMainInfo.get("label_width").toString()) ? 0
				: tempPageWidth.intValue();
		// 页面高度
		BigDecimal tempPageheight = new BigDecimal(mMainInfo.get("label_length").toString());// (BigDecimal)mMainInfo.get("label_length");
		int pageheight = StrKit.isBlank(mMainInfo.get("label_length").toString()) ? 0
				: tempPageheight.intValue();
		// 标签宽度
		BigDecimal tempLabWidth =new BigDecimal(mMainInfo.get("l_width").toString());// (BigDecimal)mMainInfo.get("l_width");
		int labWidth = StrKit.isBlank(mMainInfo.get("l_width").toString()) ? 0
				: tempLabWidth.intValue();

		// 标签高度
		BigDecimal tempLabHeight =new BigDecimal(mMainInfo.get("l_length").toString());// (BigDecimal)mMainInfo.get("l_length");
		int labHeight = StrKit.isBlank(mMainInfo.get("l_length").toString()) ? 0
				: tempLabHeight.intValue();

		// 一张纸张有几行
		BigDecimal tempRowQty =new BigDecimal(mMainInfo.get("label_row").toString());// (BigDecimal)mMainInfo.get("label_row");
		int rowQty = StrKit.isBlank(mMainInfo.get("label_row").toString()) ? 1
				: tempRowQty.intValue();
		rowQty = 0 == rowQty ? 1 : rowQty;
		// 每行有几列
		BigDecimal tempColQty = new BigDecimal(mMainInfo.get("label_col").toString());// (BigDecimal)mMainInfo.get("label_col");
		int colQty = StrKit.isBlank(mMainInfo.get("label_col").toString()) ? 1
				: tempColQty.intValue();
		colQty = 0 == colQty ? 1 : colQty;
		// 垂直间距
		BigDecimal tempColSpace =new BigDecimal(mMainInfo.get("vertical_spacing").toString());//  (BigDecimal)mMainInfo.get("vertical_spacing");
		int colSpace = StrKit.isBlank(mMainInfo.get("vertical_spacing").toString()) ? 0
				: tempColSpace.intValue();
		// 水平间距
		BigDecimal tempRowSpace =new BigDecimal(mMainInfo.get("horizontal_spacing").toString());// (BigDecimal)mMainInfo.get("horizontal_spacing");
		int rowSpace = StrKit.isBlank(mMainInfo.get("horizontal_spacing").toString()) ? 0
				: tempRowSpace.intValue();
		//是否旋转
		
		String rotateType = StrKit.isBlank((String)mMainInfo.get("rotate_type")) ? "0"
				: StrKit.toString(mMainInfo.get("rotate_type"));
		// 行html
		StringBuilder rowHtml = new StringBuilder(1048576);
		// 列html
		StringBuilder colHtml = new StringBuilder(1048576);
		try {
			// 获取模版需要打印的数据
			List<Map<String, Object>> mDataList = (List<Map<String, Object>>) map.get("resultList");
			// 子集数据源
			List<Map<String, Object>> subList = (List<Map<String, Object>>) map.get("subList");
			// 单个子集数据源
			Map<String, Object> subMap = new HashMap<String, Object>();
			// 存在多行时
			if (rowQty > 0 && StrKit.toString(mMainInfo.get("DOC_FLAG")).equals("N")) {
				rowHtml.append("<div style='height:" + convert(labHeight,systemType)  + "width:" + convert(pageWidth,systemType)
						+ "position: relative;float:left;margin-top:" + convert(colSpace,systemType)  + "'class='jp-row'> ");
			}
			
			// -webkit-transform: rotate(-90deg);
			// -moz-transform: rotate(-90deg);
			// filter: progid:DXImageTransform.Microsoft.BasicImage(rotation=3);
			// 存在多列时
			if (colQty > 0 && StrKit.toString(mMainInfo.get("DOC_FLAG")).equals("N")) {
				colHtml.append("<div style='height:" + convert(labHeight,systemType)  + "width:" +convert(labWidth,systemType)
						+ "position: relative;float:left;margin-left:" + convert(rowSpace,systemType) + "' class='jp-col'> ");
			}
			// 如果没有传入打印张数，取默认打印张数
			if (sheet > 0) {
				printSheet = sheet;
			}
			// 如果没有传入打印总数，取默认打印总数
			if (null != mDataList && mDataList.size() > 0) {
				num = mDataList.size();
			}

			// 是否旋转 0--》纵向，1--》横向
			int paperWidth;
			int paperHeight;
//			rotateType = "0";
			if (rotateType.equals("1")) {
				rotateStyle = "transform-origin: left 0px;transform: rotate(90deg);left:" + convert(labHeight,systemType);
				paperWidth = pageheight;
				paperHeight = pageWidth;
			} else {
				rotateStyle = "";
				paperWidth = pageWidth;
				paperHeight = pageheight;
			}

			// 赋予style
			styleInfo.append("<style>");
			styleInfo.append(buildStyle(object));
			styleInfo.append("</style>");
			resMap.put("styleInfo", styleInfo.toString());
			resMap.put("paperWidth", paperWidth);
			resMap.put("paperHeight", paperHeight);
			// 获取div
			String pageHTML = headString(object.getString("pageHTML"), "</div>");
			// 在打印时替换宽度为页面宽度
			String replaceStr = pageHTML.substring(pageHTML.lastIndexOf("width:"));
			replaceStr = replaceStr.substring(0, replaceStr.indexOf(";")+1);
			pageHTML = pageHTML.replace(replaceStr, "width:" + convert(paperWidth,systemType));
			// 替换高度为页面高度
			replaceStr = pageHTML.substring(pageHTML.lastIndexOf("height:"));
			replaceStr = replaceStr.substring(0, replaceStr.indexOf(";")+1);
			pageHTML = pageHTML.replace(replaceStr, "height:" + convert(paperHeight,systemType));

			// 获取div下数据
			JSONArray children = (JSONArray) object.get("children");
			// 模板打印内容（一份模板的内容）
			StringBuilder pageOut = new StringBuilder(1048576); // 10 8/2
			// 按每多少张打印的打印次数 2 10 2 2 2
			int batch = (num) % (printSheet * rowQty * colQty) == 0 ? (num / printSheet / rowQty / colQty)
					: (num / printSheet / rowQty / colQty + 1);

			// 按每多少张打印的开始数
			int start = 0;
			// 按每多少张打印的结束数 //0-8 / 8-10
			int end = 0;
			// 分批次打印
			int printNum = num;
			int printCount = 0;// 获取集合数据
			int labCount = 0;// 获取标签集合数据
			for (int i = 1; i <= batch; i++) {
				end = (i * printSheet * rowQty * colQty) > num ? num : (i * printSheet * rowQty * colQty);
				start = (i - 1) * printSheet * rowQty * colQty;

				int maxCout = rowQty * colQty;// 一张纸打几张标签 4 2

				boolean breakable = false;
				String breakableTable = null;
				Map<JSONObject, Integer> tableRepeats = new HashMap<JSONObject, Integer>();
				boolean continueCurrent = true;
				for (; start < end; start += maxCout) {// 每次打印的总数 ：每次打印 6 张标签 有两行两列 打印两张 4 8
					int count = printNum >= maxCout ? maxCout : printNum;// 计算每次纸张打印标签的总数
					// 拼接模板打印内容（一张纸张的内容）
					pageOut.setLength(0);
					pageOut.append(replaceFields(new StringBuilder(pageHTML), null, null, 0, pageIndex + ""));
					while (continueCurrent) {
						boolean hasRepeatedTable = false;
						// 拼接模板打印内容（一张纸张的内容）
						if (StrKit.toString(mMainInfo.get("DOC_FLAG")).equals("Y")) {
							pageOut = new StringBuilder(1048576);
							pageOut.append(replaceFields(new StringBuilder(pageHTML), null, null, 0, pageIndex + ""));
						}

						//
						int endBreak = 0;
						// 遍历行数
						labe: for (int j = 0; j < rowQty; j++) {
							// 遍历列数
							if (j == 0) {

								pageOut.append("<div style='height:" + convert(labHeight,systemType) + "width:" + convert(pageWidth,systemType)
										+ "margin-top:" + convert(0, systemType)
										+ "position: relative;float:left;'class='jp-row'> ");

							} else {

								pageOut.append(rowHtml);

							}
							
							for (int k = 0; k < colQty; k++) {
								if (endBreak == count) {
									pageOut.append("</div>");
									break labe;
								}
								if (k == 0) {

									pageOut.append("<div style='height:" + convert(labHeight,systemType) + "width:" + convert(labWidth,systemType)

											+ "position: relative;float:left;'class='jp-col'> ");

								} else {

									pageOut.append(colHtml);

								}
								int t = 0;
								for (Object objChildren : children) {
									
									t += 1;
									String html;
								    JSONObject obj = new JSONObject(objChildren.toString());
								      boolean sss=StrKit.isBlank(obj.getString("type"));
								      boolean sss2=obj.has("tableHTML");
									// 是否存在数据源（单据打印）
									if (obj.getString("type").equals("table") && obj.has("tableHTML")) {
										boolean hasBody = false;
										if (obj.has("dataset")) {
											hasBody = obj.has("bodyHTML");// 是否存在
										}
										//dataset
										String dataset = obj.getString("dataset");
										// max：生成的tr行数
										int max = obj.getJSONObject("options").getInt("body-rows");
										if (null != subList && subList.size() > 0) {
											//2021-3-9 WZY 调整可以有多个子集数据源
											for (int k2 = 0; k2 < subList.size(); k2++) {
												Map<String, Object> inMap = subList.get(k2);
												if(subList.get(k2).containsKey(dataset)) {
													subMap = subList.get(k2);
													if (!subMap.containsKey("maxSizeCount")) {
														subMap.put("maxSizeCount", 0);
													}
													if (!subMap.containsKey("maxSize")) {
														subMap.put("maxSize", 0);
													}
													if (!subMap.containsKey("maxSumCount")) {
														subMap.put("maxSumCount", 0);
													}
													if (!subMap.containsKey("footerFlag")) {
														subMap.put("footerFlag", false);
													}
													
													maxSizeCount=(int) subMap.get("maxSizeCount");
													maxSize=(int)subMap.get("maxSize");
													maxSumCount=(int)subMap.get("maxSumCount");
													break;
												}
											}
											
										}
										if (hasBody) {
											boolean auto = obj.getJSONObject("options").optString("break", "")
													.equals("auto");
											if (auto) {
												if (null != subMap && subMap.size() > 0) {
													max = Integer.valueOf((String)subMap.get("maxCount"));
													if (!(boolean)subMap.get("footerFlag")) {
														breakable = true;
													}else {
														breakable = false;
													}
													breakableTable = "#" + obj.getString("id");
												}
											}

										}
										hasRepeatedTable = true;
										StringBuffer tableOut = new StringBuffer();
										int repeats = tableRepeats.containsKey(obj)
												? tableRepeats.get(obj).intValue() + 1
												: 0;
										tableRepeats.put(obj, repeats);
										// dataset = null;
										// 添加表头，移除尾缀--为了后续添加表身tr
										tableOut.append(headString(obj.get("tableHTML").toString(), "</tbody>"));
										if (obj.has("headerHTML") && !(repeats > 0
												&& !obj.getJSONObject("options").optBoolean("header-repeat", true))) {
											tableOut.append(
													replaceFields(new StringBuilder(obj.getString("headerHTML")), null,
															null, 0, "1"));
										}
										Map<String, Object> mMap = new HashMap<String, Object>();
										if (null != mDataList && mDataList.size() > 0) {
											mMap = mDataList.get(printCount);
										}
										if (hasBody) {
											// 遍历生成表身
											int repeats2 = 0;

											while (hasBody && repeats2 < max) {
												String replaced = replaceFields(
														new StringBuilder(obj.getString("bodyHTML")), mMap, subMap,
														repeats2, "1");
												tableOut.append(replaced);
												repeats2++;
												maxSizeCount++;
											}
										} else {
											tableOut.append(obj.getString("bodyHTML"));
										}
										if (obj.has("pageFooterHTML") &&!(boolean)subMap.get("footerFlag")) {
											
											if (breakable) {
												tableOut.append("<tbody class='every-footer' style='display2: none'>");
												tableOut.append(sumReplaceFields(
														new StringBuilder(obj.getString("pageFooterHTML")), mMap,
														subMap, 0, "1", "pageFooterHTML"));
												tableOut.append("</tbody>");
											} else {
												tableOut.append(sumReplaceFields(
														new StringBuilder(obj.getString("pageFooterHTML")), mMap,
														subMap, 0, "1", "pageFooterHTML"));
											}
										}
										if (hasBody) {
											if (isEof(subMap)) {
												//
												if (obj.has("footerHTML") && subMap.containsKey("footerFlag") &&!(boolean)subMap.get("footerFlag")) {
													if (breakable) {
														tableOut.append(
																"<tbody class='last-footer' style='display2: none'>");
														tableOut.append(sumReplaceFields(
																new StringBuilder(obj.getString("footerHTML")), mMap,
																subMap, 0, "1", "footerHTML"));
														tableOut.append("</tbody>");
													} else
														tableOut.append(sumReplaceFields(
																new StringBuilder(obj.getString("footerHTML")), mMap,
																subMap, 0, "1", "footerHTML"));
												}
												tableRepeats.put(obj, -1);
												subMap.put("footerFlag", true);
												continueCurrent =checkContinue(subList);
												 //false;
											}
										}
										// 添加</tbody>等尾缀
										tableOut.append("</tbody></table></div>");
										html = tableOut.toString();
										pageOut.append(html);
									} else {
										Map<String, Object> mMap = new HashMap<String, Object>();
										if (null != mDataList && mDataList.size() > 0) {
											if (StrKit.toString(mMainInfo.get("DOC_FLAG")).equals("Y")) {
												mMap = mDataList.get(printCount);
											} else {
												mMap = mDataList.get(labCount);
											}
										}
										html = replaceFields(new StringBuilder(obj.getString("html")), mMap, null, 0,
												"");
										pageOut.append(html);
									}
								}

								pageOut.append("</div>");
								endBreak++;
								labCount++;
							}
							pageOut.append("</div>");
						}
						pageOut.append("</div>");
						bodyout.append(pageOut.toString().replaceAll("\"", "\'"));
						pageIndex++;
						if (breakable) {
							pageHTML = pageHTML.replace("jp-page",
									"jp-page breakable\" break-window=\"" + breakableTable);
						}
						if (!hasRepeatedTable) {
							break;
						}

					}
					printCount++;
					printNum = printNum - maxCout;
				}

				bodyList.add(bodyout.toString().replaceAll("\\_\\_\\_\\_pageTotals\\_\\_\\_", (pageIndex - 1) + ""));
				bodyout.setLength(0);
				pageIndex = 1;

			}
			pageOut.setLength(0);
		} catch (Exception e) {
			throw e;
//			throw new BussException(CommMethod.getText("打印生成html失败"), e);
		}
		styleInfo.setLength(0);
		rowHtml.setLength(0);
		colHtml.setLength(0);

		resMap.put("bodyInfo", bodyList);
		return resMap;
	}

	/**
	 * @Description: 获取style样式
	 * @param object 模板样式
	 * @return 返回style样式
	 */
	public String buildStyle(JSONObject object) {
		StringBuffer tmp = new StringBuffer();
		tmp.append("SCOPE .jp-page{position:relative;box-sizing:border-box;}");
		tmp.append(
				"SCOPE .jp-page td{padding:0;white-space: nowrap;border2:#ECE9D8 1px solid;font-family:Arial sans;font-size:12px;text-align:center;overflow:hidden;}");
		tmp.append("SCOPE .jp-no-border td{border-right:transparent 1px solid;border-bottom:transparent 1px solid;}");
		tmp.append("SCOPE .jp-black-border td{border-right:black 1px solid;border-bottom:black 1px solid;}");
		tmp.append("SCOPE .jp-black-border table{border-left:black 1px solid;border-top:black 1px solid;}");
		tmp.append("SCOPE .jp-text,SCOPE .jp-label{font-size2:12px;white-space:nowrap}");
		// [ EXTLOGO
		tmp.append(
				"SCOPE .jp-logo,SCOPE .jp-text,SCOPE .jp-label,SCOPE .jp-html,SCOPE .jp-image,SCOPE .jp-barcode{position:absolute;overflow:hidden}");//
		// ] EXTLOGO
		tmp.append(
				"SCOPE .jp-registration-mark,SCOPE .jp-text,SCOPE .jp-label,SCOPE .jp-html,SCOPE .jp-image,SCOPE .jp-barcode{position:absolute;overflow:hidden}");//
		tmp.append("SCOPE .jp-line-horz,SCOPE .jp-line-vert,SCOPE .jp-table,SCOPE .jp-shape{position:absolute;}");//
		tmp.append("SCOPE .jp-label,SCOPE .jp-text,SCOPE .jp-table{font-family:微软雅黑;font-size:12px;}");
		tmp.append("SCOPE .jp-table{min-width:1px;min-height:1px;}");
		tmp.append("SCOPE .jp-table table{border-collapse:collapse;table-layout: fixed}");
		tmp.append(
				"SCOPE .jp-auto-stretch,SCOPE .jp-barcode object,.jp-barcode img,SCOPE .jp-barcode embed,SCOPE svg{width: 100%; height: 100%;}");//
		tmp.append("SCOPE .jp-paper-background{position:absolute;width:100%;height:100%;}");//
		tmp.append("SCOPE .jp-col{" + rotateStyle + "}");
		tmp.append(object.getString("styles-local"));

		return tmp.toString().replaceAll("SCOPE", "");
	}

	private static String headString(String text, String end) {
		return text.substring(0, text.toLowerCase().indexOf(end));
	}

	/**
	 * @Description: 替换${xxx}
	 * @param string 替换完后的数据
	 * @return 返回模板内容
	 */
	public String replaceFields(StringBuilder text, Map<String, Object> mDataMap, Map<String, Object> subMap,
			int subCount, String pageIndex) {
		// 设当前页面编号
		// 拼出 page div的html,凡是${}，都用实际数据代替
		Pattern p = Pattern.compile("\\$\\{([^}]*)\\}");
		Matcher m = p.matcher(text);
		StringBuffer html = new StringBuffer();
		while (m.find()) {
			String expr = m.group(1);
			String value = expr;
			if (StrKit.isBlank(value)) {
				value = "";
			}
			if (StrKit.toString(value).equals("pageNo")) {
				value = pageIndex;
			}
			if (null != subMap && subMap.size() > 0) {
				if (!isEof(subMap)) {// 当前校验是否需要保持表格中存在空行

					for (Entry<String, Object> entry : subMap.entrySet()) {
						if (entry.getKey().contains("maxCount")) {
							continue;
						}
						if (entry.getKey().contains("minCount")) {
							continue;
						}
						if (entry.getKey().contains("maxSizeCount")) {
							continue;
						}
						if (entry.getKey().contains("maxSize")) {
							continue;
						}
						if (entry.getKey().contains("maxSumCount")) {
							continue;
						}
						if (entry.getKey().contains("footerFlag")) {
							continue;
						}
						List<Map<String, Object>> SubList = (List<Map<String, Object>>) entry.getValue();

						Map<String, Object> getSubMap = SubList.get((int)subMap.get("minCount"));
						for (Entry<String, Object> entrys : getSubMap.entrySet()) {
							if (entrys.getKey().toLowerCase().equals(value.toLowerCase())) {
								value = String.valueOf(entrys.getValue());
								//解决条形码二级码有特殊字符变黑块的问题
							}
						}
					}
				} else {
					value = "";
				}
			}
			if (null != mDataMap && mDataMap.size() > 0) {
				for (Entry<String, Object> entry : mDataMap.entrySet()) {
					if (entry.getKey().toLowerCase().equals(value.toLowerCase())) {
						value = String.valueOf(entry.getValue());
						
					}
				}
			}
			//防止xss注入
			if (StrKit.isNotBlank(value)) {
				 value =StrKit.toString(value).replaceAll("<", "&lt;").replaceAll(">", "&gt;");
				 int code = m.start() - 6;
					if (text.substring(code, m.start()).equals(";code=")) {
						try {
							value = URLEncoder.encode(value + "", "UTF-8");
						} catch (UnsupportedEncodingException e) {
							e.printStackTrace();
						}
					}
			}
			m.appendReplacement(html, "");
			html.append(value + "");
		}
		if (null != subMap && subMap.size() > 0) {
			subMap = next(subMap);
		}
		m.appendTail(html);
		return html.toString();
	}

	public Map<String, Object> next(Map<String, Object> subMap) {
		int minCount = (int)subMap.get("minCount");
		int maxCount = (int)subMap.get("maxCount");
		if (minCount < maxCount) {
			minCount++;
			subMap.put("minCount", minCount);
		}
		return subMap;
	}

	public boolean isEof(Map<String, Object> subMap) {
		if (null != subMap && subMap.size() > 0) {
			int minCount = (int)subMap.get("minCount");
			int maxCount = (int)subMap.get("maxCount");
			return minCount >= maxCount;

		} else {
			return true;
		}

	}

	/**
	 * @Description: 替换${xxx}-换算总数
	 * @param string 替换完后的数据
	 * @return 返回模板内容
	 */
	public String sumReplaceFields(StringBuilder text, Map<String, Object> mDataMap, Map<String, Object> subMap,
			int subCount, String pageIndex, String type) {
		// 判断正整数正则
		Pattern patternTemp = Pattern.compile("^[1-9]\\d*$");
		// 判断正数正则
		Pattern patternInteger = Pattern.compile("^\\d+(\\.\\d+)?$");
		// 判断浮点数正则
		Pattern patternFloat = Pattern
				.compile("^(([0-9]+\\.[0-9]*[1-9][0-9]*)|([0-9]*[1-9][0-9]*\\.[0-9]+)|([0-9]*[1-9][0-9]*))$");
		// 设当前页面编号
		// 拼出 page div的html,凡是${}，都用实际数据代替
		int maxSum = 0;
		Pattern p = Pattern.compile("\\$\\{([^}]*)\\}");
		Matcher m = p.matcher(text);
		StringBuffer html = new StringBuffer();
		while (m.find()) {
			String expr = m.group(1);
			String value = expr;
			if (StrKit.isBlank(value)) {
				value = "";
			}
			if (StrKit.toString(value).equals("pageNo")) {
				value = pageIndex;
			}
			if (null != subMap && subMap.size() > 0) {
				for (Entry<String, Object> entry : subMap.entrySet()) {
					if (entry.getKey().contains("maxCount")) {
						continue;
					}
					if (entry.getKey().contains("minCount")) {
						continue;
					}
					if (entry.getKey().contains("maxSizeCount")) {
						continue;
					}
					if (entry.getKey().contains("maxSize")) {
						continue;
					}
					if (entry.getKey().contains("maxSumCount")) {
						continue;
					}
					if (entry.getKey().contains("footerFlag")) {
						continue;
					}
					
					List<Map<String, Object>> SubList = (List<Map<String, Object>>) entry.getValue();
					if (type.equals("footerHTML")) {
						// 获取总计行的最后下标
						maxSize = SubList.size();
						for (int i = 0; i < maxSize; i++) {
							Map<String, Object> getSubMap = SubList.get(i);
							for (Entry<String, Object> entrys : getSubMap.entrySet()) {
								if (entrys.getKey().toLowerCase().equals(value.toLowerCase())) {
									if (!NumberUtils.isNumber(StrKit.toString(entrys.getValue()))
											|| (NumberUtils.isNumber(StrKit.toString(entrys.getValue()))
													&& (!patternTemp.matcher(StrKit.toString(entrys.getValue()))
															.matches()))) {
										break;
									} else {
										maxSum += Integer.valueOf(StrKit.toString(entrys.getValue()));
									}

								}
							}
						}
					} else {
						// 获取当前一次行总计最后下标
						maxSize = maxSizeCount;
						for (int i = maxSumCount; i < maxSize; i++) {
							if (SubList.size() <= i) {
								break;
							}
							Map<String, Object> getSubMap = SubList.get(i);
							for (Entry<String, Object> entrys : getSubMap.entrySet()) {
								if (entrys.getKey().toLowerCase().equals(value.toLowerCase())) {
									if (!NumberUtils.isNumber(StrKit.toString(entrys.getValue()))
											|| (NumberUtils.isNumber(StrKit.toString(entrys.getValue()))
													&& (!patternTemp.matcher(StrKit.toString(entrys.getValue()))
															.matches()))) {
										break;
									} else {
										maxSum += Integer.valueOf(StrKit.toString(entrys.getValue()));
									}
								}
							}
						}
						// 获取上一次结束下标
						maxSumCount = maxSize;
					}

				}
			}
			if (null != mDataMap && mDataMap.size() > 0 && maxSum == 0) {
				for (Entry<String, Object> entry : mDataMap.entrySet()) {
					if (entry.getKey().toLowerCase().equals(value.toLowerCase())) {
						value = String.valueOf(entry.getValue());
						int code = m.start() - 6;
						if (text.substring(code, m.start()).equals(";code=")) {
							try {
								value = URLEncoder.encode(value + "", "UTF-8");
							} catch (UnsupportedEncodingException e) {
								e.printStackTrace();
							}
						}
					}
				}
			}
			//防止xss注入
			if (StrKit.isNotBlank(value)) {
				 value =StrKit.toString(value).replaceAll("<", "&lt;").replaceAll(">", "&gt;");
			}
			m.appendReplacement(html, "");
			if (maxSum == 0) {
				html.append(value + "");
			} else {
				html.append(maxSum + "");
			}

		}
		subMap.put("maxSumCount", maxSumCount);
		subMap.put("maxSize", maxSize);
		subMap.put("maxSizeCount", maxSizeCount);
		m.appendTail(html);
		return html.toString();
	}
	/**
	 * @Description: 校验所有子集数据源是否都执行完
	 * @param subList 自己数据源数据
	 * @return 
	 */
	public boolean checkContinue(List<Map<String, Object>> subList) {
		boolean flag=false;
		if (null != subList && subList.size() > 0) {
			int maxNums=0;
			int minNums=0;
			for (int i = 0; i < subList.size(); i++) {
				if (subList.get(i).containsKey("maxCount")) {
					maxNums=(int)subList.get(i).get("maxCount");
				}
				if (subList.get(i).containsKey("minCount")) {
					minNums=(int)subList.get(i).get("minCount");
				}
				if (maxNums!=minNums) {
					flag=true;
					break;
				}
			}
		}
		return flag;

	}
	
	public String convert(int numerical,String systemType) {
		String htmlContent="";
		switch (systemType) {
		case "1":
			htmlContent=numerical+"mm;";
			break;
		default:
			htmlContent=numerical*rulerlWidth+"px;";
			break;
		}
		return htmlContent;
	}
}

