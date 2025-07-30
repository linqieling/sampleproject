package com.more.mes.base.barcodeconfigura.func;

import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.base.barcodeconfigura.BussVariables;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 获取条码变量信息
 * @Description 获取条码变量信息
 * @ClassName GetBarcodeVariablesAction
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-14 wzy 创建类
 */
public class GetBarcodeVariablesAction implements FuncService {
	private Logger logging = LoggerFactory.getLogger(This.class);

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		// 获取web参数
		String dataByWeb = context.getRequestPostData();

		JSONObject jsonObject = new JSONObject(dataByWeb);
		String dataAuth = jsonObject.get("dataAuth").toString();
		String userId = context.getUserPrincipal().getUserId();
		BussVariables variables = new BussVariables();
		List<Map<String, Object>> resMap = variables.getVariablesInfo(dataAuth, userId);
		resMap = MapKeyToUpperCase.upperCaseMapList(resMap);
		return (T) Result.success(resMap);
	}
}
