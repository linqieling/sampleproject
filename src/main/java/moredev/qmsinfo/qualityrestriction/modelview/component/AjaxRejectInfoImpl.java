
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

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

/**
 * @author wangxiang
 * @ClassName: AjaxRejectInfo
 * @Description:品质检验单批退 49bbfc2725c041889279b6a2041ccfcf
 * @date 2022-11-14 19:00:39
 */
public class AjaxRejectInfoImpl implements FuncService {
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
                    String itemCode = StrKit
                            .toString(InspectionDao.selInsInfoByCode(docNo[i], dataAuth).getItemCodeId());
                    String connDoc = StrKit
                            .toString(InspectionDao.selInsInfoByCode(docNo[i], dataAuth).getConnectDoc());
                    // 单据状态判断(只能批退已审核且拒收的检验单)
                    QmInspectInfo inspectInfoTemp = InspectionDao.queryCurrentInspectInfoById(id[i]);
                    if (inspectInfoTemp != null) {
                        if (!("5".equals(inspectInfoTemp.getStatus())
                                && "3".equals(inspectInfoTemp.getReviewResult()))) {
                            return (T) Result.fail(ServiceFacade.getMessageSource().getProText("只能批退已审核且拒收的检验单", "default_module"));
                        }
                    } else {
                        return (T) Result.fail(ServiceFacade.getMessageSource().getProText("获取检验单据失败", "default_module", "default_module"));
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
            // 事务提交
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            // 事务回滚
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("批退失败", "default_module") + e.toString());
        }
        return (T) Result.success(ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));
    }
}
