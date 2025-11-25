package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectDetail;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 *
 * @author 苏航
 * 2024-11-28
 */
public class SyncWorkOrder extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncWorkOrder.class);

    //表名
    final String tableName = "T_PM_PROJECT_BASE";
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
        LOGGER.info("【工单同步定时任务】：同步工单开始-------------》start");
        getWorkOrder(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        getWorkOrder(2);
        LOGGER.info("【工单同步定时任务】：同步工单结束-------------》end");
    }


    /**
     *获取工单信息
     * @param type（1，新增，2，修改）
     */
    public void getWorkOrder(int type) throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            do{
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"PRD_MO\",");
                sbf.append("\"FieldKeys\":\"FID,FBillNo,FMaterialId.FNumber,FSpecification,FMaterialName,FBomId,FMODIFYDATE,FCREATEDATE,FUnitId,FWorkShopID.FName,FQty,FPlanFinishDate,FPlanStartDate,FSaleOrderNo,FBillType.FNUMBER,FDocumentStatus,FBomId.FNUMBER,FEnTrustOrgId,FStatus,FSaleOrderEntrySeq,FReqSrc\",");
                if (1==type){
                    String maxCreateTime = getMaxTime(tableName, "ERP_CREATE_TIME", "ERP_CREATE_TIME");
//                    String maxCreateTime = getMaxTimeWhereAnd(tableName,"ERP_CREATE_TIME","PROJECT_TYPE","WWDD01_SYS","ERP_CREATE_TIME");
                    //maxCreateTime = "2025-07-13 12:00:43.067";
                    //sbf.append("\"FilterString\": \" FBillNo = 'MO053506' \",");
                    //sbf.append("\"FilterString\": \" FSaleOrderId = 120870 AND FDocumentStatus = 'C' AND ( FStatus= '4') AND FCancelStatus = 'A'  AND FWorkShopID.FNumber IS NOT NULL \",");
                    //OR  FStatus= '6'
                    sbf.append("\"FilterString\": \" FCREATEDATE >= '"+maxCreateTime+"' AND FDocumentStatus = 'C' AND ( FStatus= '4' ) AND ( FBillType.FNumber = '02' OR FBillType.FNumber = '0201') AND FCancelStatus = 'A'  AND FWorkShopID.FNumber IS NOT NULL \",");
                }else{ 
                    String maxEditTime = getMaxTime(tableName, "ERP_EDIT_TIME", "ERP_EDIT_TIME");
//                    String maxEditTime = getMaxTimeWhereAnd(tableName,"ERP_EDIT_TIME","PROJECT_TYPE","WWDD01_SYS","ERP_EDIT_TIME");
                    //sbf.append("\"FilterString\": \" FMODIFYDATE >= '"+maxEditTime+"' AND FDocumentStatus = 'C' AND FStatus= '4' AND FCancelStatus = 'A' \",");
                    sbf.append("\"FilterString\": \" FMODIFYDATE >= '"+maxEditTime+"'AND FDocumentStatus = 'C' AND  ( FStatus= '4' OR  FStatus= '6') AND (FBillType.FNumber = '02' OR FBillType.FNumber = '0201') AND FCancelStatus = 'A' AND FWorkShopID.FNumber IS NOT NULL  \",");
                }
                //sbf.append("\"FilterString\": \"FBillNo IN('EPB20250721007','EPB20250721007-1') \",");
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
                String resultJson = String.valueOf(lists);
            }while (lists != null && lists.size() > 0);
            saveWorkOrder(listInfo,type);
        }catch (Exception e){
            LOGGER.info("【工单同步定时任务】：同步工单失败，失败报错："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }

    /**
     * 保存工单信息
     * @param listInfo
     * @param type
     */
    public void saveWorkOrder(List<List<Object>> listInfo,int type) {
        List<PmProjectBase> addList = new ArrayList<PmProjectBase>();
        List<PmProjectBase> upList = new ArrayList<PmProjectBase>();
        PmProjectBase projectBase;
        for (List<Object> item : listInfo) {
            projectBase = new PmProjectBase();
            String projectNo = String.valueOf(item.get(1));
            // 工单号以TZ结尾，跳过
            // if (projectNo.endsWith("TZ")) continue;

            String oldId = getOldId(tableName,"project_no",projectNo);
            int forType = type;
            if (forType == 1 && StringUtils.isNotBlank(oldId)) continue;
            String id;
             if(forType == 1){
                 id = GetUUid();
                 projectBase.setStatus("1");
                 projectBase.setReleaseStatus("1");
             }else {
                 id = oldId;
                 if (StringUtils.isBlank(id)){
                     forType = 2;
                 }
             }
            String itemId = getOldId("t_co_item","item_code",String.valueOf(item.get(2)));
//            String factoryFloorId = getOldId("t_co_item","item_code",);
            //LOGGER.info("【工单同步定时任务】：projectNo---------------------》："+projectNo);
            //LOGGER.info("【工单同步定时任务】：area_name---------------------》："+String.valueOf(item.get(9)));
            String sql = "SELECT id FROM t_co_area WHERE area_type = '0' and area_name = ? ";
            List<Map<String,Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{String.valueOf(item.get(9))});
            //LOGGER.info("【工单同步定时任务】：list---------------------》："+list);
            String factoryFloorId = list.get(0).get("id").toString();
            projectBase.setId(id);
            projectBase.setDeptId(deptId);
            projectBase.setCreateUser(createUser);
            projectBase.setCreateTime(new Date());
            projectBase.setDataAuth(dataAuth);
            projectBase.setIsControlSn("N");
            projectBase.setModelVer(String.valueOf(item.get(16)));
            projectBase.setOfoneself("N");
            projectBase.setPackSeq("N");
//            projectBase.setPlanDeliveryDate(parseDate(""));
            projectBase.setPlanEndTime(parseDate(String.valueOf(item.get(11))));
            projectBase.setPlanQty(new BigDecimal(String.valueOf(item.get(10))));
            projectBase.setPlanStart(parseDate(String.valueOf(item.get(12))));
            projectBase.setProductStep("3");
            projectBase.setProductSide("0");
            projectBase.setProjectNo(projectNo);
            projectBase.setProjectType(String.valueOf(item.get(14)));
            projectBase.setProjectSource("5");
            projectBase.setSalesNo(String.valueOf(item.get(13)));
//            projectBase.setCustId("");
            projectBase.setModelCodeId(getBomIdByCreateTime(itemId,String.valueOf(item.get(16))));
            projectBase.setDataVersion(new Long("0"));
            projectBase.setFactoryFloorId(factoryFloorId);
            projectBase.setErpCreateTime(parseDate(String.valueOf(item.get(7))));
            projectBase.setErpEditTime(parseDate(String.valueOf(item.get(6))));
            if (forType == 1){
                addList.add(projectBase);
            }else {
                upList.add(projectBase);
            }
            getWorkOrderDetail(forType,id,projectNo);
        }
        if (addList.size() > 0) ServiceFacade.getDaoSupport().insertBatch(addList);
        if (upList.size() > 0) ServiceFacade.getDaoSupport().updateBatch(upList);
    }
    
    /**
     * 字符串转date
     * @return
     */
    public static Date parseDate(String dateStr) {
        Date date = null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
            // 解析字符串为Date对象
            date = sdf.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date;
    }


    public void getWorkOrderDetail(int type,String projectId,String projectNo) {
        List<PmProjectDetail> addList = new ArrayList<PmProjectDetail>();
        List<PmProjectDetail> upList = new ArrayList<PmProjectDetail>();

        List<List<Object>> listInfo = new ArrayList<>();
        
        StringBuffer sbf = new StringBuffer();
        sbf.append("{ ");
        sbf.append("\"FormId\":\"PRD_PPBOM\",");
        sbf.append("\"FieldKeys\":\"FMaterialID2.FNumber,FMaterialName,FUnitId.FNumber,FStockID.FNumber,FMustQty\",");
        sbf.append("\"FilterString\": \"FMOBillNO = '"+projectNo+"'\",");
        sbf.append("\"OrderString\":\"FCREATEDATE\",");
        sbf.append("\"TopRowCount\":0,");
        sbf.append("\"StartRow\":0,");
        sbf.append("\"Limit\":10000,");
        sbf.append("\"SubSystemId\":\"\"");
        sbf.append(" }");
        //调用接口
        try {
			listInfo = client.executeBillQuery(sbf.toString());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			LOGGER.info("【工单同步定时任务】：查询工单BOM失败，失败报错："+ printError(e));
			try {
				throw new JobExecutionException(e.getMessage());
			} catch (JobExecutionException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		}
        PmProjectDetail projectDetail;
        BigDecimal itemSeq = BigDecimal.ONE;
        for (List<Object> objects : listInfo) {
            projectDetail = new PmProjectDetail();
            String itemId = getOldId("t_co_item","item_code",String.valueOf(objects.get(0)));
            String oldId = getDetailId("T_PM_PROJECT_DETAIL","project_id","item_code_id",projectId,itemId);
            int forType = type;
            //新增时判断是否存在，存在则跳过
            if (forType == 1 && StringUtils.isNotBlank(oldId)) continue;
            
            String outItemId;
            if (forType == 1){
                outItemId = GetUUid();
            }else {
                outItemId = oldId;
                if (StringUtils.isBlank(outItemId)) forType = 2;
            }
            
            projectDetail.setId(outItemId);
            projectDetail.setDeptId(deptId);
            projectDetail.setCreateUser(createUser);
            projectDetail.setCreateTime(new Date());
            projectDetail.setDataAuth(dataAuth);
            projectDetail.setItemCodeId(itemId);
            projectDetail.setItemCode(String.valueOf(objects.get(0)));
            projectDetail.setItemQty(new BigDecimal(String.valueOf(objects.get(4))));
            projectDetail.setItemUnit(String.valueOf(objects.get(2)));
            projectDetail.setProductStep("3");
            projectDetail.setProjectId(projectId);
            projectDetail.setProjectSeq(itemSeq);
            projectDetail.setDataVersion(new Long("0"));
            itemSeq = itemSeq.add(BigDecimal.ONE);
            if (forType == 1){
                addList.add(projectDetail);
            }else {
                upList.add(projectDetail);
            }
        }
        if (addList.size() > 0) ServiceFacade.getDaoSupport().insertBatch(addList);
        if (upList.size() > 0) ServiceFacade.getDaoSupport().updateBatch(upList);
 
    }


}
