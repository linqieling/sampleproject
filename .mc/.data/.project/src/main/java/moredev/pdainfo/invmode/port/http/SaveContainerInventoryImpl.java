package moredev.pdainfo.invmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 * 盘点作业详情容器盘点保存
 * 
 * @author lcb
 * @Date 2022年11月18日
 */
public class SaveContainerInventoryImpl implements IHttpService<Object> {

	private static final Logger logger = LoggerFactory.getLogger(SaveContainerInventoryImpl.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		MessageSource source = ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 所有物料SN 1,2,3
		String allItemSn = context.getRequest().getParameter("allItemSN");
		// 盘点单号
		String docNo = context.getRequest().getParameter("docNo");
//		// 是否存在物料 1 存在
//		String existsSn = context.getRequest().getParameter("existSn");
		// 仓库
		String whCode = context.getRequest().getParameter("whCode");
		// 所有数量 1,2,3
		String allItemNum = context.getRequest().getParameter("allItemNum");
		// 用户ID
		String userId = context.getRequest().getParameter("userId");

		if (StrKit.isEmpty(whCode)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("仓库不能为空", "pda_info"));
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}
		
		if (StrKit.isEmpty(userId)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户ID不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		String[] itemSnArray = allItemSn.split(",");
		String[] itemNumArray = allItemNum.split(",");
		if (itemSnArray.length != itemNumArray.length) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("盘点SN与盘点数量个数不一致", "pda_info"));
		} else {
			// //如果盘点数量为空，则取库存的数据
			for (int i = 0; i < itemNumArray.length; i++) {
				try {
//					Integer.valueOf(itemNumArray[i]);
					Double.valueOf(itemNumArray[i]);
				} catch (Exception e) {
					return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("盘点数量非法", "pda_info"));
				}
			}
		}

//		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
//		JdbcTransactionStatus status = null;
		DataBaseUtils dbUtil = new DataBaseUtils();
		
		try {
//			status = transactionManager.getTransaction(); 
			//查询是否开启了需要启用库管员盘点管控配置
			List<Map<String,Object>> controlList=dbUtil.checkControlInvtenroty(dataAuth);
			if (controlList!=null && controlList.size()>0) {
				String controlValue=(String) controlList.get(0).get("VR_VALUE");
				//0:不启用|1:启用
				if (controlValue.equals("1")) {
					//查询是否开启了需要启用库管员盘点管控配置
					List<Map<String,Object>> userControlList=dbUtil.checkUserControlInvtenroty(userId,dataAuth);
					if (userControlList==null || userControlList.size()==0) {
						return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("该用户没有库管员盘点管控权限", "pda_info"));
					}
				}
			}
			
	boolean isSuccess = false;
	String message = "";
	for (int i = 0; i < itemNumArray.length; i++) {

		try {
			//保存前 先较验一下各物料SN是否存在
			// 是否存在物料 1 存在
			String existsSn ;
			Object[] existList = dbUtil.checkInventorySN(itemSnArray[i], docNo, dataAuth, name, whCode, languageType);
			existsSn = (String) existList[0];// 物料SN是否在库存内（1、是 2、否）
			if (!existsSn.equals("1")) {
//				transactionManager.rollback(status);
				return Result.fail(ResponseCode.BAD_REQUEST, "物料SN:"+itemSnArray[i]+"不存在");
			}
			
			Object[] list = dbUtil.saveInventorySN(dataAuth, docNo,itemSnArray[i], existsSn,Double.valueOf(itemNumArray[i]),
					name,  whCode,"", currentIp, languageType);
			String msgres = (String) list[2]; // 结果
			if (msgres.startsWith("OK")) {
				message = msgres.replace("OK:", "");
				isSuccess = true;
			} else {
				isSuccess = false;
				message = msgres.replace("NG:", "");
				break;
			}
			
		} catch (Exception e) {
//			transactionManager.rollback(status);
			isSuccess = false;
			message=e.getMessage() == null ? source.getProText("保存出现异常", "pda_info") : e.getMessage();
			break;
		}
	}
	
//	if (isSuccess) {
//		transactionManager.commit(status);
//	} else {
//		transactionManager.rollback(status);
//	}

	if (isSuccess) {
//		transactionManager.commit(status);
		return Result.success(source.getProText("保存成功", "pda_info"));
	} else {
//		transactionManager.rollback(status);
		return Result.fail(ResponseCode.BAD_REQUEST, message);
	}
			
		} catch (Exception e) {
//			transactionManager.rollback(status);
			return Result.fail(ResponseCode.BAD_REQUEST, e.getMessage());
		}
		
		
	}
}