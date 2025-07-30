package com.more.mes.base.wms.outstock.func;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

@DynamicInsertHandler(pageCode = "pageAddSubcontractStock",areaCode = "vqbsl06r838")
public class SubcontractInsertHandler extends AbstractInsertHandlerAdapter{
  private static final Logger LOGGER = LoggerFactory.getLogger(SubcontractInsertHandler.class);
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
    LOGGER.info("原始请求体内容:{}", requestBody);
		// 支持多表单提交
		List<InsertForm> formList = super.dataBind(context, requestBody);
		InsertForm form = formList.get(0);
		LOGGER.info("本次要操作的表标识：{}", form.getObjectName());
		
		// 获取子表数据
		List<InsertForm> list = form.getChildren();
		if(CollKit.isEmpty(list)) {
			LOGGER.info("子表数据列表为空");
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("没有添加物料清单", "default_module")); 
		}
		String docNo = "DJ13"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));//出库单号
		form.setItemValue("docNo", docNo);
		form.setItemValue("docStatus", "1");//单据状态:开立
		form.setItemValue("isUploadErp", "N");//是否同步ERP
		form.setItemValue("lightFlag", "N");//亮灯标志
		
		//修改物料明细数据
		for (int i = 0; i < list.size(); i++) {
			List<DynamicColValue> childValueList = list.get(i).getValues();
			list.get(i).setItemValue("docNo", docNo);//设置出库单号
			list.get(i).setItemValue("status", 1);//物料状态开立
			Iterator<DynamicColValue> it = childValueList.iterator();
//			while(it.hasNext()) {
//				DynamicColValue value = it.next();
//				if(StrKit.equals(value.getFieldName(), "handoverQty")) {
//					value.setValue("0");
//				}
//				if(StrKit.equals(value.getFieldName(), "outQty")) {
//					value.setValue("0");
//				}
//			}
		}
	
		
		return formList;
		// return super.dataBind(context, requestBody);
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
		GetSnService getSnService = new GetSnService();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		for (InsertFormDomain insertFormDomain : domainList) {
			BaseDomain domain = insertFormDomain.getDomain();
			List<? extends InsertFormDomain> children = insertFormDomain.getChildren();
			LOGGER.error("============================domain instanceof WmsReceiveDoc:" + (domain instanceof WmsReceiveDoc));
			if (domain instanceof WmsReceiveDoc) {
				WmsReceiveDoc wmsReceiveDoc = (WmsReceiveDoc) domain;
				String docNo = getSnService.getSnForDocNum("DJ06", wmsReceiveDoc.getDispatchSn(),
						userPrincipal.getUserId(),
						userPrincipal.getDataAuth());
				if (docNo.indexOf("NG") != -1) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), docNo);
				}
				wmsReceiveDoc.setDocNo(docNo);
				
				for (InsertFormDomain childrenDomain : children) {
					BaseDomain childDomain = childrenDomain.getDomain();
					if (childDomain instanceof WmsReceiveItem) {
						WmsReceiveItem receiveItem = (WmsReceiveItem) childDomain;
						receiveItem.setDocNo(docNo);
					}
				}
				LOGGER.error("============================docNo:" + docNo);
			}
		}
		return super.save(context, formList, domainList);
	}
}
