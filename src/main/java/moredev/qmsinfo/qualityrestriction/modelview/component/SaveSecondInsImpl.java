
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
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.qm.mrb.info.BussMrbInfo;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

/**
 * 
 * @ClassName: SaveSecondInsImpl
 * @Description: 品质检验--二次送检118065c1916f4595b9f3d1e91b729c73
 * @author wangxiang
 * @date 2022-11-15 14:07:21
 */
public class SaveSecondInsImpl implements FuncService
{
    @Override
	public <T> T exeFunc(ModelRequestContext context) {

    	HttpServletRequest request = context.getRequest();
    	UserPrincipal  userPrincipal = context.getUserPrincipal();
		// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("参数不能为空","default_module"));
		}
//		String docNo = jsonObject.optString("docNo");
//		String conDoc =  jsonObject.optString("conctDoc");
//		String nowState =  jsonObject.optString("nowState");
//		String docType =  jsonObject.optString("docType");
		
		//检验单主键id
		String id = jsonObject.optString("docId");
		String docNo = jsonObject.optString("docNo");
		
		String userId = context.getUserPrincipal().getUserId();
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String deptId = context.getUserPrincipal().getDeptId();
		String loginName = context.getUserPrincipal().getUserDetails().getLoginName();
		
		QmInspectInfo inspectInfo = InspectionDao.selInsInfoByCode(docNo,dataAuth);
		
		if(inspectInfo!=null) {
			//已审核 或者已经撤销
			if(!("5".equals(inspectInfo.getStatus()) || "6".equals(inspectInfo.getStatus()))) {
				return	(T) Result.fail(ServiceFacade.getMessageSource().getProText("只能送检已审核,已撤销的检验单","default_module"));
			}else {
				//如果已审核需要检验结果不合格
				if("5".equals(inspectInfo.getStatus()) && "1".equals(inspectInfo.getTestResult())){
					return	(T) Result.fail(ServiceFacade.getMessageSource().getProText("只能送检不合格的检验单","default_module"));
				}
			}
		}else {
			return	(T) Result.fail(ServiceFacade.getMessageSource().getProText("获取检验单据失败","default_module"));
		}
		
		String conDoc = inspectInfo.getConnectDoc();
		String nowState = inspectInfo.getStatus();
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			List<Object> relist = null;
			if (nowState.equals("6")) {
//				Map<String, Object> map = InspectionDao.getInsPectByDocNo(docNo, dataAuth);
				List<Map<String, Object>> list = InspectionDao.selInsItemSnByNo(id, dataAuth);
				if (null != list && list.size() > 0) {
					for (int j = 0; j < list.size(); j++) {
						// if (list.get(j).get("DOC_TYPE").toString() == "3") {
						// 修改 使用equal() 方法进行值比较
						if ("3".equals(list.get(j).get("DOC_TYPE").toString())) {
							return (T) Result.fail(ServiceFacade.getMessageSource().getProText("库存复检单生成的品质检验单不允许二次送检","default_module"));
						}
						relist = InspectionDao.addNewDocNo(inspectInfo.getTestStep(), inspectInfo.getSendDept(),
										inspectInfo.getItemCodeId(),inspectInfo.getItemCodeId(), list.get(j).get("ITEM_SN").toString(),
										list.get(j).get("ITEM_QTY").toString(), conDoc, loginName, dataAuth,deptId,
										inspectInfo.getAreaSn(), "2", context.getUserPrincipal().getLocale());
						
						if (!relist.get(1).equals("OK")) {
						//	modelService.getConnection().rollback();
//							return modelAction.alertParentInfo(modelAction.getText(relist.get(1)));
							
							return (T) Result.fail(relist.get(1).toString());
						}
					}
					String insdoc = (String) relist.get(0);

					InspectionDao.updaterecheckIqc(userId, insdoc, dataAuth, conDoc);// 修改复检单的检验单

				}else {
//					return modelAction.alertParentInfo(modelAction.getText("该品质检验单已无检验数据不允许二次送检"));
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("该品质检验单已无检验数据不允许二次送检","default_module"));
				}
				// 2020 10 21 WZY 修改库存信息
				InspectionDao.updateStockForSecond(userId, "", "N", dataAuth, docNo);
				int count = InspectionDao.getRecheckByDocNo(conDoc, dataAuth);
				if (count > 0) {
					InspectionDao.editStockForCancel(dataAuth, conDoc, "13");
				}
			} else {
				int count = InspectionDao.selInsSumDocNo(docNo, dataAuth);
				String newDocNo = docNo + "-" + count;
				InspectionDao.insertInsPect(id, dataAuth, newDocNo,userId);
				InspectionDao.insertMidItem(id, dataAuth, newDocNo,userId);
				InspectionDao.insertParentInfo(id, dataAuth, newDocNo,userId);
				InspectionDao.insertschemeInfo(id, dataAuth, newDocNo,userId);
				count = InspectionDao.getRecheckByDocNo(conDoc, dataAuth);
				if (count > 0) {
					InspectionDao.editStockForCancel(dataAuth, conDoc, "13");
					InspectionDao.updaterecheckIqc(userId, newDocNo, dataAuth, conDoc);// 修改复检单的检验单
				}
				// 2020 10 21 WZY 修改库存信息
				InspectionDao.updateStockForSecond(userId, "", "N", dataAuth, docNo);
			}

//			QmInspectInfo inspectInfo = new QmInspectInfo();
			inspectInfo.setEditUser(userId);
			inspectInfo.setEditTime(DateKit.currentTime());
			inspectInfo.setStatus("8");
			inspectInfo.setDataAuth(dataAuth);
			inspectInfo.setDocNo(docNo);
			InspectionDao.editInspectStatus(inspectInfo);
			BussMrbInfo.delMrbInfo(docNo, dataAuth);
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("送检失败","default_module"));
		}
		return  (T) Result.success(ServiceFacade.getMessageSource().getProText("送检成功","default_module"));
	}
}
