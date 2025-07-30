package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 * @author 苏航
 * 2024-11-21
 */
public class SyncSupplier extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncSupplier.class);

    //表名
    final String tableName = "T_CO_SUPPLIER";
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
        LOGGER.info("【供应商同步定时任务】：同步供应商开始-------------》start");
        getSupplier(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        //getSupplier(2);
        LOGGER.info("【供应商同步定时任务】：同步供应商结束-------------》end");
    }

    public void getSupplier(int type) throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"BD_Supplier\",");
                sbf.append("\"FieldKeys\":\"FSupplierId,FNumber,FName,FShortName,FRegisterAddress,FContact,FMobile,FMODIFYDATE,FCREATEDATE\",");
                if (1==type){
                    String maxCreateTime = getMaxTime(tableName,"ERP_CREATE_TIME","ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"'\",");
                }else{
                    String maxEditTime = getMaxTime(tableName,"ERP_EDIT_TIME","ERP_EDIT_TIME");
                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '"+maxEditTime+"'\",");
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
            saveSupplier(listInfo,type);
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
    public void saveSupplier(List<List<Object>> listInfo,int type){
        List<CoSupplier> coSupplierList = new ArrayList<CoSupplier>();
        for (List<Object> item : listInfo) {
            String supId;
            String supplierCode = String.valueOf(item.get(1));
            //新增时如果存在，则跳过
            if (type == 1 && StringUtils.isNotBlank(getOldId(tableName,"supplier_code",supplierCode))) continue;

            if (type == 1){
                supId = GetUUid();
            }else {
                supId = getOldId(tableName,"supplier_code",supplierCode);
            }
            CoSupplier coSupplier = new CoSupplier();
            coSupplier.setId(supId);
            coSupplier.setCreateUser(createUser);
            coSupplier.setCreateTime(new Date());
            coSupplier.setDeptId(deptId);
            coSupplier.setDataAuth(dataAuth);
            coSupplier.setErpCreateTime(parseDate(String.valueOf(item.get(8))));
            coSupplier.setErpEditTime(parseDate(String.valueOf(item.get(7))));
            coSupplier.setSupplierCode(supplierCode);
            coSupplier.setSupplierName(String.valueOf(item.get(2)));
            coSupplier.setSupplierShortname(String.valueOf(item.get(3)));
            coSupplier.setSupplierConpeople(String.valueOf(item.get(5)).equals("null") ? "":String.valueOf(item.get(5)));
            coSupplier.setSupplierPhone(String.valueOf(item.get(6)).equals("null") ? "":String.valueOf(item.get(6)));
            coSupplier.setSupplierAddress(String.valueOf(item.get(4)));
            coSupplier.setIsSyncMl("Y");
            coSupplier.setDataVersion(new Long("0"));
            coSupplierList.add(coSupplier);
        }
        if(type == 1){
            //批量保存
            ServiceFacade.getDaoSupport().insertBatch(coSupplierList);
        }else {
            //批量修改
            ServiceFacade.getDaoSupport().updateBatch(coSupplierList);
        }
    }

}
