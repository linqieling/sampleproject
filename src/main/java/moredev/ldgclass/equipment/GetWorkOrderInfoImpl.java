package moredev.ldgclass.equipment;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.sdk.ServiceFacade;
import com.alibaba.fastjson.JSONObject;
import moredev.mjlife.mjinfo.model.entity.MjInfo;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.suhclass.productclass.model.entity.ScFeedingRecordInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;

import java.math.BigDecimal;
import java.util.*;

import sync.SyncBase;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 李帝光
 * 2025-08-22
 */
public class GetWorkOrderInfoImpl implements IHttpService<Object> {
	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Map<String, Object> resultMap = new HashMap<>();
		List<Map<String, Object>> dataList;
		String params = context.parseRequestBodyAsJson();
		JSONObject jsonObject = (JSONObject) JSONObject.parse(params);

		String lotNo = jsonObject.getString("mo_no");
		String deviceNo = jsonObject.getString("device_no");

		// 检查批次号是否为空
		if (lotNo == null || lotNo.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","批次号不能为空");
			return Result.success(resultMap);
		}

		// 检查设备号是否为空
		if (deviceNo == null || deviceNo.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","设备号不能为空");
			return Result.success(resultMap);
		}
		deviceNo = "博之旺-"+deviceNo;
		List<Map<String, Object>> deviceInfoList = getDeviceInfo(deviceNo);
		if (deviceInfoList == null || deviceInfoList.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","设备未维护！");
			return Result.success(resultMap);
		}
		String deviceIp = deviceInfoList.get(0).get("device_sn").toString();
		String deviceGroup = deviceInfoList.get(0).get("device_group").toString();

		// 查询批次号信息
		List<Map<String, Object>> lotInfoList = getLotInfo(lotNo);
		if (lotInfoList == null || lotInfoList.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","批次号不存在或已关结！");
			return Result.success(resultMap);
		}
		String moNo = lotInfoList.get(0).get("mo_number").toString();
		String groupCode = lotInfoList.get(0).get("group_Code").toString();
		String lotId = lotInfoList.get(0).get("lot_id").toString();
		String proQty = lotInfoList.get(0).get("pro_qty").toString();

		// 查询工单信息
		dataList = getProjectList(moNo);
		if (dataList.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","制令单信息查询失败！");
			return Result.success(resultMap);
		}

		// 判断工序是否与批次号工序一致
		if (!groupCode.equals(deviceGroup)){
			resultMap.put("code","2");
			resultMap.put("msg","设备工序与批次号工序不一致！");
			return Result.success(resultMap);
		}

		Map<String, Object> res = dataList.get(0);
		String itemCode = res.get("item_code").toString();
		String project_no = res.get("project_no").toString();

		Integer methodNo = getItemZdjMethod(project_no);
		// 配方号不存在
		if (methodNo == -1) {
			resultMap.put("code","2");
			resultMap.put("msg","料号未绑定配方号！");
			return Result.success(resultMap);
		}
		res.put("method_no",methodNo);

		List<Map<String, Object>> techItemList = getTechItemInfo(moNo,groupCode);
		List<Map<String, Object>> moldList = getMoldList(itemCode);
		techItemList.addAll(moldList);

		res.put("plan_qty",proQty);
		res.put("techItemList",techItemList);
		res.put("lot_no",lotNo);

		List<Integer> stationList = getKeyWorkStationInfo(deviceNo);
		res.put("station_no",stationList);

		resultMap.put("code","1");
		resultMap.put("msg","查询成功");
		resultMap.put("res",res);

//		// 数据库事务
//		JdbcTransactionManager transactionManager = null;
//		JdbcTransactionStatus transactionStatus = null;
//
//		try {
//			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
//			transactionStatus = transactionManager.getTransaction();
//
//			// 更新批次号的设备信息
//			WipTracking wipTracking = new WipTracking();
//			wipTracking.setId(lotId);
//			wipTracking.setDeviceCode(deviceIp);
//			ServiceFacade.getDaoSupport().update(wipTracking);
//
//			// 查询最新投料记录的批次号
//			List<Map<String, Object>> lastFeedingRecordList = getLastFeedingRecord(deviceNo);
//			// 为空直接返回
//			if (lastFeedingRecordList == null || lastFeedingRecordList.isEmpty()) {
//				transactionManager.commit(transactionStatus);
//				return Result.success(resultMap);
//			}
//
//			// 判断批次是否相同，批次号相同，直接返回
//			String lastLotNo = lastFeedingRecordList.get(0).get("pro_sn").toString();
//			if (lotNo.equals(lastLotNo)) {
//				transactionManager.commit(transactionStatus);
//				return Result.success(resultMap);
//			}
//
//			// 检查批次OK数量
//			SaveAutoEquipmentDataImpl saveAutoEquipmentDataImpl = new SaveAutoEquipmentDataImpl();
//			String msg = saveAutoEquipmentDataImpl.checkQty(lotNo);
//			// msg 不为空且不等于“1”
//			if (!msg.equals("1") && !msg.isEmpty()) {
//				transactionManager.commit(transactionStatus);
//				return Result.success(resultMap);
//			}
//
//			// 换型生产，相同物料先下线，再自动上料
//			// 查询相同物料信息
//			List<Map<String, Object>> sameItemList = getSameItemInfo(deviceNo,techItemList);
//			logger.info("[自动机获取工单信息接口] 相同物料信息 ------------------》" + sameItemList);
//
//			// 下线所有物料
//			offlineZdjItem(deviceNo);
//
//			// 上线相同物料
//			String itemSn;
//			for (Map<String, Object> map : sameItemList) {
//				itemSn = map.get("item_sn").toString();
//				// 判断itemSn是否匹配正则表达式“^[^#]+#[^#]+#[^#]+#[^#]+$”
//				String pattern = "^[^#]+#[^#]+#[^#]+#[^#]+$";
//				if (itemSn.matches(pattern)) {
//					// 上线物料
//					saveZdjFeedingInfo(itemSn,lotNo,deviceNo);
//				}else {
//					// 上线模具
//					saveZdjMoldOnlineInfo(itemSn,lotNo,deviceNo);
//				}
//
//			}
//
//			transactionManager.commit(transactionStatus);
//		} catch (Exception e) {
//			resultMap.put("code","-1");
//			resultMap.put("msg","查询出现异常，请联系MES人员！");
//			logger.error("[自动机获取工单信息接口] 出现异常 ------------------》" + SyncBase.printError(e));
//			transactionManager.rollback(transactionStatus);
//		}
		return Result.success(resultMap);
	}

	/**
	 * 查询该产线的制令单信息
	 * @param moNo
	 * @return
	 */
	public List<Map<String, Object>> getProjectList(String moNo){
		List<Map<String, Object>> list;
		String sql = "SELECT pb.project_no, mb.mo_number, mb.plan_qty, cb.cb_item_code item_code, ci.item_name\n" +
				"\tFROM t_pm_mo_base mb \n" +
				"\tLEFT JOIN t_pm_project_base pb ON pb.id = mb.project_id\n" +
				"\tLEFT JOIN t_co_bom cb on pb.model_code_id = cb.id\n" +
				"\tLEFT JOIN t_co_item ci on ci.item_code = cb.cb_item_code\n" +
				"\tWHERE mb.mo_number = ?\n" +
				"\tAND mb.status = '2'";
		list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{moNo});
		return list;
	}

	/**
	 * 查询关键物料信息
	 * @param moNo
	 * @param groupCode
	 * @return
	 */
	public List<Map<String, Object>> getTechItemInfo(String moNo, String groupCode){
		List<Map<String, Object>> list;
		String sql = "SELECT \n" +
				"    CI.ITEM_CODE,\n" +
				"    CI.ITEM_NAME,\n" +
				"    mb.plan_qty * TIS.CONTROL_QTY AS item_qty\n" +
				"FROM T_PM_MO_BASE mb\n" +
				"LEFT JOIN T_CO_TECH_ITEM ti ON mb.model_code_id = ti.model_code_id\n" +
				"LEFT JOIN T_CO_TECH_ITEM_SUB tis ON ti.id = tis.ti_id\n" +
				"LEFT JOIN T_CO_ITEM CI ON TIS.ITEM_CODE_ID = CI.ID\n" +
				"LEFT JOIN T_CO_GROUP CG ON cg.id = ti.group_id\n" +
				"WHERE mb.mo_number = ? AND cg.group_code = ?\n" +
				"GROUP BY CI.ITEM_CODE, CI.ITEM_NAME, mb.plan_qty, TIS.CONTROL_QTY;\t";
		list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{moNo,groupCode});
		return list;
	}

	/**
	 * 根据批次号获取制令单编号
	 *
	 * @param lotNo
	 * @return list
	 */
	public List<Map<String, Object>> getLotInfo(String lotNo) {
		String sql = "SELECT wt.mo_number, wt.group_code, wt.id lot_id, pro_qty\n" +
				"FROM t_wip_tracking wt\n" +
				"LEFT JOIN t_pm_mo_base mb ON mb.mo_number = wt.mo_number\n" +
				"WHERE wt.pro_sn = ?\n" +
				"AND mb.status = '2'";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{lotNo});

		return list;
	}

	/**
	 * 获取模具
	 *
	 * @param itemCode
	 * @return list
	 */
	public List<Map<String, Object>> getMoldList(String itemCode){
		String sql = "SELECT pms.mold_item_code item_code, ci.item_name, 0 item_qty\n" +
				"FROM t_co_product_mold pm\n" +
				"LEFT JOIN t_co_product_mold_sub pms ON pms.pm_id = pm.id\n" +
				"LEFT JOIN t_co_item ci ON ci.item_code = pms.mold_item_code\n" +
				"LEFT JOIN t_mj_info mi ON mi.item_ids = ci.id\n" +
				"WHERE pm.item_code = ?\n" +
				"AND mi.last_life_num > 0";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{itemCode});
		return list;
	}
	/**
	 * 查询设备信息
	 * @param device_no
	 * @return list
	 */
	public List<Map<String, Object>> getDeviceInfo(String deviceNo){
		String sql = "SELECT device_sn, eqp_operation device_group FROM t_co_device WHERE device_name = ?";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceNo});
		return list;
	}

	/**
	 * 查询相同物料信息
	 * @param deviceNo
	 * @param techItemList
	 * @return
	 */
	public List<Map<String, Object>> getSameItemInfo(String deviceNo, List<Map<String, Object>> techItemList){
		// 获取物料编码
		List<String> itemCodeList = new ArrayList<>();
		for (Map<String, Object> map : techItemList) {
			itemCodeList.add("'" + (String) map.get("item_code") + "'");
		}
		// 转换为字符串
		String itemCodeStr = String.join(",", itemCodeList);
		String sql = "SELECT item_sn FROM t_sc_zdj_feed_record " +
				"WHERE device_name = ? AND item_code IN (" + itemCodeStr + ") AND status = '1'";

		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceNo});
		return list;
	}

	/**
	 * 下线物料
	 * @param deviceNo
	 */
	public void offlineZdjItem(String deviceNo){
		String sql = "UPDATE t_sc_zdj_feed_record SET status = '0' WHERE device_name = ? AND status = '1'";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{deviceNo});
	}

	/**
	 * 上线物料
	 * @param itemSn
	 * @param lotNo
	 * @param deviceNo
	 */
	public void saveZdjFeedingInfo(String itemSn, String lotNo, String deviceNo) throws Exception {
		SaveFeedingInfoImpl saveFeedingInfoImpl = new SaveFeedingInfoImpl();

		List<Map<String, Object>> lotInfoList = saveFeedingInfoImpl.getInfoByLotNo(lotNo);
		String moNo = lotInfoList.get(0).get("mo_number").toString();
		String groupId = lotInfoList.get(0).get("group_id").toString();
		String workStationId = lotInfoList.get(0).get("workstation_id").toString();
		Float lotQty = Float.parseFloat(lotInfoList.get(0).get("pro_qty").toString());

		// 制令单详情
		String moBaseSql = "SELECT t.mo_number,t.area_id,t2.id as model_id,t3.item_code " +
				"FROM T_PM_MO_BASE t \n" +
				"LEFT JOIN T_CO_BOM t2 ON t2.id = t.model_code_id \n" +
				"LEFT JOIN T_CO_ITEM t3 ON t3.id = t2.item_code_id \n" +
				"WHERE t.mo_number = ? AND status = '2' LIMIT 1";
		List<Map<String, Object>> moBaseList = ServiceFacade.getDaoSupport().queryForMapList(moBaseSql, new Object[]{moNo});

		// 制令单信息
		String modelId = moBaseList.get(0).get("model_id").toString();
		String areaId = moBaseList.get(0).get("area_id").toString();

		// 判读该sn是否在车间仓 itemSn
		String stockInfoSql = "SELECT item_code_id,item_lot,supplier_id,wh_id,district_id,storage_id,product_date,id,item_qty " +
				"FROM T_WMS_STOCK_INFO " +
				"WHERE item_sn = ? " +
				"AND  status = '2' " +
				"AND wh_id = 'c78a631625fe4906993cceb9c298c6a5' " +
				"AND district_id IS NOT NULL";
		List<Map<String, Object>> stockInfo = ServiceFacade.getDaoSupport().queryForMapList(stockInfoSql, new Object[]{ itemSn });

		// 上料料号
		Map<String, Object> stockMap = stockInfo.get(0);
		String feedingItemCodeId = stockMap.get("item_code_id") != null ? stockMap.get("item_code_id").toString() : "";
		String itemLot = stockMap.get("item_lot") != null ? stockMap.get("item_lot").toString() : "";
		String supplierId = stockMap.get("supplier_id") != null ? stockMap.get("supplier_id").toString() : "";
		String whId = stockMap.get("wh_id") != null ? stockMap.get("wh_id").toString() : "";
		String districtId = stockMap.get("district_id") != null ? stockMap.get("district_id").toString() : "";
		String storageId = stockMap.get("storage_id") != null ? stockMap.get("storage_id").toString() : "";
		Date productDate = stockMap.get("product_date") instanceof Date ? (Date) stockMap.get("product_date") : null;
		String stockId = stockMap.get("id") != null ? stockMap.get("id").toString() : "";

		// 假设当前是替代料，获取主料ID
		String itemReplaceSql = "SELECT main_item_id FROM T_CO_ITEM_REPLACE  " +
				"WHERE replace_item_id = ?";
		List<Map<String, Object>> itemReplace = ServiceFacade.getDaoSupport().queryForMapList(itemReplaceSql, new Object[]{ feedingItemCodeId });
		String replaceItemId = "";
		if (itemReplace != null && !itemReplace.isEmpty()) {
			replaceItemId = itemReplace.get(0).get("main_item_id").toString();
		}

		// 判断该sn是否是当前工序管控物料或者替代料
		String coTechItemSql = "SELECT t2.item_code_id FROM T_CO_TECH_ITEM t " +
				"LEFT JOIN T_CO_TECH_ITEM_SUB t2 ON t2.ti_id = t.id " +
				"WHERE t.group_id = ? AND t.model_code_id = ? " +
				"AND (t2.item_code_id = ? OR t2.item_code_id = ?)";
		List<Map<String, Object>> coTechItem = ServiceFacade.getDaoSupport().queryForMapList(coTechItemSql, new Object[]{ groupId, modelId, feedingItemCodeId,  replaceItemId});

		// 判断主料还是替代料
		String techItemCodeId =  coTechItem.get(0).get("item_code_id").toString();
		String itemType = "0";
		if (techItemCodeId.equals(replaceItemId)) {
			itemType = "1";
		}

		// 判断投料数量是否大于库存数量
		BigDecimal itemQty = saveFeedingInfoImpl.getFeedingItemQty(itemSn,lotQty,moNo, feedingItemCodeId);
		BigDecimal stockItemQty =  new BigDecimal(stockInfo.get(0).get("item_qty").toString());
		if (itemQty.compareTo(BigDecimal.ZERO) == 0) {
			return ;
		}

		//保存上料信息
		ScFeedingRecordInfo feedingRecordInfo = new ScFeedingRecordInfo();
		feedingRecordInfo.setId(SyncBase.GetUUid());
		feedingRecordInfo.setCreateTime(new Date());
		feedingRecordInfo.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
		feedingRecordInfo.setDataAuth("FA174AFF136D496A87B65443D22357E3");
		feedingRecordInfo.setDeptId("5f374e50f4b14de2b43227335901bbf2");
		feedingRecordInfo.setMoNumber(moNo);
		feedingRecordInfo.setItemSn(itemSn);
		feedingRecordInfo.setWorkstionId(workStationId);
		feedingRecordInfo.setAreaId(areaId);
		feedingRecordInfo.setFeedQty(itemQty);
		feedingRecordInfo.setItemCodeId(feedingItemCodeId);
		feedingRecordInfo.setItemLot(itemLot);
		feedingRecordInfo.setSupplierId(supplierId);
		feedingRecordInfo.setWhId(whId);
		feedingRecordInfo.setStorageId(storageId);
		feedingRecordInfo.setDistrictId(districtId);
		feedingRecordInfo.setProductDate(productDate);
		feedingRecordInfo.setItemType(itemType);
		ServiceFacade.getDaoSupport().insert(feedingRecordInfo);

		//更新库存，等于0就删除库存条码T_WMS_STOCK_INFO
		WmsStockInfo wmsStockInfo = new WmsStockInfo();
		if (itemQty.compareTo(stockItemQty) == 0) {
			wmsStockInfo.setId(stockId);
			ServiceFacade.getDaoSupport().delete(wmsStockInfo);
		} else {
			BigDecimal difference = stockItemQty.subtract(itemQty);
			wmsStockInfo.setId(stockId);
			wmsStockInfo.setItemQty(difference);
			ServiceFacade.getDaoSupport().update(wmsStockInfo);
		}

		// 保存自动机上料记录
		saveFeedingInfoImpl.saveZdjFeedingRecord(itemSn,deviceNo,lotNo,stockItemQty,itemQty);

	}

	/**
	 * 上线模具
	 * @param itemSn
	 * @param lotNo
	 * @param deviceNo
	 */
	public void saveZdjMoldOnlineInfo(String itemSn, String lotNo, String deviceNo) throws Exception {
		SaveFeedingInfoImpl saveFeedingInfoImpl = new SaveFeedingInfoImpl();
		ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();

		List<Map<String, Object>> lotInfoList = saveFeedingInfoImpl.getInfoByLotNo(lotNo);
		String moNo = lotInfoList.get(0).get("mo_number").toString();
		String groupId = lotInfoList.get(0).get("group_id").toString();
		String workStationId = lotInfoList.get(0).get("workstation_id").toString();

		// 查询工序信息
		List<Map<String, Object>> groupInfo = saveFeedingInfoImpl.getGroupInfo(groupId);
		String groupName = groupInfo.get(0).get("group_name").toString();
		String groupCode = groupInfo.get(0).get("group_code").toString();

		// 上线模具
		saveFeedingInfoImpl.saveMoldInfo(itemSn,moNo,workStationId,groupName,groupCode);

		// 保存自动机上模具记录
		List<MjInfo> mjList = productWorkReportDaoImpl.getMoldListByNo(itemSn);
		saveFeedingInfoImpl.saveZdjFeedingRecord(itemSn,deviceNo,lotNo,mjList.get(0).getLastLifeNum(),new BigDecimal("0"));



	}

	/**
	 * 查询最新投料记录的批次号
	 * @param deviceNo
	 * @return
	 */
	public List<Map<String, Object>> getLastFeedingRecord(String deviceNo) {
		String sql = "SELECT pro_sn FROM t_sc_zdj_feed_record WHERE device_name = ? AND status = '1' LIMIT 1";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceNo});

		return list;
	}

	/**
	 * 查询设备关键工站
	 * @param deviceNo
	 * @return
	 */
	public List<Integer> getKeyWorkStationInfo(String deviceNo) {
		String sql = "SELECT zw.work_code\n" +
				"FROM t_co_device dv\n" +
				"LEFT JOIN t_sc_zdjwork_em zw on zw.zdj_id = dv.id\n" +
				"WHERE dv.device_name = ?\n" +
				"AND zw.is_keywork = '是'\n" +
				"ORDER BY zw.work_code";
		List<Map<String, Object>> workStationList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceNo});

		List<Integer> stationList = new ArrayList<>();
		if (workStationList == null || workStationList.isEmpty()) {
			stationList.add(1);
			return stationList;
		}
		for (Map<String, Object> map : workStationList) {
			stationList.add(Integer.parseInt(map.get("work_code").toString()));
		}
		return stationList;
	}

	/**
	 * 查询料号的配方号
	 * @param project_no
	 * @return
	 */
	public Integer getItemZdjMethod(String project_no) {
		String sql = "SELECT zi.method_no \n" +
				"FROM t_pm_project_base pb\n" +
				"LEFT JOIN t_sc_zdjmethod_item_relation zi ON zi.prod_device = pb.prod_device AND zi.item_bom = pb.model_code_id\n" +
				"WHERE pb.project_no = ?\n" +
				"ORDER BY zi.edit_time DESC LIMIT 1";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{project_no});
		if (list.get(0).get("method_no") == null) {
			return -1;
		}
		return Integer.parseInt(list.get(0).get("method_no").toString());
	}
}
