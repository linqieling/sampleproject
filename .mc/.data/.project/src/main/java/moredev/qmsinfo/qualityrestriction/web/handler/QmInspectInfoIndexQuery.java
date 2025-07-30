package moredev.qmsinfo.qualityrestriction.web.handler;

import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractQueryHandlerAdapter;
import com.more.fw.api.buss.wisform.model.DynamicQueryContext;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicQuery;
import com.more.fw.api.buss.wisform.model.vo.dynamic.QueryRowData;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.annotation.DynamicQueryHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.defaultmodule.mrbinfo.model.entity.QmMrbInfo;
/**
 *	IQC 表格查询
 * @author 林桂辉 
 * 2023-04-17
 */
@DynamicQueryHandler(pageCode = "pageQmInspectInfoIndex", areaCode = "tableQmInspectInfoIndex")
public class QmInspectInfoIndexQuery extends AbstractQueryHandlerAdapter {
    /**
     * 数据接收处理,可以得到浏览器提交的body参数
     * <br/>可以做一些Http的头部校验
     *
     * @param context 请求上下文
     * @return 返回请求body字符串
     * @throws Exception
     */
    @Override
    public String dataAccept(OpenRequestContext context) throws Exception {
        return super.dataAccept(context);
    }
    /**
     * 数据绑定处理，可以得到body参数的Java实体实例
     * <br/>可以对请求的数据做些处理，比如根据一些条件进行增减
     *
     * @param context     请求上下文
     * @param requestBody 请求body字符串
     * @return 请求body的实体对象
     * @throws Exception
     */
    @Override
    public DynamicQuery dataBind(OpenRequestContext context, String requestBody) throws Exception {
        return super.dataBind(context, requestBody);
    }
    /**
     * 生成查询上下文
     * <br/>通过请求body生成查询的sql语句的各个组成部分
     *
     * @param context 请求上下文
     * @param query   请求body的实体对象
     * @return 查询上下文实体对象
     * @throws Exception
     */
    @Override
    public DynamicQueryContext buildQueryContext(OpenRequestContext context, DynamicQuery query) throws Exception {
        return super.buildQueryContext(context, query);
    }
    /**
     * 数据有效性校验处理
     * <br/>可以对请求的数据做些校验逻辑
     *
     * @param context 请求上下文
     * @param query
     * @throws Exception
     */
    @Override
    public void dataValidate(OpenRequestContext context, DynamicQuery query) throws Exception {
        super.dataValidate(context, query);
    }
    /**
     * 数据行权限过滤
     * <br/>可以根据数据行列权限配置自行拼接一些过滤条件
     * <br/>例如：queryContext.setSqlWhere(queryContext.getSqlWhere()+" AND dataAuth = '1234'");
     *
     * @param context      请求上下文
     * @param queryContext 查询上下文实体对象
     * @throws Exception
     */
    @Override
    public void dataRowFilter(OpenRequestContext context, DynamicQueryContext queryContext) throws Exception {
        super.dataRowFilter(context, queryContext);
    }
    /**
     * 生成最终的查询的sql
     * <br/>可以改写这个逻辑，返回需要的sql语句
     *
     * @param context      请求上下文
     * @param queryContext
     * @return 最终的sql语句
     * @throws Exception
     */
    @Override
    public String generatorSql(OpenRequestContext context, DynamicQueryContext queryContext) throws Exception {
        return super.generatorSql(context, queryContext);
    }
    /**
     * 查询数据
     *
     * @param context      请求上下文
     * @param queryContext 查询上下文实体对象
     * @param sql          最终的查询语句
     * @param sqlParamMap  查询条件中的参数列表。为了防止sql注入，把sql语句里面的查询条件参数化，sqlParamMap的key是形参名，value是参数值。
     * @return 查询到的结果数据
     * @throws Exception
     */
    @Override
    public PagingResult < QueryRowData > query(OpenRequestContext context, DynamicQueryContext queryContext, String sql, Map < String, Object > sqlParamMap) throws Exception {
        return super.query(context, queryContext, sql, sqlParamMap);
    }
    /**
     * 数据列权限处理
     * <br/>查询结果后处理，可以用于行列数据的过滤，比如根据某些条件置空一些值
     *
     * @param context      请求上下文
     * @param queryContext 查询上下文实体对象
     * @param result       查询到的结果数据
     * @return 查询到的结果数据（可以是新的也可以是旧的）
     * @throws Exception
     */
    @Override
    public List < QueryRowData > dataPermission(OpenRequestContext context, DynamicQueryContext queryContext, List < QueryRowData > result) throws Exception {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List < QueryRowData > datas = super.dataPermission(context, queryContext, result);
        for (int i = 0; i < datas.size(); i++) {
            QueryRowData rowData = datas.get(i);
            Object allotStatusObj = rowData.getItemValue("status");
            Object reviewResultObj = rowData.getItemValue("reviewResult"); //评审结果
            Object testResultObj = rowData.getItemValue("testResult"); //检验结果
            if (allotStatusObj != null) {
                /**
                 * SecondaryInspectionBtn 二次送检
                 * InspectionCompletedBtn 送检完成
                 * AuditBtn 审核
                 * RevocationBtn 撤销
                 * CheckEditBtn 检验编辑
                 * RejectBtn  批退
                 * BadTreatmentBtn 不良处理
                 * OfflineReviewBtn 线下评审
                 * ScreeningBtn 筛选
                 * QueryBtn 查看
                 * */
                String repairStatus = StrKit.toString(allotStatusObj); //状态
                String reviewResult = StrKit.toString(reviewResultObj); //评审结果
                String testResult = StrKit.toString(testResultObj); //检验结果
                if (StrKit.equals(repairStatus, "1")) { //送检中
                    rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", false);
                    rowData.setOperateAclByDocumentElementId("InspectionCompletedBtn", true);
                    rowData.setOperateAclByDocumentElementId("AuditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RevocationBtn", true);
                    rowData.setOperateAclByDocumentElementId("CheckEditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                    rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                    rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                } else if (StrKit.equals(repairStatus, "2")) { //送检完成
                    rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", false);
                    rowData.setOperateAclByDocumentElementId("InspectionCompletedBtn", false);
                    rowData.setOperateAclByDocumentElementId("AuditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RevocationBtn", true);
                    rowData.setOperateAclByDocumentElementId("CheckEditBtn", true);
                    rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                    rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                    rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                } else if (StrKit.equals(repairStatus, "3")) { //检验中
                    rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", false);
                    rowData.setOperateAclByDocumentElementId("InspectionCompletedBtn", false);
                    rowData.setOperateAclByDocumentElementId("AuditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RevocationBtn", false);
                    rowData.setOperateAclByDocumentElementId("CheckEditBtn", true);
                    rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                    rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                    rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                } else if (StrKit.equals(repairStatus, "4")) { //检验完成
                    rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", false);
                    rowData.setOperateAclByDocumentElementId("InspectionCompletedBtn", false);
                    rowData.setOperateAclByDocumentElementId("AuditBtn", true);
                    rowData.setOperateAclByDocumentElementId("RevocationBtn", false);
                    rowData.setOperateAclByDocumentElementId("CheckEditBtn", true);
                    rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                    rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                    rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                } else if (StrKit.equals(repairStatus, "5")) { //已审核					
                    rowData.setOperateAclByDocumentElementId("InspectionCompletedBtn", false);
                    rowData.setOperateAclByDocumentElementId("AuditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RevocationBtn", false);
                    rowData.setOperateAclByDocumentElementId("CheckEditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                    rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                    rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    if (StrKit.isNotBlank(reviewResult)) {
                        rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", false);
                        if (StrKit.equals(reviewResult, "3")) {
                            rowData.setOperateAclByDocumentElementId("RejectBtn", true);
                            rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                            rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                        } else if (StrKit.equals(reviewResult, "2")) {
                            rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                            rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", true);
                            rowData.setOperateAclByDocumentElementId("ScreeningBtn", true);
                        } else {
                            rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                            rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", true);
                            rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                        }
                    } else {
                        if (StrKit.equals(testResult, "1")) {
                            rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", true);
                            rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                            rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", false);
                        } else {
                            rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                            rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", true);
                            rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", true);
                        }
                    }


                    // 2023.11.02 有关联MRB评审单的需要禁用线下评审按钮
                    IWrapper < QmMrbInfo > queryWrapper = WrapperBuilder.create(QmMrbInfo.class)
                        .eq(QmMrbInfo::getDocId, rowData.getItemValue("id").toString());
                    List < QmMrbInfo > list = daoSupport.queryForBeanList(queryWrapper);
                    if (list.size() > 0) {
                        rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    }

                } else if (StrKit.equals(repairStatus, "6")) { //已撤销
                    rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", true);
                    rowData.setOperateAclByDocumentElementId("InspectionCompletedBtn", false);
                    rowData.setOperateAclByDocumentElementId("AuditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RevocationBtn", false);
                    rowData.setOperateAclByDocumentElementId("CheckEditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                    rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                    rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                } else if (StrKit.equals(repairStatus, "7")) { //批退
                    rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", false);
                    rowData.setOperateAclByDocumentElementId("InspectionCompletedBtn", false);
                    rowData.setOperateAclByDocumentElementId("AuditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RevocationBtn", false);
                    rowData.setOperateAclByDocumentElementId("CheckEditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                    rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                    rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                } else if (StrKit.equals(repairStatus, "8")) { //已二次送检
                    rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", false);
                    rowData.setOperateAclByDocumentElementId("InspectionCompletedBtn", false);
                    rowData.setOperateAclByDocumentElementId("AuditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RevocationBtn", false);
                    rowData.setOperateAclByDocumentElementId("CheckEditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                    rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                    rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                } else if (StrKit.equals(repairStatus, "9")) { //筛选完成
                    rowData.setOperateAclByDocumentElementId("SecondaryInspectionBtn", false);
                    rowData.setOperateAclByDocumentElementId("InspectionCompletedBtn", false);
                    rowData.setOperateAclByDocumentElementId("AuditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RevocationBtn", false);
                    rowData.setOperateAclByDocumentElementId("CheckEditBtn", false);
                    rowData.setOperateAclByDocumentElementId("RejectBtn", false);
                    rowData.setOperateAclByDocumentElementId("BadTreatmentBtn", false);
                    rowData.setOperateAclByDocumentElementId("OfflineReviewBtn", false);
                    rowData.setOperateAclByDocumentElementId("ScreeningBtn", false);
                } else {
                    rowData.setOperateAclByDocumentElementId("QueryBtn", true);
                }
            }
        }
        return datas;
    }
}