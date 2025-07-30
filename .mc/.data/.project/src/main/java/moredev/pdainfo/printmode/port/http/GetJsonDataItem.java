
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;

import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
  * 条码标签打印 指令生成的数据去访问标签接口 返回填充好的数据项信息
 * @author lcb
 * @Date 2022年10月18日
 */
public class GetJsonDataItem implements IHttpService<Object> {

	private  DaoSupport daoSupport=ServiceFacade.getDaoSupport();
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String itemSn = "";
		String labelId = "";
		String dataAuth = "";
		itemSn = StrKit.toString(context.getRequest().getParameter("itemSn"));
		labelId = StrKit.toString(context.getRequest().getParameter("labelId"));
		dataAuth = StrKit.toString(context.getRequest().getParameter("dataAuth"));
		List<Map<String, Object>> list = getDataItem(labelId, itemSn, dataAuth);
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("json", new Gson().toJson(list));
		return Result.success(map);
	}

	/**
	 * @Description: 获取数据项信息 @return List @throws
	 */
	@SuppressWarnings("unchecked")
	private List<Map<String, Object>> getDataItem(String labelId, String itemSn, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		List<Map<String, Object>> labelList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> stockList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> dataList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> itemList = new ArrayList<Map<String, Object>>();// 标签数据项
		Map<String, Object> resMsgMap = new HashMap<String, Object>();
		// String resStr = "";
		String cldSql = "";
		boolean paramError = false;
		try {
			// 获取标签数据项信息
			String sql3 = "SELECT T.ID,T.LABEL_NAME LABEL_NAME,T.LABELCSS FROM T_CO_LABEL_TEMPLATE T WHERE T.ID=?  ";
			itemList = daoSupport.queryForMapList(sql3, new Object[] { labelId });

			Map<String, Object> labelMap = new HashMap<String, Object>();
			if (!itemList.isEmpty() && itemList != null) {
				labelMap.put("LABELCSS", itemList.get(0).get("LABELCSS"));
				dataList.add(labelMap);
			}
			//// AND T.DATA_AUTH =? 当前获取标签模板数据项不用过滤组织机构
			String sql = "SELECT DISTINCT T.Template_Id CLD_LABEL_ID,  T.ITEM_ALIAS CLD_ITEM_ALIAS, "
					+ " T.COLUMN_NAME CLD_COLUMN_NAME,  T1.DATA_ITEMS_NAME "
					+ " FROM T_CO_LABEL_DATACONFIGURE T  LEFT JOIN T_CO_LABEL_DATA_ITEMS T1 "
					+ " ON T.ITEM_ALIAS = T1.DATA_ITEMS_ALIAS " + " WHERE T.Template_Id = ?  and t1.template_id = ? "
					+ " AND T1.PICTURE_FLAG != 'Y'  ";
			labelList = daoSupport.queryForMapList(sql, new Object[] { labelId, labelId });

			String sql2 = "SELECT Sql_Text CLD_SQL,T.CODE_ALIAS CLD_CODE_ALIAS,T.NUM_ALIAS CLD_NUM_ALIAS  FROM T_CO_LABEL_DATASOURCE T WHERE T.template_id=?  ";
			map = daoSupport.queryForMap(sql2, new Object[] { labelId });// , dataAuth

			if (!(map == null) && !(map.size() == 0)) {

				String tempSql = StrKit.toString(map.get("CLD_SQL"));
				String dataAuthStr = "'" + dataAuth + "'";
				tempSql = tempSql.replace("{DATA_AUTH}", dataAuthStr);
				cldSql = StrKit.toString(map.get("CLD_SQL"));
				cldSql = tempSql;
				// String[] tempSql = cldSql.toUpperCase().split(":");
				cldSql = cldSql.replaceAll(";", "");
				cldSql = cldSql.replaceAll("\\{[^{}]+\\}", "?");
				String[] tempSqls = cldSql.split("\\?", -1);
				int tempLen = tempSqls.length - 1;
				// 20180710 判断多个参数是否一致的情况
				// String tempSql = StringUtils.toString(map.get("CLD_SQL"));
				List<String> paramList = new ArrayList<String>();
				Pattern pattern = Pattern.compile("(?<=\\{)(.+?)(?=\\})");
				Matcher matcher = pattern.matcher(tempSql);
				while (matcher.find()) {
					paramList.add(matcher.group(1));
				}
				if (tempLen != 1) {
					boolean tempFlag = false;
					String tempStr = paramList.get(0);
					for (int i = 1; i < paramList.size(); i++) {
						String tempStr2 = paramList.get(i);
						if (!tempStr.equals(tempStr2)) {
							tempFlag = true;
						}
					}
					if (tempFlag == true) {
						paramError = true;
					}
				}
				if (tempLen != 0) {
					Object[] params = new Object[tempLen];
					params[0] = itemSn;
					for (int i = 1; i < tempLen; i++) {
						params[i] = itemSn;
					}
					stockList = daoSupport.queryForMapList(cldSql, params);
				} else {
					stockList = daoSupport.queryForMapList(cldSql);
				}

				Map<String, Object> resMap = new HashMap<String, Object>();
				if (stockList != null && !stockList.isEmpty()) {
					for (int i = 0; i < labelList.size(); i++) {
						String colName = StrKit.toString(labelList.get(i).get("CLD_COLUMN_NAME"));
						// String otherName =
						// StringUtils.toString(labelList.get(i).get("CLD_ITEM_ALIAS"));
						String dataName = StrKit.toString(labelList.get(i).get("DATA_ITEMS_NAME"));

						for (int j = 0; j < stockList.size(); j++) {
							Map<String, Object> tempMap = stockList.get(j);
							for (String key : tempMap.keySet()) {
								String value = StrKit.toString(tempMap.get(key));
								if (key.equals(colName)) {
									resMap.put(dataName, value);
								}
							}
						}
					}
					resList.add(resMap);
					Map<String, Object> dataMap = new HashMap<String, Object>();
					dataMap.put("DATA_INFO", resList);
					resMsgMap.put("RES", "SUCCESS");
					dataList.add(dataMap);
					dataList.add(resMsgMap);
				} else {
					Map<String, Object> dataMap = new HashMap<String, Object>();
					dataMap.put("DATA_INFO", resList);
					dataList.add(dataMap);
					resMsgMap.put("RES", "ERROR1");
					dataList.add(resMsgMap);
				}
			} else {
				Map<String, Object> dataMap = new HashMap<String, Object>();
				dataMap.put("DATA_INFO", resList);
				dataList.add(dataMap);
				resMsgMap.put("RES", "ERROR2");
				dataList.add(resMsgMap);
			}
		} catch (Exception e) {
			Map<String, Object> dataMap = new HashMap<String, Object>();
			dataMap.put("DATA_INFO", resList);
			dataList.add(dataMap);
			resMsgMap.put("RES", "ERROR3");
			dataList.add(resMsgMap);
			e.printStackTrace();
		}
		return dataList;
	}
//
	/**
	 * @Description: 获取数据项信息 @return Map @throws
	 */
	@SuppressWarnings("unchecked")
	public Map<String, Object> getDataItemMap(String labelId, String itemSn, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		List<Map<String, Object>> labelList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> stockList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> dataList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> itemList = new ArrayList<Map<String, Object>>();// 标签数据项
		Map<String, Object> resMsgMap = new HashMap<String, Object>();
		Map<String, Object> returnMap = new HashMap<String, Object>();
		// String resStr = "";
		String cldSql = "";
		boolean paramError = false;
		try {
			// 获取标签数据项信息
			String sql3 = "SELECT T.ID,T.LABEL_NAME LABEL_NAME,T.LABELCSS FROM T_CO_LABEL_TEMPLATE T WHERE T.ID=?  ";
			itemList = daoSupport.queryForMapList(sql3, new Object[] { labelId });

			Map<String, Object> labelMap = new HashMap<String, Object>();
			if (!itemList.isEmpty() && itemList != null) {
				labelMap.put("LABELCSS", itemList.get(0).get("LABELCSS"));
				returnMap.put("LABELCSS", itemList.get(0).get("LABELCSS"));
				dataList.add(labelMap);
			}
			//// AND T.DATA_AUTH =? 当前获取标签模板数据项不用过滤组织机构
			String sql = "SELECT DISTINCT T.Template_Id CLD_LABEL_ID,  T.ITEM_ALIAS CLD_ITEM_ALIAS, "
					+ " T.COLUMN_NAME CLD_COLUMN_NAME,  T1.DATA_ITEMS_NAME "
					+ " FROM T_CO_LABEL_DATACONFIGURE T  LEFT JOIN ML_DATA_ITEMS T1 "
					+ " ON T.ITEM_ALIAS = T1.DATA_ITEMS_ALIAS " + " WHERE T.Template_Id = ?  and t1.template_id = ? "
					+ " AND T1.PICTURE_FLAG != 'Y'  ";
			labelList =  daoSupport.queryForMapList(sql, new Object[] { labelId, labelId });

			String sql2 = "SELECT Sql_Text CLD_SQL,T.CODE_ALIAS CLD_CODE_ALIAS,T.NUM_ALIAS CLD_NUM_ALIAS  FROM T_CO_LABEL_DATASOURCE T WHERE T.template_id=?  ";
			map = daoSupport.queryForMap(sql2, new Object[] { labelId });// , dataAuth

			if (!(map == null) && !(map.size() == 0)) {

				String tempSql = StrKit.toString(map.get("CLD_SQL"));
				String dataAuthStr = "'" + dataAuth + "'";
				tempSql = tempSql.replace("{DATA_AUTH}", dataAuthStr);
				cldSql = StrKit.toString(map.get("CLD_SQL"));
				cldSql = tempSql;
				// String[] tempSql = cldSql.toUpperCase().split(":");
				cldSql = cldSql.replaceAll(";", "");
				cldSql = cldSql.replaceAll("\\{[^{}]+\\}", "?");
				String[] tempSqls = cldSql.split("\\?", -1);
				int tempLen = tempSqls.length - 1;
				// 20180710 判断多个参数是否一致的情况
				// String tempSql = StringUtils.toString(map.get("CLD_SQL"));
				List<String> paramList = new ArrayList<String>();
				Pattern pattern = Pattern.compile("(?<=\\{)(.+?)(?=\\})");
				Matcher matcher = pattern.matcher(tempSql);
				while (matcher.find()) {
					paramList.add(matcher.group(1));
				}
				if (tempLen != 1) {
					boolean tempFlag = false;
					String tempStr = paramList.get(0);
					for (int i = 1; i < paramList.size(); i++) {
						String tempStr2 = paramList.get(i);
						if (!tempStr.equals(tempStr2)) {
							tempFlag = true;
						}
					}
					if (tempFlag == true) {
						paramError = true;
					}
				}
				if (tempLen != 0) {
					Object[] params = new Object[tempLen];
					params[0] = itemSn;
					for (int i = 1; i < tempLen; i++) {
						params[i] = itemSn;
					}
					stockList = daoSupport.queryForMapList(cldSql, params);
				} else {
					stockList = daoSupport.queryForMapList(cldSql);
				}

				Map<String, Object> resMap = new HashMap<String, Object>();
				if (stockList != null && !stockList.isEmpty()) {
					for (int i = 0; i < labelList.size(); i++) {
						String colName = StrKit.toString(labelList.get(i).get("CLD_COLUMN_NAME"));
						// String otherName =
						// StringUtils.toString(labelList.get(i).get("CLD_ITEM_ALIAS"));
						String dataName = StrKit.toString(labelList.get(i).get("DATA_ITEMS_NAME"));

						for (int j = 0; j < stockList.size(); j++) {
							Map<String, Object> tempMap = stockList.get(j);
							for (String key : tempMap.keySet()) {
								String value = StrKit.toString(tempMap.get(key));
								if (key.equals(colName)) {
									resMap.put(dataName, value);
								}
							}
						}
					}
					resList.add(resMap);
					Map<String, Object> dataMap = new HashMap<String, Object>();
					dataMap.put("DATA_INFO", resList);
					returnMap.put("DATA_INFO", resList);
					resMsgMap.put("RES", "SUCCESS");
					returnMap.put("RES", "SUCCESS");
					dataList.add(dataMap);
					dataList.add(resMsgMap);
				} else {
					Map<String, Object> dataMap = new HashMap<String, Object>();
					dataMap.put("DATA_INFO", resList);
					returnMap.put("DATA_INFO", resList);
					dataList.add(dataMap);
					resMsgMap.put("RES", "ERROR1");
					returnMap.put("RES", "ERROR1");
					dataList.add(resMsgMap);
				}
			} else {
				Map<String, Object> dataMap = new HashMap<String, Object>();
				dataMap.put("DATA_INFO", resList);
				returnMap.put("DATA_INFO", resList);
				dataList.add(dataMap);
				resMsgMap.put("RES", "ERROR2");
				returnMap.put("RES", "ERROR2");
				dataList.add(resMsgMap);
			}
		} catch (Exception e) {
			Map<String, Object> dataMap = new HashMap<String, Object>();
			dataMap.put("DATA_INFO", resList);
			returnMap.put("DATA_INFO", resList);
			dataList.add(dataMap);
			resMsgMap.put("RES", "ERROR3");
			returnMap.put("RES", "ERROR3");
			dataList.add(resMsgMap);
			e.printStackTrace();
		}
		return returnMap;
	}

}
