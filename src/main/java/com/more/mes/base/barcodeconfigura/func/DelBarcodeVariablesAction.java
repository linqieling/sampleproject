package com.more.mes.base.barcodeconfigura.func;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.barcodeconfigura.BussVariables;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 删除条码变量
 * @Description 删除条码变量
 * @ClassName DelBarcodeVariablesAction
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-14 wzy 创建类
 */
public class DelBarcodeVariablesAction implements FuncService {
	private Logger logging = LoggerFactory.getLogger(This.class);

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		HttpServletRequest request = context.getRequest();
		String requestPostData = context.getRequestPostData(request);
		try {
			JSONObject jsonObject = null;
			if (StrKit.isNotEmpty(requestPostData)) {
				jsonObject = new JSONObject(requestPostData);
			} else {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("参数不能为空", "default_module"));
			}
			JSONArray list = jsonObject.optJSONArray("id");
			BussVariables variables = new BussVariables();
			for (Object bvId : list) {
				variables.hasUseInSnConfigure(bvId.toString());
				variables.delBarcodeValInfo(bvId.toString());
				variables.delVariablesInfo(bvId.toString());
			}
		} catch (Exception e) {
			logging.error("删除失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("删除失败:", "default_module") + e.getMessage());
		}
		return (T) Result.success(ServiceFacade.getMessageSource().getProText("删除成功", "default_module"));
	}

}
