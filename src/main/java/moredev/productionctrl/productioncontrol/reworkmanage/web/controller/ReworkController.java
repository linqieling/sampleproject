package moredev.productionctrl.productioncontrol.reworkmanage.web.controller;

import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.*;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.common.barcode.GetSnService;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.productionctrl.productioncontrol.reworkmanage.dao.BussRework;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkDetail;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkInfo;
import moredev.productionctrl.productioncontrol.reworkmanage.model.form.ReworkDetailForm;
import moredev.productionctrl.productioncontrol.reworkmanage.service.IReworkService;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDetail;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 
 * 
 * @ClassName: ReworkController
 * @Description: 返工管理controller
 * @author wangxiang
 * @date 2023-03-23 14:57:20
 */
@RestController
@RequestMapping("/webmvc/api/reworkmanage/rework")
public class ReworkController {

	/**
	 * 2024年4月10日 lj #38340 将原来创建对象改为对象注入
	 */
	@Autowired
	private IReworkService reworkService; 

	/**
	 * 
	 * @MethodName: nohad
	 * @Description: 查询未选择产品
	 * @author wangxiang
	 * @param paramMap
	 * @return Object
	 * @date 2023-03-24 14:40:46
	 */
	@PostMapping("/nohad")
	@ResponseBody
	public Object nohad(@RequestBody ReworkDetailForm paramMap) {
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String reworkType = paramMap.getReworkType();// 返工类型 1：车间产品 2：库存产品

		List<ReworkDetail> resList = null;
		if ("2".equals(reworkType)) {
			resList = BussRework.searchStockProduct(dataAuth, paramMap);
		} else {
			resList = BussRework.searchTracking(dataAuth, paramMap);
		}
		return Result.success(resList);
	}

	/**
	 * 
	 * @MethodName: had
	 * @Description: 查询返工单已选择产品
	 * @author wangxiang
	 * @param reworkId
	 * @return Object
	 * @date 2023-03-29 14:50:19
	 */
	@PostMapping("/had/{reworkId}")
	@ResponseBody
	public Object had(@PathVariable("reworkId") String reworkId) {
		// 权限
		List<ReworkDetail> resList = BussRework.getReworkDetail(reworkId);
		return Result.success(resList);
	}

	/**
	 * 
	 * @MethodName: close
	 * @Description: 填报关结
	 * @author wangxiang
	 * @param reworkId
	 * @return Object
	 * @date 2023-03-29 14:50:19
	 */
	@PutMapping("/close")
	@ResponseBody
	public Object close(@RequestBody ReworkDetailForm paramMap) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String reworkId = paramMap.getReworkId();
		String memo = paramMap.getMemo();
		String reworkSituation = paramMap.getReworkSituation();
		String reworkTime = paramMap.getReworkTime();
		ReworkInfo reworkInfo = BussRework.getReworkInfo(reworkId);
		try {
			if (!"4".equals(reworkInfo.getStatus())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("注:%s不是投产的返工单","default_module",reworkInfo.getDocNo()));
			}
			reworkInfo.setMemo(memo);
			reworkInfo.setReworkSituation(reworkSituation);
			reworkInfo.setReworkTime(reworkTime);
			// 关结状态
			reworkInfo.setStatus("5");
			reworkInfo.setEditTime(DateKit.currentTime());
			reworkInfo.setEditUser(userPrincipal.getUserId());
			BussRework.CloseRework(reworkInfo);
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("填报成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: complete
	 * @Description: 判定完成
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2023-03-24 14:40:46
	 */
	@PostMapping("/complete/{id}")
	@ResponseBody
	public Object complete(@PathVariable("id") String reworkId) {

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		ReworkInfo reworkInfo = BussRework.getReworkInfo(reworkId);
		if (!"2".equals(reworkInfo.getStatus())) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("注:%s不是判定中的返工单","default_module",reworkInfo.getDocNo()));
		}
		// 返工单号
		String docNo = reworkInfo.getDocNo();
		// 产品id
		String modelCodeId = reworkInfo.getModelCodeId();
		CoBom coBom = ServiceFacade.getDaoSupport().find(modelCodeId, CoBom.class);
		String productId = coBom.getItemCodeId();
		// 返工明细
		List<ReworkDetail> detailList = BussRework.getDetailByReworkId(reworkId);
		if (detailList == null || detailList.size() == 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("注: 返工单未关联产品，不能判定完成", "default_module"));
		}
		// 统计已经返工数量
		int count = BussRework.countReworkQty(reworkId);
		// 计划数量
		BigDecimal reworkProQty = reworkInfo.getPlanQty();

		if (!NumberKit.isLessOrEqual(reworkProQty, new BigDecimal(count))) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("注: 返工单关联产品数量未达到计划判定数，不能判定完成", "default_module"));
		}
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			// 校验是否是库存产品返工，如果是库存产品返工 则开立返工出库单
			if ("2".equals(reworkInfo.getReworkType())) {
				GetSnService getSnService = new GetSnService();
				// 出库单号
				String wodDocNum = getSnService.getSnForDocNum("DJ10", "", userPrincipal.getUserId(),
						userPrincipal.getDataAuth());

				// 生成出库单
				WmsOutstockDoc outStockDoc = new WmsOutstockDoc();
				String docId = IdKit.fastSimpleUUID();
				outStockDoc.setId(docId);
				outStockDoc.setDocType("DJ10");
				outStockDoc.setDocNo(wodDocNum);
				outStockDoc.setDocStatus("2");
				outStockDoc.setOutstockDate(DateKit.currentTime());
				outStockDoc.setPlanOutstockDate(DateKit.currentTime());
				outStockDoc.setIsUrgent("N");
				outStockDoc.setIsUploadErp("N");
				outStockDoc.setIsUploadErp("N");
				outStockDoc.setDataAuth(userPrincipal.getDataAuth());
				outStockDoc.setCreateUser(userPrincipal.getUserId());
				outStockDoc.setCreateTime(DateKit.currentTime());
				outStockDoc.setDeptId(userPrincipal.getDeptId());
				BussOutStock.saveOtherOutStock(outStockDoc);

				String isHandover = "Y";
				List<Map<String, Object>> isHandoverList = BussRework.getIsHandoverInfo(userPrincipal.getDataAuth());
				if (isHandoverList != null && isHandoverList.size() > 0) {
					isHandover = isHandoverList.get(0).get("IS_HANDOVER").toString();
				}
				List<Map<String, Object>> whCodeList = BussRework.getWhCodeAndReworkProQty(reworkId);
				for (int i = 0; i < whCodeList.size(); i++) {// 获取返工单关联
					String itemId = IdKit.fastSimpleUUID();
					WmsOutstockItem outStockItem = new WmsOutstockItem();
					outStockItem.setId(itemId);
					outStockItem.setPlanQty(NumberKit.toBigDecimal(StrKit.toString(whCodeList.get(i).get("PRO_QTY"))));
					outStockItem.setOutQty(NumberKit.toBigDecimal(StrKit.toString(whCodeList.get(i).get("PRO_QTY"))));
					outStockItem.setDataAuth(userPrincipal.getDataAuth());
					outStockItem.setDeptId(userPrincipal.getDeptId());
					outStockItem.setCreateUser(userPrincipal.getUserId());
					outStockItem.setDocNo(wodDocNum);
					outStockItem.setOutstockDocId(docId);
					outStockItem.setStatus("2");
					outStockItem.setItemCodeId(productId);
					outStockItem.setItemSeq(NumberKit.toBigDecimal(i + 1));
					outStockItem.setConnectDoc(docNo);
					outStockItem.setWhId(StrKit.toString(whCodeList.get(i).get("WH_ID")));
					if (isHandover.equals("N")) {
						outStockItem.setHandoverQty(
								NumberKit.toBigDecimal(StrKit.toString(whCodeList.get(i).get("PRO_QTY"))));
					}

					BussOutStock.saveSupplierReturnItem(outStockItem);

					List<WmsStockInfo> reworkSnWh = BussRework.getReworkProSnByWh(reworkId,
							StrKit.toString(whCodeList.get(i).get("WH_ID")));

					for (int j = 0; j < reworkSnWh.size(); j++) {
						WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
						outstockDetail.setId(IdKit.fastSimpleUUID());
						outstockDetail.setDataAuth(userPrincipal.getDataAuth());
						outstockDetail.setDeptId(userPrincipal.getDeptId());
						outstockDetail.setCreateUser(userPrincipal.getUserId());
						outstockDetail.setCreateTime(DateKit.currentTime());
						outstockDetail.setItemId(itemId);
						outstockDetail.setItemSn(reworkSnWh.get(j).getItemSn());
						outstockDetail.setDocNo(wodDocNum);
						outstockDetail.setItemCodeId(productId);
						outstockDetail.setItemQty(reworkSnWh.get(j).getItemQty());
						outstockDetail.setWhId(StrKit.toString(whCodeList.get(i).get("WH_ID")));
						outstockDetail.setPackFirst(StrKit.toString(whCodeList.get(i).get("PACK_FIRST")));
						outstockDetail.setPackSecond(StrKit.toString(whCodeList.get(i).get("PACK_SECOND")));
						outstockDetail.setPackThird(StrKit.toString(whCodeList.get(i).get("PACK_THIRD")));
						outstockDetail.setPackForth(StrKit.toString(whCodeList.get(i).get("PACK_FORTH")));
						if (isHandover.equals("N")) {
							outstockDetail.setHandoverEmp(userPrincipal.getUserId());
							outstockDetail.setHandoverTime(DateKit.currentTime());
							// 不需要交接，删除库存
							BussRework.deleteStockInfo(reworkSnWh.get(j).getItemSn(), userPrincipal.getDataAuth());
						}
						BussOutStock.saveoutstockDetail(outstockDetail);
						BussRework.updateStockStatus(reworkSnWh.get(j).getItemSn(), userPrincipal.getDataAuth(), "3");
					}
				}
			}
			// 返工单状态修改
			BussRework.editReworkStatus("3", reworkId);
			// 如果已经插入下线表中，则删除数据
			BussRework.deleteOffLineInfo(reworkId);
			// 获取返工的回流工序
			List<Map<String, Object>> reworkDetailList = BussRework.getReworkInfoDetail(reworkId);
			if (reworkDetailList != null && reworkDetailList.size() > 0) {
				String nextGroupCode = StrKit.toString(reworkDetailList.get(0).get("GROUP_CODE"));
//				String nextGroupSeq=StrKit.toString(reworkDetailList.get(0).get("GROUP_REAL_SEQ"));
				String nextGroupSeq = StrKit.toString(reworkDetailList.get(0).get("GROUP_SEQ"));
				String techId = StrKit.toString(reworkDetailList.get(0).get("REWORK_PROCESS"));
				String moNumber = StrKit.toString(reworkDetailList.get(0).get("MO_NUMBER"));
				// 修改tracking表的回流工序
				BussRework.editTrackingNextGroup(nextGroupCode, nextGroupSeq, reworkId, techId, moNumber,
						userPrincipal.getUserId());
				// 暂定 ，若制令单为SMT阶别，如果该产品SN有关联物料，则在物料SN前加个R-
				BussRework.editTraceInfo(reworkId, userPrincipal.getUserId());
			}
			transactionManager.commit(transactionStatus);
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("判定完成失败" , "default_module")+e.getMessage());
		}

		return Result.success(ServiceFacade.getMessageSource().getProText("判定完成", "default_module"));
	}

	@PostMapping("/save")
	@ResponseBody
	public Object save() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		AppToolService appToolService = ServiceFacade.getAppToolService();
		String reqJo = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jo = new JSONObject(reqJo);
		// 单据主体信息
		JSONObject docInfo = jo.getJSONObject("docInfo");
		// 明细信息
		JSONArray detailInfo = jo.getJSONArray("detailInfo");
		JSONArray relevantFileJa = docInfo.optJSONArray("relevantFileArr");
		JSONArray relevantPhotoJa = docInfo.optJSONArray("relevantPhotoArr");
		String reworkId = docInfo.optString("id");
		ReworkInfo reworkInfo = BussRework.getReworkInfo(reworkId);
		String relevantFileGroupId = reworkService.getUpLoadFileListGroupId(relevantFileJa);
		String relevantPhotoGroupId = reworkService.getUpLoadFileListGroupId(relevantPhotoJa);
		List<String> relevantFileIdList = reworkService.getUpLoadFileIdList(relevantFileJa);
		List<String> relevantPhotoIdList = reworkService.getUpLoadFileIdList(relevantPhotoJa);
		// 将前端允许修改的字段重新赋值
		reworkService.initReworkInfo(reworkInfo, docInfo);
		// 为空则生成UUID 后续使用
		if (StrKit.isBlank(relevantFileGroupId)) {
			relevantFileGroupId = IdKit.fastSimpleUUID();
		}
		if (StrKit.isBlank(relevantPhotoGroupId)) {
			relevantPhotoGroupId = IdKit.fastSimpleUUID();
		}
		reworkInfo.setRelevantFile(relevantFileGroupId);
		reworkInfo.setRelevantPhoto(relevantPhotoGroupId);
		String moNumber = reworkInfo.getMoNumber();
		String dataAuth = reworkInfo.getDataAuth();
		// 返工计划数
		BigDecimal planQty = reworkInfo.getPlanQty();
		// 校验是否判定完成，判定完成不允许再保存
		if (!"2".equals(reworkInfo.getStatus()) && !"1".equals(reworkInfo.getStatus())) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("注:%s不是判定中的返工单" , "default_module",reworkInfo.getDocNo()));
		}
		PmMoBase moBase = BussRework.getMoNumberInfo(moNumber, dataAuth);
		// 如果为原单返工禁止修改工艺
		if ("Y".equals(reworkInfo.getIsNoRework())) {
			if (!reworkInfo.getReworkProcess().equals(moBase.getTechId())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("原单返工禁止修改工艺", "default_module"));
			} 
		} else {
			// 非原单返工判断剩余投入量是否满足
			if (NumberKit.isGreater(planQty, NumberKit.sub(moBase.getPlanQty(), moBase.getInputQty()))) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("该返工制令单的剩余投入量不满足需要返工的产品数量", "default_module"));
			}
		}
		// 判断该返工制令单是否已经存在状态为开立的返工单，若存在，不允许重复建立
		int count = BussRework.checkIsExists(moNumber, reworkInfo.getId(), dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("该返工制令单已存在状态为开立/判定中的返工单,不允许重复建立", "default_module"));
		}
		List<ReworkDetail> reworkDetailAdd = new ArrayList<ReworkDetail>();
		List<ReworkDetail> reworkDetailUpdate = new ArrayList<ReworkDetail>();
		// 已存在于数据库中的id数组 校验通过后 需将存在于数据库中，同单的其余数据去除;
		List<String> reworkDetailListStr = new ArrayList<String>();
		// 将明细信息分组（存在id：存在于数据库-更新 不存在id：不存在于数据库-新增）
		List<ReworkDetail> reworkDetails = JsonKit.parseJson(detailInfo.toString(), ReworkDetail.class);
		BigDecimal total = BigDecimal.ZERO;
		for (int i = 0; i < reworkDetails.size(); i++) {
			ReworkDetail reworkDetail = reworkDetails.get(i);
			reworkDetail.setReworkId(reworkId);
			String id = reworkDetail.getId();
			if(reworkDetail.getProQty()!=null) {
				total = total.add(reworkDetail.getProQty());
			}
			if (StrKit.isNotBlank(id)) {
				reworkDetailListStr.add(id);
				reworkDetailUpdate.add(reworkDetail);
			} else {
				reworkDetailAdd.add(reworkDetail);
			}
		}
		// 根据更新组的明细信息获取被删除的明细数据(NOT IN)
		List<ReworkDetail> delReworkDetails = reworkService.getDetailNotIn(reworkDetailUpdate, reworkInfo.getId());
		List<String> snRelidList = new ArrayList<String>();
		total = reworkService.updateDetailCheck(reworkDetailUpdate, total, delReworkDetails, snRelidList);
		// 根据新增的SnRelId添加新增的Sn
		List<String> addSnRelIdList = new ArrayList<String>();
		total = reworkService.addDetailCheck(dataAuth, reworkDetailAdd, total, delReworkDetails, snRelidList,
				addSnRelIdList, reworkInfo);

		if (planQty.compareTo(total) < 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("注:判定的SN数量超出计划数量", "default_module"));
		}
		// 校验被删除的明细数据是否允许删除
//		reworkService.checkDetailCanDel(delReworkDetails);
		// 校验当前所有新增的明细是否允许新增
		reworkService.checkDetailCanAdd(reworkInfo, reworkDetailAdd);
		// 批量处理上传的文件数据 --- 将多余的文件数据删除，并将缺少的文件数据更新到groupId中
		reworkService.dealUploadFileDataBatch(relevantFileGroupId, relevantFileIdList);
		reworkService.dealUploadFileDataBatch(relevantPhotoGroupId, relevantPhotoIdList);
		// 完成保存(完成删除、新增等操作) 
		// 2024年4月10日 lj #38340 原调用save方法，修改时会报主键冲突，故改成保存或修改
		reworkService.insertOrUpdate(reworkInfo);
		if (null != delReworkDetails && delReworkDetails.size() > 0) {
			delDetail(dataAuth, delReworkDetails, reworkId);
		}
//		reworkService.updateDetail(reworkDetailUpdate);
		if (null != reworkDetailAdd && reworkDetailAdd.size() > 0) {
			// 为明细添加默认字段
			for (ReworkDetail reworkDetail : reworkDetailAdd) {
				appToolService.addSysDefCol(reworkDetail, userPrincipal);
				// 2024年4月17日 lj #38538 设置返工状态为已判定 
				reworkDetail.setStatus("1");
			}
			reworkService.insertDetail(reworkDetailAdd);
		}
//		if (total.compareTo(BigDecimal.ZERO) == 0) {
//			reworkInfo.setStatus("1");
//		} else {
//			reworkInfo.setStatus("2");
//		}
		// 2024/7/16 lj #38575 判断返工单状态是否为开立且是否选择产品
		Boolean isOpen = Boolean.FALSE;
		// 判定完成的校验
		if (planQty.compareTo(total) == 0) {
			// 校验通过将单据改为判定完成状态
			reworkInfo.setStatus("3");
			isOpen = Boolean.TRUE;
			// 2024/4/19 lj #38575 判断返工单状态是否为开立且是否选择产品，满足将返工单状态改为判定中
		} else if ("1".equals(reworkInfo.getStatus()) && total.compareTo(BigDecimal.ZERO) != 0) {
			// 查询信息获取最新版本号
 			ReworkInfo info = BussRework.getReworkInfo(reworkId);
			// 校验通过将单据改为判定中
			info.setStatus("2");
			reworkService.update(info);
		}
		// 2024/7/16 lj  原处理方式为判断完成校验完成后才执行，先更改执行逻辑，增加条件isOpen选择执行determineReworkInfo中的逻辑
		reworkService.determineReworkInfo(reworkInfo, userPrincipal, isOpen);
		return Result.success(ServiceFacade.getMessageSource().getProText("判定完成", "default_module"));
	}



	/**
	 * 
	 * @MethodName: fromNoToYes
	 * @Description: 未选择移动到已选择
	 * @author wangxiang
	 * @param paramMap
	 * @return Object
	 * @date 2023-03-27 10:45:16
	 */
	@PostMapping("/fromNoToYes")
	@ResponseBody
	public Object fromNoToYes(@RequestBody ReworkDetailForm paramMap) {
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		// 工单id
		String reworkId = paramMap.getReworkId();
		// 制令单号
		String moNumber = paramMap.getMoNumber();
		// 返工计划数
		BigDecimal reworkQty = paramMap.getReworkQty();
		// 选中的SN明细列表
		List<ReworkDetail> detailList = paramMap.getDetailList();
		// 状态 2-- 判定中， 3 ---判定完成
		String reworkStatus = "2";

		if (StrKit.isBlank(reworkId)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("请生成返工单", "default_module"));
		}
		ReworkInfo reworkInfo = BussRework.getReworkInfo(dataAuth, reworkId);
		// 组别集合
		List<String> relidList = new ArrayList<String>();
		for (int i = 0; i < detailList.size(); i++) {
			if (!relidList.contains(StrKit.toString(detailList.get(i).getSnRelid()))) {
				relidList.add(StrKit.toString(detailList.get(i).getSnRelid()));
			}
		}
		// 将组别集合转化为数组
		String[] snRelid = relidList.stream().toArray(String[]::new);
		// ---根据组别获取勾选的数据
		List<ReworkDetail> trackList = BussRework.searchTracking(dataAuth, null, null, null, null, null, null, snRelid);
		BigDecimal hadNumDecimal = new BigDecimal("0");
		BigDecimal errNumDecimal = new BigDecimal("0");
		if (StrKit.isNotBlank(reworkQty)) {
			errNumDecimal = reworkQty;
		}
		if (StrKit.isNotBlank(reworkInfo.getReworkQty())) {
			hadNumDecimal = reworkInfo.getReworkQty();
		}
		BigDecimal num = errNumDecimal.subtract(hadNumDecimal);
		// 产品数量
		BigDecimal wtNumDecimal = new BigDecimal("0");
		for (int i = 0; i < trackList.size(); i++) {
			String proQty = StrKit.toString(trackList.get(i).getProQty());
			if (StrKit.isNotBlank(proQty)) {
				wtNumDecimal = wtNumDecimal.add(new BigDecimal(proQty));
			}
		}
		// 获取该返工单已经返工的数量
		int reworkedQty = BussRework.getReworkDetailQty(dataAuth, reworkId);
		// 已返工数量+准备返工的产品SN数量
		wtNumDecimal = wtNumDecimal.add(new BigDecimal(reworkedQty));
		// 与返工计划数量进行比较
		if (wtNumDecimal.compareTo(num) > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("超出返工数量", "default_module"));
		}

		if (wtNumDecimal.compareTo(num) == 0) {
			reworkStatus = "3";
		}
		String isNoRework = reworkInfo.getIsNoRework();
		String okReworkGroup = reworkInfo.getReworkGroup();

		if (isNoRework.equals("Y")) {
			// 原单返工，判断产品SN是否已经经过该工序
			List<Map<String, Object>> proGroupList = new ArrayList<Map<String, Object>>();
			for (int i = 0; i < trackList.size(); i++) {
				String reworkProSn = trackList.get(i).getProSn();
				proGroupList = BussRework.getWipTrackingGroup(moNumber, dataAuth, reworkProSn, okReworkGroup);
				if (!(proGroupList != null && proGroupList.size() > 0)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("产品SN%s未经过该返工工序，不允许进行返工", "default_module",reworkProSn));
				}
			}
		}
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			saveDetail(dataAuth, trackList, reworkId, moNumber);
			BussRework.editReworkStatus(reworkStatus, reworkId);
			transactionManager.commit(transactionStatus);
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("判定成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: fromNoToNo
	 * @Description: 选择产品移动到未选择
	 * @author wangxiang
	 * @param paramMap
	 * @return Object
	 * @date 2023-03-28 10:12:44
	 */
	@PostMapping("/fromYesToNo")
	@ResponseBody
	public Object fromYesToNo(@RequestBody ReworkDetailForm paramMap) {
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		// 工单id
		String reworkId = paramMap.getReworkId();
		// 制令单号
		String moNumber = paramMap.getMoNumber();
		// 返工计划数
		BigDecimal reworkQty = paramMap.getReworkQty();
		// 选中的SN明细列表
		List<ReworkDetail> detailList = paramMap.getDetailList();

		if (StrKit.isBlank(reworkId)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("请生成返工单", "default_module"));
		}
		// 组别集合
		List<String> relidList = new ArrayList<String>();
		for (int i = 0; i < detailList.size(); i++) {
			if (!relidList.contains(StrKit.toString(detailList.get(i).getSnRelid()))) {
				relidList.add(StrKit.toString(detailList.get(i).getSnRelid()));
			}
		}
		// 将组别集合转化为数组
		String[] snRelid = relidList.stream().toArray(String[]::new);
		// ---根据组别获取勾选的数据
		List<ReworkDetail> trackList = BussRework.getDetailBySnRelid(reworkId, snRelid, dataAuth);

		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			delDetail(dataAuth, trackList, reworkId);
			transactionManager.commit(transactionStatus);
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: delDetail
	 * @Description: 删除返工明细
	 * @author wangxiang
	 * @param dataAuth
	 * @param trackList
	 * @param reworkId
	 * @return String
	 * @date 2023-03-28 11:11:18
	 */
	private String delDetail(String dataAuth, List<ReworkDetail> trackList, String reworkId) {
		int size = trackList.size();
		String msg = "OK";
		ReworkDetail reworkDetail = new ReworkDetail();
		reworkDetail.setReworkId(reworkId);
		int count = 0;
		for (int i = 0; i < size; i++) {
			count = BussRework.checkIsRework(trackList.get(i).getProSn(), dataAuth);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("该产品已投入返工工序", "default_module"));
			}
			BussRework.updateTracking(trackList.get(i).getMoNumber(), trackList.get(i).getProSn(), dataAuth);
			reworkDetail.setId(trackList.get(i).getId());
			reworkDetail.setProSn(trackList.get(i).getProSn());
			reworkDetail.setDataAuth(dataAuth);
			BussRework.delDetail(reworkDetail);
		}
		count = BussRework.checkDetailByReworkId(reworkId);
		if (count == 0) {
			BussRework.editReworkStatus("1", reworkId);
		}
		return msg;
	}

	/**
	 * 
	 * @MethodName: saveDetail
	 * @Description: 保存返工明细
	 * @author wangxiang
	 * @param dataAuth
	 * @param trackList
	 * @param reworkId
	 * @param moNumber  void
	 * @date 2023-03-27 17:48:57
	 */
	private void saveDetail(String dataAuth, List<ReworkDetail> trackList, String reworkId, String moNumber) {
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		ReworkDetail reworkDetail = new ReworkDetail();
		reworkDetail.setDataAuth(dataAuth);
		reworkDetail.setCreateTime(DateKit.currentTime());
		reworkDetail.setCreateUser(userPrincipal.getUserId());
		for (int i = 0; i < trackList.size(); i++) {
			reworkDetail.setId(IdKit.fastSimpleUUID());
			reworkDetail.setMoNumber(trackList.get(i).getMoNumber());
			reworkDetail.setLotNo(trackList.get(i).getLotNo());
			reworkDetail.setErrorFlag(trackList.get(i).getErrorFlag());
			reworkDetail.setGroupName(trackList.get(i).getGroupName());
			reworkDetail.setProSn((trackList.get(i).getProSn()));
			reworkDetail.setProQty(trackList.get(i).getProQty());
			reworkDetail.setReworkId(reworkId);
			reworkDetail.setStatus("1");
			reworkDetail.setSnRelid(trackList.get(i).getSnRelid());
			BussRework.saveReworkDetail(reworkDetail);
			BussRework.editTracking(reworkId, "1", trackList.get(i).getProSn(), dataAuth);
			BussRework.saveWipDetail(moNumber, trackList.get(i).getProSn(), dataAuth);
		}
	}
}
