
package moredev.pdainfo.invmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 * 盘点作业详情个体盘点保存
 * 
 * @author lcb
 * @Date 2022年10月13日
 */
public class SaveSingleInventory implements IHttpService<Object> {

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
		// 物料Sn
		String itemSn = context.getRequest().getParameter("itemSn");
		// 盘点单号
		String docNo = context.getRequest().getParameter("docNo");
		// 是否存在物料 1 存在
		String existsSn = context.getRequest().getParameter("existSn");
		// 仓库
		String whCode = context.getRequest().getParameter("whCode");
		// 库位
		String storageCode = context.getRequest().getParameter("areaCode");
		// 数量
		String itemNum = context.getRequest().getParameter("itemNum");
		// 用户ID
		String userId = context.getRequest().getParameter("userId");

		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}
		
		if (StrKit.isEmpty(userId)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户ID不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(docNo)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("盘点单号不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(existsSn)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("物料不存在", "pda_info"));
		}

		if (StrKit.isEmpty(whCode)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("仓库不能为空", "pda_info"));
		}

		// 数量
		double num = 0;
		// 如果盘点数量为空，则取库存的数据
		if (StrKit.isNotBlank(itemNum)) {
			try {
				num = Double.valueOf(itemNum);
			} catch (Exception e) {
				return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("盘点数量输入不合法", "pda_info"));

			}
		}
		
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		boolean isSuccess = false;
		DataBaseUtils dbUtil = new DataBaseUtils();
		
		//查询是否开启了需要启用库管员盘点管控配置
		List<Map<String,Object>> controlList=dbUtil.checkControlInvtenroty(dataAuth);
		if (controlList!=null || controlList.size()>0) {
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

//		//库位ID 存储过程用的是ID
		String storageId=storageCode;
//		if (!storageCode.equals("")) {
//			List<Map<String,Object>> arealList=dbUtil.checkArea(storageCode,dataAuth);
//			if (arealList!=null && arealList.size()>0) {
//				storageId=arealList.get(0).get("ID").toString();
//			}
//		}
		Object[] list = dbUtil.saveInventorySN(dataAuth,docNo,  itemSn, existsSn, num,name,  whCode, storageId,
				currentIp, languageType);
		String result = (String) list[2];
//		Logger logging = LoggerFactory.getLogger(This.class);
//		logging.error("获取保存盘点物料SN信息结果===result===开始===");
//		logging.error("result="+(String) list[0]+",(String) list[1]="+(String) list[1]+"(String) list[2]="+result);
//		logging.error("获取保存盘点物料SN信息结果===result===结束===");
		if (result.startsWith("OK")) {
			result = result.replace("OK:", "");
			isSuccess = true;
		} else {
			result = result.replace("NG:", "");
			isSuccess = false;
		}

		if (isSuccess) {
			transactionManager.commit(status);
		} else {
			transactionManager.rollback(status);
		}

		if (isSuccess) {
			return Result.success(source.getProText("保存成功", "pda_info"));
		} else {
			return Result.fail(ResponseCode.BAD_REQUEST, result);
		}
	}
}