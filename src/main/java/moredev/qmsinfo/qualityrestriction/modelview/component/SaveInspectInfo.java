package moredev.qmsinfo.qualityrestriction.modelview.component;

import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.qm.mrb.config.BussMrbConfig;
import com.more.mes.base.qm.mrb.info.BussMrbInfo;
import com.more.mes.common.barcode.GetSnService;
import moredev.defaultmodule.mrbinfo.model.entity.QmMrbAuditInfo;
import moredev.defaultmodule.mrbinfo.model.entity.QmMrbInfo;
import moredev.qmsinfo.abnormalquality.dao.BussAbnormalQuality;
import moredev.qmsinfo.abnormalquality.model.entity.CoQeErrorInfo;
import moredev.qmsinfo.abnormalquality.model.entity.CoQeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.ModelQualityError;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectGrade;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import moredev.qualitycenter.abnormalquality.model.entity.CoQeProInfo;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @ClassName: SaveInspectInfo
 * @Description: 品质检验单--保存 9c9a3736a3734deab701dfca84e4dc02
 * @author yy
 * @date 2022-12-21 09:36:12
 */
public class SaveInspectInfo implements FuncService{
	private static final Logger LOGGER = LoggerFactory.getLogger(SaveInspectInfo.class);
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
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();

		String docId = jsonObject.optString("docId", "");//id
		String docNo = jsonObject.optString("docNo","");
		String testStep = jsonObject.optString("testStep","");
		String testResult = jsonObject.optString("testResult","");
		String fileName = jsonObject.optString("filePath","");//文件路径
		String humidity = jsonObject.optString("humidity","");
		String pressure = jsonObject.optString("pressure","");
		String temperature = jsonObject.optString("temperature","");


		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			//获取判定结果和自动审核标志
			Map<String, Object> examineMap = InspectionDao.getToExamine(docNo, dataAuth,testStep);
			String autoFlag = StrKit.toString(examineMap.get("IS_AUTO_AUDIT"));//自动审核
			String judgeMode = StrKit.toString(examineMap.get("JUDGE_MODE"));//自动审核
			String mrbGenType = StrKit.toString(examineMap.get("MRB_GEN_TYPE")); //MRB评审单生成方式
            String ncrGenType = StrKit.toString(examineMap.get("NCR_GEN_TYPE"));//NCR评审单生成方式
			QmInspectInfo inspectInfo = InspectionDao.selInsInfoByCode(docNo, dataAuth);
			String docStatus = StrKit.toString(inspectInfo.getStatus());
			String autoAudit="N";//是否自动审核
			String itemCodeId = StrKit.toString(inspectInfo.getItemCodeId());
			String deptId = StrKit.toString(inspectInfo.getDeptId());
			String conDoc = inspectInfo.getConnectDoc();
			if (StrKit.isNotBlank(humidity)) {
				inspectInfo.setHumidity(new BigDecimal(humidity));
			}
			if (StrKit.isNotBlank(pressure)) {
				inspectInfo.setPressure(new BigDecimal(pressure));
			}
			if(StrKit.isNotBlank(temperature)) {
				inspectInfo.setTemperature(new BigDecimal(temperature));
			}
			inspectInfo.setTestUser(userId);
				if(autoFlag.equals("Y") && judgeMode.equals("2")  && docStatus.equals("4")) {//自动审核
					autoAudit="Y";//自动审核
					inspectInfo.setStatus("5");
					inspectInfo.setAuditUser(userId);
					inspectInfo.setAuditTime(DateKit.currentTime());
					int count = InspectionDao.getRecheckByDocNo(conDoc,dataAuth);
					if(count>0) {
						InspectionDao.editStockInfoByNo(docId, dataAuth);

					}else {
						InspectionDao.editStockInfoByNoWithAudi(docId, dataAuth);
						//检验结果为OK时,改变对应检验单号下检验合格的物料SN状态为在库

						if(testResult.equals("1")) {
							InspectionDao.excutePoReceive(conDoc,dataAuth,itemCodeId,docNo,deptId,false,userId);
						}
					}
					//2024.5.8 hesh 修复bug编号 37607
					//OQC检测，前置维护自动系统生成NCR单据、且自动审核，点击保存可开立NCR单据
	                if(ncrGenType.equals("1") && testStep.equals("3")) {
	                    int qeInfo = InspectionDao.getNCRConfigByItemCode(itemCodeId,
	                            dataAuth);
	                    if (qeInfo > 0) {
	                        // inspectInfo.setIsReview("Y");
	                        List<Map<String, Object>> docList = InspectionDao.getFQCInspectParentInfo(docId, dataAuth);
	                        if (!docList.isEmpty() && docList != null) {
	                            GetSnService gss = new GetSnService();
	                            String ncrDocNo = gss.getNCRDocNum("", "", userId, dataAuth);
	                            ModelQualityError modelQualityError = new ModelQualityError();
	                            modelQualityError.setDocNo(ncrDocNo);// 异常单号
	                            String itemSn = "";
	                            for (int j = 0; j < docList.size(); j++) {
	                                if (j == 0) {
	                                    itemSn = StrKit.toString(docList.get(j).get("ITEM_SN"));
	                                } else {
	                                    itemSn += "," + StrKit.toString(docList.get(j).get("ITEM_SN"));
	                                }
	                            }
	                            modelQualityError.setProSn(itemSn);// 产品SN
	                            modelQualityError
                                		.setModelCode(StrKit.toString(docList.get(0).get("ITEM_CODE_ID")));// 产品料号
	                            modelQualityError
                                		.setModelName(StrKit.toString(docList.get(0).get("ITEM_NAME")));// 产品名称
	                            modelQualityError
	                                    .setModelSpec(StrKit.toString(docList.get(0).get("ITEM_SPEC")));// 产品规格
	                            modelQualityError.setInspectLot(StrKit.toString(docList.get(0).get("DOC_NO")));// 检验批号
	                            modelQualityError.setSubmitQty(NumberKit
	                                    .toBigDecimal(StrKit.toString(docList.get(0).get("SAMPLING_QTY"))));// 送检数量
	                            modelQualityError.setInspectQty(NumberKit
	                                    .toBigDecimal(StrKit.toString(docList.get(0).get("TEST_QTY"))));// 检验数量
	                            modelQualityError.setErrorQty(NumberKit
	                                    .toBigDecimal(StrKit.toString(docList.get(0).get("ERROR_QTY"))));// 不良数量
	                            modelQualityError.setDataAuth(dataAuth);
	                            String outDoc = "";
	                            outDoc = StrKit.toString(docList.get(0).get("CONNECT_DOC"));
	                            String monumerId = StrKit.toString(docList.get(0).get("MO_NUMBER_ID"));
	                            List<Map<String, Object>> errorList = InspectionDao
	                                    .getFQCInspectErrorInfo(docNo, dataAuth);
	                            String[] errorIds = new String[] {};
	                            String errorId = "";
	                            for (int j = 0; j < errorList.size(); j++) {
	                                if (j == 0) {
	                                    errorId = StrKit.toString(errorList.get(j).get("ID"));
	                                } else {
	                                    errorId += "," + StrKit.toString(errorList.get(j).get("ID"));
	                                }
	                            }
	                            if (StrKit.isNotEmpty(errorId)) {
	                                errorIds = errorId.split(",");
	                            }
	                            Map<String, Object> proMap = new HashMap<String, Object>();
	                            String proSn = "";
	                            CoQeInfo QeInfo = new CoQeInfo();
	                            QeInfo.setId(IdKit.fastSimpleUUID());
	                            QeInfo.setDataAuth(context.getUserPrincipal().getDataAuth());
	                            QeInfo.setDeptId(context.getUserPrincipal().getDeptId());
	                            QeInfo.setDocNo(modelQualityError.getDocNo());
	                            QeInfo.setMoNumber(modelQualityError.getMoNumber());
	                            QeInfo.setModelCode( modelQualityError.getModelCode());

								IWrapper<CoBom> wrapper = WrapperBuilder.create(CoBom.class ).eq(CoBom::getItemCodeId, StrKit.toString(docList.get(0).get("ITEM_ID")));
								List<CoBom> coBoms = ServiceFacade.getDaoSupport().queryForBeanList(wrapper);

								QeInfo.setModelCodeId(coBoms.get(0).getId());
	                            QeInfo.setProSn(modelQualityError.getProSn());
	                            QeInfo.setCustId(modelQualityError.getCustId());
	                            QeInfo.setInspectLot(modelQualityError.getInspectLot());
	                            QeInfo.setModelName(modelQualityError.getModelName());
	                            QeInfo.setModelSpec( modelQualityError.getModelSpec());

	                            if(null != modelQualityError.getSubmitQty()) {
	                                QeInfo.setSubmitQty(modelQualityError.getSubmitQty());
	                            }
	                            if(null != modelQualityError.getInspectQty()) {
	                                QeInfo.setInspectQty(modelQualityError.getInspectQty());
	                            }
	                            if(null != modelQualityError.getErrorQty()) {
	                                QeInfo.setErrorQty(modelQualityError.getErrorQty());
	                            }
	                            QeInfo.setAreaSn(modelQualityError.getAreaSn());
	                            QeInfo.setWorkStationid(modelQualityError.getWorkStationId());
	                            QeInfo.setProductStep(modelQualityError.getProductStep());
	                            QeInfo.setCreateTime(DateKit.currentTime());
	                            QeInfo.setCreateUser(context.getUserPrincipal().getUserId());
	                            QeInfo.setDocStatus("1");

	                            ServiceFacade.getDaoSupport().insert(QeInfo);

	                            for (int j = 0; j < docList.size(); j++) {
	                                if(docList.get(j).get("ERROR_QTY") != "0") {
	                                    CoQeProInfo coQeProInfo = new CoQeProInfo();
	                                    coQeProInfo.setDataAuth(dataAuth);
	                                    coQeProInfo.setDeptId(deptId);
	                                    coQeProInfo.setCreateUser(userId);
	                                    coQeProInfo.setCreateTime(DateKit.currentTime());
	                                    coQeProInfo.setDocId(QeInfo.getId());
	                                    coQeProInfo.setId(IdKit.fastSimpleUUID());
	                                    coQeProInfo.setModelCodeId(StrKit.toString(docList.get(j).get("ITEM_CODE_ID")));
	                                    coQeProInfo.setMoNumber(StrKit.toString(docList.get(j).get("MO_NUMBER")));
	                                    coQeProInfo.setProQty((BigDecimal) docList.get(j).get("ERROR_QTY"));
	                                    coQeProInfo.setProSn(StrKit.toString(docList.get(j).get("ITEM_SN")));
	                                    ServiceFacade.getDaoSupport().insert(coQeProInfo);
	                                }
	                            }
	                            for (int j = 0; j < errorList.size(); j++) {
	                                CoQeErrorInfo coQeErrorInfo = new CoQeErrorInfo();
	                                coQeErrorInfo.setDataAuth(dataAuth);
	                                coQeErrorInfo.setDeptId(deptId);
	                                coQeErrorInfo.setCreateUser(userId);
	                                coQeErrorInfo.setCreateTime(DateKit.currentTime());
	                                coQeErrorInfo.setId(IdKit.fastSimpleUUID());
	                                coQeErrorInfo.setQeId(QeInfo.getId());
	                                coQeErrorInfo.setErrorId(StrKit.toString(errorList.get(j).get("ID")));
	                                ServiceFacade.getDaoSupport().insert(coQeErrorInfo);
	                            }
	                            BussAbnormalQuality.editOQCStatusInfo(outDoc, dataAuth);
	                            // 将产品SN插入生产冻结表
	                            for (int k = 0; k < docList.size(); k++) {
	                                String doc_ProSn = StrKit.toString(docList.get(k).get("ITEM_SN"));
	                                BussAbnormalQuality.saveFreezeInfo(doc_ProSn, "", ncrDocNo, userId,
	                                        dataAuth, deptId);
	                                BussAbnormalQuality.saveFreezeLog(doc_ProSn, "", ncrDocNo, userId,
	                                        dataAuth, deptId);
	                            }
	                            BussAbnormalQuality.editFQCStatusInfo(outDoc, dataAuth);
	                        }
	                    } else {
	                        inspectInfo.setIsReview("N");
	                    }
	                }
				}
				if (StrKit.isNotEmpty(testResult)) {
					inspectInfo.setStatus("4");
					inspectInfo.setTestResult(testResult);
					// 2024/07/24 lj #39577 检验完成时增加检验完成时间,检验人
					inspectInfo.setTestEndTime(DateKit.currentTime());
					inspectInfo.setTestUser(userId);
				}else {
					inspectInfo.setTestUser(null);
					if(inspectInfo.getTestResult()!=null) {
						testResult = inspectInfo.getTestResult();
					}else {
						testResult="";
					}
				}
				if(autoFlag.equals("Y")&& mrbGenType.equals("1")&& testResult.equals("2")  && judgeMode.equals("2") && docStatus.equals("4")) {
					int count = BussMrbConfig.selMrbInfoByItemCode(itemCodeId, dataAuth);
					if (count>0 && testStep.equals("1")) {
						inspectInfo.setIsReview("Y");
						GetSnService gss = new GetSnService();
						String mrbDocNo = gss.getMRBDocNum("", "", userId, dataAuth);// 获取MRB单据号
						if (mrbDocNo.indexOf("NG") != -1) {
							transactionManager.rollback(transactionStatus);
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("保存失败", "default_module"));
						}
						QmMrbInfo modelMRBInfo = new QmMrbInfo();
						modelMRBInfo.setDataAuth(dataAuth);
						modelMRBInfo.setDeptId(deptId);
						modelMRBInfo.setDocId(docId);
						modelMRBInfo.setDocNo(mrbDocNo);
						modelMRBInfo.setId(IdKit.fastSimpleUUID());
						modelMRBInfo.setStatus("0");
						modelMRBInfo.setDocSource("2");
						modelMRBInfo.setCreateUser(userId);
						modelMRBInfo.setCreateTime(DateKit.currentTime());
						BussMrbInfo.saveMrbInfo(modelMRBInfo);

						List<Map<String, Object>> defaultAuditUser = BussMrbConfig.getAuditUser(modelMRBInfo.getDataAuth());
						if (defaultAuditUser!=null && defaultAuditUser.size()>0) {
							for (int k = 0; k < defaultAuditUser.size(); k++) {
								String uid = IdKit.fastSimpleUUID();
								QmMrbAuditInfo modelMRBAuditInfo = new QmMrbAuditInfo();
								modelMRBAuditInfo.setId(uid);
								modelMRBAuditInfo.setCreateUser(userId);
								modelMRBAuditInfo.setCreateTime(DateKit.currentTime());
								modelMRBAuditInfo.setDataAuth(dataAuth);
								modelMRBAuditInfo.setDeptId(deptId);
								modelMRBAuditInfo.setMrbId(modelMRBInfo.getId());
								modelMRBAuditInfo.setUserId(defaultAuditUser.get(k).get("USER_ID").toString());
								BussMrbInfo.saveMrbAuditUser(modelMRBAuditInfo);
							}
						}

					}else {
						inspectInfo.setIsReview("N");
					}
				}else if(autoFlag.equals("Y")){
					// 2020 11 -16 zqh 当设置规则MRB评审生成方式为人工开立时 IsReview 也应该为Y
					//2022-10-28 yy 为MRB禁用 IsReview =N  bug:26956
	                int countBan = BussMrbConfig.selMrbInfoByItemCode(itemCodeId, dataAuth);
	                if (countBan>0 ) {
	                   inspectInfo.setIsReview("Y");
	                }else{
	                   inspectInfo.setIsReview("N");
	                }
				}

				if(autoAudit.equals("Y") &&  testResult.equals("1")) {
					BussMrbInfo.editInspectionparent(docId, dataAuth, "1", userId);
					String result = InspectionDao.automaticAuditwhithMrb(docNo, dataAuth,userId, request,docId);
					if (result.indexOf("NG") != -1) {
						transactionManager.rollback(transactionStatus);
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("保存失败", "default_module"));
					}
					if(testStep.equals("3")) {
						InspectionDao.oqcExcuteDelStock(conDoc, dataAuth, docNo);
					}
					InspectionDao.excutePoReceive(conDoc,dataAuth,itemCodeId,docId,deptId,true,userId);
				}

			if(autoAudit.equals("Y")) {
				QmInspectInfo map = InspectionDao.selInsInfoByCode(docNo, dataAuth);
				//获取检验等级
				List<Map<String, Object>> gradeList = InspectionDao.selGradeByGrade(map.getInsepctGrade(),dataAuth, map.getTestStep(),
						map.getSupplierId(),map.getItemCodeId(),map.getCustId());

				QmInspectGrade insGradeInfo = new QmInspectGrade();
				insGradeInfo.setItemCodeId(map.getItemCodeId());
				insGradeInfo.setDataAuth(dataAuth);
				insGradeInfo.setTestStep(map.getTestStep());
				insGradeInfo.setCustId(map.getCustId());
				insGradeInfo.setSupplierId(map.getSupplierId());

				insGradeInfo.setInsepctGrade(map.getInsepctGrade());
				insGradeInfo.setTestResult(map.getTestResult());
				insGradeInfo.setDeptId(dataAuth);
				if (null != gradeList && gradeList.size() > 0) {
					gradeList = InspectionDao.selInsGradeByGrade(map.getTestResult(),map.getInsepctGrade(),dataAuth, map.getTestStep(), map.getSupplierId(),map.getItemCodeId(),map.getCustId());

					if (null != gradeList && gradeList.size() > 0) {
						insGradeInfo.setEditTime(DateKit.currentTime());
						insGradeInfo.setEditUser(userId);
						insGradeInfo.setId(StrKit.toString(gradeList.get(0).get("ID")));
						String lotQty = StrKit.toString(gradeList.get(0).get("LOT_QTY"));
						int lotQtys = NumberKit.toInteger(lotQty);
						insGradeInfo.setLotQty(new BigDecimal(lotQtys+1));
						InspectionDao.editInsGrade(insGradeInfo);
					} else {
						insGradeInfo.setCreateTime(DateKit.currentTime());
						insGradeInfo.setCreateUser(userId);
						insGradeInfo.setId(IdKit.fastSimpleUUID());
						insGradeInfo.setLotQty(new BigDecimal(1));
						insGradeInfo.setStatus(new BigDecimal(1));
						InspectionDao.addInsGrade(insGradeInfo);
					}
				}
				InspectionDao.editStockInfoByNoWithAudi(docNo, dataAuth);
				inspectInfo.setEditUser(userId);
				inspectInfo.setEditTime(DateKit.currentTime());
				inspectInfo.setStatus("5");
				inspectInfo.setAuditUser(userId);
				inspectInfo.setAuditTime(DateKit.currentTime());
			}
				inspectInfo.setFilePath(fileName);
				InspectionDao.editInspectStatus(inspectInfo);
			if(autoAudit.equals("Y") && testResult.equals("1")) {
				int count = InspectionDao.getDocHandoverFlag(conDoc, dataAuth);
				if (count > 0) {
					// 修改库存状态
					InspectionDao.editStockStatusByNo(docNo, dataAuth);
				}
			}
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("处理失败", "default_module"));
		}
		return (T) Result.success(ServiceFacade.getMessageSource().getProText("检验单保存成功", "default_module"));
	 }
}
