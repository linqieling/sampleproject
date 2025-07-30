
package com.more.mes.base.label.service;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequestWrapper;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.http.MultipartFile;
import com.more.fw.api.http.wrapper.MultipartRequest;
import com.more.mes.common.utils.scm.SynchroTemplateScm;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 同步离线模板
 * @Description 同步离线模板
 * @ClassName ScmZipTemplateServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class ScmZipTemplateServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		//String iframeId = context.getRequest().getParameter("iframeId");
		try {
//			if (!CommMethod.isRepeatSubmit(modelAction.getRequest())) {
//				CommMethod.rmSessionMap(modelAction.getSession(), ConstantsMc.FORM_TOKEN);
//			} else {
//				return modelAction.alertParentInfo(modelAction.getText("请不要重复提交表单！"));
//			}
//			HttpServletRequestWrapper request = (HttpServletRequestWrapper)context.getRequest();
//			MultipartFile file = ((MultipartHttpServletRequest) request.getRequest()).getFile("file");
			MultipartRequest request = (MultipartRequest)context.getRequest();
		    MultipartFile file = request.getFile("file");
			String extensionName = file.getOriginalFilename()
					.substring(file.getOriginalFilename().lastIndexOf(".") + 1);
			if (!"zip".equals(extensionName.toLowerCase())) {
				return DataUtils.fail("请选择正确的.zip文件");
			}
			Map<String, Object> map = new HashMap<String, Object>();
			String dataAuth = context.getUserPrincipal().getDataAuth();

			SynchroTemplateScm synchroTemplateScm = new SynchroTemplateScm();
			map = synchroTemplateScm.syncScmTemplateByOffLine(file, file.getOriginalFilename(), dataAuth,context);
			if (map.get("res").equals("NG")) {
				return DataUtils.fail(map.get("msg") + "");
			}
		} catch (Exception e) {
			log.error(e);
			return DataUtils.fail("离线同步标签失败" + e.getMessage());
		}
		return DataUtils.success("同步模板成功");
	}
}
