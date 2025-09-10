package moredev.ldgclass.equipment;

import moredev.mjlife.mjinfo.model.entity.MjInfo;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.suhclass.equipment.model.entity.CoMoldOnlin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Result;
import com.alibaba.fastjson.JSONObject;

import moredev.suhclass.productclass.model.entity.ScFeedingRecordInfo;
import moredev.ldgclass.equipment.model.entity.ScZdjFeedRecord;
import com.more.buss.db.stockmateria.WmsStockInfo;

import sync.SyncBase;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 李帝光
 * 2025-08-25
 */
public class SaveFeedingInfoImpl implements IHttpService<Object> {
	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String params = context.parseRequestBodyAsJson();
		Map<String, Object> resultMap = new HashMap<>();
		JSONObject jsonObject = (JSONObject) JSONObject.parse(params);
		String itemSn = jsonObject.getString("item_sn");
		// 检查是否为空
		if (itemSn == null || itemSn.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "不能为空!");
			return Result.success(resultMap);
		}
		// 判断itemSn是否匹配正则表达式“^[^#]+#[^#]+#[^#]+#[^#]+$”
		String pattern = "^[^#]+#[^#]+#[^#]+#[^#]+$";
		if (itemSn.matches(pattern)) {
			resultMap = saveFeedingInfo(jsonObject);
//			resultMap.put("code", "1");
//			resultMap.put("msg", "投料保存成功！");
		}else if (itemSn.startsWith("FL")) {
			resultMap = onlineMoldInfo(jsonObject);
//			resultMap.put("code", "1");
//			resultMap.put("msg", "模具上线成功！");
		}
		else {
			resultMap.put("code", "2");
			resultMap.put("msg", "itemSn格式错误!");
		}

		return Result.success(resultMap);
	}

	private Map<String, Object> saveFeedingInfo(JSONObject jsonObject) {
		Map<String, Object> resultMap = new HashMap<>();
		String itemSn = jsonObject.getString("item_sn");
		String lotNo = jsonObject.getString("lot_no");
		String deviceNo = jsonObject.getString("device_no");

		// 检查设备号是否为空
		if (deviceNo == null || deviceNo.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","设备号不能为空");
			return resultMap;
		}
		deviceNo = "博之旺-"+deviceNo;

		if (lotNo == null || lotNo.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "批次号不能为空!");
			return resultMap;
		}

		List<Map<String, Object>> lotInfoList = getInfoByLotNo(lotNo);
		if (lotInfoList == null || lotInfoList.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "查询不到对应的批次信息!");
			return resultMap;
		}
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
		if (moBaseList == null || moBaseList.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "制令单编号不存在或已关结!");
			return resultMap;
		}

		// 制令单信息
		String modelId = moBaseList.get(0).get("model_id").toString();
		String areaId = moBaseList.get(0).get("area_id").toString();

		logger.info("[投料信息保存接口] 制令单信息 ------------------》" + itemSn);

		// 判读该sn是否在车间仓 itemSn
		String stockInfoSql = "SELECT item_code_id,item_lot,supplier_id,wh_id,district_id,storage_id,product_date,id,item_qty " +
				"FROM T_WMS_STOCK_INFO " +
				"WHERE item_sn = ? " +
				"AND  status = '2' " +
				"AND wh_id = 'c78a631625fe4906993cceb9c298c6a5' " +
				"AND district_id IS NOT NULL";
		List<Map<String, Object>> stockInfo = ServiceFacade.getDaoSupport().queryForMapList(stockInfoSql, new Object[]{ itemSn });
		if (stockInfo == null || stockInfo.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "该物料SN不在车间仓!");
			return resultMap;
		}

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

		if (coTechItem == null || coTechItem.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "该物料非管控物料！");
			return resultMap;
		}

		// 判断主料还是替代料
		String techItemCodeId =  coTechItem.get(0).get("item_code_id").toString();
		String itemType = "0";
		if (techItemCodeId.equals(replaceItemId)) {
			itemType = "1";
		}

		// 判断投料数量是否大于库存数量
		BigDecimal itemQty = getFeedingItemQty(itemSn,lotQty,moNo, feedingItemCodeId);
		BigDecimal stockItemQty =  new BigDecimal(stockInfo.get(0).get("item_qty").toString());
		if (itemQty.compareTo(BigDecimal.ZERO) == 0) {
			resultMap.put("code", "1");
			resultMap.put("msg", "重复投料！");
			return resultMap;
		}

		// 数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();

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
			saveZdjFeedingRecord(itemSn,deviceNo,lotNo,stockItemQty,itemQty);

			transactionManager.commit(transactionStatus);

		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			resultMap.put("code", "2");
			resultMap.put("msg", "扣料失败！");
			return resultMap;
		}
		resultMap.put("code", "1");
		resultMap.put("msg", "保存成功！");
		return resultMap;
	}

	/**模具上线
	 *
	 */
	private Map<String, Object> onlineMoldInfo(JSONObject jsonObject) {
		Map<String, Object> resultMap = new HashMap<>();
		String itemSn = jsonObject.getString("item_sn");
		String lotNo = jsonObject.getString("lot_no");
		String deviceNo = jsonObject.getString("device_no");

		// 检查设备号是否为空
		if (deviceNo == null || deviceNo.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","设备号不能为空");
			return resultMap;
		}
		deviceNo = "博之旺-"+deviceNo;

		if (lotNo == null || lotNo.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "批次号不能为空!");
			return resultMap;
		}

		List<Map<String, Object>> lotInfoList = getInfoByLotNo(lotNo);
		if (lotInfoList == null || lotInfoList.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "查询不到对应的批次信息!");
			return resultMap;
		}
		String moNo = lotInfoList.get(0).get("mo_number").toString();
		String groupId = lotInfoList.get(0).get("group_id").toString();
		String workStationId = lotInfoList.get(0).get("workstation_id").toString();

		// 查询工序信息
		List<Map<String, Object>> groupInfo = getGroupInfo(groupId);
		if (groupInfo == null || groupInfo.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "查询不到对应的工序信息!");
			return resultMap;
		}
		String groupName = groupInfo.get(0).get("group_name").toString();
		String groupCode = groupInfo.get(0).get("group_code").toString();

		ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
		//是否已存在上线模具
//		if(productWorkReportDaoImpl.getMoldIsOnLine(moNo,workStationId) > 0){
//			resultMap.put("code", "2");
//			resultMap.put("msg", "该工序已使用模具，如需更换模具请先下线!");
//			return resultMap;
//		}
		List<MjInfo> mjList = productWorkReportDaoImpl.getMoldListByNo(itemSn);
		if (mjList.isEmpty()){
			resultMap.put("code", "2");
			resultMap.put("msg", "模具信息不存在，请确认模具是否存在！");
			return resultMap;
		}
		if (!"2".equals(mjList.get(0).getStatus())){
			resultMap.put("code", "2");
			resultMap.put("msg", "模具状态不是：'在库'，不能上线！");
			return resultMap;
		}

		if(null == mjList.get(0).getLastLifeNum()) {
			mjList.get(0).setLastLifeNum(new BigDecimal("0"));
		}
		if (mjList.get(0).getLastLifeNum().intValue() <= 0){
			resultMap.put("code", "2");
			resultMap.put("msg", "模具寿命已消耗完毕不能再上线！");
			return resultMap;
		}

		//上线模具是否为绑定模具
		int count = productWorkReportDaoImpl.getIsProductModel(itemSn,moNo);
		if (count == 0){
			resultMap.put("code", "2");
			resultMap.put("msg", "该模具不是产品模具里配置的模具，请检查！");
			return resultMap;
		}

		List<CoMoldOnlin> list = productWorkReportDaoImpl.getMoldOnlineByNo(itemSn);
		if (!list.isEmpty()){
			resultMap.put("code", "2");
			resultMap.put("msg", "模具已在制令单："+list.get(0).getMoNumber()+"下的工序："+list.get(0).getGroupName()+"上线，请先下线再上线！");
			return resultMap;
		}

		// 数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;

		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			String res = saveMoldInfo(itemSn,moNo,workStationId,groupName,groupCode);

			// 保存自动机上模具记录
			saveZdjFeedingRecord(itemSn,deviceNo,lotNo,mjList.get(0).getLastLifeNum(),new BigDecimal("0"));

			transactionManager.commit(transactionStatus);

			resultMap.put("code", "1");
			resultMap.put("msg", res);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			resultMap.put("code", "2");
			resultMap.put("msg", "模具上线失败！");
			return resultMap;
		}

		return resultMap;
	}

	/**
	 * 根据批次号获取制令单信息
	 *
	 * @param lotNo
	 * @return
	 */
	public List<Map<String, Object>> getInfoByLotNo(String lotNo) {
		String sql = "SELECT wt.mo_number, cg.id group_id,ca.id workstation_id, wt.pro_qty\n" +
				"FROM t_wip_tracking wt\n" +
				"LEFT JOIN t_co_group cg ON cg.group_code = wt.group_code\n" +
				"LEFT JOIN t_co_area ca ON ca.group_code = cg.group_code\n" +
				"WHERE wt.pro_sn = ?\n" +
				"AND ca.parent_sn ='FK-QD-ZDJ01';";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{lotNo});

		return list;
	}

	/**
	 * 查询工序信息
	 *
	 * @param groupId
	 * @return
	 */
	public List<Map<String, Object>> getGroupInfo(String groupId) {
		String sql = "SELECT group_code,group_name FROM t_co_group WHERE id = ?;";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{groupId});

		return list;
	}
	/**
	 * 获取投料数量
	 *
	 * @param itemSn
	 * @param lotNo
	 * @return
	 */
	public BigDecimal getFeedingItemQty(String itemSn,Float lotQty,String moNo,String itemCodeId) {
		// 查询库存数量
		String sql = "SELECT item_qty\n" +
				"FROM T_WMS_STOCK_INFO\n" +
				"WHERE item_sn = ?;";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{itemSn});
		String itemQtyStr = list.get(0).get("item_qty").toString();
		if (itemQtyStr == null){
			itemQtyStr = "0";
		}
		Float itemQty = Float.parseFloat(itemQtyStr);

		// 获取物料编码，为itemSn以#分割的第一段
		String itemNo = itemSn.split("#")[0];

		sql = "SELECT TIS.CONTROL_QTY\n" +
				"FROM T_PM_MO_BASE mb\n" +
				"LEFT JOIN T_CO_TECH_ITEM ti ON mb.model_code_id = ti.model_code_id\n" +
				"LEFT JOIN T_CO_TECH_ITEM_SUB tis ON ti.id = tis.ti_id\n" +
				"LEFT JOIN T_CO_ITEM CI ON TIS.ITEM_CODE_ID = CI.ID\n" +
				"WHERE mb.mo_number = ? AND ci.item_code = ?";
		list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{moNo,itemNo});
		Float controlQty = Float.parseFloat(list.get(0).get("control_qty").toString());

//		// 已测试数量
//		sql = "SELECT COUNT(*) FROM t_sc_zdj_em WHERE lot_no = ? AND check_result = 'OK'";
//		int checkQty = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{lotNo});

		// 已投料数量
		sql = "SELECT sum(feed_qty) feed_qty\n" +
				"FROM t_sc_feeding_record_info\n" +
				"WHERE mo_number = ?\n" +
				"AND item_code_id = ?";
		int feedQty = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{moNo,itemCodeId});

		if (itemQty > (lotQty-feedQty)*controlQty){
			itemQty = (lotQty-feedQty)*controlQty;
		}

		return new BigDecimal(itemQty);
	}

	/**
	 * 保存模具上线信息
	 *
	 * @param moldNo
	 * @param moNumber
	 * @param workStationId
	 * @param groupName
	 * @param groupCode
	 * @return
	 */
	public String saveMoldInfo(String moldNo, String moNumber, String workStationId, String groupName,String groupCode) throws Exception {
		String res = "";

		CoMoldOnlin moldOnlin = new CoMoldOnlin();
		moldOnlin.setId(SyncBase.GetUUid());
		moldOnlin.setCreateTime(new Date());
		moldOnlin.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
		moldOnlin.setDataAuth("FA174AFF136D496A87B65443D22357E3");
		moldOnlin.setOnlinEmp("92cb9e0ea164219de0530c05a0bec331");
		moldOnlin.setDeptId("5f374e50f4b14de2b43227335901bbf2");
		moldOnlin.setOnlinTime(new Date());
		moldOnlin.setMoldNo(moldNo);
		moldOnlin.setMoNumber(moNumber);
		moldOnlin.setWorkstionId(workStationId);
		moldOnlin.setGroupName(groupName);
		moldOnlin.setGroupCode(groupCode);
		moldOnlin.setIsOnline("0");
		ServiceFacade.getDaoSupport().insert(moldOnlin);
		res = "模具上线成功!";

		return res;
	}

	/**
	 * 保存自动机上料记录
	 *
	 * @param itemSn
	 * @param deviceNo
	 * @param lotNo
	 * @param stockItemQty
	 * @param itemQty
	 */
	public void saveZdjFeedingRecord(String itemSn,String deviceNo,String lotNo,BigDecimal stockItemQty,BigDecimal itemQty) throws Exception {


		ScZdjFeedRecord scZdjFeedRecord = new ScZdjFeedRecord();

		scZdjFeedRecord.setId(SyncBase.GetUUid());
		scZdjFeedRecord.setCreateTime(new Date());
		scZdjFeedRecord.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
		scZdjFeedRecord.setDataAuth("FA174AFF136D496A87B65443D22357E3");
		scZdjFeedRecord.setDeptId("5f374e50f4b14de2b43227335901bbf2");
		scZdjFeedRecord.setDataVersion(new Long("0"));

		scZdjFeedRecord.setItemSn(itemSn);
		scZdjFeedRecord.setDeviceName(deviceNo);
		scZdjFeedRecord.setProSn(lotNo);
		scZdjFeedRecord.setFeedingQty(itemQty);
		scZdjFeedRecord.setItemRemainQty(stockItemQty);

		// 判断itemSn是否匹配正则表达式“^[^#]+#[^#]+#[^#]+#[^#]+$”
		String pattern = "^[^#]+#[^#]+#[^#]+#[^#]+$";
		if (itemSn.matches(pattern)) {
			String itemNo = itemSn.split("#")[0];
			scZdjFeedRecord.setItemCode(itemNo);
		}else {
			scZdjFeedRecord.setItemCode(itemSn);
		}

		if (stockItemQty.compareTo(itemQty) == 0 && itemSn.matches(pattern)){
			scZdjFeedRecord.setStatus("2");
		}else{
			scZdjFeedRecord.setStatus("1");
		}
		ServiceFacade.getDaoSupport().insert(scZdjFeedRecord);
	}
}
