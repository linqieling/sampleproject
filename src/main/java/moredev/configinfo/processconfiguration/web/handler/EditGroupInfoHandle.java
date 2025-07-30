package moredev.configinfo.processconfiguration.web.handler;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.StrKit;

import moredev.configinfo.processconfiguration.dao.BussGroupInfo;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupEmp;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupParam;

/**
 * 
 * @ClassName: EditGroupInfoHandle
 * @Description: 工序信息——修改handler
 * @author wangxiang
 * @date 2023-01-03 16:56:20
 */
@DynamicUpdateHandler(pageCode = "pageCoGroup",areaCode = "blockCoGroupInfo")
public class EditGroupInfoHandle extends AbstractUpdateHandlerAdapter {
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

		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		for (UpdateFormDomain updateFormDomain : domainList) {
			CoGroup groupInfo = (CoGroup) updateFormDomain.getDomain();
			String groupCode = groupInfo.getGroupCode();
			// 校验不良代码编号在同组织机构下的唯一性
			BussGroupInfo.isExistGroupCode(groupInfo.getId(),groupCode, dataAuth);
			
			// 获取子表数据
			List<? extends UpdateFormDomain> list = updateFormDomain.getChildren();
			List<String> deleteList = new ArrayList<String>();

			if(CollKit.isNotEmpty(list)) {
				//校验参数编码是否存在
				for (int i = 0; i < list.size(); i++) {
					if(list.get(i).getDomain() instanceof CoGroupParam) {
						CoGroupParam groupParam = (CoGroupParam) list.get(i).getDomain();
						if (list.get(i).getSysAction().equals("delete")) {
							deleteList.add(groupParam.getParamCode());
						}
					}
				}
				for (int i = 0; i < list.size(); i++) {
					Boolean isFlag = true;
					if (list.get(i).getDomain() instanceof CoGroupParam) {
						CoGroupParam groupParam = (CoGroupParam) list.get(i).getDomain();
						if (StrKit.isBlank(groupParam.getId())) {
							for (int j = 0; j < deleteList.size(); j++) {
								if (StrKit.equals(groupParam.getParamCode(), deleteList.get(j))) {
									isFlag = false;
									break;
								}
							}
							if (isFlag) {
								BussGroupInfo.isExistParamCode(groupParam.getParamCode(), dataAuth);
							}

						}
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
