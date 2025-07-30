package com.more.mes.base.barcodeconfigura.func;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.barcodeconfigura.BarcodeVal;
import com.more.buss.db.barcodeconfigura.BarcodeVariables;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.barcodeconfigura.BussVariables;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 标签变量及变量值的修改类
 * @Description 标签变量及变量值的修改类
 * @ClassName EditBarcodeVariablesAction
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-14 wzy 创建类
 */
public class EditBarcodeVariablesAction implements FuncService {
	private Logger logging = LoggerFactory.getLogger(This.class);

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		// 获取组织机构
		String dataAuth = context.getUserPrincipal().getDataAuth();
		// 获取web参数
		// 获取web参数
		String dataByWeb = context.getRequestPostData();

		JSONObject jsonObject = new JSONObject(dataByWeb);
		// 获取用户
		String userId = context.getUserPrincipal().getUserId();
		try {
			BarcodeVariables variables = JsonKit.fromJson(jsonObject.get("variables").toString(),
					BarcodeVariables.class);
			BussVariables bussVariables = new BussVariables();
			if (StrKit.isNotBlank(variables.getDecimalDigits())) {
				int count = bussVariables.checkDecimalDigitsNoId(dataAuth, variables.getDecimalDigits(),
						variables.getId());
				if (count > 0) {
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("当前进制数已存在", "default_module"));
				}
			}
            //蔡仁雄，bug：36630，编辑时没必要判断变量名称是否存在，新增时判断即可，都是根据主键id更新的
//			if (StrKit.isNotBlank(variables.getVariableName())) {
//				int count = bussVariables.checkVariableName(dataAuth, variables.getVariableName());
//				if (count > 0) {
//					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("变量名称已存在", "default_module"));
//				}
//			}
			variables.setEditTime(DateKit.currentTime());
			variables.setEditUser(userId);
			context.getDaoSupport().update(variables);
			bussVariables.delBarcodeValInfo(variables.getId());
			JSONArray list = jsonObject.optJSONArray("barcodeVal");
			for (Object object : list) {
				BarcodeVal barcodeVal = JsonKit.fromJson(object.toString(), BarcodeVal.class);
				barcodeVal.setCreateTime(DateKit.currentTime());
				barcodeVal.setCreateUser(userId);
				barcodeVal.setDataAuth(dataAuth);
				barcodeVal.setId(StrKit.uuid());
				barcodeVal.setBvId(variables.getId());
				context.getDaoSupport().insert(barcodeVal);
			}
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("修改失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("修改失败", "default_module"));
		}

		return (T) Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module"));
	}

}
