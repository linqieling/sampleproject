package moredev.wmsinfo.wmsmanage.allot.web.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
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
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.wmsinfo.wmsmanage.allot.dao.AllotDao;
import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotDoc;
import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotItem;
import moredev.wmsinfo.wmsmanage.allot.service.AllotService;
import moredev.wmsinfo.wmsmanage.stockmanagement.erp.AllotWriteBackBase;
import moredev.wmsinfo.wmsmanage.stockmanagement.erp.AllotWriteBackService;
import net.bytebuddy.asm.Advice.This;

/**
 * @Title 调拨界面操作
 * @Description 调拨界面操作
 * @ClassName AlltoPageOperation
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-14 wzy 创建类
 */
@RestController
@RequestMapping("/webmvc/api/allotInfo")
public class AlltoController {
	private Logger logging = LoggerFactory.getLogger(This.class);

	@Autowired
	private AllotService allotService;

	/**
	 * 
	 * @MethodName: closeDocNo
	 * @Description: 关结入库单
	 * @author wzy
	 * @param id
	 * @return Object
	 * @date 2022-09-14 05:53:02
	 */
	@PutMapping("/closeDocNo/{id}")
	@ResponseBody
	public Object closeDocNo(@PathVariable("id") String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		AllotDao bussAllot = new AllotDao();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			Boolean statusFlag = bussAllot.checkDocNoStatus(id, "3");
			if (statusFlag) {
				transactionManager.rollback(status);
				return Result.fail(ServiceFacade.getMessageSource().getProText("单据已关结", "default_module"));
			}
			String sql = "SELECT count(1) from "
					+ "T_WMS_ALLOT_DOC t left join T_WMS_ALLOT_ITEM t2 on t.id =  t2.doc_id "
					+ "LEFT JOIN T_WMS_ALLOT_DETAIL t3 on t2.id  = t3.item_id "
					+ "WHERE t.id = ? and t3.HANDOVER_TIME  is null and (t3.HANDOVER_emp is null or t3.HANDOVER_emp = '') and (t3.id is not  null or t3.id != '') ";
			int num = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] {id});
			if(num > 0) {
				transactionManager.rollback(status);
				return  Result.fail(ServiceFacade.getMessageSource().getProText("存在未交接的物料sn，请先执行调拨入库，再操作手动关结", "default_module"));
			}
			// WmsAllotDoc allotDoc = bussAllot.checkAllotInfo(id);
			WmsAllotDoc allotDoc = ServiceFacade.getDaoSupport().find(id, WmsAllotDoc.class);
			// 单号
			String docNo = allotDoc.getDocNo();
			// 单号状态
			String docStatus = allotDoc.getDocStatus();
			// 收发类型
			String dispatchSn = allotDoc.getDispatchSn();
			// 组织机构
			String auth = allotDoc.getDataAuth();
//			if (!auth.equals(userPrincipal.getDataAuth())) {
//				return Result.fail(ServiceFacade.getMessageSource().getProText("组织机构不同，不允许关结", "default_module"));
//			}
			String handoverFlag = "";
			WmsDocDispatchType dispatchType = bussAllot.getIsHandover(dispatchSn, auth);
			if (null != dispatchType) {
				String isHandover = dispatchType.getIsHandover();

				if (StrKit.isNotBlank(isHandover)) {
					// 收发类型交接
					if (isHandover.equals("Y")) {
						handoverFlag = "Y";

					} else {
						transactionManager.rollback(status);
						return Result.fail(ServiceFacade.getMessageSource().getProText("该单号未交接，不允许关结", "default_module"));
					}
				} else {
					// 没有收发类型
					WmsDocType docType = bussAllot.getDocIsHandover(allotDoc.getDocType(), auth);
					if (null != docType) {
						if (StrKit.isNotBlank(docType.getIsHandover())) {
							// 单据类型交接
							if (StrKit.toString(docType.getIsHandover()).equals("Y")) {
								handoverFlag = "Y";
							} else {
								transactionManager.rollback(status);
								return Result.fail(ServiceFacade.getMessageSource().getProText("该单号未交接，不允许关结", "default_module"));
							}
						}
					}
				}
			}

			if (docStatus.equals("2") && "Y".equals(handoverFlag)) {
				// 判断当前物料表交接数量是否大于计划数量来确定是否交接
				int count = bussAllot.checkDocQty(id, auth);
				if (0 != count) {
					transactionManager.rollback(status);
					return Result.fail(ServiceFacade.getMessageSource().getProText("该单号未交接，不允许关结", "default_module"));
				}
			}

			allotDoc.setDocStatus("3");
			allotDoc.setCloseEmp(userPrincipal.getUserId());
			allotDoc.setCloseTime(DateKit.currentTime());
			ServiceFacade.getDaoSupport().update(allotDoc);
			bussAllot.closeAllotItemByNo(allotDoc.getId(), auth, "3", userPrincipal.getUserId(), DateKit.currentTime());
			if (null != allotDoc) {
				// 调入组织不为空且不等于当前组织则生成调拨单
				if (StrKit.isNotBlank(allotDoc.getDataAuthIn()) && !allotDoc.getDataAuthIn().equals(auth)) {
					allotDoc.setId(IdKit.simpleUUID());
					allotDoc.setDataAuth(allotDoc.getDataAuthIn());
					allotDoc.setDocStatus("1");
					allotDoc.setIsUploadErp("N");
					ServiceFacade.getDaoSupport().insert(allotDoc);
					// 物料行新增一笔数据
					List<WmsAllotItem> list = bussAllot.getAllotItem(id, auth);
					for (WmsAllotItem wmsAllotItem : list) {
						wmsAllotItem.setDataAuth(allotDoc.getDataAuthIn());
						wmsAllotItem.setId(IdKit.simpleUUID());
						wmsAllotItem.setPlanQty(wmsAllotItem.getReceiveQty());
						wmsAllotItem.setReceiveQty(new BigDecimal(0));
						wmsAllotItem.setDocId(allotDoc.getId());
						ServiceFacade.getDaoSupport().insert(wmsAllotItem);
					}
				}
			}
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("调拨单关结失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("调拨单关结失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("调拨单关结成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: getAllotDocNoStatus
	 * @Description: 获取调拨单状态
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-27
	 */
	@RequestMapping(value = "/getAllotDocNoStatus", method = RequestMethod.POST)
	@ResponseBody
	public Object getAllotDocNoStatus(HttpServletRequest request, @RequestBody Map<String, Object> map) {

		WmsAllotDoc allotDoc = null;
		try {
			allotDoc = ServiceFacade.getDaoSupport().find(map.get("ID").toString(), WmsAllotDoc.class);
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("获取调拨单状态失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取调拨单状态失败", "default_module"));
		}
		return Result.success(allotDoc);
	}

	/**
	 * 
	 * @MethodName: erpConfirm
	 * @Description: 回传erp
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-11-3
	 */
	@RequestMapping(value = "/erpConfirm", method = RequestMethod.POST)
	@ResponseBody
	public Object erpConfirm(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		WmsAllotDoc allotDoc = null;
		WmsAllotItem allotItem;
		Map<String, String> resMap = new HashMap<String, String>();
		List<Map<String, String>> list = new ArrayList<Map<String, String>>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			allotDoc = ServiceFacade.getDaoSupport().find(map.get("DOC_ID").toString(), WmsAllotDoc.class);
			if (!allotDoc.getDocStatus().equals("2")) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("单据不是操作中状态", "default_module"));
			}
			if (!allotDoc.getDataAuth().equals(userPrincipal.getDataAuth())) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("组织机构不同不允许操作", "default_module"));
			}
			allotItem = ServiceFacade.getDaoSupport().find(map.get("ID").toString(), WmsAllotItem.class);
			AllotWriteBackBase backBase = new AllotWriteBackService();
			resMap = backBase.sync(allotDoc.getDocNo(), allotDoc.getDataAuth(), map.get("ID").toString(), "");
			resMap.put("dacNo", allotDoc.getDocNo());
			list.add(resMap);
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("调拨单回传失败:" + this.getClass(), e);
			return Result.fail(ServiceFacade.getMessageSource().getProText("调拨单回传失败", "default_module"));
		}
		if (resMap.get("res").equals("NG")) {
			return Result.fail(resMap.get("msg"));
		}
		return Result.success(resMap);
	}

	/**
	 * 
	 * @MethodName: getTransferInAuth
	 * @Description: 获取调入组织机构信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-11-3
	 */
	@RequestMapping(value = "/getTransferInAuth", method = RequestMethod.POST)
	@ResponseBody
	public Object getTransferInAuth(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		UserPrincipal principal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			return allotService.getTransferInAuth(principal, map);
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("获取调入组织机构信息失败:" + this.getClass(), e);
			return Result.fail(ServiceFacade.getMessageSource().getProText("获取调入组织机构信息失败", "default_module"));
		}

	}

	/**
	 * 
	 * @MethodName: getTransferInAuth
	 * @Description: 获取调入组织机构信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-11-3
	 */
	@RequestMapping(value = "/getcallInWhCode", method = RequestMethod.POST)
	@ResponseBody
	public Object getcallInWhCode(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		UserPrincipal principal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			return allotService.getcallInWhCode(principal, map);
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("获取调入仓库信息失败:" + this.getClass(), e);
			return Result.fail(ServiceFacade.getMessageSource().getProText("获取调入组织机构信息失败", "default_module"));
		}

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
		return allotService.checkLightDoc(userPrincipal.getDataAuth(), id, "27", userPrincipal.getLoginName(),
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
		return allotService.getLightLackInfo(id);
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
		return allotService.checkLightDoc(userPrincipal.getDataAuth(), id, "15", userPrincipal.getLoginName(),
				userPrincipal.getLocale(), userPrincipal.getUserId());
	}

}
