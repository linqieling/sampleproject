package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.orm.DaoSupport;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.recheckmanage.RecheckDetail;
import com.more.buss.db.recheckmanage.RecheckDoc;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.DbType;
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

import moredev.configinfo.processconfiguration.dao.BussGroupInfo;
import moredev.defaultmodule.mrbinfo.model.entity.QmMrbAuditInfo;
import moredev.defaultmodule.mrbinfo.model.entity.QmMrbInfo;
import moredev.materiel.materialinfo.model.entity.CoItemSnInfo;
import moredev.productionctrl.productioncontrol.repairmanage.dao.BussRepair;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;
import moredev.qmsinfo.abnormalquality.dao.BussAbnormalQuality;
import moredev.qmsinfo.abnormalquality.model.entity.CoQeErrorInfo;
import moredev.qmsinfo.abnormalquality.model.entity.CoQeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.ModelQualityError;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectGrade;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;
import moredev.qualitycenter.abnormalquality.model.entity.CoQeProInfo;
/**
 *
 * @ClassName: AjaxExamineInfo
 * @Description: 品质检验单——审核 55d71b9c85c14ddfbecb5acb85304d93
 * @author wangxiang
 * @date 2022-11-10 10:15:41
 */
public class AjaxExamineInfoImpl implements FuncService {
	private final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private static Logger logging = LoggerFactory.getLogger(AjaxExamineInfoImpl.class);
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

		String ids = jsonObject.optString("id", "");// id
		String itemCodes = jsonObject.optString("itemCode", "");// 物料料号
		String docNos = jsonObject.optString("docNo", "");// 检验单号
		String testRess = jsonObject.optString("testRes", "");// 检验结果
		String connectDoc = jsonObject.optString("connectDoc", "");// 关联单号

		String testStep = jsonObject.optString("testStep", "");// 检验阶别
		String checkLot = jsonObject.optString("checkLot", "");// 检验批
		String errorDoc = jsonObject.optString("errorDoc", "");// 异常单号

		String dataAuth = context.getUserPrincipal().getDataAuth();
		String deptId = context.getUserPrincipal().getDeptId();
		String userId = context.getUserPrincipal().getUserId();

		String[] itemCode = new String[] {};
		String[] docNo = new String[] {};
		String[] testRes = new String[] {};
		String[] conDoc = new String[] {};
		String[] testSteps = new String[] {};
		String[] id = new String[] {};
		String result = "OK";
		String docNo1="";
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			QmInspectInfo inspectInfo = new QmInspectInfo();
			if (StrKit.isNotBlank(docNos)) {
				id = ids.split(",");
				docNo = docNos.split(",");
				itemCode = itemCodes.split(",");
				testRes = testRess.split(",");
				conDoc = connectDoc.split(",");

				testSteps = testStep.split(",");
				for (int i = 0; i < id.length; i++) {
					// 单据状态判断(只能审核检验完成的检验单)
					QmInspectInfo inspectInfoTemp = InspectionDao.queryCurrentInspectInfoById(id[i]);
					if (inspectInfoTemp != null) {
						if (!"4".equals(inspectInfoTemp.getStatus())) {
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getProText("只能审核检验完成的检验单","default_module"));
						}
					} else {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
								ServiceFacade.getMessageSource().getProText("获取检验单据失败","default_module"));
					}
					// 关联单号是否为复检单
					int count = InspectionDao.getRecheckByDocNo(docNo[i], inspectInfoTemp.getDataAuth());
					if (count > 0) {
						// 修改库存表信息 -出库情况
						InspectionDao.editStockInfoByNo(id[i], inspectInfoTemp.getDataAuth());
					}
					// 获取判定结果和自动审核标志
					if (testRes[i].equals("2")) {
						logging.info("qqqqqqqqqqqqqqqq");
						// OQC生成NCR单
						if (testSteps[i].equals("3") || testSteps[i].equals("2")) {
//							// itemCodes 
//							List<Map<String, Object>> docList = new ArrayList<Map<String, Object>>(); 
//							Map<String, Object> examineMap = InspectionDao.getToExamine(docNo[i], inspectInfoTemp.getDataAuth(),testSteps[i]);
//							//暂时跳过NCR,走线下评审
//							inspectInfo.setIsReview("N");
							List<Map<String, Object>> docList = new ArrayList<Map<String, Object>>();
							Map<String, Object> examineMap = InspectionDao.getToExamine(docNo[i], dataAuth,
									testSteps[i]);
							if (null != examineMap && examineMap.size() > 0
									&& StrKit.isNotBlank(examineMap.get("NCR_GEN_TYPE"))
									&& StrKit.toString(examineMap.get("NCR_GEN_TYPE")).equals("1")) {
								int qeInfo = InspectionDao.getNCRConfigByItemCode(inspectInfoTemp.getItemCodeId(),
										dataAuth);
								if (qeInfo > 0) {
									// inspectInfo.setIsReview("Y");
									docList = InspectionDao.getFQCInspectParentInfo(id[i], dataAuth);
									if (!docList.isEmpty() && docList != null) {
										GetSnService gss = new GetSnService();
										String ncrDocNo = gss.getNCRDocNum("", "", userId, dataAuth);
										errorDoc = ncrDocNo;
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
										IWrapper<CoBom> wrapper = WrapperBuilder.create(CoBom.class ).eq(CoBom::getItemCodeId, StrKit.toString(docList.get(0).get("ITEM_ID")));
										List<CoBom> coBoms = ServiceFacade.getDaoSupport().queryForBeanList(wrapper);
										String itemId= StrKit.toString(coBoms.get(0).getId());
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
										List<Map<String, Object>> errorList;
										if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.ORACLE.getValue()){
											errorList=InspectionDao.getOracleInspectErrorInfo(docNo[i], dataAuth);
										} else if(ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.POSTGRESQL.getValue()){
											errorList=InspectionDao.getPGInspectErrorInfo(docNo[i], dataAuth);
										} else if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.DM.getValue()){
											errorList=InspectionDao.getDMInspectErrorInfo(docNo[i], dataAuth);
										} else {
											// 其他默认ORACLE
											errorList=InspectionDao.getOracleInspectErrorInfo(docNo[i], dataAuth);
										}
										String[] errorIds = new String[] {};
										String errorId = "";
										for (int j = 0; j < errorList.size(); j++) {
											if (j == 0) {
												errorId = StrKit.toString(errorList.get(j).get("ID"));
											} else {
												errorId += "," + StrKit.toString(errorList.get(j).get("ID"));
											}
										}
										// if (errorId != "" && errorId != null) {
										// 修改 使用StringUtils.isNotEmpty(errorId) 比较判断
										if (StrKit.isNotEmpty(errorId)) {
											errorIds = errorId.split(",");
										}
										Map<String, Object> proMap = new HashMap<String, Object>();
										String proSn = "";
										if (testSteps[i].equals("2")) { // FQC的关联单为制令单

											modelQualityError.setMoNumber(monumerId);// 存制令单id
											// if (itemSn != "") {
											// 使用equal() 方法进行值比较
											if (!"".equals(itemSn)) {
												proSn = itemSn.split(",")[0];
												proMap = BussAbnormalQuality.getWIPProSnInfo(proSn, dataAuth);
												// 判断产品SN信息是否为空 2021-09-09 cxp
												if (null == proMap) {
													// 判断产品是否是被冻结了,如果被冻结了提示详情
													proMap = BussAbnormalQuality.getWIPProSnInfoNormal(proSn, dataAuth);
													if (null == proMap) {
														throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
																ServiceFacade.getMessageSource()
																		.getProText("通过产品SN未获取到产品信息！","default_module"));
													}
												} else {
													throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
															ServiceFacade.getMessageSource().getProText("产品SN已被冻结！","default_module"));
												}
												modelQualityError
														.setModelCode(StrKit.toString(proMap.get("MODEL_CODE_ID")));
												modelQualityError
														.setModelName(StrKit.toString(proMap.get("ITEM_NAME")));
												modelQualityError
														.setModelSpec(StrKit.toString(proMap.get("ITEM_SPEC")));
												modelQualityError.setAreaSn(StrKit.toString(proMap.get("AREA_SN")));
												modelQualityError
														.setProductStep(StrKit.toString(proMap.get("PRODUCT_STEP")));
												modelQualityError
														.setWorkStationId(StrKit.toString(proMap.get("GROUP_ID")));
											}
										}
//										BussAbnormalQuality.saveAbnormalQualityInfoOQC(modelQualityError, errorIds,
//												context);
										CoQeInfo QeInfo = new CoQeInfo();
										QeInfo.setId(IdKit.fastSimpleUUID());
										QeInfo.setDataAuth(context.getUserPrincipal().getDataAuth());
										QeInfo.setDeptId(context.getUserPrincipal().getDeptId());
										QeInfo.setDocNo(modelQualityError.getDocNo());
										QeInfo.setMoNumber(modelQualityError.getMoNumber());
										QeInfo.setModelCode( modelQualityError.getModelCode());
										QeInfo.setModelCodeId(StrKit.toString(docList.get(0).get("ITEM_ID")));
										QeInfo.setProSn(modelQualityError.getProSn());
										QeInfo.setCustId(modelQualityError.getCustId());
										QeInfo.setInspectLot(modelQualityError.getInspectLot());
										QeInfo.setModelName(modelQualityError.getModelName());
										QeInfo.setModelSpec( modelQualityError.getModelSpec());
										//品质异常单添加产品料号ID
										QeInfo.setModelCodeId(itemId);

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
										QeInfo.setDocSource("2");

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
											BussAbnormalQuality.saveFreezeInfo(doc_ProSn, checkLot, errorDoc, userId,
													dataAuth, deptId);
											BussAbnormalQuality.saveFreezeLog(doc_ProSn, checkLot, errorDoc, userId,
													dataAuth, deptId);
										}
										BussAbnormalQuality.editFQCStatusInfo(outDoc, dataAuth);
									}
								} else {
									inspectInfo.setIsReview("N");
								}
							}
						} else {
							Map<String, Object> examineMap = InspectionDao.getToExamine(docNo[i], dataAuth,
									testSteps[i]);
							if (null != examineMap && examineMap.size() > 0
									&& StrKit.isNotBlank(examineMap.get("MRB_GEN_TYPE"))
									&& StrKit.toString(examineMap.get("MRB_GEN_TYPE")).equals("1")) {
								count = BussMrbConfig.selMrbInfoByItemCode(inspectInfoTemp.getItemCodeId(), dataAuth);
								if (count > 0) {
									inspectInfo.setIsReview("Y");
									GetSnService gss = new GetSnService();
									String mrbDocNo = gss.getMRBDocNum("", "", userId, dataAuth);// 获取MRB单据号
									if (mrbDocNo.indexOf("NG") != -1) {
										throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
												ServiceFacade.getMessageSource().getProText("审核失败","default_module")+mrbDocNo);
									}
									QmMrbInfo modelMRBInfo = new QmMrbInfo();
									modelMRBInfo.setId(IdKit.fastSimpleUUID());
									modelMRBInfo.setDeptId(deptId);
									modelMRBInfo.setDataAuth(dataAuth);
									modelMRBInfo.setDocId(id[i]);
									modelMRBInfo.setDocNo(mrbDocNo);
									modelMRBInfo.setId(IdKit.fastSimpleUUID());
									modelMRBInfo.setStatus("0");
									modelMRBInfo.setDocSource("2");
									modelMRBInfo.setCreateUser(userId);
									modelMRBInfo.setCreateTime(DateKit.currentTime());
									BussMrbInfo.saveMrbInfo(modelMRBInfo);
									count = BussMrbConfig.selMrbInfoByItemCode(inspectInfoTemp.getItemCodeId(),
											dataAuth);
									if (count > 0) {
										List<Map<String, Object>> defaultAuditUser = BussMrbConfig
												.getAuditUser(modelMRBInfo.getDataAuth());
										for (int k = 0; k < defaultAuditUser.size(); k++) {
											String uid = IdKit.fastSimpleUUID();
											QmMrbAuditInfo modelMRBAuditInfo = new QmMrbAuditInfo();
											modelMRBAuditInfo.setId(uid);
											modelMRBAuditInfo.setCreateUser(userId);
											modelMRBAuditInfo.setCreateTime(DateKit.currentTime());
											modelMRBAuditInfo.setDataAuth(dataAuth);
											modelMRBAuditInfo.setDeptId(deptId);
											modelMRBAuditInfo.setMrbId(modelMRBInfo.getId());
											modelMRBAuditInfo
													.setUserId(defaultAuditUser.get(k).get("USER_ID").toString());
											modelMRBAuditInfo
													.setReviewDeptId(defaultAuditUser.get(k).get("DEPT_ID").toString());
											BussMrbInfo.saveMrbAuditUser(modelMRBAuditInfo);
										}
									}
								} else {
									inspectInfo.setIsReview("N");
								}
							} else {
								// 2020 11 -16 zqh 当设置规则MRB评审生成方式为人工开立时 IsReview 也应该为Y
								// 2022-10-28 yy 为MRB禁用 IsReview =N bug:26956
//                                int countBan = BussMrbConfig.selMrbInfoByItemCode(inspectInfoTemp.getItemCodeId(), dataAuth);
//                                if (countBan>0 ) {
//                                   inspectInfo.setIsReview("Y");
//                                }else{
//                                   inspectInfo.setIsReview("N");
//                                }
								// 2023-4-13 当设置规则MRB评审生成方式为人工开立时 IsReview 为N;进行线下评审后 或者手工开MRB评审信息时 再设置为Y
								inspectInfo.setIsReview("N");
							}
							InspectionDao.editStockInfoByNoWithAudi(id[i], dataAuth);
						}

					} else {
						logging.info("wwwwwwwwwwwwwww");
						BussMrbInfo.editInspectionparent(id[i], inspectInfoTemp.getDataAuth(), "1", userId);
						result = InspectionDao.automaticAuditwhithMrb(docNo[i], inspectInfoTemp.getDataAuth(), userId,
								request, id[i]);
						if (testSteps[i].equals("3")) {
							InspectionDao.oqcExcuteDelStock(conDoc[i], inspectInfoTemp.getDataAuth(), docNo[i]);
						}
						InspectionDao.excutePoReceive(conDoc[i], inspectInfoTemp.getDataAuth(), itemCode[i], id[i],
								deptId, true, userId);
					}

					QmInspectInfo map = InspectionDao.selInsInfoByDocId(id[i]);

					// 获取检验等级
					List<Map<String, Object>> gradeList = InspectionDao.selGradeByGrade(map.getInsepctGrade(),
							map.getDataAuth(), map.getTestStep(), map.getSupplierId(), map.getItemCodeId(),
							map.getCustId());

					QmInspectGrade insGradeInfo = new QmInspectGrade();
					insGradeInfo.setItemCodeId(map.getItemCodeId());
					insGradeInfo.setDataAuth(map.getDataAuth());
					insGradeInfo.setTestStep(map.getTestStep());
					insGradeInfo.setCustId(map.getCustId());
					insGradeInfo.setSupplierId(map.getSupplierId());
					//
					insGradeInfo.setInsepctGrade(map.getInsepctGrade());
					insGradeInfo.setTestResult(map.getTestResult());
					insGradeInfo.setDeptId(dataAuth);
					if (null != gradeList && gradeList.size() > 0) {
						gradeList = InspectionDao.selInsGradeByGrade(map.getTestResult(), map.getInsepctGrade(),
								dataAuth, map.getTestStep(), map.getSupplierId(), map.getItemCodeId(), map.getCustId());

						if (null != gradeList && gradeList.size() > 0) {
							//System.out.println(gradeList.get(0).get("LOT_QTY"));
							insGradeInfo.setEditTime(DateKit.currentTime());
							insGradeInfo.setEditUser(userId);
							insGradeInfo.setId(StrKit.toString(gradeList.get(0).get("ID")));
							String lotQty = StrKit.toString(gradeList.get(0).get("LOT_QTY"));
							int lotQtys = NumberKit.toInteger(lotQty);
							insGradeInfo.setLotQty(new BigDecimal(lotQtys + 1));
							InspectionDao.editInsGrade(insGradeInfo);

						} else {
							insGradeInfo.setCreateTime(DateKit.currentTime());
							insGradeInfo.setCreateUser(userId);
							insGradeInfo.setId(IdKit.fastSimpleUUID());
							insGradeInfo.setLotQty(new BigDecimal(1));
							insGradeInfo.setStatus(new BigDecimal(1));
							InspectionDao.addInsGrade(insGradeInfo);
						}
					} /*
					 * else { InspectionDao.updataInsGrade(insGradeInfo);
					 * insGradeInfo.setCreateTime(DateUtil.getCurDate());
					 * insGradeInfo.setCreateUser(CommMethod.getSessionUser().getId());
					 * insGradeInfo.setId(StrKit.getUUID()); insGradeInfo.setLotQty(1);
					 * InspectionDao.addInsGrade(insGradeInfo);
					 *
					 * }
					 */
					InspectionDao.editStockInfoByNoWithAudi(docNo[i], inspectInfoTemp.getDataAuth());
					// InspectionDao.editStockForInspect(CommMethod.getSessionUser().getId(),
					// dataAuth, docNo[i]);
					inspectInfo.setEditUser(userId);
					inspectInfo.setEditTime(DateKit.currentTime());
					inspectInfo.setStatus("5");
					inspectInfo.setDataAuth(inspectInfoTemp.getDataAuth());
					inspectInfo.setDocNo(docNo[i]);
					inspectInfo.setAuditUser(userId);
					inspectInfo.setAuditTime(DateKit.currentTime());
					InspectionDao.editInspectStatus(inspectInfo);

					count = InspectionDao.getDocHandoverFlag(conDoc[i], dataAuth);
					if (count > 0) {
						// 修改库存状态
						InspectionDao.editStockStatusByNo(docNo[i], dataAuth);
					}
					// OQC IQC审核 OK，样本SN全部变成良品 2022.11.23 yy
					if (!testSteps[i].equals("2")) {
						if (testRes[i].equals("1")) {
							List<Map<String, Object>> itemSnList = InspectionDao.getParentInfoNoHandele(id[i],
									dataAuth);
							// 未筛选的变成良品 母本处理方式接收允收
							if (itemSnList != null && itemSnList.size() > 0) {
								for (int j = 0; j < itemSnList.size(); j++) {
									// 变成良品
									String itemSn = StrKit.toString(itemSnList.get(j).get("ITEM_SN"));
									InspectionDao.editStockForError(userId, dataAuth, itemSn);
								}
							}
							InspectionDao.editInspectionparentNoHandle(id[i], dataAuth, "1", userId);
						}
					}

					// 如果为FQC审核,产品SN流程结束后，未插入下线表的产品SN进行新增插入中 zxm 2022.4.21
					if (testSteps[i].equals("2")) {
						// 校验当前校验单是否存在 已被FQC抽检标记但未进行检验的产品
						int checkCount = InspectionDao.getFqcCheckNotInspectCount(id[i], dataAuth);
						if (checkCount > 0) {
//                            modelService.getConnection().rollback();
//                            return modelAction.alertParentInfo(modelAction.getText("存在FQC抽检的SN未进行检验"));
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getProText("存在FQC抽检的SN未进行检验","default_module"));
						}
						boolean isEndFlag = true; // 是否进行结束判断
						// FQC若为自动审核且单据OK，则先判断是存在检验方案配置的回流工序/维修工序，则良品进入该回流工序 ,不良品进入维修工序 2022.11.08 yy
						if (testRes[i].equals("1")) {
							// 良品判断是否有回流工序，有就进回流工序
							Map<String, Object> fqcSchemeMap = InspectionDao.getFqcSchemeInfo(id[i], dataAuth);
							if (fqcSchemeMap != null) {
								String reflowGroup = StrKit.toString(fqcSchemeMap.get("OK_REFLOW_GROUP"));
								if (StrKit.isNotBlank(reflowGroup)) {
									isEndFlag = false;
									List<Map<String, Object>> itemOKSnList = InspectionDao.selInsItemSnByNo(id[i],
											dataAuth, "");
//									String reflowGroupCode = StringUtils.toString(InspectionDao.getProcessInfo(reflowGroup).get("GROUP_CODE"));
									String reflowGroupCode = BussGroupInfo.getProcessInfo(reflowGroup).getGroupCode();
									if (itemOKSnList != null) {
										for (int j = 0; j < itemOKSnList.size(); j++) {
											if (!StrKit.toString(itemOKSnList.get(i).get("TEST_RESUT")).equals("2")) {
												BussFAIInspection.editTrackingNextGroup(
														StrKit.toString(itemOKSnList.get(j).get("ITEM_SN")), dataAuth,
														reflowGroupCode, null, userId);
												InspectionDao.editEndRoute(dataAuth,
														StrKit.toString(itemOKSnList.get(j).get("ITEM_SN")));
											}
										}
									}

								}
								// 不良品 进入维修
								List<Map<String, Object>> itemNGSnList = InspectionDao.selInsItemSnByNo(id[i], dataAuth,
										"2");
								if (itemNGSnList != null && itemNGSnList.size() > 0) {
									for (int j = 0; j < itemNGSnList.size(); j++) {
										String proSn = StrKit.toString(itemNGSnList.get(j).get("ITEM_SN"));
										Map<String, Object> smap = BussFAIInspection.getTrackingInfo(proSn, dataAuth);
										// 获取不良信息
										List<Map<String, Object>> repairErrorList = InspectionDao.getRepariError(id[i],
												proSn, dataAuth);
										if (repairErrorList != null && repairErrorList.size() > 0) {
											for (int k = 0; k < repairErrorList.size(); k++) {
												WipError errorModel = new WipError();
												String uuid = IdKit.fastSimpleUUID();
												errorModel.setId(uuid);
												errorModel.setDataAuth(dataAuth);
												errorModel.setDeptId(dataAuth);
												errorModel.setCreateUser(userId);
												errorModel.setCreateTime(DateKit.currentTime());
												errorModel.setProSn(proSn);
												errorModel.setMoNumber(StrKit.toString(smap.get("MO_NUMBER")));
												errorModel
														.setWorkStationid(StrKit.toString(smap.get("WORK_STATIONID")));
												errorModel
														.setWorkStationsn(StrKit.toString(smap.get("WORK_STATIONSN")));
												errorModel.setErrorCode(
														repairErrorList.get(k).get("ERROR_CODES").toString());
												errorModel.setRepairStatus("0");
												errorModel.setGroupCode(StrKit.toString(smap.get("GROUP_CODE")));
												errorModel.setErrorSource("3");
												errorModel.setWdId(StrKit.toString(smap.get("DETAIL_ID")));
												errorModel.setNgQty(
														NumberKit.toBigDecimal(smap.get("PRO_QTY").toString()));
												BussRepair.saveProductError(errorModel);
											}
										}
										// 修改tracking表不良
										InspectionDao.editTrackingErrorFlag("1", proSn, dataAuth, userId);
										InspectionDao.editInspectionparentNoHandleResult(docNo[i], dataAuth, "2",
												userId, "2");
										InspectionDao.editEndRoute(dataAuth, proSn);
										// 清空回流站点
										BussFAIInspection.editTrackingNextGroup(proSn, dataAuth, "", null, userId);
									}
									// 分两次执行 是防止多联板里多个SN存在多个不良 导致多次判断维修
									// 不良NG是否存在 多联板，存在多联板 则将其一同进入维修
									for (int z = 0; z < itemNGSnList.size(); z++) {
										String proSn = StrKit.toString(itemNGSnList.get(z).get("ITEM_SN"));
										List<Map<String, Object>> snRelidList = InspectionDao.getSnRelidList(proSn,
												id[i], dataAuth);
										if (snRelidList != null && snRelidList.size() > 0) {// 获取同组别 未批退处理的SN
											for (int j = 0; j < snRelidList.size(); j++) {
												String relidSn = StrKit.toString(snRelidList.get(j).get("ITEM_SN"));
												Map<String, Object> smap = BussFAIInspection.getTrackingInfo(relidSn,
														dataAuth);
												// 使用同组别被判定不良的sn
												/*
												 * List<Map<String, Object>> repairErrorList =
												 * InspectionDao.getRepariError(docNo[i], proSn, dataAuth); for (int k =
												 * 0; k < repairErrorList.size(); k++) { ProductErrorModel errorModel =
												 * new ProductErrorModel(); String uuid = StringUtils.getUUID();
												 * errorModel.setId(uuid); errorModel.setDataAuth(dataAuth);
												 * errorModel.setDeptId(dataAuth);
												 * errorModel.setUserId(modelAction.getUser().getId());
												 * errorModel.setUserName(modelAction.getUser().getName());
												 * errorModel.setProSn(relidSn);
												 * errorModel.setMoNumber(smap.get("MO_NUMBER"));
												 * errorModel.setWorkStationid(smap.get("WORK_STATIONID"));
												 * errorModel.setWorkStationsn(smap.get("WORK_STATIONSN"));
												 * errorModel.setErrorCode(repairErrorList.get(k).get("ERROR_CODES").
												 * toString());
												 *
												 * errorModel.setRepairStatus("0");
												 * errorModel.setGroupCode(smap.get("GROUP_CODE"));
												 * errorModel.setErrorSource("3");
												 * errorModel.setWdId(smap.get("DETAIL_ID"));
												 * errorModel.setNgQty(StringUtils.toInteger(smap.get("PRO_QTY")));
												 * BussRepair.saveProductError(errorModel); }
												 */
												// 修改tracking表不良
												// InspectionDao.editTrackingErrorFlag("1", relidSn, dataAuth,
												// modelAction.getUser().getId());
												QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
												insParentInfo.setCreateTime(DateKit.currentTime());
												insParentInfo.setCreateUser(userId);
												insParentInfo.setDataAuth(dataAuth);
												insParentInfo.setHandle("2");
												insParentInfo.setDocId(id[i]);
												insParentInfo.setItemSn(relidSn);
												InspectionDao.editInsParByReplaceSn(insParentInfo, relidSn);
												InspectionDao.editEndRoute(dataAuth, relidSn);
												// 清空回流站点
												BussFAIInspection.editTrackingNextGroup(relidSn, dataAuth, "", null,
														userId);

											}
										}
									}
								}
							}
						}
						if (isEndFlag) {
							String dataSource = "P_SC_PRODUCT_OFFLINE_FQC";
							int[] outMap = new int[] { Types.VARCHAR };
							Object[] paramArray = new Object[] { dataAuth, docNo[i],
									context.getUserPrincipal().getLoginName(), context.getUserPrincipal().getLocale() };
							Object[] executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource,
									paramArray, outMap);
							String res = executeProcedure[0].toString();
							if (!res.equals("OK")) {
								throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), res);
							}
						}
					}
					//当对应的检验单审核完成后，累加一次复检次数。如果中途复检单撤销，不累加
					IWrapper<RecheckDoc> recheckDocWrapper = WrapperBuilder.create(RecheckDoc.class).eq(RecheckDoc::getTestDoc,docNo[i]);
					RecheckDoc recheckDoc = ServiceFacade.getDaoSupport().queryForBean(recheckDocWrapper);
					if (recheckDoc!=null){
						IWrapper<RecheckDetail> recheckDetailWrapper = WrapperBuilder.create(RecheckDetail.class).eq(RecheckDetail::getDocId, recheckDoc.getId());
						List<RecheckDetail> recheckDetails = ServiceFacade.getDaoSupport().queryForBeanList(recheckDetailWrapper);
						List<String> snList = recheckDetails.stream().map(RecheckDetail::getItemSn).collect((Collectors.toList()));
						IWrapper<CoItemSnInfo> coItemSnInfoWrapper= WrapperBuilder.create(CoItemSnInfo.class).in(CoItemSnInfo::getItemSn, snList);
						List<CoItemSnInfo> coItemSnInfos = ServiceFacade.getDaoSupport().queryForBeanList(coItemSnInfoWrapper);
						coItemSnInfos.forEach(info -> {
							BigDecimal recheckTime= info.getRecheckTimes();
							if (recheckTime == null) {
								info.setRecheckTimes(BigDecimal.ONE);
							} else {
								info.setRecheckTimes(recheckTime.add(BigDecimal.ONE));
							}
						});
						ServiceFacade.getDaoSupport().updateBatch(coItemSnInfos);
					}
					//2025/01/02/suh 更新质检状态
					String upSql = "UPDATE T_WMS_STOCK_INFO SET IS_INSPECT = 'Y' WHERE ITEM_SN IN (\n" +
							"SELECT item_sn FROM t_qm_inspect_item_info WHERE doc_id = ? \n" +
							")";
					ServiceFacade.getDaoSupport().executeSQL(upSql, new Object[] { id[i]});
				}
			}

			// ========== 核心修改：添加connectDoc非空判断，仅当有效时执行后续逻辑 ==========
			if (StrKit.isNotBlank(connectDoc)) {
				Boolean status=true;
				IWrapper<WmsReceiveDoc> query = WrapperBuilder.create(WmsReceiveDoc.class);
				query.eq(WmsReceiveDoc::getDocNo,connectDoc);
				query.eq(WmsReceiveDoc::getDocType,"DJ02");
				WmsReceiveDoc wmsReceiveDoc = daoSupport.find(query);//获取对应的领料单
				logging.info("关联单号"+connectDoc);
				if(wmsReceiveDoc!=null){
					IWrapper<QmInspectInfo> qw = WrapperBuilder.create(QmInspectInfo.class);//获取所有的检验单
					qw.eq(QmInspectInfo::getConnectDoc,connectDoc);
					List<QmInspectInfo> qmInspectInfos = daoSupport.findAll(qw);

					// ========== 关键修复：手动添加本次审核的检验单到列表中 ==========
					if (StrKit.isNotBlank(docNos)) {
						String[] currentDocNos = docNos.split(",");
						// 遍历本次审核的检验单号，手动构造/添加对应的检验单（状态已改为5，完结状态）
						for (String currentDocNo : currentDocNos) {
							// 标记是否已存在于查询结果中（避免重复添加）
							boolean isExist = false;
							for (QmInspectInfo qmInspectInfo : qmInspectInfos) {
								if (currentDocNo.equals(qmInspectInfo.getDocNo())) {
									isExist = true;
									break;
								}
							}
							// 若查询结果中不存在本次审核的检验单，手动添加（状态为5，完结状态）
							if (!isExist) {
								QmInspectInfo currentInspectInfo = new QmInspectInfo();
								currentInspectInfo.setDocNo(currentDocNo);
								currentInspectInfo.setStatus("5"); // 本次审核后状态为5（完结）
								qmInspectInfos.add(currentInspectInfo);
							}
						}
					}
					for (QmInspectInfo qmInspectInfo : qmInspectInfos) {
						// 原逻辑：|| 表示只要不满足其中一个状态，就判定为未完结，语义错误
						// 修复后：&& 表示既不是5、也不是6、也不是7，才判定为未完结
						if (!"5".equals(qmInspectInfo.getStatus()) && !"6".equals(qmInspectInfo.getStatus()) && !"7".equals(qmInspectInfo.getStatus())) {
							status=false;
							logging.info("当前不为完结的状态的单据为"+qmInspectInfo.getDocNo());
						}
					}

					if (status==true){
						wmsReceiveDoc.setInspectionstatus("3");
					}else {
						wmsReceiveDoc.setInspectionstatus("2");
					}
				}

				// ========== 修复：wmsReceiveDoc 为 null 时，避免更新空对象 ==========
				if (wmsReceiveDoc != null) {
					daoSupport.update(wmsReceiveDoc);
				}
			} else {
				// 可选：添加日志提示，明确跳过该逻辑的原因
				logging.info("关联单号connectDoc为空或null，跳过领料单状态更新逻辑");
			}

			// 事务提交
			transactionManager.commit(transactionStatus);

		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			logging.error("异常", e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return (T) Result.success(ServiceFacade.getMessageSource().getProText("审核成功","default_module"));
	}
}