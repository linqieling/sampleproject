package moredev.wmsinfo.buildarea.web.handler;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.wms.storekeeperitem.ItemControl;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.sdk.ServiceFacade;

/**
*
* @author 张庭枫
* 2023-06-27
*/
@DynamicDeleteHandler(pageCode = "standard_1b92c379027045c197f02de8fd514c99",areaCode = "table_1uloukd2xwc")
public class StoreKeeperDelete extends AbstractDeleteHandlerAdapter{
	
	private static final Logger LOGGER = LoggerFactory.getLogger(StoreKeeperDelete.class);
	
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
				return Result.fail("库管员列表删除参数不得为空");
			}
			if (domainList.size() < 1) {
				return Result.fail("库管员列表删除未指定需要删除的库管员列表信息");
			}
			List<String> idList = domainList.stream().map(item -> {
				return item.getDomain().getId();
			}).collect(Collectors.toList());
			UserDetail userDetails = context.getUserPrincipal().getUserDetails();
			if (Objects.isNull(userDetails)) {
				return Result.fail("未获取到当前登录人信息");
			}
			//开始进行删除操作
			JdbcTransactionDefinition transactionDefinition = context.getTransactionSupport()
					.getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = context.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			// 删除库管员物料管控明细信息
			for (String id : idList) {
				ServiceFacade.getDaoSupport().executeSQL("DELETE FROM T_WMS_ITEM_CONTROL_DETAIL WHERE CONTROL_ID = ?", new Object[] {id});
			}
			// 删除库管员物料管控信息
			for (String id : idList) {
				ItemControl itemControl = new ItemControl();
				itemControl.setId(id);
				ServiceFacade.getDaoSupport().delete(itemControl);
			}
			
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			LOGGER.error("【刪除库管员物料管控信息】刪除失败，失败原因：" + e.getMessage(), e);
			return Result.fail("库管员物料管控信息刪除失败");
		}
		return Result.success("删除成功");
		//		return super.delete(context, formList, domainList);
	}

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