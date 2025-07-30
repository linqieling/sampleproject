package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.web.handler;

import java.util.List;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotDoc;


/**
 * 
 * @ClassName: DelAllotInfo
 * @Description: 调拨单批量删除
 * @author zxm
 * @date 2023-6-26
 */
@DynamicDeleteHandler(pageCode = "pageAllot",areaCode = "deleteAll")
public class AllotInfoDeleteHandler  extends AbstractDeleteHandlerAdapter{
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

		//只能删除开立状态或不跨组织的调拨单
		for (int i = 0; i < domainList.size(); i++) {
			DeleteFormDomain domain = domainList.get(i);
			WmsAllotDoc allotDoc = ServiceFacade.getDaoSupport().find(domain.getDomain().getId(), WmsAllotDoc.class);
			if(StrKit.isNotBlank(allotDoc.getStockAuthIn()) && !allotDoc.getStockAuthIn().equals(context.getUserPrincipal().getDataAuth())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("跨组织机构生成的调拨单不允许删除", "default_module")); 
			}else if(!allotDoc.getDocStatus().equals("1")) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("只能删除开立状态的调拨单", "default_module")); 
			}
		}
       return super.delete(context, formList, domainList);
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
