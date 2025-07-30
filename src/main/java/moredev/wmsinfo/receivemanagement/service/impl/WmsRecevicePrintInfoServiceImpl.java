package moredev.wmsinfo.receivemanagement.service.impl;

import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.wms.materiaexcessreceivepic.WmsMateriaexcessreceivepic;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.common.cls.command.MultilingualUtil;
import moredev.productionctrl.accefixture.acceitemrecord.service.BarcodeGenerator;
import moredev.wmsinfo.receivemanagement.dao.WmsRecevicePrintInfoDao;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintInfo;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintLog;
import moredev.wmsinfo.receivemanagement.service.WmsRecevicePrintInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 描述：打印SN信息表接口服务实现类
 *
 * @author yjh 2023-11-23
 */
@Service
public class WmsRecevicePrintInfoServiceImpl extends BaseServiceImpl<WmsReceivePrintInfo>
		implements WmsRecevicePrintInfoService {
	private static final Logger LOGGER = LoggerFactory.getLogger(WmsRecevicePrintInfoServiceImpl.class);

	@Autowired
	WmsRecevicePrintInfoDao recevicePrintInfoDao;

	/**
	 * 获取物料拓展表的信息以及最小包装数
	 *
	 * @author yjh 
	 * @param resMap
	 * @return
	 */
	@Override
	public Object getMinPackQty(Map<String, Object> resMap) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();// 获取组织机构
		String itemCodeId = StrKit.toString(resMap.get("itemCodeId"));// 获取itemCodeId
		CoItemExtend itemExtend = null;

		if (!"".equals(itemCodeId)) {
			itemExtend = recevicePrintInfoDao.getItemExtendInfoByItemCodeId(itemCodeId, dataAuth);
		} else {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module"));
		}

		if (!"".equals(itemExtend)) {
			return Result.success(itemExtend);
		}
		return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
				ServiceFacade.getMessageSource().getProText("获取物料信息失败", "default_module"));
	}

	/**
	 * 获取超收发信息
	 *
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@Override
	public Object getExcessInfo(Map<String, Object> resMap) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();// 获取组织机构
		String itemCodeId = StrKit.toString(resMap.get("itemCodeId"));// 获取itemCodeId
		CoItemExtend itemExtend = null;
		String abcType = null;
		WmsMateriaexcessreceivepic materiaexcessreceivepic = null;

		if (!"".equals(itemCodeId)) {
			itemExtend = recevicePrintInfoDao.getItemExtendInfoByItemCodeId(itemCodeId, dataAuth);
		} else {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module"));
		}

		if (!"".equals(itemExtend)) {
			abcType = itemExtend.getAbcType();
			materiaexcessreceivepic = recevicePrintInfoDao.getExcessInfo(abcType, dataAuth);
			if (!"".equals(materiaexcessreceivepic)) {
				return Result.success(materiaexcessreceivepic);
			}
		}
		return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
				ServiceFacade.getMessageSource().getProText("获取超收发信息失败", "default_module"));
	}

	/**
	 * 添加打印信息
	 *
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@Override
	public Object addWmsRecevicePrintInfo(Map<String, Object> resMap) {
		// 获取用户信息
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();// 获取组织机构
		String userId = userPrincipal.getUserId();// 用户ID
		// 获取“来料条码打印”默认的条码规则
		String snGenRuleId = "";// 条码打印规则Id
		snGenRuleId = recevicePrintInfoDao.getSnGenRuleIdByType("7", dataAuth);//7为来料条码打印
		if ("".equals(snGenRuleId)) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取来料条码打印规则失败", "default_module"));
		}

		// 获得列表
		List addPrintItemArrList = (List) resMap.get("addPrintItemList");
		String docNo = null;// 入库单号
		String docType = null;// 单据类型
//		String itemId = null;// 物料列表ID（已经弃用了）
		String itemCodeId = null;// 物料ID
		String itemCode = null;// 物料号
		String itemLot = null;// 物料批次
		String supplierCode = null;// 供应商代码
		String supplierId = null;// 供应商ID
		String templateId = null;// 模板ID
		String logId = null;// 打印日志ID
		String connectDoc = null;//关联单号
//		String batchPrintId = null;//打印批次ID（已经弃用了）
		BigDecimal packQty = new BigDecimal(0);// 最小包装数
		BigDecimal printQty = new BigDecimal(0);// 打印数
		BigDecimal printedQty = new BigDecimal(0);// 已打印的数量
		BigDecimal planQty = new BigDecimal(0);// 计划数量

		String[] itemSns = null;//
		String params = null;// 参数
		int codeNum = 0;// 物料生成的条码数量
		BigDecimal remainder = new BigDecimal(0);// 余数
		BigDecimal itemSeqNum = null;//物料项次数量

		Map<String, Object> ruleMap = null;
		Map<String, Object> map = null;
		String itemSn = "";
		List<String> itemSnList = new ArrayList<String>();// 需要返回给前端的Sn总列表

		// 批量保存用集合
		List<WmsReceivePrintInfo> reveivePrintInfoList = new ArrayList<WmsReceivePrintInfo>();
		List<WmsReceivePrintLog> reveivePrintLogList = new ArrayList<WmsReceivePrintLog>();
		List<WmsMidItem> midItemList = new ArrayList<WmsMidItem>();
		WmsReceivePrintInfo reveivePrintInfo = null;
		WmsReceivePrintLog reveivePrintLog = null;
		WmsReceiveItem receiveItem = null;
		WmsMidItem midItem = null;
//		batchPrintId = IdKit.getSortedID();//这次打印批次的ID

		WmsMateriaexcessreceivepic materiaexcessreceivepic = null;// 物料超收发表
		WmsDocType wmsDocType = null;// 单据类型
		CoItemExtend itemExtend = null;// 物料拓展表

		// 遍历获取
		// 遍历每一行，按照每行的 物料数量 和 打印数量 调用生成条码方法，
		// 每行物料生成的条码数量为（向上取整（打印数量/最小包装数）），
		// 默认每个物料SN的数量为最小包装数，最后一个料以实际剩余数量为准
		for (Object obj : addPrintItemArrList) {
			// 获取打印数量，最小包装数，批次号，param:料号-供应商代码-批次号-
			map = (Map<String, Object>) obj;

			if (!StrKit.isAllNotEmpty(StrKit.toString(map.get("docNo")),
//					StrKit.toString(map.get("id")),
					StrKit.toString(map.get("itemCodeId")), StrKit.toString(map.get("itemCode")),
					StrKit.toString(map.get("itemLot")), StrKit.toString(map.get("packQty")),
					StrKit.toString(map.get("printQty")), StrKit.toString(map.get("supplierCode")),
					StrKit.toString(map.get("supplierId")), StrKit.toString(map.get("templateId")))) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module"));
			}

			docNo = StrKit.toString(map.get("docNo"));
			docType = StrKit.toString(map.get("docType"));
//			itemId = StrKit.toString(map.get("id"));
			itemCodeId = StrKit.toString(map.get("itemCodeId"));
			itemCode = StrKit.toString(map.get("itemCode"));
			itemLot = StrKit.toString(map.get("itemLot"));
			packQty = new BigDecimal(StrKit.toString(map.get("packQty")));
			printQty = new BigDecimal(StrKit.toString(map.get("printQty")));
			supplierCode = StrKit.toString(map.get("supplierCode"));
			supplierId = StrKit.toString(map.get("supplierId"));
			templateId = StrKit.toString(map.get("templateId"));
			connectDoc = StrKit.toString(map.get("connectDoc"));

			//20241126 suhl
			//params = "M_PARAM:" + itemCode + "-" + supplierCode + "-" + itemLot + "-";
			params = "M_PARAM:" + itemCode + "#" + packQty + "#" + supplierCode + "#";
			params += ";M_ITEM_CODE:'" + itemCode + "';M_SUPPLIER_CODE:'" + supplierCode + "';M_ITEM_LOT:'" + itemLot
					+ "';M_DATA_AUTH:'" + dataAuth + "'";
			// 每行物料生成的条码数量为（向上取整（打印数量/最小包装数）
			// 比如1000张纸，300为1包，就是一条SN，打印数量
//			codeNum = (int) Math.ceil((double) printQty / packQty);
			codeNum = printQty.divide(packQty,BigDecimal.ROUND_CEILING).setScale(0,BigDecimal.ROUND_UP).intValue();
			// 首先对打印的数量进行校验，判断打印数量/最小包装数是否有余数
			remainder = printQty.divideAndRemainder(packQty)[1];// 获取其余数

			// 生成SN，
			// 默认每个物料SN的数量为最小包装数，最后一个料以实际剩余数量为准
			ruleMap = new BarcodeGenerator(snGenRuleId, dataAuth, userPrincipal.getUserId()).genrateSn(params, codeNum);
			if (!StrKit.toBoolean(StrKit.toString(ruleMap.get("res")))) {// 生成SN失败
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						MultilingualUtil.handleLanguage(StrKit.toString("生成SN失败：" + ruleMap.get("errmsg"))));
			}
			List<String> rulelist = new ArrayList<String>();
			rulelist = (List) ruleMap.get("list");
			itemSns = rulelist.toArray(new String[] {});

			// 获取以打印的数量和计划数量
//			receiveItem = ServiceFacade.getDaoSupport().find(itemId, WmsReceiveItem.class);
			// 根据物料ID和入库单号，获取该物料在入库单中的已打印总数量和计划总数量
			receiveItem = recevicePrintInfoDao.getReceiveItemGroupByDocNoAndItemCodeID(docNo, itemCodeId, dataAuth);

			try {
				if (!"".equals(receiveItem.getPrintQty()) && receiveItem.getPrintQty() != null) {// 如果为非空，则默认值，为空是0
					printedQty = receiveItem.getPrintQty();
				}
			} catch (Exception e) {
				printedQty = new BigDecimal(0);
			}
			planQty = receiveItem.getPlanQty();// 获取计划数量

			// 接下来要根据单据判断类型
			// 有以下3种情况
			wmsDocType = recevicePrintInfoDao.getExcessInfoByDocType(docType, dataAuth);
			if ("".equals(wmsDocType)) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("获取超收发信息失败", "default_module"));
			}
			if ("N".equals(wmsDocType.getIsExcessReceive())) {
				// 1.关闭设置允许超收，则打印数量 <= 计划数量-已打印的数量
				// 如果打印数量大于计划数量-已打印的数量，就超了
				if (printQty.compareTo(planQty.subtract(printedQty)) == 1) {
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("打印数量超出计划数量", "default_module"));
				}
			} else {
				// 2.打开设置允许超收，判断超收类型
				// 获取收发数据
				if (!"".equals(itemCodeId)) {
					itemExtend = recevicePrintInfoDao.getItemExtendInfoByItemCodeId(itemCodeId, dataAuth);
				} else {
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module"));
				}
				if (!"".equals(itemExtend)) {
					materiaexcessreceivepic = recevicePrintInfoDao.getExcessInfo(itemExtend.getAbcType(), dataAuth);
//					if ("".equals(materiaexcessreceivepic)) {
//						return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
//								ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module"));
//					}
				}
				//3.打开设置允许超收，且有配置维护超首发信息
				if (!"".equals(materiaexcessreceivepic) && materiaexcessreceivepic != null) {
					if ("1".equals(materiaexcessreceivepic.getExcessReceivePicType())) {
						// 2.1:按最小包装量超收，则 打印数量 <= 计划数量-已打印的数量+最小包装数
						if (printQty.compareTo(planQty.subtract(printedQty).add(packQty)) == 1) {
							return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getProText("打印数量超出计划数量", "default_module"));
						}
					} else if ("2".equals(materiaexcessreceivepic.getExcessReceivePicType()) && StrKit.isNotEmpty(materiaexcessreceivepic.getExcessReceiveRate()+"")) {
						// 2.2:按量超收，则 打印数量 <= 计划数量-已打印的数量 + 计划数量*超收百分比
						if (printQty.compareTo(
								planQty.subtract(printedQty)
											.add((planQty
													.multiply(materiaexcessreceivepic.getExcessReceiveRate())
													.multiply(BigDecimal.valueOf(0.01)))
													.setScale(2,BigDecimal.ROUND_UP))) == 1) {
							return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getProText("打印数量超出计划数量","default_module"));
						}
					}
					//如果都没有设置，那就是无上限超收发就不做校验了
				}
			}

//			// 没有超出就把原本打印数量+打印数量，并对其进行更新
//			 receiveItem.setPrintQty(BigDecimal.valueOf(printedQty + printQty));
			// T_WMS_RECEIVE_ITEM的打印数量进行更新
			// ServiceFacade.getDaoSupport().update(receiveItem);
			// 传入打印数量
			receiveItem.setPrintQty(printQty);
			recevicePrintInfoDao.updateBatchReceiveItemPrintQty(receiveItem);

			//确定物料项次的数量，有多个项次的显示为空，否则为1
			itemSeqNum = BigDecimal.valueOf(recevicePrintInfoDao.getItemSeqNumByDocNo(docNo, itemCodeId, dataAuth));

			// 日志表
			logId = IdKit.getSortedID();
			reveivePrintLog = new WmsReceivePrintLog();
			reveivePrintLog.setId(logId);
			reveivePrintLog.setDocNo(docNo);// 入库单号
//			reveivePrintLog.setItemId(itemId);// 物料列表ID
			reveivePrintLog.setItemLot(itemLot);// 物料批次
			reveivePrintLog.setItemCode(itemCode);// 物料料号
			reveivePrintLog.setPrintQty(printQty);// 打印数量
			reveivePrintLog.setPackQty(packQty);// 最小包装数
			reveivePrintLog.setSupplierId(supplierId);// 供应商ID
			reveivePrintLog.setItemCodeId(itemCodeId);// 物料ID
			reveivePrintLog.setPrintTime(DateKit.currentTime());// 打印时间
			reveivePrintLog.setPrintUser(userId);// 打印人
			reveivePrintLog.setTemplateId(templateId);// 打印模板id
			reveivePrintLog.setConnectDoc(connectDoc);// 关联单号
//			reveivePrintLog.setBatchPrintId(batchPrintId);//打印批次id
			reveivePrintLogList.add(reveivePrintLog);

			// 根据创建的SN插入详情表
			for (int i = 0; i < itemSns.length; i++) {
				itemSn = itemSns[i];
				itemSnList.add(itemSn);
//				logId = IdKit.getSortedID();

				// 详情表
				reveivePrintInfo = new WmsReceivePrintInfo();
				reveivePrintInfo.setDocNo(docNo);// 入库单号
//				reveivePrintInfo.setItemId(itemId);// 物料列表ID
				reveivePrintInfo.setItemSn(itemSn);// 物料SN
				reveivePrintInfo.setItemLot(itemLot);// 物料批次
				reveivePrintInfo.setItemCode(itemCode);// 物料料号
				if (remainder.compareTo(BigDecimal.ZERO) != 0 && i == (itemSns.length - 1)) {// 如果有余数,且是最后一个
					reveivePrintInfo.setItemQty(remainder);// 最小包装量
				} else {
					reveivePrintInfo.setItemQty(packQty);// 物料数量
				}
				reveivePrintInfo.setSupplierId(supplierId);// 供应商ID
				reveivePrintInfo.setItemCodeId(itemCodeId);// 物料ID
				reveivePrintInfo.setPrintTime(DateKit.currentTime());// 打印时间
				reveivePrintInfo.setPrintUser(userId);// 打印人
				reveivePrintInfo.setLogId(logId);// 打印日志ID
				reveivePrintInfo.setTemplateId(templateId);// 打印模板id
				reveivePrintInfo.setConnectDoc(connectDoc);// 关联单号
				// 物料中间表
				midItem = new WmsMidItem();
				// 2024-04-24，林逸轩，#38657，保存关联单号数据
				midItem.setDocNo(docNo);
				midItem.setReceiveDoc(docNo);
				midItem.setItemLot(itemLot);
				midItem.setItemQty(reveivePrintInfo.getItemQty());
				midItem.setItemSn(itemSn);
				midItem.setItemCodeId(itemCodeId);
				midItem.setSupplierId(supplierId);
				midItem.setStatus("0");// 0是未收料状态
				//根据入库单进行项次判断,如果项次数量为1，则直接存入即可，不为1就是有多个项次不存为空
				if(itemSeqNum.compareTo(BigDecimal.ONE) == 0) {
					midItem.setItemSeq(itemSeqNum);//物料项次;
				}

				reveivePrintInfoList.add(reveivePrintInfo);
				midItemList.add(midItem);
			}

		}
		// 批量保存
		recevicePrintInfoDao.saveBatchPrintInfo(reveivePrintInfoList, reveivePrintLogList, midItemList);
		// 保存之后将本次打印的ID返回出去
		return Result.success(itemSnList);
	}

	/**
	 * 根据打印单据的单据类型获取是否超收发信息
	 *
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@Override
	public Object getExcessInfoByDocType(Map<String, Object> resMap) {
		// 根据用户传入的信息进行获取
		// 获取单据类型:docType
		// 根据单据类型获取超收发信息
		// 获取用户信息
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();// 获取组织机构

		String docType = null;// 单据类型
		WmsDocType wmsDocType = null;

		if (!StrKit.isAllNotEmpty(StrKit.toString(resMap.get("docType")))) {// 判断单据类型是否为空
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module"));
		}
		docType = StrKit.toString(resMap.get("docType"));
		// 根据单据类型SN获取超收发信息
		wmsDocType = recevicePrintInfoDao.getExcessInfoByDocType(docType, dataAuth);
		if (!"".equals(wmsDocType)) {
			return Result.success(wmsDocType);
		}

		return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
				ServiceFacade.getMessageSource().getProText("获取超收发信息失败", "default_module"));
	}

	/**
	 *  根据传入的物料SN集合更新打印时间
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@Override
	public Object updatePrintTimeBySnList(Map<String, Object> resMap) {
		// 获取用户信息
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();// 获取组织机构

		if (!StrKit.isAllNotEmpty(StrKit.toString(resMap.get("snList")))) {// 判断snList是否为空
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module"));
		}

		List snList = (List) resMap.get("snList");//获取SN集合
		recevicePrintInfoDao.updatePrintTimeBySnList(snList, dataAuth);//更新打印时间
		return Result.success(ServiceFacade.getMessageSource().getProText("更新成功", "default_module"));
	}
}
