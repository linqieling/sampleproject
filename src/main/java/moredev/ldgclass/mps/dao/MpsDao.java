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

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;


/**
 * @author 李帝光
 * @date 2025-12-04
 */
@Service
public class MpsDao {
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(MpsDao.class);

    // 运算MPS
    public Map<String, Object> runMps(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();//response

        // 查询是否存在未运算的MPS记录
        String sql = "SELECT id,item_code FROM T_MPS_PREDICTED_ORDER WHERE mps_code is null";
        List<Map<String, Object>> sqlMaplist = daoSupport.queryForMapList(sql, new Object[]{});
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
        updateMpsPredictedOrder(sqlMaplist, mpsCode);

        resMap.put("mpsCode", mpsCode);
        resMap.put("code", 1);
        resMap.put("msg", "MPS运算成功!");
        return resMap;

    }

    // 更新MPS预测单的工单数量
    public void updateMpsPredictedOrder(List<Map<String, Object>> mapList, String mpsCode) {
        List<MpsPredictedOrder> mpsPredictedOrderList = new ArrayList<>();
        String sql;
        // 遍历mapList，更新T_MPS_PREDICTED_ORDER表的工单数量
        for (Map<String, Object> map : mapList) {
            String itemCode = map.get("item_code").toString();
            String id = map.get("id").toString();

            // 查询物料所有未关结的工单数量和
            sql = "SELECT SUM(plan_qty) as undo_qty\n" +
                    "FROM t_pm_project_base pj\n" +
                    "LEFT JOIN t_co_bom bom ON bom.id = pj.model_code_id\n" +
                    "WHERE pj.status in ('1','2')\n" +
                    "AND bom.cb_item_code = ?\n" +
                    "AND pj.plan_start is not null";
            Long undoAllQty = daoSupport.queryForLong(sql, new Object[]{itemCode});
            if (undoAllQty == null) {
                undoAllQty = 0L;
            }

            // 前两个星期未关结的工单数量
            sql = "SELECT SUM(plan_qty) as undo_week2_qty\n" +
                    "FROM t_pm_project_base pj\n" +
                    "LEFT JOIN t_co_bom bom ON bom.id = pj.model_code_id\n" +
                    "WHERE pj.status in ('1','2')\n" +
                    "AND bom.cb_item_code = ?\n" +
                    "AND pj.plan_start is not null\n" +
                    "AND pj.plan_start >= NOW() - INTERVAL '14 days'";
            Long undoWeek2Qty = daoSupport.queryForLong(sql, new Object[]{itemCode});
            if (undoWeek2Qty == null) {
                undoWeek2Qty = 0L;
            }

            // 查询这个星期一到星期日未关结的工单数量
            sql = "SELECT SUM(plan_qty) as undo_week_qty\n" +
                    "FROM t_pm_project_base pj\n" +
                    "LEFT JOIN t_co_bom bom ON bom.id = pj.model_code_id\n" +
                    "WHERE pj.status in ('1','2')\n" +
                    "AND bom.cb_item_code = ?\n" +
                    "AND pj.plan_start is not null\n" +
                    "AND pj.plan_start >= DATE_TRUNC('week', CURRENT_DATE)" +
                    "AND pj.plan_start < DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '7 days'";
            Long undoWeekFriQty = daoSupport.queryForLong(sql, new Object[]{itemCode});
            if (undoWeekFriQty == null) {
                undoWeekFriQty = 0L;
            }

            // 查询下一个星期一到星期日未关结的工单数量
            sql = "SELECT SUM(plan_qty) as undo_week_next_qty\n" +
                    "FROM t_pm_project_base pj\n" +
                    "LEFT JOIN t_co_bom bom ON bom.id = pj.model_code_id\n" +
                    "WHERE pj.status in ('1','2')\n" +
                    "AND bom.cb_item_code = ?\n" +
                    "AND pj.plan_start is not null\n" +
                    "AND pj.plan_start >= DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '7 days'\n" +
                    "AND pj.plan_start < DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '14 days'";
            Long undoWeekSecQty = daoSupport.queryForLong(sql, new Object[]{itemCode});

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
