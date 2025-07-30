
package com.more.mes.base.label.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.base.parameterconfig.sysparameterini.dao.SysParameterIniDao;
import com.more.mes.common.utils.cloud.CloudTemplateSync;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 保存，修改云标签信息，在参数配置中
 * @Description 保存，修改云标签信息，在参数配置中
 * @ClassName SaveCloudTagServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 * 
 */
public class SaveCloudTagServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			HttpServletRequest request = context.getRequest();
			
			String dataAuth = request.getParameter("dataAuth");
			String address = request.getParameter("address");
			String loginName = request.getParameter("loginName");
			String password = request.getParameter("password");
			
			Map<String,String> result =	CloudTemplateSync.cloudLogin(dataAuth,address, loginName, password);
					//CloudBase.cloudLogin(address,loginName,password);
			
			if(result.get("res").equals("NG")) {
				return DataUtils.fail(result.get("msg"));
			}
			
			SysParameterIniDao BussMethod= new SysParameterIniDao();
			
			BussMethod.editParameterInfo("G001", address);
			
			BussMethod.editParameterInfo("G002", loginName);
			
			BussMethod.editParameterInfo("G003", password);
			
			
			
			
			String alertMsg1 = "修改成功";
			map.put("alertMsg", (String) CommonMethod.msgPopData( alertMsg1).get("alertMsg"));
			map.put("title", (String) CommonMethod.msgPopData( alertMsg1).get("title"));
			map.put("width", (String) CommonMethod.msgPopData(alertMsg1).get("width"));
			map.put("height", (String) CommonMethod.msgPopData( alertMsg1).get("height"));
			map.put("time", (String) CommonMethod.msgPopData( alertMsg1).get("time"));
			map.put("returnMsg", "addSucc");
			
		} catch (Exception e) {
			map.put("returnMsg", "addError");
			log.error(e);
			return DataUtils.fail("addError");
		}
		return DataUtils.CommonData(map);
	}
}
