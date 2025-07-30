package com.more.mes.common.utils.print;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.time.DateTimeUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Title 打印帮助类
 * @Description 打印帮助类
 * @ClassName PrintHelper
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class PrintHelper {

//	private final Log log = LogFactory.getLog(this.getClass());
	private static final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * @Description: 获取模版数据源语句
	 * @Param:
	 * @return:
	 * @Author yuqian
	 * @ChangeLog: 2022-3-31 yuqian create
	 */
	@SuppressWarnings({ "rawtypes" })
	public List<Map<String, Object>> getLabelDataSource(String labelId, ModelRequestContext context) {
		String sql = "select code_alias,num_alias,sql_text from t_co_label_datasource where template_id = ?";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { labelId });
		return queryForMapList;
	}

	/**
	 * @Description: 获取标签主数据
	 * @Param:
	 * @return:
	 * @Author yuqian
	 * @ChangeLog: 2022-3-31 yuqian create
	 */
	@SuppressWarnings({ "rawtypes" })
	public Map<String, Object> getLabelInfo(String labelId, ModelRequestContext context) {
		String sql = "select id,doc_flag,label_name,labelcss,label_row,label_col,horizontal_spacing,vertical_spacing,label_type,"
				+ "l_length,l_width,label_length,label_width,label_md5,rotate_type,rulerl_width from T_CO_LABEL_TEMPLATE where id = ?";
		return ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { labelId });
	}

	/**
	 * @Description: 获取模板字段和数据库字段映射关系
	 * @Param:
	 * @return:
	 * @Author yuqian
	 * @ChangeLog: 2022-3-31 yuqian create
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public List<Map<String, Object>> getLabelDataMap(String labelId, ModelRequestContext context) {
		String sql = "select a.TEMPLATE_ID,a.column_name,a.item_alias,b.data_items_name from t_co_label_dataconfigure a "
				+ "join T_CO_LABEL_DATA_ITEMS b on a.TEMPLATE_ID = b.template_id and a.item_alias = b.data_items_alias "
				+ "where a.TEMPLATE_ID =  ? ";
		return daoSupport.queryForMapList(sql, new Object[] { labelId });
	}

	/**
	 * @Description: 获取模版需要打印的数据
	 * @Param:
	 * @return:
	 * @Author yuqian
	 * @ChangeLog: 2022-3-31 yuqian create
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public List<Map<String, Object>> getLabelResultData(String sourceSql, String inputStr,
			ModelRequestContext context) {
		if (StringUtils.isNotEmpty(sourceSql)) {
			sourceSql = sourceSql.replace("{参数}", "'" + inputStr + "'").replace(";", "");
			return context.getDaoSupport().queryForMapList(sourceSql);
		}
		return null;
	}

	@SuppressWarnings({ "rawtypes" })
	public Map<String, Object> getLabelDetailInfo(String labelId, String inputStr, ModelRequestContext context) {
		return getLabelDetailInfo(labelId, inputStr, "", context);
	}

	/**
	 * @Description: 获取模版需要打印的数据
	 * @Param:
	 * @return:
	 * @Author yuqian
	 * @ChangeLog: 2022-3-31 yuqian create
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public List<Map<String, Object>> getLabelResultData(String sourceSql, String inputStr, String dataAuth,
			ModelRequestContext context) {
		if (StringUtils.isNotEmpty(sourceSql)) {
			String tempSql = sourceSql;
			boolean paramError = false;
			sourceSql = sourceSql.replace("{DATA_AUTH}", "'" + dataAuth + "'");
			sourceSql = sourceSql.replaceAll("\\{[^{}]+\\}", "?");
			sourceSql = sourceSql.replace(";", "");
			String[] tempSqls = sourceSql.split("\\?", -1);
			int tempLen = tempSqls.length - 1;
			// 20180710 判断多个参数是否一致的情况
			List<String> paramList = new ArrayList<String>();
			Pattern pattern = Pattern.compile("(?<=\\{)(.+?)(?=\\})");
			Matcher matcher = pattern.matcher(tempSql);
			while (matcher.find()) {
				paramList.add(matcher.group(1));
			}
			if (tempLen != 1) {
				boolean tempFlag = false;
				if (paramList != null && paramList.size() > 0) {
					String tempStr = paramList.get(0);
					for (int i = 1; i < paramList.size(); i++) {
						String tempStr2 = paramList.get(i);
						if (!tempStr.equals(tempStr2)) {
							tempFlag = true;
							break;
						}
					}
				}
				if (tempFlag == true) {
					paramError = true;
				}
			}
			if (!paramError) {
				List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
				if (tempLen != 0) {
					Object[] params = new Object[tempLen];
					params[0] = inputStr;
					for (int i = 1; i < tempLen; i++) {
						params[i] = inputStr;
					}
					list = ServiceFacade.getDaoSupport().queryForMapList(sourceSql, params);
				} else {
					list = ServiceFacade.getDaoSupport().queryForMapList(sourceSql);
				}
				if (list != null && list.size() > 0) {
					for (Map<String, Object> map : list) {
						map.put("_KEY", inputStr);
					}
				}
				return list;
			}
		}
		return null;
	}

	/**
	 * @Description: 获取模版需要打印的数据
	 * @Param:
	 * @return:
	 * @Author yuqian
	 * @ChangeLog: 2022-3-31 yuqian create
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public List<Map<String, Object>> getLabelResultData(String sourceSql, List<Object> inputStrList, String dataAuth,
			ModelRequestContext context) {
		if (StringUtils.isNotEmpty(sourceSql)) {
			// 正则表达式，匹配形如 "xxx={xxx}" 格式，其中等号前后可能有空格
			Pattern pattern = Pattern.compile("([a-zA-Z0-9_]+)\\s*=\\s*\\{([^{}]+)\\}");
			Matcher matcher = pattern.matcher(sourceSql);

			// 替换占位符为参数
			sourceSql = sourceSql.replace("{DATA_AUTH}", "'" + dataAuth + "'");
			// 遍历所有匹配项
			while (matcher.find()) {
				String fieldName = matcher.group(1); // 获取等号前的字段名，例如 item_sn
				String placeholder = matcher.group(2); // 获取花括号内的占位符，例如 ITEM_SN

				// 判断是否存在多个输入值，如果有多个，将 "=" 替换为 "IN"
				if (inputStrList.size() > 1) {
					// 替换 "= {xxx}" 为 "IN ({xxx})"，并保留花括号中的占位符
					String inClause = fieldName + " IN ({" + placeholder + "})";
					sourceSql = sourceSql.replace(matcher.group(0), inClause); // 替换整个匹配的部分
				} else {
					// 如果只有一个值，保持等号不变
					sourceSql = sourceSql.replace(matcher.group(0), fieldName + " = {" + placeholder + "}");
				}
			}

			// 后续处理逻辑（处理数据、替换占位符等）
			String placeholder = null;
			if (inputStrList.size() > 1) {
				placeholder = String.join(",", Collections.nCopies(inputStrList.size(), "?"));
			} else {
				placeholder = "?"; // 单一值情况下
			}
			for (Object param : inputStrList) {
				sourceSql = sourceSql.replaceFirst("\\{[^{}]+\\}", placeholder);
			}

			// 移除SQL中的分号，以免影响执行
			sourceSql = sourceSql.replace(";", "");

			// 执行SQL
			String[] tempSqls = sourceSql.split("\\?", -1);
			int tempLens = tempSqls.length - 1;

			List<Map<String, Object>> list = new ArrayList<>();
			if (tempLens != 0) {
				Object[] params;
				if (tempLens > inputStrList.size()) {
					List<Object> list2 = new ArrayList<>();
					for (int i = 0; i < tempLens / inputStrList.size(); i++) {
						list2.addAll(inputStrList);
					}
					params = list2.toArray();
				} else {
					params = inputStrList.toArray();
				}
				list = ServiceFacade.getDaoSupport().queryForMapList(sourceSql, params);
			} else {
				list = ServiceFacade.getDaoSupport().queryForMapList(sourceSql);
			}
			return list;
		}
		return null;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public Map<String, Object> getLabelDetailInfo(String labelId, List<Object> inputStrList, String dataAuth,
			ModelRequestContext context) {
		Map<String, Object> mMainInfo = getLabelInfo(labelId, context);
		if (mMainInfo == null)
			return null;
		List<Map<String, Object>> labelDataSource = getLabelDataSource(labelId, context);
		if (null == labelDataSource || labelDataSource.size() == 0) {
			return null;
		}
		Map<String, Object> map = labelDataSource.get(0);
		String sourceSql = map.get("sql_text") + "";
		List<Map<String, Object>> mResultList = getLabelResultData(sourceSql, inputStrList, dataAuth, context);
//        log.info("[PrintHelper]:getLabelDetailInfo -----------------> sourceSql:" + sourceSql);
//        log.info("[PrintHelper]:getLabelDetailInfo -----------------> inputStrList:" + inputStrList);
		List<Map<String, Object>> mDataMapList = getLabelDataMap(labelId, context);
		List<Map<String, Object>> mDataList = new ArrayList<Map<String, Object>>();
		if (mResultList != null && mResultList.size() > 0) {
			mResultList.forEach(mResult -> {
				Map<String, Object> mMap = new HashMap<String, Object>();
				mDataMapList.forEach(mData -> {
					if ((mData.get("data_items_name") + "").trim().equals("拆分人员")) {
						mMap.put(mData.get("data_items_name") + "",
								context.getUserPrincipal().getUserDetails().getName());
					} else if (mData.get("data_items_name").equals("拆分时间")) {
						mMap.put(mData.get("data_items_name") + "", DateTimeUtil.getStringDate());
					} else {
						mMap.put(mData.get("data_items_name") + "", mResult.get(mData.get("column_name")) + "");
					}
					mMap.put("_KEY", inputStrList.get(0));
				});
				mDataList.add(mMap);
			});
		}
		Map mResultMap = new HashMap();
		mResultMap.put("labelData", mMainInfo);
		mResultMap.put("resultList", mDataList);
		return mResultMap;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public Map<String, Object> getLabelDetailInfo(String labelId, String inputStr, String dataAuth,
			ModelRequestContext context) {
		List<Object> inputStrList = new ArrayList<Object>();
		inputStrList.add(inputStr);
		return getLabelDetailInfo(labelId, inputStrList, dataAuth, context);
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public Map<String, Object> getLabelDetailInfo(String labelId, ModelRequestContext context) {
		Map mMainInfo = getLabelInfo(labelId, context);
		List<Map<String, Object>> mDataList = new ArrayList<Map<String, Object>>();
		Map mResultMap = new HashMap();
		mResultMap.put("labelData", mMainInfo);
		mResultMap.put("resultList", mDataList);
		return mResultMap;
	}

	/**
	 * @Description: 获取模版需要打印的数据
	 * @Param:
	 * @return:
	 * @Author yuqian
	 * @ChangeLog: 2022-3-31 yuqian create
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public List<Map<String, Object>> getLabelResultData(String sourceSql, String inputStr, String dataAuth) {
		if (StringUtils.isNotEmpty(sourceSql)) {
			String tempSql = sourceSql;
			boolean paramError = false;
			sourceSql = sourceSql.replace("{DATA_AUTH}", "'" + dataAuth + "'");
			sourceSql = sourceSql.replaceAll("\\{[^{}]+\\}", "?");
			sourceSql = sourceSql.replace(";", "");
			String[] tempSqls = sourceSql.split("\\?", -1);
			int tempLen = tempSqls.length - 1;
			// 20180710 判断多个参数是否一致的情况
			List<String> paramList = new ArrayList<String>();
			Pattern pattern = Pattern.compile("(?<=\\{)(.+?)(?=\\})");
			Matcher matcher = pattern.matcher(tempSql);
			while (matcher.find()) {
				paramList.add(matcher.group(1));
			}
			if (tempLen != 1) {
				boolean tempFlag = false;
				if (paramList != null && paramList.size() > 0) {
					String tempStr = paramList.get(0);
					for (int i = 1; i < paramList.size(); i++) {
						String tempStr2 = paramList.get(i);
						if (!tempStr.equals(tempStr2)) {
							tempFlag = true;
							break;
						}
					}
				}
				if (tempFlag == true) {
					paramError = true;
				}
			}
			if (!paramError) {
				List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
				if (tempLen != 0) {
					Object[] params = new Object[tempLen];
					params[0] = inputStr;
					for (int i = 1; i < tempLen; i++) {
						params[i] = inputStr;
					}
					list = daoSupport.queryForMapList(sourceSql, params);
				} else {
					list = daoSupport.queryForMapList(sourceSql);
				}
				if (list != null && list.size() > 0) {
					for (Map<String, Object> map : list) {
						map.put("_KEY", inputStr);
					}
				}
				return list;
			}
		}
		return null;
	}

	public Map<String, Object> getLabelDetailInfo(String labelId, String inputStr, String dataAuth, String userName) {
		Map<String, Object> mMainInfo = getLabelInfo(labelId, null);
		if (mMainInfo == null)
			return null;
		Map<String, Object> labelDataSource = getLabelDataSource(labelId);
		if (null == labelDataSource) {
			return null;
		}
		String sourceSql = labelDataSource.get("sql_text") == null ? "" : labelDataSource.get("sql_text").toString();
		List<Map<String, Object>> mResultList = getLabelResultData(sourceSql, inputStr, dataAuth);
		List<Map<String, Object>> mDataMapList = getLabelDataMap(labelId, null);
		List<Map<String, Object>> mDataList = new ArrayList<Map<String, Object>>();
		if (mResultList != null && mResultList.size() > 0) {
			mResultList.forEach(mResult -> {
				Map<String, Object> mMap = new HashMap<String, Object>();
				mDataMapList.forEach(mData -> {
					if (mData.get("DATA_ITEMS_NAME").toString().trim().equals("拆分人员")) {
						mMap.put(mData.get("DATA_ITEMS_NAME").toString(), userName);
					} else if (mData.get("DATA_ITEMS_NAME").equals("拆分时间")) {
						mMap.put(mData.get("DATA_ITEMS_NAME").toString(),
								new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(new Date()));
					} else {
						mMap.put(mData.get("DATA_ITEMS_NAME").toString(), mResult.get(mData.get("COLUMN_NAME")));
					}
				});
				mDataList.add(mMap);
			});
		}
		Map<String, Object> mResultMap = new HashMap<String, Object>();
		mResultMap.put("labelData", mMainInfo);
		mResultMap.put("resultList", mDataList);
		return mResultMap;
	}

	public Map<String, Object> getLabelDetailInfo(String labelId) {
		Map<String, Object> mMainInfo = getLabelInfo(labelId, null);
		List<Map<String, Object>> mDataList = new ArrayList<Map<String, Object>>();
		Map<String, Object> mResultMap = new HashMap<String, Object>();
		mResultMap.put("labelData", mMainInfo);
		mResultMap.put("resultList", mDataList);
		return mResultMap;
	}

	public Map<String, Object> getLabelDetailInfo(String labelId, String inputStr) {
		return getLabelDetailInfo(labelId, inputStr, null);
	}

	/**
	 * @Description: 获取模版数据源语句
	 * @Param:
	 * @return:
	 * @Author yuqian
	 * @ChangeLog: 2022-5-12 yuqian create
	 */
	public Map<String, Object> getLabelDataSource(String labelId) {
		String sql = "select code_alias,num_alias,sql_text from t_co_label_datasource where template_id = ? ";
		return daoSupport.queryForMap(sql, new Object[] { labelId });
	}
}
