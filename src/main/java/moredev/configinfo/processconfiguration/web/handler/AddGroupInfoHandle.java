package moredev.configinfo.processconfiguration.web.handler;

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.BooleanKit;
import com.more.fw.common.tools.CollKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.processconfiguration.dao.BussGroupInfo;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupEmp;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupParam;

/**
 * 
 * @ClassName: AddGroupInfoHandle
 * @Description: 工序信息新增handler
 * @author wangxiang
 * @date 2023-01-03 16:34:38
 */
@DynamicInsertHandler(pageCode = "pageCoGroup",areaCode = "blockCoGroupInfo")
public class AddGroupInfoHandle extends AbstractInsertHandlerAdapter{
	private final Log log = LogFactory.getLog(this.getClass());
	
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
	    UserPrincipal userPrincipal = context.getUserPrincipal();
	    String dataAuth = userPrincipal.getDataAuth();
	    for (InsertFormDomain insertFormDomain : domainList) {
	        CoGroup groupInfo = (CoGroup) insertFormDomain.getDomain();
	        String groupCode = groupInfo.getGroupCode();
	        // 校验不良代码编号在同组织机构下的唯一性
	        BussGroupInfo.isExistGroupCode(groupCode, dataAuth);
	        
	        InsertForm form = formList.get(0);
	        // 获取子表数据
//				List<InsertForm> list = form.getChildren();
	        List<? extends InsertFormDomain> list = insertFormDomain.getChildren();
	        if(CollKit.isNotEmpty(list)) {
	            //校验参数编码是否存在
	            for (int i = 0; i < list.size(); i++) {
	                if(list.get(i).getDomain() instanceof CoGroupParam) {
	                    CoGroupParam groupParam = (CoGroupParam) list.get(i).getDomain();
	                    BussGroupInfo.isExistParamCode(groupParam.getParamCode(), dataAuth);
	                } else {
	                    CoGroupEmp groupEmp = (CoGroupEmp) list.get(i).getDomain();
	                }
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
		Object result = super.save(context, formList, domainList);
		//关联字段是编码，所以只能保存后再去更新关联表的ID
		if(BooleanKit.isTrue((Boolean)result)) {
			InsertFormDomain formDomain = domainList.get(0);
			CoGroup groupInfo = (CoGroup) formDomain.getDomain();
			String groupId = groupInfo.getId();
			String groupCode = groupInfo.getGroupCode();
			String dataAuth = groupInfo.getDataAuth();
			ServiceFacade.getDaoSupport().executeSQL("UPDATE T_CO_GROUP_PARAM SET GROUP_ID = ? WHERE GROUP_CODE = ? AND DATA_AUTH = ?", new Object[] { groupId,groupCode,dataAuth });
		}
		return result;
	}
}
