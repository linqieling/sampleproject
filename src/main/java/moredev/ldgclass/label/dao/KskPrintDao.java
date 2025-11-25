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
        int qty = Integer.parseInt(map.get("qty").toString());
        String itemId = map.get("item").toString();

        // 查询packageNo是否存在
        // 查询packageNo是否存在
        String sql = "select count(1) from t_ksk_label_print where package_no = ?";
        long count = daoSupport.queryForLong(sql, new Object[]{packageNo});
        if(count > 0){
            resMap.put("code","0");
            resMap.put("msg", "随机码重复！");
            return resMap;
        }

        // qtyStr Q+字符串qty
        String qtyStr = "Q" + String.valueOf(qty);

        // 保存打印信息
        KskLabelPrint kskLabelPrint = new KskLabelPrint();
        kskLabelPrint.setId(SyncBase.GetUUid());
        kskLabelPrint.setCreateTime(new Date());
        kskLabelPrint.setCreateUser(userPrincipal.getUserId());
        kskLabelPrint.setDataAuth(userPrincipal.getDataAuth());

        kskLabelPrint.setDeliveryNo(deliveryNo);
        kskLabelPrint.setKskCode(kskNo);
        kskLabelPrint.setSupplierNo(supNo);
        kskLabelPrint.setPackageNo(packageNo);
        kskLabelPrint.setQty(new BigDecimal(qty));
        kskLabelPrint.setDeliveryNoScan("N"+deliveryNo);
        kskLabelPrint.setKskCodeScan("P"+kskNo);
        kskLabelPrint.setSupplierNoScan("V"+supNo);
        kskLabelPrint.setPackageNoScan("S"+packageNo);
        kskLabelPrint.setQtyScan(qtyStr);
        kskLabelPrint.setItem(itemId);

        daoSupport.insert(kskLabelPrint);

        resMap.put("code","1");
        resMap.put("data", packageNo);
        resMap.put("msg", "保存成功");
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
