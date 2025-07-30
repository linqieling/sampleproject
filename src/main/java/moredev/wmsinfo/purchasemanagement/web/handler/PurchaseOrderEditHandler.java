package moredev.wmsinfo.purchasemanagement.web.handler;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.wmsinfo.purchasemanagement.dao.BussPurchase;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;

/**
 * 
 * @ClassName: PurchaseOrderEditHandler
 * @Description: 采购管理编辑接口
 * @author wangxiang
 * @date 2022-12-05 10:13:31
 */
@DynamicUpdateHandler(pageCode = "pageEditPurchaseOrder",areaCode = "blockEditPurchaseOrder")
public class PurchaseOrderEditHandler extends AbstractUpdateHandlerAdapter {
	
	
	private static final Logger LOGGER = LoggerFactory.getLogger(PurchaseOrderEditHandler.class);

	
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
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public List<UpdateForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		List<UpdateForm> formList = super.dataBind(context, requestBody);
		UpdateForm form = formList.get(0);
		// 获取子表数据
		List<UpdateForm> list = form.getChildren();
		if(CollKit.isEmpty(list)) {
			LOGGER.info("子表数据列表为空");
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("采购明细为空","default_module")); 
		}
//		for (int i = 0; i < list.size(); i++) {
//			list.get(i).setItemValue("itemSeq", new BigDecimal(i+1));//重新排序
//		}
		//form.setChildren(list);//回填修改后的子表数据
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
		for (int i = 0; i < domainList.size(); i++) {
			UpdateFormDomain domain = domainList.get(i);
			//更新的明细 需要验证计划数量是否大于已下达数量
			for (int j = 0; j < domain.getChildren().size(); j++) {
				PurchaseOrderDetail detail = (PurchaseOrderDetail)domain.getChildren().get(j).getDomain();
				if("update".equals(domain.getChildren().get(j).getSysAction())) {
					//采购明细 已下达数量
					int count =	BussPurchase.queryAlreadyNumByDetailId(detail.getId());
					if(detail.getPlanNum().compareTo(NumberKit.toBigDecimal(count)) < 0 ) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("物料明细计划数量需要大于已下达数量","default_module")); 
					}
					//删除操作,需要无下达
				}else if("delete".equals(domain.getChildren().get(j).getSysAction())) {
					int count =	BussPurchase.queryAlreadyNumByDetailId(detail.getId());
					if(count > 0 ) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("物料已存在采购入库单无法删除","default_module")); 
					}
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
