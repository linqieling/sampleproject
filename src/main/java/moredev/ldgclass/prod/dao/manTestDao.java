package moredev.ldgclass.prod.dao;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.ldgclass.equipment.model.entity.ScZdjFeedRecord;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.suhclass.productclass.model.entity.ScFeedingRecordInfo;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;

import moredev.suhpack.SaveElectricalMeasurementImpl;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.*;
import java.text.SimpleDateFormat;


/**
 * @author 李帝光
 * 2025-09-22
 */

@Service
public class manTestDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(manTestDao.class);

    public Map<String, Object> myTest(UserPrincipal userPrincipal, Map<String, Object> map) {
        Map<String, Object> resMap = new HashMap<>();
        String man = map.get("qwe").toString();
        Map<String, Object> dataMap = new HashMap<>();
        if ("qaq".equals(man)){
            dataMap.put("lotNo","PC-20250923112031");
            dataMap.put("moNo","TEST_ZDJ_09101-03001");
            dataMap.put("groupCode","FK-QD-006");

            resMap = saveZdjChangeFeeding(dataMap);

        }else if ("ldg".equals(man)){
            resMap = saveYjStation("ok");
        }
        return resMap;
    }

    /**
     * 自动机换型上料
     * 2025-10-16
     * ldg
     */
    private  Map<String, Object> saveZdjChangeFeeding(Map<String, Object> dataMap){
        Map<String, Object> resMap = new HashMap<>();
        String moNo = dataMap.get("moNo").toString();
        String groupCode = dataMap.get("groupCode").toString();

        // 查询设备名称
        String sql = "SELECT dv.device_name\n" +
                "FROM t_pm_mo_base mb\n" +
                "LEFT JOIN t_pm_project_base pb ON pb.id = mb.project_id\n" +
                "LEFT JOIN t_co_device dv ON dv.id = pb.prod_device\n" +
                "WHERE mb.mo_number = ?";
        Map<String, Object> sqlMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] {moNo});
        if (sqlMap == null || sqlMap.isEmpty()) {
            resMap.put("code","2");
            resMap.put("msg","未查询到自动机设备名称！");
            return resMap;
        }
        String deviceName = sqlMap.get("device_name").toString();

        // 查询最新投料记录的制令单号和工序编码
        sql = "SELECT mo_number, group_code FROM t_sc_zdj_feed_record \n" +
                "WHERE device_name = ? AND status = '1' \n" +
                "AND data_auth = 'FA174AFF136D496A87B65443D22357E3'\n" +
                "ORDER BY create_time DESC  LIMIT 1 ";
        List<Map<String, Object>> Maplist = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceName});
        if (Maplist == null || Maplist.isEmpty()) {
            resMap.put("code","2");
            resMap.put("msg","未查询到自动机的上一个制令单号！");
            return resMap;
        }
        String lastMoNo = Maplist.get(0).get("mo_number") != null ? Maplist.get(0).get("mo_number").toString() : "";
        String lastGroupCode = Maplist.get(0).get("group_code") != null ? Maplist.get(0).get("group_code").toString() : "";

        // 判断制令单号和工序编码是否相同,相同不进行换型上料
        if (lastMoNo.equals(moNo) && lastGroupCode.equals(groupCode)){
            resMap.put("code","2");
            resMap.put("msg","当前制令单与上一个制令单相同，无需换型上料！");
            return resMap;
        }

        // 查询关键物料信息
        List<Map<String, Object>> techItemList = getTechItemInfo(moNo, groupCode);

        // 查询与上一个批次的相同物料
        List<Map<String, Object>> sameItemList = getSameItemInfo(deviceName,techItemList);

        // 下线自动机设备的所有物料
        sql = "UPDATE t_sc_zdj_feed_record SET status = '0' " +
                "WHERE device_name = ? AND status = '1' AND item_type = '0'" +
                "AND data_auth = 'FA174AFF136D496A87B65443D22357E3'";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{deviceName});

        // 上线相同物料
        String itemSn;
        for (Map<String, Object> map : sameItemList) {
            itemSn = map.get("item_sn").toString();
            saveZdjFeedingInfo(itemSn,deviceName,moNo,groupCode);
        }

        resMap.put("code","1");
        resMap.put("msg","换型上料成功！");
        return resMap;
    }

    /**
     * 上线物料
     * 2025-10-16
     * ldg
     */
    public Map<String, Object> saveZdjFeedingInfo(String itemSn, String deviceName,String moNo,String groupCode){
        Map<String, Object> resMap = new HashMap<>();

        // 查询制令单数量
        String sql = "SELECT plan_qty FROM t_pm_mo_base WHERE mo_number = ? LIMIT 1;";
        Map<String, Object> sqlMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] {moNo});
        if (sqlMap == null || sqlMap.isEmpty()) {
            resMap.put("code","2");
            resMap.put("msg","未查询到制令单信息！");
            return resMap;
        }
        Float lotQty = Float.parseFloat(sqlMap.get("plan_qty").toString());

        // 查询工序信息
        sql = "SELECT cg.id group_id, ca.id workstation_id\n" +
                "FROM t_co_group cg \n" +
                "LEFT JOIN t_co_area ca ON ca.group_code = cg.group_code\n" +
                "WHERE cg.group_code = ?\n" +
                "AND ca.parent_sn ='FK-QD-ZDJ01' LIMIT 1;";
        sqlMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] {groupCode});
        if (sqlMap == null || sqlMap.isEmpty()) {
            resMap.put("code","2");
            resMap.put("msg","未查询到工序信息！");
            return resMap;
        }
        String groupId = sqlMap.get("group_id").toString();
        String workStationId = sqlMap.get("workstation_id").toString();

        // 制令单详情
        String moBaseSql = "SELECT t.mo_number,t.area_id,t2.id as model_id,t3.item_code " +
                "FROM T_PM_MO_BASE t \n" +
                "LEFT JOIN T_CO_BOM t2 ON t2.id = t.model_code_id \n" +
                "LEFT JOIN T_CO_ITEM t3 ON t3.id = t2.item_code_id \n" +
                "WHERE t.mo_number = ? AND status = '2' LIMIT 1";
        List<Map<String, Object>> moBaseList = ServiceFacade.getDaoSupport().queryForMapList(moBaseSql, new Object[]{moNo});
        if (moBaseList == null || moBaseList.isEmpty()) {
            resMap.put("code", "2");
            resMap.put("msg", "制令单编号不存在或已关结!");
            return resMap;
        }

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
        if (stockInfo == null || stockInfo.isEmpty()) {
            resMap.put("code", "2");
            resMap.put("msg", "该物料SN不在车间仓!");
            return resMap;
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
            resMap.put("code", "2");
            resMap.put("msg", "该物料非管控物料！");
            return resMap;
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
//        if (itemQty.compareTo(BigDecimal.ZERO) == 0) {
//            resMap.put("code", "2");
//            resMap.put("msg", "重新投料！");
//            return resMap;
//        }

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
        saveZdjFeedingRecord(itemSn,deviceName,moNo,groupCode,stockItemQty,itemQty,"0");

        resMap.put("code", "1");
        resMap.put("msg", "上料成功！");
        return resMap;
    }

    /**
     * 计算投料数量
     * 2025-10-22
     * ldg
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
     * 查询相同物料信息
     * 2025-10-16
     * ldg
     */
    public List<Map<String, Object>> getSameItemInfo(String deviceName, List<Map<String, Object>> techItemList){
        // 获取物料编码
        List<String> itemCodeList = new ArrayList<>();
        for (Map<String, Object> map : techItemList) {
            itemCodeList.add("'" + (String) map.get("item_code") + "'");
        }
        // 转换为字符串
        String itemCodeStr = String.join(",", itemCodeList);
        String sql = "SELECT item_sn FROM t_sc_zdj_feed_record " +
                "WHERE device_name = ? AND item_code IN (" + itemCodeStr + ") AND status = '1'";

        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceName});
        return list;
    }

    /**
     * 查询关键物料信息
     * 2025-10-16
     * ldg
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
                "AND ci.data_auth =  'FA174AFF136D496A87B65443D22357E3'" +
                "GROUP BY CI.ITEM_CODE, CI.ITEM_NAME, mb.plan_qty, TIS.CONTROL_QTY;\t";
        list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{moNo,groupCode});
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
     * 自动机投料记录保存
     * 2025-10-16
     */
    private void saveZdjFeedingRecord(String itemSn,String deviceName,String moNo,String groupCode,BigDecimal stockItemQty,BigDecimal itemQty, String itemType){
        ScZdjFeedRecord scZdjFeedRecord = new ScZdjFeedRecord();

        scZdjFeedRecord.setId(SyncBase.GetUUid());
        scZdjFeedRecord.setCreateTime(new Date());
        scZdjFeedRecord.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
        scZdjFeedRecord.setDataAuth("FA174AFF136D496A87B65443D22357E3");
        scZdjFeedRecord.setDeptId("5f374e50f4b14de2b43227335901bbf2");
        scZdjFeedRecord.setDataVersion(new Long("0"));

        scZdjFeedRecord.setItemSn(itemSn);
        scZdjFeedRecord.setDeviceName(deviceName);
        scZdjFeedRecord.setMoNumber(moNo);
        scZdjFeedRecord.setGroupCode(groupCode);
        scZdjFeedRecord.setFeedingQty(itemQty);
        scZdjFeedRecord.setItemRemainQty(stockItemQty);
        scZdjFeedRecord.setItemType(itemType);

        // 判断itemType是否等于‘0’
        String itemCode;
        if (itemType.equals("0")){
            itemCode = itemSn.split("#")[0];
        }else {
            itemCode = itemSn;
        }
        scZdjFeedRecord.setItemCode(itemCode);

        if (stockItemQty.compareTo(itemQty) == 0 && itemType.equals("0")){
            scZdjFeedRecord.setStatus("2");
        }else{
            scZdjFeedRecord.setStatus("1");
        }
        // 下线自动机的相同物料
        String sql = "UPDATE t_sc_zdj_feed_record SET status = '0' " +
                "WHERE device_name = ? AND status = '1' AND item_code = ?" +
                "AND data_auth = 'FA174AFF136D496A87B65443D22357E3'";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{deviceName, itemCode});

        ServiceFacade.getDaoSupport().insert(scZdjFeedRecord);
    }


    /**
     * 永捷电测过站
     * 2025-09-23
     */
    private Map<String, Object> saveYjStation(String man) {
        Map<String, Object> res = new HashMap<>();
        String testBatchNo = "PC-20250910112321";
        String testResult = man;

        String groupCode = "FK-QD-015";
        String sql = "SELECT tl.pro_sn, tl.mo_id, mb.mo_number, mb.model_code_id, trg.id group_id, ca.id area_id, dcl.pro_sn dc_lot\n" +
                "FROM t_wip_tracking_lot tl \n" +
                "LEFT JOIN t_pm_mo_base mb ON mb.id = tl.mo_id \n" +
                "LEFT JOIN t_co_technics_route_group trg ON trg.tech_id = mb.tech_id\n" +
                "LEFT JOIN t_co_area ca ON ca.parent_id = mb.area_id AND ca.group_code = trg.group_code\n" +
                "LEFT JOIN t_wip_tracking_lot dcl ON dcl.mo_id = mb.id AND dcl.group_id = trg.id\n" +
                "WHERE tl.pro_sn = ?\n" +
                "AND trg.group_code = ?\n" +
                "ORDER BY dcl.create_time DESC LIMIT 1";
        Map<String, Object> resMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{ testBatchNo, groupCode });

        String moId = resMap.get("mo_id").toString();
        String moNumber = resMap.get("mo_number").toString();
        String groupId = resMap.get("group_id").toString();
        String areaId = resMap.get("area_id").toString();
        String dcLot = resMap.get("dc_lot") == null ? "" : resMap.get("dc_lot").toString();

        if (dcLot.isEmpty()) {
            // 电测批次为空，则就行报工
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String pcSn = "PC-" + sdf.format(new Date());
            WipTrackingLot lot = new WipTrackingLot();
            lot.setMoId(moId);
            lot.setGroupId(groupId);
            lot.setWorkStationId(areaId);
            lot.setProSn(pcSn);
            lot.setReportUser("92cb9e0ea164219de0530c05a0bec331");
            if (testResult.equals("ng")){
                lot.setErrorCode("dc");
                lot.setErrorName("电测不良");
                lot.setNgQty(new BigDecimal("1"));
                lot.setOkQty(new BigDecimal("0"));
            }else {
                lot.setOkQty(new BigDecimal("1"));
            }
            SaveElectricalMeasurementImpl saveElectricalMeasurementImpl = new SaveElectricalMeasurementImpl();

            return saveElectricalMeasurementImpl.saveTrackingLot(lot);
        }else {
            if (testResult.equals("ok")){
                Map<String, Object> resQtyCheck = checkLotQty(resMap);
                // code不等于1，则返回错误信息
                if (!resQtyCheck.get("code").equals("1")){
                    return resQtyCheck;
                }
            }
            return updateLotQty(moNumber, moId, dcLot, testResult, groupCode);
        }
    }

    private Map<String, Object> checkLotQty(Map<String, Object> resMap) {
        Map<String, Object> res = new HashMap<>();
        String moId = resMap.get("mo_id").toString();
        String groupId = resMap.get("group_id").toString();
        String workStationId = resMap.get("area_id").toString();
        ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
        String dataAuth = "FA174AFF136D496A87B65443D22357E3";
        // 非投入站 后道工序报工需要校验总数量不能超过前道工序报工良品总数量
        Map<String, Object> groupMap = productWorkReportDaoImpl.getGroupInfo(moId,
                groupId, dataAuth, workStationId);
        String isInput;
        if (groupMap != null) {
            isInput = groupMap.get("START_FLAG") != null ? groupMap.get("START_FLAG").toString() : "";
        }else {
            res.put("code","-1");
            res.put("msg","所选工作中心不属于当前制令单线别");
            return res;
        }
        // 获取当前工序已过站数量
        BigDecimal scQtyTotal = new BigDecimal(0);
        Map<String, Object> sMap;
        String sql = "SELECT SUM(T.PRO_QTY) PASS_QTY\n" +
                "  FROM T_WIP_DETAIL T\n" +
                "  LEFT JOIN T_WIP_TRACKING T8\n" +
                "    ON T.PRO_SN = T8.PRO_SN\n" +
                "   AND T8.DATA_AUTH = T.DATA_AUTH\n" +
                "  LEFT JOIN T_PM_MO_BASE T2\n" +
                "    ON T8.MO_NUMBER = T2.MO_NUMBER\n" +
                "   AND T.DATA_AUTH = T2.DATA_AUTH\n" +
                " WHERE T2.ID = ?\n" +
                "   AND T.GROUP_ID = ?\n" +
                "   AND T.DATA_AUTH = ?";
        sMap  = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { moId, groupId, dataAuth });
        if (sMap != null && !sMap.isEmpty()) {
            scQtyTotal = null == sMap.get("PASS_QTY") ? new BigDecimal(0)
                    : new BigDecimal(sMap.get("PASS_QTY").toString());
        }
        scQtyTotal = scQtyTotal.add(new BigDecimal(1));
        if (!"Y".equals(isInput)) {
            BigDecimal lastOkQtyTotal = new BigDecimal(0);
            sMap = productWorkReportDaoImpl.getlastOkQtyTotal(moId, groupId, dataAuth);
            if (sMap != null && !sMap.isEmpty()) {
                lastOkQtyTotal = null == sMap.get("TOTAL_QTY") ? new BigDecimal(0)
                        : new BigDecimal(sMap.get("TOTAL_QTY").toString());
            }
            BigDecimal tempNum = lastOkQtyTotal.subtract(scQtyTotal);
            if (tempNum.compareTo(new BigDecimal(0)) == -1) {
                res.put("code","-1");
                res.put("msg","当前工序过站数之和大于上一工序良品数之和!"+lastOkQtyTotal+"//"+scQtyTotal);
                return res;
            }
            res.put("msg",lastOkQtyTotal+"//"+scQtyTotal);
        } else {
            // 投入站校验投入数是否大于制令单计划数
            // 获取制令单计划数
            BigDecimal moPlanQty = new BigDecimal(0);
            sMap = productWorkReportDaoImpl.getMoPlanQty(moId, dataAuth);
            if (sMap != null && !sMap.isEmpty()) {
                moPlanQty = null == sMap.get("PLAN_QTY") ? new BigDecimal(0)
                        : new BigDecimal(sMap.get("PLAN_QTY").toString());
            }
            BigDecimal tempNum = moPlanQty.subtract(scQtyTotal);
            if (tempNum.compareTo(new BigDecimal(0)) == -1) {
                res.put("code","-1");
                res.put("msg","投入数大于制令单计划数!"+moPlanQty+"//"+scQtyTotal);
                return res;
            }
            res.put("msg",moPlanQty+"//"+scQtyTotal);
        }
        res.put("code","1");
        return res;
    }

    private Map<String, Object> updateLotQty(String moNumber, String moId, String Lot, String testResult, String groupCode) {
        String sql;
        Map<String, Object> res = new HashMap<>();

        // 数据库事务
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        try {
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction();
            // 存在电测批次，则更新批次数量
            String testResult1;
            if (testResult.equals("ok")){
                testResult1 = "pro";
            }else {
                testResult1 = "ng";
            }
            sql = "UPDATE t_wip_tracking\n" +
                    "SET " + testResult1 + "_qty = " + testResult1 + "_qty + 1\n" +
                    "WHERE mo_number = ?\n" +
                    "AND pro_sn = ?";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ moNumber, Lot });

            sql = "UPDATE t_wip_tracking_lot\n" +
                    "SET " + testResult + "_qty = " + testResult + "_qty + 1\n" +
                    "WHERE mo_id = ?\n" +
                    "AND pro_sn = ?";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ moId, Lot });

            sql = "UPDATE t_wip_detail\n" +
                    "SET " + testResult1 + "_qty = " + testResult1 + "_qty + 1\n" +
                    "WHERE mo_number = ?\n" +
                    "AND pro_sn = ?";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ moNumber, Lot });

            sql = "SELECT id\n" +
                    "FROM t_mid_group_statistic\n" +
                    "WHERE mo_number = ?\n" +
                    "AND group_code = ?\n" +
                    "ORDER BY begin_time DESC LIMIT 1";
            Map<String, Object> resMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{ moNumber, groupCode });
            String gsId = resMap.get("id").toString();

            sql = "UPDATE t_mid_group_statistic\n" +
                    "SET " + testResult + "_qty = " + testResult + "_qty + 1\n" +
                    "WHERE id = ?";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ gsId });
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            LOGGER.info(e.getMessage());
            res.put("code", "-1");
            res.put("msg", "保存出现异常，请联系MES人员！");
            transactionManager.rollback(transactionStatus);
            return res;
        }
        res.put("code", "1");
        res.put("testResult", testResult);
        return res;
    }

}


