package moredev.ldgclass.prod.dao;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.ldgclass.equipment.model.entity.ScZdjFeedRecord;
import moredev.mjlife.mjinfo.model.entity.MjInfo;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.suhclass.equipment.model.entity.CoMoldOnlin;
import moredev.suhclass.productclass.model.entity.ScFeedingRecordInfo;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.*;

/**
 *
 * @author 李帝光
 * 2025-09-16
 */

@Service
public class ProdInfoDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(AndonInfoDao.class);
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    // 获取制令单号
    public Map<String, Object> getMoByLotNo(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        String lotNo = String.valueOf(map.get("productSn"));
        String sql = "SELECT mo_number FROM t_wip_tracking WHERE pro_sn = ?";
        String moNumber = (String) daoSupport.queryForObject(sql, new Object[]{lotNo}, String.class);

        Map<String, Object> resMap = new HashMap<String, Object>();
        resMap.put("moNumber", moNumber);
        return resMap;
    }

    // 获取设备名称
    public Map<String, Object> getDeviceByMo(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        String moId = String.valueOf(map.get("moNumberId"));
        String sql = "SELECT dv.device_name\n" +
                "FROM t_pm_mo_base mb\n" +
                "LEFT JOIN t_pm_project_base pb ON pb.id = mb.project_id\n" +
                "LEFT JOIN t_co_device dv ON dv.id = pb.prod_device\n" +
                "WHERE mb.id = ?";
        String deviceName = (String) daoSupport.queryForObject(sql, new Object[]{moId}, String.class);

        Map<String, Object> resMap = new HashMap<String, Object>();
        resMap.put("deviceName", deviceName);
        return resMap;
    }

    // 修改工单设备
    public Map<String, Object> updateProjectDevice(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();

        String moId = String.valueOf(map.get("moNumberId"));
        String deviceId = String.valueOf(map.get("deviceId"));

        // 查询工单号
        String sql = "SELECT project_id FROM t_pm_mo_base WHERE id = ?";
        String projectId = (String) daoSupport.queryForObject(sql, new Object[]{moId}, String.class);

        if (projectId == null) {
            resMap.put("code", 2);
            resMap.put("msg", "更新错误，工单号查询失败！");
            return resMap;
        }

//        sql = "SELECT zi.method_no \n" +
//                "FROM t_pm_mo_base mb\n" +
//                "LEFT JOIN t_pm_project_base pb ON mb.project_id = pb.id\n" +
//                "LEFT JOIN t_sc_zdjmethod_item_relation zi ON zi.prod_device = ? AND zi.item_bom = pb.model_code_id\n" +
//                "WHERE mb.id = ?\n" +
//                "ORDER BY zi.edit_time DESC LIMIT 1";
//        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceId, moId});
//
//        if (list.get(0).get("method_no") == null) {
//            resMap.put("code","2");
//            resMap.put("msg","更新错误，该自动机未维护物料配方");
//            return resMap;
//        }

        sql = "UPDATE t_pm_project_base SET prod_device = ? WHERE id = ?";
        daoSupport.executeSQL(sql, new Object[]{deviceId, projectId});
        resMap.put("code", 1);
        resMap.put("msg", "更新成功！");
        return resMap;
    }

    // 模具下线
    public Map<String, Object> offlineMold(Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();

        String id = map.get("id").toString();
        String sql = "update t_co_mold_onlin set is_online = '1', offline_time = ? where id = ? ";
        daoSupport.executeSQL(sql, new Object[] { new Date(), id });

        sql = "SELECT mold_no FROM t_co_mold_onlin WHERE id = ?";
        String moldNo = (String) daoSupport.queryForObject(sql, new Object[]{id}, String.class);

        // 下线自动机投料记录
        sql = "UPDATE t_sc_zdj_feed_record SET status = '0' " +
                "WHERE status = '1' AND item_code = ?" +
                "AND data_auth = 'FA174AFF136D496A87B65443D22357E3'";
        daoSupport.executeSQL(sql, new Object[] { moldNo });

        resMap.put("code", 1);
        resMap.put("msg", "模具下线成功！");
        return resMap;
    }

    public void offlineMoldBySn(String moldSn) {
        String sql = "update t_co_mold_onlin set is_online = '1', offline_time = ? where mold_no = ? and is_online = '0' ";
        daoSupport.executeSQL(sql, new Object[] { new Date(), moldSn });
        // 下线自动机投料记录

        sql = "UPDATE t_sc_zdj_feed_record SET status = '0' " +
                "WHERE status = '1' AND item_code = ?" +
                "AND data_auth = 'FA174AFF136D496A87B65443D22357E3'";
        daoSupport.executeSQL(sql, new Object[] { moldSn });
    }

    // 投料和上线模具
    public Map<String, Object> saveFeedingAndMold(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();

        String itemSn = String.valueOf(map.get("itemSn"));
        if (itemSn.contains("#")) {
            resMap = saveFeeding(userPrincipal, map);
        }else {
            resMap = onlineMold(userPrincipal, map);
        }
        return resMap;
    }

    // 自动机换型上料
    public Map<String, Object> saveZdjChangeFeeding(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<>();
        String moId = map.get("moNumberId").toString();
        String groupId = map.get("groupId").toString();
        String deviceName = map.get("deviceName").toString();

        // 查询制令单号
        String sql = "SELECT mb.mo_number, cb.cb_item_code item_code\n" +
                "\tFROM t_pm_mo_base mb \n" +
                "\tLEFT JOIN t_pm_project_base pb ON pb.id = mb.project_id\n" +
                "\tLEFT JOIN t_co_bom cb on pb.model_code_id = cb.id\n" +
                "\tWHERE mb.id = ?\n" +
                "\tAND mb.status = '2' LIMIT 1";
        Map<String, Object> sqlMap = daoSupport.queryForMap(sql, new Object[]{moId});
        String moNo = sqlMap.get("mo_number").toString();
        String itemCode = sqlMap.get("item_code").toString();
        if (moNo == null) {
            resMap.put("code","2");
            resMap.put("msg","未查询到制令单号！");
            return resMap;
        }

        // 查询最新投料记录的制令单号和工序编码
        sql = "SELECT mo_number, group_id FROM t_sc_zdj_feed_record \n" +
                "WHERE device_name = ? AND status = '1' \n" +
                "AND data_auth = 'FA174AFF136D496A87B65443D22357E3'\n" +
                "ORDER BY create_time DESC  LIMIT 1 ";
        List<Map<String, Object>> Maplist = daoSupport.queryForMapList(sql, new Object[]{deviceName});
        if (Maplist == null || Maplist.isEmpty()) {
            resMap.put("code","2");
            resMap.put("msg","未查询到自动机的上一个制令单号！");
            return resMap;
        }

        String lastMoNo = Maplist.get(0).get("mo_number") != null ? Maplist.get(0).get("mo_number").toString() : "";
        String lastGroupId = Maplist.get(0).get("group_id") != null ? Maplist.get(0).get("group_id").toString() : "";

        // 判断制令单号和工序编码是否相同,相同不进行换型上料
        if (lastMoNo.equals(moNo) && lastGroupId.equals(groupId)){
            resMap.put("code","2");
            resMap.put("msg","当前制令单与上一个制令单相同，无需换型上料！");
            return resMap;
        }

        // 查询关键物料
        sql = "SELECT \n" +
                "    CI.ITEM_CODE,\n" +
                "    CI.ITEM_NAME,\n" +
                "    mb.plan_qty * TIS.CONTROL_QTY AS item_qty\n" +
                "FROM T_PM_MO_BASE mb\n" +
                "LEFT JOIN T_CO_TECH_ITEM ti ON mb.model_code_id = ti.model_code_id\n" +
                "LEFT JOIN T_CO_TECH_ITEM_SUB tis ON ti.id = tis.ti_id\n" +
                "LEFT JOIN T_CO_ITEM CI ON TIS.ITEM_CODE_ID = CI.ID\n" +
                "LEFT JOIN T_CO_GROUP CG ON cg.id = ti.group_id\n" +
                "WHERE mb.mo_number = ? AND cg.id = ?\n" +
                "AND ci.data_auth =  'FA174AFF136D496A87B65443D22357E3'" +
                "GROUP BY CI.ITEM_CODE, CI.ITEM_NAME, mb.plan_qty, TIS.CONTROL_QTY;\t";

        List<Map<String, Object>> techItemList = daoSupport.queryForMapList(sql, new Object[]{moNo, groupId});
        if (techItemList == null || techItemList.isEmpty()) {
            resMap.put("code","2");
            resMap.put("msg","未查询到关键物料信息！");
            return resMap;
        }

        // 查询模具
        sql = "SELECT pms.mold_item_code item_code, ci.item_name, 0 item_qty\n" +
                "FROM t_co_product_mold pm\n" +
                "LEFT JOIN t_co_product_mold_sub pms ON pms.pm_id = pm.id\n" +
                "LEFT JOIN t_co_item ci ON ci.item_code = pms.mold_item_code\n" +
                "LEFT JOIN t_mj_info mi ON mi.item_ids = ci.id\n" +
                "WHERE pm.item_code = ?\n" +
                "AND mi.last_life_num > 0";
        List<Map<String, Object>> moldList = daoSupport.queryForMapList(sql, new Object[]{itemCode});
        if (moldList != null && !moldList.isEmpty()) {
            techItemList.addAll(moldList);
            // 下线模具
            for (Map<String, Object> map1 : moldList) {
                sql = "update t_co_mold_onlin set is_online = '1', offline_time = ? where mold_no = ? and is_online = '0' ";
                daoSupport.executeSQL(sql, new Object[] { new Date(), map1.get("item_code").toString() });
            }
        }

        // 查询与上一个批次的相同物料
        List<String> itemCodeList = new ArrayList<>();
        for (Map<String, Object> map1 : techItemList) {
            itemCodeList.add("'" + (String) map1.get("item_code") + "'");
        }
        String itemCodeStr = String.join(",", itemCodeList);
        sql = "SELECT item_sn FROM t_sc_zdj_feed_record " +
                "WHERE device_name = ? AND item_code IN (" + itemCodeStr + ") AND status = '1'";
        LOGGER.info(sql);
        List<Map<String, Object>> sameItemList = daoSupport.queryForMapList(sql, new Object[]{deviceName});

        // 下线自动机设备的所有物料
        sql = "UPDATE t_sc_zdj_feed_record SET status = '0' " +
                "WHERE device_name = ? AND status = '1' AND item_type = '0'" +
                "AND data_auth = 'FA174AFF136D496A87B65443D22357E3'";
        daoSupport.executeSQL(sql, new Object[]{deviceName});

        // 上线相同物料
        String itemSn;
        for (Map<String, Object> map1 : sameItemList) {
            itemSn = map1.get("item_sn").toString();
            map.put("itemSn", itemSn);
            if (itemSn.contains("#")) {
                resMap = saveFeeding(userPrincipal, map);
            }else {
                resMap = onlineMold(userPrincipal, map);
            }
        }

        resMap.put("code","1");
        resMap.put("msg","换型上料成功！");
        return resMap;
    }



    // 投料
    public Map<String, Object> saveFeeding(UserPrincipal userPrincipal, Map<String, Object> map) {
        Map<String, Object> resMap = new HashMap<String, Object>();

        String itemSn = String.valueOf(map.get("itemSn"));
        String moId = String.valueOf(map.get("moNumberId"));
        String deviceName = String.valueOf(map.get("deviceName"));
        String workStationId = String.valueOf(map.get("workStationId"));
        String groupId = String.valueOf(map.get("groupId"));

        // 检查工作站是否存在
        if (workStationId == "null" || workStationId.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "工作站不能为空！");
            return resMap;
        }

        // 检查工序是否存在
        if (groupId == "null" || groupId.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "工序不能为空！");
            return resMap;
        }

        // 检查设备是否存在
        if (deviceName == "null" || deviceName.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "自动机不能为空！");
            return resMap;
        }

        // 检查制令单ID
        if (moId == "null" || moId.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "制令单不能为空！");
            return resMap;
        }

        String sql = "SELECT t.mo_number, t.area_id, t.plan_qty, t2.id as model_id \n" +
                "FROM T_PM_MO_BASE t \n" +
                "LEFT JOIN T_CO_BOM t2 ON t2.id = t.model_code_id \n" +
                "WHERE t.id = ? AND status = '2' LIMIT 1";
        List<Map<String, Object>> sqlMapList = daoSupport.queryForMapList(sql, new Object[]{moId});
        if (sqlMapList == null || sqlMapList.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "制令单编号不存在或已关结！");
            return resMap;
        }

        // 制令单信息
        String modelId = sqlMapList.get(0).get("model_id").toString();
        String areaId = sqlMapList.get(0).get("area_id").toString();
        String moNumber = sqlMapList.get(0).get("mo_number").toString();
        Float planQty = Float.parseFloat(sqlMapList.get(0).get("plan_qty").toString());

        // 判读该sn是否在车间仓 itemSn
        sql = "SELECT item_code_id,item_lot,supplier_id,wh_id,district_id,storage_id,product_date,id,item_qty " +
                "FROM T_WMS_STOCK_INFO " +
                "WHERE item_sn = ? " +
                "AND  status = '2' " +
                "AND wh_id = 'c78a631625fe4906993cceb9c298c6a5' " +
                "AND district_id IS NOT NULL";
        sqlMapList = daoSupport.queryForMapList(sql, new Object[]{ itemSn });
        if (sqlMapList == null || sqlMapList.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "该物料SN不在车间仓！");
            return resMap;
        }

        // 上料料号
        Map<String, Object> stockMap = sqlMapList.get(0);
        String feedingItemCodeId = stockMap.get("item_code_id") != null ? stockMap.get("item_code_id").toString() : "";
        String itemLot = stockMap.get("item_lot") != null ? stockMap.get("item_lot").toString() : "";
        String supplierId = stockMap.get("supplier_id") != null ? stockMap.get("supplier_id").toString() : "";
        String whId = stockMap.get("wh_id") != null ? stockMap.get("wh_id").toString() : "";
        String districtId = stockMap.get("district_id") != null ? stockMap.get("district_id").toString() : "";
        String storageId = stockMap.get("storage_id") != null ? stockMap.get("storage_id").toString() : "";
        Date productDate = stockMap.get("product_date") instanceof Date ? (Date) stockMap.get("product_date") : null;
        String stockId = stockMap.get("id") != null ? stockMap.get("id").toString() : "";
        BigDecimal stockItemQty =  new BigDecimal(stockMap.get("item_qty").toString());


        // 假设当前是替代料，获取主料ID
        sql = "SELECT main_item_id FROM T_CO_ITEM_REPLACE  " +
                "WHERE replace_item_id = ?";
        sqlMapList = daoSupport.queryForMapList(sql, new Object[]{ feedingItemCodeId });
        String replaceItemId = "";
        if (sqlMapList != null && !sqlMapList.isEmpty()) {
            replaceItemId = sqlMapList.get(0).get("main_item_id").toString();
        }

        // 判断该sn是否是当前工序管控物料或者替代料
        sql = "SELECT t2.item_code_id FROM T_CO_TECH_ITEM t " +
                "LEFT JOIN T_CO_TECH_ITEM_SUB t2 ON t2.ti_id = t.id " +
                "WHERE t.group_id = ? AND t.model_code_id = ? " +
                "AND (t2.item_code_id = ? OR t2.item_code_id = ?)";
        sqlMapList = daoSupport.queryForMapList(sql, new Object[]{ groupId, modelId, feedingItemCodeId,  replaceItemId});

        if (sqlMapList == null || sqlMapList.isEmpty()) {
            resMap.put("code", "2");
            resMap.put("msg", "该物料非管控物料！");
            return resMap;
        }

        // 判断主料还是替代料
        String techItemCodeId =  sqlMapList.get(0).get("item_code_id").toString();
        String itemType = "0";
        if (techItemCodeId.equals(replaceItemId)) {
            itemType = "1";
        }

        // 判断投料数量是否大于库存数量
        BigDecimal itemQty = getFeedingItemQty(itemSn,planQty,moNumber, feedingItemCodeId);
//        if (itemQty.compareTo(BigDecimal.ZERO) == 0) {
//            resultMap.put("code", "1");
//            resultMap.put("msg", "重复投料！");
//            return resultMap;
//        }

        //保存上料信息
        ScFeedingRecordInfo feedingRecordInfo = new ScFeedingRecordInfo();
        feedingRecordInfo.setId(SyncBase.GetUUid());
        feedingRecordInfo.setCreateTime(new Date());
        feedingRecordInfo.setCreateUser(userPrincipal.getUserId());
        feedingRecordInfo.setDataAuth("FA174AFF136D496A87B65443D22357E3");
        feedingRecordInfo.setDeptId("5f374e50f4b14de2b43227335901bbf2");
        feedingRecordInfo.setMoNumber(moNumber);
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
        saveZdjFeedingRecord(itemSn,deviceName,moNumber,groupId,stockItemQty,itemQty,"0",userPrincipal.getUserId());

        resMap.put("code", 1);
        resMap.put("msg", "扣料成功！");
        return resMap;
    }

    // 模具上线
    public Map<String, Object> onlineMold(UserPrincipal userPrincipal, Map<String, Object> map) {
        Map<String, Object> resMap = new HashMap<String, Object>();

        String itemSn = String.valueOf(map.get("itemSn"));
        String moId = String.valueOf(map.get("moNumberId"));
        String deviceName = String.valueOf(map.get("deviceName"));
        String workStationId = String.valueOf(map.get("workStationId"));
        String groupId = String.valueOf(map.get("groupId"));

        // 检查工作站是否存在
        if (workStationId == "null" || workStationId.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "工作站不能为空！");
            return resMap;
        }

        // 检查工序是否存在
        if (groupId == "null" || groupId.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "工序不能为空！");
            return resMap;
        }

        // 检查设备是否存在
        if (deviceName == "null" || deviceName.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "自动机不能为空！");
            return resMap;
        }

        // 检查制令单ID
        if (moId == "null" || moId.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "制令单不能为空！");
            return resMap;
        }

        // 制令单信息
        String sql = "SELECT mo_number FROM T_PM_MO_BASE WHERE id = ? AND status = '2' LIMIT 1";
        List<Map<String, Object>> sqlMapList = daoSupport.queryForMapList(sql, new Object[]{moId});
        if (sqlMapList == null || sqlMapList.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "制令单编号不存在或已关结！");
            return resMap;
        }
        String moNumber = sqlMapList.get(0).get("mo_number").toString();

        // 工序信息
        sql = "SELECT group_code,group_name FROM t_co_group WHERE id = ?;";
        List<Map<String, Object>> groupMapList = daoSupport.queryForMapList(sql, new Object[]{groupId});
        if (groupMapList == null || groupMapList.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "工序查询失败！");
            return resMap;
        }
        String groupCode = groupMapList.get(0).get("group_code").toString();
        String groupName = groupMapList.get(0).get("group_name").toString();

        ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
        //是否已存在上线模具
		if(productWorkReportDaoImpl.getMoldIsOnLine(moNumber,workStationId) > 0){
			resMap.put("code", "2");
			resMap.put("msg", "该工序已使用模具，如需更换模具请先下线!");
			return resMap;
		}

        List<MjInfo> mjList = productWorkReportDaoImpl.getMoldListByNo(itemSn);
        if (mjList.isEmpty()){
            resMap.put("code", "2");
            resMap.put("msg", "模具信息不存在，请确认模具是否存在！");
            return resMap;
        }
        if (!"2".equals(mjList.get(0).getStatus())){
            resMap.put("code", "2");
            resMap.put("msg", "模具状态不是：'在库'，不能上线！");
            return resMap;
        }

        if(null == mjList.get(0).getLastLifeNum()) {
            mjList.get(0).setLastLifeNum(new BigDecimal("0"));
        }
        if (mjList.get(0).getLastLifeNum().intValue() <= 0){
            resMap.put("code", "2");
            resMap.put("msg", "模具寿命已消耗完毕不能再上线！");
            return resMap;
        }

        //上线模具是否为绑定模具
        int count = productWorkReportDaoImpl.getIsProductModel(itemSn,moNumber);
        if (count == 0){
            resMap.put("code", "2");
            resMap.put("msg", "该模具不是产品模具里配置的模具，请检查！");
            return resMap;
        }

        List<CoMoldOnlin> list = productWorkReportDaoImpl.getMoldOnlineByNo(itemSn);
        if (!list.isEmpty()){
//            resMap.put("code", "2");
//            resMap.put("msg", "模具已在制令单："+list.get(0).getMoNumber()+"下的工序："+list.get(0).getGroupName()+"上线，请先下线再上线！");
//            return resMap;

            // 下线上一个制令单的模具
            offlineMoldBySn(itemSn);
        }

        CoMoldOnlin moldOnlin = new CoMoldOnlin();
        moldOnlin.setId(SyncBase.GetUUid());
        moldOnlin.setCreateTime(new Date());
        moldOnlin.setCreateUser(userPrincipal.getUserId());
        moldOnlin.setDataAuth("FA174AFF136D496A87B65443D22357E3");
        moldOnlin.setOnlinEmp(userPrincipal.getUserId());
        moldOnlin.setDeptId("5f374e50f4b14de2b43227335901bbf2");
        moldOnlin.setOnlinTime(new Date());
        moldOnlin.setMoldNo(itemSn);
        moldOnlin.setMoNumber(moNumber);
        moldOnlin.setWorkstionId(workStationId);
        moldOnlin.setGroupName(groupName);
        moldOnlin.setGroupCode(groupCode);
        moldOnlin.setIsOnline("0");
        ServiceFacade.getDaoSupport().insert(moldOnlin);

        saveZdjFeedingRecord(itemSn,deviceName,moNumber,groupId,mjList.get(0).getLastLifeNum(),new BigDecimal("0"),"1",userPrincipal.getUserId());

        resMap.put("code", 1);
        resMap.put("msg", "模具上线成功！");
        return resMap;
    }

    // 自动机换型上料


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
     * 自动机投料记录保存
     * 2025-11-12
     */
    private void saveZdjFeedingRecord(String itemSn,String deviceName,String moNo,String groupId,BigDecimal stockItemQty,BigDecimal itemQty, String itemType,String userId){
        ScZdjFeedRecord scZdjFeedRecord = new ScZdjFeedRecord();

        scZdjFeedRecord.setId(SyncBase.GetUUid());
        scZdjFeedRecord.setCreateTime(new Date());
        scZdjFeedRecord.setCreateUser(userId);
        scZdjFeedRecord.setDataAuth("FA174AFF136D496A87B65443D22357E3");
        scZdjFeedRecord.setDeptId("5f374e50f4b14de2b43227335901bbf2");
        scZdjFeedRecord.setDataVersion(new Long("0"));

        scZdjFeedRecord.setItemSn(itemSn);
        scZdjFeedRecord.setDeviceName(deviceName);
        scZdjFeedRecord.setMoNumber(moNo);
        scZdjFeedRecord.setGroupId(groupId);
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

    // 查询自动机是否存在物料配方
    public Map<String, Object> checkItemMethod(Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();
        String moId = map.get("moId").toString();
        String sql = "SELECT zi.method_no \n" +
                "FROM t_pm_mo_base mb\n" +
                "LEFT JOIN t_pm_project_base pb ON mb.project_id = pb.id\n" +
                "LEFT JOIN t_sc_zdjmethod_item_relation zi ON zi.prod_device = pb.prod_device AND zi.item_bom = pb.model_code_id\n" +
                "WHERE mb.id = ?\n" +
                "ORDER BY zi.edit_time DESC LIMIT 1";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{moId});
        if (list.get(0).get("method_no") == null) {
            resMap.put("code","2");
            resMap.put("msg","该自动机未维护物料配方");
            return resMap;
        }
        resMap.put("code","1");
        resMap.put("msg","ok");
        return resMap;
    }
}
