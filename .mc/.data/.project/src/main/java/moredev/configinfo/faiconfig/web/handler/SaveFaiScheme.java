package moredev.configinfo.faiconfig.web.handler;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.configinfo.faiconfig.model.entity.QmFaiScheme;
import moredev.configinfo.faiconfig.model.entity.QmFaiSchemeItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
*
* @author wzy
* 2023-06-14
*/
@DynamicInsertHandler(pageCode = "pageAddFAIConfig",areaCode = "blockAddFAIMainConfig")
public class SaveFaiScheme extends AbstractInsertHandlerAdapter{

	private static final Logger LOGGER = LoggerFactory.getLogger(AbstractInsertHandlerAdapter.class);
	/**
	* 数据接收处理,可以得到浏览器提交的body参数 <br/>
	* 可以做一些Http的头部校验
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
	public List<InsertForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}

	/**
	* 数据转换处理，可以得到由视图对象转化的领域对象
	* <br/>可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
	*
	* @param context  请求上下文
	* @param formList 视图对象
	* @return 领域对象
	* @throws Exception 异常
	*/
	@Override
	public List<InsertFormDomain> convertToDomain(OpenRequestContext context, List<InsertForm> formList) throws Exception {
		return super.convertToDomain(context, formList);
	}

	/**
	* 数据有效性校验处理
	* <br/>验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段
	* <br/>可以调整需要跳过的验证的字段，不需要xss验证的字段
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataValidate(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.dataValidate(context, formList, domainList);
		// 单表格
		InsertFormDomain domain = domainList.get(0);
		BaseDomain baseDomain = domain.getDomain();
		QmFaiScheme faiScheme = (QmFaiScheme) baseDomain;
		String docSql = " SELECT 1 FROM  T_QM_FAI_SCHEME " + " WHERE SCHEME_NAME =?  AND DATA_AUTH=? ";
		int count = ServiceFacade.getDaoSupport().queryForInt(docSql,
				new Object[] { faiScheme.getSchemeName(), context.getUserPrincipal().getDataAuth() });
		if(count>0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("方案名称重复", "default_module"));
		}

		List<InsertFormDomain> childrenList = (List<InsertFormDomain>) domain.getChildren();
		if(ObjectKit.isNotEmpty(childrenList)) {
      
			List<String> paramList = new ArrayList<>();
			paramList.add(context.getUserPrincipal().getDataAuth());
			paramList.add(faiScheme.getProductSide());
			paramList.add(faiScheme.getQcGroup());
			StringBuilder condition = new StringBuilder();
 
			childrenList.forEach(updateFormDomain -> {
				QmFaiSchemeItem qmFaiSchemeItem = (QmFaiSchemeItem) updateFormDomain.getDomain();
				condition.append(" (T2.ITEM_CODE_ID = ? AND T2.MODEL_VER = ?) OR");
				paramList.add(qmFaiSchemeItem.getItemCodeId());
				paramList.add(qmFaiSchemeItem.getModelVer());
			}); 
			condition.setLength(condition.length() - 2);  // 移除最后一个OR
  
			docSql = "SELECT COUNT(1) FROM T_QM_FAI_SCHEME T1 INNER JOIN T_QM_FAI_SCHEME_ITEM T2 ON T1.ID = SCHEME_ID AND T1.DATA_AUTH = T2.DATA_AUTH " +
					"WHERE T1.DATA_AUTH= ?  AND T1.PRODUCT_SIDE = ? AND T1.QC_GROUP = ? AND (" + condition + ")";
			count = ServiceFacade.getDaoSupport().queryForInt(docSql, paramList.toArray(new Object[0]));
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("同一个抽检工序同一面别，不同方案内的产品料号不允许重复", "default_module"));
			}
		}
	}


	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的字段是否在列权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}

	/**
	* 数据保存处理
	* <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 成功返回添加对象
	* @throws Exception 异常
	*/
	@Override
	public Object save(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		return super.save(context, formList, domainList);
	}

	/**
	* 数据保存完成后处理
	* <br/>在save方法完成后执行，本方法不在save方法的事务内，运行报错不会回滚已保存的数据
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
	public void saveCompleted(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.saveCompleted(context, formList, domainList);
	}
}
