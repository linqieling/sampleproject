package com.more.mes.base.qm.testitem.config.func;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.more.buss.db.testitemsetting.QmTestItemSetting;
import com.more.buss.db.testitemsetting.QmTestItemSettingSub;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.qm.testitem.config.BussTestItemConfig;

/**
 * 描述：PM_检验项目设置详情表模型
 * @author wzy
 * 2024-03-21
 */
@DynamicUpdateHandler(pageCode = "pageEditeTestItemConfig",areaCode = "blockTestItemConfig")
public class EditTestItemConfig extends AbstractUpdateHandlerAdapter {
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
	public List<UpdateForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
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
	public List<UpdateFormDomain> convertToDomain(OpenRequestContext context, List<UpdateForm> formList) throws Exception {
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
	public void dataValidate(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth =  userPrincipal.getDataAuth();
		UpdateFormDomain updateFormDomain= domainList.get(0);
		QmTestItemSetting qmTestItemSetting = (QmTestItemSetting)updateFormDomain.getDomain();
		Map map = BussTestItemConfig.checkTestItemConfig(qmTestItemSetting,dataAuth);
		//子表
		List<? extends UpdateFormDomain> childrenList  = updateFormDomain.getChildren();
		if(CollKit.isEmpty(childrenList)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("注：请添加检测项目信息", "default_module")); 
		}
		for (int i = 0; i < updateFormDomain.getChildren().size(); i++) {
			QmTestItemSettingSub detail  = (QmTestItemSettingSub)updateFormDomain.getChildren().get(i).getDomain();	
			if("0".equals(detail.getTestRange())) {
				//范围值：判断上限值固定值与下限值是否输入完备
				if(StrKit.isBlank(detail.getMaxValue())) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("上限值/固定值不能为空", "default_module"));
				}
				if(null == detail.getMinValue()) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("下限值不能为空", "default_module"));
				}
				
				if(detail.getMinValue().compareTo(new BigDecimal(detail.getMaxValue()) ) != -1) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("上限值/固定值必须大于下限值", "default_module"));
				}
			}else if("1".equals(detail.getTestRange())) {
				//固定值：判断上限值/固定值是否输入完备
				if(StrKit.isBlank(detail.getMaxValue())) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("上限值/固定值不能为空", "default_module"));
				}
			}
		}
		if (null != map && map.size() > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("检验项目设置已存在", "default_module"));
		}
	}
	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的字段是否在列权限范围内
	* <br/> 验证操作的数据是否在行权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}
	/**
	* 数据修改处理
	* <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 成功返回200，不返回对象
	* @throws Exception 异常
	*/
	@Override
	public Object update(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		return super.update(context, formList, domainList);
	}
}
