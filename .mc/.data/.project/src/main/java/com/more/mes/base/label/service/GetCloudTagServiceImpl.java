
package com.more.mes.base.label.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 获取云标签信息
 * @Description 获取云标签信息：标签地址，登录账号，密码
 * @ClassName GetCloudTagServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 * 
 */
public class GetCloudTagServiceImpl implements FuncService
{
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		// 返回参数
		Map<String, Object> map = new HashMap<String, Object>();
		// 组织机构
		HttpServletRequest request = context.getRequest();
		String dataAuth = request.getSession().getAttribute("mcDataAuth").toString();
		
		CommonMethod CommonMethod = new CommonMethod();
		
		// 标签地址
		List<Map<String, Object>> queryList = CommonMethod.getParameterInfo("G001", dataAuth,context);
		if (null != queryList && queryList.size() > 0) {
			map.put("CLOUDTAGADDRESS", queryList.get(0).get("VR_VALUE"));
		}

		// 登录名
		queryList = CommonMethod.getParameterInfo("G002", dataAuth,context);
		if (null != queryList && queryList.size() > 0) {
			map.put("LOGINNAME", queryList.get(0).get("VR_VALUE"));
		}

		// 密码
		queryList = CommonMethod.getParameterInfo("G003", dataAuth,context);
		if (null != queryList && queryList.size() > 0) {
			map.put("PASSWORD", queryList.get(0).get("VR_VALUE"));
		}

		return DataUtils.success(new JSONObject(map).toString());
	}
}
