
package com.more.mes.base.barcodeconfig.rule;

import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.mes.base.barcodeconfig.vo.BarCodeRuleVo;

import net.bytebuddy.asm.Advice;

public class GetBarcodeRuleDetailCopy559371 implements FuncService {
	private final Log log = LogFactory.getLog(Advice.This.class);

	/**
	 * 操作功能类源码
	 *
	 * @return T
	 * @context 业务模型相关请求上下文
	 */
	@Override
	public <T> T exeFunc(ModelRequestContext context) {

		try {
			HttpServletRequest request = context.getRequest();
			String jsonStr = context.getRequestPostData(request);
			if (StringUtils.isBlank(jsonStr)) {
				return (T) Result.fail("获取条码规则明细信息参数不得为空");
			}
			JSONObject jsonObject = new JSONObject(jsonStr);
			String id = jsonObject.optString("id");
			if (StringUtils.isBlank(id)) {
				return (T) Result.fail("未指定需要查询明细信息的条码规则");
			}
			UserDetail userDetails = context.getUserPrincipal().getUserDetails();
			if (Objects.isNull(userDetails)) {
				return (T) Result.fail("未获取到当前登录人信息");
			}
			String dataAuth = context.getUserPrincipal().getDataAuth();

			DaoSupport daoSupport = context.getDaoSupport();
			RuleOperation ruleOperation = new RuleOperation(daoSupport);

			BarCodeRuleVo barCodeRuleDetailById = ruleOperation.getBarCodeRuleDetailById(id, dataAuth);
			return (T) Result.success(barCodeRuleDetailById);
		} catch (Exception e) {
			log.error("【查询条码校验规则明细信息】查询失败，失败原因：" + e.getMessage(), e);
			return (T) Result.fail("查询失败，失败原因：" + e.getMessage());
		}
	}
}
