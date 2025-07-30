package moredev.configinfo.ipqcinspection.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.common.barcode.GetSnService;

import moredev.common.cls.command.MultilingualUtil;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDoc;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDocItem;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcScheme;
import moredev.configinfo.ipqcinspection.service.IQmIpqcItemService;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
/**
*	检验单新增
* @author 林桂辉
* 2023-03-06
*/
@DynamicInsertHandler(pageCode = "pageQmInspectInfoAdd",areaCode = "blockQmInspectInfoAdd")
public class QmInspectInfoAdd extends AbstractInsertHandlerAdapter{
	
	@Autowired
	IQmIpqcItemService qmIpqcItemService;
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
		InsertFormDomain insertFormDomain=domainList.get(0);
		QmIpqcDoc qmIpqcDoc=(QmIpqcDoc)insertFormDomain.getDomain();
		String areaSn = qmIpqcDoc.getAreaSn();
		String modelCodeId = qmIpqcDoc.getModelCodeId();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		GetSnService getSnService=new GetSnService();
		String docNo = "";	
		//增加方案配置的条码规则判断
		List<QmIpqcScheme> qmIpqcSchemes=qmIpqcItemService.getInspectionPlanByArea(areaSn,modelCodeId,userPrincipal.getDataAuth());	
		if (qmIpqcSchemes != null && qmIpqcSchemes.size() > 0) {
			for (int i = 0; i < qmIpqcSchemes.size(); i++) {
				QmIpqcScheme qmIpqcScheme = qmIpqcSchemes.get(i);
				String ruleId = qmIpqcScheme.getRuleId();
				Map<String, Object> snByConfigureId = getSnService.getSnByConfigureId(ruleId,"","",userPrincipal.getUserId(),userPrincipal.getDataAuth());
				if((boolean)snByConfigureId.get("res")) { 
					List tempList = (List) snByConfigureId.get("list");
					docNo = tempList.get(0).toString();
				}
			}
		}		
		if(docNo.equals("")|| docNo.substring(0, 2).equals("NG")) {
			docNo = getSnService.getIPQCDocNum("DJ22", "", userPrincipal.getUserId(), userPrincipal.getDataAuth());
		}
		String res = docNo.substring(0, 2);// 返回结果
		if (docNo.equals("") || res.equals("NG")) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage(docNo));
		}
		qmIpqcDoc.setDocNo(docNo);
		qmIpqcDoc.setStatus("1");
		List<? extends InsertFormDomain> children = insertFormDomain.getChildren();
		for (int i = 0; i < children.size(); i++) {
			QmIpqcDocItem qmIpqcDocItem =(QmIpqcDocItem)children.get(i).getDomain();
			qmIpqcDocItem.setDocNo(docNo);
		}
		return super.save(context, formList, domainList);
	}
	/**
	* 数据保存完成后处理
	* <br/>在save方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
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
