package moredev.productionctrl.technologymanagement.esopmanage.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopFileInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfoLog;
import moredev.productionctrl.technologymanagement.esopmanage.service.CoEsopFileInfoService;

import java.util.List;

/**
*
* @author 林桂辉
* 2023-01-30
*/
@DynamicUpdateHandler(pageCode = "pageCoEsopFileInfoEdit",areaCode = "blockCoEsopFileInfoEdit")
public class EditCoEsopFileInfo extends AbstractUpdateHandlerAdapter {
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
		super.dataValidate(context, formList, domainList);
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
		UpdateFormDomain updateFormDomain=domainList.get(0);
//		CoEsopInfo coEsopInfo=(CoEsopInfo)updateFormDomain.getDomain();
//		String fileId=coEsopInfo.getFileId();
//		CoEsopFileInfo coEsopFileInfo = coEsopFileInfoService.getCoEsopFileInfoById(fileId);
//		String fileCode = coEsopFileInfo.getFileCode();
//		String fileVer =coEsopFileInfo.getFileVer();
//		String fileName=coEsopFileInfo.getFileName();
//		String coEsopFileInfoid=coEsopFileInfo.getId();//文件信息表ID
//		String coEsopLogId=IdKit.getSortedID();//日志表ID
//		String coEsopId=coEsopInfo.getId(); //信息表ID
//		String coEsopModelId=IdKit.getSortedID();//产品表ID
//		String coEsopFileModelSubId=IdKit.getSortedID();//关系表ID
//		UserPrincipal userPrincipal = context.getUserPrincipal();
//		CoEsopFileInfo coEsopFileInfo2 =coEsopFileInfoService.getCoEsopFileInfoList(coEsopFileInfoid);
//		String coEsopFileInfoid2=coEsopFileInfo2.getId();//文件信息表ID
		CoEsopFileInfo coEsopFileInfo=(CoEsopFileInfo)updateFormDomain.getDomain();
		String fileCode = coEsopFileInfo.getFileCode();
		String fileVer =coEsopFileInfo.getFileVer();
		String fileName=coEsopFileInfo.getFileName();
		String coEsopFileInfoid=coEsopFileInfo.getId();//文件信息表ID
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String status =StrKit.toString(coEsopFileInfo.getStatus());
		if(!("1".equals(status))) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("不是开立状态无法修改", "default_module"));
		}
		int fileCodecount=coEsopFileInfoService.onlyFileCode(fileCode,context.getUserPrincipal().getDataAuth(),coEsopFileInfoid);
		if (fileCodecount >0) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("文件编码已存在", "default_module"));
		}
		int fileVercount=coEsopFileInfoService.onlyfileVer(fileName,fileVer,context.getUserPrincipal().getDataAuth(),coEsopFileInfoid);
		if (fileVercount >0) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("文件名相同下版本已存在", "default_module"));
		}
		
		//新增日志表
		CoEsopInfoLog coEsopInfoLog =new CoEsopInfoLog();
		//coEsopInfoLog.setId(coEsopLogId);
		//coEsopInfoLog.setEsopInfoId(coEsopFileInfoid); //PM_ESOP信息表id
		//coEsopInfoLog.setEsopModelInfoId(coEsopModelId); //PM_ESOP产品信息表
		//coEsopInfoLog.setEsopFileModelIfnoSub(coEsopFileModelSubId); //	PM_ESOP文件产品信息关系表
		coEsopInfoLog.setOperateType("2");//1新增  2修改 
		coEsopInfoLog.setEsopFileId(coEsopFileInfoid);//ESOP文件ID/文件信息表id
		coEsopFileInfoService.addCoEsopInfoLog(coEsopInfoLog, userPrincipal);
		
		return super.update(context, formList, domainList);
	}
}
