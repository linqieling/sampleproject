package moredev.huayang.gatherinfo.dao;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.huayang.ridprint.model.entity.HuayangRidPrint;
import moredev.mesinfo.packagingproduction.model.entity.SuhPackWuma;
import moredev.suhclass.productclass.model.entity.ScFeedingRecordInfo;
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
 *
 * @ClassName: RidPrintDao
 * @Description:华阳打印
 * @author 林茄玲
 * @date 2025-09-09 15:35:57
 */
@Service
public class RidPrintDao {

    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(RidPrintDao.class);


    /**
     * 保存打印信息 
     * @param userPrincipal
     * @param map
     * @return
     * @throws Exception
     */
    public Map<String, Object> saveInfo(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception{

        LOGGER.info("[华阳接口] -----------进入实现类-------------");
        Map<String, Object> resMap = new HashMap<String, Object>();//response

        Object itemCodeObj = map.get("item_code");
        List<?> itemCodes = (List<?>) itemCodeObj;
        String item_id = String.valueOf(itemCodes.get(0)); // 取第一个元素  
        String sql2 = "select * from t_huayang_co_item where id = ?;";
        List <Map<String, Object>> itemList = ServiceFacade.getDaoSupport().queryForMapList(sql2, new Object[] {item_id});
        if (itemList.size() == 0) {
            resMap.put("code","-1");
            resMap.put("msg", "未找到物料");
            return resMap;
        }

        String itemCode = itemList.get(0).get("item_code").toString();
        long shipping =  (Long)(map.get("shipping_date"));

        // 生成当前日期（年月日格式）
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyMMdd");
        String shippingDate = dateFormat.format(shipping);//出货时间年月日
        SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyMM");
        String shippingDate2 = dateFormat2.format(shipping);//出货时间年月
        Date shippingDate3 = new Date(shipping);

        String supCode = String.valueOf(map.get("supplier_id"));
        String supplierItemCode = String.valueOf(map.get("supplier_item_code"));
        Object numObj = map.get("production_num");
        double num_1 = (numObj != null) ? Double.parseDouble(String.valueOf(numObj)) : 0;
        int num = (int)Math.round(num_1);

        //生成3位流水号  
        //查询今天流水号
        String sql = "select * from t_huayang_rid_print where item_code = ? and DATE(create_time) = ? order by create_time DESC limit 1;";
        List <Map<String, Object>>  printList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {itemCode,LocalDate.now()});

        String ridSn = "";
        //截取后3位数
        if (printList.size() != 0) {
            String old_rid_sn = printList.get(0).get("rid_sn").toString();
            int lastFive = Integer.parseInt(old_rid_sn.substring(old_rid_sn.length() - 3));
            String packNum_1 = String.format("%03d", lastFive + 1 % 100);
            ridSn = "A" + itemCode + shippingDate + packNum_1;
        } else {
            String newLastNum = "001"; 
            ridSn = "A" + itemCode + shippingDate + newLastNum;
        }

        String lnSn = supCode+"#"+shippingDate;
        String productionSn = ridSn+"&"+itemCode+"&"+num+"&"+lnSn;
        LOGGER.info("[华阳接口] -----------55555555-------------");
        //保存打印信息
        HuayangRidPrint huayangRidPrint = new HuayangRidPrint();
        huayangRidPrint.setId(SyncBase.GetUUid());
        huayangRidPrint.setCreateTime(new Date());
        huayangRidPrint.setCreateUser(userPrincipal.getUserId());
        huayangRidPrint.setDataAuth(userPrincipal.getDataAuth());

        huayangRidPrint.setProductionSn(productionSn);
        huayangRidPrint.setProductionNum(new BigDecimal(num));
        huayangRidPrint.setHuayangItemId(item_id);
        huayangRidPrint.setItemCode(itemCode);
        huayangRidPrint.setShippingDate(shippingDate3);
        huayangRidPrint.setRidSn(ridSn);
        huayangRidPrint.setSupCode(supCode);
        huayangRidPrint.setSupItemCode(supplierItemCode);
        huayangRidPrint.setLnSn(lnSn);
        daoSupport.insert(huayangRidPrint);

        resMap.put("code","200");
        resMap.put("data", productionSn);
        resMap.put("msg", "保存成功");
        return resMap;
    }

}
