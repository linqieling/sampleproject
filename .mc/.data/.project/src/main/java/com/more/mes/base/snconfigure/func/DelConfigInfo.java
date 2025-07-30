
package com.more.mes.base.snconfigure.func;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.mes.base.snconfigure.func.config.ConfigOperation;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 条码管理--删除条码配置信息
 * @Description 删除条码配置信息
 * @ClassName DelConfigInfo
 * @Author luoqinghan
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-28 luoqinghan 创建类
 */
public class DelConfigInfo implements FuncService {
	private final Log log = LogFactory.getLog(This.class);

	/**
	 * 操作功能类源码
	 * 
	 * @context 业务模型相关请求上下文
	 * @return T
	 */
	@Override
	public <T> T exeFunc(ModelRequestContext context) {

		HttpServletRequest request = context.getRequest();
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			// 需要删除的id
			String jsonStr = context.getRequestPostData(request);
			if (StringUtils.isBlank(jsonStr)) {
				return (T) Result.fail("条码配置信息删除参数不得为空");
			}
			JSONObject jsonObject = new JSONObject(jsonStr);
			String optJSONArray = jsonObject.optString("delId");
			if (Objects.isNull(optJSONArray) || optJSONArray.length() < 1) {
				return (T) Result.fail("条码配置信息删除未指定需要删除的条码配置");
			}
			List<String> delIdList = new ArrayList<String>();
			delIdList.add(optJSONArray);
//				int num = new PackTacticsConnectDao().checkLabelId(null,null,optJSONArray);
//				if(num != 0) {
//					throw new N2MachineException("选中的条码配置规则已使用，不能删除");
//				}
//			
			UserDetail userDetails = context.getUserPrincipal().getUserDetails();
			if (Objects.isNull(userDetails)) {
				return (T) Result.fail("未获取到当前登录人信息");
			}
			String dataAuth = context.getUserPrincipal().getDataAuth();

			// 判断条码配置是否有被引用,如果有被引用到是不能被删除的
			DaoSupport daoSupport = context.getDaoSupport();
			ConfigOperation configOperation = new ConfigOperation(daoSupport);
			// 判断条码配置是否有被引用
			String type = "1";
			boolean configHasReference = configOperation.configHasReferenceByType(type, delIdList, dataAuth);
			if (configHasReference) {
				return (T) Result.fail("生成规则已被引用,无法删除");
			}

			// 没有具体引用后开始进行删除操作
			JdbcTransactionDefinition transactionDefinition = context.getTransactionSupport()
					.getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = context.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			// 删除配置明细数据
			configOperation.delConfigByBatch(delIdList, dataAuth);
			// 删除配置数据
			configOperation.delConfigDetailByBatch(delIdList, dataAuth);

			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			log.error("【刪除条码配置信息】刪除失败，失败原因：" + e.getMessage(), e);
			return (T) Result.fail("条码配置信息刪除失败");
		}
		return (T) Result.success("删除成功");
	}
}
