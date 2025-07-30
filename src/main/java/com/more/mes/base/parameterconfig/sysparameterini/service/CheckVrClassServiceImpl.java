
package com.more.mes.base.parameterconfig.sysparameterini.service;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.buss.orm.model.M2OperResult;
import com.more.fw.api.buss.service.ValidateFuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.base.parameterconfig.sysparameterini.dao.SysParameterIniDao;

/**
 * @Title 项目编号判重
 * @Description 项目编号判重
 * @ClassName CheckVrClassServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-4-24 yuqian 创建类
 */
public class CheckVrClassServiceImpl implements ValidateFuncService{

	@Override
	public M2OperResult valJavaFun(String formId, Map paraMap,
			ModelRequestContext context, Object... objs) {
		M2OperResult m2OperResult = new M2OperResult();
		if (paraMap == null || paraMap.get("vrClass") == null) {
			m2OperResult.setSuccess(false);
			m2OperResult.setInfo("项目编码不能为空");
		}
		String vrClass = paraMap.get("vrClass").toString();
		String dataAuth = context.getUserPrincipal().getDataAuth();
		//如果id不为空，则为修改
		if(paraMap.get("id") == null || StringUtils.isBlank(paraMap.get("id").toString())) {
			int num = new SysParameterIniDao().CheckProjectCode(vrClass, dataAuth);
			if (num != 0) {
				m2OperResult.setSuccess(false);
				m2OperResult.setInfo("项目编码重复");
			} else {
				m2OperResult.setSuccess(true);
			}
			return m2OperResult;
		}
		m2OperResult.setSuccess(true);
		return m2OperResult;
	}

}
