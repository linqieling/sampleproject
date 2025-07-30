package moredev.productionctrl.processparameter.web.handler;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.productionctrl.processparameter.model.entity.CoTechnicsParamSub;
import moredev.productionctrl.technology.productconfiguration.model.entity.CoTechnicsParam;
import moredev.productionctrl.technology.productconfiguration.service.ProductParameterService;
import org.apache.commons.beanutils.BeanUtils;

import java.util.List;

/**
 *
 * @author chs
 *  2023-04-25
 */
@DynamicInsertHandler(pageCode = "PageProductParameterAdd", areaCode = "blockProductParameterAdd")
public class SaveProductParameterHandler extends AbstractInsertHandlerAdapter {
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
	 * 数据绑定处理，可以得到由body参数转化的视图对象 <br/>
	 * 可以对请求的数据做些处理，比如根据一些条件进行增减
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
	 * 数据转换处理，可以得到由视图对象转化的领域对象 <br/>
	 * 可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
	 *
	 * @param context  请求上下文
	 * @param formList 视图对象
	 * @return 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public List<InsertFormDomain> convertToDomain(OpenRequestContext context, List<InsertForm> formList)
			throws Exception {
		return super.convertToDomain(context, formList);
	}

	/**
	 * 数据有效性校验处理 <br/>
	 * 验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段 <br/>
	 * 可以调整需要跳过的验证的字段，不需要xss验证的字段
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public void dataValidate(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		ProductParameterService parameterService = new ProductParameterService();
		String dataAuth = context.getUserPrincipal().getDataAuth();
		BaseDomain domain = domainList.get(0).getDomain();
		CoTechnicsParam coTechnicsParam = (CoTechnicsParam) domain;
		String defaultLog = coTechnicsParam.getDefaultLogo();
		String bomId = coTechnicsParam.getItemId();
		String groupId = coTechnicsParam.getGroupId();
		String productSide = coTechnicsParam.getProductSide();
		int count = 0;
		if ("Y".equals(defaultLog)) {
			count = parameterService.getItemInfo(bomId, dataAuth);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("该产品料号已经默认，是否更换默认标识", "default_module"));
			}
		}
		count = parameterService.getProdparamInfo(bomId,groupId,productSide,dataAuth);
		if(count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("相同的料号+版本+面别+工序只允许存在一笔数据", "default_module"));
		}
		super.dataValidate(context, formList, domainList);
	}

	/**
	 * 数据权限处理 <br/>
	 * 验证操作的数据模型是否在页面数据源之内 <br/>
	 * 验证操作的字段是否在列权限范围内
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public void dataPermission(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		super.dataPermission(context, formList, domainList);
	}

	/**
	 * 数据保存处理 <br/>
	 * 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @return 成功返回添加对象
	 * @throws Exception 异常
	 */
	@Override
	public Object save(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		BaseDomain Domain = domainList.get(0).getDomain();
		String dataAuth = context.getUserPrincipal().getDataAuth();
		CoTechnicsParam coTechnicsParam = (CoTechnicsParam) Domain;
		ProductParameterService parameterService = new ProductParameterService();
		String groupParamId = coTechnicsParam.getGroupId();
		String groupCode = parameterService.getParamCode(groupParamId,dataAuth);
		coTechnicsParam.setGroupCode(groupCode);
		BeanUtils.copyProperties(coTechnicsParam, Domain);
		List<? extends InsertFormDomain>  children =  domainList.get(0).getChildren();
		for(int i = 0; i < children.size();i ++) {
			BaseDomain baseDomain =  children.get(i).getDomain();
			CoTechnicsParamSub coTechnicsParamSub = (CoTechnicsParamSub) baseDomain;
			if(StrKit.isBlank(coTechnicsParamSub.getMaxValue())) {
				coTechnicsParamSub.setMaxValue("0");
			}
			if(StrKit.isBlank(coTechnicsParamSub.getMinValue())) {
				coTechnicsParamSub.setMinValue("0");
			}
			coTechnicsParamSub.setGroupParamId(groupParamId);
			BeanUtils.copyProperties(coTechnicsParamSub, baseDomain);
		}
		return super.save(context, formList, domainList);
	}

	/**
	 * 数据保存完成后处理 <br/>
	 * 在save方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 * @since 4.2.2
	 */
	@Override
	public void saveCompleted(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		super.saveCompleted(context, formList, domainList);
	}
}
