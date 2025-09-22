
package sync;

import com.more.buss.db.substitute.CoItemReplace;
import com.more.buss.db.supcusinfo.CoCustomer;
import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
/**
 * 同步金蝶替代方案
 * @author 林茄玲
 * 2025-09-19
 */
public class SyncItemReplace extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncItemReplace.class);

    final String tableName = "T_CO_ITEM_REPLACE";

    K3CloudApi itemReplace = new K3CloudApi();
    
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
   @Override
    public void execute(ExecutionWorkContext context) throws JobExecutionException {

       LOGGER.info("【替代料同步定时任务：开始--------------");

       getItemReplace(1);
       //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。 
       //getItemReplace(2);

       LOGGER.info("【替代料同步定时任务：结束--------------");
      
      
    }


    public void getItemReplace(int type) throws JobExecutionException {
        LOGGER.info("【替代料同步定时任务】：111111111111");
        int pageIdx = 1;
        int pageSize = 1000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null; 

        try {
            do{
                //ENG_Substitution
                int startPage = (pageIdx - 1) * pageSize;
//                int startPage = 1; 
                StringBuffer sbf = new StringBuffer();

                sbf.append("{ ");
                sbf.append("\"FormId\":\"ENG_Substitution\",");
                sbf.append("\"FieldKeys\":\"FID,FNumber,FMODIFYDATE,FCREATEDATE,FSubMaterialID.FNumber,FMaterialID.FNumber\",");
                if (1==type){
                    String maxCreateTime = getMaxTime(tableName,"ERP_CREATE_TIME","ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"'\",");
//                    sbf.append("\"FilterString\": \"FCREATEDATE >= '2025-01-01 00:00:00'\",");
                }else{
                    String maxEditTime = getMaxTime(tableName,"ERP_EDIT_TIME","ERP_EDIT_TIME");
                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '"+maxEditTime+"'\",");
//                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '2025-01-01 00:00:00'\",");
                }
                sbf.append("\"OrderString\":\"FCREATEDATE\",");
                sbf.append("\"TopRowCount\":0,");
                sbf.append("\"StartRow\":"+startPage+",");
                sbf.append("\"Limit\":10000,");
                sbf.append("\"SubSystemId\":\"\"");
                sbf.append(" }");
                String aa = sbf.toString();
                //调用接口
                lists = itemReplace.executeBillQuery(sbf.toString());
                listInfo.addAll(lists);


                pageIdx++;

            }while (lists != null && lists.size() > 0);
            LOGGER.info("【替代料同步定时任务】：获取ERP数据条数 333333------------------》："+listInfo.size());
            //执行保存
            saveItemReplace(listInfo,type);
        } catch (Exception e) {
            LOGGER.info("替换料同步定时任务：同步失败，44失败报错");
            throw new JobExecutionException(e);
        }

    }

    public void saveItemReplace(List<List<Object>> listInfo,int type){
        LOGGER.info("【替代料同步定时任务】：保存方法 ------------------》："+listInfo.size());
        List<CoItemReplace> coItemReplaceList = new ArrayList<CoItemReplace>();
        LOGGER.info("【替代料同步定时任务】：6666 ------------------》："+listInfo);
        for (List<Object> item : listInfo) {
            LOGGER.info("【替代料同步定时任务】：777 ------------------》："+item);
            String replaceId;
            String erpFumber = (String) item.get(1);
            String mainCode = (String) item.get(4);
            String replaceCode = (String) item.get(5);
            String mainItemId = getOldId("t_co_item","item_code",mainCode);
            String replaceItemId = getOldId("t_co_item","item_code",replaceCode);

            //新增时如果存在，则跳过
            if (type == 1 && StringUtils.isNotBlank(getOldId(tableName,"erp_fnumber",erpFumber))) continue;

            if (type == 1){
                replaceId = GetUUid(); 
            }else {
                replaceId = getOldId(tableName,"erp_fnumber",erpFumber);
            }
            CoItemReplace coItemReplace = new CoItemReplace();
            coItemReplace.setId(replaceId);
            coItemReplace.setCreateUser(createUser);
            coItemReplace.setCreateTime(new Date());
            coItemReplace.setDeptId(deptId);
            coItemReplace.setDataAuth(dataAuth);
            coItemReplace.setErpCreateTime(parseDate(String.valueOf(item.get(3))));
            coItemReplace.setErpEditTime(parseDate(String.valueOf(item.get(2))));
            coItemReplace.setDataVersion(new Long("0"));

            coItemReplace.setErpFnumber(erpFumber);
            coItemReplace.setReplaceType("0");
            coItemReplace.setIsValid("Y");
            coItemReplace.setMainItemId(mainItemId);
            coItemReplace.setReplaceItemId(replaceItemId);

            coItemReplaceList.add(coItemReplace);
        }

//        ServiceFacade.getDaoSupport().insertBatch(coItemReplaceList);

        if(type == 1){
            LOGGER.info("【替代料同步定时任务】：55555555");
            //批量保存
            ServiceFacade.getDaoSupport().insertBatch(coItemReplaceList);
        }else {
            LOGGER.info("【替代料同步定时任务】：6666666666666");
            //批量修改
            ServiceFacade.getDaoSupport().updateBatch(coItemReplaceList);
        }
    }


}
