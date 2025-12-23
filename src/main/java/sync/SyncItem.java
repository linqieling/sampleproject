package sync;
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.sdk.ServiceFacade;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 * @author 苏航
 * 2024-11-19
 */
public class SyncItem extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncItem.class);

    //表名
    final String tableName = "T_CO_ITEM";
    //金蝶连接对象
    K3CloudApi client = new K3CloudApi();

    /**
     * ExecutionWorkContext 任务执行上下文
     *  Map<String,Object> params 传人参数
     *  Object result 返回内容
     */
    @Override
    public void execute(ExecutionWorkContext context) throws JobExecutionException {
        // TODO
        LOGGER.info("【物料同步定时任务】：同步物料开始-------------》start");
        //getItem(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        getItem();
        LOGGER.info("【物料同步定时任务】：同步物料结束-------------》end");
    }

    /**
     * 从ERP拉取物料信息
     */
    public void getItem() throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists;
        try {
            //循环读取数据
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuilder sbf = new StringBuilder();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"BD_MATERIAL\",");
                sbf.append("\"FieldKeys\":\"FMATERIALID,FNumber,FName,FSpecification,FErpClsID,FCategoryID,FMaterialGroup.FNumber,FMODIFYDATE,FCREATEDATE,FBaseUnitId.FNumber,FMinStock,FMaxStock,FSafeStock,FExpPeriod,FOnlineLife,FMinPackCount,F_PJTS_Remark_tzk,F_PJTS_Text_83g,F_PJTS_Remark_tzk,F_LXVA_TEXT_APV,F_LXVA_TEXT_TZK,F_LXVA_INTEGER_CA9, F_LXVA_TEXT_QTR1\",");
                //if (1==type){
                //    String maxCreateTime = getMaxTime(tableName,"ERP_CREATE_TIME","ERP_CREATE_TIME");
                //    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"' AND FForbidStatus = 'A'\",");
                //}else{
                    String maxEditTime = getMaxTime(tableName,"ERP_EDIT_TIME","ERP_EDIT_TIME");
                    //String maxEditTime = "2025-08-01";
                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '").append(maxEditTime).append("' AND FForbidStatus = 'A'\",");
                //}
                sbf.append("\"OrderString\":\"FCREATEDATE\","); 
                sbf.append("\"TopRowCount\":0,");
                sbf.append("\"StartRow\":").append(startPage).append(",");
                sbf.append("\"Limit\":10000,");
                sbf.append("\"SubSystemId\":\"\"");
                sbf.append(" }");
                //调用接口
                lists = client.executeBillQuery(sbf.toString());
                listInfo.addAll(lists);
                pageIdx++;
            }while (!lists.isEmpty());
            LOGGER.info("【物料同步定时任务】：获取ERP数据条数 ------------------》：{}", listInfo.size());
            //调用保存
            saveItem(listInfo);
        }catch (Exception e){
            LOGGER.error("【物料同步定时任务】：同步物料失败，失败报错：{}", printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存物料信息
     */
    public void saveItem(List<List<Object>> list){
        List<CoItem> coItemsAdd = new ArrayList<>();
        List<CoItemExtend> coItemExtendsAdd = new ArrayList<>();
        List<CoItem> coItemsEdit = new ArrayList<>();
        List<CoItemExtend> coItemExtendsEdit = new ArrayList<>();
        CoItem coItem;
        CoItemExtend coItemExtend;
        for (List<Object> item : list) {
            int forType = 0;
            coItem = new CoItem();
            coItemExtend = new CoItemExtend();
            String itemCode = String.valueOf(item.get(1));

            //获取旧id
            String itemId = getOldId(tableName,"item_code",itemCode);
            String itemDetailId = getOldId("t_co_item_extend","item_id",itemId);
            if (StringUtils.isEmpty(itemId)){
                itemId = GetUUid();
                itemDetailId = GetUUid();
                forType = 1;
            }
            
            //新增时如果存在，则跳过 
            //if (forType == 1 && StringUtils.isNotBlank(getOldId(tableName,"item_code",itemCode))) continue;
            
            coItem.setId(itemId);
            coItem.setCreateUser(createUser);
            coItem.setCreateTime(new Date());
            coItem.setDataAuth(dataAuth);
            coItem.setItemName(String.valueOf(item.get(3)));
            coItem.setItemCode(itemCode);
            //coItem.setItemSpec(String.valueOf(item.get(3)));
            coItem.setMasterid(new BigDecimal(String.valueOf(item.get(0))));
            coItem.setUnit(String.valueOf(item.get(9)));
            coItem.setAbcType("1");
            coItem.setItemGenre(String.valueOf(item.get(6)));
            coItem.setErpCreateTime(parseDate(String.valueOf(item.get(8))));
            coItem.setErpEditTime(parseDate(String.valueOf(item.get(7))));
            coItem.setDeptId(deptId);
            coItem.setSupItemCode(String.valueOf(item.get(17)));
            coItem.setSupCode(String.valueOf(item.get(18)));
            coItem.setKsk(String.valueOf(item.get(22)));
            //coItems.add(coItem);
            coItemExtend.setId(itemDetailId);
            coItemExtend.setDeptId(deptId);
            coItemExtend.setItemId(itemId);
            coItemExtend.setCreateUser(createUser);
            coItemExtend.setAbcType("1");
            coItemExtend.setCreateTime(new Date());
            coItemExtend.setDataAuth(dataAuth);
//            coItemExtend.setSupplierId("");
            coItemExtend.setMinStock(new BigDecimal(String.valueOf(item.get(10))));
            coItemExtend.setMaxStock(new BigDecimal(String.valueOf(item.get(11))));
            coItemExtend.setItemAttr("1");
            coItemExtend.setMinPack(new BigDecimal(String.valueOf(item.get(15))));
            coItemExtend.setDullCycle(new BigDecimal(String.valueOf(item.get(13))));
            coItemExtend.setCycleRemind(new BigDecimal(String.valueOf(item.get(14))));
            coItemExtend.setUnit(String.valueOf(item.get(9)));
            coItemExtend.setItemGenre(String.valueOf(item.get(6)));

            BigDecimal stockCycle = parseBigDecimal(item.get(19));
            BigDecimal cycleRemind = parseBigDecimal(item.get(20));
            BigDecimal holenumber = parseBigDecimal(item.get(21));
            coItemExtend.setStockCycle(stockCycle);
            coItemExtend.setCycleRemind(cycleRemind);
            coItemExtend.setHolenumber(holenumber);
            //coItemExtends.add(coItemExtend);
            if (forType == 1){
                coItemsAdd.add(coItem);
                coItemExtendsAdd.add(coItemExtend);
            }else {
                coItemsEdit.add(coItem);
                coItemExtendsEdit.add(coItemExtend);
            }
        }
        if(!coItemsAdd.isEmpty()){
            //批量保存
            ServiceFacade.getDaoSupport().insertBatch(coItemsAdd);
            ServiceFacade.getDaoSupport().insertBatch(coItemExtendsAdd);
        }
        if(!coItemsEdit.isEmpty()){
            //批量修改
            ServiceFacade.getDaoSupport().updateBatch(coItemsEdit);
            ServiceFacade.getDaoSupport().updateBatch(coItemExtendsEdit);
        }
    }

    private static BigDecimal parseBigDecimal(Object obj) {
        try {
            return obj == null ? BigDecimal.ZERO : new BigDecimal(obj.toString().trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }


}