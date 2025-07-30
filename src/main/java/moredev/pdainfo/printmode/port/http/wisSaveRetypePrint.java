
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.BussTemplate;
import moredev.common.cls.JcpHelper;
import moredev.common.cls.PdaPrintHelper;
import moredev.common.cls.ScmTempPrint;
import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.print.SaveReprintCodeInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import com.more.fw.api.http.IHttpService;

/**
 *
 * 新wis保存条码重打和自定义打印
 * 
 * @author 李长斌 2023-02-14
 */
public class wisSaveRetypePrint implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		MessageSource source = ServiceFacade.getMessageSource();
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		// 用户名
		String name = requestMap.get("name");
		// 语言
		String languageType = requestMap.get("languageType");
		// 当前IP
		String currentIp = requestMap.get("custRequestIp");
		// 组织机构
		String dataAuth = requestMap.get("dataAuth");
		// 标签模板ID
		String labelId = requestMap.get("labelId");
		// 物料Sn
		String itemSn = requestMap.get("itemSn");
		// 1、条码重打 2、拆分打印 3、自定义打印
		String type = requestMap.get("type");
		//
		String labelVal = requestMap.get("labelVal");
		JSONObject labelObj = new JSONObject(labelVal);
		//
		String pixelmm = context.getRequest().getParameter("pixel");
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		double pixel = StrKit.isBlank(pixelmm) ? 8 : Double.valueOf(pixelmm);
		Map<String, Object> labelMap = new HashMap<String, Object>();
		JSONObject object = new JSONObject(labelVal);
		// 再验证 重打需要判断ITEM
		if ("1".equals(type) && StrKit.isBlank(itemSn)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("物料SN不能为空", "pda_info"));
		}
		List<String> fileTxtList = new ArrayList<String>();

		try {
			String userId = "";
			String userName = "";
			List<Map<String, Object>> listUser = DataBaseUtils.getUserInfo(name);
			if (listUser.size() > 0) {
				userId = listUser.get(0).get("ID").toString();
				userName = listUser.get(0).get("NAME").toString();
			}
			SaveReprintCodeInfo savereprintcodeinfo = new SaveReprintCodeInfo();
			List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
			// 1 N2 2 pda
			String splitSource = "2";
//						savereprintcodeinfo.getLabelDetailInfo(labelId, itemCode, itemSn,
//								dataAuth, userId, userName, itemNum, type, labelVal, splitSource);
			Map<String, Object> printMap = BussTemplate.getLabelDetailInfo(labelId, itemSn, dataAuth, type, name);
			// 20210310 csj
			Map<String, Object> map = new HashMap<String, Object>();
			// 获取模板类型
			String sql3 = "SELECT T.*  FROM T_CO_LABEL_TEMPLATE T WHERE T.ID=?  ";
			Map<String, Object> itemMap = daoSupport.queryForMap(sql3, new Object[] { labelId });
			String labelType = "";
			String labelCss = "";
			String labelWidth = "";
			String labelLength = "";
			String lWidth = "";
			String lLength = "";
			String labelRow = "";
			String labelCol = "";
			String verticalSpacing = "";
			String horizontalSpacing = "";
			String isDocFlag = "";
			String rulerWidth = "";
			String rotateType = "";
			if (itemMap != null) {
				labelType = StrKit.isBlank((String) itemMap.get("LABEL_TYPE")) ? ""
						: StrKit.toString(itemMap.get("LABEL_TYPE"));
				labelCss = StrKit.isBlank((String) itemMap.get("LABELCSS")) ? ""
						: StrKit.toString(itemMap.get("LABELCSS"));
				labelWidth = itemMap.get("LABEL_WIDTH") == null ? "" : StrKit.toString(itemMap.get("LABEL_WIDTH"));
				labelLength = itemMap.get("LABEL_LENGTH") == null ? "" : StrKit.toString(itemMap.get("LABEL_LENGTH"));
				lWidth = itemMap.get("L_WIDTH") == null ? "" : StrKit.toString(itemMap.get("L_WIDTH"));
				lLength = itemMap.get("L_LENGTH") == null ? "" : StrKit.toString(itemMap.get("L_LENGTH"));
				labelRow = itemMap.get("LABEL_ROW") == null ? "" : StrKit.toString(itemMap.get("LABEL_ROW"));
				labelCol = itemMap.get("LABEL_COL") == null ? "" : StrKit.toString(itemMap.get("LABEL_COL"));
				rotateType = itemMap.get("rotate_type") == null ? "0" : StrKit.toString(itemMap.get("rotate_type"));
				verticalSpacing = itemMap.get("VERTICAL_SPACING") == null ? ""
						: StrKit.toString(itemMap.get("VERTICAL_SPACING"));
				horizontalSpacing = itemMap.get("HORIZONTAL_SPACING") == null ? ""
						: StrKit.toString(itemMap.get("HORIZONTAL_SPACING"));
				isDocFlag = StrKit.isBlank((String) itemMap.get("IS_DOC_FLAG")) ? ""
						: StrKit.toString(itemMap.get("IS_DOC_FLAG"));
				rulerWidth = itemMap.get("RULERL_WIDTH") == null ? "" : StrKit.toString(itemMap.get("RULERL_WIDTH"));
			}

			String dataId = "";
			sql3 = "SELECT T.ID FROM T_CO_PRINT_LOG T WHERE T.TEMPLATE_ID=?  ";
//						itemMap = daoSupport.queryForMap(sql3, new Object[] { labelId });
//						
//						if (itemMap != null) {
//							dataId = StrKit.isBlank((String)itemMap.get("ID")) ? "" : StrKit.toString(itemMap.get("ID"));
//						}

			List<Map<String, Object>> itemList = daoSupport.queryForMapList(sql3, new Object[] { labelId });
			if (itemList != null && itemList.size() > 0) {
				dataId = StrKit.isBlank((String) itemList.get(0).get("ID")) ? ""
						: StrKit.toString(itemList.get(0).get("ID"));
			}
			if (printMap != null) {
				if ("2".equals(labelType)) {
					// 新模板
					int count = 0;
					Map<String, Object> labMap = new HashMap<String, Object>();
					List<Map> leblist = new ArrayList<Map>();
					List<String> itemSnList = new ArrayList<String>();
					// 从printMap获取
					List<Map> tempList = (List<Map>) printMap.get("resultList");
//								for (int i = 0; i < tempList.size(); i++) {
//									if (tempList.get(i) != null) {
//										itemSnList.add(tempList.get(i).get("SN") == null ? ""
//												: StringUtils.toString(tempList.get(i).get("SN")));
//									}
//								}
					itemSnList.add(itemSn);
					PdaPrintHelper PrintHelper = new PdaPrintHelper();
					for (int i = 0; i < itemSnList.size(); i++) {
						labelMap = PrintHelper.getLabelDetailInfo(labelId, itemSnList.get(i), dataAuth, name);
						List<Map> list1 = (List<Map>) labelMap.get("resultList");
						if (count == 0) {
							labMap = labelMap;
							leblist = list1;
							count++;
						} else {
							leblist.add(list1.get(0));
						}
					}
					Map<String, Object> getHtmlMap = new HashMap<String, Object>();
					Map<String, Object> tempMap = new HashMap<String, Object>();
					tempMap.put("LABELCSS", labelCss);
					tempMap.put("label_width", labelWidth);
					tempMap.put("label_length", labelLength);
					tempMap.put("l_width", lWidth);
					tempMap.put("l_length", lLength);
					tempMap.put("label_row", labelRow);
					tempMap.put("label_col", labelCol);
					tempMap.put("vertical_spacing", verticalSpacing);
					tempMap.put("horizontal_spacing", horizontalSpacing);
					tempMap.put("IS_DOC_FLAG", isDocFlag);
					tempMap.put("rulerl_width", (StrKit.isBlank(rulerWidth) ? 1.0 : Double.valueOf(rulerWidth)) / 100);
					tempMap.put("rotate_type", rotateType);
					getHtmlMap.put("labelData", tempMap);
					getHtmlMap.put("subList", null);
					if (type.equals("3")) {
						for (Object key : labelObj.keySet()) {
							labelMap.put((String) key, labelObj.get(key.toString()));
						}
						List<Map> list1 = new ArrayList<Map>();
						list1.add(labelMap);
						getHtmlMap.put("resultList", list1);
					} else {
						getHtmlMap.put("resultList", leblist);
					}

					ScmTempPrint scmTempPrint = new ScmTempPrint();

					Map<String, Object> generateHtmlMap = scmTempPrint.generateHtml(getHtmlMap, 999999, 0, "2");
					List<String> printStringList = getHtml(generateHtmlMap);
					fileTxtList = getHtmlTxt(generateHtmlMap, pixel,
							StrKit.isBlank(rulerWidth) ? 1.0 : Double.valueOf(rulerWidth));
					if (printStringList != null && printStringList.size() != 0) {
						map.put("LABELCSS", printStringList.get(0));
					} else {
						map.put("LABELCSS", "");
					}
				} else {
					map = printMap;
				}
			}

			map.put("labelType", labelType);
			map.put("ruler_width", rulerWidth);
			map.put("printLogId", dataId);
			Map<String, Object> maps = CommonMethod.saveFileUrl(map, "/n2base-public/", "comp/temp/printer",
					fileTxtList, context);

			List<String> pathList = (List<String>) maps.get("fileList");
			map.put("photo", pathList);
			map.put("contents", list);
			return Result.success(map);
//						BussLogger.productError(this.getClass(),"调用接口打印为图片==》"+pathList);
//						resData = PdaBaseServiceUtils.getResult(languageType, res, PDAConstants.SUCCESS, list, map);
		} catch (Exception e) {
//						res = false;
//						message.append(PDAConstants.optError);
			return Result.fail("打印异常");
//						e.printStackTrace();
		}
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
				out.append("<style>");
				out.append(map.get("styleInfo"));
				out.append("</style>");
				out.append("</head>");
				out.append("<body style=\"margin:0;\">");
				out.append(bodyList.get(i));
				out.append("</body></html>");
				String returnStr = JcpHelper.convertHtmlToJcpSerialize(out.toString());
//						List<String> list = new ArrayList<String>();
//						list.add(out.toString());
//						infoList.add(JSON.toJSONString(list));
				System.out.println(returnStr);
				infoList.add(returnStr);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return infoList;
	}

	public List<String> getHtmlTxt(Map<String, Object> map, double pixel, double rulerlWidth) {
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
				// out.append("<style>");
				out.append(map.get("styleInfo"));
				// out.append("</style>");
				out.append("</head>");
				out.append("<body style=\"margin:0;\">");
				double scale = pixel / (rulerlWidth / 100);
				out.append("<div style=\"transform-origin:0 0;transform: scale(" + scale + ")\">");
				out.append(bodyList.get(i));
				out.append("</div>");
				out.append("</body></html>");
				// String returnStr = JcpHelper.convertHtmlToJcpSerialize(out.toString());
				// List<String> list = new ArrayList<String>();
				// list.add(out.toString());
				System.out.println(out.toString());
				infoList.add(out.toString());
				// System.out.println(returnStr);
				// infoList.add(returnStr);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return infoList;
	}

}
