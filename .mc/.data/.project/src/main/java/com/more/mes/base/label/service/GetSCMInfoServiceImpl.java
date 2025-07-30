
package com.more.mes.base.label.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 获取SCM信息
 * @Description 获取SCM信息
 * @ClassName GetSCMInfoServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetSCMInfoServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {

		Map<String, Object> ajaxMap = new HashMap<String, Object>();
		try {
			// SCM接口
			String dataAuth = context.getUserPrincipal().getDataAuth();
			List<Map<String, Object>> queryList = CommonMethod.getParameterInfo("G009", dataAuth);
			ajaxMap.put("scm", "");
			if (null != queryList && queryList.size() > 0) {
				String scm = queryList.get(0).get("VR_VALUE") == null ? "" : queryList.get(0).get("VR_VALUE").toString();
				ajaxMap.put("scm", scm);
			}

			Map<String, Object> deptMap = CommonMethod.getDeptInfoById(dataAuth);
			// 摩尔号
			ajaxMap.put("moerCode", "");
			queryList = CommonMethod.getParameterInfo("G010", dataAuth);
			if (null != queryList && queryList.size() > 0) {
				String moerCode = queryList.get(0).get("VR_VALUE") == null ? "" : queryList.get(0).get("VR_VALUE").toString();
				ajaxMap.put("moerCode", moerCode);
			}

			// 开关
			ajaxMap.put("scmOff", "");
			queryList = CommonMethod.getParameterInfo("G011", dataAuth);
			if (null != queryList && queryList.size() > 0) {
				String scmOff = queryList.get(0).get("VR_VALUE") == null ? "" : queryList.get(0).get("VR_VALUE").toString();
				ajaxMap.put("scmOff", scmOff);
			}
			ajaxMap.put("scmAppId", "");
			queryList = CommonMethod.getParameterInfo("G012", dataAuth);
			if (null != queryList && queryList.size() > 0) {
				String scmAppId = queryList.get(0).get("VR_VALUE") == null ? "" : queryList.get(0).get("VR_VALUE").toString();
				if (StringUtils.isNotBlank(scmAppId)) {
					ajaxMap.put("scmAppId", "*");
				}
			}
			queryList = CommonMethod.getParameterInfo("G013", dataAuth);
			if (null != queryList && queryList.size() > 0) {
				String scmAppKey = queryList.get(0).get("VR_VALUE") == null ? "" : queryList.get(0).get("VR_VALUE").toString();
				if (StringUtils.isNotBlank(scmAppKey)) {
					ajaxMap.put("scmAppKey", "*");
				}
			}
			ajaxMap.put("deptMap", deptMap);
			return (T)Result.success(ajaxMap);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("获取参数配置失败,失败原因为：" + e.getMessage());
		}
	}
}
