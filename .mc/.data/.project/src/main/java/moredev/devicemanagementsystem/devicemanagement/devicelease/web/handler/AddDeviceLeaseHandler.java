package moredev.devicemanagementsystem.devicemanagement.devicelease.web.handler;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;

import moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity.CoDeviceRent;
import moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity.CoDeviceRenthistory;

@DynamicInsertHandler(pageCode = "pageAddDeviceLease",areaCode = "blockAddDeviceLease")
public class  AddDeviceLeaseHandler  extends AbstractInsertHandlerAdapter{
	private static final Logger LOGGER = LoggerFactory.getLogger(AddDeviceLeaseHandler.class);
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
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = transactionManager.getTransaction();// 事务		
		Object object=null;		
		boolean status=true;
		String  docNo="";
		try {
			DaoSupport daoSupport = context.getDaoSupport();
			CoDeviceRent coDeviceRent=(CoDeviceRent)domainList.get(0).getDomain();
			CoDeviceRenthistory  coDeviceRenthistory=new CoDeviceRenthistory();
			UserPrincipal userPrincipal = context.getUserPrincipal();
//			try {
				if(StrKit.isBlank(coDeviceRent.getRentNum())) {//采购单未添加默认新增
					GetSnService gss = new GetSnService();
					docNo = gss.getSnForDocNum("DJ44", "", userPrincipal.getUserId(), userPrincipal.getDataAuth());
					if(StrKit.containsIgnoreCase(docNo,"NG")) {
						status=false;
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText("生成单号规则配置异常:"+docNo));
					}
					coDeviceRent.setRentNum(docNo);
				}
//			} catch (Exception e) {
//				LOGGER.info("进入catch块，生成单号规则");
//				 
//			}
			
			coDeviceRenthistory.setId(StrKit.uuid().replace("-", ""));
			coDeviceRenthistory.setRentId(coDeviceRent.getId());
			coDeviceRenthistory.setDataAuth(coDeviceRent.getDataAuth());
			
			coDeviceRenthistory.setRemark(coDeviceRent.getRemark());
			coDeviceRenthistory.setCreateTime(coDeviceRent.getCreateTime());
			coDeviceRenthistory.setCreateUser(coDeviceRent.getCreateUser());
			coDeviceRenthistory.setDeptId(coDeviceRent.getDeptId());
			
			coDeviceRenthistory.setOperatePeople(coDeviceRent.getCreateUser());
			coDeviceRenthistory.setOperateTime(coDeviceRent.getCreateTime());
			coDeviceRenthistory.setOperateType("1");
			daoSupport.insert(coDeviceRenthistory);
		    object=super.save(context, formList, domainList);
		    transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			if(status==false) {
				LOGGER.info("设备租借保存失败,异常信息:{}",ResponseCode.SERVER_ERROR.getCode(),ServiceFacade.getMessageSource().getPlatText(e.getMessage()));
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText("生成单号规则配置异常:"+docNo));
			}
			else {
				LOGGER.info("设备租借保存失败,异常信息:{}",ResponseCode.SERVER_ERROR.getCode(),ServiceFacade.getMessageSource().getPlatText(e.getMessage()));
				throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),ServiceFacade.getMessageSource().getPlatText("保存失败"));
			}
			
		}
	
		return object;
	}
}
