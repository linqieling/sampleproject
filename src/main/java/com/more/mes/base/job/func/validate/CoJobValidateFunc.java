
package com.more.mes.base.job.func.validate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.orm.model.M2OperResult;
import com.more.fw.api.buss.service.ValidateFuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Description:工种保存校验
 * @version 1.0
 * @author hqj
 * @date 2022年11月15日13:32:58
 */
public class CoJobValidateFunc implements ValidateFuncService{

	private static final Logger LOGGER = LoggerFactory.getLogger(CoJobValidateFunc.class);
  /**
   * 有效性验证类源码
   * @param formId 表单ID
   * @param paraMap 页面表单传参
   * @param context 业务模型相关请求上下文
   * @param objs 其它传参
   * @return M2OperResult 效验结果返回对象
   */
	@Override
	public M2OperResult valJavaFun(String formId, Map paraMap,
			ModelRequestContext context, Object... objs) {
		String jobName = StrKit.toString(paraMap.get("jobName"));
		String dataAuth = StrKit.toString(paraMap.get("dataAuth"));
		String id = (String) paraMap.get("id");
		if (StrKit.isBlank(dataAuth)) {
			dataAuth = context.getUserPrincipal().getDataAuth();
		}
		DaoSupport daoSupport = context.getDaoSupport();
		String selectSql = "SELECT COUNT(0) FROM T_CO_JOB WHERE JOB_NAME = ? AND DATA_AUTH = ?";
		List<Object> paramList = new ArrayList<Object>();
		paramList.add(jobName);
		paramList.add(dataAuth);
		if (StrKit.isNotBlank(id)) {
			selectSql += " AND ID != ?";
			paramList.add(id);
		}
		int count = daoSupport.queryForInt(selectSql, paramList.toArray());
		if (count > 0) {
			return new M2OperResult(false, ServiceFacade.getMessageSource().getProText("当前工种名称已存在，请勿重复添加", "default_module"));
		}
		return new M2OperResult(true);
	}

}
