package com.more.mes.base.wms.outstock.func;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.common.barcode.GetSnService;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;

/**
 * 
 * @ClassName: ReworkOutDocInsertHandler
 * @Description: 返工出库——新增接口
 * @author wangxiang
 * @date 2022-10-28 02:44:17
 */
@DynamicInsertHandler(pageCode = "pageAddReworkOutDoc",areaCode = "blockAddReworkOutDoc")
public class ReworkOutDocInsertHandler extends AbstractInsertHandlerAdapter{
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ReworkOutDocInsertHandler.class);
	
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
		// 支持多表单提交
		List<InsertForm> formList = super.dataBind(context, requestBody);
		InsertForm form = formList.get(0);
		// 获取子表数据
		List<InsertForm> list = form.getChildren();
		if(CollKit.isEmpty(list)) {
			LOGGER.info("子表数据列表为空");
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("没有添加物料清单", "default_module")); 
		}
		UserPrincipal userPrincipal = context.getUserPrincipal();
		GetSnService gss = new GetSnService();
		String  docNo = gss.getSnForDocNum("DJ10", form.getItemValueAsString("dispatchSn", ""), userPrincipal.getUserId(), userPrincipal.getDataAuth());
		if(StrKit.containsIgnoreCase(docNo,"NG")) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("生成单号规则配置异常:", "default_module")+docNo); 
		}
//		String docNo = "DJ10"+"-"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));//出库单号
		form.setItemValue("docNo", docNo);
		form.setItemValue("docStatus", "1");//单据状态:开立
		form.setItemValue("isUploadErp", "N");//是否同步ERP
		form.setItemValue("lightFlag", "N");//亮灯标志
		//修改产品物料明细数据
		for (int i = 0; i < list.size(); i++) {
			list.get(i).setItemValue("docNo", docNo);//设置出库单号
			list.get(i).setItemValue("status", 1);//物料状态开立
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
		UserPrincipal userPrincipal = context.getUserPrincipal();
		super.dataValidate(context, formList, domainList);
		InsertFormDomain domain = domainList.get(0);
		for (int i = 0; i < domain.getChildren().size(); i++) {
		    BaseDomain baseDomain = domain.getChildren().get(i).getDomain();
		    //得到持久化的domain对象
		    WmsOutstockItem item = (WmsOutstockItem)baseDomain;
		    
			//项次+物料重复验证
			String strI = item.getModelCodeId()+ item.getItemSeq();
			for (int j = 0; j < domain.getChildren().size()&& j!=i; j++) {
				WmsOutstockItem itemJ = (WmsOutstockItem) domain.getChildren().get(j).getDomain();
				//项次+物料
				String strJ = itemJ.getModelCodeId()+ itemJ.getItemSeq();
				if(strJ.equals(strI)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("注 : 相同产品料号 ，项次需不同 ", "default_module"));
				}
			}
		    
		    String connectDoc = item.getConnectDoc();
		    PmProjectBase proBase  = BussOutStock.queryPojectByNo(connectDoc,userPrincipal.getDataAuth());
		    if(proBase==null) {
		    	throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),connectDoc + ServiceFacade.getMessageSource().getProText("工单号不存在", "default_module")); 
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
		return super.save(context, formList, domainList);
	}
}
