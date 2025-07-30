
package moredev.qmsinfo.qualityrestriction.modelview.component;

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
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import org.json.JSONObject;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 
 * @ClassName: OfflineReceptionImpl
 * @Description: 品质检验编辑--线下接收  9d88658cb6914df2a83e54593c5e1052
 * @author wangxiang
 * @date 2022-11-16 16:32:10
 */
public class OfflineReceptionImpl  implements FuncService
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
			return (T) Result.fail("参数不能为空");
		}
		
		
		String reviewResult = jsonObject.optString("reviewResult");
		String docNo = jsonObject.optString("docNo");
		String docId = jsonObject.optString("docId");
		
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String deptId =  context.getUserPrincipal().getDeptId();
		String userId = context.getUserPrincipal().getUserId();
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			// 2021.5.13 yy 添加校验是否还样
			List<Map<String, Object>> vrList = CommonMethod.getParameterInfo("QM007", dataAuth);
			if ("1".equals(vrList.get(0).get("VR_VALUE").toString())) {
				int count=InspectionDao.checkReturnUser(docNo, dataAuth);
				if (count>0) {
					 return (T) Result.fail("单号物料SN未还样");
				}
			}
			// 获取品质检验单ID
			Map<String,Object> map = BussMrbInfo.getInspectionId(docId, dataAuth);
			String qmId = null != map.get("ID") ? map.get("ID").toString() : "";
			String testStep = null != map.get("TEST_STEP") ? map.get("TEST_STEP").toString() : "";
			QmInspectInfo inspectInfo = new QmInspectInfo();
			inspectInfo.setId(qmId);
			inspectInfo.setEditUser(userId);
			inspectInfo.setReviewResult(reviewResult);
			inspectInfo.setAuditUser(userId);
			inspectInfo.setEditTime(DateKit.currentTime());
			inspectInfo.setEditUser(userId);
			BussMrbInfo.editInspection(inspectInfo);
			
			if("3".equals(testStep)) {
//				//如果为OQC线下评审 bug 26526
//				/*当检验单结果为NG且已审核时：
//				 *  1.允许线下评审（不需要校验生成配置）；
//				 *  2.让步接收或者部分接收时：母本检验OK或未检验的处理方式=接收，检验NG的SN直接退回仓库，退回的SN库存状态=在库且已检验状态，销售发货单的SN明细自动删除，发货数量自动扣减；
//				 *  3.评审结果=拒收时：检验单下的所有SN直接退回仓库，库存状态=在库，已检验状态
//				*/
//				if (reviewResult.equals("1") || reviewResult.equals("2")) {
//					// 让步接收或部分接收：母本检验OK或未检验的处理方式=接收，检验NG的SN直接退回仓库，退回的SN库存状态=在库且已检验状态，销售发货单的SN明细自动删除，发货数量自动扣减
//					BussMrbInfo.editInspectionparent(docId, dataAuth, "1", userId);
//                 }
//					//拒收时或Ng的SN：直接退回仓库，库存状态=在库，已检验状态
//				   //销售发货单的SN明细自动删除，发货数量自动扣减
//				  InspectionDao.editInspectSnStatus(reviewResult, docId,dataAuth, userId);
//				  
//				  
//				  String res= InspectionDao.editStockCancleInfo( docNo,  dataAuth,userId,context);
//				  if(!res.equals("OK")) {
//                        return (T) Result.fail(res);
//					}
				
				if (reviewResult.equals("1")) {
					// 让步接收 母本检验的处理方式=接收 品质状态改为良品

					BussMrbInfo.editInspectionParentForConcession(docId, userId);
					BussMrbInfo.editStorageByInspP(docId, dataAuth, userId, "0");
					BussMrbInfo.editWipProductOffline(docId);
                 }
					
			}else {
				// zqh 2020.09.18 让步接收和部分接收时生成其他出库单 ，让步接收时修改检验母本表
				if (reviewResult.equals("1")) {// 让步接收

					BussMrbInfo.editInspectionparent(docId, dataAuth, "1",userId);
					InspectionDao.editParentHandleWithRBJS(docId, dataAuth);
				}
				if (reviewResult.equals("1") || reviewResult.equals("2")) {// 让步接收或部分接收 :生成其他出库单
					InspectionDao.automaticAuditwhithMrb(docNo, dataAuth,userId, request,docId);
				}
				
				if (reviewResult.equals("1") && !reviewResult.equals("3")) {// 让步接收
					//获取当前检验单号的样本SN
					String itemSnSql = "select t1.item_sn, t2.connect_doc, t2.item_code_id as item_code\r\n" + 
							"  from T_QM_INSPECT_PARENT_INFO t1\r\n" + 
							"  left join T_QM_INSPECT_INFO t2\r\n" + 
							"    on t1.doc_id = t2.id\r\n" + 
							" where t1.doc_id = ?";
					List<Map<String,Object>> itemSnList =ServiceFacade.getDaoSupport().queryForMapList(itemSnSql, new Object[] {docId});
					itemSnList = MapKeyToUpperCase.upperCaseMapList(itemSnList);
					String itemSn = StrKit.toString(itemSnList.get(0).get("ITEM_SN"));
					String conDoc = StrKit.toString(itemSnList.get(0).get("CONNECT_DOC"));
					String itemCode = StrKit.toString(itemSnList.get(0).get("ITEM_CODE"));
					InspectionDao.excutePoReceive(conDoc,dataAuth,itemCode,docNo,deptId,false,userId);
                    
                    InspectionDao.editParentHandleWithRBJS(docId, dataAuth);
					BussMrbInfo.editWipProductOffline(docId);
				}
				//2024/08/26 lj #39891 筛选完成时也会执行这部分代码，这部分代码注释掉
//				if (testStep.equals("2")) {// 拒收时修改检验母本表下的所有库存物料SN为不良品
//					// 不良品 进入维修
//					List<Map<String, Object>> itemNGSnList = InspectionDao.selInsItemSnByNo(docId, dataAuth, "2");
//					if (itemNGSnList != null && itemNGSnList.size() > 0) {
//						for (int j = 0; j < itemNGSnList.size(); j++) {
//							String proSn = StrKit.toString(itemNGSnList.get(j).get("ITEM_SN"));
//							Map<String, Object> smap = BussFAIInspection.getTrackingInfo(proSn, dataAuth);
//							// 获取不良信息
//							List<Map<String, Object>> repairErrorList = InspectionDao.getRepariError(docId, proSn,
//									dataAuth);
//							if (repairErrorList != null && repairErrorList.size() > 0) {
//								for (int k = 0; k < repairErrorList.size(); k++) {
//									WipError errorModel = new WipError();
//									String uuid = IdKit.fastSimpleUUID();
//									errorModel.setId(uuid);
//									errorModel.setDataAuth(dataAuth);
//									errorModel.setDeptId(dataAuth);
//									errorModel.setCreateUser(userId);
//									errorModel.setCreateTime(DateKit.currentTime());
//									errorModel.setProSn(proSn);
//									errorModel.setMoNumber(StrKit.toString(smap.get("MO_NUMBER")));
//									errorModel.setWorkStationid(StrKit.toString(smap.get("WORK_STATIONID")));
//									errorModel.setWorkStationsn(StrKit.toString(smap.get("WORK_STATIONSN")));
//									errorModel.setErrorCode(repairErrorList.get(k).get("ERROR_CODES").toString());
//									errorModel.setRepairStatus("0");
//									errorModel.setGroupCode(StrKit.toString(smap.get("GROUP_CODE")));
//									errorModel.setErrorSource("3");
//									errorModel.setWdId(StrKit.toString(smap.get("DETAIL_ID")));
//									errorModel.setNgQty(NumberKit.toBigDecimal(smap.get("PRO_QTY").toString()));
//									BussRepair.saveProductError(errorModel);
//								}
//							}
//							// 修改tracking表不良
//							InspectionDao.editTrackingErrorFlag("1", proSn, dataAuth, userId);
//							InspectionDao.editInspectionparentNoHandleResult(docNo, dataAuth, "2", userId, "2");
//							InspectionDao.editEndRoute(dataAuth, proSn);
//							// 清空回流站点
//							BussFAIInspection.editTrackingNextGroup(proSn, dataAuth, "", null, userId);
//						}
//						// 分两次执行 是防止多联板里多个SN存在多个不良 导致多次判断维修
//						// 不良NG是否存在 多联板，存在多联板 则将其一同进入维修
//						for (int z = 0; z < itemNGSnList.size(); z++) {
//							String proSn = StrKit.toString(itemNGSnList.get(z).get("ITEM_SN"));
//							List<Map<String, Object>> snRelidList = InspectionDao.getSnRelidList(proSn, docId,
//									dataAuth);
//							if (snRelidList != null && snRelidList.size() > 0) {// 获取同组别 未批退处理的SN
//								for (int j = 0; j < snRelidList.size(); j++) {
//									String relidSn = StrKit.toString(snRelidList.get(j).get("ITEM_SN"));
//									Map<String, Object> smap = BussFAIInspection.getTrackingInfo(relidSn, dataAuth);
//									QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
//									insParentInfo.setCreateTime(DateKit.currentTime());
//									insParentInfo.setCreateUser(userId);
//									insParentInfo.setDataAuth(dataAuth);
//									insParentInfo.setHandle("2");
//									insParentInfo.setDocId(docId);
//									insParentInfo.setItemSn(relidSn);
//									InspectionDao.editInsParByReplaceSn(insParentInfo, relidSn);
//									InspectionDao.editEndRoute(dataAuth, relidSn);
//									// 清空回流站点
//									BussFAIInspection.editTrackingNextGroup(relidSn, dataAuth, "", null, userId);
//
//								}
//							}
//						}
//					}
//					// if (isEndFlag) {
//					String dataSource = "P_SC_PRODUCT_OFFLINE_FQC";
//					int[] outMap = new int[] { Types.VARCHAR };
//					Object[] paramArray = new Object[] { dataAuth, docNo, context.getUserPrincipal().getLoginName(),
//							context.getUserPrincipal().getLocale() };
//					Object[] executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray,
//							outMap);
//					String res = executeProcedure[0].toString();
//					if (!res.equals("OK")) {
//						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), res);
//					}
//					// }
//				}
			
			}
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("线下评审失败", "default_module"));
		}
		
		return (T) Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
	}
}
