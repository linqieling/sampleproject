package moredev.productionctrl.accefixture.acceitemrecord.web.handler;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;

import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceSnLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceStockInfo;
import moredev.productionctrl.accefixture.acceitemrecord.service.AcceInfoService;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
/**
*
* @author 林桂辉
* 2023-03-10
*/
@DynamicUpdateHandler(pageCode = "pageAcceStockInfoIndex",areaCode = "forbiddenBtn")
public class AcceStockInfoForbidden extends AbstractUpdateHandlerAdapter {
	
	@Autowired
	AcceInfoService acceInfoService;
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
		UpdateFormDomain updateFormDomain = domainList.get(0);
		BaseDomain domain = updateFormDomain.getDomain();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		AcceStockInfo acceStockInfo=(AcceStockInfo)domain;
		
		AcceStockInfo acceStockInfoById = acceInfoService.getAcceStockInfoById(acceStockInfo.getId());
		if (StrKit.isNotBlank(acceStockInfoById.getId())) {
			AcceSnLog acceSnLog=new AcceSnLog();
			acceSnLog.setId(IdKit.getSortedID());
			acceSnLog.setCreateTime(DateKit.currentTime());
			acceSnLog.setCreateUser(userPrincipal.getUserId());
			acceSnLog.setDeptId(userPrincipal.getDeptId());
			acceSnLog.setDataAuth(userPrincipal.getDataAuth());
			acceSnLog.setItemSn(acceStockInfoById.getItemSn());
			acceSnLog.setItemCodeId(acceStockInfoById.getItemCodeId());
			acceSnLog.setStatus(acceStockInfoById.getStatus());
			acceSnLog.setWeight(acceStockInfoById.getWeight());
			acceSnLog.setOperateType("禁用");
			acceSnLog.setEmpName(userPrincipal.getUserDetails().getName());
			acceSnLog.setOperateWay("2");
			acceInfoService.saveAcceSnLog(acceSnLog);
		}	
		acceStockInfo.setStatus("9");//禁用
		BeanUtils.copyProperties(acceStockInfo, domain);
		return super.update(context, formList, domainList);
	}
	/**
	* 数据修改完成后处理
	* <br/>在update方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	* @since 4.2.2
	*/
	@Override
	public void updateCompleted(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		super.updateCompleted(context, formList, domainList);
	}
}
