package moredev.wmsinfo.purchasemanagement.web.handler;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.wmsinfo.purchasemanagement.dao.BussPurchase;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;

/**
 * 
 * @ClassName: PurchaseOrderCloseHandler
 * @Description: 采购单关结
 * @author wangxiang
 * @date 2022-10-08 04:05:44
 */
@DynamicUpdateHandler(pageCode = "pagePurchaseList",areaCode = "blockPurchaseList")
public class PurchaseOrderCloseHandler extends AbstractUpdateHandlerAdapter {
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
		//只能关结操作中状态下的采购订单
		String dataAuth = context.getUserPrincipal().getDataAuth();
		for (int i = 0; i < domainList.size(); i++) {
			UpdateFormDomain domain = domainList.get(i);
			String id = (String)domain.getDomain().getId();
			if(BussPurchase.isMeetCloseCondition(id)) { 
				//获取采购明细，判断交接数量是否等于计划数量
				List<PurchaseOrderDetail> detailList = BussPurchase.queryPoDetailListByPoId(id);
				for (PurchaseOrderDetail purchaseOrderDetail : detailList) {
					String poDetailId = purchaseOrderDetail.getId();
					//获取已下单数量
					int alreadyNum = BussPurchase.getAlreadyNum (poDetailId);
					BigDecimal bigAlreadyNum = new BigDecimal(alreadyNum);
//					BigDecimal receiveNum =purchaseOrderDetail.getAlreadyNum();
					BigDecimal planNum = purchaseOrderDetail.getPlanNum();
					
					
					if(!NumberKit.equals(bigAlreadyNum,planNum)) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("接收数量与计划数量不一致无法关结", "default_module"));
					}
				}
				//校验入库单是否全部关结
				String flag = BussPurchase.checkInDocClosed(id,dataAuth);
				if("N".equals(flag)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("生成的入库单未全部关结", "default_module"));
				}
				BussPurchase.closePurchaseOrder(id,context.getUserPrincipal().getUserId(),new Date());
			}else {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("只能关结操作中的采购单", "default_module")); 
			}
			
		}
		
		return true;
		//return super.update(context, formList, domainList);
	}
}
