
package com.more.mes.base.parameterconfig.sysparameterini.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.parameterconfig.sysparameterini.dao.SysParameterIniDao;

/**
 * @Title 参数配置——模板展示查询
 * @Description 获取表单提交数据等
 * @ClassName ParameterIniServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-6 yuqian 创建类
 */
public class ParameterIniServiceImpl implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		try {
			HttpServletRequest request = context.getRequest();
			CommModelService commModelService = context.getCommModelService();
			// 前端的查询条件对象
			CommSearchDto commSearchDto = commModelService.getCommSearch(request);
			// 组织机构id
			String dataAuth = commSearchDto.getDataAuth();
			if (StrKit.isBlank(dataAuth)) {
				dataAuth = context.getUserPrincipal().getDataAuth();
			}
			List<WhereDto> list = commSearchDto.getSearchParaList();
			return (T) Result.success(new SysParameterIniDao().getSysParameterIniVoList(list, dataAuth));
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return (T) Result.fail("模板展示查询失败，失败原因为：" + e.getMessage());
		}
	}
}
