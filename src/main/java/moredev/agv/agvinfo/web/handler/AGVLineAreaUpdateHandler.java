package moredev.agv.agvinfo.web.handler;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.agv.agvinfo.model.entity.AgvLineArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
*
* @author 江楚
* 2023-06-08
*/
@DynamicUpdateHandler(pageCode = "page_insert",areaCode = "Block_insert_item")
public class AGVLineAreaUpdateHandler extends AbstractUpdateHandlerAdapter {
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
		String dataAuth = context.getUserPrincipal().getDataAuth();

		AgvLineArea agvLineAreaForm =(AgvLineArea) domainList.get(0).getDomain();

		// 仓库id(t_wms_area)
		String whId = agvLineAreaForm.getWhId();
		IWrapper<WmsArea> wmsAreaIWrapper = WrapperBuilder.create(WmsArea.class);
		wmsAreaIWrapper
				.eq(WmsArea::getId, whId)
				.eq(WmsArea::getDataAuth,dataAuth);
		WmsArea wmsArea = ServiceFacade.getDaoSupport().queryForBean(wmsAreaIWrapper);



		// 如果存在就需要 判断类型是否是 库位
		if(ObjectUtil.isNotEmpty(wmsArea) &&
				"3".equals(wmsArea.getAreaType())){

			IWrapper<AgvLineArea> agvLineAreaIWrapper = WrapperBuilder.create(AgvLineArea.class);
			agvLineAreaIWrapper.eq(AgvLineArea::getWhId, whId)
					.eq(AgvLineArea::getDataAuth, dataAuth);
			List<AgvLineArea> agvLineAreas = ServiceFacade.getDaoSupport().queryForBeanList(agvLineAreaIWrapper);
			if(CollectionUtil.isNotEmpty(agvLineAreas)){
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),"一个库位只能对应一个线体或车间!");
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
		AgvLineArea agvLineAreaForm = (AgvLineArea) domainList.get(0).getDomain();
		String newWhId = agvLineAreaForm.getWhId(); //仓库ID
		String id = agvLineAreaForm.getId(); //ID
		String areaId = agvLineAreaForm.getAreaId(); //区域ID
		String exclusive = agvLineAreaForm.getIsExclusive(); //是否专用
		String isPublic = agvLineAreaForm.getIsPublic(); //是否公用
        String whId="";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList("SELECT WH_ID  FROM T_AGV_LINE_AREA WHERE ID=?", new Object[]{id});
		if (null!=list&&list.size()>0)
		{
			whId=StrKit.toString(list.get(0).get("WH_ID"));
		}
		String oldWhId=whId;
		//删除仓库下的库区
		ServiceFacade.getDaoSupport().executeSQL("DELETE FROM T_AGV_LINE_AREA  WHERE MAIN_WH_ID =? AND IS_HIDDEN='1'",new Object[]{oldWhId});

		List < Map < String, Object >> whIdList = new ArrayList < > (); //仓库下的库位和库区集合

		idsList(newWhId, whIdList);
		
		whIdList=whIdList.stream().filter(x-> {
			return  !newWhId.equals(x.get("ID"));
		}).collect(Collectors.toList());

		whIdList.stream().forEach(x-> {
			AgvLineArea agvLineArea = new AgvLineArea();
			agvLineArea.setAreaId(areaId);
			agvLineArea.setIsExclusive(exclusive);
			agvLineArea.setIsPublic(isPublic);
			agvLineArea.setWhId(StrKit.toString(x.get("ID")));
			agvLineArea.setId(StrKit.uuid());
			agvLineArea.setIsHidden("1");//隐藏字段
			agvLineArea.setMainWhId(newWhId);
			ServiceFacade.getDaoSupport().insert(agvLineArea);
		});
		agvLineAreaForm.setMainWhId(newWhId);
		return super.update(context, formList, domainList);
	}
	/*递归获取库位与库区*/
	private List < String > idsList(Object value, List < Map < String, Object >> list) {
		String mainSql = "SELECT ID,AREA_TYPE  FROM T_WMS_AREA WHERE ID =?";
		List < Map < String, Object >> mainList = ServiceFacade.getDaoSupport().queryForMapList(mainSql, new Object[] {
				value
		});
		list.add(mainList.get(0));
		String sql = "SELECT ID,AREA_TYPE  FROM T_WMS_AREA WHERE SUPERIOR_ID =? ";
		List < Map < String, Object >> childList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {
				value
		});
		if (null == childList || childList.size() == 0) {
			return null;
		}
		childList.stream().forEach(x-> {
			idsList(x.get("ID"), list);
		});
		return null;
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
