package moredev.qmsinfo.abnormalquality.web.handler;

import java.util.List;
import java.util.stream.Collectors;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.command.MultilingualUtil;
import moredev.qmsinfo.abnormalquality.model.entity.CoQeInfo;

/**
 *
 * @author 林桂辉 2024-05-10
 */
@DynamicDeleteHandler(pageCode = "pageNcrInfo", areaCode = "tableNcrInfo")
public class DeleteNcrInfoHandlerAdapter extends AbstractDeleteHandlerAdapter {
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
	public List<DeleteFormDomain> convertToDomain(OpenRequestContext context, List<DeleteForm> formList)
			throws Exception {
		return super.convertToDomain(context, formList);
	}

	/**
	 * 数据权限处理 <br/>
	 * 验证操作的数据模型是否在页面数据源之内 <br/>
	 * 验证操作的数据是否在行权限范围内
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public void dataPermission(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList)
			throws Exception {
		super.dataPermission(context, formList, domainList);
	}

	/**
	 * 数据删除处理 <br/>
	 * 将领域对象删除，如果页面数据源有关联表，删除主表时级联删除子表数据
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @return 结果
	 * @throws Exception 异常
	 */
	@Override
	public Object delete(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList)
			throws Exception {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<String> ids = domainList.stream().map(n -> {
			CoQeInfo coQeInfo = (CoQeInfo) n.getDomain();
			return coQeInfo.getId();
		}).collect(Collectors.toList());
		IWrapper<CoQeInfo> cIWrapper = WrapperBuilder.create(CoQeInfo.class);
		cIWrapper.in(CoQeInfo::getId, ids);
		List<CoQeInfo> coQeInfos = daoSupport.queryForBeanList(cIWrapper);
		long count = coQeInfos.stream().filter(item -> !StrKit.equals(item.getDocStatus(), "1")).count();
		if (count > 0) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("不是开立状态的单据不能删除"));
		}
		return super.delete(context, formList, domainList);
	}

	/**
	 * 数据删除完成后处理 <br/>
	 * 在delete方法完成后执行，本方法不在delete方法事务内，运行报错不会回滚已删除的数据 <br/>
	 * 本方法默认在一个新的事务中，如果本方法执行抛出异常，则本方法事务回滚 <br/>
	 * 若要禁用本方法的事务行为，可以在方法上增加注解:@DisableSysTransaction,或者使用try--catch代码块使本方法不会抛出任何异常
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 * @since 4.2.2
	 */
	@Override
	public void deleteCompleted(OpenRequestContext context, List<DeleteForm> formList,
			List<DeleteFormDomain> domainList) throws Exception {
		super.deleteCompleted(context, formList, domainList);
	}
}