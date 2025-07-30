
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.sql.Types;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

/**
 * 
 * @ClassName: AjaxRevokeInfo
 * @Description: 品质检验单--撤销 ded60f928d2b4e068143af69792059d4
 * @author wangxiang
 * @date 2022-11-11 21:23:15
 */
public class AjaxRevokeInfoImpl implements FuncService
{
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
		String docNo = jsonObject.optString("docNo");//单据号
		String dataAuthNow = "";
		//数据库事务
		// JdbcTransactionManager transactionManager
		// =ServiceFacade.getTransactionSupport().getTransactionManager();
		// JdbcTransactionStatus transactionStatus = null;
		try {
			// transactionStatus = transactionManager.getTransaction();
			//单据状态判断(只能撤销送检中，或者送检完成的检验单)
			QmInspectInfo inspectInfo = InspectionDao.queryCurrentInspectInfoById(id);
			if(inspectInfo!=null) {
				dataAuthNow = inspectInfo.getDataAuth();
				if(!("1".equals(inspectInfo.getStatus()) || "2".equals(inspectInfo.getStatus()))) {
					return	(T) Result.fail(ServiceFacade.getMessageSource().getProText("只能撤销送检中，或者送检完成的检验单","default_module"));
				}
			}else {
				return	(T) Result.fail(ServiceFacade.getMessageSource().getProText("获取检验单据失败","default_module"));
			}
			
			//关联单号是否为复检单
			int count = InspectionDao.getRecheckByDocNo(docNo,dataAuthNow);
			if(count > 0) {
			//	InspectionDao.editStockForCancel(dataAuthNow, docNo,"2");
				InspectionDao.editStockForRevoke(dataAuthNow,docNo,"2");
			}
			//IQC判断样本是否已经抽样，已经抽样则需要还样后才可撤销
			if( "1".equals(inspectInfo.getTestStep())) {
				int sampleCount =  InspectionDao.checkItemSnSampleFlag(id);
				if(sampleCount > 0 ) {
					// transactionManager.rollback(transactionStatus);
					return	(T) Result.fail(ServiceFacade.getMessageSource().getProText("检验单存在已经抽样的SN,请先还样","default_module"));
				}
			}
			inspectInfo.setEditUser(userId);
			inspectInfo.setEditTime(DateKit.currentTime());
			inspectInfo.setStatus("6");
//			inspectInfo.setDataAuth(dataAuth);
//			inspectInfo.setDocNo(docNo);
			inspectInfo.setCancelTime(DateKit.currentTime());
			inspectInfo.setCancelUser(userId);
			InspectionDao.editInspectCancelStatus(inspectInfo);
			
			// 如果为FQC单撤销,产品SN流程结束后，未插入下线表的产品SN进行新增插入（是否为FQC单，存储中判断）
			String dataSource = "P_SC_PRODUCT_OFFLINE_FQC";
			int[] outMap = new int[] { Types.VARCHAR};
			Object[] paramArray = new Object[] { dataAuthNow, docNo,  context.getUserPrincipal().getLoginName(), context.getUserPrincipal().getLocale()};
			Object[] executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray, outMap);
			String res = executeProcedure[0].toString();
			if(!res.equals("OK")) {
				// transactionManager.rollback(transactionStatus);
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("撤销失败：","default_module")+ res);
			}
			//事务提交
			// transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			// transactionManager.rollback(transactionStatus);
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("撤销失败","default_module")+e.getMessage());
		}
    	
		
		return (T) Result.success(ServiceFacade.getMessageSource().getProText("撤销成功","default_module"));
	}
}
