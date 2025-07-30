package moredev.common.cls.label;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.supplier.BussSupplier;
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.util.log.BussLogger;

import moredev.common.cls.commonmode.CommonDao;
import moredev.common.cls.scm.ScmSyncUtil;
import moredev.supplychain.supply.sched.task.jobx.util.SyncReceiveDocUtil;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * @Description:Scm同步 方法类
 * @version 1.0
 * @author hqj
 * @date 2022年11月11日 下午8:48:46
 */
public class LabelPrinting {

	public static final String SUCCESS_CODE = ResponseCode.SUCCESS.getCode();

	/**
	 * 
	 * @Description: 从云端获取物料打印数据接口
	 * @author hqj
	 * @date 2022年11月15日 下午2:43:42
	 * @param paramMap1
	 * @param dataAuth
	 * @param userId
	 * @param userName
	 * @return
	 */
	public static String materialPrintingRecord(JSONObject paramJo, String dataAuth, String userId, String userName) {
		BussLogger.cloudInfo(new LabelPrinting().getClass(), "同步送货清单云标签基类开始时间：" + System.currentTimeMillis());
		try {
			String methodName = "bePutInStoragePrintRecord";
			String modelName = "bePutInStoragePrintRecord";
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			paramJo.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
			JSONObject result = syncReceiveDocUtil.getHttpResponse(paramJo, modelName, methodName, dataAuth);
			JSONObject res = result.getJSONObject("res");
			String code = res.optString("code");
			if (!String.valueOf(code).equals(SUCCESS_CODE)) {
				return "NG:" + res.optString("msg");
			}
			JSONArray dataArray = res.getJSONArray("data");
			// 供应商是否存在
			HashSet<String> suppExists = new HashSet<String>();
			// 物料是否存在
			HashSet<String> itemExists = new HashSet<String>();
			JSONArray detailListArray = new JSONArray();
			// 进行新增数据
			for (Object object : dataArray) {
				JSONObject jo = (JSONObject) object;
				syncReceiveDocUtil.getDetailListArray(jo, detailListArray);
			}
			if (detailListArray != null && !detailListArray.isEmpty()) {
				for (int i = 0; i < detailListArray.length(); i++) {
					JSONObject jo = detailListArray.getJSONObject(i);
					String supplierStr = jo.optString("供应商");
					if (StrKit.isNotBlank(supplierStr) && !"null".equals(supplierStr)) {
						// SUPPLIER_CODE
						Map<String, Object> supplier = BussSupplier.getSupplier(supplierStr, dataAuth);
						if (supplier == null || supplier.isEmpty()) {
							suppExists.add(supplierStr);
							continue;
						}
					}
					String tempSn = jo.optString("item_sn");
					List<Map<String, Object>> itemInfo = BussReceive.isMidItemExists(tempSn, dataAuth);
					if (itemInfo != null && !itemInfo.isEmpty()) {
						itemExists.add(tempSn);
						continue;
					}
					saveReceiveMidItem(dataAuth, userId, jo, supplierStr, tempSn);
				}
			}
			// 抛出异常
			if (suppExists != null && suppExists.size() > 0) {
				Object[] array = suppExists.toArray();
				String join = StrKit.join(",", array);
				return "NG:" + ServiceFacade.getMessageSource().getProText("供应商编码：%s不存在", "default_module",join);
			}
			if (itemExists != null && itemExists.size() > 0) {
				Object[] array = itemExists.toArray();
				String join = StrKit.join(",", array);
				return "NG:" + ServiceFacade.getMessageSource().getProText("物料sn：%s已存在", "default_module",join);
			}
			BussLogger.cloudInfo(new LabelPrinting().getClass(), "同步送货清单云标签基类结束时间：" + System.currentTimeMillis());
		} catch (Exception e) {
			BussLogger.cloudError(new LabelPrinting().getClass(), "同步送货清单云标签接口：" + e.getMessage());
			e.printStackTrace();
			return "NG:" + e.getMessage();
		}
		return "OK";
	}

	private static void saveReceiveMidItem(String dataAuth, String userId, JSONObject jo, String supplierStr,
			String tempSn) throws ParseException {
		SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Object itemQty = jo.get("num");
		Object itemSeq = jo.get("item_number");
		Date date = jo.get("crate_date") == null ? null : sdf.parse(String.valueOf(jo.get("crate_date")));
		WmsMidItem receiveMidItem = new WmsMidItem();
		receiveMidItem.setId(IdKit.simpleUUID());
		receiveMidItem.setItemSn(tempSn);
		receiveMidItem.setDocNo(jo.optString("bill_code"));
		receiveMidItem.setItemQty(null == itemQty ? null : new BigDecimal(itemQty.toString()));
		receiveMidItem.setItemSeq(null == itemSeq ? null : new BigDecimal(itemSeq.toString()));
		receiveMidItem.setItemLot(jo.optString("item_lot"));
		receiveMidItem.setItemType("1");
//		receiveMidItem.setItemCodeId(syncReceiveDocUtil.getItemCodeIdByCode(jo.optString("material_code"), dataAuth));
//		receiveMidItem.setSupplierId(syncReceiveDocUtil.getSupplierIdByCode(supplierStr, dataAuth));
		receiveMidItem.setProduceDate(date);
		receiveMidItem.setPackFirst(jo.optString("item_sn"));
		receiveMidItem.setPackSecond(jo.optString("first_sn"));
		receiveMidItem.setPackThird(jo.optString("second_sn"));
		receiveMidItem.setPackFourth(jo.optString("third_sn"));
		receiveMidItem.setProjectId("");
//		receiveMidItem.setCustId(syncReceiveDocUtil.getCustIdByCode(jo.optString("customer_code"), dataAuth));
		receiveMidItem.setDeptId(dataAuth);
		receiveMidItem.setDataAuth(dataAuth);
		receiveMidItem.setItemBin("");
		receiveMidItem.setUnit(jo.optString("unit"));
		receiveMidItem.setBussId("");
		receiveMidItem.setStatus(jo.optString("status"));
		receiveMidItem.setCreateDate(date);
		receiveMidItem.setCreateUser(userId);
		BussReceive.saveReceiveMidItem(receiveMidItem);
	}

	/**
	 * 
	 * 
	 * 
	 * 从云端获取物料打印数据接口
	 * 
	 * 
	 * 
	 * @param itemInfoLabel
	 * 
	 * @return
	 * 
	 */

	public static String outSalesPrintRecord(JSONObject paramJo, String dataAuth, String userId, String userName) {
		BussLogger.cloudInfo(new LabelPrinting().getClass(), "同步送货清单云标签基类开始时间：" + System.currentTimeMillis());
		try {
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			String methodName = "OutSalesPrintRecord";
			String modelName = "OutSalesPrintRecord";
			JSONObject result = syncReceiveDocUtil.getHttpResponse(paramJo, modelName, methodName, dataAuth);
			JSONObject res = result.getJSONObject("res");
			String code = res.get("code").toString();
			if (!String.valueOf(code).equals(SUCCESS_CODE)) {
				return "NG:" + String.valueOf(res.get("msg"));
			}
			JSONArray dataArray = res.getJSONArray("data");
			// 供应商是否存在
			HashSet<String> suppExists = new HashSet<String>();
			// 物料是否存在
			HashSet<String> itemExists = new HashSet<String>();
			JSONArray detailListArray = new JSONArray();
			// 进行新增数据
			for (Object object : dataArray) {
				JSONObject jo = (JSONObject) object;
				syncReceiveDocUtil.getDetailListArray(jo, detailListArray);
			}
			if (detailListArray != null && !detailListArray.isEmpty()) {
				for (int i = 0; i < detailListArray.length(); i++) {
					JSONObject jo = detailListArray.getJSONObject(i);
					String supplierStr = jo.optString("供应商");
					if (StrKit.isNotBlank(supplierStr) && !"null".equals(supplierStr)) {
						// SUPPLIER_CODE
						Map<String, Object> supplier = BussSupplier.getSupplier(supplierStr, dataAuth);
						if (supplier == null || supplier.isEmpty()) {
							suppExists.add(supplierStr);
							continue;
						}
					}
					String tempSn = jo.optString("item_sn");
					List<Map<String, Object>> itemInfo = BussReceive.isMidItemExists(tempSn, dataAuth);
					if (itemInfo != null && !itemInfo.isEmpty()) {
						itemExists.add(tempSn);
						continue;
					}
					saveReceiveMidItem(dataAuth, userId, jo, supplierStr, tempSn);
				}
			}
			// 抛出异常
			if (suppExists != null && suppExists.size() > 0) {
				Object[] array = suppExists.toArray();
				String join = StrKit.join(",", array);
				return "NG:" + ServiceFacade.getMessageSource().getProText("供应商编码：%s不存在", "default_module" ,join);
			}
			if (itemExists != null && itemExists.size() > 0) {
				Object[] array = itemExists.toArray();
				String join = StrKit.join(",", array);
				return "NG:" + ServiceFacade.getMessageSource().getProText("物料sn：%s已存在", "default_module" ,join);
			}
			BussLogger.cloudInfo(new LabelPrinting().getClass(), "同步送货清单云标签基类结束时间：" + System.currentTimeMillis());
		} catch (Exception e) {
			BussLogger.cloudError(new LabelPrinting().getClass(), "同步送货清单云标签接口：" + e.getMessage());
			e.printStackTrace();
			return "NG:" + e.getMessage();
		}
		return "OK";
	}

	/**
	 * 
	 * 从云端获取入库订单数据接口
	 *
	 * @param itemInfoLabel
	 * @return 2021-10-20 新增根据物料料号获取仓库编码，并赋值
	 */

//	static ModelService modelService = (ModelService) SpringContextUtil.getBean("modelService");

	public static String purchaseInSyncOut(JSONObject paramJo, String dataAuth, String userId, String userName) {
		BussLogger.cloudInfo(new LabelPrinting().getClass(), "同步送货清单云标签基类开始时间：" + System.currentTimeMillis());
		try {
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			String methodName = "purchaseInSyncOut";
			String modelName = "purchaseInSyncOut";
			JSONObject finnalParamJo = new JSONObject();
			finnalParamJo.put("map", paramJo);
			finnalParamJo.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
			JSONObject result = syncReceiveDocUtil.getHttpResponse(finnalParamJo, modelName, methodName, dataAuth);
			JSONObject res = result.getJSONObject("res");
			String code = res.get("code").toString();
			if (!String.valueOf(code).equals(SUCCESS_CODE)) {
				return "NG:" + res.optString("msg");
			}
			JSONArray dataList = res.getJSONArray("list");
			// 供应商是否存在
			HashSet<String> suppExists = new HashSet<String>();
			// 物料是否存在
			HashSet<String> itemExists = new HashSet<String>();
			Boolean isItem = false;
			for (Object object : dataList) {
				// 入库单据是否存在
				Boolean isDoc = false;
				JSONObject jo = (JSONObject) object;
				String supplierCode = jo.optString("SUPPLIER_CODE");
				Map<String, Object> supplier = BussSupplier.getSupplier(supplierCode, dataAuth);
				if (supplier == null || supplier.isEmpty()) {
					suppExists.add(supplierCode.toString());
					continue;
				}
				String id = jo.optString("ID");
				String inCode = jo.optString("IN_CODE");
				WmsReceiveDoc editWmsDocInfo = BussReceive.getEditDocInfo(dataAuth, inCode);
				if (null != editWmsDocInfo) {
					if (!"1".equals(editWmsDocInfo.getDocStatus())) {
						continue;
					}
					isDoc = true;
				}
				WmsReceiveDoc wmsReceiveDoc = initWmsReceiveDoc(dataAuth, userId, jo, id, inCode);
				isItem = false;
				List<WmsReceiveItem> receiveItemlist = new ArrayList<WmsReceiveItem>();
				JSONArray detailArray = jo.getJSONArray("DETAIL");
				// 添加明细
				for (Object object2 : detailArray) {
					JSONObject map1 = (JSONObject) object2;
					String itemCode = map1.optString("MATERIAL_CODE");
					// 判断料号是否存在
					List<Map<String, Object>> itemInfo = BussReceive.getItemInfo(itemCode, dataAuth);
					if (itemInfo == null || itemInfo.isEmpty()) {
						itemExists.add(itemCode);
						isItem = true;
						break;
					}
					WmsReceiveItem receiveItem = initReceiveItem(dataAuth, userId, jo, wmsReceiveDoc, map1);
					receiveItemlist.add(receiveItem);
				}
				// 当物料不存在时跳过保存
				if (isItem) {
					continue;
				}
				CommonDao commonDao = new CommonDao();
				if (isDoc) {
					// 删除明细
					BussReceive.delReceiveItemByReceiveDocId(wmsReceiveDoc.getId());
					commonDao.update(wmsReceiveDoc);
				} else {
					commonDao.save(wmsReceiveDoc);
				}
				commonDao.saveBatch(receiveItemlist);
			}
			BussLogger.cloudInfo(new LabelPrinting().getClass(), "同步送货清单云标签基类结束时间：" + System.currentTimeMillis());
			// 抛出异常
			if (suppExists.size() > 0) {
				Object[] array = suppExists.toArray();
				String join = StrKit.join(",", array);
				BussLogger.cloudError(LabelPrinting.class,
						ServiceFacade.getMessageSource().getProText("供应商编码：%s不存在", "default_module" ,join));
				return "NG:" + ServiceFacade.getMessageSource().getProText("供应商编码：%s不存在", "default_module" ,join);
			}
			if (itemExists.size() > 0) {
				Object[] array = itemExists.toArray();
				String join = StrKit.join(",", array);
				BussLogger.cloudError(LabelPrinting.class,
						ServiceFacade.getMessageSource().getProText("物料料号：%s不存在", "default_module" ,join));
				return "NG:" + ServiceFacade.getMessageSource().getProText("物料料号：%s不存在", "default_module" ,join);
			}
		} catch (Exception e) {
			BussLogger.cloudError(new LabelPrinting().getClass(), "同步送货清单云标签接口：" + e.getMessage());
			e.printStackTrace();
			return "NG:" + e.getMessage();
		}
		return "OK";
	}

	/**
	 * 
	 * @Description:根据传入参数，初始化ReceiveItem对象，并将对象返回
	 * @author hqj
	 * @date 2022年11月22日 下午3:33:24
	 * @param dataAuth
	 * @param userId
	 * @param jo
	 * @param wmsReceiveDoc
	 * @param map1
	 * @return
	 */
	private static WmsReceiveItem initReceiveItem(String dataAuth, String userId, JSONObject jo,
			WmsReceiveDoc wmsReceiveDoc, JSONObject map1) {
		Object itemSeq = map1.get("ITEM_NUMBER");
		Object planQty = map1.get("PLAN_NUMBER");
		String itemCode = map1.optString("MATERIAL_CODE");
		WmsReceiveItem receiveItem = new WmsReceiveItem();
		receiveItem.setId(IdKit.simpleUUID());
		receiveItem.setStatus("1");
		receiveItem.setConnectDoc(jo.optString("PURCHASE_CODE"));
		receiveItem.setDataAuth(dataAuth);
		receiveItem.setDocNo(jo.optString("IN_CODE"));
		receiveItem.setItemSeq(itemSeq == null ? new BigDecimal(0) : new BigDecimal(itemSeq.toString()));
		receiveItem.setItemCode(itemCode);
		receiveItem.setPlanQty(planQty == null ? new BigDecimal(0.0) : new BigDecimal(planQty.toString()));
		receiveItem.setCreateUser(userId);
		receiveItem.setReceiveDocId(wmsReceiveDoc.getId());
		return receiveItem;
	}

	/**
	 * 
	 * @Description:根据传入参数，初始化WmsReceiveDoc对象，并将对象返回
	 * @author hqj
	 * @date 2022年11月22日 下午3:34:00
	 * @param dataAuth
	 * @param userId
	 * @param jo
	 * @param id
	 * @param inCode
	 * @return
	 */
	private static WmsReceiveDoc initWmsReceiveDoc(String dataAuth, String userId, JSONObject jo, String id,
			String inCode) {
		WmsReceiveDoc wmsReceiveDoc = new WmsReceiveDoc();
		wmsReceiveDoc.setId(id);
		wmsReceiveDoc.setDocNo(inCode);
		wmsReceiveDoc.setSupplierId(getSupplierIdByCode(jo.optString("SUPPLIER_CODE"), dataAuth));
		wmsReceiveDoc.setPlanReceiveDate(DateKit.parse(jo.optString("SEND_DATE")));
		wmsReceiveDoc.setMemo(jo.optString("MEMO"));
		wmsReceiveDoc.setReceiveDate(DateKit.parse(jo.optString("IN_DATE")));
		wmsReceiveDoc.setDocType("DJ02");
		wmsReceiveDoc.setDataAuth(dataAuth);
		wmsReceiveDoc.setDocStatus("1");
		wmsReceiveDoc.setIsUploadErp("N");
		wmsReceiveDoc.setIsUrgent("N");
		wmsReceiveDoc.setCreateUser(userId);
		wmsReceiveDoc.setDispatchSn("101");
		return wmsReceiveDoc;
	}

	private static String getSupplierIdByCode(String supplierCode, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<CoSupplier> queryWrapper = WrapperBuilder.create(CoSupplier.class);
		queryWrapper.eq(CoSupplier::getSupplierCode, supplierCode).eq(CoSupplier::getDataAuth, dataAuth);
		CoSupplier coSupplier = daoSupport.queryForBean(queryWrapper);
		return coSupplier.getId();
	}

	/**
	 * 供应链同步送货清单到MES
	 * 
	 * @param itemInfoLabel
	 */
	public void salesOutDataQuery(DaoSupport daoSupport, JSONObject paramJo, String dataAuth, String userId,
			String userName) {
		try {
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			String methodName = "salesOutDataQuery";
			String modelName = "salesOutDataQuery";
			paramJo.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
			JSONObject result = syncReceiveDocUtil.getHttpResponse(paramJo, modelName, methodName, dataAuth);
			JSONObject res = result.getJSONObject("res");
			String code = res.optString("code");
			if (!String.valueOf(code).equals(SUCCESS_CODE)) {
				return;
			} else {
				JSONArray receiveList = res.getJSONArray("msg");
				for (int j = 0; j < receiveList.length(); j++) {
					JSONObject tempJo = receiveList.getJSONObject(j);
					JSONObject receiveJo = receiveList.getJSONObject(j).getJSONObject("list");
					if (receiveJo != null && !receiveJo.isEmpty()) {
						String status = receiveJo.optString("VALUE");
						String docNo = receiveJo.optString("OUT_CODE");
						JSONArray detailList = tempJo.getJSONArray("OUT_DETAIL");
						for (int k = 0; k < detailList.length(); k++) {
							String itemId = IdKit.simpleUUID();
							JSONObject outJo = detailList.getJSONObject(k);
							String itemCode = outJo.optString("MATERIAL_CODE");
							String connectCode = outJo.optString("PURCHASE_CODE");
							Object planObject = outJo.get("PLAN_NUMBER");
							BigDecimal planNumber = null == planObject ? null : new BigDecimal(planObject.toString());
							String sqlGetReceiveItem = "SELECT * FROM T_WMS_RECEIVE_ITEM A WHERE A.DATA_AUTH = ?  AND A.DOC_NO = ?"
									+ "  AND A.ITEM_CODE = ? AND A.CONNECT_DOC = ?";
							WmsReceiveItem receiveItem = daoSupport.queryForBean(sqlGetReceiveItem,
									new Object[] { dataAuth, docNo, itemCode, connectCode }, WmsReceiveItem.class);
							// 存在相同关联单号 更新行数据
							if (receiveItem != null) {
								receiveItem.setPlanQty(planNumber);
								String sqlUpReceiveErpInfo = "UPDATE T_WMS_RECEIVE_ERP_INFO  SET PO_PLAN_NUM = ? ,SYNC_NUM = ? WHERE A.ITEM_ID = ?";
								daoSupport.executeSQL(sqlUpReceiveErpInfo,
										new Object[] { planNumber, planNumber, itemId });
							}
//							else {
//								itemId = IdKit.simpleUUID();
//								String whCode = "";
//								String sqlGetReceiveItemCount = "SELECT COUNT(0)  FROM T_WMS_RECEIVE_ITEM A "
//										+ "WHERE A.DATA_AUTH = ?  AND A.DOC_NO = ?";
//								int lsReceiveItemCount = daoSupport.queryForInt(sqlGetReceiveItemCount,
//										new Object[] { dataAuth, docNo });
//								lsReceiveItemCount++;
//								String seq = lsReceiveItemCount + "";
//								syncReceiveDocUtil.insertReceiveItem(daoSupport, dataAuth, new Date(), docNo, itemId,
//										itemCode, docNo, planNumber, whCode, seq, wmsReceiveDoc.getId());
//							}
						}
					}

				}
			}
		} catch (Exception e) {
			BussLogger.cloudError(new LabelPrinting().getClass(), "同步送货清单云标签接口：" + e.getMessage());
			return;
		}
		return;
	}

	/**
	 * 供应链同步采购入库单到MES
	 * 
	 * @param itemInfoLabel
	 */
	public void purchaseInSyncOut(DaoSupport daoSupport, JSONObject paramJo, String dataAuth, String userId,
			String userName) {
		try {
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			String methodName = "purchaseInSyncOut";
			String modelName = "purchaseInSyncOut";
			paramJo.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
			JSONObject result = syncReceiveDocUtil.getHttpResponse(paramJo, modelName, methodName, dataAuth);
			JSONObject res = result.getJSONObject("res");
			String code = res.optString("code");
			if (!String.valueOf(code).equals(SUCCESS_CODE)) {
				return;
			} else {
				JSONObject objectResult = (JSONObject) result.get("res");
				JSONArray receiveList = objectResult.getJSONArray("msg");
				for (int j = 0; j < receiveList.length(); j++) {
					JSONObject receive = receiveList.getJSONObject(j);
					JSONObject receiveJo = receive.getJSONObject("list");
					if (receiveJo != null && !receiveJo.isEmpty()) {
//						String status = receiveJo.optString("VALUE");
						JSONArray detailList = receive.getJSONArray("OUT_DETAIL");
						for (int k = 0; k < detailList.length(); k++) {
							JSONObject tempJo = detailList.getJSONObject(k);
							String purchaseCode = tempJo.optString("PURCHASE_CODE");
							String sqlGetReceiveItem = "SELECT *  FROM T_WMS_RECEIVE_ITEM A WHERE A.DATA_AUTH = ? AND A.DOC_NO = ? AND A.ITEM_CODE = ? AND A.CONNECT_DOC =?";
							WmsReceiveItem receiveItem = daoSupport
									.queryForBean(sqlGetReceiveItem,
									new Object[] { dataAuth, receiveJo.optString("OUT_CODE"),
											tempJo.optString("MATERIAL_CODE"), purchaseCode },
											WmsReceiveItem.class);
							if (receiveItem != null) {
								String planNumber = tempJo.optString("PLAN_NUMBER", "0");
								receiveItem.setPlanQty(new BigDecimal(planNumber));
								daoSupport.update(receiveItem);
//								String sqlUpReceiveItem = "UPDATE T_WMS_RECEIVE_ITEM A  SET PLAN_QTY =  "
//										+ tempJo.optString("PLAN_NUMBER") + "\n"
//										+ " WHERE A.ID = '" + itemId + "'";
//								daoSupport.executeSQL(sqlUpReceiveItem);
//								String sqlGetReceiveItemPo = "SELECT *\n" + "  FROM T_WMS_RECEIVE_ITEM A\n"
//										+ " WHERE A.ID = '" + itemId + "'\n" + "   AND A.CONNECT_DOC LIKE '%"
//										+ purchaseCode + "%'";
//								List<Map<String, Object>> lsReceiveItemPo = daoSupport
//										.queryForMapList(sqlGetReceiveItemPo);
//								if (lsReceiveItemPo == null || lsReceiveItemPo.isEmpty()) {
//									String sqlUpReceiveItemPo = "UPDATE T_WMS_RECEIVE_ITEM A\n"
//											+ "   SET CONNECT_DOC = CONNECT_DOC || ',' || '"
//											+ purchaseCode + "'\n"
//											+ " WHERE A.ID = '" + itemId + "'";
//									daoSupport.executeSQL(sqlUpReceiveItemPo);
//								}
							}
						}
					}

				}
			}
		} catch (Exception e) {
			BussLogger.cloudError(new LabelPrinting().getClass(), "同步送货清单云标签接口：" + e.getMessage());
			return;
		}
		return;
	}

}

