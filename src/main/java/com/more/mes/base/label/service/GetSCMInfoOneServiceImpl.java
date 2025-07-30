
package com.more.mes.base.label.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.common.utils.foundation.CommonMethod;

import moredev.common.cls.scm.ScmSyncUtil;

/**
 * @Title 获取SCM信息
 * @Description 获取SCM信息：SCM接口，摩尔号
 * @ClassName GetSCMInfoOneServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetSCMInfoOneServiceImpl implements FuncService
{
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
 	    Map<String, Object> ajaxMap = new HashMap<String, Object>();
		// SCM接口
		String dataAuth = context.getUserPrincipal().getDataAuth();
		List<Map<String, Object>> queryList = CommonMethod.getParameterInfo("G009",dataAuth);
		String scm =queryList.get(0).get("VR_VALUE").toString();
		ajaxMap.put("scm", scm);
		// 获取摩尔号
		String moerCode = ScmSyncUtil.getScmEnterpriseCode(dataAuth);
		ajaxMap.put("moerCode",moerCode);
		return (T)Result.success(ajaxMap);
	}
}
