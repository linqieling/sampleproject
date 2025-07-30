package sync;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.sdk.ServiceFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;

/**
*
* @author 苏航
* 2024-11-19
*/
public class SyncItemBasicInfo extends SyncBase implements Job {

	private static final Logger LOGGER = LoggerFactory.getLogger(SyncItemBasicInfo.class);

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
        LOGGER.info("【物料基础信息同步定时任务】：同步物料基础信息开始-------------》start");
        getItemGroup();
        getItemUnit();
        getProjectType();
        LOGGER.info("【物料基础信息同步定时任务】：同步物料基础信息结束-------------》end");
    }
	    
    /**
     * 从ERP拉取物料分组信息
     */
	public void getItemGroup() throws JobExecutionException {
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            int startPage =0;
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"SAL_MATERIALGROUP\",");
            sbf.append("\"FieldKeys\":\"fnumber,fname\",");
            sbf.append("\"FilterString\": \"\",");
            sbf.append("\"OrderString\":\"\",");
            sbf.append("\"TopRowCount\":0,");
            sbf.append("\"StartRow\":"+startPage+",");
            sbf.append("\"Limit\":10000,");
            sbf.append("\"SubSystemId\":\"\"");
            sbf.append(" }");
            //调用接口
            lists = client.executeBillQuery(sbf.toString());
            listInfo.addAll(lists);
            saveDictDetail(listInfo,"ITEM_GENRE");
        }catch (Exception e){
            LOGGER.error("【物料同步定时任务】：同步物料失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
	}

    /**
     * 获取erp物料单位
     * @throws JobExecutionException 
     */
    public void getItemUnit() throws JobExecutionException{
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            int startPage =0;
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"BD_UNIT\",");
            sbf.append("\"FieldKeys\":\"FNumber,FName\",");
            sbf.append("\"FilterString\": \"FForbidStatus = 'A'\",");
            sbf.append("\"OrderString\":\"\",");
            sbf.append("\"TopRowCount\":0,");
            sbf.append("\"StartRow\":"+startPage+",");
            sbf.append("\"Limit\":10000,");
            sbf.append("\"SubSystemId\":\"\"");
            sbf.append(" }");
            //调用接口
            lists = client.executeBillQuery(sbf.toString());
            listInfo.addAll(lists);
            saveDictDetail(listInfo,"ITEM_UNIT");
        }catch (Exception e){
            LOGGER.error("【物料单位同步定时任务】：同步物料单位失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 获取erp工单类型
     * @throws JobExecutionException
     */
    public void getProjectType() throws JobExecutionException{
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            int startPage =0;
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"BOS_BillType\",");
            sbf.append("\"FieldKeys\":\"FNumber,FName,FBillFormID.FNumber\",");
            sbf.append("\"FilterString\": \"FDocumentStatus  = 'C' AND FBillFormID.FNumber = 'PRD_MO'\",");
            sbf.append("\"OrderString\":\"\",");
            sbf.append("\"TopRowCount\":0,");
            sbf.append("\"StartRow\":"+startPage+",");
            sbf.append("\"Limit\":10000,");
            sbf.append("\"SubSystemId\":\"\"");
            sbf.append(" }");
            //调用接口
            lists = client.executeBillQuery(sbf.toString());
            listInfo.addAll(lists);
            saveDictDetail(listInfo,"PROJECT_TYPE");
        }catch (Exception e){
            LOGGER.error("【工单类型同步定时任务】：同步工单类型失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存
     * @param listInfo
     */
	public void saveDictDetail(List<List<Object>> listInfo,String dictCode) {
	    //先删除旧数据
        String delSql = "DELETE FROM sy_dict_val WHERE dict_code = ?  ";
        ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] {dictCode});
        for (List<Object> item : listInfo) {
            String dictValCode = String.valueOf(item.get(0));
            String dictVal = String.valueOf(item.get(1));
            String createTime = getCurrDateStr();
            String insertSql = "INSERT INTO sy_dict_val(dict_val_id, dict_id, dict_code, code, value, disp_indx, is_disp, is_selc, is_del, is_edit, " +
                    "create_user, create_time, dept_id, data_auth, no_translation) " +
                    "VALUES('"+GetUUid().replaceAll("-","")+"',(select dict_id from sy_dict WHERE code = '"+dictCode+"'),'"+dictCode+"','"+dictValCode+"','"+dictVal+"'" +
                    ",0,'1','1','0','0','92cb9e0ea164219de0530c05a0bec331', TO_DATE('"+createTime+"', 'YYYY-MM-DD HH24:MI:SS')," +
                    "'5f374e50f4b14de2b43227335901bbf2','FA174AFF136D496A87B65443D22357E3','0')\n" +
                    "\n";
            ServiceFacade.getDaoSupport().executeSQL(insertSql, new Object[] {});
        }
	}


	    
	
}
