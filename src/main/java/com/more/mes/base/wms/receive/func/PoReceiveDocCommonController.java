package com.more.mes.base.wms.receive.func;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.doctype.BussDocType;
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.base.wms.receive.vo.WmsReceiveItemVo;

import moredev.common.cls.label.LabelPrinting;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.wmsmanage.stockmanagement.erp.ReceiveOrderWriteBackBase;
import moredev.wmsinfo.wmsmanage.stockmanagement.erp.ReceiveOrderWriteBackService;

/**
 * 
 * @ClassName: PoReceiveDocCommonController
 * @Description: 采购入库controller
 * @author wangxiang
 * @date 2023-01-04 09:34:37
 */
@RestController
@RequestMapping("/webmvc/api/wms/receive/po")
public class PoReceiveDocCommonController {
	 
	private static final Logger LOGGER = LoggerFactory.getLogger(PoReceiveDocCommonController.class);
	
	
	/**
	 * 
	 * @MethodName: loadItemByPoId
	 * @Description: 根据采购单,预加载采购入库单的物料清单
	 * @author wangxiang
	 * @param poId
	 * @return List<WmsReceiveItemVo>
	 * @date 2022-09-08 10:55:34
	 */
	@GetMapping("/loadItemByPoId/{poId}")
	@ResponseBody
    public List<WmsReceiveItemVo> loadItemByPoId(@PathVariable("poId") String poId) {
		
        return BussReceive.loadItemByPoId(poId);
	} 
	
	
	/**
	 * 
	 * @MethodName: syncErp
	 * @Description: 回传
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2023-01-29 16:38:13
	 */
	@PutMapping("/syncErp/{id}")
	@ResponseBody
	public Object syncErp(@PathVariable("id") String id){
		
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		try {
			transactionStatus = transactionManager.getTransaction();
			//获取当前入库单
			WmsReceiveDoc doc = BussReceive.getWmsReceiveDocById(id);
			//入库单回传
			ReceiveOrderWriteBackBase receiveback = new ReceiveOrderWriteBackService();
			
			Map<String,String> resMap = receiveback.sync(doc.getDocType(),doc.getDocNo(), doc.getDataAuth());
			//事务提交
			transactionManager.commit(transactionStatus);
			
			if("NG".equals(resMap.get("res"))) {
				return Result.fail(resMap.get("msg"));
			}
			return Result.success(resMap.get("msg"));

		}catch (Exception e) { 
			//事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("回传失败", "default_module")); 
		}
	}
	
	
	
	
	
	/**
	 * 
	 * @MethodName: syncReceiveDoc
	 * @Description: 供应链同步
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2023-01-29 14:38:18
	 */
	@PutMapping("/sync/{id}")
	@ResponseBody
	public Object syncReceiveDoc(@PathVariable("id") String id){
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		try {
			transactionStatus = transactionManager.getTransaction();
			//获取当前入库单
			WmsReceiveDoc doc = BussReceive.getWmsReceiveDocById(id);
			//只能同步开立状态的采购单
			if(!"1".equals(doc.getDocStatus())){
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("只能同步开立状态的采购单", "default_module")); 
			}
			
			JSONObject mapPara = new JSONObject();
			mapPara.put("supplierCode", "");
			mapPara.put("salesStatus", "");
			mapPara.put("sendDateStart", "");
			mapPara.put("sendDateEnd", "");
			mapPara.put("outCode", "");
			mapPara.put("salesStatus", "4");
			LabelPrinting label = new LabelPrinting();
			String tempStr = doc.getDocNo().substring(0, 2);
			if ("ck".equals(tempStr.toLowerCase())) {
				mapPara.put("salesOutCode", doc.getDocNo());
				label.salesOutDataQuery(ServiceFacade.getDaoSupport(),mapPara, userPrincipal.getDataAuth(), userPrincipal.getUserId(), userPrincipal.getUserDetails().getLoginName());
			} else if ("rk".equals(tempStr.toLowerCase())) {
				mapPara.put("inCode", doc.getDocNo());
				label.purchaseInSyncOut(ServiceFacade.getDaoSupport(),mapPara, userPrincipal.getDataAuth(), userPrincipal.getUserId(), userPrincipal.getUserDetails().getLoginName());
			}
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("同步失败", "default_module")); 
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("同步成功", "default_module"));
	}
	
	
	/**
	 * 
	 * @MethodName: closeReceiveDoc
	 * @Description: 关结入库单
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2022-09-14 05:53:02
	 */
	@PutMapping("/close/{id}")
	public Object closeReceiveDoc(@PathVariable("id") String id){
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		//交接标志
		String isHandover = "N";
		//检验标志
		String isSample = "N";
		// 收发类型是否交接
		List<WmsDocDispatchType> disList = new ArrayList<WmsDocDispatchType>(); 
		// 单据类型是否交接
		List<WmsDocType> dList =  new ArrayList<WmsDocType>();
		try {
			transactionStatus = transactionManager.getTransaction();
			//获取当前入库单
			WmsReceiveDoc doc = BussReceive.getWmsReceiveDocById(id);
			
			String docDataAuth = doc.getDataAuth();
			
			if(!docDataAuth.equals(userPrincipal.getDataAuth())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode()
						, ServiceFacade.getMessageSource().getProText("不能关结其他组织机构的入库单","default_module")); 
			}
			
			if("3".equals(doc.getDocStatus())) {
              throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode()
						, ServiceFacade.getMessageSource().getProText("入库单已关结","default_module"));
              
               
			}
			//收发类型
			String dispatchSn = doc.getDispatchSn();
			//单据类型交接
			String docType = doc.getDocType();
			// 单据来源
			String docSource = doc.getDocSource();
			//有收发类型
			if(StrKit.isNotBlank(dispatchSn)) {
				//是否收发类型交接
				// disList = BussDocType.getIsHandover(dispatchSn, userPrincipal.getDataAuth());
				// 2024年4月15日 ztf 增加查询条件单据类型 37221
				disList = BussDocType.getIsHandoverByDocType(dispatchSn, userPrincipal.getDataAuth(), "DJ02");
				if (disList != null && disList.size() > 0) {
					if (StrKit.isNotBlank(disList.get(0).getIsHandover()) && 
							disList.get(0).getIsHandover().equals("Y")) {
						isHandover = "Y";
					}
				}
				
			}else {//无收发类型
				//是否单据类型交接
				dList = BussDocType.getDocIsHandover(docType, userPrincipal.getDataAuth());
				if (dList != null && dList.size() > 0) {
					if (StrKit.isNotBlank(dList.get(0).getIsHandover()) && 
							dList.get(0).getIsHandover().equals("Y")) {
						isHandover = "Y";
					}
				}		
			}
			// 如需交接
			// 且数据来源为销售发货自动生成 4 ztf 2024年4月17日 37221
			if("Y".equals(isHandover) && "4".equals(docSource)) {
				//判断入库单是否完成交接（总物料SN数量是否都交接）
				// if(!BussReceive.receiveisHandover(id)) { 
				if(!BussReceive.allReceiveisHandover(id)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("物料未交接,不允许关结","default_module")); 
				}
			}
			//根据收发获取检验标志
			if( BussReceive.getDocIsInspectDispatch(doc.getDocNo(), userPrincipal.getDataAuth())) {
				isSample="Y";
			}else {
				//根据单据类型获取检验标志
				if(BussReceive.getDocIsInspect(doc.getDocNo(), userPrincipal.getDataAuth())) {
					isSample="Y";
				}
			} 
			if("Y".equals(isSample)) {
				int count = BussReceive.checkIsInspectFinish(doc.getDocNo(), userPrincipal.getDataAuth());
				if(count != 0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("物料未检验完成,不允许关结", "default_module")); 
				}
			}
			//关结操作
			BussReceive.closePoReceive(doc.getId(), userPrincipal.getDataAuth());
			//入库关结
			// BussWmsStock.updateReceiveSoctInfoStatus(doc.getDocNo(),userPrincipal.getDataAuth(),
			// "2");
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage()); 
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("关结成功","default_module"));
	}

	/**
	 * 送检
	 *
	 */
	@PostMapping("/sendOver")
	public Object sendOver() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jsonObject = new JSONObject(requestPostData);
		String dataAuth = (String) jsonObject.get("dataAuth");
		String docNum = (String) jsonObject.get("docNum");
		String itemCodeId = (String) jsonObject.get("itemCodeId");
		return BussReceive.sendOver(dataAuth, docNum, itemCodeId, userPrincipal);
	}
}
