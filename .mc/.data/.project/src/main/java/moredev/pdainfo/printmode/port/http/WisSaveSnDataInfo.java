
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.BussTemplate;
import moredev.common.cls.JcpHelper;
import moredev.common.cls.PdaPrintHelper;
import moredev.common.cls.ScmTempPrint;
import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.print.WisSaveReprintCodeInfo;

import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.http.IHttpService;

/**
  * 保存条码打印信息（条码重打和自定义打印）
 * 
 * @author lcb
 * @Date 2022年10月25日
 */
public class WisSaveSnDataInfo implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(WisSaveSnDataInfo.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		MessageSource source = ServiceFacade.getMessageSource();
		logging.error("=========进入条码重打和自定义打印==");
		// 返回map对象
		Map<String, String> result = new HashMap<String, String>();
		//部门ID
		String deptId = context.getRequest().getParameter("deptId");
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 标签模板ID
		String labelId = context.getRequest().getParameter("labelId");
		// 物料Sn
		String itemSn = context.getRequest().getParameter("itemSn");
		// 1、条码重打 2、拆分打印 3、自定义打印
		String type = context.getRequest().getParameter("type");
		//
		String itemCode = context.getRequest().getParameter("itemCode");
		//数量
		String itemNum = context.getRequest().getParameter("itemNum");
		//
		String labelVal = context.getRequest().getParameter("labelVal");
//				labelVal="{'SN':'2212$1$20221109','单号': 'C01-IO-202212120004'}";
//				labelVal="{\"SN\":\"2212$1$20221109\",\"单号\": \"C01-IO-202212120004\"}";
//		logging.error("labelVal==" + labelVal);
		String val = "";
		JSONObject labelObj = null;
		
		try {
			val = URLDecoder.decode(labelVal, "UTF-8");
//			logging.error("val==" + val);
			labelObj = new JSONObject(val);
		} catch (Exception e1) {
//			logging.error("val=eee=" + val + "," + (e1.getMessage() == null ? "" : e1.getMessage()));
//			logging.error("labelVal=eee=" + labelVal + "," + (e1.getMessage() == null ? "" : e1.getMessage()));
		}
		//
		String pixelmm = context.getRequest().getParameter("pixel");

//				return Result.fail(ResponseCode.BAD_REQUEST, context.getRequest().getQueryString());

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
//				  JSONObject object = new JSONObject(labelVal);
		// 再验证 重打需要判断ITEM
		if ("1".equals(type) && StrKit.isBlank(itemSn)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("物料SN不能为空", "pda_info"));
		}
		List<String> fileTxtList = new ArrayList<String>();

		//数据库类型
		String dbType=ServiceFacade.getDaoSupport().getDbType().getName();
		
		DataBaseUtils dbUtils=new DataBaseUtils();
		try {
			if (!type.equals("3")) {
				List<Map<String, Object>> itemSnTempList = dbUtils.getWmsStock(itemSn, dataAuth);
				
				// CQF 2025/01/22  修改  bug#41187  PDA不进行该校验与PC逻辑保持一致
//				if ((itemSnTempList == null) || itemSnTempList.isEmpty()) {
//					return Result.fail(source.getProText("该物料SN在库存中不存在", "pda_info"));
//				}
			}
			String userId = "";
			String userName = "";
			List<Map<String, Object>> listUser = DataBaseUtils.getUserInfo(name);
			if (listUser.size() > 0) {
				if (dbType.equals("oracle")) {
					userId = listUser.get(0).get("ID").toString();
					userName = listUser.get(0).get("NAME").toString();
				}else {
					userId = listUser.get(0).get("id").toString();
					userName = listUser.get(0).get("name").toString();
				}
			}
			WisSaveReprintCodeInfo savereprintcodeinfo = new WisSaveReprintCodeInfo();
			List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
			// 1 N2 2 pda
			String splitSource = "2";
			savereprintcodeinfo.getLabelDetailInfo(deptId,labelId, itemCode, itemSn, dataAuth, userId, userName, itemNum, type,
//					labelVal, splitSource);
					val, splitSource);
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
					if (!itemSn.equals("")) {
						itemSnList.add(itemSn);
					}

					PdaPrintHelper PrintHelper = new PdaPrintHelper();
					for (int i = 0; i < itemSnList.size(); i++) {
						labelMap = PrintHelper.getLabelDetailInfo(labelId, itemSnList.get(i), dataAuth, name);
						if (labelMap == null || labelMap.size() == 0) {
							return Result.fail(ResponseCode.BAD_REQUEST, "未找到模板打印的数据");
						}
						List<Map> list1 = (List<Map>) labelMap.get("resultList");

						if (list1 == null || list1.size() == 0) {
							return Result.fail(ResponseCode.BAD_REQUEST, "未找到模板打印的数据");
						}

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
					List<String> printStringList = getHtml(generateHtmlMap);// getHtml(generateHtmlMap, logging);
					fileTxtList = getHtmlTxt(generateHtmlMap, pixel,
							StrKit.isBlank(rulerWidth) ? 1.0 : Double.valueOf(rulerWidth));//,logging);
					if (printStringList != null && printStringList.size() != 0) {
						map.put("LABELCSS", printStringList);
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
			AppToolService appToolService = ServiceFacade.getAppToolService();
			//获取应用编码
			String appCode=appToolService.getAppCode();
			Map<String, Object> maps = CommonMethod.saveFileUrl(map, "/"+appCode+"-public/", "comp/temp/printer",
					fileTxtList, context);

			if (maps.get("falseMsg") != null) {
				return Result.fail(ResponseCode.SERVER_ERROR, maps.get("falseMsg"));
			}
			List<String> pathList = (List<String>) maps.get("fileList");
			map.put("photo", pathList);
			map.put("contents", list);
			logging.error("返回给PDA数据:"+new Gson().toJson(map));
			logging.error("=========结束条码重打和自定义打印==");
			return Result.success(map);
		} catch (Exception e) {
			logging.error("打印异常==" + e.getMessage());
			return Result.fail("打印异常:"+e.getMessage());
//						e.printStackTrace();
		}
	}

//	public List<String> getHtml(Map<String, Object> map,Logger logging) {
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
//				logging.error("getHtml要转换的数据为:"+out.toString());
//				String tempString="<html><head><META HTTP-EQUIV=\"X-UA-Compatible\" CONTENT='IE=8' /><title>jatoolsPrinter打印</title><meta http-equiv=\"Content-Type\" content=\"text/html;charset=UTF-8\"><style><style> .jp-page{position:relative;box-sizing:border-box;} .jp-page td{padding:0;white-space: nowrap;border2:#ECE9D8 1px solid;font-family:Arial sans;font-size:12px;text-align:center;overflow:hidden;} .jp-no-border td{border-right:transparent 1px solid;border-bottom:transparent 1px solid;} .jp-black-border td{border-right:black 1px solid;border-bottom:black 1px solid;} .jp-black-border table{border-left:black 1px solid;border-top:black 1px solid;} .jp-text, .jp-label{font-size2:12px;white-space:nowrap} .jp-logo, .jp-text, .jp-label, .jp-html, .jp-image, .jp-barcode{position:absolute;overflow:hidden} .jp-registration-mark, .jp-text, .jp-label, .jp-html, .jp-image, .jp-barcode{position:absolute;overflow:hidden} .jp-line-horz, .jp-line-vert, .jp-table, .jp-shape{position:absolute;} .jp-label, .jp-text, .jp-table{font-family:微软雅黑;font-size:12px;} .jp-table{min-width:1px;min-height:1px;} .jp-table table{border-collapse:collapse;table-layout: fixed} .jp-auto-stretch, .jp-barcode object,.jp-barcode img, .jp-barcode embed, svg{width: 100%; height: 100%;} .jp-paper-background{position:absolute;width:100%;height:100%;} .jp-col{}.jp-page .jp-comp-4{background-color: transparent; z-index: 101; left: 88px; top: 12px; width: 107px; height: 107px; border-radius: 0px; opacity: 1; box-shadow: none; padding: 0px;}\n" + 
//						".jp-page .jp-comp-10{white-space: normal; line-height: normal; font-family: 微软雅黑; font-weight: 400; font-style: normal; text-decoration: none solid #000000; font-size: 12px; color: #000000; background-color: transparent; text-align-last: justify; z-index: 103; left: 11px; top: 20px; width: 64px; height: 23px; border-radius: 0px; opacity: 1; box-shadow: none; padding: 2px;}\n" + 
//						".jp-page .jp-comp-11{white-space: normal; line-height: normal; font-family: 微软雅黑; font-weight: 400; font-style: normal; text-decoration: none solid #000000; font-size: 12px; color: #000000; background-color: transparent; text-align-last: justify; z-index: 104; left: 12px; top: 46px; width: 69px; height: 19px; border-radius: 0px; opacity: 1; box-shadow: none; padding: 2px;}\n" + 
//						".jp-page .jp-comp-12{white-space: normal; line-height: normal; font-family: 微软雅黑; font-weight: 400; font-style: normal; text-decoration: none solid #000000; font-size: 12px; color: #000000; background-color: transparent; text-align-last: justify; z-index: 105; left: 11px; top: 71px; width: 70px; height: 17px; border-radius: 0px; opacity: 1; box-shadow: none; padding: 2px;}</style></style></head><body style=\"margin:0;\"><div id='page1' class='jp-page' style='width:150.39999999999998px; height:150.39999999999998px;'><div style='height:150.39999999999998px;width:150.39999999999998px;position: relative;float:left;'class='jp-row'> <div style='height:150.39999999999998px;width:150.39999999999998px;position: relative;float:left;'class='jp-col'> <div class='jp-barcode jp-comp-4'><img class='jatools-coder' src='data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAN4AAAAlCAYAAAAtMldtAAAAAXNSR0IArs4c6QAABC5JREFUeF7t2stuIzEMRNHO/3/0DAazyMbdwBEuLeWRNUEV60HJdj6u6/pzfY2/D4S5a647nNN4ps+t+p/WB23VlP8j4c4QavQG0TweDYAa5bvWq74Vz9W5R/l5JXhK6B1xuwyqQt7VVwur4rOaq9JL+1Q8qy4V/+Tnnxi8iuhdRleDKk69GSqjk3Gv65qur3h7yc9v8D7pVSFVmF03gOLUIGl/XRy7FoHORf5ZCZ4C0noVXuun8Uz313mrep2rCowuLJ1X59J6vvH0gOl62ihveIr84vmvuBp9V/20P6m/biVq/qbiaSF1jOoz5GnaKM/6pNSbTXU5qn7lqVkZS4mojKj4q3N1XjWu3sAVniowlS7ap+KBfLISPAWqRNAAC/8AUPWv+lTGVV121Vd+qPpUC474XAmePjmUIBrgoViDoecqD9q/MoTirPRS/vXc6oZXnKrj7ZcrlcAJoPBLkZ82l/Kv9Rpg5V9v/iqoilMD/7L+Ke3VYCrYrno1otYngi18i6jGqubSPqq7zrXlZnvaJtMB0002Ldi0wIq/CqQasdJF/aP8nFavAc5+x9ODlTgVUvFU/bWP8qDB0IWi9Ypf+al0nO6TzLXy1Kw2tAp/Wv30DaMCazC0XnXXxaF8VgGreKA+ZfDo4Df8DKBCKv7KiLsMqotM+VH+qyBpny1zlSB1Q1dnn2YgFbIKcNVHF0Gl+64+W+Zd+R3vtE2mginROq8GT+s1YFW94lRddBFXC1dxJv4pn5oVESrwrmBMG6UyRMWnBjgx6MafT0bnfceNVwmvQlbGrQKm+JW30+ZV42q98qkXQ1X/EufKjVcNrH2qm60SWPFrMBSnLgjls+o/fa4GRhec4ufgTQNSY1V41EC7hFSBlU+tV/4rnnctOJ2X9Hp6alYHK3E0wANINZbWKz/aX42reLS+WkDTN/+031TH8RtvWhg1ouJRQ1QCTwegmktxVnopzzqvBimZ6x03ngJVgat6DaqeWxlCzz2tvuKh6qMvLPXzS5zlt5qVwNMBUKKruVQwxVltbjW03kg6l/ZX/JUu5JOV4OlgSpwKM02cLoLpehI4LNa5VEf1ifpQfVLNe/sZTw/46vWVF5UHNWJ1g+m5yo8aehqP4tfAa//bp6Y2Oq1eAzBdr8Y6LWAaJL15Kv8oTtWlCiR/xqsIqvpMEz3df5qHXQulMrTyUy0sXRzJuSuf8ZQgrf8qBlIBdIOqIZRnrZ+eVwO8a1Em564ErzKECqn1avRp4ZU3Ffi0hVXxqbzpQtF69eHL+u8cvIQgVeWhvgqGLpTKuMrnNE7Fo4tsdHH8Bu+TXhWmMrRmuzKcLgLFqfzoXIpnup7wrwRveoDKECr89Ibe1b/Si4z1cKj2qepHbzAl+Sl42mu6XgWojK43YSWw8jm9aKq5dLFqveJUntUPL/H/Bbp+bB/0HQKLAAAAAElFTkSuQmCC' data-code='1234567890' data-style='type:qrcode;bar-color:#000000;autofit:true;err-level:M' data-codetype='qrcode' data-codectype='QRCode' data-codeopts='{&quot;bcid&quot;:&quot;qrcode&quot;,&quot;text&quot;:&quot;1234567890&quot;,&quot;scale&quot;:3,&quot;height&quot;:5,&quot;includetext&quot;:true,&quot;textxalign&quot;:&quot;justify&quot;,&quot;textcolor&quot;:&quot;000000&quot;,&quot;barcolor&quot;:&quot;000000&quot;,&quot;textsize&quot;:10,&quot;eclevel&quot;:&quot;M&quot;,&quot;version&quot;:&quot;5&quot;,&quot;paddingleft&quot;:0,&quot;paddingright&quot;:0,&quot;paddingtop&quot;:0,&quot;paddingbottom&quot;:0}' data-field='SN' style='width: 100%; height: 100%;'></div><div class='jp-text jp-comp-10' style='font-size: 12px;'>QTY</div><div class='jp-text jp-comp-11' style='font-size: 12px;'>MO</div><div class='jp-text jp-comp-12' style='font-size: 12px;'>SN</div></div></div></div></body></html>";
//				String returnStr = JcpHelper.convertHtmlToJcpSerialize(tempString);
				String returnStr = JcpHelper.convertHtmlToJcpSerialize(out.toString());
//						List<String> list = new ArrayList<String>();
//						list.add(out.toString());
//						infoList.add(JSON.toJSONString(list));
//				System.out.println(returnStr);
				infoList.add(returnStr);
			}
		} catch (Exception e) {
//			logging.error("getHtml异常==" + e.getMessage());
//			e.printStackTrace();
		}
		return infoList;
	}

//	public List<String> getHtmlTxt(Map<String, Object> map, double pixel, double rulerlWidth,Logger logging) {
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
//				System.out.println(out.toString());
				infoList.add(out.toString());
				// System.out.println(returnStr);
				// infoList.add(returnStr);
			}
		} catch (Exception e) {
//			logging.error("getHtmlTxt异常==" + e.getMessage());
//			e.printStackTrace();
		}
		return infoList;
	}

}
