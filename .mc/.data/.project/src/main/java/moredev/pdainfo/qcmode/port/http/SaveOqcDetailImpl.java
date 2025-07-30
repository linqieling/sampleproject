
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.device.info.BussDeviceInfo;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectItemInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectItemTestValue;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectMidItemInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.http.IHttpService;

/**
 *
 * OQC样本保存
 * @author 李长斌
 * 2024-11-06
 */
public class SaveOqcDetailImpl implements IHttpService<Object> {

	private static final Logger logger = LoggerFactory.getLogger(SaveOqcDetailImpl.class);
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String params=context.parseRequestBodyAsJson();
		logger.error("进来参数:",params);
		HashMap<String, Object> paramsMap = new Gson().fromJson(params, new TypeToken<HashMap<String, Object>>(){}.getType());
		// 用户名
		String name = paramsMap.get("name").toString();
		// 语言
		String languageType = paramsMap.get("languageType").toString();
		// 组织机构
		String dataAuth = paramsMap.get("dataAuth").toString();
		String userId = paramsMap.get("userId").toString();
		// 检验单号
		String docNo = paramsMap.get("docNo").toString();
		// 检验单号ID
		String docId = paramsMap.get("docId").toString();
		// 物料Sn
		String itemSn = paramsMap.get("itemSn").toString();
		// 物料数量
		String itemQty = paramsMap.get("itemQty").toString();
		// 检验数量
		String testQty = paramsMap.get("testQty").toString();
		// 损耗数量
		String lossQty = paramsMap.get("lossQty").toString();
		// 不良数量
		String errorQty = paramsMap.get("errorQty").toString();
		// 抽样数量
		String samplingQty = paramsMap.get("samplingQty").toString();
		String mulitSampleJson = paramsMap.get("insItems").toString();
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		
		if (StrKit.isBlank(itemSn)) {
			return Result.fail(CommonMethod.getMulLaguageString("样本SN未输入"));
		}
		if (StrKit.isBlank(itemQty)) {
			return Result.fail(CommonMethod.getMulLaguageString("请输入样本SN并回车"));
		}
		
		String val =mulitSampleJson;
//				// 参数据校验
				JSONObject jsonObject = null;
				if (!StrKit.isEmpty(params)) {
					jsonObject = new JSONObject(params);
				} else {
					return Result.fail(CommonMethod.getMulLaguageString("参数不能为空"));
				}
		JSONArray MulitSampleJson = jsonObject.getJSONArray("insItems");
		
		// true-ng false-ok
		boolean testResultFlag = false;
		boolean resFlag = false;
		// 是否所有项目都有检验结果
		String isAllItemSave = "Y";
		List<Map<String, Object>> tagList1 = new ArrayList<Map<String, Object>>();
		// 删除物料SN多余的检验项目信息
		InspectionDao.delInsItem(docId, dataAuth, itemSn, "1");
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		Map<String, Object> retMap = new HashMap<String, Object>();
		try {
			InspectionDao.editInsSchemeNum("0", "0", docId, dataAuth);
			QmInspectItemInfo insItemInfo = new QmInspectItemInfo();
			insItemInfo.setDocId(docId);
			insItemInfo.setDataAuth(dataAuth);
			insItemInfo.setDeptId(dataAuth);
			// 检验项目结果信息添加
//			for (int k = 0; k < itemTypeInfoList.size(); k++) {
//				HashMap<String, Object> json = itemTypeInfoList.get(k);
			List<QmInspectItemTestValue> qmInspectItemTestValues = new ArrayList<QmInspectItemTestValue>();		
			for (int k = 0; k < MulitSampleJson.length(); k++) {
				JSONObject json = MulitSampleJson.getJSONObject(k);
				if (!StrKit.isNotBlank(json.optString("TEST_RESULT",""))) {
					continue;
				}
				
				try {	
					String testItemSn = json.optString("TEST_ITEM_SN","").toString();//检验项目SN
					String testItemType = json.optString("TEST_ITEM_TYPE","").toString();//检验项目类型
					
					String[] testItemSns = testItemSn.split(",");
					String[] testItemTypes = testItemType.split(",");
					for (int i = 0; i < testItemSns.length; i++) {
						int count = InspectionDao.checkMidItemInfo(docId, dataAuth, testItemSns[i]);
						if (count>0) {
							continue;
						} 
						count = InspectionDao.checkSchemeInfo(
								docId, dataAuth, testItemTypes[i]);
						if(count<1) {
							count=InspectionDao.checkSampleType(docNo, dataAuth, testItemTypes[i]);
							if(count<1) {
								logger.error("SaveIqcDetailImpl检验项目22","检验项目类型设置不存在该检验类型");
								return Result.fail(CommonMethod.getMulLaguageString("检验项目类型设置不存在该检验类型"));
							}
				
							Map<String, Object> typeMap = InspectionDao.getInsPectByDocNo(docNo, dataAuth);
							String res=	InspectionDao.addSampleType(typeMap.get("TEST_STEP").toString(), StrKit.toString(typeMap.get("SEND_DEPT")),
									typeMap.get("ITEM_CODE").toString(),name, dataAuth, "2", 
									"",
											"",
									docNo, typeMap.get("SEND_QTY").toString(),typeMap.get("INSEPCT_GRADE").toString(), 
									testItemTypes[i],typeMap.get("TYPE_SETTING_ID").toString(),
									"",typeMap.get("ITEM_CODE").toString());
							if(!res.equals("OK")) {
//								transactionManager.rollback(transactionStatus);
								logger.error("SaveIqcDetailImpl检验项目","检验项目类型新增失败");
								return Result.fail(CommonMethod.getMulLaguageString("检验项目类型新增失败"));
							}
						}
							Map<String, Object> itemMap = new HashMap<String, Object>();
							itemMap = InspectionDao.getQmTestItem(testItemSns[i], dataAuth);
							QmInspectMidItemInfo inspectMidItemInfo = new QmInspectMidItemInfo();
							inspectMidItemInfo.setId(IdKit.fastSimpleUUID());
							inspectMidItemInfo.setDataAuth(dataAuth);
							inspectMidItemInfo.setDeptId(dataAuth);
							inspectMidItemInfo.setCreateUser(userId);
							inspectMidItemInfo.setDocId(docId);
							inspectMidItemInfo.setCreateTime(DateKit.currentTime());
							inspectMidItemInfo.setMaxValue(StrKit.toString(itemMap.get("MAX_VALUE")));
							if (!StrKit.toString(itemMap.get("MIN_VALUE")).equals("")) {
								inspectMidItemInfo.setMinValue(new BigDecimal(StrKit.toString(itemMap.get("MIN_VALUE"))));
							}
							inspectMidItemInfo.setTestContent(StrKit.toString(itemMap.get("TEST_CONTENT")));
							inspectMidItemInfo.setTestDevice(StrKit.toString(itemMap.get("TEST_DEVICE")));
							inspectMidItemInfo.setTestItemSn(StrKit.toString(itemMap.get("TEST_ITEM_SN")));
							inspectMidItemInfo.setTestItemName(StrKit.toString(itemMap.get("TEST_ITEM_NAME")));
							inspectMidItemInfo.setTestItemType(StrKit.toString(itemMap.get("TEST_ITEM_TYPE")));
							if (StrKit.toString(itemMap.get("TEST_ORDER")).equals("") && StrKit.toString(itemMap.get("TEST_ORDER"))!="null") {
								String testOrderString = StrKit.toString(itemMap.get("TEST_ORDER"));
								if(!testOrderString.equals("")) {
									inspectMidItemInfo.setTestOrder(new BigDecimal(StrKit.toString(itemMap.get("TEST_ORDER"))));
								}
								
							}
							inspectMidItemInfo.setTestRange(StrKit.toString(itemMap.get("TEST_RANGE")));
							inspectMidItemInfo.setTestUnit(StrKit.toString(itemMap.get("TEST_UNIT")));
							inspectMidItemInfo.setTestWay(StrKit.toString(itemMap.get("TEST_WAY")));
							InspectionDao.addInsMidItem(inspectMidItemInfo);
					}
				}catch (Exception e) {
						//事务回滚
//						e.printStackTrace();
//						transactionManager.rollback(transactionStatus);
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
								ServiceFacade.getMessageSource().getProText("添加项目失败", "default_module"));
				}
				
				
				insItemInfo.setMemo(StrKit.toString(json.optString("MEMO","")));
				insItemInfo.setItemSn(itemSn);
				insItemInfo.setTestItemType(StrKit.toString(json.optString("TEST_ITEM_TYPE","")));
//				insItemInfo.setTestItemName(json.optString("itemTypeName"));
				insItemInfo.setTestItemName(StrKit.toString(json.optString("TEST_ITEM_NAME","")));
				insItemInfo.setTestRange(StrKit.toString(json.optString("TEST_RANGE","")));
				insItemInfo.setTestUnit(checkStr(StrKit.toString(json.optString("TEST_UNIT",""))));
				//insItemInfo.setTestValue(StrKit.toString(json.optString("TEST_VALUE","")));
				if (StrKit.isNotBlank(json.optString("MAX_VALUE",""))) {
					insItemInfo.setMaxValue(StrKit.toString(json.optString("MAX_VALUE","")));
				}
				if (StrKit.isNotBlank(json.optString("MIN_VALUE",""))) {
					String minValue = StrKit.toString(json.optString("MIN_VALUE",""));
					if (minValue != "null") {
						insItemInfo.setMinValue(NumberKit.toBigDecimal(minValue));
					}
					if (json.optString("MIN_VALUE","") == null || "".equals(json.optString("MIN_VALUE","").toString())
							|| "null".equals(json.optString("MIN_VALUE","").toString())) {

						insItemInfo.setMinValue(null);
					}
				}

				if (StrKit.toString(json.optString("TEST_RESULT","")).equals("2")) {
					Map<String, Object> typeMap = InspectionDao.getInsPectByDocNo(docNo, dataAuth);
					testResultFlag = true;
					String errorGrade = StrKit.toString(json.optString("ERROR_LEVEL", ""));
					String[] errorGrades = errorGrade.split(",");
					for (int i = 0; i < errorGrades.length; i++) {

						// 判断检验单抽样方案项目类型信息是否存在
						int count = InspectionDao.checkSchemeInfo(docId, dataAuth,
								StrKit.isBlank(StrKit.toString(json.optString("TEST_ITEM_TYPE","")))
										|| json.optString("TEST_ITEM_TYPE","").toString().equals("null") ? ""
												: json.optString("TEST_ITEM_TYPE","").toString(),
								errorGrades[i]);
						// 通过品质单号校验类型
						if (count < 1) {
							// count= InspectionDao.checkSampleType(docNo,
							// dataAuth,StrKit.toString(json.get("testItemType")),errorGrades[i],typeMap.get("INSEPCT_GRADE")==null?"":typeMap.get("INSEPCT_GRADE").toString());
							count = 1;
							if (count > 0) {
								String res = "";
								if ("pg".equals(daoSupport.getDbType().getName())) {
									/// 18888需要进行引用
									/*
									 * res= InspectionDao.addSampleTypeService(typeMap.get("TEST_STEP").toString(),
									 * StringUtils.isBlank(typeMap.get("SEND_DEPT"))?"":typeMap.get("SEND_DEPT").
									 * toString(),
									 * typeMap.get("ITEM_CODE").toString(),modelAction.getUser().getLoginName(),
									 * dataAuth, "2",
									 * StringUtils.isBlank(typeMap.get("CUST_CODE"))?"":typeMap.get("CUST_CODE").
									 * toString(), StringUtils.isBlank(typeMap.get("SUPPLIER_CODE"))?"":typeMap.get(
									 * "SUPPLIER_CODE").toString(), docNo,
									 * typeMap.get("SEND_QTY").toString(),typeMap.get("INSEPCT_GRADE").toString(),
									 * StringUtils.toString(json.get("itemType")),typeMap.get("TYPE_SETTING_ID").
									 * toString(), "", modelService);
									 */
									res = "OK";
								} else {
									// 添加检验项目类型
									/*
									 * res= InspectionDao.addSampleType(typeMap.get("TEST_STEP").toString(),
									 * StrKit.isBlankIfStr(typeMap.get("SEND_DEPT"))?"":typeMap.get("SEND_DEPT").
									 * toString(),
									 * typeMap.get("ITEM_CODE").toString(),userPrincipal.getUserDetails().
									 * getLoginName(), dataAuth, "2",
									 * StrKit.isBlankIfStr(typeMap.get("CUST_CODE"))?"":typeMap.get("CUST_CODE").
									 * toString(), StrKit.isBlankIfStr(typeMap.get("SUPPLIER_CODE"))?"":typeMap.get(
									 * "SUPPLIER_CODE").toString(), docNo,
									 * typeMap.get("SEND_QTY").toString(),typeMap.get("INSEPCT_GRADE").toString(),
									 * StrKit.toString(json.get("testItemType")),typeMap.get("TYPE_SETTING_ID").
									 * toString(), "");
									 */
									res = "OK";
								}
								if (!res.equals("OK")) {
//									transactionManager.rollback(transactionStatus);
									throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), CommonMethod.getMulLaguageString(res));
								}
								resFlag = true;
							} else {
//								retMap.put("msg", "检验项目类型设置不存在该检验类型");
//						    	retMap.put("rust", "error");
//								transactionManager.rollback(transactionStatus);
								throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade
										.getMessageSource().getProText("检验项目类型设置不存在该检验类型", "default_module"));
							}
						}
					}
				}

				insItemInfo.setTestItemSn(StrKit.toString(json.optString("TEST_ITEM_SN","")));
				
				Object codeObject=json.optString("ERROR_CODE_LIST","");
				if (codeObject!=null) {
					String codeList=StrKit.toString(codeObject);
					// 2024年4月22日 ztf 优化点: 前端传参修改,后端接受修改
					ArrayList<HashMap<String, Object>> badErrorListJsonList = new Gson().fromJson(codeList, 
							new TypeToken<ArrayList<HashMap<String, Object>>>(){}.getType());
					ArrayList<String> errorCodeList = new ArrayList<>();
					ArrayList<String> errorCodeNumList = new ArrayList<>();
					for (int i = 0; i < badErrorListJsonList.size(); i++) {
						HashMap<String, Object> badErrorListItemJson = badErrorListJsonList.get(i);
						String errorCode = StrKit.toString(badErrorListItemJson.get("ERROR_CODE"));
						errorCodeList.add(errorCode);
						String errorCodeNum = StrKit.toString(badErrorListItemJson.get("ERROR_NUM"));
						errorCodeNumList.add(errorCodeNum);
					}
					insItemInfo.setErrorCode(String.join(",", errorCodeList));
					insItemInfo.setErrorCodeList(String.join(",", errorCodeList));
					insItemInfo.setErrorCodeNumList(String.join(",", errorCodeNumList));
					// String errorCodes = json.optString("errorCode","");
					// //2024.4.17 hesh 修复bug38464
					// if(!StrKit.contains(errorCodes, ",")) {
					// insItemInfo.setErrorCode(errorCodes);
					// }else {
					// String[] errorCodeArray = errorCodes.split(",");
					// Set<String> set = new LinkedHashSet<>(Arrays.asList(errorCodeArray));
					// insItemInfo.setErrorCode(String.join(",", set));
					// }
					// insItemInfo.setErrorCodeList(errorCodes);

					// insItemInfo.setErrorCode(StrKit.toString(json.get("errorCode")));
				}
				String testQtyTemp = StrKit.toString(json.optString("TEST_QTY",""));
				if (testQtyTemp.equals("")) {
					insItemInfo.setTestQty(null);
				}else {
					insItemInfo.setTestQty(new BigDecimal(testQtyTemp));
				}
				
				// insItemInfo.setErrorQty(new
				// BigDecimal(StrKit.toString(json.get("errorQty"))));
				String errorQtyItem =StrKit.toString(json.optString("ERROR_QTY",""));

				if (errorQtyItem.equals("")) {
					errorQtyItem = "0";
				}
				insItemInfo.setErrorQty(new BigDecimal(errorQtyItem));
				// 判断检验设备有效期
				if (StrKit.isNotBlank(json.optString("TEST_DEVICE",""))) {
					Map<String, Object> dateMap = BussDeviceInfo.getExpireDate(StrKit.toString(json.optString("TEST_DEVICE","")),
							dataAuth);
					if (null != dateMap && dateMap.size() > 0 && StrKit.isNotBlank(dateMap.get("EXPIRE_DATE"))) {
						if (DateKit.currentTime()
								.after(DateKit.parse(dateMap.get("EXPIRE_DATE").toString(), "yyyy-MM-dd HH:mm:ss"))) {
//						    	retMap.put("msg", modelAction.getText("设备有效期小于当前时间"));
//						    	retMap.put("rust", "error");
//						    	modelAction.setAjaxMap(retMap);
//						    	return modelAction.AJAX;
//							transactionManager.rollback(transactionStatus);
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getProText("设备有效期小于当前时间", "default_module"));
						}
					}
				}

				insItemInfo.setTestDevice(StrKit.toString(json.optString("TEST_DEVICE", "")));
				insItemInfo.setTestWay(checkStr(StrKit.toString(json.optString("TEST_WAY", ""))));
				insItemInfo.setTestContent(StrKit.toString(json.optString("TEST_CONTENT", "")));
				insItemInfo.setTestTime(DateKit.currentTime());
				insItemInfo.setTestUser(userId);
				// 检验顺序
				if (StrKit.isNotBlank(json.optString("TEST_ORDER", ""))) {
					String testOrder = StrKit.toString(json.optString("TEST_ORDER", ""));
					if (testOrder != "null") {
						insItemInfo.setTestOrder(NumberKit.toBigDecimal(testOrder));
					}
				}

				insItemInfo.setCreateUser(userId);
				insItemInfo.setCreateTime(DateKit.currentTime());
				insItemInfo.setItemSn(StrKit.toString(itemSn));
				insItemInfo.setTestResult(StrKit.toString(json.optString("TEST_RESULT", "")));
//				insItemInfo.setFileList(StrKit.toString(json.get("fileList")));
//				insItemInfo.setImgList(StrKit.toString(json.get("imgList")));
				insItemInfo.setFileList(StrKit.toString(json.optString("fileList", "")));
				insItemInfo.setImgList(StrKit.toString(json.optString("IMG_LIST", "")));
				// 是否有检验结果，没检验结果就不保存项目
				if (StrKit.isNotBlank(json.optString("TEST_RESULT", ""))) {
					String itemId="";
					insItemInfo.setTestResult(StrKit.toString(json.optString("TEST_RESULT", "")));
					// 删除这个SN的所有检验项目 再新增（防止存储 检验结果未确认的数据）
					InspectionDao.delInsItembyTestSnAndItemSn(docId, StrKit.toString(json.optString("TEST_ITEM_SN", "")), dataAuth,
							itemSn);
					if (InspectionDao.checkSampleSnbyTestSn(StrKit.toString(json.optString("TEST_ITEM_SN", "")), docId, dataAuth,
							itemSn) == 0) {
						itemId=IdKit.fastSimpleUUID();
						insItemInfo.setId(itemId);
						InspectionDao.addInsItem(insItemInfo);
					} else {
						//CHECK_ID当ID来使用
						itemId=StrKit.toString(json.optString("CHECK_ID", ""));
						insItemInfo.setId(itemId);
						InspectionDao.editSampleItemInfo(insItemInfo, itemSn);
					}
					String testValueStr =StrKit.toString(json.optString("TEST_VALUE"));
					if(StrKit.isNotBlank(testValueStr)) {
						String[] testValues = testValueStr.split(",");
						for (int i = 0; i < testValues.length; i++) {
							String testValue = testValues[i].trim();
							QmInspectItemTestValue qmInspectItemTestValue=new QmInspectItemTestValue();
							qmInspectItemTestValue.setId(IdKit.getSortedID());
							qmInspectItemTestValue.setDeptId(dataAuth);
							qmInspectItemTestValue.setDataAuth(dataAuth);
							qmInspectItemTestValue.setCreateUser(userId);
							qmInspectItemTestValue.setCreateTime(DateKit.currentTime());
							qmInspectItemTestValue.setTestValue(testValue);
							qmInspectItemTestValue.setDocId(docId);
							qmInspectItemTestValue.setItemId(itemId);
							qmInspectItemTestValues.add(qmInspectItemTestValue);
						}
						
					}
				}
				if (StrKit.toString(json.optString("TEST_RESULT", "")).equals("0")) {
					isAllItemSave = "N";
				}

				// 修改设备使用次数
				BussDeviceInfo.editUsedTimesBySn("1", dataAuth, StrKit.toString(json.optString("TEST_DEVICE", "")));
			}
			IWrapper<QmInspectItemTestValue> qIWrapper = WrapperBuilder.create(QmInspectItemTestValue.class);
			qIWrapper.eq(QmInspectItemTestValue::getDataAuth, dataAuth)
			.eq(QmInspectItemTestValue::getDocId,docId);
			List<QmInspectItemTestValue> qmInspectItemTestValues2 = daoSupport.queryForBeanList(qIWrapper);
			daoSupport.deleteBatch(qmInspectItemTestValues2);
			daoSupport.insertBatch(qmInspectItemTestValues);
			// 修改母本信息数据
			QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
			insParentInfo.setDataAuth(dataAuth);
			insParentInfo.setItemSn(itemSn);
			insParentInfo.setDocId(docId);
			insParentInfo.setDeptId(dataAuth);
			insParentInfo.setEditTime(DateKit.currentTime());
			insParentInfo.setEditUser(userId);
			insParentInfo.setItemQty(new BigDecimal(itemQty));
			insParentInfo.setLossQty(StrKit.isBlank(lossQty) ? null : new BigDecimal(lossQty));
			insParentInfo.setTestQty(StrKit.isBlank(testQty) ? null : new BigDecimal(testQty));
			insParentInfo.setSamplingQty(StrKit.isBlank(samplingQty) ? null : new BigDecimal(samplingQty));
			insParentInfo.setTestStatus("1");
			insParentInfo.setErrorQty(StrKit.isBlank(errorQty) ? null : new BigDecimal(errorQty));
			insParentInfo.setTestTime(DateKit.currentTime());
			insParentInfo.setTestUser(userId);
			insParentInfo.setTestResult(testResultFlag ? "2" : "1");
			InspectionDao.editInsParent(insParentInfo);
			Map<String, String> msMap = new HashMap<String, String>();
			List<Map<String, Object>> parentList = InspectionDao.getParentInfo(docId, dataAuth, null, "");
			retMap.put("parentList", parentList);
			retMap.put("result", "OK");
			msMap.put("msg", "保存成功");

			if (resFlag) {
				tagList1 = InspectionDao.getSchemeInfo(docId, dataAuth);
			}
			InspectionDao.getSchemeInfoSub(docNo, dataAuth, userId, docId);
			List<Map<String, Object>> checkList = InspectionDao.getSchemeInfoNew(docId, dataAuth);
			List<Map<String, Object>> schemeList = InspectionDao.getSchemeInfoNew(docId, dataAuth);
			Map<String, Object> resMap = InspectionDao.getDocQtyMap(docNo, dataAuth);
			retMap.put("maxErrorQty", StrKit.toString(resMap.get("maxErrorQty")));
			retMap.put("maxTestQty", StrKit.toString(resMap.get("maxTestQty")));
			retMap.put("docStatus", resMap.get("STATUS"));
			retMap.put("docResult", resMap.get("TEST_RESULT"));
			retMap.put("schemeList", schemeList);
			retMap.put("chekList", checkList);
			retMap.put("tagList", tagList1);
			retMap.put("msMap", msMap);
			// 事务提交
//			transactionManager.commit(transactionStatus);
			map.put("contents", retMap);
			return Result.success(map);
		} catch (Exception e) {
			logger.error("SaveIqcDetailImpl异常=={}",e);
			// 事务回滚
//			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("保存失败", "default_module"));
		}
	}

	public String checkStr(String str) {
		if (StrKit.isBlank(str) || "null".equals(str)) {
			return "";
		}
		return str;
	}

}
