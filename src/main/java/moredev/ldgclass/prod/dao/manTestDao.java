package moredev.ldgclass.prod.dao;

import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;

import moredev.suhpack.SaveElectricalMeasurementImpl;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;


/**
 * @author 李帝光
 * 2025-09-22
 */

@Service
public class manTestDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(manTestDao.class);

    public Map<String, Object> myTest(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        String man = map.get("qwe").toString();
        return saveYjStation(man);
    }

    /**
     * 永捷电测过站
     * 2025-09-23
     */
    private  Map<String, Object> saveYjStation(String man) {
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


