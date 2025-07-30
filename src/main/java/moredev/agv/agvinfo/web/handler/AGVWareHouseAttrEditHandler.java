package moredev.agv.agvinfo.web.handler;

import com.github.houbb.heaven.util.util.CollectionUtil;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.agv.agvinfo.model.entity.AgvAttr;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;

import java.util.List;
/**
*
* 修改页面
* @author 彭磊磊
* 2023-07-04
*/
@DynamicUpdateHandler(pageCode = "standard_21dad45f3af449bbb379fcb2a3824a9b",areaCode = "ubud203cv2f_1")
public class AGVWareHouseAttrEditHandler extends AbstractUpdateHandlerAdapter {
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
	
	AgvAttr agvAttrForm = null;
	String dataAuth = "";
	String type = "";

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
		
		UpdateFormDomain formDomain = domainList.get(0);
		agvAttrForm = (AgvAttr) formDomain.getDomain();
		dataAuth = context.getUserPrincipal().getDataAuth();
		
		// 仓库id(t_wms_area)
		String whId = agvAttrForm.getWhId();
	
		IWrapper<WmsArea> wmsAreaIWrapper = WrapperBuilder.create(WmsArea.class);
		wmsAreaIWrapper
				.eq(WmsArea::getId, whId)
				.eq(WmsArea::getDataAuth,dataAuth);
//			获取仓库模型
		WmsArea wmsArea = (WmsArea) ServiceFacade.getDaoSupport().queryForBean(wmsAreaIWrapper);
		type = wmsArea.getAreaType();
		String superID = wmsArea.getSuperiorId();
		
		if (null!=superID) {
			
			IWrapper<AgvAttr> attrIWrapper = WrapperBuilder.create(AgvAttr.class);
 			attrIWrapper
 					.eq(AgvAttr::getWhId, superID)
 					.eq(AgvAttr::getDataAuth,dataAuth);
			
 			List<AgvAttr> agvAttrs = ServiceFacade.getDaoSupport().queryForBeanList(attrIWrapper);
 			
 			if (CollectionUtil.isNotEmpty(agvAttrs)) {
 				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),"禁止修改，对应父级仓库已配置，需保持一致！");
 			}else {
 			
 			}
		} 
		
// 		if("3".equals(type)){
// 		}else if("2".equals(type)){
// 			
// 		}else if("1".equals(type)){
// 		}
		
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
//		return super.update(context, formList, domainList);
		
		Object result = super.update(context, formList, domainList);
	    
	    saveAllWhInfo(type,agvAttrForm,dataAuth);

	    return result;
	}
	
	
	public void saveAllWhInfo(String type,AgvAttr agvAttrForm,String dataAuth) {

		//	    1/2/3  对应  仓库/库区/库位
 		if("3".equals(type)){
// 			如果是库位，则无需处理，直接使用系统保存操作
	
 		}else if("2".equals(type)){
// 				仓库属性表 T_AGV_ATTR
 			// 仓库id(t_wms_area)
 			String whId = agvAttrForm.getWhId();
 			IWrapper<WmsArea> wmsAreaIWrapper = WrapperBuilder.create(WmsArea.class);
 			wmsAreaIWrapper
 					.eq(WmsArea::getSuperiorId, whId)
 					.eq(WmsArea::getDataAuth,dataAuth);

			try {
				List<WmsArea> wmsAreas = ServiceFacade.getDaoSupport().queryForBeanList(wmsAreaIWrapper);
				if (CollectionUtil.isNotEmpty(wmsAreas)) {
					for (WmsArea wmsArea : wmsAreas) {
						AgvAttr aa = new AgvAttr();  
						aa.setWhId(wmsArea.getId());
						aa.setIsAgv(agvAttrForm.getIsAgv());
						aa.setIsAgvOperate(agvAttrForm.getIsAgvOperate());
						aa.setFloor(agvAttrForm.getFloor());
						aa.setAreaType(agvAttrForm.getAreaType());
						aa.setAgvAreaCode(agvAttrForm.getAgvAreaCode());
						//插入表中
						ServiceFacade.getDaoSupport().insertOrUpdate(aa);
					}
				}
				
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
 			
 		}else if("1".equals(type)){
 			//查询出所有子级库区id
 			String whId = agvAttrForm.getWhId();
 			IWrapper<WmsArea> wmsAreaIWrapper = WrapperBuilder.create(WmsArea.class);
 			wmsAreaIWrapper
 					.eq(WmsArea::getSuperiorId, whId)
 					.eq(WmsArea::getDataAuth,dataAuth);
			try {
				List<WmsArea> wmsAreas = ServiceFacade.getDaoSupport().queryForBeanList(wmsAreaIWrapper);
				if (CollectionUtil.isNotEmpty(wmsAreas)) {
					for (WmsArea wmsArea : wmsAreas) {
						AgvAttr aa = new AgvAttr();  
						aa.setWhId(wmsArea.getId());
						aa.setIsAgv(agvAttrForm.getIsAgv());
						aa.setIsAgvOperate(agvAttrForm.getIsAgvOperate());
						aa.setFloor(agvAttrForm.getFloor());
						aa.setAreaType(agvAttrForm.getAreaType());
						aa.setAgvAreaCode(agvAttrForm.getAgvAreaCode());
						//插入表中
						ServiceFacade.getDaoSupport().insertOrUpdate(aa);
						
			 			//查询出库区对应的子级库位id
			 			String whId_kw = wmsArea.getId();
			 			IWrapper<WmsArea> wmsAreaIWrapperSon = WrapperBuilder.create(WmsArea.class);
			 			wmsAreaIWrapperSon
			 					.eq(WmsArea::getSuperiorId, whId_kw)
			 					.eq(WmsArea::getDataAuth,dataAuth);
			 			
			 			try {
							List<WmsArea> wmsAreasKW = ServiceFacade.getDaoSupport().queryForBeanList(wmsAreaIWrapperSon);
							if (CollectionUtil.isNotEmpty(wmsAreasKW)) {
								for (WmsArea wmsAreaKw : wmsAreasKW) {
									AgvAttr kw = new AgvAttr();  
									kw.setWhId(wmsAreaKw.getId());
									kw.setIsAgv(agvAttrForm.getIsAgv());
									kw.setIsAgvOperate(agvAttrForm.getIsAgvOperate());
									kw.setFloor(agvAttrForm.getFloor());
									kw.setAreaType(agvAttrForm.getAreaType());
									kw.setAgvAreaCode(agvAttrForm.getAgvAreaCode());
									//插入表中
									
									ServiceFacade.getDaoSupport().insertOrUpdate(kw);
								}
							}
						} catch (Exception e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
				}
				
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
 		}
	}

	

	/**
	* 数据修改完成后处理
	* <br/>在update方法完成后执行，本方法不在update方法事务内，运行报错不会回滚已保存的数据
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
	public void updateCompleted(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		super.updateCompleted(context, formList, domainList);
	}
}
