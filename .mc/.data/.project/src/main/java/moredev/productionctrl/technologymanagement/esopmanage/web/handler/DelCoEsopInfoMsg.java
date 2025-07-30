package moredev.productionctrl.technologymanagement.esopmanage.web.handler;

import java.math.BigDecimal;
import java.util.List;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;

import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.api.result.Result;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopFileInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfoLog;
import moredev.productionctrl.technologymanagement.esopmanage.service.CoEsopFileInfoService;

/**
* 删除文件信息
* @author 郭俊雄
* 2024-02-19
*/
@DynamicDeleteHandler(pageCode = "pageCoEsopFileInfoIndex",areaCode = "tableCoEsopFileInfoIndex")
public class DelCoEsopInfoMsg extends AbstractDeleteHandlerAdapter{
	CoEsopFileInfoService coEsopFileInfoService=new CoEsopFileInfoService();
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
		for (DeleteFormDomain deleteFormDomain : domainList) {
			CoEsopFileInfo coEsopFileInfo = (CoEsopFileInfo)deleteFormDomain.getDomain();
			String id = coEsopFileInfo.getId();
			String coEsopLogId=IdKit.getSortedID();//日志表ID
			String coEsopModelId=IdKit.getSortedID();//产品表ID
			String coEsopId=IdKit.getSortedID(); //信息表ID
			String coEsopFileModelSubId=IdKit.getSortedID();//关系表ID
			UserPrincipal userPrincipal = context.getUserPrincipal();
			CoEsopFileInfo coEsopFileInfo2 =coEsopFileInfoService.getCoEsopFileInfoList(id);
			String coEsopFileInfoid=coEsopFileInfo2.getId();//文件信息表id
			coEsopFileInfo2.setDataStatus(BigDecimal.valueOf(1));
			coEsopFileInfoService.editCoEsopFileInfo(coEsopFileInfo2);
			
			//新增日志表
			CoEsopInfoLog coEsopInfoLog =new CoEsopInfoLog();
			coEsopInfoLog.setId(coEsopLogId);
			coEsopInfoLog.setEsopInfoId(coEsopId); //PM_ESOP信息表
			coEsopInfoLog.setEsopModelInfoId(coEsopModelId); //PM_ESOP产品信息表
			coEsopInfoLog.setEsopFileModelIfnoSub(coEsopFileModelSubId); //	PM_ESOP文件产品信息关系表
			coEsopInfoLog.setOperateType("3");//1新增  2修改 3删除
			coEsopInfoLog.setEsopFileId(coEsopFileInfoid);//ESOP文件ID
			coEsopFileInfoService.addCoEsopInfoLog(coEsopInfoLog, userPrincipal);
		}
//		DeleteFormDomain deleteFormDomain=domainList.get(0);
//		CoEsopFileInfo coEsopFileInfo=(CoEsopFileInfo)deleteFormDomain.getDomain();
//		String id=coEsopFileInfo.getId();
//		String coEsopLogId=IdKit.getSortedID();//日志表ID
//		String coEsopModelId=IdKit.getSortedID();//产品表ID
//		String coEsopId=IdKit.getSortedID(); //信息表ID
//		String coEsopFileModelSubId=IdKit.getSortedID();//关系表ID
//		UserPrincipal userPrincipal = context.getUserPrincipal();
//		CoEsopFileInfo coEsopFileInfo2 =coEsopFileInfoService.getCoEsopFileInfoList(id);
//		String coEsopFileInfoid=coEsopFileInfo2.getId();//文件信息表id
//		coEsopFileInfo2.setDataStatus(BigDecimal.valueOf(1));
//		coEsopFileInfoService.editCoEsopFileInfo(coEsopFileInfo2);
//		
//		//新增日志表
//		CoEsopInfoLog coEsopInfoLog =new CoEsopInfoLog();
//		coEsopInfoLog.setId(coEsopLogId);
//		coEsopInfoLog.setEsopInfoId(coEsopId); //PM_ESOP信息表
//		coEsopInfoLog.setEsopModelInfoId(coEsopModelId); //PM_ESOP产品信息表
//		coEsopInfoLog.setEsopFileModelIfnoSub(coEsopFileModelSubId); //	PM_ESOP文件产品信息关系表
//		coEsopInfoLog.setOperateType("3");//1新增  2修改 3删除
//		coEsopInfoLog.setEsopFileId(coEsopFileInfoid);//ESOP文件ID
//		coEsopFileInfoService.addCoEsopInfoLog(coEsopInfoLog, userPrincipal);
		
		return Result.success(ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));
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
