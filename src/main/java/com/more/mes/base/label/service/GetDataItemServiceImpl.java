
package com.more.mes.base.label.service;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 打印模板----获取数据项配置信息
 * @Description 打印模板----获取数据项配置信息
 * @ClassName GetDataItemServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetDataItemServiceImpl implements FuncService
{
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		HttpServletRequest request = context.getRequest();
		String itemAlia =request.getParameter("itemAlia");
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String id = request.getParameter("id");
		Map<String, Object> map= new BussTemplateDao().getdataItemsMap(id, dataAuth, itemAlia);
		return DataUtils.CommonData(map);
	}
}
