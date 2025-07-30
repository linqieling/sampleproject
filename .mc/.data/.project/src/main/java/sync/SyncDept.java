package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author 苏航
 * 2024-12-06
 */
public class SyncDept extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncDept.class);

    final String tableName = "sy_dept";

    K3CloudApi client = new K3CloudApi();

    /**
     * ExecutionWorkContext 任务执行上下文
     *  Map<String,Object> params 传人参数
     *  Object result 返回内容
     */
    @Override
    public void execute(ExecutionWorkContext context) throws JobExecutionException {
        // TODO
        LOGGER.info("【部门同步定时任务】：同步部门开始-------------》start");
        getDept();
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        //getSupplier(2);
        LOGGER.info("【部门同步定时任务】：同步部门结束-------------》end");
    }

    public void getDept() throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;

        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"BD_Department\",");
                sbf.append("\"FieldKeys\":\"FDEPTID,FNumber,FName,FIsStock\",");
                sbf.append("\"FilterString\": \"FDocumentStatus  = 'C' \",");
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
            saveDept(listInfo);
        }catch (Exception e){
            LOGGER.error("【部门同步定时任务】：同步部门失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }

    }


    /**
     * 保存部门
     * @param listInfo
     */
    public void saveDept(List<List<Object>> listInfo){
        for (List<Object> dept : listInfo) {
            String erpCode = String.valueOf(dept.get(0));
            //已存在直接跳过
            if (StringUtils.isNotBlank(getOldId(tableName,"erp_code",erpCode))) continue;
            String id = GetUUid();
            String deptCode = String.valueOf(dept.get(1));
            String deptName = String.valueOf(dept.get(2));
            String insertSql = "INSERT INTO sy_dept (id,erp_code,name,up_id,is_auth,partition_code,dep_sn,path,data_auth,deleted) " +
                    "VALUES(?,?,?,'FA174AFF136D496A87B65443D22357E3','2','44',?," +
                    "'5f374e50f4b14de2b43227335901bbf2','FA174AFF136D496A87B65443D22357E3','0')";
            ServiceFacade.getDaoSupport().executeSQL(insertSql, new Object[] {id,erpCode,deptName,deptCode});
        }
    }

}