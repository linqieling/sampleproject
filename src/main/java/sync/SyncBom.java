package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.materialinfo.CoBomDetail;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author 苏航
 * 2024-11-20
 */
public class SyncBom extends SyncBase implements Job {

    private static final Logger log = LoggerFactory.getLogger(SyncBom.class);

    //表名
    final String tableName = "T_CO_BOM";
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
        log.info("【BOM同步定时任务】：同步BOM开始-------------》start");
        getBom(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        getBom(2);
        log.info("【BOM同步定时任务】：同步BOM结束-------------》end");
    }

    /**
     * 从ERP拉取bom信息
     * @param type (1:新增，2:修改)
     */
    public void getBom(int type) throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"ENG_BOM\",");
                sbf.append("\"FieldKeys\":\"FID,FMATERIALID.FNumber,FNumber,FForbidStatus,FMODIFYDATE,FCREATEDATE,FName,FBOMCATEGORY\",");
                if (1==type){
                    String maxCreateTime = getMaxTime(tableName,"ERP_CREATE_TIME","ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '"+maxCreateTime+"'\",");
                    //sbf.append("\"FilterString\": \"FMATERIALID.FNumber = '100.1004.182D.0011' AND FNumber = '100.1004.182D.0011_V1.0'  \",");
                }else{
                    String maxEditTime = getMaxTime(tableName,"ERP_EDIT_TIME","ERP_EDIT_TIME");
                    //sbf.append("\"FilterString\": \"FForbidStatus  = 'A'\",");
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
            saveBom(listInfo,type);
        }catch (Exception e){
            log.error("【Bom同步定时任务】：Bom同步失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存bom信息
     * @param listInfo
     * @param type
     */
    public void saveBom(List<List<Object>> listInfo, int type) throws JobExecutionException {
        List<CoBom> addCoBoms = new ArrayList<CoBom>();
        List<CoBomDetail> addCoBomDetails = new ArrayList<CoBomDetail>();
        List<CoBom> upCoBoms = new ArrayList<CoBom>();
        List<CoBomDetail> upCoBomDetails = new ArrayList<CoBomDetail>();
        CoBom coBom;
        CoBomDetail coBomDetail = new CoBomDetail();
        for (List<Object> item : listInfo) {
            coBom = new CoBom();
            String modelCode = String.valueOf(item.get(1));
            String modelVer = String.valueOf(item.get(2));
            String itemId = getOldId("t_co_item","item_code",modelCode);
            String bomId;
            int forType = type;
            //新增时如果存在，则跳过
            if (forType == 1 && StringUtils.isNotBlank(getBomId(itemId,modelVer))) continue;

            if (forType == 1){
                bomId = GetUUid();
            }else{
                bomId = getBomId(itemId,modelVer);
                if (StringUtils.isBlank(bomId)){
                    bomId = GetUUid();
                    forType = 1;
                }
            }

            //组装bom信息
            coBom.setId(bomId);
            coBom.setDeptId(deptId);
            coBom.setCreateUser(createUser);
            coBom.setCreateTime(new Date());
            coBom.setCbItemCode(modelCode);
            coBom.setModelVer(modelVer);
            coBom.setDataAuth(dataAuth);
            coBom.setIsValid("Y");
            coBom.setItemCodeId(itemId);
            coBom.setDataVersion(new Long("0"));
            coBom.setErpCreateTime(parseDate(String.valueOf(item.get(5))));
            coBom.setErpEditTime(parseDate(String.valueOf(item.get(4))));
            if (forType == 1){
                addCoBoms.add(coBom);
            }else {
                upCoBoms.add(coBom);
            }
            getBomDetail(type,bomId,modelCode,modelVer);
        }

        if (!addCoBoms.isEmpty()){
            //批量保存
            ServiceFacade.getDaoSupport().insertBatch(addCoBoms);
//            ServiceFacade.getDaoSupport().insertBatch(addCoBomDetails);
        }
        if (!upCoBoms.isEmpty()){
            //批量修改
            ServiceFacade.getDaoSupport().updateBatch(upCoBoms);
//            ServiceFacade.getDaoSupport().updateBatch(upCoBomDetails);
        }


    }

    /**
     * 获取bom详情信息
     * @param bomId
     * @param bomCode
     * @param bomVer
     * @return
     */
    public List<CoBomDetail> getBomDetail(int type,String bomId,String bomCode,String bomVer) throws JobExecutionException {
        List<CoBomDetail> coBomDetails = new ArrayList<CoBomDetail>();
        try {
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"ENG_BOM\",");
            sbf.append("\"FieldKeys\":\"FRowId,FReplaceGroup,FMATERIALIDCHILD.FNumber,FCHILDITEMNAME,FCHILDITEMMODEL,FSupplyType,FCHILDUNITID,FNUMERATOR,FDENOMINATOR,FBOMID.FNumber\",");
            sbf.append("\"FilterString\": \"FMATERIALID.FNumber = '"+bomCode+"' AND FNumber = '"+bomVer+"' \",");
            sbf.append("\"OrderString\":\"FCREATEDATE,FReplaceGroup\",");
            sbf.append("\"TopRowCount\":0,");
            sbf.append("\"StartRow\":0,");
            sbf.append("\"Limit\":10000,");
            sbf.append("\"SubSystemId\":\"\"");
            sbf.append(" }");
            List<String> newItemId = new ArrayList<>();
            //调用接口
            List<List<Object>> lists = client.executeBillQuery(sbf.toString());
            for (List<Object> detailObj : lists) {
                int forType = type;
                CoBomDetail coBomDetail = new CoBomDetail();
                String itemId = getOldId("t_co_item","item_code",String.valueOf(detailObj.get(2)));
                String bomDetailId;
                if (forType == 1){
                    bomDetailId = GetUUid();
                }else {
                    bomDetailId = getDetailId("t_co_bom_detail","bom_id","item_code_id",bomId,itemId);
                    if (StringUtils.isEmpty(bomDetailId)){
                        bomDetailId = GetUUid();
                        forType = 1;
                    }
                }
                if (forType == 1 && StringUtils.isNotBlank(getDetailId("t_co_bom_detail","bom_id","item_code_id",bomId,itemId))) continue;
                BigDecimal numerator = new BigDecimal(String.valueOf(detailObj.get(7)));//分子
                BigDecimal denominator = new BigDecimal(String.valueOf(detailObj.get(8)));//分母
                //组装BOM详情
                coBomDetail.setBomId(bomId);
                coBomDetail.setId(bomDetailId);
                coBomDetail.setDeptId(deptId);
                coBomDetail.setCreateUser(createUser);
                coBomDetail.setCreateTime(new Date());
                coBomDetail.setDataAuth(dataAuth);
                coBomDetail.setItemCodeId(itemId);
                coBomDetail.setProductStep("3");
                //用量=分子除分母
                coBomDetail.setItemQty(numerator.divide(denominator, 9, BigDecimal.ROUND_HALF_UP));
                coBomDetails.add(coBomDetail);
                newItemId.add(itemId);
                ServiceFacade.getDaoSupport().insertOrUpdate(coBomDetail);
            }
            String idArr =  newItemId.isEmpty()
                    ? "''"  // 空列表时返回单引号（根据需求调整）
                    : newItemId.stream()
                    .map(id -> "'" + id + "'")
                    .collect(Collectors.joining(","));
            //明细是否有变更，删除erp更改明细
            String sql = "DELETE FROM t_co_bom_detail WHERE bom_id = ? \n" +
                    "AND item_code_id IN(\n" +
                    "SELECT\n" +
                    "\titem_code_id \n" +
                    "FROM\n" +
                    "\tt_co_bom_detail \n" +
                    "WHERE\n" +
                    "\tbom_id = ?\n" +
                    "\tAND item_code_id NOT IN ("+idArr+") \n" +
                    ")\t";
            ServiceFacade.getDaoSupport().executeSQL(sql,bomId,bomId);
        }catch (Exception e){
            log.error("【Bom同步定时任务】：Bom详情同步失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
        return coBomDetails;
    }

}
