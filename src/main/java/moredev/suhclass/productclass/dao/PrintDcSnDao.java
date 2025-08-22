package moredev.suhclass.productclass.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import moredev.suhclass.productclass.model.entity.ScElectricalMeasurementPrint;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import sync.SyncBase;
import org.json.JSONObject;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PrintDcSnDao {

    private final Log log = LogFactory.getLog(PrintDcSnDao.class);
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 生成电测sn
     * @param data
     * @return
     */
    public Map<String,Object> createDcSn(JSONObject data){
        Map<String,Object> map = new HashMap<String,Object>();
        String deviceNo = data.getString("deviceNo"); //设备编号
        deviceNo = "192.168.10.29";
        String batchNo = data.getString("batchNo");   //批次号
        String version = data.getString("version");   //FK电测打印版本
        String sql = "SELECT ok_qty FROM t_wip_tracking_lot WHERE  pro_sn = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
        if (list==null || list.isEmpty()){
            map.put("code","2");
            map.put("msg","失败，不存在该批次信息，请检查批次条码是否存在！");
            map.put("batchNo",null);
            return map;
        }
        //查询条码是否在电测，未在电测不允许打码
        sql= "SELECT COUNT(1) FROM t_wip_tracking t1 LEFT JOIN t_co_group t2 on t1.group_code "
        		+ "= t2.group_code WHERE t1.pro_sn = ?  AND t2.group_name LIKE '%电测%' ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ batchNo });
//        if (count==0){
//            map.put("code","2");
//            map.put("msg","失败，该条码未在电测站，不能生成条码！");
//            map.put("batchNo",null);
//            return map;
//        }
        int okQty = Integer.parseInt(String.valueOf(list.get(0).get("ok_qty")));
        sql = "SELECT COUNT(1) count FROM t_sc_em_print WHERE batch_no = ? ";
        count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ batchNo });
        if (okQty == count){
            map.put("code","2");
            map.put("msg","失败，批次号已获取上限！");
            map.put("batchNo",null);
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
                "\tt3.item_name \n" +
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
            return map;
        }
        for (int i = 0; i < okQty; i++) {
            String sn;
            String itemId = list.get(0).get("item_id").toString();
            String itemCode = list.get(0).get("item_code").toString();
            String ruleParam = "M_PARAM:'" + itemId;
            String ruleId = "a257401cc3334c05ada1febae4529baa";
            //根据规则ID生成SN
            Map<String, Object> rulelist = new GetSnService().getSnByConfigureId(ruleId, ruleParam, "1", "92cb9e0ea164219de0530c05a0bec331",
                    "FA174AFF136D496A87B65443D22357E3");
            String errMsg = String.valueOf(rulelist.get("errmsg"));
            if (StrKit.isNotBlank(errMsg)) {
                log.error("[电测获取条码接口-----条码生成异常：]---------------》errMsg:"+errMsg);
                map.put("code","2");
                map.put("msg","失败，生成条码异常。异常原因："+errMsg);
                map.put("batchNo",null);
                return map;
            } else {
                List<String> rules = (List<String>) rulelist.get("list");
                sn = rules.get(0);
            }
            //组装基础信息
            ScElectricalMeasurementPrint emPrint = new ScElectricalMeasurementPrint();
            emPrint.setId(SyncBase.GetUUid());
            emPrint.setDeptId("5f374e50f4b14de2b43227335901bbf2");
            emPrint.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
            emPrint.setCreateTime(new Date());
            emPrint.setDataAuth("FA174AFF136D496A87B65443D22357E3");
            emPrint.setDataVersion(0L);
            emPrint.setBatchNo(batchNo);
            emPrint.setItemCode(itemCode);
            emPrint.setEmSn(sn);
            emPrint.setVersion(version);
            emPrint.setDeviceNo(deviceNo);
            //保存
            ServiceFacade.getDaoSupport().insert(emPrint);
        }
        //结束批次码流程
        sql = "UPDATE t_wip_tracking SET route_end = 'Y' WHERE pro_sn = ? ";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ batchNo });

        map.put("code","1");
        map.put("msg","生成成功");
        map.put("batchNo",batchNo);
        map.put("data",list);
        return map;
    }

}
