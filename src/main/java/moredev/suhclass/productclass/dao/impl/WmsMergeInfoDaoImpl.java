package moredev.suhclass.productclass.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.suhclass.productclass.dao.WmsMergeInfoDao;
import moredev.suhclass.productclass.model.entity.WmsMergeInfo;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 描述：物料合并信息表Dao接口实现类
 * @author suh
 * 2025-07-31
 */
@Repository
public class WmsMergeInfoDaoImpl extends BaseDaoImpl<WmsMergeInfo> implements WmsMergeInfoDao {

    protected final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    @Override 
    public List<Map<String, Object>> getWmsMergeInfoList(String itemSn,String mergeType) {
        String sql = "SELECT\n" +
                "\tt2.id,\n" +
                "\tt2.item_code,\n" +
                "  t2.item_name,\n" +
                "  t2.pack_num,\n" +
                "\tt1.item_sn,\n";
                if (mergeType.equals("1")){
                    sql += "\t'1' status,\n";
                }else {
                    sql += "\t'2' status,\n";
                }
                sql += "\tt1.item_lot,\n" +
                "\tt1.item_qty,\n" +
                "\tt1.in_doc\n" +
                "FROM\n" +
                "\tt_wms_stock_info t1\n" +
                "LEFT JOIN t_co_item t2 on t1.item_code_id = t2.id\n" +
                "WHERE\n" +
                "\tt1.item_sn = ? ";
        return daoSupport.queryForMapList(sql,itemSn);
    }


    @Override
    public Map<String, Object> mergeCheckNewSnAct(String dataAuth, String newItemSn, String oldItemSn, String oldItemCode, String oldItemCodeId, String newItemCount, String curCmdCode, String deviceSn, String emp, String lang) {
        // TODO Auto-generated method stub
        String proc = "p_w_merge_check_new_sn_act";
        // 存储过程前5个为入参
        Map<String, Object> params = new HashMap<>();
        params.put("m_data_auth", dataAuth);
        params.put("m_new_item_sn", newItemSn);
        params.put("m_old_item_sn", oldItemSn);
        params.put("m_old_item_code", oldItemCode);
        params.put("m_old_item_code_id", oldItemCodeId);
        params.put("m_new_item_count", newItemCount);
        params.put("m_cur_cmd_code", curCmdCode);
        params.put("m_device_sn", deviceSn);
        params.put("m_emp", emp);
        params.put("m_lang", lang);
        Map<String, Object> result = daoSupport.executeProcedure("p_w_merge_check_new_sn_act", params);
        return result;
    }



    @Override
    public Map<String, Object> splitCheckNewSnAct(String oldItemSn, String newItemSn, String dataAuth, String mNum, String oldItemCount, String emp, String curCmdCode, String deviceSn, String lang) {
        // TODO Auto-generated method stub
        String proc = "p_w_merge_check_new_sn_act";
        // 存储过程前5个为入参
        Map<String, Object> params = new HashMap<>();
        params.put("m_old_item_sn", oldItemSn);
        params.put("m_new_item_sn", newItemSn);
        params.put("m_data_auth", dataAuth);
        params.put("m_num", mNum);
        params.put("m_old_item_count", oldItemCount);
        params.put("m_emp", emp);
        params.put("m_cur_cmd_code", curCmdCode);
        params.put("m_device_sn", deviceSn);
        params.put("m_lang", lang);

        Map<String, Object> result = daoSupport.executeProcedure("p_w_split_check_num_act", params);
        return result;
    }

    @Override
    public void addWmsMergeInfo(WmsMergeInfo mergeInfo) {
        daoSupport.insert(mergeInfo);
    }


}