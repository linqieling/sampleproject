package com.more.mes.base.supplier.func;

import java.util.List;
import java.util.Map;

import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.supplier.BussSupplier;

/**
 * @Title 供应商-新增 001
 * @Description 供应商-新增
 * @ClassName AddSupplierInfo
 * @Author twq
 * @ChangeLog: 2022-8-15 twq 创建类
 */
@DynamicInsertHandler(pageCode = "pageSupplierAdd",areaCode = "blockSupplierAdd")
public class AddSupplierInfo extends AbstractInsertHandlerAdapter{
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
		//人员权限
		UserPrincipal userPrincipal= context.getUserPrincipal();
		for (InsertFormDomain inserFormDomain : domainList) {
			if (inserFormDomain.getDomain() instanceof CoSupplier) {
				CoSupplier coSupplier = (CoSupplier) inserFormDomain.getDomain();
				//组织机构
				String dataAuth = userPrincipal.getDataAuth();
				//编码
				String supplierCode = coSupplier.getSupplierCode();
				//非空判断
				if (StrKit.isBlank(supplierCode)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("供应商编号不能为空", "default_module"));
				}
				//数据库
				Map<String, Object> map = BussSupplier.getSupplier(supplierCode, dataAuth);
				if (null != map && map.size() > 0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("供应商编码已存在", "default_module"));

				}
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
		UserPrincipal userPrincipal= context.getUserPrincipal();
		try {
			for (InsertFormDomain inserFormDomain : domainList) {
				if(inserFormDomain.getDomain() instanceof CoSupplier) {
					CoSupplier coSupplier = (CoSupplier)inserFormDomain.getDomain();
					BussSupplier.saveSupplierInfo(userPrincipal, coSupplier);
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("保存信息失败", "default_module"));
		}
		return true;
	}
}
