
package com.more.mes.base.label.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.model.JdbcField;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 摩尔打印模板----获取数据项配置信息
 * @Description 摩尔打印模板----获取数据项配置信息
 * @ClassName GetMoerItemInfoServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetMoerItemInfoServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	Map<String, Object> resMap = new HashMap<String, Object>();
		try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			if(dataMap == null || StringUtils.isBlank(DataUtils.getString(dataMap, "labelId"))) {
				return DataUtils.fail("必传参数为空");
			}
			String labelId = DataUtils.getString(dataMap, "labelId");
			Map<String, Object> map = new HashMap<String, Object>();
			List<Map<String, Object>> itemList = new ArrayList<Map<String, Object>>();
			List<Map<String, Object>> newItemList = new ArrayList<Map<String, Object>>();
			
			String dataAuth = String.valueOf(DataUtils.getString(dataMap, "dataAuth"));
			String sqlText = null;
			List<Object> sqlItemList = null;

			Map<String, Object> itemLogMap = new HashMap<String, Object>();
			BussTemplateDao bussTemplate = new BussTemplateDao();
			itemLogMap = bussTemplate.getLabelDataconfigureMap(labelId, dataAuth, null, "1");

			// 获取数据项
			itemList = bussTemplate.getMoreItemData(labelId);
			// T.DATA_ITEMS_NAME,T.DATA_ITEMS_ALIAS
			if (null != itemList && itemList.size() > 0) {
				// 獲取数据项底下得数据源
				for (int i = 0; i < itemList.size(); i++) {
					Map<String, Object> itemMap = itemList.get(i);
					itemMap.put("isCheckFlag", "N");
					itemMap.put("sqlHtml", "");
					itemMap.put("sqlItemList", null);
					itemMap.put("moreSourceList", null);
					String dataItemsAlias = itemMap.get("DATA_ITEMS_ALIAS").toString();

//								List<Map<String, Object>> moreSourceList = bussTemplate.getLabelMoreSource(labelId, dataItemsAlias);
//								if (null != moreSourceList && moreSourceList.size() > 0) {
//									itemMap.put("isCheckFlag", "Y");
//									itemMap.put("moreSourceList", moreSourceList);
//									String sqlHtml = DataUtils.getMapString(moreSourceList.get(0), "SQL_TEXT");
//									if (StringUtils.isNotBlank(sqlHtml)) {
//										List<Object> sqlAlisList = bussTemplate.getItemAlias(sqlHtml);
//										itemMap.put("sqlHtml", sqlHtml);
//										itemMap.put("sqlItemList", sqlAlisList);
					//
//									}
//								}
					// zy 2023.08.10 修改判断是否为子级数据源的逻辑
					if (StrKit.isNotBlank(itemMap.get("LIST_SOURCE_FLAG"))
							&& itemMap.get("LIST_SOURCE_FLAG").toString().equals("Y")) {
						itemMap.put("isCheckFlag", "Y");
						List<Map<String, Object>> moreSourceList = bussTemplate.getLabelMoreSource(labelId,
								dataItemsAlias);
						if (null != moreSourceList && moreSourceList.size() > 0) {
							itemMap.put("moreSourceList", moreSourceList);
							String sqlHtml = DataUtils.getMapString(moreSourceList.get(0), "SQL_TEXT");
							if (StringUtils.isNotBlank(sqlHtml)) {
								List<Object> sqlAlisList = bussTemplate.getItemAlias(sqlHtml);
								itemMap.put("sqlHtml", sqlHtml);
								itemMap.put("sqlItemList", sqlAlisList);

							}
						}
					}
					newItemList.add(itemMap);
				}
			}
			resMap.put("sqlItemList", sqlItemList);
			resMap.put("itemList", newItemList);
			if (null != itemLogMap && itemLogMap.size() > 0) {
				// 获取解析后的下拉框
				if (itemLogMap.get("SQL_TEXT") != null) {
					sqlText = itemLogMap.get("SQL_TEXT").toString();
					resMap.put("sqlText", sqlText);
					resMap.put("itemLogMap", itemLogMap);
					sqlItemList = bussTemplate.getItemAlias(sqlText);
				}
			}

			resMap.put("itemLogMap", itemLogMap);
			resMap.put("sqlText", sqlText);
			try {
				ArrayList<String> itemList2 = new ArrayList<String>();
				List<JdbcField> mList = new BussTemplateDao().checkAnalyseSql(sqlText);
				if (null != mList && mList.size() > 0) { 
					for (JdbcField field : mList) {
						itemList2.add(field.getName());
					}
				}
				resMap.put("sqlItemList", itemList2);
			} catch (Exception e) {
				resMap.put("sqlItemList", null);
			}
			

			return (T)Result.success(resMap);
		} catch (Exception e) {
			log.error(e);
			return (T) Result.fail(ResponseCode.SERVER_ERROR.getCode(), "获取数据失败,失败原因为：" + e.getMessage(), resMap);
		}
	}
}
