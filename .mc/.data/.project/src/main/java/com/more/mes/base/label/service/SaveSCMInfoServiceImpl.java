
package com.more.mes.base.label.service;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.base.parameterconfig.sysparameterini.dao.SysParameterIniDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 保存，修改SCM接口信息，在参数配置中
 * @Description 保存，修改SCM接口信息，在参数配置中
 * @ClassName SaveSCMInfoServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class SaveSCMInfoServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			// 文本框中修改的SCM信息:SCM接口，摩尔号
			String scmAPI = DataUtils.getString(dataMap, "scmApi");
			String moreDoc = DataUtils.getString(dataMap, "moreDoc");
			String dataAuth = DataUtils.getString(dataMap, "dataAuth");
			String isScm = DataUtils.getString(dataMap, "isScm");
			String scmAppId = DataUtils.getString(dataMap, "scmAppid");
			String scmAppKey = DataUtils.getString(dataMap, "scmAppkey");
			isScm = StringUtils.isBlank(isScm) || isScm.equals("N") ? "0" : "1";
			SysParameterIniDao bussParameter = new SysParameterIniDao();
			bussParameter.editParameterInfo("G009", StringUtils.isBlank(scmAPI)?"":scmAPI, dataAuth);
			bussParameter.editParameterInfo("G010", StringUtils.isBlank(moreDoc)?"":moreDoc, dataAuth);
			bussParameter.editParameterInfo("G011", isScm, dataAuth);
			if (!scmAppId.equals("*")) {
				bussParameter.editParameterInfo("G012", scmAppId, dataAuth);
			}
			if (!scmAppKey.equals("*")) {
				bussParameter.editParameterInfo("G013", scmAppKey, dataAuth);
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("修改失败，失败原因为：" + e.getMessage());
		}
		return DataUtils.success("修改成功");

	}
}
