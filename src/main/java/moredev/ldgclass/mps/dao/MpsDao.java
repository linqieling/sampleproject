package moredev.ldgclass.mps.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sync.SyncBase;
import moredev.ldgclass.mps.model.entity.MpsTableWeek;
import moredev.ldgclass.mps.model.entity.MpsPredictedOrder;
import moredev.ldgclass.mps.model.entity.MpsProjectRecord;
import moredev.ldgclass.mps.model.entity.MpsItemRequire;
import moredev.ldgclass.mps.model.entity.MpsItemChlidRecord;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.math.RoundingMode;


/**
 * @author 李帝光
 * @date 2025-12-04
 */
@Service
public class MpsDao {
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(MpsDao.class);

    // 查询最新的MPS记录
    public Map<String, Object> getLatestMps(Map<String, Object> map, UserPrincipal userPrincipal) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();
        String sql = "SELECT * FROM T_MPS_TABLE_WEEK WHERE create_user = ? ORDER BY create_time DESC LIMIT 1";
        Map<String, Object> sqlMap = daoSupport.queryForMap(sql, new Object[]{userPrincipal.getUserId()});
        if (sqlMap == null || sqlMap.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "MPS记录查找失败");
            return resMap;
        }
        resMap.put("code", 1);
        resMap.put("mpsCode", sqlMap.get("mps_code").toString());
        return resMap;
    }

    // 查询MPS周数
    public Map<String, Object> getMpsWeek(Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();

        String mpsCode = map.get("mpsCode").toString();
        String sql = "SELECT * FROM T_MPS_TABLE_WEEK WHERE mps_code = ?";
        Map<String, Object> sqlMap = daoSupport.queryForMap(sql, new Object[]{mpsCode});
        if (sqlMap == null || sqlMap.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "MPS周数查找失败");
            return resMap;
        }
        resMap.put("code", 1);
        resMap.put("data", sqlMap);
        return resMap;
    }


    // 运算MPS
    public Map<String, Object> runMps(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();//response

        // 查询是否存在未运算的MPS记录
        String sql = "SELECT id,item_code FROM T_MPS_PREDICTED_ORDER " +
                "WHERE mps_code is null AND create_user = ?";
        List<Map<String, Object>> sqlMaplist = daoSupport.queryForMapList(sql, new Object[]{userPrincipal.getUserId()});
        LOGGER.info("runMps,sqlMaplist:{}", sqlMaplist);
        if (sqlMaplist == null || sqlMaplist.isEmpty()) {
            resMap.put("code", 2);
            resMap.put("msg", "存在未运算的MPS记录");
            return resMap;
        }

        // 生成MPS编码，为当前时间
        String mpsCode = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

        // 生成MPS表头的周数
        saveMpsTableWeek(userPrincipal, mpsCode);

        // 更新MPS预测单的工单数量
        updateMpsPredictedOrder(sqlMaplist, mpsCode, userPrincipal);

        // 根据BOM查询并保存原材料的需求数量
        saveMpsItemRequirements(mpsCode, userPrincipal);

        resMap.put("mpsCode", mpsCode);
        resMap.put("code", 1);
        resMap.put("msg", "MPS运算成功!");
        return resMap;

    }

    // 根据BOM查询并保存原材料的需求数量
    public void saveMpsItemRequirements(String mpsCode, UserPrincipal userPrincipal) throws Exception {
        // 查询所有未运算的MPS记录
        String sql = "SELECT * FROM T_MPS_PREDICTED_ORDER WHERE mps_code = ?";
        List<Map<String, Object>> sqlMaplist = daoSupport.queryForMapList(sql, new Object[]{mpsCode});

        // 需要更新的MpsPredictedOrder
        List<MpsPredictedOrder> mpsPredictedOrderUpdateList = new ArrayList<>();

        // 记录子物料
        List<MpsItemChlidRecord> mpsItemChlidRecordUpdateList = new ArrayList<>();

        // 键值对存储物料需求数量, { 物料编码: {日期:需求数量}}
        Map<String, Map<String, BigDecimal>> itemRequirementsMap = new HashMap<>();
        Map<String, BigDecimal> weekRequireQty;
        for (Map<String, Object> map : sqlMaplist) {
            String itemCode = map.get("item_code").toString();

            // 查询物料BOM
//            sql = "SELECT item.item_code, bomd.item_qty\n" +
//                    "FROM t_co_bom_detail bomd\n" +
//                    "LEFT JOIN t_co_bom bom on bom.id = bomd.bom_id\n" +
//                    "LEFT JOIN t_co_item item on item.id = bomd.item_code_id\n" +
//                    "WHERE bom.cb_item_code = ?\n" +
//                    "AND bom.model_ver LIKE '%_Z%'";

            sql = "WITH RECURSIVE \n" +
                    "-- Step 1: 找出每个 cb_item_code 的最新 _Z 版本 BOM（按 model_ver 倒序取第一条）\n" +
                    "latest_z_bom AS (\n" +
                    "    SELECT \n" +
                    "        id,\n" +
                    "        cb_item_code,\n" +
                    "        model_ver,\n" +
                    "        ROW_NUMBER() OVER (\n" +
                    "            PARTITION BY cb_item_code \n" +
                    "            ORDER BY model_ver DESC   -- 字符串排序，假设 Z1.1 > Z1.0\n" +
                    "        ) AS rn\n" +
                    "    FROM t_co_bom\n" +
                    "    WHERE model_ver LIKE '%_Z%'\n" +
                    "),\n" +
                    "-- Step 2: 筛选出每个父件对应的最新版本 BOM 记录\n" +
                    "filtered_bom AS (\n" +
                    "    SELECT id, cb_item_code, model_ver\n" +
                    "    FROM latest_z_bom\n" +
                    "    WHERE rn = 1\n" +
                    "),\n" +
                    "-- Step 3: BOM 展开（递归部分）—— 必须放在最后，因为它要引用 filtered_bom\n" +
                    "bom_explosion AS (\n" +
                    "    -- 锚点：从指定成品开始，仅使用最新_Z版本\n" +
                    "    SELECT \n" +
                    "        bom.cb_item_code AS top_item,\n" +
                    "        item.item_code,\n" +
                    "        CAST(bomd.item_qty AS DECIMAL(18,6)) AS item_qty,\n" +
                    "        1 AS level\n" +
                    "    FROM filtered_bom bom\n" +
                    "    JOIN t_co_bom_detail bomd ON bom.id = bomd.bom_id\n" +
                    "    JOIN t_co_item item ON item.id = bomd.item_code_id\n" +
                    "    WHERE bom.cb_item_code = ?  -- 输入参数：成品编码\n" +
                    "\n" +
                    "    UNION ALL\n" +
                    "\n" +
                    "    -- 递归：当前 item_code 是否作为其他 BOM 的父件（且只用最新_Z版本）\n" +
                    "    SELECT \n" +
                    "        be.top_item,\n" +
                    "        item2.item_code,\n" +
                    "        CAST(be.item_qty * bomd2.item_qty AS DECIMAL(18,6)),\n" +
                    "        be.level + 1\n" +
                    "    FROM bom_explosion be\n" +
                    "    JOIN filtered_bom fb ON fb.cb_item_code = be.item_code\n" +
                    "    JOIN t_co_bom_detail bomd2 ON fb.id = bomd2.bom_id\n" +
                    "    JOIN t_co_item item2 ON item2.id = bomd2.item_code_id\n" +
                    ")\n" +
                    "-- 最终输出：只保留不能再展开的最底层原材料\n" +
                    "SELECT \n" +
                    "    item_code,\n" +
                    "    SUM(item_qty) AS item_qty\n" +
                    "FROM bom_explosion\n" +
                    "WHERE item_code NOT IN (\n" +
                    "    SELECT DISTINCT cb_item_code FROM filtered_bom\n" +
                    ")\n" +
                    "GROUP BY item_code;\n";

            List<Map<String, Object>> bomMaplist = daoSupport.queryForMapList(sql, new Object[]{itemCode});
            if (bomMaplist == null || bomMaplist.isEmpty()) {
                MpsPredictedOrder mpsPredictedOrder = new MpsPredictedOrder();
                mpsPredictedOrder.setId(map.get("id").toString());
                mpsPredictedOrder.setBomExsit("0");
                mpsPredictedOrderUpdateList.add(mpsPredictedOrder);
                continue;
            }

            // 遍历BOM，累加需求数量
            String dayStr;
            for (Map<String, Object> bomMap : bomMaplist) {
                String bomItemCode = bomMap.get("item_code").toString();
                BigDecimal bomItemQty = new BigDecimal(bomMap.get("item_qty").toString());
                // 子物料是否存在itemRequirementsMap
                if (!itemRequirementsMap.containsKey(bomItemCode)) {
                    weekRequireQty = new HashMap<>();
                    // 计算需求数量 bomItemQty*成品数量, 共30周，只保留2位小数
                    for (int i = 1; i <= 30; i++) {
                        weekRequireQty.put("WEEK" + i, bomItemQty.multiply(new BigDecimal(map.get("day" + i)!=null?map.get("day" + i).toString():"0")).setScale(2, RoundingMode.HALF_UP));
                    }

                    weekRequireQty.put("mes_week_fri", bomItemQty.multiply(new BigDecimal(map.get("mes_week_fri")!=null?map.get("mes_week_fri").toString():"0")).setScale(2, RoundingMode.HALF_UP));
                    weekRequireQty.put("mes_week_sec", bomItemQty.multiply(new BigDecimal(map.get("mes_week_sec")!=null?map.get("mes_week_sec").toString():"0")).setScale(2, RoundingMode.HALF_UP));
                    weekRequireQty.put("undo_all", bomItemQty.multiply(new BigDecimal(map.get("undo_all")!=null?map.get("undo_all").toString():"0")).setScale(2, RoundingMode.HALF_UP));
                    weekRequireQty.put("undo_week2", bomItemQty.multiply(new BigDecimal(map.get("undo_week2")!=null?map.get("undo_week2").toString():"0")).setScale(2, RoundingMode.HALF_UP));
                }else{
                    // 存在则累加到已存在的需求数量
                    weekRequireQty = itemRequirementsMap.get(bomItemCode);
                    for (String week : weekRequireQty.keySet()) {
                        dayStr = week.replace("WEEK", "day");
                        weekRequireQty.put(week, weekRequireQty.get(week).add(bomItemQty.multiply(new BigDecimal(map.get(dayStr) != null ? map.get(dayStr).toString() : "0")).setScale(2, RoundingMode.HALF_UP)));
                    }
                }
                itemRequirementsMap.put(bomItemCode, weekRequireQty);

                // 记录子物料
                MpsItemChlidRecord mpsItemChlidRecord = new MpsItemChlidRecord();
                mpsItemChlidRecord.setId(SyncBase.GetUUid());
                mpsItemChlidRecord.setCreateTime(new Date());
                mpsItemChlidRecord.setCreateUser(userPrincipal.getUserId());
                mpsItemChlidRecord.setDataAuth(userPrincipal.getDataAuth());

                mpsItemChlidRecord.setMpsCode(mpsCode);
                mpsItemChlidRecord.setItemCode(itemCode);
                mpsItemChlidRecord.setChildItemCode(bomItemCode);
                mpsItemChlidRecord.setChildQty(bomItemQty);

                // 30周需求数量
                mpsItemChlidRecord.setWeek1(bomItemQty.multiply(new BigDecimal(map.get("day1") != null ? map.get("day1").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek2(bomItemQty.multiply(new BigDecimal(map.get("day2") != null ? map.get("day2").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek3(bomItemQty.multiply(new BigDecimal(map.get("day3") != null ? map.get("day3").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek4(bomItemQty.multiply(new BigDecimal(map.get("day4") != null ? map.get("day4").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek5(bomItemQty.multiply(new BigDecimal(map.get("day5") != null ? map.get("day5").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek6(bomItemQty.multiply(new BigDecimal(map.get("day6") != null ? map.get("day6").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek7(bomItemQty.multiply(new BigDecimal(map.get("day7") != null ? map.get("day7").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek8(bomItemQty.multiply(new BigDecimal(map.get("day8") != null ? map.get("day8").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek9(bomItemQty.multiply(new BigDecimal(map.get("day9") != null ? map.get("day9").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek10(bomItemQty.multiply(new BigDecimal(map.get("day10") != null ? map.get("day10").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek11(bomItemQty.multiply(new BigDecimal(map.get("day11") != null ? map.get("day11").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek12(bomItemQty.multiply(new BigDecimal(map.get("day12") != null ? map.get("day12").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek13(bomItemQty.multiply(new BigDecimal(map.get("day13") != null ? map.get("day13").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek14(bomItemQty.multiply(new BigDecimal(map.get("day14") != null ? map.get("day14").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek15(bomItemQty.multiply(new BigDecimal(map.get("day15") != null ? map.get("day15").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek16(bomItemQty.multiply(new BigDecimal(map.get("day16") != null ? map.get("day16").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek17(bomItemQty.multiply(new BigDecimal(map.get("day17") != null ? map.get("day17").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek18(bomItemQty.multiply(new BigDecimal(map.get("day18") != null ? map.get("day18").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek19(bomItemQty.multiply(new BigDecimal(map.get("day19") != null ? map.get("day19").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek20(bomItemQty.multiply(new BigDecimal(map.get("day20") != null ? map.get("day20").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek21(bomItemQty.multiply(new BigDecimal(map.get("day21") != null ? map.get("day21").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek22(bomItemQty.multiply(new BigDecimal(map.get("day22") != null ? map.get("day22").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek23(bomItemQty.multiply(new BigDecimal(map.get("day23") != null ? map.get("day23").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek24(bomItemQty.multiply(new BigDecimal(map.get("day24") != null ? map.get("day24").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek25(bomItemQty.multiply(new BigDecimal(map.get("day25") != null ? map.get("day25").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek26(bomItemQty.multiply(new BigDecimal(map.get("day26") != null ? map.get("day26").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek27(bomItemQty.multiply(new BigDecimal(map.get("day27") != null ? map.get("day27").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek28(bomItemQty.multiply(new BigDecimal(map.get("day28") != null ? map.get("day28").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek29(bomItemQty.multiply(new BigDecimal(map.get("day29") != null ? map.get("day29").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setWeek30(bomItemQty.multiply(new BigDecimal(map.get("day30") != null ? map.get("day30").toString() : "0")).setScale(2, RoundingMode.HALF_UP));

                mpsItemChlidRecord.setMesWeekFri(bomItemQty.multiply(new BigDecimal(map.get("mes_week_fri") != null ? map.get("mes_week_fri").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setMesWeekSec(bomItemQty.multiply(new BigDecimal(map.get("mes_week_sec") != null ? map.get("mes_week_sec").toString() : "0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setUndoAll(bomItemQty.multiply(new BigDecimal(map.get("undo_all")!=null?map.get("undo_all").toString():"0")).setScale(2, RoundingMode.HALF_UP));
                mpsItemChlidRecord.setUndoWeek2(bomItemQty.multiply(new BigDecimal(map.get("undo_week2")!=null?map.get("undo_week2").toString():"0")).setScale(2, RoundingMode.HALF_UP));

                // 记录子物料
                mpsItemChlidRecordUpdateList.add(mpsItemChlidRecord);
            }
        }
        List<MpsItemRequire> mpsItemRequireList = new ArrayList<>();
        // 遍历itemRequirementsMap，更新T_MPS_ITEM_REQUIRE表的需求数量
        for (String bomItemCode : itemRequirementsMap.keySet()) {
            weekRequireQty = itemRequirementsMap.get(bomItemCode);

            // 查询库存数量
            sql = "SELECT sum(item_qty) as qty\n" +
                    "From t_wms_stock_info\n" +
                    "WHERE item_code = ?\n" +
                    "AND wh_id in ('1e3bffaf-4d06-46be-9820-5f49b1f9219e', 'c78a631625fe4906993cceb9c298c6a5')\n" +
                    "AND STATUS = '2'\n" +
                    "AND qc_status = '0'";
            Long stockQty = daoSupport.queryForLong(sql, new Object[]{bomItemCode});

            MpsItemRequire mpsItemRequire = new MpsItemRequire();
            mpsItemRequire.setId(SyncBase.GetUUid());
            mpsItemRequire.setCreateTime(new Date());
            mpsItemRequire.setCreateUser(userPrincipal.getUserId());
            mpsItemRequire.setDataAuth(userPrincipal.getDataAuth());

            mpsItemRequire.setMpsCode(mpsCode);
            mpsItemRequire.setItemCode(bomItemCode);
            mpsItemRequire.setStockQty(new BigDecimal(stockQty));
            mpsItemRequire.setWeek1(weekRequireQty.get("WEEK1"));
            mpsItemRequire.setWeek2(weekRequireQty.get("WEEK2"));
            mpsItemRequire.setWeek3(weekRequireQty.get("WEEK3"));
            mpsItemRequire.setWeek4(weekRequireQty.get("WEEK4"));
            mpsItemRequire.setWeek5(weekRequireQty.get("WEEK5"));
            mpsItemRequire.setWeek6(weekRequireQty.get("WEEK6"));
            mpsItemRequire.setWeek7(weekRequireQty.get("WEEK7"));
            mpsItemRequire.setWeek8(weekRequireQty.get("WEEK8"));
            mpsItemRequire.setWeek9(weekRequireQty.get("WEEK9"));
            mpsItemRequire.setWeek10(weekRequireQty.get("WEEK10"));
            mpsItemRequire.setWeek11(weekRequireQty.get("WEEK11"));
            mpsItemRequire.setWeek12(weekRequireQty.get("WEEK12"));
            mpsItemRequire.setWeek13(weekRequireQty.get("WEEK13"));
            mpsItemRequire.setWeek14(weekRequireQty.get("WEEK14"));
            mpsItemRequire.setWeek15(weekRequireQty.get("WEEK15"));
            mpsItemRequire.setWeek16(weekRequireQty.get("WEEK16"));
            mpsItemRequire.setWeek17(weekRequireQty.get("WEEK17"));
            mpsItemRequire.setWeek18(weekRequireQty.get("WEEK18"));
            mpsItemRequire.setWeek19(weekRequireQty.get("WEEK19"));
            mpsItemRequire.setWeek20(weekRequireQty.get("WEEK20"));
            mpsItemRequire.setWeek21(weekRequireQty.get("WEEK21"));
            mpsItemRequire.setWeek22(weekRequireQty.get("WEEK22"));
            mpsItemRequire.setWeek23(weekRequireQty.get("WEEK23"));
            mpsItemRequire.setWeek24(weekRequireQty.get("WEEK24"));
            mpsItemRequire.setWeek25(weekRequireQty.get("WEEK25"));
            mpsItemRequire.setWeek26(weekRequireQty.get("WEEK26"));
            mpsItemRequire.setWeek27(weekRequireQty.get("WEEK27"));
            mpsItemRequire.setWeek28(weekRequireQty.get("WEEK28"));
            mpsItemRequire.setWeek29(weekRequireQty.get("WEEK29"));
            mpsItemRequire.setWeek30(weekRequireQty.get("WEEK30"));
            mpsItemRequire.setMesWeekFri(weekRequireQty.get("mes_week_fri"));
            mpsItemRequire.setMesWeekSec(weekRequireQty.get("mes_week_sec"));
            mpsItemRequire.setUndoAll(weekRequireQty.get("undo_all"));
            mpsItemRequire.setUndoWeek2(weekRequireQty.get("undo_week2"));

            mpsItemRequireList.add(mpsItemRequire);
        }

        daoSupport.insertBatch(mpsItemRequireList);
        daoSupport.updateBatch(mpsPredictedOrderUpdateList);
        daoSupport.insertBatch(mpsItemChlidRecordUpdateList);
    }

    // 更新MPS预测单的工单数量
    public void updateMpsPredictedOrder(List<Map<String, Object>> mapList, String mpsCode, UserPrincipal userPrincipal) throws Exception {
        List<MpsPredictedOrder> mpsPredictedOrderList = new ArrayList<>();
        String sql_condition;
        // 遍历mapList，更新T_MPS_PREDICTED_ORDER表的工单数量
        for (Map<String, Object> map : mapList) {
            String itemCode = map.get("item_code").toString();
            String id = map.get("id").toString();

            // 查询物料所有未关结的工单数量和
            sql_condition = "";
            Long undoAllQty = queryMesProjectNum(itemCode, sql_condition, userPrincipal, mpsCode, "1");

            // 前两个星期未关结的工单数量
            sql_condition = "AND pj.plan_start >= NOW() - INTERVAL '14 days'";
            Long undoWeek2Qty = queryMesProjectNum(itemCode, sql_condition, userPrincipal, mpsCode, "2");

            // 查询这个星期一到星期日未关结的工单数量
            sql_condition = "AND pj.plan_start >= DATE_TRUNC('week', CURRENT_DATE)" +
                    "AND pj.plan_start < DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '7 days'";
            Long undoWeekFriQty = queryMesProjectNum(itemCode, sql_condition, userPrincipal, mpsCode, "3");

            // 查询下一个星期一到星期日未关结的工单数量
            sql_condition = "AND pj.plan_start >= DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '7 days'\n" +
                    "AND pj.plan_start < DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '14 days'";
            Long undoWeekSecQty = queryMesProjectNum(itemCode, sql_condition, userPrincipal, mpsCode, "4");

            MpsPredictedOrder mpsPredictedOrder = new MpsPredictedOrder();
            mpsPredictedOrder.setId(id);
            mpsPredictedOrder.setMpsCode(mpsCode);
            mpsPredictedOrder.setUndoAll(BigDecimal.valueOf(undoAllQty));
            mpsPredictedOrder.setUndoWeek2(BigDecimal.valueOf(undoWeek2Qty));
            mpsPredictedOrder.setMesWeekFri(BigDecimal.valueOf(undoWeekFriQty));
            mpsPredictedOrder.setMesWeekSec(BigDecimal.valueOf(undoWeekSecQty));
            mpsPredictedOrderList.add(mpsPredictedOrder);
        }
        // 批量更新MPS预测单的工单数量
        daoSupport.updateBatch(mpsPredictedOrderList);
    }

    public Long queryMesProjectNum(String item_code, String sql_condition, UserPrincipal userPrincipal, String mpsCode, String type) throws Exception{
        // 查询物料所有未关结的工单数量和
        String sql = "SELECT  pj.project_no, pj.plan_qty, pj.plan_start\n" +
                "FROM t_pm_project_base pj\n" +
                "LEFT JOIN t_co_bom bom ON bom.id = pj.model_code_id\n" +
                "WHERE pj.status in ('1','2')\n" +
                "AND bom.cb_item_code = ?\n" +
                "AND pj.plan_start is not null\n" +
                sql_condition;
        List<Map<String, Object>> sqlMapList = daoSupport.queryForMapList(sql, new Object[]{item_code});
        Long undoAllQty = 0L;
        if (sqlMapList == null || sqlMapList.isEmpty()) {
            return undoAllQty;
        }
        List<MpsProjectRecord> mpsProjectRecordList = new ArrayList<>();
        for (Map<String, Object> map : sqlMapList) {
            Long planQty = new BigDecimal(map.get("plan_qty").toString()).longValue();

            MpsProjectRecord mpsProjectRecord = new MpsProjectRecord();
            mpsProjectRecord.setId(SyncBase.GetUUid());
            mpsProjectRecord.setCreateTime(new Date());
            mpsProjectRecord.setCreateUser(userPrincipal.getUserId());
            mpsProjectRecord.setDataAuth(userPrincipal.getDataAuth());

            mpsProjectRecord.setItemCode(item_code);
            mpsProjectRecord.setProjectNo(map.get("project_no").toString());
            mpsProjectRecord.setProjectQty(BigDecimal.valueOf(planQty));
            mpsProjectRecord.setProjectDate(SyncBase.strParseDate(map.get("plan_start").toString()));
            mpsProjectRecord.setMpsCode(mpsCode);
            mpsProjectRecord.setRecordType(type);
            mpsProjectRecordList.add(mpsProjectRecord);
            undoAllQty += planQty;
        }
        // 批量插入MPS项目记录
        daoSupport.insertBatch(mpsProjectRecordList);

        return undoAllQty;
    }

    // 生成表头的周数
    public void saveMpsTableWeek(UserPrincipal userPrincipal, String mpsCode) {
        // 生成表格的周数,取当前时间的星期一，格式20251201，生成后30周的列表
        LocalDate currentDate = LocalDate.now();
        LocalDate firstDayOfWeek = currentDate.with(DayOfWeek.MONDAY);
        List<String> weekNumList = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            weekNumList.add(firstDayOfWeek.format(DateTimeFormatter.ofPattern("yyyyMMdd")));
            firstDayOfWeek = firstDayOfWeek.plusWeeks(1);
        }

        // 保存MPS表格周数
        MpsTableWeek mpsTableWeek = new MpsTableWeek();
        mpsTableWeek.setId(SyncBase.GetUUid());
        mpsTableWeek.setDeptId(userPrincipal.getDeptId());
        mpsTableWeek.setCreateTime(new Date());
        mpsTableWeek.setCreateUser(userPrincipal.getUserId());
        mpsTableWeek.setDataAuth(userPrincipal.getDataAuth());

        mpsTableWeek.setMpsCode(mpsCode);
        mpsTableWeek.setDay1(weekNumList.get(0));
        mpsTableWeek.setDay2(weekNumList.get(1));
        mpsTableWeek.setDay3(weekNumList.get(2));
        mpsTableWeek.setDay4(weekNumList.get(3));
        mpsTableWeek.setDay5(weekNumList.get(4));
        mpsTableWeek.setDay6(weekNumList.get(5));
        mpsTableWeek.setDay7(weekNumList.get(6));
        mpsTableWeek.setDay8(weekNumList.get(7));
        mpsTableWeek.setDay9(weekNumList.get(8));
        mpsTableWeek.setDay10(weekNumList.get(9));
        mpsTableWeek.setDay11(weekNumList.get(10));
        mpsTableWeek.setDay12(weekNumList.get(11));
        mpsTableWeek.setDay13(weekNumList.get(12));
        mpsTableWeek.setDay14(weekNumList.get(13));
        mpsTableWeek.setDay15(weekNumList.get(14));
        mpsTableWeek.setDay16(weekNumList.get(15));
        mpsTableWeek.setDay17(weekNumList.get(16));
        mpsTableWeek.setDay18(weekNumList.get(17));
        mpsTableWeek.setDay19(weekNumList.get(18));
        mpsTableWeek.setDay20(weekNumList.get(19));
        mpsTableWeek.setDay21(weekNumList.get(20));
        mpsTableWeek.setDay22(weekNumList.get(21));
        mpsTableWeek.setDay23(weekNumList.get(22));
        mpsTableWeek.setDay24(weekNumList.get(23));
        mpsTableWeek.setDay25(weekNumList.get(24));
        mpsTableWeek.setDay26(weekNumList.get(25));
        mpsTableWeek.setDay27(weekNumList.get(26));
        mpsTableWeek.setDay28(weekNumList.get(27));
        mpsTableWeek.setDay29(weekNumList.get(28));
        mpsTableWeek.setDay30(weekNumList.get(29));

        // 保存MPS表格周数
        daoSupport.insert(mpsTableWeek);
    }

}
