
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.BussCodePrint;
import moredev.common.cls.JcpHelper;
import moredev.common.cls.PdaPrintHelper;
import moredev.common.cls.ScmTempPrint;
import moredev.common.cls.commonmode.CommonMethod;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.more.buss.db.split.PrintLog;
import com.more.fw.api.http.IHttpService;

/**
  * 根据标签ID获取标签打印信息
 * @author lcb
 * @Date 2022年10月19日
 */
public class WisGetPrintDataInfo implements IHttpService<Object> {

	private  DaoSupport daoSupport=ServiceFacade.getDaoSupport();
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		 // 用户名
        String name = context.getRequest().getParameter("name");
        // 语言
        String languageType = context.getRequest().getParameter("languageType");
        // 当前IP
        String currentIp = context.getRequest().getParameter("custRequestIp");
        // 组织机构
        String dataAuth = context.getRequest().getParameter("dataAuth");
        // 标签id
        String labelId = context.getRequest().getParameter("labelId");
        // 数据id
        String dataId = context.getRequest().getParameter("dataId");
        // 像素
        String pixelString = context.getRequest().getParameter("pixel");
        if (StrKit.isEmpty(name)) {
          return Result.fail(ResponseCode.BAD_REQUEST, "用户名不能为空");
        }

        if (StrKit.isEmpty(languageType)) {
          languageType = "zh_CN";
        }

        if (StrKit.isEmpty(dataAuth)) {
          return Result.fail(ResponseCode.BAD_REQUEST, "组织机构不能为空");
        }
        
        if (StrKit.isEmpty(labelId)) {
          return Result.fail(ResponseCode.BAD_REQUEST, "标签不能为空");
        }
        
        if (StrKit.isEmpty(dataId)) {
            return Result.fail(ResponseCode.BAD_REQUEST, "数据id不能为空");
          }

		double pixel = StrKit.isBlank(pixelString) ? 1.0 : Double.valueOf(pixelString);
				
				List<String> fileTextList = new ArrayList<String>();
					try {
						Map<String, Object> printMap = BussCodePrint.getPrintInfoById(dataId);
						Map<String, Object> map = new HashMap<String, Object>();
						if (printMap != null && !printMap.isEmpty()) {
							map.put("printInfo", printMap.get("PRINT_CONTEENT"));
						}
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
						String rulerlWidth = "";
						String rotateType = "";
						if (itemMap != null) {
							labelType = StrKit.isBlank((String)itemMap.get("LABEL_TYPE")) ? ""
									: (String)(itemMap.get("LABEL_TYPE"));
							labelCss = StrKit.isBlank((String)itemMap.get("LABELCSS")) ? ""
									: (String)(itemMap.get("LABELCSS"));
							labelWidth = itemMap.get("LABEL_WIDTH") == null ? ""
									: StrKit.toString(itemMap.get("LABEL_WIDTH"));
							labelLength = itemMap.get("LABEL_LENGTH") == null ? ""
									: StrKit.toString(itemMap.get("LABEL_LENGTH")+"");
							lWidth = itemMap.get("L_WIDTH") == null ? "" : StrKit.toString(itemMap.get("L_WIDTH"));
							lLength = itemMap.get("L_LENGTH") == null ? "" : StrKit.toString(itemMap.get("L_LENGTH"));
							labelRow = itemMap.get("LABEL_ROW") == null ? "" : StrKit.toString(itemMap.get("LABEL_ROW"));
							labelCol = itemMap.get("LABEL_COL") == null ? "" : StrKit.toString(itemMap.get("LABEL_COL"));
							rotateType = itemMap.get("rotate_type") == null ? "0" : StrKit.toString(itemMap.get("rotate_type"));
							verticalSpacing = itemMap.get("VERTICAL_SPACING") == null ? ""
									: StrKit.toString(itemMap.get("VERTICAL_SPACING"));
							horizontalSpacing = itemMap.get("HORIZONTAL_SPACING") == null ? ""
									: StrKit.toString(itemMap.get("HORIZONTAL_SPACING"));
							isDocFlag = StrKit.isBlank((String)itemMap.get("IS_DOC_FLAG")) ? ""
									: StrKit.toString(itemMap.get("IS_DOC_FLAG"));
							rulerlWidth = itemMap.get("RULERL_WIDTH") == null ? ""
									: StrKit.toString(itemMap.get("RULERL_WIDTH"));
							
//							labelCss = StrKit.isBlank((String)itemMap.get("LABELCSS")) ? ""
//									: StrKit.toString(itemMap.get("LABELCSS"));
//							labelWidth = itemMap.get("LABEL_WIDTH") == null ? ""
//									: StrKit.toString(itemMap.get("LABEL_WIDTH"));
//							labelLength = itemMap.get("LABEL_LENGTH") == null ? ""
//									: StrKit.toString(itemMap.get("LABEL_LENGTH"));
//							lWidth = itemMap.get("L_WIDTH") == null ? "" : StrKit.toString(itemMap.get("L_WIDTH"));
//							lLength = itemMap.get("L_LENGTH") == null ? "" : StrKit.toString(itemMap.get("L_LENGTH"));
//							labelRow = itemMap.get("LABEL_ROW") == null ? "" : StrKit.toString(itemMap.get("LABEL_ROW"));
//							labelCol = itemMap.get("LABEL_COL") == null ? "" : StrKit.toString(itemMap.get("LABEL_COL"));
//							rotateType = itemMap.get("rotate_type") == null ? "0" : StrKit.toString(itemMap.get("rotate_type"));
//							verticalSpacing = itemMap.get("VERTICAL_SPACING") == null ? ""
//									: StrKit.toString(itemMap.get("VERTICAL_SPACING"));
//							horizontalSpacing = itemMap.get("HORIZONTAL_SPACING") == null ? ""
//									: StrKit.toString(itemMap.get("HORIZONTAL_SPACING"));
//							isDocFlag = StrKit.isBlank((String)itemMap.get("IS_DOC_FLAG")) ? ""
//									: StrKit.toString(itemMap.get("IS_DOC_FLAG"));
						}
						List<Map<String, Object>> tempList = new ArrayList<Map<String, Object>>();
						List<String> itemSnList = new ArrayList<String>();
						if (printMap != null) {
							System.out.println("printMap.get(PRINT_CONTEENT)="+printMap.get("PRINT_CONTEENT"));
							HashMap<String,Object> contentMap=new Gson().fromJson(printMap.get("PRINT_CONTEENT").toString(), new TypeToken<HashMap<String, Object>>() {
							}.getType());
							
							List<HashMap<String,Object>> contentList=(List<HashMap<String, Object>>) contentMap.get("Content");
								for (Map<String,Object> obj2 : contentList) {
									if (obj2 != null) {
										String itemSn = StrKit.isBlank(obj2.get("条码").toString()) ? ""
												: StrKit.toString(obj2.get("条码"));
										if (!"".equals(itemSn)) {
											itemSnList.add(itemSn);
											if (!"2".equals(labelType)) {
												// 旧模板
												GetJsonDataItem getJsonData = new GetJsonDataItem();
												Map<String, Object> dataItemMap = getJsonData.getDataItemMap(labelId, itemSn,
														dataAuth);
												if (dataItemMap != null) {
													String tempRes = StrKit.isBlank((String)dataItemMap.get("RES")) ? ""
															: StrKit.toString(dataItemMap.get("RES"));
													if ("SUCCESS".equals(tempRes)) {
														tempList.addAll(
																(List<Map<String, Object>>) dataItemMap.get("DATA_INFO"));
													}
												}
											}
										}
									}
								}
							
							if ("2".equals(labelType)) {
								// 新模板
								int count = 0;
								Map<String, Object> labMap = new HashMap<String, Object>();
								List<Map> leblist = new ArrayList<Map>();
								PdaPrintHelper printHelper = new PdaPrintHelper();
								for (int i = 0; i < itemSnList.size(); i++) {
									Map<String, Object> labelMap = printHelper.getLabelDetailInfo(labelId, itemSnList.get(i),
											dataAuth,name);
									
									if (labelMap==null || labelMap.size()==0) {
										return Result.fail(ResponseCode.BAD_REQUEST,"未找到模板打印的数据");
									}
									List<Map> list1 = (List<Map>) labelMap.get("resultList");
									
									if (list1==null || list1.size()==0) {
										return Result.fail(ResponseCode.BAD_REQUEST,"未找到模板打印的数据");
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
								tempMap.put("rulerl_width",( StrKit.isBlank(rulerlWidth)?1.0: Double.valueOf(rulerlWidth))/100);
								tempMap.put("rotate_type", rotateType);
								getHtmlMap.put("labelData", tempMap);
								getHtmlMap.put("subList", null);
								getHtmlMap.put("resultList", leblist);
								ScmTempPrint scmTempPrint = new ScmTempPrint();
								Map<String, Object> generateHtmlMap = scmTempPrint.generateHtml(getHtmlMap, 1, 0,"2");
								List<String> printStringList = getHtml(generateHtmlMap);
								fileTextList = getHtmlTxt(generateHtmlMap,pixel,StrKit.isBlank(rulerlWidth)?1.0: Double.valueOf(rulerlWidth));
								if (printStringList != null && printStringList.size() != 0) {
									map.put("LABELCSS", printStringList);
								} else {
									map.put("LABELCSS", "");
								}
							} else {
								map.put("LABELCSS", labelCss);
								map.put("DATA_INFO", tempList);
							}
						}
						map.put("labelType", labelType);
						Map<String, Object> maps = CommonMethod.saveFileUrl(map,"/fs/public","/buss/comp/temp/printer",fileTextList,context);
						if (maps.get("falseMsg")!=null) {
							return Result.fail(ResponseCode.SERVER_ERROR,maps.get("falseMsg"));
						}
						List<String> pathList =(List<String>) maps.get("fileList");
						map.put("photo", pathList);
						PrintLog printLog=new PrintLog();
						printLog.setId(dataId);
						printLog.setTemplateId(labelId);
						daoSupport.insertOrUpdate(printLog);
						return Result.success(map);
					} catch (Exception e) {
						return Result.fail(e.getMessage());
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
				out.append("<body>");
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
	
	public List<String> getHtmlTxt(Map<String, Object> map,double pixel,double rulerlWidth) {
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
				//out.append("<style>");
				out.append(map.get("styleInfo"));
				//out.append("</style>");
				out.append("</head>");
				out.append("<body style=\"margin:0;\">");
				double scale=pixel/(rulerlWidth/100);
				out.append("<div style=\"transform-origin:0 0;transform: scale("+scale+")\">");
				out.append(bodyList.get(i));
				out.append("</div>");
				out.append("</body></html>");
				//String returnStr = JcpHelper.convertHtmlToJcpSerialize(out.toString());
				//List<String> list = new ArrayList<String>();
				//list.add(out.toString());
				System.out.println(out.toString());
				infoList.add(out.toString());
				//System.out.println(returnStr);
				//infoList.add(returnStr);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return infoList;
	}
}
