
package com.more.mes.base.label.service;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.scm.SynchroTemplateScm;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 同步云标签模板
 * @Description 同步云标签模板
 * @ClassName SynchroScmLableServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class SynchroScmLableServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			SynchroTemplateScm synchroTemplateScm = new SynchroTemplateScm();
			map = synchroTemplateScm.synchroTemplate(context);
			if (map.get("res").equals("OK")) {
				String alertMsg1 = "新增成功";
				map.put("alertMsg", (String) CommonMethod.msgPopData(alertMsg1).get("alertMsg"));
				map.put("title", (String) CommonMethod.msgPopData(alertMsg1).get("title"));
				map.put("width", (String) CommonMethod.msgPopData(alertMsg1).get("width"));
				map.put("height", (String) CommonMethod.msgPopData(alertMsg1).get("height"));
				map.put("time", (String) CommonMethod.msgPopData(alertMsg1).get("time"));
				return DataUtils.success(new JSONObject(map).toString());
			}
			return DataUtils.fail("同步云标签失败");
		} catch (Exception e) {
			// TODO: handle exception
			log.error(e);
			map.put("res", "error");
			map.put("msg", "同步云标签失败");
			return DataUtils.fail("同步云标签失败");
		}
	}
}
