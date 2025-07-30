
package com.more.mes.base.parameterconfig.sysparameterini.service;
import java.util.Date;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.base.parameterconfig.sysparameterini.dao.SysParameterIniDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 参数配置——修改保存
 * @Description 修改保存
 * @ClassName EditSaveServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-6 yuqian 创建类
 */
public class EditSaveServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	try {
			Map<String, String> parMap = DataUtils.getDataByWeb(context);
			if(parMap == null) {
				return (T)Result.fail("参数缺失");
			}
	        String vrValue = DataUtils.getString(parMap, "vrValue");
	        String id = DataUtils.getString(parMap, "id");
			if (StringUtils.isBlank(vrValue) || StringUtils.isBlank(id)) {
				return (T)Result.fail("必填参数缺失");
			}
			new SysParameterIniDao().editSaveSysParameterIni(vrValue, id,
					context.getUserPrincipal().getUserId(), new Date());
			return (T)Result.success("操作成功");
		} catch (Exception e) {
			log.error(e);
			e.printStackTrace();
			return (T)Result.fail("操作失败" + e.getMessage());
		}
	}
}
