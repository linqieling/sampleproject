package sync;

import com.more.buss.db.supcusinfo.CoCustomer;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author 林茄玲
 * 2024-11-21
 */
public class SyncCustomer extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncCustomer.class);

    final String tableName = "T_CO_CUSTOMER";

    K3CloudApi client = new K3CloudApi();

    /**
     * ExecutionWorkContext 任务执行上下文
     *  Map<String,Object> params 传人参数
     *  Object result 返回内容
     */
    @Override
    public void execute(ExecutionWorkContext context) throws JobExecutionException {
        // TODO
        LOGGER.info("【客户同步定时任务】：同步客户开始-------------》start");
        getCustomer(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        //getSupplier(2);
        LOGGER.info("【客户同步定时任务】：同步客户结束-------------》end");
    }

    public void getCustomer(int type) throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;

        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"BD_Customer\",");
                sbf.append("\"FieldKeys\":\"FNumber,FName,FShortName ,F_PJTS_Remark_83g,FMODIFYDATE,FCREATEDATE\",");

                if (1==type){
                    String maxCreateTime = getMaxTime(tableName,"ERP_CREATE_TIME","ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"' AND FForbidStatus = 'A' \",");
                }else{
                    String maxEditTime = getMaxTime(tableName,"ERP_EDIT_TIME","ERP_EDIT_TIME");
                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '"+maxEditTime+"' AND FForbidStatus = 'A' \",");
                }
                sbf.append("\"OrderString\":\"FCREATEDATE\",");
                sbf.append("\"TopRowCount\":0,");
                sbf.append("\"StartRow\":"+startPage+",");
                sbf.append("\"Limit\":10000,");
                sbf.append("\"SubSystemId\":\"\"");
                sbf.append(" }");
                //调用接口
                lists = client.executeBillQuery(sbf.toString());
                listInfo.addAll(lists);
                pageIdx++;
            }while (lists != null && lists.size() > 0);
            //执行保存
            saveCustomer(listInfo,type);
        }catch (Exception e){
            LOGGER.error("【供应商同步定时任务】：同步客户失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }

    }


    /**
     * 保存供应商
     * @param listInfo
     * @param type
     */
    public void saveCustomer(List<List<Object>> listInfo,int type){
        List<CoCustomer> coCustomersList = new ArrayList<CoCustomer>();
        for (List<Object> item : listInfo) {
            String supId;
            String custCode = String.valueOf(item.get(0));
            //新增时如果存在，则跳过
            if (type == 1 && StringUtils.isNotBlank(getOldId(tableName,"cust_code",custCode))) continue;

            if (type == 1){
                supId = GetUUid();
            }else {
                supId = getOldId(tableName,"cust_code",custCode);
            }
            CoCustomer coCustomer = new CoCustomer();
            coCustomer.setId(supId);
            coCustomer.setCreateUser(createUser);
            coCustomer.setCreateTime(new Date());
            coCustomer.setDeptId(deptId);
            coCustomer.setDataAuth(dataAuth);
            coCustomer.setErpCreateTime(parseDate(String.valueOf(item.get(5))));
            coCustomer.setErpEditTime(parseDate(String.valueOf(item.get(4))));
            coCustomer.setCustCode(custCode);
            coCustomer.setCustomer(String.valueOf(item.get(1)));
            coCustomer.setCustAbbreviation(String.valueOf(item.get(2)));
            coCustomer.setCustAddress(String.valueOf(item.get(3)));
            coCustomer.setStatus("Y");
            coCustomer.setDataVersion(new Long("0"));
            coCustomersList.add(coCustomer);
        }
        if(type == 1){
            //批量保存
            ServiceFacade.getDaoSupport().insertBatch(coCustomersList);
        }else {
            //批量修改
            ServiceFacade.getDaoSupport().updateBatch(coCustomersList);
        }
    }


}
