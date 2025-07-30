
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.BussCodePrint;
import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.PDAConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.more.fw.api.http.IHttpService;

/**
  * 回填SN对应的信息（根据SN获取标签模板数据项和数据源信息）
 * 
 * @author lcb
 * @Date 2022年10月19日
 */
public class SnPrintInfo implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		// 返回map对象
		Map<String, Object> result = new HashMap<String, Object>();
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
		// 物料SN
		String itemSn = context.getRequest().getParameter("itemSn");
		// 1、条码重打 2、拆分打印 3、自定义打印
		String type = context.getRequest().getParameter("type");

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}

		if (StrKit.isEmpty(labelId)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("标签模板ID不能为空",languageType));
		}

		if (StrKit.isEmpty(itemSn)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("物料SN不能为空",languageType));
		}

		try {
//	                GetItemStockInfo getitemstockinfo=new GetItemStockInfo();
			List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
			Map<String, Object> map = new HashMap<String, Object>();
			String resss = getTemplateInfo(labelId, dataAuth, itemSn, type, list, daoSupport,languageType);
			if (list.size() > 0 && !"OK".equals(resss)) {
				map = list.get(list.size() - 1);
				list.remove(list.size() - 1);
			}
			if (!"OK".equals(resss)) {
				return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString(resss,languageType));
			} else {
				result.put("contents", list);//filterContents
				result.put("map", map);
				return Result.success(result);
			}
		} catch (Exception e) {
			return Result.fail(ResponseCode.BAD_REQUEST, ServiceFacade.getMessageSource().getProText(PDAConstants.optError, "default_module"));
		}
	}

	public String getTemplateInfo(String labelId, String dataAuth, String itemSn, String type,
			List<Map<String, Object>> resList, DaoSupport daoSupport,String languageType) {
		Map<String, Object> map = new HashMap<String, Object>();
//	        List<Map<String, Object>> tempList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> stockList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> labelList = new ArrayList<Map<String, Object>>();// 标签数据项

		String resStr = "OK"; // 返回验证的结果
		String cldSql = "";
		boolean paramError = false;
		boolean paramError2 = false;
		try {
			// 获取标签的数据项和标签模板的条码数据项字段的对应信息
			labelList = BussCodePrint.getLabelDataInfo(labelId, dataAuth);
			// 获取模板数据源 物料料号（CODE_ALIAS）和物料数量（NUM_ALIAS） 的字段
			map = BussCodePrint.getLabelSourceInfo(labelId, dataAuth);
			// 获取物料拆分流水号
//	            Map<String, Object> tempMap2 = new HashMap<String, Object>();
//	            tempMap2 = BussMethod.getItemSplitInfo(itemSn, dataAuth);
//	            if (tempMap2 != null && tempMap2.size() != 0) {
//	                map.put("MAX_LOT", tempMap2.get("MAX_LOT"));
//	            }
//	            else {
//	                map.put("MAX_LOT", "0");
//	            }

			Map<String, Object> tempMap3 = new HashMap<String, Object>();
			//// 标签张数计算项 LABEL_COUNT ='Y'
			tempMap3 = BussCodePrint.getItemsNameInfo(labelId, dataAuth);
			if (tempMap3 != null && tempMap3.size() != 0) {
				map.put("DATA_ITEMS_NUM", tempMap3.get("DATA_ITEMS_NAME"));
			} else {
				map.put("DATA_ITEMS_NUM", "数量");
			}

			// type 1、条码重打 2、拆分打印 3、自定义打印
			if ("2".equals(type)) {
				// 判断该物料是否已冻结，如果已冻结则不允许拆分动作
				List<Map<String, Object>> list = BussCodePrint.getWmsStockInfo(itemSn, dataAuth, "1");
				if (null != list && list.size() > 0) {
					return CommonMethod.getMulLaguageString("物料已冻结不允许拆分",languageType);
				}
			}

			String tempSql = StrKit.toString(map.get("SQL_TEXT"));
			String dataAuthStr = "'" + dataAuth + "'";

			tempSql = tempSql.replace("{DATA_AUTH}", dataAuthStr);// 组织机构替换
			cldSql = tempSql;
			cldSql = cldSql.replaceAll(";", "");
			cldSql = cldSql.replaceAll("\\{[^{}]+\\}", "?");
			String[] tempSqls = cldSql.split("\\?", -1);
			int tempLen = tempSqls.length - 1;
			// 20180710 判断多个参数是否一致的情况
			List<String> paramList = new ArrayList<String>();
			Pattern pattern = Pattern.compile("(?<=\\{)(.+?)(?=\\})");
			Matcher matcher = pattern.matcher(tempSql);
			while (matcher.find()) {
				paramList.add(matcher.group(1));
			}
			if (tempLen != 1 && tempLen !=0) {
				boolean tempFlag = false;
				String tempStr = paramList.get(0);
				for (int i = 1; i < paramList.size(); i++) {
					String tempStr2 = paramList.get(i);
					if (!tempStr.equals(tempStr2)) {
						tempFlag = true;
						break;
					}
				}
				if (tempFlag == true) {
					paramError = true;
					return CommonMethod.getMulLaguageString("传入参数个数与数据源配置不一致",languageType); // SQL解析错误
				}
			}
			Object[] params = new Object[tempLen];
			if (params.length>0) {
				params[0] = itemSn;
				for (int i = 1; i < tempLen; i++) {
					params[i] = itemSn;
				}
			}
			
			stockList = daoSupport.queryForMapList(cldSql, params); // 执行标签数据源SQL
			if (stockList != null && !stockList.isEmpty()) {
				if ("3".equals(type)) {
					// 清单打印
					for (int i = 0; i < labelList.size(); i++) {
						String dataItemName = StrKit.toString(labelList.get(i).get("DATA_ITEMS_NAME"));
						String colName = StrKit.toString(labelList.get(i).get("COLUMN_NAME"));
						String otherName = StrKit.toString(labelList.get(i).get("ITEM_ALIAS"));
						Map<String, Object> resMap = new HashMap<String, Object>();

						for (int j = 0; j < stockList.size(); j++) {
							Map<String, Object> tempMap = stockList.get(j);
							for (String key : tempMap.keySet()) {
								String value = StrKit.toString(tempMap.get(key));
								if (key.equals(colName)) {
									resMap.put("CLD_ITEM_ALIAS", otherName);
									resMap.put("CLD_ITEM_VALUE", value);
									resMap.put("CLD_COLUMN_NAME", dataItemName);
								}
							}
						}
						// 获取模板数据项数据源配置
						List<Map<String, Object>> itemList = BussCodePrint.getLabelItemInfo(labelId, otherName,
								dataAuth);
						if (null != itemList && !itemList.isEmpty()) {
							paramError2 = false;
							List<Map<String, Object>> tempList2 = BussCodePrint.getDataconfigureInfo(labelId, otherName,
									dataAuth);
							String itemSql2 = StrKit.toString(tempList2.get(0).get("SQL_TEXT"));

							String dataAuthStr2 = "'" + dataAuth + "'";
							itemSql2 = itemSql2.replace("{DATA_AUTH}", dataAuthStr2);

							resMap.put("CLD_DISPLAY_WAY", itemList.get(0).get("DISPLAY_WAY"));
							resMap.put("CLD_COLUMN_NAME", dataItemName);
							itemSql2 = itemSql2.replaceAll(";", "");
							itemSql2 = itemSql2.replaceAll("\\{[^{}]+\\}", "?");
							while (matcher.find()) {
								paramList.add(matcher.group(1));
							}
							if (tempLen != 1) {
								boolean tempFlag = false;
								String tempStr = paramList.get(0);
								for (int k = 1; k < paramList.size(); k++) {
									String tempStr2 = paramList.get(k);
									if (!tempStr.equals(tempStr2)) {
										tempFlag = true;
										break;
									}
								}
								if (tempFlag == true) {
									paramError2 = true;
									return "传入参数个数与数据源配置不一致"; // SQL解析错误
								}
							}
							Object[] params2 = new Object[tempLen];
							params2[0] = itemSn;
							for (int k = 1; k < tempLen; k++) {
								params2[k] = itemSn;
							}
							List<Map<String, Object>> stockList2 = new ArrayList<Map<String, Object>>();
							stockList2 = daoSupport.queryForMapList(itemSql2, params2);
							if (stockList2 != null && !stockList2.isEmpty()) {
								resMap.put("CLD_TITLE_INFO", itemList);
								resMap.put("CLD_ITEM_INFO", stockList2);
							}
						} else {
							resMap.put("CLD_DISPLAY_WAY", "0");
							resMap.put("CLD_TITLE_INFO", null);
							resMap.put("CLD_ITEM_INFO", null);
						}

						resList.add(resMap);
					}
				} else {
					// 条码打印 拆分打印
					for (int i = 0; i < labelList.size(); i++) {
						String colName = StrKit.toString(labelList.get(i).get("COLUMN_NAME"));
						String otherName = StrKit.toString(labelList.get(i).get("ITEM_ALIAS"));
						Map<String, Object> resMap = new HashMap<String, Object>();
						for (int j = 0; j < stockList.size(); j++) {
							Map<String, Object> tempMap = stockList.get(j);
							for (String key : tempMap.keySet()) {
								String value = StrKit.toString(tempMap.get(key));
								if (key.equals(colName)) {
									resMap.put("CLD_ITEM_ALIAS", otherName);
									resMap.put("CLD_ITEM_VALUE", value);
									resMap.put("CLD_COLUMN_NAME", colName);
								}
							}
						}
						resList.add(resMap);
					}
				}
			} else {
				resStr = "物料SN不存在,请更换";
			}
		} catch (Exception e) {
			resStr = "未知错误";
		}
		if ("".equals(cldSql) || cldSql == null) {
			resStr = "未配置数据源";
		}
		if (stockList == null || stockList.isEmpty()) {
			if (!"".equals(cldSql) && cldSql != null) {
				// 拆分打印 数据源配置错误
				resStr = "数据源配置错误或物料SN不存在";
			}
		}
		if (paramError == true || paramError2 == true) {
			// 参数个数错误
			resStr = "传入参数个数与数据源配置不一致";
		}
		resList.add(map);
		return resStr;
	}
}