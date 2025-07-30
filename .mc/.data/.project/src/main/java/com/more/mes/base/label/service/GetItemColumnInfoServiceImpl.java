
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
import com.more.fw.api.result.Result;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 打印模板----获取数据项配置列名
 * @Description 打印模板----获取数据项配置列名
 * @ClassName GetItemColumnInfoServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetItemColumnInfoServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	Map<String, String> dataMap = DataUtils.getDataByWeb(context);
    	if(dataMap == null || StringUtils.isBlank(DataUtils.getString(dataMap, "labelSql"))) {
    		return DataUtils.fail("必传参数为空");
    	}
		String labelSql = DataUtils.getString(dataMap, "labelSql");
		Map<String, Object> map = new HashMap<String, Object>();
		List<String> itemList2 = new ArrayList<String>();
		String resStr = "";
		//MsHTranMan tran=  BussService.getHbTran();
		try {
			List<JdbcField> mList = new BussTemplateDao().checkAnalyseSql(labelSql);
			if (null != mList && mList.size() > 0) { 
				for (JdbcField field : mList) {
					itemList2.add(field.getName());

				}
			} else {
				resStr = "EMPTY_ERROR";
			}
		} catch (Exception e) {
			log.error(e);
			String msg = e.getMessage();
			if(msg.indexOf("ERROR") != -1) {
				msg = msg.substring(msg.indexOf("ERROR"),msg.length());
			}
			int colonIndex = msg.lastIndexOf(":");
			String msg1 = msg.substring(colonIndex + 1);
			String aa = "表或视图";
			boolean contains = msg1.contains(aa);
			if (contains) {
				return (T)Result.fail(msg1);
			}
			return (T)Result.fail(msg);
		}
		String alertMsg1 = "解析成功";
		map.put("alertMsg", (String) CommonMethod.msgPopData(alertMsg1).get("alertMsg"));
		map.put("title", (String) CommonMethod.msgPopData(alertMsg1).get("title"));
		map.put("width", (String) CommonMethod.msgPopData(alertMsg1).get("width"));
		map.put("height", (String) CommonMethod.msgPopData(alertMsg1).get("height"));
		map.put("time", (String) CommonMethod.msgPopData(alertMsg1).get("time"));
		map.put("itemList2",itemList2);
//		modelAction.setAjaxMap(map);
//		itemList2 = removeDuplicate(itemList2);
//		modelAction.setAjaxList(itemList2);
//		modelAction.setAjaxString(resStr);
//		return modelAction.AJAX;
		return DataUtils.CommonData(map);
	}

	public List removeDuplicate(List list) {
		for (int i = 0; i < list.size() - 1; i++) {
			for (int j = list.size() - 1; j > i; j--) {
				if (list.get(j).equals(list.get(i))) {
					list.remove(j);
				}
			}
		}
		return list;
	}
}
