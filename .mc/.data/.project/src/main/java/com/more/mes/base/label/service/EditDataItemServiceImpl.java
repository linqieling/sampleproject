
package com.more.mes.base.label.service;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.common.tools.JsonKit;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 打印模板---修改配置信息
 * @Description 打印模板---修改配置信息
 * @ClassName EditDataItemServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class EditDataItemServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		try {
			// 获取前端传的数据 JSON格式
			String parStr = context.getRequestPostData(context.getRequest());
			if (StringUtils.isBlank(parStr)) {
				return DataUtils.fail("参数缺失");
			}
			Map<String, String> parMap = JsonKit.jsonToMap(parStr, String.class, String.class);
			if (parMap == null || parMap.size() == 0) {
				return DataUtils.fail("必传参数为空");
			}
			String id = DataUtils.getString(parMap, "id");
			String itemAlia = DataUtils.getString(parMap, "itemAlia");

			String dataAuth = context.getUserPrincipal().getDataAuth();

			String labelCount = DataUtils.getString(parMap, "labelCount");

			String barcodeItem = DataUtils.getString(parMap, "barcodeItem");

			new BussTemplateDao().editDataItem(barcodeItem, labelCount, id, itemAlia, dataAuth);

		} catch (Exception e) {
			log.error(e);
			return DataUtils.fail("修改失败" + e.getMessage());
		}
		return DataUtils.success("修改成功");
		
	}
}
