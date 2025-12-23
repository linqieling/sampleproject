package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.sql.Types;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @ClassName: AjaxRevokeInfo
 * @Description: 品质检验单--撤销 ded60f928d2b4e068143af69792059d4
 * @author wangxiang
 * @date 2022-11-11 21:23:15
 */
public class AjaxRevokeInfoImpl implements FuncService
{
	private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	// 修复：Logger关联当前类（原关联AjaxExamineInfoImpl，日志分类不准确）
	private static Logger logging = LoggerFactory.getLogger(AjaxRevokeInfoImpl.class);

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
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("参数不能为空","default_module"));
		}

		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		String id = jsonObject.optString("id");//单据id 
		String docNo = jsonObject.optString("docNo");//单据号（单个）
		String connectDoc = jsonObject.optString("connectDoc", "");// 关联单号
		String dataAuthNow = "";

		try {
			// 1. 单据状态判断(只能撤销送检中，或者送检完成的检验单：状态1/2)
			QmInspectInfo inspectInfo = InspectionDao.queryCurrentInspectInfoById(id);
			if(inspectInfo!=null) {
				dataAuthNow = inspectInfo.getDataAuth();
				// 修复：逻辑判断优化，更简洁
				if(!"1".equals(inspectInfo.getStatus()) && !"2".equals(inspectInfo.getStatus())) {
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("只能撤销送检中，或者送检完成的检验单","default_module"));
				}
			}else {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("获取检验单据失败","default_module"));
			}

			// 2. 关联单号是否为复检单，若是则更新库存
			int count = InspectionDao.getRecheckByDocNo(docNo, dataAuthNow);
			if(count > 0) {
				InspectionDao.editStockForRevoke(dataAuthNow, docNo, "2");
			}

			// 3. IQC判断：样本是否已抽样，已抽样则禁止撤销（需先还样）
			if("1".equals(inspectInfo.getTestStep())) {
				int sampleCount = InspectionDao.checkItemSnSampleFlag(id);
				if(sampleCount > 0 ) {
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("检验单存在已经抽样的SN,请先还样","default_module"));
				}
			}

			// 4. 更新检验单状态为「撤销」（状态6）
			inspectInfo.setEditUser(userId);
			inspectInfo.setEditTime(DateKit.currentTime());
			inspectInfo.setStatus("6");// 撤销状态
			inspectInfo.setCancelTime(DateKit.currentTime());
			inspectInfo.setCancelUser(userId);
			InspectionDao.editInspectCancelStatus(inspectInfo);

			// 5. FQC单撤销：执行存储过程，处理产品SN下线逻辑
			String dataSource = "P_SC_PRODUCT_OFFLINE_FQC";
			int[] outMap = new int[] { Types.VARCHAR };
			Object[] paramArray = new Object[] {
					dataAuthNow,
					docNo,
					context.getUserPrincipal().getLoginName(),
					context.getUserPrincipal().getLocale()
			};
			Object[] executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray, outMap);
			String res = executeProcedure[0].toString();
			if(!"OK".equals(res)) {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("撤销失败：","default_module") + res);
			}

			// ========== 核心修改：添加connectDoc非空判断，为空则跳过后续逻辑 ==========
			if (StrKit.isNotBlank(connectDoc)) { // 仅当connectDoc不为null、不为空字符串时，才执行领料单更新逻辑
				// 6. 关键：更新关联领料单（WmsReceiveDoc）的检验状态
				Boolean status = true;
				IWrapper<WmsReceiveDoc> query = WrapperBuilder.create(WmsReceiveDoc.class);
				query.eq(WmsReceiveDoc::getDocNo, connectDoc);
				query.eq(WmsReceiveDoc::getDocType, "DJ02");
				WmsReceiveDoc wmsReceiveDoc = daoSupport.find(query);//获取对应的领料单
				logging.info("关联单号：{}", connectDoc); // 修复：日志格式化输出，更规范

				if(wmsReceiveDoc!=null){
					IWrapper<QmInspectInfo> qw = WrapperBuilder.create(QmInspectInfo.class);
					qw.eq(QmInspectInfo::getConnectDoc, connectDoc);
					List<QmInspectInfo> qmInspectInfos = daoSupport.findAll(qw);

					// ========== 移除未定义变量docNos，适配单个单据 ==========
					// 因是单个单据撤销，无需数组遍历，直接判断是否存在并添加
					if (StrKit.isNotBlank(docNo)) {
						boolean isExist = false;
						// 判断当前撤销单据是否已在查询结果中
						for (QmInspectInfo qmInspectInfo : qmInspectInfos) {
							if (docNo.equals(qmInspectInfo.getDocNo())) {
								isExist = true;
								break;
							}
						}
						// 若不存在，手动添加（状态为6：撤销，属于完结状态）
						if (!isExist) {
							QmInspectInfo currentRevokeInfo = new QmInspectInfo();
							currentRevokeInfo.setDocNo(docNo);
							currentRevokeInfo.setStatus("6"); // 修复：撤销操作状态为6，非5
							qmInspectInfos.add(currentRevokeInfo);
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
						// 逻辑：既不是5（审核通过）、也不是6（撤销）、也不是7（作废）→ 未完结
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
			} else {
				// 可选：添加日志提示，便于排查
				logging.info("关联单号connectDoc为空，跳过领料单（WmsReceiveDoc）状态更新逻辑");
			}

		} catch (Exception e) {
			// 修复：日志打印异常详情，便于排查
			logging.error("检验单撤销失败，单据号：{}，异常信息：", docNo, e);
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("撤销失败","default_module") + e.getMessage());
		}

		return (T) Result.success(ServiceFacade.getMessageSource().getProText("撤销成功","default_module"));
	}
}