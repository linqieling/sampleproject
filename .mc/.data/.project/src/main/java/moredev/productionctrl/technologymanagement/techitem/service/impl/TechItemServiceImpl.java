package moredev.productionctrl.technologymanagement.techitem.service.impl;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.CollKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CotechItemVo;
import moredev.productionctrl.technologymanagement.techitem.service.TechItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TechItemServiceImpl implements TechItemService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TechItemServiceImpl.class);
    DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    @Override
    public void addCotechItemSub(List<CoTechItemSub> coTechItemSub) {
        // TODO Auto-generated method stub

        daoSupport.insert(coTechItemSub.toArray());

    }

    @Override
    public void addCotechItem(List<CoTechItem> coTechItems) {
        LOGGER.info("coTechItems:{}");
        daoSupport.insert(coTechItems.toArray());

    }

    @Override 
    public void deleteAllModelCodeId(String modelCodeId, String productStep, List<String> productSideList,List<String> groupIdList) {
        IWrapper<CoTechItem> create = WrapperBuilder.create(CoTechItem.class);
        create.eq("MODEL_CODE_ID", modelCodeId);
        create.eq("PRODUCT_STEP", productStep);
        if (CollKit.isNotEmpty(productSideList)) {
            create.in("PRODUCT_SIDE", productSideList);
        }
        if (CollKit.isNotEmpty(groupIdList)) {
            create.in("GROUP_ID", groupIdList);
        }
        List<CoTechItem> queryForBeanList = daoSupport.queryForBeanList(create);
        daoSupport.delete(create);
        queryForBeanList.forEach(i -> {
            IWrapper<CoTechItemSub> createItemSub = WrapperBuilder.create(CoTechItemSub.class);
            createItemSub.eq("TI_ID", i.getId());
            daoSupport.delete(createItemSub);
        });

    }

    @Override
    public CoTechItem querytCoTechItem(String id) {
        // TODO Auto-generated method stub
        return null;

    }

    @Override
    public List<CotechItemVo> queryCoTechItemSub(String id, String productStep) {
        // TODO Auto-generated method stub
        String sql = "SELECT A.ASSY_SEQ,A.CONTROL_QTY,A.ITEM_CODE_ID,A.TIPS_MSG,A.IS_OPTIONAL,B.GROUP_ID,B.PRODUCT_SIDE,C.ITEM_CODE,C.ITEM_NAME  " +
                " FROM T_CO_TECH_ITEM_SUB A left join T_CO_TECH_ITEM B ON A.TI_ID=B.ID "
                + " LEFT JOIN T_CO_ITEM C ON A.ITEM_CODE_ID=C.ID "
                + " LEFT JOIN T_CO_GROUP D ON D.ID = B.GROUP_ID "
                + "WHERE MODEL_CODE_ID=? AND D.PRODUCT_STEP = ? ";
        List<CotechItemVo> queryForBeanList = daoSupport.queryForBeanList(sql, new Object[]{id, productStep},
                CotechItemVo.class);
        return queryForBeanList;
    }

    @Override
    public List<CotechItemVo> queryCoTechItemSub(String modelCodeId, String productStep, List<String> productSideList,List<String>  groupIdList) {
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("modelCodeId", modelCodeId);
        requestMap.put("productStep", productStep);

        String sql = "SELECT\n" +
                "\tT3.ITEM_CODE,\n" +
                "\tT4.GROUP_NAME,\n" +
                "\tT5.VALUE AS PRODUCT_SIDE,\n" +
                "\tT6.VALUE AS PRODUCT_STEP,\n" +
                "\tT8.ITEM_CODE AS MODEL_CODE,\n" +
                "\tT7.MODEL_VER \n" + 
                "FROM\n" +  
                "\tT_CO_TECH_ITEM_SUB T1\n" +
                "\tLEFT JOIN T_CO_TECH_ITEM T2 ON T2.ID  =T1.TI_ID\n" +
                "\tLEFT JOIN T_CO_ITEM T3 ON T3.ID = T1.ITEM_CODE_ID \n" +
                "\tLEFT JOIN T_CO_GROUP T4 ON T4.ID = T2.GROUP_ID\n" +
                "\tINNER JOIN SY_DICT_VAL T5 ON T2.PRODUCT_SIDE = T5.CODE \n" +
                "\tAND T5.DICT_CODE = 'PRODUCT_SIDE' \n" +
                "\tINNER JOIN SY_DICT_VAL T6 ON T2.PRODUCT_STEP = T6.CODE \n" +
                "\tAND T6.DICT_CODE = 'PRODUCT_STEP' \n" +
                "\tINNER JOIN T_CO_BOM T7 ON T7.ID = T2.MODEL_CODE_ID\n" +
                "\tINNER JOIN T_CO_ITEM T8 ON T7.ITEM_CODE_ID = T8.ID\n" +
                "\tWHERE MODEL_CODE_ID = :modelCodeId \n" +
                "\tAND T4.PRODUCT_STEP = :productStep\n";
        if (CollKit.isNotEmpty(productSideList)) {
            sql += "\tAND T2.GROUP_ID  in (:groupIdList) "; 
            requestMap.put("groupIdList", groupIdList);
        }
        if (CollKit.isNotEmpty(productSideList)) {
            sql += "\tAND T2.PRODUCT_SIDE in (:productSideList) ";
            requestMap.put("productSideList", productSideList);
        }

        List<CotechItemVo> queryForBeanList = daoSupport.queryForBeanList(sql, requestMap,
                CotechItemVo.class);
        return queryForBeanList;
    } 
}
