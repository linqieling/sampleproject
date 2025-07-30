
package com.more.mes.base.label.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.common.utils.cloud.CloudTemplateSync;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.scm.SynchroTemplateScm;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 同步云标签模板
 * @Description 同步云标签模板
 * @ClassName SynchroLableServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class SynchroLableServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(SynchroLableServiceImpl.class);
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		Map<String,Object> map = new HashMap<String, Object>();
		try {
			HttpServletRequest request = context.getRequest();
			String dataAuth = request.getSession().getAttribute("mcDataAuth").toString();
			String pageType = request.getParameter("pageType");
			if (pageType.equals("label"))
		      {
				String type = request.getParameter("type");
				//String dataAuth = request.getParameter("dataAuth");
				
				// type 1==> 全部同步云标签， 2 ==》单个云标签同步					
				if("1".equals(type)) {
					map = CloudTemplateSync.syncCloudTemplateAll(dataAuth);
				}else {
					String id = request.getParameter("id");
					map= CloudTemplateSync.ReSyncTemplateById(id,dataAuth);
				}
		      }
		      else
		      {
		    	  SynchroTemplateScm synchroTemplateScm = new SynchroTemplateScm();
		    	  map = synchroTemplateScm.synchroTemplate(context);
		      }
			
			 if(map.get("res").equals("OK")) {
				 String alertMsg1 = "新增成功";
					map.put("alertMsg", (String) CommonMethod.msgPopData( alertMsg1).get("alertMsg"));
					map.put("title", (String) CommonMethod.msgPopData( alertMsg1).get("title"));
					map.put("width", (String) CommonMethod.msgPopData(alertMsg1).get("width"));
					map.put("height", (String) CommonMethod.msgPopData( alertMsg1).get("height"));
					map.put("time", (String) CommonMethod.msgPopData( alertMsg1).get("time"));
			 }
		} catch (Exception e) {
			log.error(e);
			map.put("res", "error");
			map.put("msg", "同步云标签失败");
			return DataUtils.CommonData(map);
		}
		return DataUtils.CommonData(map);
	}
}
