package com.more.mes.base.barcodeconfigura.func;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.base.barcodeconfigura.BussVariables;

/**
 * @Title 获取条码变量明细信息
 * @Description 获取条码变量明细信息
 * @ClassName GetBarcodeValInfo
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-14 wzy 创建类
 */
public class GetBarcodeValInfo implements FuncService {

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		String dataByWeb = context.getRequestPostData();

		JSONObject jsonObject = new JSONObject(dataByWeb);
		String id = jsonObject.get("id").toString();
		BussVariables variables = new BussVariables();
		return (T) Result.success(variables.getBarcodeValInfo(id));
	}

}
