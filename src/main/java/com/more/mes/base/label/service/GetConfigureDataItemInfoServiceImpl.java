
package com.more.mes.base.label.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 打印模板---获取已配置的数据项配置信息
 * @Description 打印模板---获取已配置的数据项配置信息
 * @ClassName GetConfigureDataItemInfoServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetConfigureDataItemInfoServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		HttpServletRequest request = context.getRequest();
		String labelId = request.getParameter("labelId");
		String itemAlias = request.getParameter("itemAlias");
		String type = request.getParameter("type");
		String dataAuth = context.getUserPrincipal().getDataAuth();
		Map<String, Object> map = new HashMap<String, Object>();
		List<Map<String, Object>> itemList = null;
		List<Map<String, Object>> tempList = null;
		String resStr = "";
		try {
			BussTemplateDao bussTemplate = new BussTemplateDao();
			if (!"item".equals(type)) {
				itemList = bussTemplate.getLabelDataconfigureList(labelId, dataAuth, null, "1", context);
				map = bussTemplate.getLabelDataconfigureMap(labelId, dataAuth, null, "1");
			} else {
				itemList = bussTemplate.getLabelDataconfigureList(labelId, dataAuth, itemAlias, "2", context);
				map = bussTemplate.getLabelDataconfigureMap(labelId, dataAuth, itemAlias, "2");
			}
		} catch (Exception e) {
			log.error(e);
			return DataUtils.fail("ERROR" + e.getMessage());
		}

		// CommMethod.listToEscapeJs(itemList);
		// modelAction.setAjaxList(itemList);
		// ommMethod.mapToEscapeJs(map);
		// modelAction.setAjaxMap(map);
		// modelAction.setAjaxString(resStr);
		// return modelAction.AJAX;
		return DataUtils.CommonData(itemList);
	}
}
