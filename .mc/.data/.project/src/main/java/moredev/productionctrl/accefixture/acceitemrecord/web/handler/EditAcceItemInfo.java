package moredev.productionctrl.accefixture.acceitemrecord.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceItem;
import moredev.productionctrl.accefixture.acceitemrecord.service.AcceItemInfoService;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName 辅料建档修改
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月30日下午1:56:11
 */
@DynamicUpdateHandler(pageCode = "pageAcceItemEdit",areaCode = "blockAcceItemEdit")
public class EditAcceItemInfo extends AbstractUpdateHandlerAdapter {
	AcceItemInfoService acceItemInfoService=new AcceItemInfoService();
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
		UpdateFormDomain updateFormDomain=domainList.get(0);
		AcceItem acceItem = (AcceItem)updateFormDomain.getDomain(); 
		String id = acceItem.getId();
		String itemCodeId = acceItem.getItemCodeId();
		String dataAuth = context.getUserPrincipal().getDataAuth();
		
		BigDecimal thawingMax = new BigDecimal(0);
		BigDecimal thawingMin = new BigDecimal(0);
		
		BigDecimal mixingMax = new BigDecimal(0);
		BigDecimal mixingMin = new BigDecimal(0);
		
		BigDecimal openRemind = new BigDecimal(0);
		BigDecimal openCycle = new BigDecimal(0);
		
		BigDecimal cycleRemind = new BigDecimal(0);
		BigDecimal stockCycle = new BigDecimal(0);
		
		BigDecimal viscosityMax = new BigDecimal(0);
		BigDecimal viscosityMin = new BigDecimal(0);
		if(null != acceItem.getThawingMax()) {
			thawingMax = acceItem.getThawingMax();
		}
		if(null != acceItem.getThawingMin()) {
			thawingMin = acceItem.getThawingMin();
		}

		if(null != acceItem.getMixingMax()) {
			mixingMax = acceItem.getMixingMax();
		}
		if(null != acceItem.getMixingMin()) {
			mixingMin = acceItem.getMixingMin();
		}
	
		if(null != acceItem.getOpenRemind()) {
			openRemind = acceItem.getOpenRemind();
		}
		if(null != acceItem.getOpenCycle()) {
			openCycle = acceItem.getOpenCycle();
		}
		
		if(null != acceItem.getCycleRemind()) {
			cycleRemind = acceItem.getCycleRemind();
		}
		if(null != acceItem.getStockCycle()) {
			stockCycle = acceItem.getStockCycle();
		}
		
		if(null != acceItem.getViscosityMax()) {
			viscosityMax = acceItem.getViscosityMax();
		}
		if(null != acceItem.getViscosityMin()) {
			viscosityMin = acceItem.getViscosityMin();
		}
		
		if (thawingMax.compareTo(thawingMin) == -1) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("回温时长下限不能大于回温时长上限", "default_module"));
		}
		if (mixingMax.compareTo(mixingMin) == -1) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("搅拌时长下限不能大于回温时长上限", "default_module"));
		}
		if (openCycle.compareTo(openRemind) == -1) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("开罐提醒时长不能大于开罐保质期", "default_module"));
		}
		if (stockCycle.compareTo(cycleRemind) == -1) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("过期提醒天数不能大于保质期", "default_module"));
		}
		if (viscosityMax.compareTo(viscosityMin) == -1) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("粘力范围下限不能大于粘力范围上限", "default_module"));
		}
		
		int count=acceItemInfoService.existItmeCodeId(itemCodeId, dataAuth, id);
		if(count >0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("辅料料号存在", "default_module"));
		}
		return super.update(context, formList, domainList);
	}
}
