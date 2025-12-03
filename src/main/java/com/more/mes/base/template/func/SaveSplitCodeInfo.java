
package com.more.mes.base.template.func;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.split.ItemSplitInfo;
import com.more.buss.db.split.ItemSplitLot;
import com.more.buss.db.split.PrintLog;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.template.dao.BussCodePrintDao;
import com.more.mes.common.utils.print.PrintHelper;

import cn.hutool.core.collection.CollectionUtil;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.common.cls.ScmTempPrint;
import moredev.datacenter.warehousedata.model.entity.CoItemSnLog;
import moredev.materiel.materialinfo.model.entity.CoItemSnInfo;

/**
 * @Title 条码打印---拆分打印---新增保存
 * @Description 条码打印---拆分打印---新增保存
 * @ClassName SaveReprintCodeInfo
 * @author 罗青寒
 *
 */
public class SaveSplitCodeInfo implements FuncService {
	private static final Logger log = LoggerFactory.getLogger(SaveSplitCodeInfo.class);
	/**
	 * @Title 条码打印---拆分打印---新增保存
	 * @Description 条码打印---拆分打印---新增保存
	 * @ClassName SaveReprintCodeInfo
	 */
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		Map<String, Object> isMap = new HashMap<String, Object>();
		// 返回数据
		HttpServletRequest request = context.getRequest();
		String jsoStr = context.getRequestPostData(request);
		DaoSupport daoSupport = context.getDaoSupport();
		JSONObject jsonObject = new JSONObject(jsoStr);
		String itemSn = jsonObject.optString("itemSn");
		String addType = jsonObject.optString("addType");
		String labelId = jsonObject.optString("labelId");
		String labelType = jsonObject.optString("labelType");
		// 拆分盘数
		String wrcDiskNum = jsonObject.optString("wrcDiskNum");
		// 单盘数量
		String wrcSplitNum = jsonObject.optString("wrcSplitNum");
		// 原条码打印
		String splitFlag = jsonObject.optString("splitFlag");
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();

		Map<String, Object> labMap = new HashMap<String, Object>();
		List<Map<String, String>> leblist = new ArrayList<Map<String, String>>();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		String lebListMapResult = null;
		try {

			//status = transactionManager.getTransaction();
			// 判断亮灯状态吓的物料，是不允许拆分的
			String tempSql = "select t.id from t_wms_mid_light_info t where t.item_sn=? and t.data_auth=?";
			List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(tempSql,
					new Object[] { itemSn, dataAuth });
			if (queryForMapList != null && !queryForMapList.isEmpty()) {
				return (T) Result.fail("亮灯状态下不允许拆分");
			}

			Map<String, Object> lebListMap = this.getLebList(itemSn, dataAuth, userId, labelId, wrcDiskNum, wrcSplitNum,
					splitFlag, daoSupport);
			String result = StrKit.toString(lebListMap.get("result"));
			if (result.contains("NG")) {
				transactionManager.rollback(status);
				return (T) Result.fail(result);
			}
			lebListMapResult = result;
			leblist = (List<Map<String, String>>) lebListMap.get("list");
			labMap = (Map<String, Object>) lebListMap.get("map");

			Map mMainInfo = (Map) labMap.get("labelData");  
			if(mMainInfo.get("LABELCSS") == null || "".equals(mMainInfo.get("LABELCSS"))) {
				return (T) Result.fail("VM-标签模板未设置");
			}
			if ("success".equals(result) && labelType.equals("2")) {// scm打印

				String splitSource = "1";
				labMap.put("resultList", leblist);
				//if(CollectionUtil.isEmpty(leblist)) {
				//	return (T) Result.fail("没有数据");
				//}

				ScmTempPrint scmTempPrint = new ScmTempPrint();
				labMap = scmTempPrint.generateHtml(labMap, 0, 0);

			} 
			
			if (result.contains("NG")) {
				transactionManager.rollback(status);
				return (T) Result.fail(result); 
			} else {
				transactionManager.commit(status);
				return (T) Result.success(result, labMap);
			}
		} catch (Exception e) { 
			// TODO: handle exception
			transactionManager.rollback(status);
			log.info("打印：：：：", e);
			if("NG:该物料SN在库存中不存在".equals(lebListMapResult)){
				return (T) Result.fail(lebListMapResult);
			}
			return (T) Result.fail("打印失败" + e);
		}
	}

	/**
	 * 保存数据方法
	 * 
	 * @throws Exception
	 */
	public Map<String, Object> getLebList(String itemSn, String dataAuth, String userId, String labelId, String diskNum,
			String splitNum, String splitFlag, DaoSupport daoSupport) throws Exception {
		
		
		UserDetail user = ServiceFacade.getUserDetailService().getUserDetail(userId);
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String result = "success";
		String itemCode = "";
		String itemCodeId = "";
		String itemNum = "";
		BigDecimal teamNum;
		List<Map> leblist = new ArrayList<Map>();
		Map<String, Object> labMap = new HashMap<String, Object>();
		List<Map<String, Object>> tempList = new ArrayList<Map<String, Object>>();
		BussCodePrintDao bussCodePrintDao = new BussCodePrintDao();
		tempList = bussCodePrintDao.getWmsStock(itemSn, dataAuth);
		PrintHelper printHelper = new PrintHelper();
		// 标识判断是否已经进行删除了
		String pd = "";
		if ((tempList == null) || tempList.isEmpty()) {
			result = "NG:该物料SN在库存中不存在";
		} else {

			// 判断是否库存为0删除
			String qty = tempList.get(0).get("ITEM_QTY").toString();
			if (qty.equals("0") || Double.valueOf(qty) < 0.00) {
				getItemIdDel(tempList, dataAuth);
				result = "NG:该料号[" + tempList.get(0).get("ITEM_SN") + "]库存不足以拆分";
				pd = "true";
				resultMap.put("list", leblist);
				resultMap.put("map", labMap);
				resultMap.put("result", result);
				return resultMap;
			} else if (StrKit.equals(tempList.get(0).get("STATUS").toString(), "6")) {

				result = "NG:该料号[" + tempList.get(0).get("ITEM_SN") + "]已静态盘点";
				resultMap.put("list", leblist);
				resultMap.put("map", labMap);
				resultMap.put("result", result);
				return resultMap;
			} else {
				itemCode = StrKit.toString(tempList.get(0).get("ITEM_CODE"));
				itemCodeId = StrKit.toString(tempList.get(0).get("ITEM_CODE_ID"));
				// 库存
				itemNum = StrKit.toString(tempList.get(0).get("ITEM_QTY"));
				// 库存 = 最大数量
				BigDecimal bigDecimal = new BigDecimal(itemNum);
				// 拆分盘数 * 单盘数量
				BigDecimal multiply = new BigDecimal(diskNum).multiply(new BigDecimal(splitNum));
//				teamNum = bigDecimal.divide(multiply,BigDecimal.ROUND_FLOOR);
				// 新数量 不能大于 旧数量
				int compareTo = bigDecimal.compareTo(multiply);
				if (compareTo == -1) {
					result = "NG:新数量不能大于旧数量";
					resultMap.put("list", leblist);
					resultMap.put("map", labMap);
					resultMap.put("result", result);
					return resultMap;
				}

				// 获取最大流水号
				int[] serialNum = getSerialNum(userId, dataAuth, itemSn, diskNum, daoSupport);
				int minNo = serialNum[0];// 流水最小值
				int maxNo = serialNum[1];// 流水最大值
				// 拆分后剩余库存
				teamNum = bigDecimal.subtract(multiply);
				if ("success".equals(result)) {
					int editWmsStock = bussCodePrintDao.editWmsStock(itemSn, userId, new Date(), dataAuth, teamNum);
					if (editWmsStock == 0) {
						result = "fail";
					}
					String dept = "";
					String deptSql = "SELECT * FROM sy_data_auth WHERE DEPT_ID=? and USER_ID=?";
					List<Map<String, Object>> deptList = ServiceFacade.getDaoSupport().queryForMapList(deptSql,
							new Object[] { dataAuth, userId });
					ServiceFacade.getDaoSupport().convertMapKey(deptList, MapKeyCaseType.UPPER);
					if (deptList != null && deptList.size() > 0) {
						dept = deptList.get(0).get("DEPT_ID").toString();
					}
					int count = 0;
					String itemInfoSql = "select * from T_CO_ITEM where id = ?";
					CoItem coItem = ServiceFacade.getDaoSupport().queryForBean(itemInfoSql, new Object[] {itemCodeId},CoItem.class);
					List<Map> midSpotItemList = new ArrayList<Map>();
					for (int i = minNo; i <= maxNo; i++) {
						WmsStockInfo wmsStockInfo = new WmsStockInfo();
						String tempSn = itemSn + changeNum(i);
						wmsStockInfo.setId(IdKit.randomUUID().replaceAll("-", ""));
						wmsStockInfo.setDataAuth(dataAuth);
						wmsStockInfo.setCreateTime(DateKit.currentTime());
						wmsStockInfo.setCreateUser(userId);
						wmsStockInfo.setDeptId(dept);
						wmsStockInfo.setItemSn(tempSn);
						wmsStockInfo
								.setItemQty(splitNum == null || "".equals(splitNum) ? null : new BigDecimal(splitNum));
						wmsStockInfo.setItemCode(StrKit.toString(tempList.get(0).get("ITEM_CODE")));
						wmsStockInfo.setItemCodeId(StrKit.toString(tempList.get(0).get("ITEM_CODE_ID")));
						wmsStockInfo.setCustId(StrKit.toString(tempList.get(0).get("CUST_ID")));
						wmsStockInfo.setSupplierId(StrKit.toString(tempList.get(0).get("SUPPLIER_ID")));
						wmsStockInfo.setItemLot(StrKit.toString(tempList.get(0).get("ITEM_LOT")));
//						wmsStockInfo.setInvalidDate(StrKit.toString(tempList.get(0).get("INVALID_DATE")) == null || StrKit.toString(tempList.get(0).get("INVALID_DATE")) .equals("") ?
//								null:DateUtil.parseDate(StrKit.toString(tempList.get(0).get("INVALID_DATE"))));
						wmsStockInfo.setInvalidDate(StrKit.toString(tempList.get(0).get("INVALID_DATE")) == null
								|| StrKit.toString(tempList.get(0).get("INVALID_DATE")).equals("") ? null
										: DateKit.parse((StrKit.toString(tempList.get(0).get("INVALID_DATE")))));
						wmsStockInfo.setManufacturer(StrKit.toString(tempList.get(0).get("MANUFACTURER")));
						wmsStockInfo.setWhId(StrKit.toString(tempList.get(0).get("WH_ID")));
						wmsStockInfo.setDistrictId(StrKit.toString(tempList.get(0).get("DISTRICT_CODE")));
						wmsStockInfo.setStorageId(StrKit.toString(tempList.get(0).get("STORAGE_CODE")));
						wmsStockInfo.setStatus(StrKit.toString(tempList.get(0).get("STATUS")));
						wmsStockInfo.setQcStatus(StrKit.toString(tempList.get(0).get("QC_STATUS")));
						wmsStockInfo.setIsInspect(StrKit.toString(tempList.get(0).get("IS_INSPECT")));
						wmsStockInfo.setIsFreeze(StrKit.toString(tempList.get(0).get("IS_FREEZE")));
						wmsStockInfo.setIsReturn(StrKit.toString(tempList.get(0).get("IS_RETURN")));
						wmsStockInfo.setIsScrap(StrKit.toString(tempList.get(0).get("IS_SCRAP")));
						wmsStockInfo.setInDoc(StrKit.toString(tempList.get(0).get("IN_DOC")));
						wmsStockInfo.setOutDoc(StrKit.toString(tempList.get(0).get("OUT_DOC")));
						wmsStockInfo.setDistrictId(StrKit.toString(tempList.get(0).get("DISTRICT_ID")));
						wmsStockInfo.setStorageId(StrKit.toString(tempList.get(0).get("STORAGE_ID")));

						SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						String strInstockTime = StrKit.toString(tempList.get(0).get("INSTOCK_TIME"));
						String strInspectTime = StrKit.toString(tempList.get(0).get("INSPECT_TIME"));
						String strProduceDate = StrKit.toString(tempList.get(0).get("PRODUCT_DATE"));
						if (StrKit.toString(tempList.get(0).get("PRODUCT_DATE")) == null
								|| StrKit.toString(tempList.get(0).get("PRODUCT_DATE")) == "") {
							wmsStockInfo.setProductDate(null);
						} else {
							Date produceDate = sdf.parse(strProduceDate);
							wmsStockInfo.setProductDate(produceDate);
						}
						if (StrKit.toString(tempList.get(0).get("INSPECT_TIME")) == null
								|| StrKit.toString(tempList.get(0).get("INSPECT_TIME")) == "") {
							wmsStockInfo.setInspectTime(null);
						} else {
							Date inspectTime = sdf.parse(strInspectTime);
							wmsStockInfo.setInspectTime(inspectTime);
						}
						if (StrKit.toString(tempList.get(0).get("INSTOCK_TIME")) == null
								|| StrKit.toString(tempList.get(0).get("INSTOCK_TIME")) == "") {
							wmsStockInfo.setInstockTime(null);
						} else {
							Date instockTime = sdf.parse(strInstockTime);
							wmsStockInfo.setInstockTime(instockTime);
						}
						wmsStockInfo.setInstockEmp(StrKit.toString(tempList.get(0).get("INSTOCK_EMP")));
						wmsStockInfo.setPackFirst(StrKit.toString(tempList.get(0).get("PACK_FIRST")));
						wmsStockInfo.setPackSecond(StrKit.toString(tempList.get(0).get("PACK_SECOND")));
						wmsStockInfo.setPackThird(StrKit.toString(tempList.get(0).get("PACK_THIRD")));
						wmsStockInfo.setPackForth(StrKit.toString(tempList.get(0).get("PACK_FORTH")));
						wmsStockInfo.setMemo(StrKit.toString(tempList.get(0).get("MEMO")));

						daoSupport.insert(wmsStockInfo);
						// 添加物料信息
						CoItemSnInfo itemSnInfo = new CoItemSnInfo();
						itemSnInfo.setId(IdKit.randomUUID().replaceAll("-", ""));
						itemSnInfo.setDataAuth(dataAuth);
						itemSnInfo.setCreateTime(new Date());
						itemSnInfo.setCreateUser(userId);
						itemSnInfo.setItemSn(tempSn);
						// itemsninfo.setItemIniQty(Integer.valueOf(splitNum));
						// 拆分后初始数量默认为前条码初始数量
						itemSnInfo.setItemInitQty(new BigDecimal(itemNum));
						String strInvalidDate = StrKit.toString(tempList.get(0).get("INVALID_DATE"));
						if (StrKit.toString(tempList.get(0).get("INVALID_DATE")) == null
								|| StrKit.toString(tempList.get(0).get("INVALID_DATE")) == "") {
							itemSnInfo.setInvalidDate(null);
						} else {
							Date invalidDate = sdf.parse(strInvalidDate);
							itemSnInfo.setInvalidDate(invalidDate);
						}
						itemSnInfo.setStatus(StrKit.toString(tempList.get(0).get("STATUS")));
//						itemSnInfo.setItemCodeId(itemCode);
						itemSnInfo.setItemCodeId(itemCodeId);
						itemSnInfo.setItemLot(StrKit.toString(tempList.get(0).get("ITEM_LOT")));
						itemSnInfo.setSupplierId(StrKit.toString(tempList.get(0).get("SUPPLIER_ID")));
						itemSnInfo.setMemo(StrKit.toString(tempList.get(0).get("MEMO")));
						itemSnInfo.setCustId(StrKit.toString(tempList.get(0).get("CUST_ID")));
						itemSnInfo.setManufacturer(StrKit.toString(tempList.get(0).get("MANUFACTURER")));
						itemSnInfo.setItemSnSource("3");
						itemSnInfo.setItemLocation("1");
						if (StrKit.toString(tempList.get(0).get("PRODUCT_DATE")) == null
								|| StrKit.toString(tempList.get(0).get("PRODUCT_DATE")) == "") {
							itemSnInfo.setProductDate(null);
						} else {
							Date produceDate = sdf.parse(strProduceDate);
							itemSnInfo.setProductDate(produceDate);
						}
						daoSupport.insert(itemSnInfo);
						int countMidSpotItem = bussCodePrintDao.countMidSpotItem(itemSn, dataAuth);
//						if(countMidSpotItem != 0) {
//							List<Map<String,Object>> midSpotItemInfo = bussCodePrintDao.getMidSpotItemInfo(itemSn, dataAuth);
//							if(midSpotItemInfo.size() != 0) {
//								MidSpotItemInfo midSpotItem = new MidSpotItemInfo();
//								midSpotItem.setId(IdKit.randomUUID().replaceAll("", "-"));
//								
//							}
//						}
						// 保存打印日志表信息

						ItemSplitInfo itemSplitInfo = new ItemSplitInfo();
						itemSplitInfo.setCreateUser(userId);
						itemSplitInfo.setDataAuth(dataAuth);
						itemSplitInfo.setItemSnNew(tempSn);
						itemSplitInfo.setItemCode(coItem.getItemCode());
						itemSplitInfo.setItemName(coItem.getItemName());
						itemSplitInfo.setItemSpec(coItem.getItemSpec());
						itemSplitInfo.setItemQtyNew(new BigDecimal(splitNum));
						itemSplitInfo.setItemSnOld(itemSn);
						itemSplitInfo.setItemQtyOld(bigDecimal);
						itemSplitInfo.setId(IdKit.randomUUID().replaceAll("-", ""));
						itemSplitInfo.setSplitSource("1");
						daoSupport.insert(itemSplitInfo);
						bigDecimal = bigDecimal.subtract(new BigDecimal(splitNum));
						List<Object> list = new ArrayList<Object>();
						list.add(tempSn);
						Map<String, Object> labelDetailInfo = printHelper.getLabelDetailInfo(labelId, list, dataAuth,
								null);
						log.info("jc:labelDetailInfo:{},",labelDetailInfo);
						List<Map> list1 = (List<Map>) labelDetailInfo.get("resultList");
						log.info("jc:count:{}",count);
						if (count == 0) {
							labMap = labelDetailInfo;
							log.info("jc:labelDetailInfo:{}", labMap);
							leblist = list1;
							count++;
						} else {
							log.info("list1===================>"+list1);
							leblist.add(list1.get(0));
						}
						PrintLog printLog = new PrintLog();
						printLog.setDataAuth(dataAuth);
						printLog.setCreateUser(userId);
						printLog.setCreateTime(new Date());
//						printLog.setId(IdKit.randomUUID().replaceAll("-", ""));
						printLog.setId(itemSplitInfo.getId());
						printLog.setPrintSource("1");
						printLog.setPrintType("2");
						printLog.setTemplateId(labelId);
						printLog.setItemSn(tempSn);
						printLog.setItemQty(teamNum);
						printLog.setItemCode(coItem.getItemCode());
//						printLog.setPrintConteent(CommMethod.bean2Json());
						daoSupport.insert(printLog);
						CoItemSnLog itemSnLog = new CoItemSnLog();
						itemSnLog.setDataAuth(dataAuth);
						itemSnLog.setCreateUser(userId);
//						itemSnLog.setId(IdKit.randomUUID().replaceAll("-", ""));
						itemSnLog.setId(itemSplitInfo.getId());
						itemSnLog.setItemSn(tempSn);
						itemSnLog.setItemQty(teamNum);
						itemSnLog.setEmpName(user.getName() + "(" + user.getLoginName() + ")");
//						itemSnLog.setOperateType("2");
						itemSnLog.setOperateType("拆分打印");
						itemSnLog.setItemCode(coItem.getItemCode());
						daoSupport.insert(itemSnLog);

					}
					//拆分打印原条码，只打印一次
					if ("Y".equals(splitFlag)) {
						List<Object> list = new ArrayList<Object>();
						list.add(itemSn);
						Map<String, Object> labelMap = printHelper.getLabelDetailInfo(labelId, list, dataAuth, null);

						if (labelMap.size() != 0) {
							List<Map> resultList = (List<Map>) labelMap.get("resultList");

							// 如果数量为0，则不打印原标签
							if (teamNum.compareTo(new BigDecimal("0")) > 0) {
								if(CollectionUtil.isNotEmpty(resultList)){
									leblist.add(resultList.get(0));
								}
							}  
							ItemSplitInfo itemSplit = new ItemSplitInfo();
							itemSplit.setCreateUser(userId);
							itemSplit.setDataAuth(dataAuth);
							itemSplit.setItemSnNew(itemSn);
							itemSplit.setItemCode(coItem.getItemCode());
							itemSplit.setItemName(coItem.getItemName());
							itemSplit.setItemSpec(coItem.getItemSpec());
							// itemSplitInfo.setItemQtyNew(Double.valueOf(tempNum));
							// 修改 已经有相同类的类型了，不需要再装箱
							itemSplit.setItemQtyNew(teamNum);
							itemSplit.setItemSnOld(itemSn);
							itemSplit.setItemQtyOld(new BigDecimal(itemNum));
							itemSplit.setId(IdKit.randomUUID().replaceAll("-", ""));
							itemSplit.setSplitSource("1");
							daoSupport.insert(itemSplit);
							PrintLog PrintLog = new PrintLog();
							PrintLog.setDataAuth(dataAuth);
							PrintLog.setCreateTime(new Date());
							PrintLog.setItemCode(coItem.getItemCode());
							PrintLog.setCreateUser(userId);
//							PrintLog.setId(IdKit.randomUUID().replaceAll("-", ""));
							PrintLog.setId(itemSplit.getId());
							PrintLog.setPrintSource("1");
							PrintLog.setPrintType("2");
							PrintLog.setTemplateId(labelId);
							PrintLog.setItemSn(itemSn);
							PrintLog.setItemQty(teamNum);
							if(CollectionUtil.isNotEmpty(resultList)){
								PrintLog.setPrintConteent(JsonKit.toJson(resultList.get(0)));
							}
							daoSupport.insert(PrintLog);

							CoItemSnLog ItemSnLog = new CoItemSnLog();
							ItemSnLog.setDataAuth(dataAuth);
							ItemSnLog.setCreateUser(userId);
//							ItemSnLog.setId(IdKit.randomUUID().replaceAll("-", ""));
							ItemSnLog.setId(itemSplit.getId());
							ItemSnLog.setItemSn(itemSn);
							ItemSnLog.setItemQty(teamNum);
							ItemSnLog.setEmpName(user.getName() + "(" + user.getLoginName() + ")");
							ItemSnLog.setOperateType("拆分打印");
							ItemSnLog.setItemCode(coItem.getItemCode());
							// 保存物料SN操作记录表
							daoSupport.insert(ItemSnLog);
						}
					}

				}
			}
			List<Map<String, Object>> wmsStock = bussCodePrintDao.getWmsStock(itemSn, dataAuth);
			if (null != wmsStock || wmsStock.size() > 0) {
				getItemIdDel(wmsStock, dataAuth);
			}
		}
		resultMap.put("list", leblist);
		resultMap.put("map", labMap);
		resultMap.put("result", result);
		return resultMap;
	}

	/**
	 * 2021-11-10 15:55:39 lh 创建该方法 删除库存物料为0 的物料
	 * 
	 * @param itemList
	 * @param dataAuth
	 */
	public void getItemIdDel(List<Map<String, Object>> itemList, String dataAuth) {
		String itemQty = itemList.get(0).get("ITEM_QTY").toString();
		BussCodePrintDao bussCodePrintDao = new BussCodePrintDao();
		// 如果库存为0 则删除这笔数据
		if (StringUtils.isNotEmpty(itemQty)) {
			if ("0".equals(itemQty) || Double.valueOf(itemQty) <= 0.00) {
				bussCodePrintDao.getItemIdDel(itemList.get(0).get("ID").toString(), dataAuth);
			}
		}
	}

	public String changeNum(int index) {
		String tempStr = "";
		tempStr = "-" + index;
		return tempStr;
	}

	public synchronized int[] getSerialNum(String userId, String dataAuth, String itemSn, String diskNum,
			DaoSupport daoSupport) throws Exception {
		int[] tempNum = null;

		try {
			int minNo;
			int maxNo;
			ItemSplitLot itemSplitLot = new ItemSplitLot();
			itemSplitLot.setDataAuth(dataAuth);
//			itemSplitLot.setItemSn(itemSn);
			itemSplitLot.setItemSnOld(itemSn);
			itemSplitLot.setCreateUser(userId);
			BussCodePrintDao bussCodePrintDao = new BussCodePrintDao();
			Map<String, Object> itemSplitInfo = bussCodePrintDao.getItemSplitInfo(itemSn, dataAuth);
			if (itemSplitInfo == null) {
				itemSplitLot.setId(IdKit.randomUUID().replaceAll("-", ""));
				if (StringUtils.isBlank(diskNum)) {
					itemSplitLot.setMaxNum(new BigDecimal(0));
				} else {
					itemSplitLot.setMaxNum(new BigDecimal(diskNum));
				}
				daoSupport.insert(itemSplitLot);
				// 不存在 新增
				minNo = 1;
				maxNo = Integer.parseInt(diskNum);
			} else {
				// 存在 获取最大流水 并修改最大流水号
				int tempNo = Integer.parseInt(StrKit.toString(itemSplitInfo.get("MAX_NUM")));
				minNo = tempNo + 1;
				maxNo = tempNo + Integer.parseInt(diskNum);
				itemSplitLot.setMaxNum(new BigDecimal(maxNo));
//				daoSupport.insert(itemSplitLot);
				bussCodePrintDao.editItemSplitLot(itemSplitLot);
			}
			tempNum = new int[] { minNo, maxNo };
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
		return tempNum;
	}
}
