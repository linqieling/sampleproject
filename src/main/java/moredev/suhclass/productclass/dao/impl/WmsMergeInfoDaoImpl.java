package moredev.suhclass.productclass.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.suhclass.productclass.dao.WmsMergeInfoDao;
import moredev.suhclass.productclass.model.entity.WmsMergeInfo;
import org.springframework.stereotype.Repository;

import java.util.Collections;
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
    public List<Map<String, Object>> getWmsMergeInfoListNew(String itemSn,String mergeType,String type){
        String sql = "";
        //单根箱合并
        if (type.equals("2")) {
            sql = "SELECT\n" +
                    "\tMAX(t2.id) AS id,                \n" +
                    "\tMAX(t2.item_code) AS item_code,\n" +
                    "\tMAX(t2.item_name) AS item_name,\n" +
                    "\tMAX(t2.pack_num) AS pack_num,\n" ;

            //1的话找下级明细，2汇总
            if (mergeType.equals("1")){
                sql +=  "\tMAX(t1.pack_second) AS pack_sn,\n" +
                        "\t\tt1.pack_first AS item_sn,\n" ;
            } else {
                sql +=  "\tt1.pack_second AS pack_sn,\n" +
                        "\tMAX(t1.pack_first) AS item_sn,\n" ;
            }

            sql +=  "\t'1' AS status,\n" +
                    "\tMAX(t1.item_lot) AS item_lot,\n" +
                    "\tCOUNT(t1.item_qty) AS item_qty,\n" +
                    "\tMAX(t1.in_doc) AS in_doc\n" +
                    "FROM\n" +
                    "\tt_wms_stock_info t1\n" +
                    "LEFT JOIN t_co_item t2 ON t1.item_code_id = t2.id\n" +
                    "WHERE\n" +
                    "\tt1.pack_second = ? \n" +
                    "GROUP BY\n" ;
//                    "\tt1.pack_first;  ";
            if (mergeType.equals("1")){
                sql += "\tt1.pack_first\n";
            }else {
                sql += "\tt1.pack_second\n";
            }

        } else if (type.equals("3")) {  //单根袋合并
            sql = "SELECT\n" +
                    "\tMAX(t2.id) AS id,                \n" +
                    "\tMAX(t2.item_code) AS item_code,\n" +
                    "\tMAX(t2.item_name) AS item_name,\n" +
                    "\tMAX(t2.item_name) AS item_name,\n" +
                    "\tMAX(t1.pack_second) AS pack_second,\n" ;

            //1的话找下级明细，2汇总
            if (mergeType.equals("1")){
                sql +=  "\tMAX(t1.pack_first) AS pack_sn,\n" +
                        "\t\tt1.item_sn AS item_sn,\n" ;
            } else {
                sql +=  "\tt1.pack_first AS pack_sn,\n" +
                        "\tMAX(t1.item_sn) AS item_sn,\n" ;
            }

            sql +=  "\t'1' AS status,\n" +
                    "\tMAX(t1.item_lot) AS item_lot,\n" +
                    "\tCOUNT(t1.item_qty) AS item_qty,\n" +
                    "\tMAX(t1.in_doc) AS in_doc\n" +
                    "FROM\n" +
                    "\tt_wms_stock_info t1\n" +
                    "LEFT JOIN t_co_item t2 ON t1.item_code_id = t2.id\n" +
                    "WHERE\n" +
                    "\tt1.pack_first = ? \n" +
                    "GROUP BY\n" ;
//                    "\tt1.item_sn;  ";
            if (mergeType.equals("1")){
                sql += "\tt1.item_sn\n";
            }else {
                sql += "\tt1.pack_first\n";
            }
        } else {
            sql = "SELECT\n" +
                    "\tt2.id,\n" +
                    "\tt2.item_code,\n" +
                    "  t2.item_name,\n" +
                    "\tt1.pack_first AS pack_sn,\n" +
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
                    "WHERE\n" ;
            sql += "\tt1.item_sn = ? ";
        }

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


    @Override
    public List<Map<String, Object>> getWmsPackInfoList(String itemSn, String mergeType) {
        String sql = "SELECT\n" +
                "\tt3.id,\n" +
                "\tt3.item_code,\n" +
                "\tt3.item_name,\n" +
                "\tt3.pack_num,\n" +
                "\tt1.pro_sn,\n" +
                "\t'1' status,\n" +
                "\tt1.pro_lot,\n" +
                "\tt1.pro_qty,\n" +
                "\tt1.mo_number\n" +
                "FROM\n" +
                "\tt_wip_tracking t1\n" +
                "\tLEFT JOIN t_co_bom t2 on t1.model_code_id = t2.id\n" +
                "\tLEFT JOIN t_co_item t3 on t2.item_code_id = t3.id\n" +
                "WHERE\n" +
                "\tt1.pro_sn = ?\n" +
                "\tAND t1.route_end = 'Y'\n" +
                "  AND t1.sc_end = 'Y'\t\t";
        return daoSupport.queryForMapList(sql,itemSn);
    }

    @Override
    public List<Map<String, Object>> getContainerInfoList(String itemSn, String mergeType) {
        String sql = "SELECT\n" +
                "\tt4.id,\n" +
                "\tt4.item_code,\n" +
                "\tt4.item_name,\n" +
                "\tt4.pack_num,\n" +
                "\tt1.container_sn pro_sn,\n" +
                "\t'2' status,\n" +
                "\t'' pro_lot,\n" +
                "\tt1.capacity pro_qty,\n" +
                "\tt1.mo_number\n" +
                "FROM\n" +
                "\tt_pack_container_info t1 \n" +
                "\tLEFT JOIN t_pm_project_base t2 on t1.project_id = t2.id\n" +
                "\tLEFT JOIN t_co_bom t3 on t2.model_code_id = t3.id\n" +
                "\tLEFT JOIN t_co_item t4 on t3.item_code_id = t4.id\n" +
                "WHERE\tt1.container_sn = ?";
        return daoSupport.queryForMapList(sql,itemSn);
    }


}