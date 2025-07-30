package com.more.mes.base.wms.outstock.func;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.doctype.BussDocType;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.base.wms.wmsstock.BussWmsStock;

import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import net.bytebuddy.asm.Advice.This;

/**
 * 
 * @ClassName: OthersOutCommonContorller
 * @Description: 其他出库服务接口
 * @author wangxiang
 * @date 2022-10-17 07:44:04
 */
@RestController
@RequestMapping("/webmvc/api/wms/outstock/others")
public class OthersOutCommonContorller {
	
	private Logger logging = LoggerFactory.getLogger(This.class);	
	
	/**
	 * 
	 * @MethodName: close
	 * @Description: 关结
	 * @author wangxiang
	 * @param docNo
	 * @return Object
	 * @date 2022-10-18 10:25:03
	 */
	@PutMapping("/close/{docNo}")
	@ResponseBody
	public Object close(@PathVariable("docNo") String docNo) {
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		//组织机构
		String dataAuth = userPrincipal.getDataAuth();
		//交接标识  默认不交接
		String isHandover = "N";
		// 收发类型是否交接
		List<WmsDocDispatchType> disList = new ArrayList<WmsDocDispatchType>(); 
		// 单据类型是否交接
		List<WmsDocType> dList =  new ArrayList<WmsDocType>(); 
		try {
			transactionStatus = transactionManager.getTransaction();
			//出库单信息
			WmsOutstockDoc doc = BussOutStock.getOutStockDoc(docNo, dataAuth);
			if("3".equals(doc.getDocStatus())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("出库单已关结", "default_module")); 
			}
			//收发类型
			String dispatchSn = doc.getDispatchSn();
			//有收发类型
			if(StrKit.isNotBlank(dispatchSn)) {
				disList = BussDocType.getIsHandover(dispatchSn, userPrincipal.getDataAuth());
				if (disList != null && disList.size() > 0) {
					if (StrKit.isNotBlank(disList.get(0).getIsHandover()) && 
							disList.get(0).getIsHandover().equals("Y")) {
						isHandover = "Y";
					}
				}
			}else {//无收发类型
				dList = BussDocType.getDocIsHandover(doc.getDocType(), userPrincipal.getDataAuth());
				if (dList != null && dList.size() > 0) {
					if (StrKit.isNotBlank(dList.get(0).getIsHandover()) && 
							dList.get(0).getIsHandover().equals("Y")) {
						isHandover = "Y";
					}
				}
			}
			//如需交接
			if("Y".equals(isHandover)) {
				//如果交接则判断当前单据的物料是否还在库存中，若存在则提示“物料未交接，不允许关结”
				Map<String,Object> map = BussWmsStock.getStockInfo( doc.getDocNo(),userPrincipal.getDataAuth());
				if (!"1".equals(doc.getDocStatus())) {
					if (!("0").equals(map.get("CNUM").toString())) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("物料未交接，不允许关结", "default_module")); 
					}
				}
			}
			//关结操作
			BussOutStock.closeOutStockDocById(doc.getId());
			BussWmsStock.updateSoctInfoStatus(doc.getDocNo(), userPrincipal.getDataAuth(), "2","docNo");
			transactionManager.commit(transactionStatus);
		}catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			logging.error(e.getMessage());
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("异常,关结失败", "default_module")); 
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("关结成功", "default_module"));
	}
	
	
	
	/**
	 * 
	 * @MethodName: OtherOutDocLightUp
	 * @Description: 其他出库——亮灯
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2022-10-17 07:46:15
	 */
	@RequestMapping(value = "/docLightUp/{id}", method = RequestMethod.POST)
	@ResponseBody
	public Object OtherOutDocLightUp(@PathVariable("id") String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return checkLightDoc(userPrincipal.getDataAuth(), id, "14", userPrincipal.getLoginName(),
				userPrincipal.getLocale(), userPrincipal.getUserId());
	}
	
	public Object checkLightDoc(String dataAuth, String docNoId, String type, String loginName, String locale,
			String userId) {
		// TODO Auto-generated method stub
		Map<String, Object> resMap = new HashMap<String, Object>();
		WmsOutstockDoc outstockDoc = ServiceFacade.getDaoSupport().find(docNoId, WmsOutstockDoc.class);
		dataAuth = outstockDoc.getDataAuth();
		if (StrKit.equals(outstockDoc.getDocStatus(), "3")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("单据已关结", "default_module"));
		}
		JdbcTransactionDefinition definition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
//		// 配置事务传播行为： 总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction(definition);
			String res = this.light(dataAuth, outstockDoc.getDocNo(), null, type, loginName, locale);
			if (!res.equals("OK")) {
				transactionManager.rollback(status);
				return Result.fail(res);
			}
			resMap = ExecuteLightUp(outstockDoc.getDocNo(), dataAuth, userId, type);
			transactionManager.commit(status);
		} catch (Throwable e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}

		return Result.success(resMap);
	}

	/**
	 * 
	 * 根据单据号和组织机构 获取单据亮灯的命令信息
	 * 
	 * @param docNo       单据号
	 * @param dataAuth    组织机构
	 * @param modelAction
	 */
	private Map<String, Object> ExecuteLightUp(String docNo, String dataAuth, String userId, String type) {
		// TODO Auto-generated method stub
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			List<WmsBackupMatCmd> cmdList = BussOutStock.getcmdList(docNo, dataAuth);

			BussOutStock.updateLightFlag(dataAuth, docNo, "DJ14", "Y");
			String cmd = null;
			if (cmdList != null && cmdList.size() > 0) {
				int num = cmdList.size();
				String offCmd = "";// 灭灯
				String ligCmd = "";// 亮灯
				String flaCmd = "";// 闪灯
				String lack = "";// 缺料信息
				for (int i = 0; i < num; i++) {
					cmd = (String) cmdList.get(i).getCmd();
					if (cmd.indexOf("@@OFF") != -1) { // 有灭灯指令
						String[] cmdStr = cmd.split("@@OFF");
						offCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
					}
					if (cmd.indexOf("@@LIGHT") != -1) { // 有亮灯指令
						String[] cmdStr = cmd.split("@@LIGHT");
						ligCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
					}
					if (cmd.indexOf("@@FLASH") != -1) { // 有闪灯指令
						String[] cmdStr = cmd.split("@@FLASH");
						flaCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
					}
					if (cmd.indexOf("@@LACK") != -1) { // 有缺料信息
						String[] cmdStr = cmd.split("@@LACK");
						lack += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
					}
				}
				String lightCmd = offCmd + ligCmd + flaCmd;
				if (!lack.equals("")) { // 有缺料信息
					// if (!lightCmd.equals("")) { // 有命令
					BussOutStock.updateLightFlag(dataAuth, docNo, "DJ14", "N");
					map.put("returnMsg", "materialShortage");
				} else {
					if (StrKit.equals(type, "15")) {
						BussOutStock.updateLightFlag(dataAuth, docNo, "DJ14", "N");
					}
					map.put("returnMsg", "addSucc");
					String alertMsg = getLightResMsg(type);
					map.put("msg", alertMsg);
				}
				com.more.led.executor.Shelfexecutor shelf = new com.more.led.executor.Shelfexecutor();
				Boolean isTrue = shelf.Execute(lightCmd);
			} else {
				map.put("returnMsg", "materialPreparation");
				map.put("msg", ServiceFacade.getMessageSource().getProText("无备料信息", "default_module"));
			}

		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
		return map;
	}

	/**
	 * 
	 * 根据单号 执行亮灯/灭灯的存储过程
	 * 
	 * @param dataAuth    组织机构
	 * @param docNo       单据号
	 * @param whCode      仓库
	 * @param type        操作类型
	 * @param modelAction
	 * @return
	 */
	public String light(String dataAuth, String docNo, String whCode, String type, String loginName, String mLang) {
		return this.light(dataAuth, docNo, whCode, null, null, type, null, loginName, mLang);
	}

	/**
	 * 执行亮灯/灭灯的存储过程
	 * 
	 * @param dataAuth  组织机构(M_DATA_AUTH)
	 * @param docNo     单据号(M_DOC_NO)
	 * @param whCode    仓库(M_WH_CODE)
	 * @param storageSn 库位(M_STORAGE_SN)
	 * @param sn        物料条码(M_SN)
	 * @param mark      操作码(M_MARK) 用户(M_EMP)
	 * @return
	 */
	public String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCodeId, String loginName, String mLang) {

		return BussOutStock.light(dataAuth, docNo, whCode, storageSn, storageSn, mark, null, null, null, itemCodeId,
				loginName, mLang);
	}

	private String getLightResMsg(String type) {
		String msg = "";
		switch (type) {
		case "14":
			msg = ServiceFacade.getMessageSource().getProText("亮灯成功", "default_module");
			break;
		case "15":
			msg = ServiceFacade.getMessageSource().getProText("灭灯成功", "default_module");
			break;
		default:
			break;
		}
		return msg;
	}
	
	/**
	 * 
	 * @MethodName: OtherOutDocLightOff
	 * @Description: 其他出库——面灯
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2022-10-17 07:46:15
	 */
	@RequestMapping(value = "/lightoff/{id}", method = RequestMethod.POST)
	@ResponseBody
	public Object OtherOutDocLightOff(@PathVariable("id") String docId) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return checkLightDoc(userPrincipal.getDataAuth(), docId, "15", userPrincipal.getLoginName(),
				userPrincipal.getLocale(), userPrincipal.getUserId());
	}

}
