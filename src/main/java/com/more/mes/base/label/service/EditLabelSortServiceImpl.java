
package com.more.mes.base.label.service;

import java.util.Date;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.common.tools.JsonKit;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 打印模板---修改模板分类
 * @Description 打印模板---修改模板分类
 * @ClassName EditLabelSortServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class EditLabelSortServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
//		HttpServletRequest request = modelAction.getRequest();
//		String formId = request.getParameter("formId");
//		if (StringUtils.isBlank(formId)) {
//			formId = request.getParameter("formIds");
//		}
//		String iframeId = request.getParameter("iframeId");
		try {
//			if (!CommMethod.isRepeatSubmit(request))
//		    {
//		        CommMethod.rmSessionMap(modelAction.getSession(), ConstantsMc.FORM_TOKEN);
//		    }else
//		      {
//		        return modelAction.alertParentInfo(modelAction.getText("请不要重复提交表单"));
//		      }

			// 获取前端传的数据 JSON格式
			String parStr = context.getRequestPostData(context.getRequest());
			if(StringUtils.isBlank(parStr)) {
				return DataUtils.fail("参数缺失");
			}
			Map<String, String> parMap = JsonKit.jsonToMap(parStr, String.class, String.class);
			if(parMap == null || parMap.size() == 0) {
				return DataUtils.fail("必传参数为空");
			}
			String id = DataUtils.getString(parMap, "id");
			
			String labelName = DataUtils.getString(parMap, "labelName");
			String labelSort = DataUtils.getString(parMap, "labelSort");
			String dataAuth = context.getUserPrincipal().getDataAuth();

			LabelTemplate labelTemplate = new LabelTemplate();
			labelTemplate.setId(id);
			labelTemplate.setLabelName(labelName);
			labelTemplate.setLabelSort(labelSort);
			labelTemplate.setCreateUser(context.getUserPrincipal().getUserId());
			labelTemplate.setDataAuth(dataAuth);
			labelTemplate.setEditUser(context.getUserPrincipal().getUserId());
			labelTemplate.setEditTime(new Date());
			new BussTemplateDao().editMlTemplateSort(labelTemplate);
		}catch (Exception e) {
			log.error(e);
			return DataUtils.fail("修改失败" + e.getMessage());
		}
		return DataUtils.success("修改成功");
	}
}
