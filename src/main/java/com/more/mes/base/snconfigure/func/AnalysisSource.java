package com.more.mes.base.snconfigure.func;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.mes.base.snconfigure.BussSnConfig;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 编码生成配置----解析数据源
 * @Description 编码生成配置----解析数据源
 * @ClassName AnalysisSource
 * @Author wzy
 * @Copyright: Copyright © 2011-2020 morewis
 * @ChangeLog: 2022-9-16 wzy 创建类
 * 
 */
public class AnalysisSource implements FuncService {
	private Logger log = LoggerFactory.getLogger(This.class);

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		HttpServletRequest request = context.getRequest();
		try {
			DaoSupport daoSupport = context.getDaoSupport();
			String jsonStr = context.getRequestPostData(request);
			if (StringUtils.isBlank(jsonStr)) {
				return (T) Result.fail("条码配置信息解析参数不得为空");
			}
			JSONObject jsonObject = new JSONObject(jsonStr);
			String configureType = jsonObject.optString("configureType", null);
			String configureVal = jsonObject.optString("configureVal", null);
			if (StringUtils.isAnyBlank(configureType, configureVal)) {
				return (T) Result.fail("数据源类型或解析文本不得为空");
			}
			if (Objects.deepEquals("2", configureType)) {
				// 数据源是SQL类型
				String tempSql = "";
				String sql = "";

				try {
					configureVal = configureVal.trim();
					configureVal = configureVal.toUpperCase();
					configureVal = configureVal.replaceAll("\\s{1,}", " ");
					configureVal = configureVal.replaceAll(";", "");
					tempSql = configureVal.replaceAll("\\{[^{}]+\\}", "''");
				} catch (Exception e) {
					log.error("【解析条码配置明细数据源】SQL脚本格式解析异常，异常原因：" + e.getMessage(), e);
					return (T) Result.fail("解析SQL脚本时，格式错误。解析失败");
				}

				try {
					List<Map<String, Object>> queryForMapListMsRowMapper = daoSupport
							.queryForMapListMsRowMapper(tempSql, null);
				} catch (Exception e) {
					log.error("【解析条码配置明细数据源】SQL脚本执行异常，异常原因：" + e.getMessage(), e);
					return (T) Result.fail("SQL脚本执行异常：SQLERROR");
				}

			} else if (Objects.deepEquals("3", configureType)) {
				// 数据源是存储过程类型
				if (configureVal.indexOf("(") == -1) {
					return (T) Result.fail("存储过程格式不正确");
				}
				configureVal = configureVal.toUpperCase();
				configureVal = configureVal.replaceAll("\\([^{}]+\\)", "");
				// 校验该存储过程是否存在,如果不存在则解析失败

				List<Map<String, Object>> userSource = BussSnConfig.getUserSource(configureVal);
				if (userSource.isEmpty() || userSource == null) {
					return (T) Result.fail("存储过程不存在");
				}
			} else {
				return (T) Result.fail("此数据源类型暂不支持解析操作");
			}

		} catch (Exception e) {
			log.error("【解析条码配置明细数据源】解析失败，失败原因：" + e.getMessage(), e);
			return (T) Result.fail("解析条码配置明细数据源失败");
		}

		return (T) Result.success("解析成功");
	}

}
