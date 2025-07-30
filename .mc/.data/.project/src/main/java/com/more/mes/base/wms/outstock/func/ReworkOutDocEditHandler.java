package com.more.mes.base.wms.outstock.func;

import java.util.List;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.CollKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outstock.BussOutStock;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;

/**
 * 
 * @ClassName: ReworkOutDocEditHandler
 * @Description: 返工出库——修改接口
 * @author wangxiang
 * @date 2022-10-29 03:44:56
 */
@DynamicUpdateHandler(pageCode = "pageEditReworkOutDoc",areaCode = "blockEditReworkOutDoc")
public class ReworkOutDocEditHandler extends AbstractUpdateHandlerAdapter {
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
		// 支持多表单提交
		List<UpdateForm> formList = super.dataBind(context, requestBody);
		UpdateForm form = formList.get(0);
		// 获取子表数据
		List<UpdateForm> list = form.getChildren();
		if(CollKit.isEmpty(list)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("没有添加物料清单", "default_module")); 
		}
		return formList;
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
		//只能修改开立中的采购单
		for (UpdateFormDomain updateFormDomain : domainList) {
			WmsOutstockDoc wmsOutstockDoc = ServiceFacade.getDaoSupport().find(updateFormDomain.getDomain().getId(),WmsOutstockDoc.class);
			List<? extends UpdateFormDomain> children  = updateFormDomain.getChildren();
			for (int i = 0; i <	children.size(); i++) {
			    BaseDomain baseDomain = children.get(i).getDomain();
			    //得到持久化的domain对象
			    WmsOutstockItem item = (WmsOutstockItem)baseDomain;
				//项次+物料重复验证
				String strI = item.getModelCodeId()+ item.getItemSeq();
				for (int j = 0; j < children.size()&& j!=i; j++) {
					WmsOutstockItem itemJ = (WmsOutstockItem)children.get(j).getDomain();
					//项次+物料
					String strJ = itemJ.getModelCodeId()+ itemJ.getItemSeq();
					if(strJ.equals(strI)) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("注 : 相同产品料号 ，项次需不同 ", "default_module"));
					}
				}
			    //新增明细
			    if("add".equals(children.get(i).getSysAction())){
			    	item.setDocNo(wmsOutstockDoc.getDocNo());
			    	//开立状态
			    	item.setStatus("1");
			    }
			    //工单号验证
			    String connectDoc = item.getConnectDoc();
			    PmProjectBase proBase  = BussOutStock.queryPojectByNo(connectDoc,wmsOutstockDoc.getDataAuth());
			    if(proBase==null) {
			    	throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),connectDoc + ServiceFacade.getMessageSource().getProText("工单号不存在", "default_module")); 
			    }
			}
		}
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
		return super.update(context, formList, domainList);
	}
}
