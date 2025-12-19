package moredev.ldgclass.label.dao;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.ldgclass.label.model.entity.KskLabelPrint;
import moredev.ldgclass.ljqlabel.model.entity.LjqLabelPrint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sync.SyncBase;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;


/**

 * @author 李帝光
 * @date 2025-11-19
 */
@Service
public class KskPrintDao {
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(KskPrintDao.class);

    // 保存ksk打印信息
    public Map<String, Object> saveKskPrint(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();//response

        String deliveryNo = map.get("deliveryNo").toString();
        String kskNo = map.get("kskNo").toString();
        String supNo = map.get("supNo").toString();
        String packageNo = map.get("packageNo").toString();
        String qty = map.get("qty").toString();
        String itemId = map.get("item").toString();

        // 查询packageNo是否存在
        // 查询packageNo是否存在
        String sql = "select count(1) from t_ksk_label_print where package_no_scan = ?";
        long count = daoSupport.queryForLong(sql, new Object[]{packageNo});
        if(count > 0){
            resMap.put("code","0");
            resMap.put("msg", "KSK条码重复！");
            return resMap;
        }

        // 保存打印信息
        KskLabelPrint kskLabelPrint = new KskLabelPrint();
        kskLabelPrint.setId(SyncBase.GetUUid());
        kskLabelPrint.setCreateTime(new Date());
        kskLabelPrint.setCreateUser(userPrincipal.getUserId());
        kskLabelPrint.setDataAuth(userPrincipal.getDataAuth());

//        kskLabelPrint.setDeliveryNo(deliveryNo);
//        kskLabelPrint.setKskCode(kskNo);
//        kskLabelPrint.setSupplierNo(supNo);
//        kskLabelPrint.setPackageNo(packageNo);
//        kskLabelPrint.setQty(new BigDecimal(qty));
        kskLabelPrint.setDeliveryNoScan(deliveryNo);
        kskLabelPrint.setKskCodeScan(kskNo);
        kskLabelPrint.setSupplierNoScan(supNo);
        kskLabelPrint.setPackageNoScan(packageNo);
        kskLabelPrint.setQtyScan(qty);
        kskLabelPrint.setItem(itemId);
        kskLabelPrint.setTotalId("1111");

        daoSupport.insert(kskLabelPrint);

        resMap.put("code","1");
        resMap.put("data", packageNo);
        resMap.put("msg", "保存成功");
        return resMap;
    }

    // 总箱生成子箱打印信息
    public Map<String, Object> saveKskChild(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();//response

        // 查询未生成子箱的ksk信息
        String sql = "select id, delivery_no, ksk_code, qty, supplier_no_scan, item, sum_qty " +
                "from t_ksk_label_print " +
                "where total_id is null and is_split = '0'" +
                "order by create_time";
        List<Map<String, Object>> sqlMapList = daoSupport.queryForMapList(sql, new Object[]{});
        if (sqlMapList == null || sqlMapList.isEmpty()) {
            resMap.put("code", "1");
            return resMap;
        }

        // 查询今天最大的流水号
        sql = "select package_no_scan from t_ksk_label_print " +
                "where total_id is not null and DATE(create_time) = ? and total_id != '1111' " +
                "order by create_time desc, package_no_scan desc limit 1";
        Map<String, Object> sqlMap = daoSupport.queryForMap(sql, new Object[]{LocalDate.now()});

        String lastNum = "001";

        // 格式化今天的日期"251121"
        String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
        today = today.substring(2);

        if(sqlMap != null && !sqlMap.isEmpty()){
            // 取最后三位数字，并+1
            String lastSn = sqlMap.get("package_no_scan").toString();
            lastNum = lastSn.substring(lastSn.length() - 3);
            lastNum = String.format("%03d", Integer.parseInt(lastNum) + 1 % 1000);
        }
        String packageNoScan = today + lastNum;

        String firstSn;
        String lastSn;


        List<KskLabelPrint> kskList = new ArrayList<KskLabelPrint>();
        // 遍历查询结果，生成子箱打印信息
        for (Map<String, Object> map1 : sqlMapList) {
            firstSn =  "S" + packageNoScan;

            String totalId = map1.get("id").toString();
            String deliveryNo = map1.get("delivery_no").toString();
            String kskCode = map1.get("ksk_code").toString();
            String qty = map1.get("qty").toString();
            String supplierNo = map1.get("supplier_no_scan").toString();
            String item = map1.get("item").toString();
            String sumQty = map1.get("sum_qty").toString();

            // 计算箱数,向上取整
            int boxNum = (Integer.parseInt(sumQty) + Integer.parseInt(qty) - 1) / Integer.parseInt(qty);
            // 计算尾数
            int endNum = Integer.parseInt(sumQty) % Integer.parseInt(qty);

            // 循环，除了最后一箱，都生成子箱打印信息
            for(int i = 0; i < boxNum - 1; i++) {
                KskLabelPrint kskLabelPrint = new KskLabelPrint();
                kskLabelPrint.setId(SyncBase.GetUUid());
                kskLabelPrint.setCreateTime(new Date());
                kskLabelPrint.setCreateUser(userPrincipal.getUserId());
                kskLabelPrint.setDataAuth(userPrincipal.getDataAuth());

                kskLabelPrint.setDeliveryNoScan("N" + deliveryNo);
                kskLabelPrint.setKskCodeScan("P0" + kskCode);
                kskLabelPrint.setSupplierNoScan(supplierNo);
                kskLabelPrint.setPackageNoScan("S" + packageNoScan);
                kskLabelPrint.setQtyScan("Q" + qty);
                kskLabelPrint.setItem(item);
                kskLabelPrint.setTotalId(totalId);

                kskList.add(kskLabelPrint);

                // 更新下一箱条码
                lastNum = String.format("%03d", Integer.parseInt(lastNum) + 1 % 1000);
                packageNoScan = today + lastNum;
            }

            // 最后一箱
            lastSn = "S" + packageNoScan;
            if(endNum == 0) {
                endNum = Integer.parseInt(qty);
            }
            KskLabelPrint kskLabelPrint = new KskLabelPrint();
            kskLabelPrint.setId(SyncBase.GetUUid());
            kskLabelPrint.setCreateTime(new Date());
            kskLabelPrint.setCreateUser(userPrincipal.getUserId());
            kskLabelPrint.setDataAuth(userPrincipal.getDataAuth());

            kskLabelPrint.setDeliveryNoScan("N" + deliveryNo);
            kskLabelPrint.setKskCodeScan("P0" + kskCode);
            kskLabelPrint.setSupplierNoScan(supplierNo);
            kskLabelPrint.setPackageNoScan("S" + packageNoScan);
            kskLabelPrint.setQtyScan("Q" + endNum);
            kskLabelPrint.setItem(item);
            kskLabelPrint.setTotalId(totalId);

            kskList.add(kskLabelPrint);

            // 更新主箱打印信息
            sql = "update t_ksk_label_print set is_split = '1', sn_range = ? where id = ?";
            daoSupport.executeSQL(sql, new Object[]{firstSn + "-" + lastSn, totalId});

            // 更新下一箱条码
            lastNum = String.format("%03d", Integer.parseInt(lastNum) + 1 % 1000);
            packageNoScan = today + lastNum;
        }
        daoSupport.insertBatch(kskList);



        resMap.put("code", "1");
        resMap.put("msg", "成功");
        return resMap;
    }

    // ksk扫描出库,ksk绑定翼连条码
    public Map<String, Object> saveKskToFlSn(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();//response
        String kskPackageNo = map.get("kskSn") != null ? map.get("kskSn").toString() : "";
        String flSn = map.get("flSn") != null ? map.get("flSn").toString() : "";

        if (kskPackageNo.isEmpty() || flSn.isEmpty()){
            resMap.put("code","2");
            resMap.put("msg", "KSK条码或翼连条码不能为空！");
            return resMap;
        }

        // 查询kskPackageNo是否存在
        String sql = "select id, item, fl_sn, ksk_code_scan from t_ksk_label_print where package_no_scan = ?";
        Map<String, Object> sqlMap = daoSupport.queryForMap(sql, new Object[]{kskPackageNo});
        if(sqlMap == null || sqlMap.isEmpty()){
            resMap.put("code","2");
            resMap.put("msg", "KSK条码不存在！");
            return resMap;
        }
        // 判断fl_sn是否为空
        if(sqlMap.get("fl_sn") != null){
            resMap.put("code","2");
            resMap.put("msg", "重复扫描！");
            return resMap;
        }

        String kskId = sqlMap.get("id").toString();
        String item_code = sqlMap.get("item").toString();
        String kskCodeScan = sqlMap.get("ksk_code_scan").toString();

        sql = "SELECT sup_item_code, ksk FROM t_co_item WHERE item_code = ?";
        Map<String, Object> supItemMap = daoSupport.queryForMap(sql, new Object[]{item_code});
        String supItemCode = supItemMap.get("sup_item_code") !=null ? supItemMap.get("sup_item_code").toString():"";
        String ksk = supItemMap.get("ksk") !=null ? supItemMap.get("ksk").toString():"";

        // supItemCode 是否等于 kskCodeScan去掉开头的P0
        if(!supItemCode.equals(kskCodeScan.substring(2)) && !ksk.equals(kskCodeScan.substring(2))){
            resMap.put("code","2");
            resMap.put("msg", "客户料号不一致！");
            resMap.put("kskCodeScan", kskCodeScan);
            resMap.put("supItemCode", supItemCode);
            return resMap;
        }


        // 判断flSn是否包含item_code
        if(!flSn.contains(item_code)){
            sql = "SELECT bm.cb_item_code item_code\n" +
                    "FROM t_wip_tracking_lot lot\n" +
                    "LEFT JOIN t_pm_mo_base mo ON mo.id = lot.mo_id\n" +
                    "LEFT JOIN t_co_bom bm on bm.id = mo.model_code_id\n" +
                    "WHERE lot.pro_sn = ?\n";
            sqlMap = daoSupport.queryForMap(sql, new Object[]{flSn});
            String snItem = sqlMap.get("item_code") !=null ? sqlMap.get("item_code").toString():"";
            if(!snItem.contains(item_code)) {
                resMap.put("code", "2");
                resMap.put("msg", "翼连条码未包含料号！");
                return resMap;
            }
        }


        // 更新kskLabelPrint
        KskLabelPrint kskLabelPrint = new KskLabelPrint();
        kskLabelPrint.setId(kskId);
        kskLabelPrint.setEditTime(new Date());
        kskLabelPrint.setEditUser(userPrincipal.getUserId());
        kskLabelPrint.setFlSn(flSn);

        daoSupport.update(kskLabelPrint);

        resMap.put("code","1");
        resMap.put("msg", "扫描成功！");
        return resMap;
    }

    // 删除ksk打印信息
    public Map<String, Object> delKskPrint(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();//response

        String totalId = map.get("total_id").toString();

        // 删除kskLabelPrint
        String sql = "delete from t_ksk_label_print where total_id = ? and fl_sn is null";
        daoSupport.executeSQL(sql, new Object[]{totalId});

        resMap.put("code","1");
        resMap.put("msg", "删除成功！");
        return resMap;
    }

    // 保存连接器打印信息
    public Map<String, Object> saveLjqPrint(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();//response

        String itemId = map.get("item_id").toString();
        String qty = map.get("qty").toString();
        String productDate = map.get("product_date").toString();
        String orderNo = map.get("order_no").toString();
        String contactNum = map.get("contact_num") != null ? map.get("contact_num").toString() : "";
        String punchDate = map.get("punch_date").toString();
        String palletNo = map.get("pallet_no") != null ? map.get("pallet_no").toString() : "";
        String templateId = map.get("templateId").toString();

        // 查询物料
        String sql = "select item_code, sup_item_code from t_co_item where id = ?";
        Map<String, Object> sqlMap = daoSupport.queryForMap(sql, new Object[]{itemId});
        if(sqlMap.isEmpty()){
            resMap.put("code","0");
            resMap.put("msg", "未找到物料！");
            return resMap;
        }
        String itemCode = sqlMap.get("item_code").toString();
        String supItemCode = sqlMap.get("sup_item_code").toString();

        // 生产时间 时间戳“1763568000000”转化Date类型
        Date productDateObj = new Date(Long.parseLong(productDate));
        // 生产时间 格式化“yyyy.MM.dd”
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd");
        String productDateStr = sdf.format(productDateObj);

        String productionSn = "";
        if (!templateId.equals("77cda5cf20bb45e482ffeb76cae0ea76")) {
            // 查询今天的流水号
            sql = "select production_sn from t_ljq_label_print " +
                    "where product_date = ? and production_item = ? and label_template = ?" +
                    "order by create_time DESC limit 1;";
            sqlMap = daoSupport.queryForMap(sql, new Object[]{productDateObj, itemId, templateId});

            String lastNum = "001";
            if (sqlMap != null && !sqlMap.isEmpty()){
                String lastProductionSn = sqlMap.get("production_sn").toString();
                // 提取流水号，从“21000293 2025.11.10 252-20” 提取 “252”
                lastNum = lastProductionSn.split(" ")[2].split("-")[0];
                // 增加1
                lastNum = String.format("%03d", Integer.parseInt(lastNum) + 1);
            }
            //sn码
            productionSn = supItemCode + " " + productDateStr + " " + lastNum + "-" + qty;
        }else{
            // AZFAK006-S003G 11000077 2025.11.06 Y7F002-1000
            productionSn = itemCode + " " + productDateStr + " " + supItemCode + "-" + qty;
        }

        // 保存打印信息
        String id = SyncBase.GetUUid();
        LjqLabelPrint ljqLabelPrint = new LjqLabelPrint();
        ljqLabelPrint.setId(id);
        ljqLabelPrint.setCreateTime(new Date());
        ljqLabelPrint.setCreateUser(userPrincipal.getUserId());
        ljqLabelPrint.setDataAuth(userPrincipal.getDataAuth());

        ljqLabelPrint.setProductionSn(productionSn);
        ljqLabelPrint.setProductionItem(itemId);
        ljqLabelPrint.setProductionNum(new BigDecimal(qty));
        ljqLabelPrint.setProductDate(productDateObj);
        ljqLabelPrint.setOrderNo(orderNo);
        if (contactNum != null && !contactNum.isEmpty()) {
            ljqLabelPrint.setContactNum(new BigDecimal(contactNum));
        }
        if (punchDate != null && !punchDate.isEmpty()) {
            ljqLabelPrint.setPunchDate(new Date(Long.parseLong(punchDate)));
        }
        ljqLabelPrint.setPalletNo(palletNo);
        ljqLabelPrint.setLabelTemplate(templateId);

        daoSupport.insert(ljqLabelPrint);

        resMap.put("code","1");
//        resMap.put("data", productionSn);
        resMap.put("data", id);
        resMap.put("msg", "保存成功");
        return resMap;
    }
    }
