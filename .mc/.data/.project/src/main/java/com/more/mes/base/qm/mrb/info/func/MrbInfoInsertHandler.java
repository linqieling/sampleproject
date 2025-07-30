package com.more.mes.base.qm.mrb.info.func;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.qm.mrb.info.BussMrbInfo;
import com.more.mes.common.barcode.GetSnService;

import moredev.common.alarm.AlarmSendMsgCommon;
import moredev.defaultmodule.mrbinfo.model.entity.QmMrbAuditInfo;
import moredev.defaultmodule.mrbinfo.model.entity.QmMrbInfo;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:50:02
 * @description
 */
@DynamicInsertHandler(pageCode = "pageMRBInfoAdd",areaCode = "blockMRBInfoAdd")
public class MrbInfoInsertHandler extends AbstractInsertHandlerAdapter{
	private static final Logger LOGGER = LoggerFactory.getLogger(MrbInfoInsertHandler.class);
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
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		InsertFormDomain insertFormDomain= domainList.get(0);
		QmMrbInfo qmMrbInfo = (QmMrbInfo) insertFormDomain.getDomain();
		String docId = qmMrbInfo.getDocId();
		//BussMrbInfo.isExistDocReview(docId, dataAuth);
		//BussMrbInfo.isExistDocInsert(docId, dataAuth);
		LOGGER.info("fjx:{}",qmMrbInfo.getAlarmtype2());
		String[] alarmtypeArr = qmMrbInfo.getAlarmtype2().split(",");
		if(alarmtypeArr.length > 0) {
			String titleString = "MRB评审信息";	//消息标题
			int msgType = 1; 	//消息类型 平台设置
			String sendMsgCode;				//邮件发送人编码
			String filePathString="";//文件路径
			String templateCode;//消息模板编码
			String containMsg;//消息内容
			String appId = "";//应用id
			
			
			AlarmSendMsgCommon alarmSendMsgCommon = new AlarmSendMsgCommon();
			List<String> receiveUserIdList = new ArrayList<String>();
			//ch
			List<InsertFormDomain> childrens = (List<InsertFormDomain>) domainList.get(0).getChildren();
			if(childrens.isEmpty() && childrens.size() > 0) {
				for(InsertFormDomain children : childrens) {
					QmMrbAuditInfo qmMrbAuditInfo = (QmMrbAuditInfo) children.getDomain();
					receiveUserIdList.add(qmMrbAuditInfo.getUserId());
				}
			}
//			receiveUserIdList.add("6cf6322cdab64c7c9818c83eddc93819");//用户ID集合
			templateCode = "templateDingTalk";//消息模板编码
			sendMsgCode= "MSG"; //邮件发送人编码
			containMsg="消息内容";//消息内容
			appId = context.getAppToolService().getAppId();
			Map<String, Object> resultMap = new HashMap<String, Object>();
			Map<String, Object> innerResultMap = new HashMap<String, Object>();
			for(String alarmtype2  : alarmtypeArr) {
				if(alarmtype2.equals("0")) {
					innerResultMap = alarmSendMsgCommon.alarmMsgByEMail(receiveUserIdList, sendMsgCode, containMsg, titleString,filePathString);//邮件接口测试
					resultMap.put("Email", innerResultMap);
					
				}else if(alarmtype2.equals("1")) {
					innerResultMap = alarmSendMsgCommon.alarmMsgByWX(receiveUserIdList, templateCode, containMsg);
					resultMap.put("DingTalk", innerResultMap);
				}else if(alarmtype2.equals("2")){
					innerResultMap = alarmSendMsgCommon.alarmMsgByDingTakl(receiveUserIdList, templateCode, containMsg);
					resultMap.put("DingTalk", innerResultMap);
				}else if(alarmtype2.equals("3")) {
					innerResultMap = alarmSendMsgCommon.alarmMsgBySystem(receiveUserIdList, containMsg, titleString, msgType, appId);//站内消息提醒
					resultMap.put("System", innerResultMap);
				}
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
		// 单表格
		InsertFormDomain domain = domainList.get(0);
		BaseDomain baseDomain = domain.getDomain();
		
		QmMrbInfo qmMrbInfo = (QmMrbInfo) baseDomain;
		UserPrincipal userPrincipal = context.getUserPrincipal();
		GetSnService gss = new GetSnService();
		String docNo = gss.getSnForDocNum("DJ23", "", userPrincipal.getUserId(), userPrincipal.getDataAuth());
		if(docNo.substring(0, 2).equals("NG")) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),docNo); 
		}
		qmMrbInfo.setDocNo(docNo);
		qmMrbInfo.setAlarmtype2(qmMrbInfo.getAlarmtype2());
		
		//检验单IS_Review 设置为 Y
		String docId = qmMrbInfo.getDocId();
		QmInspectInfo inspectInfoTemp = InspectionDao.queryCurrentInspectInfoById(docId);
		inspectInfoTemp.setIsReview("Y");
		InspectionDao.editInspectStatus(inspectInfoTemp);
		
		return super.save(context, formList, domainList);
	}
}
