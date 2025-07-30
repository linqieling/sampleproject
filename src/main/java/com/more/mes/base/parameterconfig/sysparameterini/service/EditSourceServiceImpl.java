
package com.more.mes.base.parameterconfig.sysparameterini.service;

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
 * @Title 参数配置——查看数据
 * @Description 查看数据
 * @ClassName EditSourceServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-8 yuqian 创建类
 */
public class EditSourceServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	try {
			Map<String, String> parMap = DataUtils.getDataByWeb(context);
			if(parMap == null) {
				return (T)Result.fail("参数缺失");
			}
			String id = DataUtils.getString(parMap, "id");
			if(StringUtils.isBlank(id)) {
				return (T)Result.fail("必传参数缺失");
			}
			return (T)Result.success(new SysParameterIniDao().getSysParameterIniById(id));
		} catch (Exception e) {
			log.error(e);
			e.printStackTrace();
			return (T)Result.fail("查看数据失败，失败原因为：" + e.getMessage());
		}
    }
}
