package moredev.productionplan.productpointlist.preparedoc.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;


import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
* 产前审核确定功能
* @author 林桂辉
* 2023-01-13
*/
@DynamicUpdateHandler(pageCode = "pagePmPrepareDocConfirm",areaCode = "blockPmPrepareDocConfirm")
public class EditPmPrepareDocConfirm extends AbstractUpdateHandlerAdapter {
	private static final Logger LOGGER = LoggerFactory.getLogger(EditPmPrepareDocConfirm.class);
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
		// UpdateFormDomain updateFormDomain = domainList.get(0);
// PmPrepareDoc pmPrepareDoc =(PmPrepareDoc)updateFormDomain.getDomain();
// Boolean flag=false;
// Integer alreadySureNum=0;
// List<? extends UpdateFormDomain>  children=updateFormDomain.getChildren();
// if (children.size() ==1) {
// 	PmPrepareDocSub pmPrepareDocSub=(PmPrepareDocSub)children.get(0).getDomain();
// 	if("2".equals(pmPrepareDocSub.getStatus())) {
// alreadySureNum++;
// 		flag=true;
// 	}			
// }else {
// 	for (int i = 0; i < children.size(); i++) {
// 		PmPrepareDocSub pmPrepareDocSub=(PmPrepareDocSub)children.get(i).getDomain();
// 		if("2".equals(pmPrepareDocSub.getStatus())) {
// alreadySureNum++;
// 			flag= true;
// 		}else {
// 			flag= false;
// 		}
// 	}
// }
// if (alreadySureNum==0) {
// 	pmPrepareDoc.setStatus("6");			
// }else if(alreadySureNum==children.size()){
// 	pmPrepareDoc.setStatus("3");
// }else if(alreadySureNum>=1 && alreadySureNum<children.size()){
// 	pmPrepareDoc.setStatus("2");
// }
// LOGGER.info("--------明细项目确认完成");
// LOGGER.info(children.size()+"");
// if(children.size()==6) {
// 	for (int i = 0; i < children.size(); i++) {
// 		PmPrepareDocSub pmPrepareDocSub=(PmPrepareDocSub)children.get(i).getDomain();
// 		LOGGER.info("------");
// 		LOGGER.info(pmPrepareDocSub.getItemId());
// 		LOGGER.info(pmPrepareDocSub.getCheckTime()+"");
// 		LOGGER.info(pmPrepareDocSub.getStatus()+"");
// 		LOGGER.info("------");
// 	}
// }
// LOGGER.info(alreadySureNum+"");
// LOGGER.info(pmPrepareDoc.getStatus()+"");
// LOGGER.info("--------明细项目确认结束");
// formList.get(0).setItemValue("status", pmPrepareDoc.getStatus());
		return super.update(context, formList, domainList);
	}
}
