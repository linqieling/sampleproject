
package com.more.mes.base.snconfigure.func;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.mes.base.snconfigure.func.config.ConfigOperation;
import com.more.mes.base.snconfigure.func.dto.BarcodeConfigDto;
import com.more.mes.base.snconfigure.vo.BarcodeConfigDetailVo;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 条码管理--获取条码配置明细数据
 * @Description 获取条码配置明细数据
 * @ClassName GetConfigDetails
 * @Author luoqinghan
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-28 luoqinghan 创建类
 */
public class GetConfigDetails implements FuncService {
	private final Log log = LogFactory.getLog(This.class);

	@Override
	public <T> T exeFunc(ModelRequestContext context) {

		HttpServletRequest request = context.getRequest();
		DaoSupport daoSupport = context.getDaoSupport();
		try {
			String dataAuth = context.getUserPrincipal().getDataAuth();
			if (StringUtils.isBlank(dataAuth)) {
				return (T) Result.fail("当前登录人组织机构获取不存在");
			}
			String jsonStr = context.getRequestPostData(request);
			if (StringUtils.isBlank(jsonStr)) {
				return (T) Result.fail("获取条码配置明细参数不得为空");
			}
			BarcodeConfigDto queryBean = JsonKit.fromJson(jsonStr, BarcodeConfigDto.class);
			String dataId = queryBean.getId();
			if (StringUtils.isBlank(dataId)) {
				return (T) Result.fail("未指定条码配置信息，无法获取条码配置明细");
			}

			ConfigOperation configOperation = new ConfigOperation(daoSupport);
			List<BarcodeConfigDetailVo> configDetailList = configOperation.getConfigDetailList(dataId, dataAuth);
			Map<String, Object> map = new HashMap<String, Object>();
			if (CollectionUtils.isEmpty(configDetailList)) {
				return (T) Result.success(map);
			}
			map.put("controlFlag", configDetailList.get(0).getIsControl());
			map.put("configDetailList", configDetailList);
			return (T) Result.success(map);

		} catch (Exception e) {
			log.error("【获取条码配置明细信息】获取失败，失败原因：" + e.getMessage(), e);
			return (T) Result.fail("获取条码配置明细信息失败");
		}
	}
}
