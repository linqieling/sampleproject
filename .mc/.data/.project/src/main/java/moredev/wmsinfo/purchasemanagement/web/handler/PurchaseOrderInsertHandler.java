package moredev.wmsinfo.purchasemanagement.web.handler;

import java.util.ArrayList;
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
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;

import moredev.wmsinfo.purchasemanagement.dao.BussPurchase;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;

/**
 * 
 * @ClassName: PurchaseOrderInsertHandler
 * @Description: 采购管理新增
 * @author wangxiang
 * @date 2022-12-05 10:12:51
 */
@DynamicInsertHandler(pageCode = "pageAddPurchaseOrder",areaCode = "blockAddPurchaseOrder")
public class PurchaseOrderInsertHandler  extends AbstractInsertHandlerAdapter{
	
	private static final Logger LOGGER = LoggerFactory.getLogger(PurchaseOrderInsertHandler.class);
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
		// 先调用父类提供的数据校验方法进行基本校验
		super.dataValidate(context, formList, domainList);
		// 单表格
		InsertFormDomain domain = domainList.get(0);
		//子表
		List<? extends InsertFormDomain> childrenList  = domain.getChildren();
		
		if(CollKit.isEmpty(childrenList)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("采购明细为空","default_module")); 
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
		// 单表格
		InsertFormDomain domain = domainList.get(0);
		BaseDomain baseDomain = domain.getDomain();
		PurchaseOrder wmsPoInfo = (PurchaseOrder)baseDomain;
		UserPrincipal userPrincipal = context.getUserPrincipal();
		if(StrKit.isBlank(wmsPoInfo.getPoDoc())) {//采购单未添加默认新增
			GetSnService gss = new GetSnService();
			String  docNo = gss.getSnForDocNum("DJ01", "", userPrincipal.getUserId(), userPrincipal.getDataAuth());
			if(StrKit.containsIgnoreCase(docNo,"NG")) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode()
						,ServiceFacade.getMessageSource().getProText("生成单号规则配置异常:","default_module")+docNo); 
			}
			wmsPoInfo.setPoDoc(docNo);
		}else {//手动填写的采购单,唯一性判断
			if(BussPurchase.isExistPoDoc(wmsPoInfo.getPoDoc(), context.getUserPrincipal().getDataAuth())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode()
						,ServiceFacade.getMessageSource().getProText("采购单号重复","default_module")); 
			}
		}
		wmsPoInfo.setId(IdKit.fastSimpleUUID());
		wmsPoInfo.setStatus("1");//开立状态
		wmsPoInfo.setOpenMan(context.getUserPrincipal().getUserId());//开单人
		wmsPoInfo.setOpenTime(DateKit.currentTime());//开单时间
		wmsPoInfo.setCreateTime(DateKit.currentTime());
		wmsPoInfo.setCreateUser(context.getUserPrincipal().getUserId());
		wmsPoInfo.setDataAuth(context.getUserPrincipal().getDataAuth());
		wmsPoInfo.setDeptId(context.getUserPrincipal().getDeptId());
		//明细处理
		List<PurchaseOrderDetail> list = new ArrayList<PurchaseOrderDetail>();
		for (int i = 0; i < domain.getChildren().size(); i++) {
			PurchaseOrderDetail detail  = (PurchaseOrderDetail)domain.getChildren().get(i).getDomain();
			detail.setId(IdKit.fastSimpleUUID());
//			detail.setItemSeq(new BigDecimal(i+1));
			detail.setDeptId(context.getUserPrincipal().getDeptId());
			detail.setDataAuth(context.getUserPrincipal().getDataAuth());
			detail.setCreateUser(context.getUserPrincipal().getUserId());
			detail.setCreateTime(DateKit.currentTime());
			detail.setPoId(wmsPoInfo.getId());
			list.add(detail);
		}
		 
		ServiceFacade.getDaoSupport().insert(wmsPoInfo);
		ServiceFacade.getDaoSupport().insert(list.toArray());
		
		return Response.success(ServiceFacade.getMessageSource().getProText("新增采购单成功","default_module"));
	}
}
