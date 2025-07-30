package moredev.suhclass.gatherinfo.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import moredev.mesinfo.packagingproduction.model.entity.SuhPackWuma;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sync.SyncBase;
import java.text.SimpleDateFormat;
import java.util.Random;
import java.util.Date;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.math.BigDecimal;


/**
 *
 * @ClassName: WumaPackBuss
 * @Description:保存检测信息1
 * @author suh
 * @date 2025-02-14 15:35:57
 */
@Service
public class WumaPackBuss {

    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(WumaPackBuss.class);


    /**
     * 保存无码包装记录信息
     * @param userPrincipal
     * @param map
     * @return
     * @throws Exception
     */
    public Map<String, Object> saveWumaPack(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception{
        LOGGER.info("[无码包装接口] -----------进入实现类-------------");
        // 生成当前日期（年月日格式）
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy.MM.dd");
        String current_date = dateFormat.format(new Date());

        // 生成4位随机数（不足补零）   
        Random random = new Random();
        int random_num = random.nextInt(10000);
        String formatted_random = String.format("%04d", random_num);

        Map<String, Object> resMap = new HashMap<String, Object>();//response

//        Object productCodeObj = map.get("productCode");
//        List<?> productCodes = (List<?>) productCodeObj;
//        String item_id = String.valueOf(productCodes.get(0)); // 取第一个元素 

        Object productCodeObj = map.get("productCode");
        String item_id;

        if (productCodeObj instanceof List) {
            // 如果是 List，取第一个元素
            item_id = String.valueOf(((List<?>) productCodeObj).get(0));
        } else {
            // 否则直接当成字符串
            item_id = String.valueOf(productCodeObj);
        }


        String weight = String.valueOf(map.get("weight"));
        String production_num_str = String.valueOf(map.get("production_num"));
        BigDecimal production_num = new BigDecimal(production_num_str);

        LOGGER.info("[无码包装接口] -----------物料ID-------------" + item_id);
        //获取物料信息
        String sql = "select * from t_co_item where item_code = ? ";
		List<Map<String, Object>> itemList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ item_id  });

        if (itemList == null || itemList.isEmpty()) {
            throw new RuntimeException("未找到物料信息，id=" + item_id);
        }


        String item_code = String.valueOf(itemList.get(0).get("item_code"));
        String production_sn = item_code + "-" + current_date + "-" + formatted_random + "-" + production_num;

        LOGGER.info("[无码二维码sn] -----------" + production_sn);

        //填充测试数据
        SuhPackWuma network = new SuhPackWuma();
        network.setId(SyncBase.GetUUid());
        network.setDeptId(userPrincipal.getDeptId());
        network.setCreateUser(userPrincipal.getUserId());
        network.setCreateTime(new Date());
        network.setDataAuth(userPrincipal.getDataAuth());
        network.setDataVersion(new Long("0"));

        network.setProductionSn(production_sn);
        network.setProductionNum(production_num);
        network.setItemId(item_id);
        network.setItemCode(item_code);
        network.setWeight(weight);
        //保存
		daoSupport.insert(network);

        resMap.put("code","200");
        resMap.put("data", production_sn);
        resMap.put("msg", "保存成功");
        return resMap;
    }

}
