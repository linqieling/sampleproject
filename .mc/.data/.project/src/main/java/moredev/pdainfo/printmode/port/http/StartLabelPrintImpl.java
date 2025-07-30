
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.BeanKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.print.PrintHelper;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.common.cls.JcpHelper;
import moredev.common.cls.ScmTempPrint;
import moredev.common.cls.command.MultilingualUtil;
import moredev.common.cls.commonmode.CommonMethod;
import moredev.datacenter.logistics.model.entity.DocPrintLog;
import moredev.productionctrl.accefixture.acceitemrecord.service.BarcodeGenerator;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintInfo;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintLog;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.wms.materiaexcessreceivepic.WmsMateriaexcessreceivepic;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 原材料标签打印-开始打印
 * @author 李长斌
 * 2025-03-17
 */
public class StartLabelPrintImpl implements IHttpService<Object> {

private static final Logger logger = LoggerFactory.getLogger(StartLabelPrintImpl.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		MessageSource source=ServiceFacade.getMessageSource();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		
		
		String params = context.parseRequestBodyAsJson();
		logger.error(" 原材料标签打印进来参数:"+params);
		HashMap<String, Object> paramsMap = new Gson().fromJson(params, new TypeToken<HashMap<String, Object>>() {
		}.getType());
		// 模板ID
		String labelId = paramsMap.get("templateId").toString();
		// 组织机构
		String dataAuth = paramsMap.get("dataAuth").toString();
		//部门ID
		String deptId = paramsMap.get("deptId").toString();
		//用户ID
		String userId = paramsMap.get("userId").toString();
		// 物料料号
		String itemCode = paramsMap.get("itemCode").toString();
		// 打印数量
		String printQtyString = paramsMap.get("printQty").toString();
		// 最小包装数量
		String packQtyString = paramsMap.get("packQty").toString();
		// 批次号
		String itemLot = paramsMap.get("itemLot").toString();
		// 计划数量
		String planQtyString = paramsMap.get("planQty").toString();
//		int planQty = (Integer)(paramsMap.get("planQty"));
		//像素?
		String pixelmm = paramsMap.get("pixel").toString();
//		// 已打印数量(物料列表中的已打印数量)
//		String hasPrintQtyString = context.getRequest().getParameter("hasPrintQty");
		
//		System.out.println("进来参数:"+params);
		
		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "default_module"));
		}
		
		if (StrKit.isEmpty(itemCode)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("物料料号不能为空", "default_module"));
		}
		
		if (StrKit.isEmpty(printQtyString)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("打印数量不能为空", "default_module"));
		}
//		
		if (StrKit.isEmpty(packQtyString)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("最小包装数量不能为空", "default_module"));
		}
//		
		if (StrKit.isEmpty(itemLot)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("批次号不能为空", "default_module"));
		}
		
	    if (!isNotZeroPositiveInteger(printQtyString) || !isNotZeroPositiveInteger(packQtyString)) {
	        return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("打印数量和最小包装量请输入正整数", "default_module"));
	    }
//	    
	    if (isContainsChinese(itemLot)) {
	        return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("批次号不能含有中文", "default_module"));
	    }
	    
	    double pixel = StrKit.isBlank(pixelmm) ? 8 : Double.valueOf(pixelmm);
	    //根据打印单据的单据类型获取超收发信息
	    WmsDocType wmsDocType = getExcessInfoByDocType(dataAuth);
	    if ("".equals(wmsDocType)) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取超收发信息失败", "default_module"));
		}
	    
	    //有值则取 是否允许超收YN 字段	    
	    String isExcessReceive= wmsDocType.getIsExcessReceive() == null ? "N" : wmsDocType.getIsExcessReceive() ;
	    
	    int printQty = Integer.valueOf(printQtyString);
	    int hasPrintQty = Integer.valueOf(printQtyString);
	    int planQty = Integer.valueOf(planQtyString);
//	    
	    boolean validate=validatePrintQuantity(isExcessReceive, hasPrintQty, planQty, printQty);
	    if (!validate) {
	    	return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("打印数量超出计划数量", "default_module"));
		}
//	    
	    // 保存信息到后端
	    String result=savePrintItemInfo(paramsMap);
	    if (result.startsWith("false")) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),source.getProText(result.split(":")[1], "default_module"));
		}
	    
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		// 1 N2 2 pda
		String splitSource = "2";
		// 20210310 csj
		Map<String, Object> map = new HashMap<String, Object>();
		// 获取模板类型
		String sql3 = "SELECT T.*  FROM T_CO_LABEL_TEMPLATE T WHERE T.ID=?  ";
		Map<String, Object> itemMap = daoSupport.queryForMap(sql3, new Object[] { labelId });
		String labelType = "";
		String labelCss = "";
		String labelWidth = "";
		String labelLength = "";
		String lWidth = "";
		String lLength = "";
		String labelRow = "";
		String labelCol = "";
		String verticalSpacing = "";
		String horizontalSpacing = "";
		String isDocFlag = "";
		String rulerWidth = "";
		String rotateType = "";
		if (itemMap != null) {
			labelType = StrKit.isBlank((String) itemMap.get("LABEL_TYPE")) ? ""
					: StrKit.toString(itemMap.get("LABEL_TYPE"));
			labelCss = StrKit.isBlank((String) itemMap.get("LABELCSS")) ? ""
					: StrKit.toString(itemMap.get("LABELCSS"));
			labelWidth = itemMap.get("LABEL_WIDTH") == null ? "" : StrKit.toString(itemMap.get("LABEL_WIDTH"));
			labelLength = itemMap.get("LABEL_LENGTH") == null ? "" : StrKit.toString(itemMap.get("LABEL_LENGTH"));
			lWidth = itemMap.get("L_WIDTH") == null ? "" : StrKit.toString(itemMap.get("L_WIDTH"));
			lLength = itemMap.get("L_LENGTH") == null ? "" : StrKit.toString(itemMap.get("L_LENGTH"));
			labelRow = itemMap.get("LABEL_ROW") == null ? "" : StrKit.toString(itemMap.get("LABEL_ROW"));
			labelCol = itemMap.get("LABEL_COL") == null ? "" : StrKit.toString(itemMap.get("LABEL_COL"));
			rotateType = itemMap.get("rotate_type") == null ? "0" : StrKit.toString(itemMap.get("rotate_type"));
			verticalSpacing = itemMap.get("VERTICAL_SPACING") == null ? ""
					: StrKit.toString(itemMap.get("VERTICAL_SPACING"));
			horizontalSpacing = itemMap.get("HORIZONTAL_SPACING") == null ? ""
					: StrKit.toString(itemMap.get("HORIZONTAL_SPACING"));
			isDocFlag = StrKit.isBlank((String) itemMap.get("IS_DOC_FLAG")) ? ""
					: StrKit.toString(itemMap.get("IS_DOC_FLAG"));
			rulerWidth = itemMap.get("RULERL_WIDTH") == null ? "" : StrKit.toString(itemMap.get("RULERL_WIDTH"));
		}

		String dataId = "";
		sql3 = "SELECT T.ID FROM T_CO_PRINT_LOG T WHERE T.TEMPLATE_ID=?  ";

		List<Map<String, Object>> itemList = daoSupport.queryForMapList(sql3, new Object[] { labelId });
		if (itemList != null && itemList.size() > 0) {
			dataId = StrKit.isBlank((String) itemList.get(0).get("ID")) ? ""
					: StrKit.toString(itemList.get(0).get("ID"));
		}
	    
	    HashMap<String, Object> printMap = new Gson().fromJson(result, new TypeToken<HashMap<String, Object>>() {
		}.getType());
	    List<String> fileTxtList = new ArrayList<String>();
	    List<String> printStringList = getHtml(printMap);// getHtml(generateHtmlMap, logging);
	    
		fileTxtList = getHtmlTxt(printMap, pixel,
				StrKit.isBlank(rulerWidth) ? 1.0 : Double.valueOf(rulerWidth));//,logging);
		if (printStringList != null && printStringList.size() != 0) {
			map.put("LABELCSS", printStringList);
		} else {
			map.put("LABELCSS", "");
		}
		
		AppToolService appToolService = ServiceFacade.getAppToolService();
		//获取应用编码
		String appCode=appToolService.getAppCode();
		Map<String, Object> maps = CommonMethod.saveFileUrl(map, "/"+appCode+"-public/", "comp/temp/printer",
				fileTxtList, context);

		if (maps.get("falseMsg") != null) {
			return Result.fail(ResponseCode.SERVER_ERROR, maps.get("falseMsg"));
		}
		List<String> pathList = (List<String>) maps.get("fileList");
		map.put("photo", pathList);
		map.put("contents", list);
		logger.error("原材料标签打印返回给PDA数据:"+new Gson().toJson(map));
		return Result.success(map);
	}
	
	/*
	 * 校验是否为非零正整数
	 */
	private boolean isNotZeroPositiveInteger(String str) {
	    return str.matches("^[1-9]\\d*$");
	}
	
	/*
	 * 校验是否包含中文
	 */
	private boolean  isContainsChinese(String str) {
		return str.matches(".*[\\u4e00-\\u9fa5].*");
	}
	
	/*
	 * 校验打印数量
	 */
	private boolean validatePrintQuantity(String isExcessReceive,int hasPrintQty,int planQty,int printQty) {
	    if (isExcessReceive.equals("N") && (printQty > planQty) ) {
	        return false;//:打印数量超出计划数量
	    }
	    return true;
	}
	
//	    if (isExcessReceive.equals("Y")) {
//	        // 超收逻辑判断（可添加具体的超收规则校验）
//	        const packQty = tableAddPrintItemList[tableAddPrintItemList.length - 1].packQty;
//	        if (totalPrintQty > planQty - printedQty + packQty) {
//	            showError('打印数量超出计划数量');
//	            return false;
//	        }
//	    }
//
//	    return true;
	
	private String savePrintItemInfo(HashMap<String, Object> paramsMap) {
			try {
				String result = addWmsRecevicePrintInfo(paramsMap);
				if (result.startsWith("false")) {
					return result;
				}
//				List<Map<String, Object>> addPrintItemArrList = (List) resMap.get("addPrintItemList");
				JSONObject jsonObject = new JSONObject();
				//新增个userId
				jsonObject.put("userId", paramsMap.get("userId").toString());
				jsonObject.put("labelId", paramsMap.get("templateId").toString());
				jsonObject.put("itemSn", JSONArray.parseArray(result));
				jsonObject.put("addType", "1");
				jsonObject.put("dataAuth", paramsMap.get("dataAuth").toString());
				JSONObject resultJson = BeanKit.copyProperties(docPrint(jsonObject), JSONObject.class);
				if (StrKit.equals(resultJson.getString("code"), "500")) {
					return "false:打印失败";
				} else {
					return resultJson.toString();
				}

			} catch (Exception e) {
				logger.error("打印失败", e);
				return "false:打印失败:"+e.getMessage();
			}
	}
	
	/**
	 * 添加打印信息
	 *
	 * @author yjh
	 * @param resMap
	 * @return false开头则为失败
	 */
	public String addWmsRecevicePrintInfo(HashMap<String, Object> paramsMap) {
		String dataAuth = paramsMap.get("dataAuth").toString();// 获取组织机构
		String userId = paramsMap.get("userId").toString();// 用户ID
		String deptId = paramsMap.get("deptId").toString();// 部门ID
		// 获取“来料条码打印”默认的条码规则
		String snGenRuleId = "";// 条码打印规则Id
		snGenRuleId = getSnGenRuleIdByType("7", dataAuth);//7为来料条码打印
		if ("".equals(snGenRuleId)) {
			return "false:"+ServiceFacade.getMessageSource().getProText("获取来料条码打印规则失败", "default_module");
		}

//		// 获得列表
//		List addPrintItemArrList = (List) resMap.get("addPrintItemList");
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
//		Map<String, Object> map = null;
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
////		for (Object obj : addPrintItemArrList) {
//			// 获取打印数量，最小包装数，批次号，param:料号-供应商代码-批次号-
//			map = (Map<String, Object>) obj;

			if (!StrKit.isAllNotEmpty(StrKit.toString(paramsMap.get("docNo")),
//					StrKit.toString(map.get("id")),
					StrKit.toString(paramsMap.get("itemCodeId")), StrKit.toString(paramsMap.get("itemCode")),
					StrKit.toString(paramsMap.get("itemLot")), StrKit.toString(paramsMap.get("packQty")),
					StrKit.toString(paramsMap.get("printQty")), StrKit.toString(paramsMap.get("supplierCode")),
					StrKit.toString(paramsMap.get("supplierId")), StrKit.toString(paramsMap.get("templateId")))) {
//				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
//						ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module"));
				return "false:"+ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module");
			}

			docNo = StrKit.toString(paramsMap.get("docNo"));
			docType = StrKit.toString(paramsMap.get("docType"));
//			itemId = StrKit.toString(map.get("id"));
			itemCodeId = StrKit.toString(paramsMap.get("itemCodeId"));
			itemCode = StrKit.toString(paramsMap.get("itemCode"));
			itemLot = StrKit.toString(paramsMap.get("itemLot"));
			packQty = new BigDecimal(StrKit.toString(paramsMap.get("packQty")));
			printQty = new BigDecimal(StrKit.toString(paramsMap.get("printQty")));
			supplierCode = StrKit.toString(paramsMap.get("supplierCode"));
			supplierId = StrKit.toString(paramsMap.get("supplierId"));
			templateId = StrKit.toString(paramsMap.get("templateId"));

			params = "M_PARAM:" + itemCode + "-" + supplierCode + "-" + itemLot + "-";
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
			ruleMap = new BarcodeGenerator(snGenRuleId, dataAuth, StrKit.toString(paramsMap.get("userId"))).genrateSn(params, codeNum);
			if (!StrKit.toBoolean(StrKit.toString(ruleMap.get("res")))) {// 生成SN失败
//				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
//						MultilingualUtil.handleLanguage(StrKit.toString("生成SN失败：" + ruleMap.get("errmsg"))));
				return "false:"+MultilingualUtil.handleLanguage(StrKit.toString("生成SN失败：" + ruleMap.get("errmsg")));
			}
			List<String> rulelist = new ArrayList<String>();
			rulelist = (List) ruleMap.get("list");
			itemSns = rulelist.toArray(new String[] {});

			// 获取以打印的数量和计划数量
//			receiveItem = ServiceFacade.getDaoSupport().find(itemId, WmsReceiveItem.class);
			// 根据物料ID和入库单号，获取该物料在入库单中的已打印总数量和计划总数量
			receiveItem = getReceiveItemGroupByDocNoAndItemCodeID(docNo, itemCodeId, dataAuth);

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
			wmsDocType = getExcessInfoByDocType(dataAuth);
			if ("".equals(wmsDocType)) {
//				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
//						ServiceFacade.getMessageSource().getProText("获取超收发信息失败", "default_module"));
				return "false:"+ServiceFacade.getMessageSource().getProText("获取超收发信息失败", "default_module");
			}
			if ("N".equals(wmsDocType.getIsExcessReceive())) {
				// 1.关闭设置允许超收，则打印数量 <= 计划数量-已打印的数量
				// 如果打印数量大于计划数量-已打印的数量，就超了
				if (printQty.compareTo(planQty.subtract(printedQty)) == 1) {
//					return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("打印数量超出计划数量", "default_module"));
					return "false:"+ServiceFacade.getMessageSource().getProText("打印数量超出计划数量", "default_module");
				}
			} else {
				// 2.打开设置允许超收，判断超收类型
				// 获取收发数据
				if (!"".equals(itemCodeId)) {
					itemExtend = getItemExtendInfoByItemCodeId(itemCodeId, dataAuth);
				} else {
//					return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module"));
					return "false:"+ServiceFacade.getMessageSource().getProText("传入参数为空", "default_module");
				}
				if (!"".equals(itemExtend)) {
					materiaexcessreceivepic = getExcessInfo(itemExtend.getAbcType(), dataAuth);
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
//							return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
//									ServiceFacade.getMessageSource().getProText("打印数量超出计划数量", "default_module"));
							return "false:"+ServiceFacade.getMessageSource().getProText("打印数量超出计划数量", "default_module");
						}
					} else if ("2".equals(materiaexcessreceivepic.getExcessReceivePicType()) && StrKit.isNotEmpty(materiaexcessreceivepic.getExcessReceiveRate()+"")) {
						// 2.2:按量超收，则 打印数量 <= 计划数量-已打印的数量 + 计划数量*超收百分比
						if (printQty.compareTo(
								planQty.subtract(printedQty)
											.add((planQty
													.multiply(materiaexcessreceivepic.getExcessReceiveRate())
													.multiply(BigDecimal.valueOf(0.01)))
													.setScale(2,BigDecimal.ROUND_UP))) == 1) {
//							return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
//									ServiceFacade.getMessageSource().getProText("打印数量超出计划数量","default_module"));
							return "false:"+ServiceFacade.getMessageSource().getProText("打印数量超出计划数量", "default_module");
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
			updateBatchReceiveItemPrintQty(receiveItem);

			//确定物料项次的数量，有多个项次的显示为空，否则为1
			itemSeqNum = BigDecimal.valueOf(getItemSeqNumByDocNo(docNo, itemCodeId, dataAuth));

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
//			reveivePrintLog.setBatchPrintId(batchPrintId);//打印批次id
			reveivePrintLog.setEditTime(DateKit.currentTime());
			reveivePrintLog.setDataAuth(dataAuth);
			reveivePrintLog.setEditUser(userId);
			reveivePrintLog.setDeptId(deptId);
			reveivePrintLog.setCreateUser(userId);
			reveivePrintLog.setCreateTime(DateKit.currentTime());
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
				reveivePrintInfo.setEditTime(DateKit.currentTime());
				reveivePrintInfo.setDataAuth(dataAuth);
				reveivePrintInfo.setEditUser(userId);
				reveivePrintInfo.setDeptId(deptId);
				reveivePrintInfo.setCreateUser(userId);
				reveivePrintInfo.setCreateTime(DateKit.currentTime());
				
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
				midItem.setCreateTime(DateKit.currentTime());
				midItem.setEditTime(DateKit.currentTime());
				midItem.setDataAuth(dataAuth);
				midItem.setEditUser(userId);
				midItem.setCreateUser(userId);
				midItem.setDeptId(deptId);

				reveivePrintInfoList.add(reveivePrintInfo);
				midItemList.add(midItem);
			}

//		}
		// 批量保存
		saveBatchPrintInfo(reveivePrintInfoList, reveivePrintLogList, midItemList);
		// 保存之后将本次打印的ID返回出去
//		return Result.success(itemSnList);
		return new Gson().toJson(itemSnList);
	}
	
	private Map<String, Object> docPrint(JSONObject jsonObject) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
//        String itemSn = jsonObject.getString("itemSn");
		Object itemSn = jsonObject.get("itemSn");
		String itemCode = jsonObject.getString("itemCode");
		String itemNum = jsonObject.getString("itemNum");// 1
		String addType = jsonObject.getString("addType");
		String labelId = jsonObject.getString("labelId");
		String labelVal = jsonObject.getString("labelVal");
		String labelInfo = jsonObject.getString("labelInfo");
		String dataAuth = jsonObject.getString("dataAuth");
		String userId = jsonObject.getString("userId");
		Map<String, Object> resMap = new HashMap<String, Object>();
		try {
			String splitSource = "1";
			BussTemplateDao bussTemplateDao = new BussTemplateDao();
			Map<String, Object> labelDetailInfo = null;
			// 判断传入的“itemSn”的类型
			if (itemSn instanceof JSONArray) {
				labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, jsonObject.getJSONArray("itemSn"),
						dataAuth, addType, null);
			} else {
				labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, jsonObject.getString("itemSn"), dataAuth,
						addType, null);
			}

			if (addType.equals("3")) {
				JSONArray optJSONArray = jsonObject.getJSONArray("labelInfo");
				labelDetailInfo.put("resultList", optJSONArray);
			}
			Map labelMap = (Map<String, Map>) labelDetailInfo.get("labelData");
			String labelType = StrKit.toString(labelMap.get("LABEL_TYPE"));
			// 标签子集数据
			List<Map<String, Object>> subList = new ArrayList<Map<String, Object>>();
			if (!"1".equals(labelType) && !"3".equals(labelType)) {

				// 模板是否是清单打印
				Map<String, Object> temMap = (Map<String, Object>) labelDetailInfo.get("labelData");
				String isDocFlag = StrKit.toString(temMap.get("DOC_FLAG"));
				if ("Y".equals(isDocFlag)) {
					// 数据项数据
					List<Map<String, Object>> resultList = (List<Map<String, Object>>) labelDetailInfo
							.get("resultList");
					resultList.forEach(result -> {
						for (String keyString : result.keySet()) {
//                        System.out.println(result.get(keyString));

							if (result.get(keyString) == null || result.get(keyString).toString().equals("null")) {
								result.put(keyString, "");
							}

						}

					});
					// 获取子集数据源
					List<Map<String, Object>> moreSourceByScm = bussTemplateDao.getMoreSourceByScm(labelId, dataAuth);
					String identicalKey;
					if (null != moreSourceByScm && moreSourceByScm.size() > 0) {
						// 获取自己数据源的sql语句
						String sqlText;
						PrintHelper helper = new PrintHelper();
						for (Map<String, Object> map : resultList) {
							for (Entry<String, Object> entry : map.entrySet()) {
								// 单个标签子集数据
								Map<String, Object> subMap = new HashMap<String, Object>();
								for (Map<String, Object> subsetMap : moreSourceByScm) {
									// 获取数据项名称
									String dataItemsName = StrKit.toString(subsetMap.get("DATA_ITEMS_NAME"));
									if (entry.getKey().equals(dataItemsName)) {
										// 获取查询sql
										sqlText = StrKit.toString(subsetMap.get("SQL_TEXT"));
										// 获取
										// 获取打印数据-子集数据源信息
										List<Map<String, Object>> subLabelInfo = bussTemplateDao.getSubLabelInfo(
												labelId, sqlText, StrKit.toString(entry.getValue()),
												subsetMap.get("DATA_ITEMS_ALIAS").toString(), dataAuth);
										// Map<String, Object> infoMap = subLabelInfo.get(0);
										subLabelInfo.forEach(infoMap -> {
											for (String keyString : infoMap.keySet()) {
												if (infoMap.get(keyString) == null) {
													infoMap.put(keyString, "");
												}

											}
										});

										// subLabelInfo.clear();
										// subLabelInfo.add(infoMap);

										subMap.put(entry.getKey(), subLabelInfo);
										subMap.put("maxCount", subLabelInfo.size());
										subMap.put("minCount", 0);
										break;
									}
								}
								subList.add(subMap);
							}
						}
					}
				}

				labelDetailInfo.put("subList", subList);
				ScmTempPrint scmTempPrint = new ScmTempPrint();
				resMap = scmTempPrint.generateHtml(labelDetailInfo, 0, 0);
			} else {
				resMap = labelDetailInfo;
			}
			Map<String, Object> saveLabelDetailInfo = null;
			// 判断传入的“itemSn”的类型
			if (itemSn instanceof JSONArray) {
				saveLabelDetailInfo = saveDocPrintLog(labelId, jsonObject.getJSONArray("itemSn"), dataAuth, userId,
						labelVal, daoSupport);
			} else {
				saveLabelDetailInfo = saveDocPrintLog(labelId, jsonObject.getString("itemSn"), dataAuth, userId,
						labelVal, daoSupport);
			}

			String code = StrKit.toString(saveLabelDetailInfo.get("code"));
			if ("200".equals(code)) {
				resMap.put("code", "200");
//				return resMap;
			} else {
				resMap.put("msg", "打印失败");
//				return Result.fail("打印失败");
			}
		} catch (Exception e) {
			// TODO: handle exception
			logger.error("打印失败" + e.getMessage());
			resMap.put("msg", "打印异常:"+ e.getMessage());
//			return Result.fail("打印失败");
		}
		return resMap;
	}
	
	/**
	 * @param @param  labelId
	 * @param @param  inputStrList
	 * @param @param  dataAuth
	 * @param @param  userId
	 * @param @param  labelVal
	 * @param @param  daoSupport
	 * @param @return 参数
	 * @return Map<String, Object> 返回类型
	 * @Description: 保存单据打印
	 * @author chs
	 * @date 2023年5月25日
	 */
	private Map<String, Object> saveDocPrintLog(String labelId, List<Object> inputStrList, String dataAuth,
			String userId, String labelVal, DaoSupport daoSupport) {
		Map<String, Object> labelMap = new HashMap<String, Object>();
		List<DocPrintLog> docPrintLogList = new ArrayList<DocPrintLog>();
		for (int i = 0; i < inputStrList.size(); i++) {
			DocPrintLog docPrintLog = new DocPrintLog();
			docPrintLog.setId(IdKit.fastSimpleUUID());
			docPrintLog.setDocNo(StrKit.toString(inputStrList.get(i)));
			docPrintLog.setDataAuth(dataAuth);
			docPrintLog.setCreateUser(userId);
			docPrintLog.setLabelId(labelId);
			docPrintLog.setLabelVal(labelVal);
			docPrintLogList.add(docPrintLog);
//            daoSupport.insert(docPrintLog);
		}
		daoSupport.insertBatch(docPrintLogList);
		labelMap.put("code", "200");
		return labelMap;
	}
	
	/**
	 * @param @param  labelId
	 * @param @param  itemSn
	 * @param @param  dataAuth
	 * @param @param  userId
	 * @param @param  labelVal
	 * @param @param  daoSupport
	 * @param @return 参数
	 * @return Map<String, Object> 返回类型
	 * @Description: 保存单据打印
	 * @author chs
	 * @date 2023年5月25日
	 */
	private Map<String, Object> saveDocPrintLog(String labelId, String docNo, String dataAuth, String userId,
			String labelVal, DaoSupport daoSupport) {
		Map<String, Object> labelMap = new HashMap<String, Object>();
		// TODO Auto-generated method stub
		DocPrintLog docPrintLog = new DocPrintLog();
		docPrintLog.setId(IdKit.fastSimpleUUID());
		docPrintLog.setDocNo(docNo);
		docPrintLog.setDataAuth(dataAuth);
		docPrintLog.setCreateUser(userId);
		docPrintLog.setLabelId(labelId);
		docPrintLog.setLabelVal(labelVal);
		daoSupport.insert(docPrintLog);
		labelMap.put("code", "200");
		return labelMap;
	}
	
	/**
	 * 根据条码类型获取默认的条码规则
	 * 
	 * @author yjh
	 * @param itemCodeId
	 * @return
	 */
	public String getSnGenRuleIdByType(String type, String dataAuth) {
		String tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='7' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(tempSql, dataAuth);
		String snGenRuleId = "";// 条码打印规则Id
		if (null != list && !list.isEmpty()) {
			snGenRuleId = StrKit.toString(list.get(0).get("CREATE_RULE"));// 获取条码打印规则Id
		}
		return snGenRuleId;
	}
	
	/**
	 * 根据物料ID和入库单号，获取该物料在入库单中的已打印总数量和计划总数量
	 * 
	 * @author yjh
	 * @param docNo
	 * @param ItemCodeId
	 * @param dataAuth
	 * @return
	 */
	public WmsReceiveItem getReceiveItemGroupByDocNoAndItemCodeID(String docNo, String ItemCodeId, String dataAuth) {
		WmsReceiveItem receiveItem = null;
		List<WmsReceiveItem> receiveItemList = null;
		// 设置查询条件
		IWrapper<WmsReceiveItem> queryWrapper = WrapperBuilder.create(WmsReceiveItem.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsReceiveItem::getDocNo, docNo).eq(WmsReceiveItem::getItemCodeId, ItemCodeId)
				.eq(WmsReceiveItem::getDataAuth, dataAuth);
		// 获取该物料在入库单中的集合
		receiveItemList = daoSupport.findAll(queryWrapper);
		// 对集合进行累加操作，获取其已打印总数量和计划总数量
		for (int i = 0; i < receiveItemList.size(); i++) {
			if (!"".equals(receiveItem) && receiveItem != null) {
				receiveItem.setPlanQty(receiveItem.getPlanQty().add(receiveItemList.get(i).getPlanQty()));
				if ("".equals(receiveItem.getPrintQty()) || receiveItem.getPrintQty() == null) {
					receiveItem.setPrintQty(new BigDecimal(0));
				}
				if (!"".equals(receiveItemList.get(i).getPrintQty()) && receiveItemList.get(i).getPrintQty() != null)
					receiveItem.setPrintQty(receiveItem.getPrintQty().add(receiveItemList.get(i).getPrintQty()));
			} else {
				receiveItem = receiveItemList.get(i);
			}
		}

		return receiveItem;
	}
	
	/**
	  * 根据打印单据的单据类型获取超收发信息
	 * @param dataAuth
	 */
	private WmsDocType getExcessInfoByDocType(String dataAuth) {
		IWrapper<WmsDocType> queryWrapper = WrapperBuilder.create(WmsDocType.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsDocType::getTypeSn, "DJ02").eq(WmsDocType::getDataAuth, dataAuth);
		return daoSupport.find(queryWrapper);
	}
	
	/**
	 * 获取物料拓展表的信息以及最小包装数
	 * 
	 * @author yjh
	 * @param itemCodeId
	 * @return
	 */
	public CoItemExtend getItemExtendInfoByItemCodeId(String itemCodeId, String dataAuth) {
		IWrapper<CoItemExtend> queryWrapper = WrapperBuilder.create(CoItemExtend.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(CoItemExtend::getItemId, itemCodeId).eq(CoItemExtend::getDataAuth, dataAuth);
		return daoSupport.find(queryWrapper);
	}
	
	/**
	 * 获取超收发信息
	 * 
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public WmsMateriaexcessreceivepic getExcessInfo(String abcType, String dataAuth) {
		IWrapper<WmsMateriaexcessreceivepic> queryWrapper = WrapperBuilder.create(WmsMateriaexcessreceivepic.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsMateriaexcessreceivepic::getAbcType, abcType).eq(WmsMateriaexcessreceivepic::getDataAuth,
				dataAuth);
		return daoSupport.find(queryWrapper);
	}
	
	/**
	 * 批量更新采购入库单内，相同的物料的已打印数量
	 * 
	 * @author yjh
	 * @param receiveItem
	 * @return
	 */
	public void updateBatchReceiveItemPrintQty(WmsReceiveItem receiveItem) {
		String docNo = receiveItem.getDocNo();// 入库单号
		String itemCodeId = receiveItem.getItemCodeId();// 获取物料料号ID
		String dataAuth = receiveItem.getDataAuth();// 组织权限

		// 先根据上述信息获取，需要更新的入库单集合
		List<WmsReceiveItem> receiveItemList = null;
		// 设置查询条件
		IWrapper<WmsReceiveItem> queryWrapper = WrapperBuilder.create(WmsReceiveItem.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsReceiveItem::getDocNo, docNo).eq(WmsReceiveItem::getItemCodeId, itemCodeId)
				.eq(WmsReceiveItem::getDataAuth, dataAuth).orderBy("ITEM_SEQ").orderBy("PRINT_QTY");
		// 获取该物料在入库单中的集合
		receiveItemList = daoSupport.findAll(queryWrapper);

		// 参数中获取的是 入库单的已打印数量实际上是总数
		BigDecimal totalPrintQTY = receiveItem.getPrintQty();
		// 然后根据计划内部计划数量与已打印的数量，已经物料行号（ITEM_SEQ）进行更新
		// 该列表是根据 物料行号（ITEM_SEQ）ASC 和 打印数量 DESC 排序的，所以打印数量的最大值一定在前面
		for (int i = 0; i < receiveItemList.size(); i++) {
			WmsReceiveItem wmsReceiveItem = receiveItemList.get(i);
			// 更新入库单的打印数量有2种情况

			if (!"".equals(wmsReceiveItem.getPrintQty()) && wmsReceiveItem.getPrintQty() != null) {
				// 1.不为空，或者为0
				// 1.1判断不为空的物料是否满足，先判断 是否有下一个数据，不存在就全加到上面
				// 判断是否有下一个数据
				if (i == receiveItemList.size() - 1) {
					// 如果已经是最后一条数据了，则把totalPrintQTY，全加到上面去,然后直接推出循环
					wmsReceiveItem.setPrintQty(wmsReceiveItem.getPrintQty().add(totalPrintQTY));
					break;
				} else {
					// 1.2判断 计划数量=已打印数量
					// 如果满足，则跳过，直接对下一个行号的物料进行更新
					// 如果不满足，则根据物料在采购入库单的行号进行更新，直到该行号的物料的计划数量=已打印数量，对下一个行号的物料进行更新
					// 如果已经相同了，且有下一条数据，就直接跳过
					if (wmsReceiveItem.getPlanQty().compareTo(wmsReceiveItem.getPrintQty()) == 0) {
						continue;// 直接进入下一次循环
					} else if (wmsReceiveItem.getPrintQty().compareTo(wmsReceiveItem.getPlanQty()) == 1) {
						// 1.3物料的打印数量都不为空,且存在超出情况
						// 理论上按照上面的逻辑，应该有存在一个超发的可能，及 原本打印的数量>计划数量
						// 业务上我们是允许超发的情况，这个时候要对之前超发的数量进行重新分配
						// 然后再次进去下一个循环
						totalPrintQTY = totalPrintQTY
								.add(wmsReceiveItem.getPrintQty().subtract(wmsReceiveItem.getPlanQty()));
						wmsReceiveItem.setPrintQty(wmsReceiveItem.getPlanQty());
						receiveItemList.set(i, wmsReceiveItem);
						continue;// 直接进入下一次循环
					} else {
						// 1.4如果上述情况都不发生，存在下一条数据，原本打印数量 < 计划数量
						// 已打印总数量 <= 然后在判断计划数量-原本已打印数量
						if (totalPrintQTY
								.compareTo(wmsReceiveItem.getPlanQty().subtract(wmsReceiveItem.getPrintQty())) < 1) {
							wmsReceiveItem.setPrintQty(totalPrintQTY.add(wmsReceiveItem.getPrintQty()));
							receiveItemList.set(i, wmsReceiveItem);
							totalPrintQTY = BigDecimal.valueOf(0);
							break;
						} else {// 已打印总数量 > 计划数量-原本已打印数量
							totalPrintQTY = totalPrintQTY
									.subtract(wmsReceiveItem.getPlanQty().subtract(wmsReceiveItem.getPrintQty()));
							wmsReceiveItem.setPrintQty(wmsReceiveItem.getPlanQty());
							receiveItemList.set(i, wmsReceiveItem);
							continue;// 直接进入下一次循环
						}
					}
				}
			} else {
				// 2.入库单已打印数量为空
				// 2.1如果已经是最后一条数据，且还是空的，则把totalPrintQTY，全加到上面去,然后直接推出循环
				if (i == receiveItemList.size() - 1) {
					wmsReceiveItem.setPrintQty(totalPrintQTY);
					break;
				} else {
					// 2.2不是最后一条数据，则根据物料在采购入库单的行号进行更新，直到该行号的物料的计划数量=已打印数量，对下一个行号的物料进行更新
					if (totalPrintQTY.compareTo(wmsReceiveItem.getPlanQty()) < 1) {
						// 2.1.1如果 已打印总数量 <= 当前采购单内该的计划数量，直接进行修改，并退出循环
						wmsReceiveItem.setPrintQty(totalPrintQTY);
						receiveItemList.set(i, wmsReceiveItem);
						break;
					} else {
						// 2.1.2如果 已打印总数量 > 当前采购单内该的计划数量，则先填满，然后总数量-去计划数量，然后继续循环
						totalPrintQTY = totalPrintQTY.subtract(wmsReceiveItem.getPlanQty());
						wmsReceiveItem.setPrintQty(wmsReceiveItem.getPlanQty());
						receiveItemList.set(i, wmsReceiveItem);
						continue;// 直接进入下一次循环
					}
				}

			}
		}
		if (!"".equals(receiveItemList) && receiveItemList != null)
			// 直接进行批量更新
			daoSupport.updateBatch(receiveItemList);
	}
	
	/**
	 * 根据采购入库单和物料料号，获取物料的项次数量
	 * 该方法会动态的计算已打印数量
	 * @author yjh
	 * @param int
	 * @return
	 */
	public long getItemSeqNumByDocNo(String docNo,String itemCodeId, String dataAuth) {
		IWrapper<WmsReceiveItem> queryWrapper = WrapperBuilder.create(WmsReceiveItem.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsReceiveItem::getDocNo, docNo).eq(WmsReceiveItem::getItemCodeId, itemCodeId)
				.eq(WmsReceiveItem::getDataAuth, dataAuth);
		long ItemSeqNum = daoSupport.count(queryWrapper);
		return ItemSeqNum;
	}
	
	/**
	 * 批量保存打印信息
	 * 
	 * @author yjh
	 * @param reveivePrintInfoList
	 * @param reveivePrintLogList
	 * @param midItemList
	 * @return
	 */
	public void saveBatchPrintInfo(List<WmsReceivePrintInfo> receivePrintInfoList,
			List<WmsReceivePrintLog> receivePrintLogList, List<WmsMidItem> midItemList) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			ServiceFacade.getDaoSupport().insertBatch(receivePrintInfoList);
			ServiceFacade.getDaoSupport().insertBatch(receivePrintLogList);
			ServiceFacade.getDaoSupport().insertBatch(midItemList);
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("eeeeee");
			transactionManager.rollback(status);
		}
		
		
	}
	
	public List<String> getHtml(Map<String, Object> map) {
	List<String> bodyList = (List<String>) map.get("bodyInfo");
	List<String> infoList = new ArrayList<String>();
	try {
		for (int i = 0; i < bodyList.size(); i++) {
			StringBuffer out = new StringBuffer();

			out.append("<html>");
			out.append("<head>");//
			out.append("<META HTTP-EQUIV=\"X-UA-Compatible\" CONTENT='IE=8' />");
			out.append("<title>jatoolsPrinter打印</title>");//
			out.append("<meta http-equiv=\"Content-Type\" content=\"text/html;charset=UTF-8\">");
			out.append("<style>");
			out.append(map.get("styleInfo"));
			out.append("</style>");
			out.append("</head>");
			out.append("<body style=\"margin:0;\">");
			out.append(bodyList.get(i));
			out.append("</body></html>");
			String returnStr = JcpHelper.convertHtmlToJcpSerialize(out.toString());
			infoList.add(returnStr);
		}
	} catch (Exception e) {
//		logging.error("getHtml异常==" + e.getMessage());
//		e.printStackTrace();
	}
	return infoList;
}
	
	public List<String> getHtmlTxt(Map<String, Object> map, double pixel, double rulerlWidth) {
		List<String> bodyList = (List<String>) map.get("bodyInfo");
		List<String> infoList = new ArrayList<String>();
		try {
			for (int i = 0; i < bodyList.size(); i++) {
				StringBuffer out = new StringBuffer();

				out.append("<html>");
				out.append("<head>");//
				out.append("<META HTTP-EQUIV=\"X-UA-Compatible\" CONTENT='IE=8' />");
				out.append("<title>jatoolsPrinter打印</title>");//
				out.append("<meta http-equiv=\"Content-Type\" content=\"text/html;charset=UTF-8\">");
				// out.append("<style>");
				out.append(map.get("styleInfo"));
				// out.append("</style>");
				out.append("</head>");
				out.append("<body style=\"margin:0;\">");
				double scale = pixel / (rulerlWidth / 100);
				out.append("<div style=\"transform-origin:0 0;transform: scale(" + scale + ")\">");
				out.append(bodyList.get(i));
				out.append("</div>");
				out.append("</body></html>");
				// String returnStr = JcpHelper.convertHtmlToJcpSerialize(out.toString());
				// List<String> list = new ArrayList<String>();
				// list.add(out.toString());
//				System.out.println(out.toString());
				infoList.add(out.toString());
				// System.out.println(returnStr);
				// infoList.add(returnStr);
			}
		} catch (Exception e) {
//			logging.error("getHtmlTxt异常==" + e.getMessage());
//			e.printStackTrace();
		}
		return infoList;
	}
}