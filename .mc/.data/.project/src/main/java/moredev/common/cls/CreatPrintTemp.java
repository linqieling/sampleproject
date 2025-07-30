package moredev.common.cls;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.apache.commons.lang.math.NumberUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.FilePathKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.file.FileUtil;
import com.sun.deploy.net.URLEncoder;

import moredev.common.cls.model.vo.TempBasisVo;
import morewis.tools.PDAPrint;

public class CreatPrintTemp {

	Logger logging = LoggerFactory.getLogger(CreatPrintTemp.class);

	/**
	 * @Description: 获取打印数据
	 * @Param: labelId 标签模板ID
	 * @Param: itemSn 物料SN
	 * @Param: addType 打印类型
	 * @Param: dataAuth 组织机构
	 * @Param: labelInfo addType=3 时，模板自定义打印内容
	 * @Param: sheet 打印张数
	 * @Param: diskNum addType=3 时，模板自定义打印内容
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	public Map<String, Object> getTempInfo(String labelId, String itemSn, String dataAuth, String addType,
			String labelInfo, int sheet) {
		return getTempInfo(labelId, itemSn, dataAuth, addType, labelInfo, sheet, null, null);
	}

	public Map<String, Object> getTempInfo(String labelId, String itemSn, String dataAuth, String addType,
			String labelInfo, int sheet, String systemType, ModelRequestContext context) {
		BussTemplateDao bussTemplateDao = new BussTemplateDao();
		// 获取模板打印内容
		Map<String, Object> labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, itemSn, dataAuth, addType,
				context);
		// 自定义类型时获取自定义打印内容 取代 sql内容
		if (addType.equals("3")) {
			List<Map> labelInfos = JsonKit.parseJson(labelInfo, Map.class);
			labelDetailInfo.put("resultList", labelInfos);
		}
		String sql = "select data_auth, id,doc_flag,label_name,labelcss,label_row,label_col,horizontal_spacing,vertical_spacing,"
        		+ "l_length,l_width,label_length,label_width,label_md5,rotate_type,rulerl_width from T_CO_LABEL_TEMPLATE where id = ?";
		LabelTemplate mLabelTemplate = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { labelId },
				LabelTemplate.class);
		// 获取单据打印的子集数据
		getSubList(labelDetailInfo, labelId, dataAuth);
		labelDetailInfo.put("labelData", mLabelTemplate);
		IWrapper<SysParameterIni> qWrapper = WrapperBuilder.create(SysParameterIni.class);
		qWrapper.eq(SysParameterIni::getVrClass, "MES014").eq(SysParameterIni::getDataAuth,
				mLabelTemplate.getDataAuth());
		SysParameterIni parameterIni = ServiceFacade.getDaoSupport().find(qWrapper);
		if (StrKit.isBlank(systemType) && null != parameterIni && !StrKit.equals(parameterIni.getVrValue(), "1")) {
			systemType = "2";
		} else {
			systemType = "1";
		}
		return generateHtml(labelDetailInfo, sheet, systemType);
	}

	/**
	 * @Description: 获取单据打印的子集数据
	 * @Param: labelDetailInfo 模板打印内容
	 * @Param: labelId 模板id
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	@SuppressWarnings("unlikely-arg-type")
	public void getSubList(Map<String, Object> labelDetailInfo, String labelId, String dataAuth) {
		// 标签子集数据
		List<Map<String, Object>> subList = new ArrayList<>();
		// 模板是否是清单打印
		Map<String, Object> temMap = (Map<String, Object>) labelDetailInfo.get("labelData");
		String isDocFlag = StrKit.toString(temMap.get("DOC_FLAG"));
		if ("Y".equals(isDocFlag)) {
			// 清单打印时

			BussTemplateDao bussTemplateDao = new BussTemplateDao();
			// 数据项数据
			List<Map<String, Object>> resultList = (List<Map<String, Object>>) labelDetailInfo.get("resultList");
			// 获取子集数据源
			List<Map<String, Object>> moreSourceByScm = bussTemplateDao.getMoreSourceByScm(labelId, dataAuth);
			if (moreSourceByScm != null && !moreSourceByScm.isEmpty()) {
				// 获取自己数据源的sql语句
				String sqlText;
				Map<String, Object> subMap = null;
				String dataItemsName = null;
				for (Map<String, Object> map : resultList) {
					for (Entry<String, Object> entry : map.entrySet()) {
						// 单个标签子集数据
						subMap = new HashMap<>();
						for (Map<String, Object> subsetMap : moreSourceByScm) {
							// 获取数据项名称
							dataItemsName = StrKit.toString(subsetMap.get("DATA_ITEMS_NAME"));
							if (entry.equals(dataItemsName)) {
								// 获取子集查询sql
								sqlText = StrKit.toString(subsetMap.get("SQL_TEXT"));
								// 获取打印数据-子集数据源信息
								List<Map<String, Object>> subLabelInfo = bussTemplateDao.getSubLabelInfo(labelId,
										sqlText, StrKit.toString(entry.getValue()),
										subsetMap.get("DATA_ITEMS_ALIAS").toString(), dataAuth);
								subMap.put(entry.getKey(), subLabelInfo);
								subMap.put("maxCount", subLabelInfo.size());
								subMap.put("minCount", 0);
								break;
							}
						}
						if (null != subMap && subMap.size() > 0) {
							subList.add(subMap);
						}
					}
				}
			}
		}
		labelDetailInfo.put("subList", subList);
	}

	/**
	 * @Description: 将模板生成对应的html
	 * @Param: map 模板打印内容
	 * @Param: sheet 打印张数
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	public Map<String, Object> generateHtml(Map<String, Object> infomap, int sheet) {
		return generateHtml(infomap, sheet, "1");
	}

	@SuppressWarnings("rawtypes")
	public Map<String, Object> generateHtml(Map<String, Object> infomap, int sheet, String systemType) {

		// 获取模板
		Map<String, Object> resMap = new HashMap<>();
		// 尝试获取模板并处理异常
		LabelTemplate mLabelTemplate = tryGetLabelTemplate(infomap);

		// 若模板获取成功，则继续处理
		if (mLabelTemplate != null) {
			resMap = generateStyleInfo(mLabelTemplate, systemType);
			// 将基础信息转为虚拟类
			TempBasisVo basisVo = getBasisInfo(infomap, mLabelTemplate, systemType, sheet);
			generateBodyInfo(resMap, mLabelTemplate, basisVo, systemType);
			try {
				System.out.println("resMap==>" + JsonKit.toJson(resMap));
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			if (systemType.equals("2")) {
				List<String> printStringList = getHtml(resMap);
				List<Map<String, Object>> pathList = saveFileUrl(printStringList, "/fs/public",
						"/comp/temp/printer");
				resMap.put("pathList", pathList);

			}
		}

		return resMap;
	}

	public List<Map<String, Object>> saveFileUrl(List<String> printStringList,
			String publicPath, String photoPath) {
		List<Map<String, Object>> pathList = new ArrayList<Map<String, Object>>();
		try {
			String filePath = "";
			if (StrKit.isBlank(filePath)) {
				filePath = System.getProperty("catalina.home") + "/" + "storage";
			}
			String path = filePath + publicPath + photoPath;
			File newFile = new File(path);
			if (!newFile.exists()) {
				newFile.mkdirs();
			}
			for (String printHtml : printStringList) {
				String img = StrKit.uuid() + ".jpg";
				PDAPrint pdaPrint = PDAPrint.getInstance();
				try (OutputStream outputStream = new FileOutputStream(path + "/" + img)) {
					JSONArray jsons = new JSONArray(printHtml);
					System.out.println("json==>" + jsons.get(0).toString());
					BufferedImage image = pdaPrint.draw(jsons.get(0).toString());
					ImageIO.write(image, "jpg", outputStream);
					outputStream.close();
				} catch (Exception e) {
					logging.error("draw图片异常", e);
				}
				InputStream inputStream = new FileInputStream(path + "/" + img);
				String img1 = StrKit.uuid() + ".jpg";
				String realPath = ServiceFacade.getStorageService().uploadPublicFile(FilePathKit.join(photoPath, img1),
						inputStream, false);
				inputStream.close();
				String accessUrl = ServiceFacade.getStorageService().getOpenFileUrl(realPath);
				InputStream inStream = ServiceFacade.getStorageService()
						.openPublicInputStream(realPath);
				String base64 = FileUtil.readInputStream(inStream);
				Map<String, Object> map = new HashMap<String, Object>();
				map.put("url", accessUrl);
				map.put("base64", base64);
				pathList.add(map);
			}	
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("draw图片异常1111", e);
		}
		return pathList;
	}


	public List<String> getHtml(Map<String, Object> map) {
		List<String> bodyList = (List<String>) map.get("bodyInfo");
		List<String> infoList = new ArrayList<String>();
		try {
			for (int i = 0; i < bodyList.size(); i++) {
				StringBuffer out = new StringBuffer();
				out.append("<html>");
				out.append("<head>");//
				out.append("<META HTTP-EQUIV=\"X-UA-Compatible\" CONTENT='IE=8' />");
				out.append("<title>jatoolsPrinter打印</title>");//
				out.append("<meta http-equiv=\"Content-Type\" content=\"text/html;charset=UTF-8\">");
				out.append(map.get("styleInfo"));
				out.append("</head>");
				out.append("<body style=\"margin:0;\">");
				out.append(bodyList.get(i));
				out.append("</body></html>");
				String returnStr = JcpHelper.convertHtmlToJcpSerialize(out.toString());
				infoList.add(returnStr);
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return infoList;
	}

	// 尝试获取模板的方法
	private LabelTemplate tryGetLabelTemplate(Map<String, Object> infomap) {
		try {
			String labelDataJson = JsonKit.toJson(infomap.get("labelData"));
			return JsonKit.fromJsonI18n(labelDataJson, LabelTemplate.class);
		} catch (IOException e) {
			logging.error("获取模板失败==" + e.getMessage());
			return null;
		}
	}

	/**
	 * @Description: 生成模板对应的bodyInfo
	 * @Param: mLabelTemplate 模板信息
	 * @Param: basisVo 基础信息
	 * @Param: systemType
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	private void generateBodyInfo(Map<String, Object> resMap, LabelTemplate mLabelTemplate, TempBasisVo basisVo,
			String systemType) {
		// TODO Auto-generated method stub

		BigDecimal paperWidth = new BigDecimal(StrKit.toString(resMap.get("paperWidth")));
		BigDecimal paperHeight = new BigDecimal(StrKit.toString(resMap.get("paperHeight")));

		// 替换html高宽
		String pageHtml = replacePageHeightWidth(paperHeight, paperWidth, mLabelTemplate, systemType);

		// 分几个批次打印
		int batch = basisVo.getBatch();
		List<String> bodyList = new ArrayList<>();
		int num = basisVo.getPrintNum();
		// 生成每个批次对应的打印内容
		for (int i = 1; i <= batch; i++) {
			// 计算每个批次的开始和结束页数
			int startPage = (i - 1) * basisVo.getPrintSheet() * basisVo.getRowQty() * basisVo.getColQty();
			int endPage = Math.min(i * basisVo.getPrintSheet() * basisVo.getRowQty() * basisVo.getColQty(),
					num);
			basisVo.setStart(startPage);
			basisVo.setEnd(endPage);

			String pageOut = pageContent(basisVo, pageHtml, paperWidth, paperHeight, mLabelTemplate,
					systemType);
			// 替换页面占位符
			bodyList.add(
					pageOut.replaceAll("\\_\\_\\_\\_pageTotals\\_\\_\\_", StrKit.toString(basisVo.getPageIndex() - 1)));
			basisVo.setPageIndex(1);
		}
		resMap.put("bodyInfo", bodyList);
	}

	/**
	 * @Description: 生成页面内容
	 * @Param: mLabelTemplate 模板信息
	 * @Param: basisVo 基础信息
	 * @Param: systemType
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	private String pageContent(TempBasisVo basisVo, String pageHtml, BigDecimal paperWidth, BigDecimal paperHeight,
			LabelTemplate mLabelTemplate, String systemType) {
		// 分批次打印
		int printNum = basisVo.getPrintNum();
		// 一个页面共有几张标签
		int maxCout = basisVo.getMaxCout();
		// 每个批次开始的页数
		int start = basisVo.getStart();
		// 每个批次结束的页数
		int end = basisVo.getEnd();
		// 每个标签有几行
		int rowQty = basisVo.getRowQty();
		// 每个标签一行有几列
		int colQty = basisVo.getColQty();

		// 是否结束打印一个标签
		boolean continueCurrent = true;
		StringBuilder pageOut = new StringBuilder();
		StringBuilder bodyout = new StringBuilder();
		Map<String, Object> colMap = new HashMap<String, Object>();
		// 生成每个批次每页打印的内容
		for (; start < end; start += maxCout) {
			// 获取每个页面打印的标签数量
			int printCount = Math.min(printNum, maxCout);
			// 重置StringBuilder用于当前批次
			pageOut.setLength(0); // 清空StringBuilder
			pageOut.append(
					replaceFields(new StringBuilder(pageHtml), null, null, 0, String.valueOf(basisVo.getPageIndex())));
			while (continueCurrent) {

				// 拼接模板打印内容（一张纸张的内容）
				if (mLabelTemplate.getDocFlag().equals("Y")) {
					// 为重复表格的情况重新初始化StringBuilder
					pageOut.setLength(0); // 清空StringBuilder
					pageOut.append(replaceFields(new StringBuilder(pageHtml), null, null, 0,
							String.valueOf(basisVo.getPageIndex())));
				}
				// 是否已达到当前打印页面的标签数量的总数，达到，结束当前行列循环，
				int endBreak = 0;
				// 遍历行数
				for (int j = 0; j < basisVo.getRowQty() && endBreak < printCount; j++) {

					// 添加行div
					pageOut.append(createRowDiv(j == 0 ? "2" : "1", mLabelTemplate, basisVo, paperWidth, paperHeight,
							systemType));

					for (int k = 0; k < basisVo.getColQty() && endBreak < printCount; k++) {
						// 添加列div
						pageOut.append(createColDiv(k == 0 ? "2" : "1", mLabelTemplate, basisVo, systemType));
						// 生成列中的标签内容（实际模板设计界面上的内容）
						pageOut.append(createColHtml(mLabelTemplate, basisVo));
						pageOut.append("</div>");
						endBreak++;
						basisVo.setLabCount(basisVo.getLabCount() + 1);
					}
					pageOut.append("</div>");
				}
				pageOut.append("</div>");
				bodyout.append(pageOut.toString().replaceAll("\"", "\'"));
				basisVo.setPageIndex(basisVo.getPageIndex() + 1);
				if (basisVo.isFooterFlag()) {
					pageHtml = pageHtml.replace("jp-page",
							"jp-page breakable\" break-window=\"" + basisVo.getFooterId());
				}
				if (basisVo.isHasRepeatedTable()) {
					break;
				}
				continueCurrent = basisVo.isContinueCurrent();

			}
			basisVo.setMasterDataIndex(basisVo.getMasterDataIndex() + 1);
			printNum = printNum - maxCout;
			basisVo.setPrintNum(printNum);
		}
		return bodyout.toString();
	}

	/**
	 * @Description: 生成模板设计的内容
	 * @param mLabelTemplate 模板信息
	 * @param mDataMap       主数据
	 * @param subMap         子集数据
	 * @param subCount       子集条数
	 * @param pageIndex      页数
	 * @return 返回替换完后的数据模板内容
	 */
	private String createColHtml(LabelTemplate mLabelTemplate, TempBasisVo basisVo) {
		Map<String, Object> colMap = new HashMap<String, Object>();

		// 获取前台模板设计的内容
		JSONObject object = new JSONObject(mLabelTemplate.getLabelcss());
		// 获取div下数据
		JSONArray children = (JSONArray) object.get("children");
		StringBuilder pageOut = new StringBuilder();
		for (Object objChildren : children) {
			JSONObject obj = new JSONObject(objChildren.toString());
			// 是否存在数据源（单据打印）
			if (obj.getString("type").equals("table") && obj.has("tableHTML")) {
				pageOut.append(createSubTable(obj, basisVo));
			} else {
				Map<String, Object> mMap = new HashMap<String, Object>();
				if (null != basisVo.getResultList() && basisVo.getResultList().size() > 0) {
					if (mLabelTemplate.getDocFlag().equals("Y")) {
						mMap = basisVo.getResultList().get(basisVo.getMasterDataIndex());
					} else {
						mMap = basisVo.getResultList().get(basisVo.getLabCount());
					}
				}
				pageOut.append(replaceFields(new StringBuilder(obj.getString("html")), mMap, null, 0, ""));
			}
		}
		return pageOut.toString();
	}

	/**
	 * @Description: 创建子集表格
	 * @param mLabelTemplate   模板信息
	 * @param basisVo          基础信息
	 * @param hasRepeatedTable 子集表格是否结束
	 * @param printCount       主数据下标
	 * @return 返回子集表格
	 */
	private String createSubTable(JSONObject obj, TempBasisVo basisVo) {
		// 页脚标志
		boolean footerFlag = false;
		// 页脚Id
		String footerId = null;
		// 子集表格输出
		StringBuffer tableOut = new StringBuffer();
		// 单个子集数据源
		Map<String, Object> subMap = new HashMap<String, Object>();
		// 单据 子集表格是否存在
		boolean hasBody = false;

		Map<JSONObject, Integer> tableRepeats = new HashMap<JSONObject, Integer>();
		if (obj.has("dataset")) {
			hasBody = obj.has("bodyHTML");
		}
		// 获取单据子集表格的父级字段
		String dataset = obj.getString("dataset");
		// rowMax：每个标签中，单据子集表格可以录入几行数据
		int rowMax = obj.getJSONObject("options").getInt("body-rows");
		// 获取对应当前父级字段的子集数据源,并初始化子集数据源
		subMap = getSubMap(basisVo, dataset);
		if (hasBody) {
			// 子集表格是否自适应
			boolean auto = obj.getJSONObject("options").optString("break", "").equals("auto");
			if (auto) {
				if (null != subMap && subMap.size() > 0) {
					rowMax = Integer.valueOf((String) subMap.get("maxCount"));
					if (!(boolean) subMap.get("footerFlag")) {
						footerFlag = true;
					} else {
						footerFlag = false;
					}

					footerId = "#" + obj.getString("id");
				}
			}

		}
		basisVo.setHasRepeatedTable(true);
		// 重置表格输出
		tableOut.setLength(0);
		int repeats = tableRepeats.containsKey(obj) ? tableRepeats.get(obj).intValue() + 1 : 0;
		tableRepeats.put(obj, repeats);
		// 添加表格，移除尾缀--为了后续添加表身tr
		tableOut.append(headString(obj.get("tableHTML").toString(), "</tbody>"));
		// 添加表头
		if (obj.has("headerHTML")
				&& !(repeats > 0 && !obj.getJSONObject("options").optBoolean("header-repeat", true))) {
			tableOut.append(replaceFields(new StringBuilder(obj.getString("headerHTML")), null, null, 0, "1"));
		}
		Map<String, Object> mMap = new HashMap<String, Object>();
		if (CollKit.isNotEmpty(basisVo.getResultList())) {
			mMap = basisVo.getResultList().get(basisVo.getMasterDataIndex());
		}
		// 存在子表body
		if (hasBody) {
			// 遍历生成表身
			int repeats2 = 0;
			// 存在子表body 且 循环次数小于标签最大的子表格行
			while (hasBody && repeats2 < rowMax) {
				String replaced = replaceFields(new StringBuilder(obj.getString("bodyHTML")), mMap, subMap, repeats2,
						"1");
				tableOut.append(replaced);
				repeats2++;
				subMap.put("maxSizeCount", Integer.parseInt(StrKit.toString(subMap.get("maxSizeCount"))) + 1);
			}
		} else {
			tableOut.append(obj.getString("bodyHTML"));
		}
		if (obj.has("pageFooterHTML") && !(boolean) subMap.get("footerFlag")) {

			if (footerFlag) {
				tableOut.append("<tbody class='every-footer' style='display2: none'>");
				tableOut.append(sumReplaceFields(new StringBuilder(obj.getString("pageFooterHTML")), mMap, subMap, 0,
						"1", "pageFooterHTML"));
				tableOut.append("</tbody>");
			} else {
				tableOut.append(sumReplaceFields(new StringBuilder(obj.getString("pageFooterHTML")), mMap, subMap, 0,
						"1", "pageFooterHTML"));
			}
		}
		if (hasBody) {
			if (isEof(subMap)) {
				//
				if (obj.has("footerHTML") && subMap.containsKey("footerFlag") && !(boolean) subMap.get("footerFlag")) {
					if (footerFlag) {
						tableOut.append("<tbody class='last-footer' style='display2: none'>");
						tableOut.append(sumReplaceFields(new StringBuilder(obj.getString("footerHTML")), mMap, subMap,
								0, "1", "footerHTML"));
						tableOut.append("</tbody>");
					} else
						tableOut.append(sumReplaceFields(new StringBuilder(obj.getString("footerHTML")), mMap, subMap,
								0, "1", "footerHTML"));
				}
				tableRepeats.put(obj, -1);
				subMap.put("footerFlag", true);
				basisVo.setContinueCurrent(checkContinue(basisVo.getSubList()));
				// false;
			}
		}
		// 添加</tbody>等尾缀
		tableOut.append("</tbody></table></div>");
		basisVo.setFooterFlag(footerFlag);
		basisVo.setFooterId(footerId);
		return tableOut.toString();
	}

	/**
	 * @Description: 校验所有子集数据源是否都执行完
	 * @param subList 自己数据源数据
	 * @return
	 */
	public boolean checkContinue(List<Map<String, Object>> subList) {
		boolean flag = false;
		if (null != subList && subList.size() > 0) {
			int maxNums = 0;
			int minNums = 0;
			for (int i = 0; i < subList.size(); i++) {
				if (subList.get(i).containsKey("maxCount")) {
					maxNums = (int) subList.get(i).get("maxCount");
				}
				if (subList.get(i).containsKey("minCount")) {
					minNums = (int) subList.get(i).get("minCount");
				}
				if (maxNums != minNums) {
					flag = true;
					break;
				}
			}
		}
		return flag;

	}

	/**
	 * @Description: 获取对应当前父级字段的子集数据源,并初始化子集数据源
	 * @param basisVo 基础信息
	 * @param dataset 子集数据源的父级字段名称
	 * @return 返回子集数据源
	 */
	private Map<String, Object> getSubMap(TempBasisVo basisVo, String dataset) {
		Map<String, Object> subMap = new HashMap<String, Object>();
		if (CollKit.isNotEmpty(basisVo.getSubList())) {
			// 2021-3-9 WZY 调整可以有多个子集数据源
			List<Map<String, Object>> subList = basisVo.getSubList();
			for (int k2 = 0; k2 < subList.size(); k2++) {
				if (subList.get(k2).containsKey(dataset)) {
					subMap = subList.get(k2);
					// 当前子集数据源的已使用次数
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
					break;
				}
			}
		}
		return subMap;
	}

	/**
	 * @Description: 替换${xxx}-换算总数
	 * @param string 替换完后的数据
	 * @return 返回模板内容
	 */
	public String sumReplaceFields(StringBuilder text, Map<String, Object> mDataMap, Map<String, Object> subMap,
			int subCount, String pageIndex, String type) {
		int maxSumCount = Integer.valueOf(StrKit.toString(subMap.get("maxSumCount")));
		int maxSize = Integer.valueOf(StrKit.toString(subMap.get("maxSize")));
		int maxSizeCount = Integer.valueOf(StrKit.toString(subMap.get("maxSizeCount")));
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
					if (entry.getKey().contains("maxCount") || entry.getKey().contains("minCount")
							|| entry.getKey().contains("maxSizeCount") || entry.getKey().contains("maxSize")
							|| entry.getKey().contains("maxSumCount") || entry.getKey().contains("footerFlag")) {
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
									if (!NumberUtils.isNumber(StrKit.toString(entrys.getValue())) || (NumberUtils
											.isNumber(StrKit.toString(entrys.getValue()))
											&& (!patternTemp.matcher(StrKit.toString(entrys.getValue())).matches()))) {
										break;
									} else {
										maxSum += Integer.valueOf((String) entrys.getValue());
									}

								}
							}
						}
					} else {
						// 获取当前一次行总计最后下标
						maxSize = Integer.valueOf(StrKit.toString(subMap.get("maxSizeCount")));
						maxSumCount = Integer.valueOf(StrKit.toString(subMap.get("maxSumCount")));
						for (int i = maxSumCount; i < maxSize; i++) {
							if (SubList.size() <= i) {
								break;
							}
							Map<String, Object> getSubMap = SubList.get(i);
							for (Entry<String, Object> entrys : getSubMap.entrySet()) {
								if (entrys.getKey().toLowerCase().equals(value.toLowerCase())) {
									if (!NumberUtils.isNumber(StrKit.toString(entrys.getValue())) || (NumberUtils
											.isNumber(StrKit.toString(entrys.getValue()))
											&& (!patternTemp.matcher(StrKit.toString(entrys.getValue())).matches()))) {
										break;
									} else {
										maxSum += Integer.valueOf((String) entrys.getValue());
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
			// 防止xss注入
			if (StrKit.isNotBlank(value)) {
				value = StrKit.toString(value).replaceAll("<", "&lt;").replaceAll(">", "&gt;");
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
	 * @Description: 替换${xxx}
	 * @param text      要替换的模板内容
	 * @param mDataMap  主数据
	 * @param subMap    子集数据
	 * @param subCount  子集条数
	 * @param pageIndex 页数
	 * @return 返回替换完后的数据模板内容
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
						if (entry.getKey().contains("maxCount") || entry.getKey().contains("minCount")
								|| entry.getKey().contains("maxSizeCount") || entry.getKey().contains("maxSize")
								|| entry.getKey().contains("maxSumCount") || entry.getKey().contains("footerFlag")) {
							continue;
						}
						List<Map<String, Object>> SubList = (List<Map<String, Object>>) entry.getValue();
						// 获取子集对应下标的数据
						Map<String, Object> getSubMap = SubList.get((int) subMap.get("minCount"));
						for (Entry<String, Object> entrys : getSubMap.entrySet()) {
							if (entrys.getKey().toLowerCase().equals(value.toLowerCase())) {
								value = String.valueOf(entrys.getValue());
								// 解决条形码二级码有特殊字符变黑块的问题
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
			// 防止xss注入
			if (StrKit.isNotBlank(value)) {
				value = StrKit.toString(value).replaceAll("<", "&lt;").replaceAll(">", "&gt;");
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

	/**
	 * @Description: 记录数据的条数
	 * @param subMap 数据内容
	 * @return
	 */
	public Map<String, Object> next(Map<String, Object> subMap) {
		// 当前下标
		int minCount = (int) subMap.get("minCount");
		// 最大下标
		int maxCount = (int) subMap.get("maxCount");
		if (minCount < maxCount) {
			minCount++;
			subMap.put("minCount", minCount);
		}
		return subMap;
	}

	/**
	 * @Description: 判断 minCount=maxCount时， 当前标签打印结束
	 * @param subMap 数据内容
	 * @return
	 */
	public boolean isEof(Map<String, Object> subMap) {
		if (null != subMap && subMap.size() > 0) {
			int minCount = (int) subMap.get("minCount");
			int maxCount = (int) subMap.get("maxCount");
			return minCount >= maxCount;

		} else {
			return true;
		}

	}

	/**
	 * @Description: 生成行
	 * @Param: mLabelTemplate 模板信息
	 * @Param: basisVo 基础信息
	 * @Param: systemType
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	private String createRowDiv(String type, LabelTemplate mLabelTemplate, TempBasisVo basisVo, BigDecimal paperWidth,
			BigDecimal paperHeight, String systemType) {
		String rowHtml = "";

		// 存在多行时
		if (basisVo.getRowQty() > 0 && mLabelTemplate.getDocFlag().equals("N") && StrKit.equals(type, "1")) {
			rowHtml = "<div style='height:"
					+ convert(mLabelTemplate.getLLength(), mLabelTemplate.getRulerlWidth(), systemType) + "width:"
					+ convert(mLabelTemplate.getLabelWidth(), mLabelTemplate.getRulerlWidth(), systemType)
					+ "position: relative;float:left;margin-top:"
					+ convert(basisVo.getColSpace(), mLabelTemplate.getRulerlWidth(), systemType) + "'class='jp-row'> ";
		} else {

			rowHtml = "<div style='height:"
					+ convert(mLabelTemplate.getLLength(),
							mLabelTemplate.getRulerlWidth(), systemType)
					+ "width:"
					+ convert(paperWidth, mLabelTemplate.getRulerlWidth(), systemType)
					+ "margin-top:"
					+ convert(BigDecimal.ZERO,
							mLabelTemplate.getRulerlWidth(), systemType)
					+ "position: relative;float:left;'class='jp-row'> ";
		}

		return rowHtml;
	}

	/**
	 * @Description: 生成列
	 * @Param: mLabelTemplate 模板信息
	 * @Param: basisVo 基础信息
	 * @Param: systemType
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	private String createColDiv(String type, LabelTemplate mLabelTemplate, TempBasisVo basisVo, String systemType) {
		String colHtml = "";
		// 存在多列时
		if (basisVo.getColQty() > 0 && mLabelTemplate.getDocFlag().equals("N") && type.equals("1")) {
			colHtml = "<div style='height:"
					+ convert(mLabelTemplate.getLLength(), mLabelTemplate.getRulerlWidth(), systemType) + "width:"
					+ convert(mLabelTemplate.getLWidth(), mLabelTemplate.getRulerlWidth(), systemType)
					+ "position: relative;float:left;margin-left:"
					+ convert(basisVo.getRowSpace(), mLabelTemplate.getRulerlWidth(), systemType)
					+ "' class='jp-col'> ";

		} else {
			colHtml = "<div style='height:"
					+ convert(mLabelTemplate.getLLength(), mLabelTemplate.getRulerlWidth(), systemType) + "width:"
					+ convert(mLabelTemplate.getLWidth(), mLabelTemplate.getRulerlWidth(), systemType)
					+ "position: relative;float:left;'class='jp-col'> ";
		}

		return colHtml;
	}

	/**
	 * @Description: 获取基础信息
	 * @Param: mLabelTemplate 模板信息
	 * @Param: infoMap 打印内容和打印数据
	 * @Param: systemType
	 * @Param: sheet 打印张数
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	private TempBasisVo getBasisInfo(Map<String, Object> infoMap, LabelTemplate mLabelTemplate, String systemType,
			int sheet) {
		// TODO Auto-generated method stub

		TempBasisVo basisVo = new TempBasisVo();

		// 默认每次打印张数
		int printSheet = 200;
		// 默认打印总数
		int num = 1;

		// 如果没有传入打印张数，取默认打印张数
		if (sheet > 0) {
			printSheet = sheet;
		}
		// 子集数据源
		basisVo.setSubList((List<Map<String, Object>>) infoMap.get("subList"));
		// 获取模版需要打印的数据
		basisVo.setResultList((List<Map<String, Object>>) infoMap.get("resultList"));
		// 如果没有传入打印总数，取默认打印总数
		if (null != basisVo.getResultList() && basisVo.getResultList().size() > 0) {
			num = basisVo.getResultList().size();
		}

		// 获取 1张几行
		int rowQty = StrKit.isBlankIfStr(mLabelTemplate.getLabelRow())
				|| mLabelTemplate.getLabelRow().compareTo(new BigDecimal(0)) == 0 ? 1
						: mLabelTemplate.getLabelRow().intValue();
		// 获取 1张几列
		int colQty = StrKit.isBlankIfStr(mLabelTemplate.getLabelCol())
				|| mLabelTemplate.getLabelCol().compareTo(new BigDecimal(0)) == 0 ? 1
						: mLabelTemplate.getLabelCol().intValue();

		// 每多少张打印的打印次数
		int batch = (num) % (printSheet * rowQty * colQty) == 0 ? (num / printSheet / rowQty / colQty)
				: (num / printSheet / rowQty / colQty + 1);

		// 垂直间距
		BigDecimal colSpace = mLabelTemplate.getVerticalSpacing();
		// 水平间距
		BigDecimal rowSpace = mLabelTemplate.getHorizontalSpacing();

		basisVo.setPageIndex(1);
		basisVo.setPrintNum(num);
		basisVo.setPrintSheet(printSheet);
		basisVo.setBatch(batch);
		basisVo.setColQty(colQty);
		basisVo.setRowQty(rowQty);
		basisVo.setBatch(batch);
		basisVo.setMaxCout(rowQty * colQty);
		basisVo.setColSpace(colSpace);
		basisVo.setRowSpace(rowSpace);

		return basisVo;
	}

	/**
	 * @Description: html 的高宽进行替换
	 * @Param: infoMap 获取高宽
	 * @Param: mLabelTemplate 模板信息
	 * @Param: systemType
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	private String replacePageHeightWidth(BigDecimal paperHeight, BigDecimal paperWidth, LabelTemplate mLabelTemplate,
			String systemType) {
		JSONObject object = new JSONObject(mLabelTemplate.getLabelcss());
		// 获取div
		String pageHtml = headString(object.getString("pageHTML"), "</div>");
		// 在打印时替换宽度为页面宽度
		String replaceStr = pageHtml.substring(pageHtml.lastIndexOf("width:"));
		replaceStr = replaceStr.substring(0, replaceStr.indexOf(";") + 1);
		pageHtml = pageHtml.replace(replaceStr,
				"width:" + convert(paperWidth, mLabelTemplate.getRulerlWidth(), systemType));
		// 替换高度为页面高度
		replaceStr = pageHtml.substring(pageHtml.lastIndexOf("height:"));
		replaceStr = replaceStr.substring(0, replaceStr.indexOf(";") + 1);
		pageHtml = pageHtml.replace(replaceStr,
				"height:" + convert(paperHeight, mLabelTemplate.getRulerlWidth(), systemType));
		return pageHtml;
	}

	private String headString(String text, String end) {
		return text.substring(0, text.toLowerCase().indexOf(end));
	}

	/**
	 * @Description: 生成模板对应的styleInfo
	 * @Param: mLabelTemplate 模板信息
	 * @Param: systemType
	 * @Author: wzy
	 * @ChangeLog: 2024-3-28 wzy 创建方法
	 */
	private Map<String, Object> generateStyleInfo(LabelTemplate mLabelTemplate, String systemType) {
		// TODO Auto-generated method stub

		Map<String, Object> resMap = new HashMap<String, Object>();
		// 模板样式
		StringBuilder styleInfo = new StringBuilder();
		String rotateStyle = "";
		BigDecimal paperWidth;
		BigDecimal paperHeight;
		// 是否旋转 0--》纵向，1--》横向
		mLabelTemplate.setRotateType("0");
		if (mLabelTemplate.getRotateType().equals("1")) {
			rotateStyle = "transform-origin: left 0px;transform: rotate(90deg);left:"
					+ convert(mLabelTemplate.getLabelLength(), mLabelTemplate.getRulerlWidth(), systemType);
			paperWidth = mLabelTemplate.getLabelLength();
			paperHeight = mLabelTemplate.getLabelWidth();
		} else {
			rotateStyle = "";
			paperHeight = mLabelTemplate.getLabelLength();
			paperWidth = mLabelTemplate.getLabelWidth();
		}
		JSONObject object = new JSONObject(mLabelTemplate.getLabelcss());
		// 赋予style
		styleInfo.append("<style>");
		styleInfo.append(buildStyle(object, rotateStyle));
		styleInfo.append("</style>");
		resMap.put("styleInfo", styleInfo.toString());
		resMap.put("paperWidth", paperWidth);
		resMap.put("paperHeight", paperHeight);
		return resMap;
	}

	public String convert(BigDecimal numerical, BigDecimal rulerlWidth, String systemType) {
		String htmlContent = "";
		switch (systemType) {
		case "1":
			htmlContent = numerical + "mm;";
			break;
		default:
			htmlContent = numerical.multiply(
					StrKit.isBlankIfStr(rulerlWidth) ? new BigDecimal(1) : rulerlWidth.divide(new BigDecimal(100)))
					+ "px;";
			break;
		}
		return htmlContent;
	}

	/**
	 * @Description: 获取style样式
	 * @param object 模板样式
	 * @return 返回style样式
	 */
	public String buildStyle(JSONObject object, String rotateStyle) {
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

}
