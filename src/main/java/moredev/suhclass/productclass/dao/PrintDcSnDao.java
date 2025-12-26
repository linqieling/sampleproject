package moredev.suhclass.productclass.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.suhclass.productclass.model.entity.ScElectricalMeasurementPrint;
import moredev.suhpack.SaveElectricalTestDataImpl;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;
import sync.SyncBase;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.*;
 
public class PrintDcSnDao {

    private final Log log = LogFactory.getLog(PrintDcSnDao.class);
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 生成电测sn    
     * @param data
     * @return
     */
    public Map<String,Object> createDcSn(JSONObject data, UserPrincipal userPrincipal){
        // 数据库事务 
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;

        Map<String,Object> map = new HashMap<String,Object>();
        String deviceNo = data.getString("deviceNo"); //设备编号  
        deviceNo = "192.168.10.29";
        String batchNo = data.getString("batchNo");   //批次号
        String version = data.getString("version");   //FK和ETH电测打印版本
        String templateId = data.getString("templateId");   //打印模板ID
        String dcBatchNo = data.getString("dcBatchNo");   //电测批次
        int printNum = data.getInt("printNum");  //打印张数 
        List<Map<String, Object>> list = null;
        try{
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction();

            String sql1 = "SELECT is_yuanfeng FROM t_co_label_template WHERE  id = ? ";
            List<Map<String, Object>> templateList1 = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[]{ templateId });

            if (templateList1==null || templateList1.isEmpty()){
                map.put("code","2");
                map.put("msg","失败，不存在该模板！");
                transactionManager.rollback(transactionStatus);
                return map;
            }


            String sql = "SELECT ok_qty FROM t_wip_tracking_lot WHERE  pro_sn = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
            if (list==null || list.isEmpty()){
                map.put("code","2");
                map.put("msg","失败，不存在该批次信息，请检查批次条码是否存在！");
                map.put("batchNo",null);
                transactionManager.rollback(transactionStatus);
                return map;
            }
            int okQty = printNum;
            //查询条码是否在电测，未在电测不允许打码,查询当前工序的下道工序 ljl
            sql= "SELECT t2.id as mo_id,t2.area_id as parent_id,t3.group_real_seq,t3.tech_id,t1.group_code FROM t_wip_tracking t1 " +
                    "LEFT JOIN t_pm_mo_base t2 ON t2.mo_number = t1.mo_number " +
                    "LEFT JOIN t_co_technics_route_group t3 on t1.group_code = t3.group_code AND t2.tech_id = t3.tech_id " +
                    "WHERE t1.pro_sn = ? ";
            List<Map<String, Object>> list1 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });

            if (list1==null || list1.isEmpty()){
                map.put("code","2");
                map.put("msg","失败，该条码的工序不存在！");
                map.put("batchNo",null);
                transactionManager.rollback(transactionStatus);
                return map;
            }

            BigDecimal groupRealSeqBigDecimal = (BigDecimal) list1.get(0).get("group_real_seq");
            int group_real_seq = groupRealSeqBigDecimal.intValue() + 1;
            String techId = (String) list1.get(0).get("tech_id");
            String parentId = (String) list1.get(0).get("parent_id");

            sql = "SELECT t1.id as group_id,t3.id as area_id1, t2.* FROM t_co_technics_route_group t1 " +
                    "LEFT JOIN t_co_group t2 on t1.group_code = t2.group_code " +
                    "LEFT JOIN t_co_area t3 on t3.group_code = t2.group_code " +
                    "WHERE t1.tech_id = ? AND t1.group_real_seq = ? AND t3.PARENT_ID = ?";
            List<Map<String, Object>> list2 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ techId, group_real_seq, parentId});

            String groupId_2 = "";
            String coAreaId = "";
            String groupName_2 = "";
            if (list2==null || list2.isEmpty() || ("N".equals((String)list2.get(0).get("is_dismantle")))){
                map.put("code","2");
                map.put("msg","失败，该条码的工序不属于拆分工序！");
                map.put("batchNo",null);
                transactionManager.rollback(transactionStatus);
                return map;
            }

            //获取批次条码基础信息
            sql = "SELECT \n" +
                    "  t.dept_id,\n" +
                    "\tt.data_auth,\n" +
                    "\tt4.NAME,\n" +
                    "\tt.report_time,\n" +
                    "\tt.pro_sn,\n" +
                    "\tt.ok_qty,\n" +
                    "\tt.report_user,\n" +
                    "\tt5.repair_status,\n" +
                    "\tt5.pro_lot,\n" +
                    "\tt1.mo_number,\n" +
                    "\tt3.id item_id,\n" +
                    "\tt3.item_code,\n" +
                    "\tt3.item_name, \n" +
                    "\tt3.sup_item_code \n" +
                    "FROM\n" +
                    "\tt_wip_tracking_lot t \n" +
                    "\tLEFT JOIN T_PM_MO_BASE t1 ON T.mo_id = t1.ID \n" +
                    "\tLEFT JOIN T_co_bom t2 ON t1.model_code_id = t2.ID \n" +
                    "\tLEFT JOIN t_co_item t3 ON t2.item_code_id = t3.ID \n" +
                    "\tLEFT JOIN n2admin.sy_user t4 ON t.report_user = t4.ID \n" +
                    "\tLEFT JOIN t_wip_tracking t5 on t.pro_sn = t5.pro_sn\n" +
                    "WHERE\n" +
                    "\tt.pro_sn = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
            if (list==null || list.isEmpty()){
                map.put("code","2");
                map.put("msg","失败，获取批次信息为空！");
                map.put("batchNo",null);
                transactionManager.rollback(transactionStatus);
                return map;
            }
            for (int i = 0; i < okQty; i++) {
                String sn;
                String itemId = list.get(0).get("item_id").toString();
                String itemCode = list.get(0).get("item_code").toString();
                String supItemCode = list.get(0).get("sup_item_code").toString();

                //修改流水号，每天重新计算
                //查询今天产品电测数量
                String sql3 = "select * from t_sc_em_print where " +
                        "DATE(create_time) = ? and item_code = ? order by create_time DESC limit 1;";
                List <Map<String, Object>>  printList = ServiceFacade.getDaoSupport().queryForMapList(sql3, new Object[] {LocalDate.now(), itemCode});
                String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
                //截取后四位数
                String packNum_1 = "";
                if (printList.size() != 0) {
                    String old_pro_sn = printList.get(0).get("em_sn").toString();
                    int lastFour = Integer.parseInt(old_pro_sn.substring(old_pro_sn.length() - 4));
                    packNum_1 = String.format("%04d", lastFour + 1 % 10000);
                } else {
                    packNum_1 = "0001";
                }
                String isYuanfeng = (String) templateList1.get(0).get("is_yuanfeng");
                log.info("[远峰标签-----isYuanfeng:"+isYuanfeng);

                String serialNumber = "";
                if ("1".equals(isYuanfeng)) {
                    ZoneId zone = ZoneId.of("Asia/Shanghai");
                    LocalDate now = LocalDate.now(zone);
                    String year = new SimpleDateFormat("yy").format(new Date());
                    int week = now.get(WeekFields.of(Locale.CHINA).weekOfWeekBasedYear());
                    String weekStr = String.format("%02d", week);
                    sn = itemCode + ' ' + year+weekStr+ "0" + packNum_1;
                    int itemCodeLen = itemCode.length()+1;
                    serialNumber = sn.substring(itemCodeLen); // 截取item_code后的部分
                } else if ("3".equals(isYuanfeng)) {
                    String ymd = new SimpleDateFormat("yyMMdd").format(new Date());
                    sn = itemCode + ' ' + ymd + "0" + packNum_1;
                    int itemCodeLen = itemCode.length()+1;
                    serialNumber = sn.substring(itemCodeLen); // 截取item_code后的部分
                }else if ("4".equals(isYuanfeng)) {
                    String ymd = new SimpleDateFormat("yyMMdd").format(new Date());
                    sn = supItemCode + ' ' + ymd + "0" + packNum_1;
                    int itemCodeLen = supItemCode.length()+1;
                    serialNumber = sn.substring(itemCodeLen); // 截取item_code后的部分
                } else {
                    sn = itemCode + ' ' + today + "-HR" + packNum_1;
                    int itemCodeLen = itemCode.length()+1;
                    serialNumber = sn.substring(itemCodeLen); // 截取item_code后的部分
                }

                log.info("[远峰标签-----sn:"+sn);

                //组装基础信息
                ScElectricalMeasurementPrint emPrint = new ScElectricalMeasurementPrint();
                emPrint.setId(SyncBase.GetUUid());
                emPrint.setDeptId(userPrincipal.getDeptId());
                emPrint.setCreateUser(userPrincipal.getUserId());
                emPrint.setCreateTime(new Date());
                emPrint.setDataAuth(userPrincipal.getDataAuth());
                emPrint.setDataVersion(0L);
                emPrint.setBatchNo(batchNo);
                emPrint.setItemCode(itemCode);
                emPrint.setEmSn(sn);
                emPrint.setVersion(version);
                emPrint.setSerialNumber(serialNumber);
                emPrint.setTemplateId(templateId);
                emPrint.setSerialNumber(serialNumber);
                emPrint.setDeviceNo(deviceNo);
                emPrint.setDcBatchNo(dcBatchNo);
                //保存
                ServiceFacade.getDaoSupport().insert(emPrint);

                //拆标签产品自动过站
                groupId_2 = (String) list2.get(0).get("group_id");
                coAreaId = (String) list2.get(0).get("area_id1");
                groupName_2 = (String) list2.get(0).get("group_name");
                log.info("[电测获取条码接口-----group_id:"+groupId_2);
                log.info("[电测获取条码接口-----area_id1:"+coAreaId);
                log.info("[电测获取条码接口-----groupName_2:"+groupName_2);

                WipTrackingLot lot = new WipTrackingLot();
                lot.setMoId(String.valueOf(list1.get(0).get("mo_id")));
                lot.setGroupId(groupId_2);
                lot.setGroupName(String.valueOf(groupName_2));
                lot.setWorkStationId(coAreaId);
                lot.setProSn(sn);
                lot.setReportUser(userPrincipal.getUserId());
                lot.setWorkTimes(new BigDecimal("0"));
                lot.setOkQty(new BigDecimal("1"));
                lot.setRemark("对标标签");
                log.info("[电测获取条码接口-----lot:"+lot);
                SaveElectricalTestDataImpl saveImpl = new SaveElectricalTestDataImpl();
                saveImpl.saveTracking(lot);
            }
            //结束批次码流程
            sql = "UPDATE t_wip_tracking SET route_end = 'Y' WHERE pro_sn = ? ";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ batchNo });
            // 事务提交
            transactionManager.commit(transactionStatus);
        }catch (Exception e){
            map.put("code","2");
            map.put("msg","生成失败");
            map.put("batchNo",null);
            transactionManager.rollback(transactionStatus);
            return map;
        }
        map.put("code","1");
        map.put("msg","生成成功");
        map.put("batchNo",batchNo);
        map.put("data",list);
        return map;
    }


    /**
     * 生成电测sn
     * @param data test
     * @return
     */
    public Map<String,Object> createDcSnNew(JSONObject data, UserPrincipal userPrincipal){
        // 数据库事务
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;

        Map<String,Object> map = new HashMap<String,Object>();
        String deviceNo = data.getString("deviceNo"); //设备编号
        deviceNo = "192.168.10.29";
        String batchNo = data.getString("batchNo");   //批次号 
        String version = data.getString("version");   //FK和ETH电测打印版本 
        String templateId = data.getString("templateId");   //打印模板ID
        String dcBatchNo = data.getString("dcBatchNo");   //电测批次
        int printNum = data.getInt("printNum");  //打印张数
        List<Map<String, Object>> list = null; 
        try{
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction();

            String sql1 = "SELECT is_yuanfeng FROM t_co_label_template WHERE  id = ? ";
            List<Map<String, Object>> templateList1 = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[]{ templateId });

            if (templateList1==null || templateList1.isEmpty()){
                map.put("code","2");
                map.put("msg","失败，不存在该模板！");
                transactionManager.rollback(transactionStatus);
                return map;
            }


            String sql = "SELECT ok_qty FROM t_wip_tracking_lot WHERE  pro_sn = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
            if (list==null || list.isEmpty()){
                map.put("code","2");
                map.put("msg","失败，不存在该批次信息，请检查批次条码是否存在！");
                map.put("batchNo",null);
                transactionManager.rollback(transactionStatus);
                return map;
            }
            int okQty = printNum;
            //查询条码是否在电测，未在电测不允许打码,查询当前工序的下道工序 ljl
            sql= "SELECT t2.id as mo_id,t2.area_id as parent_id,t3.group_real_seq,t3.tech_id,t1.group_code FROM t_wip_tracking t1 " +
                    "LEFT JOIN t_pm_mo_base t2 ON t2.mo_number = t1.mo_number " +
                    "LEFT JOIN t_co_technics_route_group t3 on t1.group_code = t3.group_code AND t2.tech_id = t3.tech_id " +
                    "WHERE t1.pro_sn = ? ";
            List<Map<String, Object>> list1 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });

            if (list1==null || list1.isEmpty()){
                map.put("code","2");
                map.put("msg","失败，该条码的工序不存在！");
                map.put("batchNo",null);
                transactionManager.rollback(transactionStatus);
                return map;
            }

            BigDecimal groupRealSeqBigDecimal = (BigDecimal) list1.get(0).get("group_real_seq");
            int group_real_seq = groupRealSeqBigDecimal.intValue() + 1;
            String techId = (String) list1.get(0).get("tech_id");
            String parentId = (String) list1.get(0).get("parent_id");

            sql = "SELECT t1.id as group_id,t3.id as area_id1, t2.* FROM t_co_technics_route_group t1 " +
                    "LEFT JOIN t_co_group t2 on t1.group_code = t2.group_code " +
                    "LEFT JOIN t_co_area t3 on t3.group_code = t2.group_code " +
                    "WHERE t1.tech_id = ? AND t1.group_real_seq = ? AND t3.PARENT_ID = ?";
            List<Map<String, Object>> list2 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ techId, group_real_seq, parentId});

            if (list2==null || list2.isEmpty() || ("N".equals((String)list2.get(0).get("is_dismantle")))){
                map.put("code","2");
                map.put("msg","失败，该条码的工序不属于拆分工序！");
                map.put("batchNo",null);
                transactionManager.rollback(transactionStatus);
                return map;
            }

            //获取批次条码基础信息
            sql = "SELECT \n" +
                    "  t.dept_id,\n" +
                    "\tt.data_auth,\n" +
                    "\tt4.NAME,\n" +
                    "\tt.report_time,\n" +
                    "\tt.pro_sn,\n" +
                    "\tt.ok_qty,\n" +
                    "\tt.report_user,\n" +
                    "\tt5.repair_status,\n" +
                    "\tt5.pro_lot,\n" +
                    "\tt1.mo_number,\n" +
                    "\tt3.id item_id,\n" +
                    "\tt3.item_code,\n" +
                    "\tt3.item_name, \n" +
                    "\tt3.sup_item_code \n" +
                    "FROM\n" +
                    "\tt_wip_tracking_lot t \n" +
                    "\tLEFT JOIN T_PM_MO_BASE t1 ON T.mo_id = t1.ID \n" +
                    "\tLEFT JOIN T_co_bom t2 ON t1.model_code_id = t2.ID \n" +
                    "\tLEFT JOIN t_co_item t3 ON t2.item_code_id = t3.ID \n" +
                    "\tLEFT JOIN n2admin.sy_user t4 ON t.report_user = t4.ID \n" +
                    "\tLEFT JOIN t_wip_tracking t5 on t.pro_sn = t5.pro_sn\n" +
                    "WHERE\n" +
                    "\tt.pro_sn = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
            if (list==null || list.isEmpty()){
                map.put("code","2");
                map.put("msg","失败，获取批次信息为空！");
                map.put("batchNo",null);
                transactionManager.rollback(transactionStatus);
                return map;
            }
            for (int i = 0; i < okQty; i++) {
                String sn;
                String itemId = list.get(0).get("item_id").toString();
                String itemCode = list.get(0).get("item_code").toString();
                String supItemCode = (list != null && !list.isEmpty())  ? ( ((Map)list.get(0)).get("sup_item_code") == null ? "" : ((Map)list.get(0)).get("sup_item_code").toString() ) : "";

                //修改流水号，每天重新计算
                //查询今天产品电测数量
                String sql3 = "select * from t_sc_em_print where " +
                        "DATE(create_time) = ? and item_code = ? order by create_time DESC limit 1;";
                List <Map<String, Object>>  printList = ServiceFacade.getDaoSupport().queryForMapList(sql3, new Object[] {LocalDate.now(), itemCode});
                String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
                //截取后四位数
                String packNum_1 = "";
                if (printList.size() != 0) {
                    String old_pro_sn = printList.get(0).get("em_sn").toString();
                    int lastFour = Integer.parseInt(old_pro_sn.substring(old_pro_sn.length() - 4));
                    packNum_1 = String.format("%04d", lastFour + 1 % 10000);
                } else {
                    packNum_1 = "0001";
                }
                String isYuanfeng = (String) templateList1.get(0).get("is_yuanfeng");
                log.info("[远峰标签-----isYuanfeng:"+isYuanfeng);

                //远峰不同sn的生成规则
                String serialNumber = "";
                if ("1".equals(isYuanfeng)) {
                    //远峰 料号+年周+0+流水号
                    ZoneId zone = ZoneId.of("Asia/Shanghai");
                    LocalDate now = LocalDate.now(zone);
                    String year = new SimpleDateFormat("yy").format(new Date());
                    int week = now.get(WeekFields.of(Locale.CHINA).weekOfWeekBasedYear());
                    String weekStr = String.format("%02d", week);
                    sn = itemCode + ' ' + year+weekStr+ "0" + packNum_1;
                    int itemCodeLen = itemCode.length()+1;
                    serialNumber = sn.substring(itemCodeLen); // 截取item_code后的部分
                } else if ("3".equals(isYuanfeng)) {
                    //远峰 料号+年月日+0+流水号
                    String ymd = new SimpleDateFormat("yyMMdd").format(new Date());
                    sn = itemCode + ' ' + ymd + "0" + packNum_1;
                    int itemCodeLen = itemCode.length()+1;
                    serialNumber = sn.substring(itemCodeLen); // 截取item_code后的部分
                }else if ("4".equals(isYuanfeng)) {
                    //远峰 客户料号+日期+流水号
                    String ymd = new SimpleDateFormat("yyMMdd").format(new Date());
                    sn = supItemCode + ' ' + ymd + "0" + packNum_1;
                    int itemCodeLen = supItemCode.length()+1;
                    serialNumber = sn.substring(itemCodeLen); // 截取item_code后的部分
                } else {
                    //默认的 物料号+年月日+流水号
                    sn = itemCode + ' ' + today + "-HR" + packNum_1;
                    int itemCodeLen = itemCode.length()+1;
                    serialNumber = sn.substring(itemCodeLen); // 截取item_code后的部分
                }

                log.info("[远峰标签-----sn:"+sn);

                //组装基础信息
                ScElectricalMeasurementPrint emPrint = new ScElectricalMeasurementPrint();
                emPrint.setId(SyncBase.GetUUid());
                emPrint.setDeptId(userPrincipal.getDeptId());
                emPrint.setCreateUser(userPrincipal.getUserId());
                emPrint.setCreateTime(new Date());
                emPrint.setDataAuth(userPrincipal.getDataAuth());
                emPrint.setDataVersion(0L);
                emPrint.setBatchNo(batchNo);
                emPrint.setItemCode(itemCode);
                emPrint.setEmSn(sn);
                emPrint.setVersion(version);
                emPrint.setSerialNumber(serialNumber);
                emPrint.setTemplateId(templateId);
                emPrint.setSerialNumber(serialNumber);
                emPrint.setDeviceNo(deviceNo);
                emPrint.setDcBatchNo(dcBatchNo);
                //保存
                ServiceFacade.getDaoSupport().insert(emPrint);

                //拆标签产品自动过站
//                groupId_2 = (String) list2.get(0).get("group_id");
//                coAreaId = (String) list2.get(0).get("area_id1");
//                groupName_2 = (String) list2.get(0).get("group_name");
//                log.info("[电测获取条码接口-----group_id:"+groupId_2);
//                log.info("[电测获取条码接口-----area_id1:"+coAreaId);
//                log.info("[电测获取条码接口-----groupName_2:"+groupName_2);
//
//                WipTrackingLot lot = new WipTrackingLot();
//                lot.setMoId(String.valueOf(list1.get(0).get("mo_id")));
//                lot.setGroupId(groupId_2);
//                lot.setGroupName(String.valueOf(groupName_2));
//                lot.setWorkStationId(coAreaId);
//                lot.setProSn(sn);
//                lot.setReportUser(userPrincipal.getUserId());
//                lot.setWorkTimes(new BigDecimal("0"));
//                lot.setOkQty(new BigDecimal("1"));
//                lot.setRemark("对标标签");
//                log.info("[电测获取条码接口-----lot:"+lot);
//                SaveElectricalTestDataImpl saveImpl = new SaveElectricalTestDataImpl();
//                saveImpl.saveTracking(lot);
            }
            //结束批次码流程
//            sql = "UPDATE t_wip_tracking SET route_end = 'Y' WHERE pro_sn = ? ";
//            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ batchNo });
            // 事务提交
            transactionManager.commit(transactionStatus);
        }catch (Exception e){
            map.put("code","2");
            map.put("msg","生成失败");
            map.put("batchNo",null);
            transactionManager.rollback(transactionStatus);
            return map;
        }
        map.put("code","1");
        map.put("msg","生成成功");
        map.put("batchNo",batchNo);
        map.put("data",list);
        return map;
    }


    /**
     * 对标标签过站
     * @param data test
     * @return
     */
    public Map<String,Object> dbTransit(JSONObject data, UserPrincipal userPrincipal){

        Map<String,Object> map = new HashMap<String,Object>();
        String batchNo = data.getString("batchNo");   //批次码
        String dcBatchNo = data.getString("dcBatchNo");   //电测批次，一个批次分多次打，新增的标识
        try{
            //查询条码是否在电测，未在电测不允许打码,查询当前工序的下道工序 ljl
            String sql= "SELECT t2.id as mo_id,t2.area_id as parent_id,t3.group_real_seq,t3.tech_id,t1.group_code FROM t_wip_tracking t1 " +
                    "LEFT JOIN t_pm_mo_base t2 ON t2.mo_number = t1.mo_number " +
                    "LEFT JOIN t_co_technics_route_group t3 on t1.group_code = t3.group_code AND t2.tech_id = t3.tech_id " +
                    "WHERE t1.pro_sn = ? ";
            List<Map<String, Object>> list1 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });

            if (list1==null || list1.isEmpty()){
                map.put("code","2");
                map.put("msg","失败，该条码的工序不存在！");
                map.put("batchNo",null);
                return map;
            }

            BigDecimal groupRealSeqBigDecimal = (BigDecimal) list1.get(0).get("group_real_seq");
            int group_real_seq = groupRealSeqBigDecimal.intValue() + 1;
            String techId = (String) list1.get(0).get("tech_id");
            String parentId = (String) list1.get(0).get("parent_id");

            sql = "SELECT t1.id as group_id,t3.id as area_id1, t2.* FROM t_co_technics_route_group t1 " +
                    "LEFT JOIN t_co_group t2 on t1.group_code = t2.group_code " +
                    "LEFT JOIN t_co_area t3 on t3.group_code = t2.group_code " +
                    "WHERE t1.tech_id = ? AND t1.group_real_seq = ? AND t3.PARENT_ID = ?";
            List<Map<String, Object>> list2 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ techId, group_real_seq, parentId});

            String groupId_2 = "";
            String coAreaId = "";
            String groupName_2 = "";
            if (list2==null || list2.isEmpty() || ("N".equals((String)list2.get(0).get("is_dismantle")))){
                map.put("code","2");
                map.put("msg","失败，该条码的工序不属于拆分工序！");
                map.put("batchNo",null);
                return map;
            }

            String sql1 = "SELECT\n" +
                    "    t1.*,\n" +
                    "    t2.item_name,\n" +
                    "    t2.item_code\n" +
                    "FROM\n" +
                    "    t_sc_em_print t1\n" +
                    "LEFT JOIN\n" +
                    "    t_co_item t2 ON t1.item_code = t2.item_code\n" +
                    "LEFT JOIN\n" +
                    "    t_co_item_extend t3 ON t3.item_id = t2.id\n" +
                    "WHERE\n" +
                    "     t1.dc_batch_no =  ?";
            List<Map<String, Object>> scEmList = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[]{ dcBatchNo });

            int totalCount = scEmList.size();//总需要过站的条数

            if (scEmList==null || scEmList.isEmpty()){
                map.put("code","-1");
                map.put("msg","还没出标签！");
                return map;
            }

            for (int i = 0; i < totalCount; i++) {
                String sn = scEmList.get(i).get("em_sn").toString();
                log.info("[对标标签-----sn:"+sn);

                groupId_2 = (String) list2.get(0).get("group_id");
                coAreaId = (String) list2.get(0).get("area_id1");
                groupName_2 = (String) list2.get(0).get("group_name");
                log.info("[电测获取条码接口-----group_id:"+groupId_2);
                log.info("[电测获取条码接口-----area_id1:"+coAreaId);
                log.info("[电测获取条码接口-----groupName_2:"+groupName_2);

                //拆标签产品自动过站
                WipTrackingLot lot = new WipTrackingLot();
                lot.setMoId(String.valueOf(list1.get(0).get("mo_id")));
                lot.setGroupId(groupId_2);
                lot.setGroupName(String.valueOf(groupName_2));
                lot.setWorkStationId(coAreaId);
                lot.setProSn(sn);
                lot.setReportUser(userPrincipal.getUserId());
                lot.setWorkTimes(new BigDecimal("0"));
                lot.setOkQty(new BigDecimal("1"));
                lot.setRemark("对标标签");
                SaveElectricalTestDataImpl saveImpl = new SaveElectricalTestDataImpl();
                saveImpl.saveTracking(lot);
            }
            //结束批次码流程
            sql = "UPDATE t_wip_tracking SET route_end = 'Y' WHERE pro_sn = ? ";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ batchNo });
        }catch (Exception e){
            map.put("code","2");
            map.put("msg","过站失败");
            map.put("batchNo",null);
            return map;
        }
        map.put("code","1");
        map.put("msg","过站成功");
        map.put("batchNo",batchNo);
        return map;
    }



    public Map<String, Object> singlePrint(JSONObject data, UserPrincipal userPrincipal){

        Map<String,Object> map = new HashMap<String,Object>();
        String emSn = data.getString("emSn");   //sn
        log.info("[电测获取单个模板ID接口-----emSn:"+emSn);

        String sql = "SELECT * FROM T_SC_EM_PRINT WHERE  em_sn = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ emSn });
        if (list==null || list.isEmpty()){
            map.put("code","-1");
            map.put("msg","失败，该打印信息不存在或已被删除！");
            return map;
        }

        String batchTemplateId = list.get(0).get("template_id").toString();   //获取批次模板ID

        //通过批次模板找到单个模板 
        String sql1 = "SELECT * FROM T_CO_LABEL_TEMPLATE WHERE batch_template_id = ? ";
        List<Map<String, Object>> list1 = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[]{ batchTemplateId });
        if (list1==null || list1.isEmpty()){
            map.put("code","-1");
            map.put("msg","失败，找不到对应的单个模板标签！");
            return map;
        }

        String templateId = list1.get(0).get("id").toString();   //获取单个模板ID

        map.put("code","1");
        map.put("msg","生成成功");
        map.put("templateId",templateId);
        return map;
    }


    public Map<String, Object> printVersion(JSONObject data){
        Map<String,Object> map = new HashMap<String,Object>();
        String proSn = data.getString("batchNo");

        String sql = "SELECT i.item_code, i.print_version FROM t_wip_tracking_lot w \n" +
                "left join T_PM_MO_BASE b on b.id = w.mo_id \n" +
                "left join T_CO_BOM c on b.model_code_id = c.id  \n" +
                "left join T_CO_ITEM i on i.id = c.item_code_id \n" +
                "WHERE  w.pro_sn = ?";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ proSn });
        if (list==null || list.isEmpty()){
            map.put("code","2");
            map.put("msg","失败，不存在该批次信息，请检查批次条码是否存在！");
            map.put("batchNo",null);
            return map;
        }

        String printVersion = list.get(0).get("print_version").toString();   //获取版本号

        map.put("code","1");
        map.put("msg","获取成功");
        map.put("printVersion",printVersion);
        return map;
    }


}
