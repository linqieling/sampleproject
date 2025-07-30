package com.more.mes.base.wms.outmateriel.func;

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
import com.more.mes.base.wms.outmateriel.BussOutMateriel;
import com.more.mes.base.wms.wmsstock.BussWmsStock;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import net.bytebuddy.asm.Advice.This;

@RestController
@RequestMapping("/webmvc/api/wms/outMateriel")
public class CloseOutStockDoc {
	
	
	private Logger logging = LoggerFactory.getLogger(This.class);	

	/**
	 * 
	 * @MethodName: closeOutMateriel
	 * @Description: 关结生产领料单
	 * @param id
	 * @return Object
	 * @date 2022年9月15日 15点35分
	 */
	@PutMapping("/close/{id}")
	@ResponseBody
	public Object closeOutMateriel(@PathVariable("id") String id) {
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String userId = "";
			if (userPrincipal != null) {
				userId = userPrincipal.getUserId();
			}

			List<Map<String, Object>> docItemList = BussOutMateriel.getOutstockItemId(id);
			Map<String, Object> docMap = new HashMap<String, Object>();
			String delId = "";// 需要删除的id
			if (docItemList != null && docItemList.size() > 0) {
				int dNum = docItemList.size();
				for (int j = 0; j < dNum; j++) {
					docMap = docItemList.get(j);
					if (j == 0) {
						delId = StrKit.toString(docMap.get("ID"));
					} else {
						delId = delId + "," + docMap.get("ID");
					}
				}
			}

			String[] strArray = delId.split(",");
			List<Map<String, Object>> itemList = null;
			List<Map<String, Object>> docList = null;
			List<Map<String, Object>> docLists = null;
			List<WmsDocDispatchType> disList = new ArrayList<WmsDocDispatchType>(); // 收发类型是否交接
			List<WmsDocType> dList =  new ArrayList<WmsDocType>(); // 单据类型是否交接
			String docNum = null;
			String dataAuth = null;
			String status = null;
			String isHandover = "N";
			// 判断是否交接
			int sNum = strArray.length;
			for (int i = 0; i < sNum; i++) {
				// 根据id获取单据号
				itemList = BussOutMateriel.getOutstockItemDoc(strArray[i]);

				if (itemList != null && itemList.size() > 0) {
					if (StrKit.isNotBlank(itemList.get(0).get("DOC_NO"))) {
						docNum = (String) itemList.get(0).get("DOC_NO");
						dataAuth = (String) itemList.get(0).get("DATA_AUTH");
					}
				}

				docLists = BussOutMateriel.getOutDocStatus(docNum, dataAuth);
				if (docLists != null && docLists.size() > 0) {
					if (StrKit.isNotBlank(docLists.get(0).get("DOC_STATUS"))) {
						status = (String) docLists.get(0).get("DOC_STATUS");
					}
				}
				docList = BussOutMateriel.getOutDocType(docNum, dataAuth);
				if (docList != null && docList.size() > 0) {
					if (StrKit.isNotBlank(docList.get(0).get("DISPATCH_SN"))) { // 有收发类型
						disList = BussDocType.getIsHandover(StrKit.toString(docList.get(0).get("DISPATCH_SN")),
								dataAuth);
						if (disList != null && disList.size() > 0) {
							if (StrKit.isNotBlank(disList.get(0).getIsHandover()) && 
									disList.get(0).getIsHandover().equals("Y")) {
								isHandover = "Y";
							}
						}
					} else { // 没有收发类型
						dList = BussDocType.getDocIsHandover(StrKit.toString(docList.get(0).get("DOC_TYPE")), dataAuth);
						if (dList != null && dList.size() > 0) {
							if (StrKit.isNotBlank(dList.get(0).getIsHandover()) && 
									dList.get(0).getIsHandover().equals("Y")) {
								isHandover = "Y";
							}
						}
					}
				}
			}
			// 如果交接则判断当前单据的物料是否还在库存中，若存在则提示“物料未交接，不允许关结”
			if (isHandover.equals("Y")) {
				Map<String, Object> map = BussWmsStock.getStockInfo(dataAuth, docNum);
				if (!status.equals("1")) {
					if (!StrKit.toString(map.get("CNUM")).equals("0")) {
						return Result.success(ServiceFacade.getMessageSource().getProText("物料未交接，不允许关结", "default_module"));

					}
				}
			}
			// 20200616 csj 单据亮灯状态下不允许关结
			int flag = BussOutMateriel.isDocLight(docNum, dataAuth);
			if (flag > 0) {
				return Result.success(ServiceFacade.getMessageSource().getProText("单据亮灯状态下不允许关结", "default_module"));
			}
			transactionStatus = transactionManager.getTransaction();
			int num = strArray.length;
			for (int i = 0; i < num; i++) {
				itemList = BussOutMateriel.getOutstockItemDoc(strArray[i]);
				if (itemList != null && itemList.size() > 0) {
					if (StrKit.isNotBlank(itemList.get(0).get("DOC_NO"))) {
						docNum = (String) itemList.get(0).get("DOC_NO");
					}
				}

				BussOutMateriel.finishOtherDoc(docNum, dataAuth, userId);
				BussOutMateriel.closeOutstockItem(docNum, dataAuth, userId);
				BussWmsStock.updateSoctInfoStatus(dataAuth, strArray[i], "2");
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			logging.error("生产领料关结失败:"+this.getClass(),e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("生产领料关结失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("关结成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: docLightUp
	 * @Description: 单据亮灯
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-18
	 */
	@RequestMapping(value = "/docLightUp/{id}", method = RequestMethod.POST)
	@ResponseBody
	public Object docLightUp(@PathVariable("id") String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return checkLightDoc(userPrincipal.getDataAuth(), id, "14", userPrincipal.getLoginName(),
				userPrincipal.getLocale(), userPrincipal.getUserId());
	}

	/**
	 * 
	 * @MethodName: docLightUp
	 * @Description: 单据缺料信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-18
	 */
	@RequestMapping(value = "/tallyLightLackInfo/{id}", method = RequestMethod.POST)
	@ResponseBody
	public Object tallyLightLackInfo(@PathVariable("id") String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return getLightLackInfo(id);
	}

	private Object getLightLackInfo(String id) {
		// TODO Auto-generated method stub
		WmsOutstockDoc outstockDoc = ServiceFacade.getDaoSupport().find(id, WmsOutstockDoc.class);
		String docNum = outstockDoc.getDocNo();
		String dataAuth = outstockDoc.getDataAuth();
		List<WmsBackupMatCmd> cmdList = BussOutMateriel.getcmdList(docNum, dataAuth);
		String cmd = null;
		List<Map<String, String>> lackList = new ArrayList<Map<String, String>>();
		if (cmdList != null && cmdList.size() > 0) {
			int num = cmdList.size();
			String lack = "";// 缺料信息
			for (int i = 0; i < num; i++) {
				cmd = (String) cmdList.get(i).getCmd();
				if (cmd.indexOf("@@LACK") != -1) { // 有缺料信息
					String[] cmdStr = cmd.split("@@LACK");
					lack += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
				}
			}
			String repStr = lack.replaceAll("\\{", "");
			String[] spStr = repStr.split("}");// 有多少料缺料
			int sNum = spStr.length;
			for (int i = 0; i < sNum; i++) {
				String[] firLack = spStr[i].split(",");
				Map<String, String> map = new HashMap<String, String>();
				CoItem coItem = BussOutMateriel.getCoItem(firLack[0]);
				map.put("itemCode", coItem.getItemCode());
				map.put("needNum", firLack[1]);
				map.put("eleNum", firLack[2]);
				map.put("comNum", firLack[3]);
				map.put("lackNum", firLack[4]);
				lackList.add(map);
			}
		}
		return Result.success(lackList);
	}

	/**
	 * 
	 * @MethodName: docLightOff
	 * @Description: 单据灭灯
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-18
	 */
	@RequestMapping(value = "/docLightOff/{id}", method = RequestMethod.POST)
	@ResponseBody
	public Object docLightOff(@PathVariable("id") String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return checkLightDoc(userPrincipal.getDataAuth(), id, "15", userPrincipal.getLoginName(),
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
				return Result.fail(ResponseCode.BAD_REQUEST, res);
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
			List<WmsBackupMatCmd> cmdList = BussOutMateriel.getcmdList(docNo, dataAuth);

			BussOutMateriel.updateLightFlag(dataAuth, docNo, "DJ11", "Y", userId);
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
					// 2024-8-12 wzy 缺料时亮灯标志也打开
					// BussOutMateriel.updateLightFlag(dataAuth, docNo, "DJ11", "N", userId);
					map.put("returnMsg", "materialShortage");
				} else {
					if (StrKit.equals(type, "15")) {
						BussOutMateriel.updateLightFlag(dataAuth, docNo, "DJ11", "N", userId);
					}
					map.put("returnMsg", "addSucc");
					String alertMsg = getLightResMsg(type);
					map.put("msg", alertMsg);
				}
				com.more.led.executor.Shelfexecutor shelf = new com.more.led.executor.Shelfexecutor();
				//Boolean isTrue = shelf.Execute(lightCmd);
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

		return BussOutMateriel.light(dataAuth, docNo, whCode, storageSn, storageSn, mark, null, null, null, itemCodeId,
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

}
