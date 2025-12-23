package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.qm.mrb.info.BussMrbInfo;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author wangxiang
 * @ClassName: AjaxRejectInfo
 * @Description:品质检验单批退 49bbfc2725c041889279b6a2041ccfcf
 * @date 2022-11-14 19:00:39
 */
public class AjaxRejectInfoImpl implements FuncService {
    private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    // 修复：Logger关联当前类（原关联AjaxExamineInfoImpl，日志分类不准确）
    private static Logger logging = LoggerFactory.getLogger(AjaxRejectInfoImpl.class);

    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        HttpServletRequest request = context.getRequest();
        // 表单数据
        String jsonStr = context.getRequestPostData(request);
        // 参数据校验
        JSONObject jsonObject = null;
        if (!StrKit.isEmpty(jsonStr)) {
            jsonObject = new JSONObject(jsonStr);
        } else {
            return (T) Result.fail(ServiceFacade.getMessageSource().getProText("参数不能为空", "default_module"));
        }

        String dataAuth = context.getUserPrincipal().getDataAuth();
        String userId = context.getUserPrincipal().getUserId();
        String deptId = context.getUserPrincipal().getDeptId();

        String ids = jsonObject.optString("id", "");// id
        String itemCodes = jsonObject.optString("itemCode", "");
        String docNos = jsonObject.optString("docNo", "");
        String itemQtys = jsonObject.optString("itemQty", "");
        String conDocNos = jsonObject.optString("conDocNo", "");

        String[] docNo = new String[]{};
        String[] conDocNo = new String[]{};
        String[] id = new String[]{};
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        String aaa = "";

        try {
            transactionStatus = transactionManager.getTransaction();

            if (StrKit.isNotBlank(docNos)) {
                id = ids.split(",");
                docNo = docNos.split(",");
                conDocNo = conDocNos.split(",");
                QmInspectInfo inspectInfo = new QmInspectInfo();
                inspectInfo.setDataAuth(dataAuth);

                for (int i = 0; i < docNo.length; i++) {
                    String itemQty = StrKit.toString(InspectionDao.selInsInfoByCode(docNo[i], dataAuth).getSendQty());
                    String itemCode = StrKit.toString(InspectionDao.selInsInfoByCode(docNo[i], dataAuth).getItemCodeId());
                    String connDoc = StrKit.toString(InspectionDao.selInsInfoByCode(docNo[i], dataAuth).getConnectDoc());

                    // 单据状态判断(只能批退已审核且拒收的检验单)
                    QmInspectInfo inspectInfoTemp = InspectionDao.queryCurrentInspectInfoById(id[i]);
                    if (inspectInfoTemp != null) {
                        if (!("5".equals(inspectInfoTemp.getStatus())
                                && "3".equals(inspectInfoTemp.getReviewResult()))) {
                            return (T) Result.fail(ServiceFacade.getMessageSource().getProText("只能批退已审核且拒收的检验单", "default_module"));
                        }
                    } else {
                        return (T) Result.fail(ServiceFacade.getMessageSource().getProText("获取检验单据失败", "default_module"));
                    }

                    inspectInfo.setDocNo(docNo[i]);
                    inspectInfo.setStatus("7");
                    inspectInfo.setEditTime(DateKit.currentTime());
                    inspectInfo.setEditUser(userId);
                    // 修改检验单状态
                    InspectionDao.editInspectStatus(inspectInfo);
                    // crx bug：39638，添加供应商字段
                    InspectionDao.automaticAudit(docNo[i], dataAuth, userId, deptId, true, id[i], inspectInfoTemp.getSupplierId());
                    BussMrbInfo.editInspectionparent(id[i], dataAuth, "2", userId);
                    InspectionDao.editPoAndReceive(itemQty, docNo[i], itemCode, dataAuth, id[i]);

                    // 拒收批退时，生成其他出库单
                    List<Map<String, Object>> selList = InspectionDao.selInsItemSnByNo(id[i], dataAuth, "", "", "");
                    // 若是复检单 将整单下的所有SN都走其他出库单出库
                    int count = InspectionDao.getRecheckByDocNo(connDoc, dataAuth);

                    if (count > 0) {
                        String res = InspectionDao.automaticAuditOther2(docNo[i], dataAuth, userId, request, id[i], inspectInfoTemp.getSupplierId());
                        aaa = "1" + res;
                        if (res.indexOf("OK") == -1) {
                            return (T) Result.fail(ServiceFacade.getMessageSource().getProText("生成其他出库单：", "default_module") + res);
                        }
                        for (int j = 0; j < selList.size(); j++) {
                            InspectionDao.delStockInfoBySn(selList.get(j).get("ITEM_SN").toString(), dataAuth);
                        }
                    } else {
                        String res = InspectionDao.automaticAuditOther(docNo[i], dataAuth, userId, request, id[i], inspectInfoTemp.getSupplierId());
                        aaa = "2" + res;
                        if (res.indexOf("OK") == -1) {// !"OK".equals(res)
                            return (T) Result.fail(ServiceFacade.getMessageSource().getProText("生成其他出库单：", "default_module") + res);
                        }
                    }

                    for (int j = 0; j < selList.size(); j++) {
                        InspectionDao.delItemSnBySn(selList.get(j).get("ITEM_SN").toString(), dataAuth);// 移除物料信息表信息
                        // crx bug：37551 修改采购单下达数量
                        InspectionDao.editPoQty(selList.get(j).get("ITEM_SN").toString(), dataAuth);
                    }
                }
            }

            // ========== 修复1：替换未定义变量connectDoc为conDocNos（批量关联单号处理） ==========
            // 仅当conDocNos不为null、不为空字符串时，才执行领料单更新逻辑
            if (StrKit.isNotBlank(conDocNos)) {
                // 遍历所有关联单号（适配批量处理场景）
                String[] connectDocArray = conDocNos.split(",");
                for (String connectDoc : connectDocArray) {
                    // 跳过空的关联单号
                    if (StrKit.isBlank(connectDoc)) {
                        continue;
                    }

                    Boolean status = true;
                    IWrapper<WmsReceiveDoc> query = WrapperBuilder.create(WmsReceiveDoc.class);
                    query.eq(WmsReceiveDoc::getDocNo, connectDoc);
                    query.eq(WmsReceiveDoc::getDocType, "DJ02");
                    WmsReceiveDoc wmsReceiveDoc = daoSupport.find(query);//获取对应的领料单
                    logging.info("关联单号：{}", connectDoc); // 修复：日志格式化输出，更规范

                    if (wmsReceiveDoc != null) {
                        IWrapper<QmInspectInfo> qw = WrapperBuilder.create(QmInspectInfo.class);
                        qw.eq(QmInspectInfo::getConnectDoc, connectDoc);
                        List<QmInspectInfo> qmInspectInfos = daoSupport.findAll(qw);

                        // ========== 修复2：修正docNo（数组）与单个单据号的判断逻辑，适配批量检验单 ==========
                        // 遍历本次批退的检验单号，手动添加未查询到的单据
                        if (docNo != null && docNo.length > 0) {
                            for (String singleDocNo : docNo) {
                                if (StrKit.isBlank(singleDocNo)) {
                                    continue;
                                }
                                boolean isExist = false;
                                // 判断当前批退单据是否已在查询结果中
                                for (QmInspectInfo qmInspectInfo : qmInspectInfos) {
                                    if (singleDocNo.equals(qmInspectInfo.getDocNo())) {
                                        isExist = true;
                                        break;
                                    }
                                }
                                // 若不存在，手动添加（状态为7：批退/作废，属于完结状态）
                                if (!isExist) {
                                    QmInspectInfo currentRejectInfo = new QmInspectInfo();
                                    currentRejectInfo.setDocNo(singleDocNo);
                                    currentRejectInfo.setStatus("7"); // 修复：批退操作状态为7，非6
                                    qmInspectInfos.add(currentRejectInfo);
                                }
                            }
                        }

                        // ========== 状态判断逻辑（非5/6/7则为未完结） ==========
                        for (QmInspectInfo qmInspectInfo : qmInspectInfos) {
                            String inspectStatus = qmInspectInfo.getStatus();
                            // 补充：状态判空，避免空指针
                            if (StrKit.isBlank(inspectStatus)) {
                                status = false;
                                logging.info("当前单据状态为空，单据号：{}", qmInspectInfo.getDocNo());
                                continue;
                            }
                            // 逻辑：既不是5（审核通过）、也不是6（撤销）、也不是7（作废/批退）→ 未完结
                            if (!"5".equals(inspectStatus) && !"6".equals(inspectStatus) && !"7".equals(inspectStatus)) {
                                status = false;
                                logging.info("当前不为完结的状态的单据为：{}，状态：{}", qmInspectInfo.getDocNo(), inspectStatus);
                            }
                        }

                        // 根据判断结果更新领料单状态
                        if (status) {
                            wmsReceiveDoc.setInspectionstatus("3");// 全部完结
                        } else {
                            wmsReceiveDoc.setInspectionstatus("2");// 存在未完结
                        }
                    }

                    // ========== 核心修复3：wmsReceiveDoc判空，避免更新空对象 ==========
                    if (wmsReceiveDoc != null) {
                        daoSupport.update(wmsReceiveDoc);
                    }
                }
            } else {
                // 可选：添加日志提示，便于排查
                logging.info("关联单号conDocNos为空，跳过领料单（WmsReceiveDoc）状态更新逻辑");
            }

            // 事务提交
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            // 事务回滚
            if (transactionStatus != null) {
                transactionManager.rollback(transactionStatus);
            }
            logging.error("品质检验单批退失败，异常信息：", e); // 修复：打印异常详情
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("批退失败", "default_module") + e.getMessage());
        }
        return (T) Result.success(ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));
    }
}  