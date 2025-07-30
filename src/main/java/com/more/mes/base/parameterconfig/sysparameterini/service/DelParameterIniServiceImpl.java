
package com.more.mes.base.parameterconfig.sysparameterini.service;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.base.parameterconfig.sysparameterini.dao.SysParameterIniDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 参数配置——删除配置
 * @Description 删除配置
 * @ClassName DelParameterIniServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-3-23 yuqian 创建类
 */
public class DelParameterIniServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		try {
			Map<String, String> parMap = DataUtils.getDataByWeb(context);
			if(parMap == null) {
				return (T)Result.fail("参数不能为空");
			}
			String delId = DataUtils.getString(parMap, "ids");// 需要删除的id
			if (StringUtils.isBlank(delId)) {
				return DataUtils.fail("参数缺失");
			}
			String[] strArray = delId.split(",", -1);
			String ids = DataUtils.getString(strArray);
			List<SysParameterIni> result = new SysParameterIniDao().getSysParameterIniListByIds(ids);
			if(result == null || result.size() == 0) {
				return (T)Result.fail(ids + "   数据未找到！！！");
			}
			if(result.size() != strArray.length) {
				return (T)Result.fail("数据未查询到");
			}
			String errItem = "";
			for(SysParameterIni sysParameterIni : result) {
				if(sysParameterIni.getDelFlag() == null || sysParameterIni.getDelFlag().equals("N")) {
					errItem += sysParameterIni.getDelFlag() + ",";
				}
			}
			if(StringUtils.isNoneBlank(errItem)) {
				errItem = errItem.substring(0, errItem.lastIndexOf(","));
				return (T)Result.fail(errItem + "该参数配置不可删除");
			}
			new SysParameterIniDao().delSysParameterIniListByIds(ids);
			return (T)Result.success("删除成功");
		} catch (Exception e) {
			log.error(e);
			return (T)Result.fail("删除失败"+e.getMessage());
		}
	}
}
