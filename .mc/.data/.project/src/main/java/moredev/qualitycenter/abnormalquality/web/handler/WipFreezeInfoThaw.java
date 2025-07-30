package moredev.qualitycenter.abnormalquality.web.handler;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfoLog;
import moredev.qualitycenter.abnormalquality.dao.WipFreezeInfoDao;


import java.math.BigDecimal;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
/**
*	解冻
* @author 林桂辉
* 2023-03-30
*/
@DynamicUpdateHandler(pageCode = "pageThaw",areaCode = "blockThaw")
public class WipFreezeInfoThaw extends AbstractUpdateHandlerAdapter {
	private static final Logger logger = LoggerFactory.getLogger(WipFreezeInfoThaw.class);
	@Autowired
	WipFreezeInfoDao wipFreezeInfoDao;
	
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
		UserPrincipal userPrincipal = context.getUserPrincipal();		
		UpdateFormDomain updateFormDomain = domainList.get(0);			
		BaseDomain domain = updateFormDomain.getDomain();

		WipFreezeInfo wipFreezeInfo=(WipFreezeInfo)domain;
		wipFreezeInfo.setFreezeFlag("N");
		wipFreezeInfo.setThawTime(DateKit.currentTime());
		wipFreezeInfo.setThawEmp(userPrincipal.getUserId());

		String proSn = wipFreezeInfo.getProductSn();
		String dataAuth = userPrincipal.getDataAuth();
		List<Map<String, Object>> trackingList = wipFreezeInfoDao.getWipTracking(proSn,userPrincipal);
		if (trackingList.size()==0 || trackingList==null) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("不允许解冻非登录组织机构的产品", "default_module"));
		}
		String moNumber = StrKit.toString(trackingList.get(0).get("MO_NUMBER"));
		String modelCode = StrKit.toString(trackingList.get(0).get("MODEL_CODE"));
        int qty = Integer.parseInt(StrKit.toString(trackingList.get(0).get("PRO_QTY")));
        String custCode =StrKit.toString(trackingList.get(0).get("CUST_CODE"));
        String errorNo = StrKit.toString(trackingList.get(0).get("ERROR_NO"));
        String errorFlag = StrKit.toString(trackingList.get(0).get("ERROR_FLAG"));
        String inspectLot=StrKit.toString(trackingList.get(0).get("INSPECT_LOT"));

		WipTracking wipTracking=new WipTracking();
		wipTracking.setId(StrKit.toString(trackingList.get(0).get("ID")));
		wipTracking.setErrorFlag(errorFlag);
		wipTracking.setProSn(proSn);
		wipTracking.setEditTime(DateKit.currentTime());
		wipTracking.setEditUser(userPrincipal.getUserId());
		wipTracking.setIsFreeze("N");
		wipFreezeInfoDao.updateWipTracking(wipTracking);

		//修改库存表冻结标识
		wipFreezeInfoDao.editStockStatusInfoN(proSn,dataAuth);

		String wipFreezeInfoLogId=IdKit.getSortedID();
		WipFreezeInfoLog wipFreezeInfoLog=new WipFreezeInfoLog();
		wipFreezeInfoLog.setId(wipFreezeInfoLogId);
		wipFreezeInfoLog.setModelCode(modelCode);
		wipFreezeInfoLog.setCreateTime(DateKit.currentTime());
		wipFreezeInfoLog.setCreateUser(userPrincipal.getUserId());
		wipFreezeInfoLog.setDataAuth(userPrincipal.getDataAuth());
		wipFreezeInfoLog.setCustCode(custCode);
		wipFreezeInfoLog.setErrorDoc(errorNo);
		wipFreezeInfoLog.setErrorFlag(errorFlag);
		wipFreezeInfoLog.setInspectLot(inspectLot);
		wipFreezeInfoLog.setMoNumber(moNumber);
		wipFreezeInfoLog.setQty(new BigDecimal(qty));	
		wipFreezeInfoDao.saveWipFreezeInfoLogId(wipFreezeInfoLog);	
		BeanUtils.copyProperties(wipFreezeInfo, domain);
		return super.update(context, formList, domainList);
	}
	/**
	* 数据修改完成后处理
	* <br/>在update方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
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
