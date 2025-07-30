package moredev.configinfo.snmanager.web.handler;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.snconfigure.func.config.ConfigOperation;

/**
*
* @author 张庭枫
* 2023-06-26
*/
@DynamicDeleteHandler(pageCode = "standard_d1c8a7e9c3504fa28822ec8e014a7f0e",areaCode = "table_aag6t7ms3qa")
public class SnManagerDelete extends AbstractDeleteHandlerAdapter{
	
	private static final Logger LOGGER = LoggerFactory.getLogger(SnManagerDelete.class);
	
	/**
	* 数据接收处理,可以得到浏览器提交的body参数
	* <br/>可以做一些Http的头部校验
	*
	* @param context 请求上下文
	* @return requestBody请求体
	* @throws Exception 异常
	*/
	@Override
	public String dataAccept(OpenRequestContext context) throws Exception {
		return super.dataAccept(context);
	}

	/**
	* 数据绑定处理，可以得到由body参数转化的视图对象
	* <br/>可以对请求的数据做些处理，比如根据一些条件进行增减
	*
	* @param context     请求上下文
	* @param requestBody 请求体
	* @return 视图对象
	* @throws Exception 异常
	*/
	@Override
	public List<DeleteForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}

	/**
	* 数据转换处理，可以得到由视图对象转化的领域对象
	*
	* @param context  请求上下文
	* @param formList 视图对象
	* @return 领域对象
	* @throws Exception 异常
	*/
	@Override
	public List<DeleteFormDomain> convertToDomain(OpenRequestContext context, List<DeleteForm> formList) throws Exception {
		return super.convertToDomain(context, formList);
	}

	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的数据是否在行权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}

	/**
	* 数据删除处理
	* <br/> 将领域对象删除，如果页面数据源有关联表，删除主表时级联删除子表数据
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 结果
	* @throws Exception 异常
	*/
	@Override
	public Object delete(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList) throws Exception {
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			// 需要删除的id
			if (domainList.size() < 1) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("条码配置信息删除未指定需要删除的条码配置","default_module"));
			}
			List<String> delIdList = domainList.stream().map(item -> {
				return item.getDomain().getId();
			}).collect(Collectors.toList());
//			delIdList.add(optJSONArray);
			UserDetail userDetails = context.getUserPrincipal().getUserDetails();
			String dataAuth = context.getUserPrincipal().getDataAuth();

			// 判断条码配置是否有被引用,如果有被引用到是不能被删除的
			DaoSupport daoSupport = context.getDaoSupport();
			ConfigOperation configOperation = new ConfigOperation(daoSupport);
			// 判断条码配置是否有被引用
			String type = "1";
			boolean configHasReference = configOperation.configHasReferenceByType(type, delIdList, dataAuth);
			if (configHasReference) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("生成规则已被引用,无法删除","default_module"));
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
			LOGGER.error("【刪除条码配置信息】刪除失败，失败原因：" + e.getMessage(), e);
			return Result.fail(ServiceFacade.getMessageSource().getProText("刪除失败","default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("删除成功","default_module"));
	}
//		return super.delete(context, formList, domainList);

	/**
	* 数据删除完成后处理
	* <br/>在delete方法完成后执行，本方法不在delete方法事务内，运行报错不会回滚已删除的数据
	* <br/>本方法默认在一个新的事务中，如果本方法执行抛出异常，则本方法事务回滚
	* <br/>若要禁用本方法的事务行为，可以在方法上增加注解:@DisableSysTransaction,或者使用try--catch代码块使本方法不会抛出任何异常
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	* @since 4.2.2
	*/
	@Override
	public void deleteCompleted(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList) throws Exception {
		super.deleteCompleted(context, formList, domainList);
	}
}