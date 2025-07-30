
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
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
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.device.info.BussDeviceInfo;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectItemInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 
 * @ClassName: SaveSampleInfo
 * @Description: 品质检验编辑--样本保存/修改样本检验项目 04c18298a5fd4ae6bfe54b871c25e2b9
 * @author wangxiang
 * @date 2022-11-07 19:25:15
 */
public class SaveSampleInfo implements FuncService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SaveSampleInfo.class);
	
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		HttpServletRequest request = context.getRequest();

		UserPrincipal userPrincipal = context.getUserPrincipal();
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
		String deptId = context.getUserPrincipal().getDeptId();
		String userId = context.getUserPrincipal().getUserId();
		String docNo = jsonObject.optString("docNo");// 检验单号
		String docId = jsonObject.optString("docId");// 检验单号
		String planQty = jsonObject.optString("planQty");// 计划数量
		String itemCode = jsonObject.optString("itemCode");// 物料料号
		String itemSn = jsonObject.optString("itemSn");// 物料Sn
		String itemQty = jsonObject.optString("itemQty");// 物料数量
		String testQty = jsonObject.optString("testQty");// 检验数量
		String lossQty = jsonObject.optString("lossQty");// 损耗数量
		String errorQty = jsonObject.optString("errorQty");// 不良数量
		String samplingQty = jsonObject.optString("samplingQty");// 抽样数量
		String autoFlag = jsonObject.optString("autoFlag");// 自动审核
		String judgeMode = jsonObject.optString("judgeMode");// 人工/系统 判定
		String mrbGenType = jsonObject.optString("mrbGenType");// MRB生成 人工/系统 判定
		String conDoc = jsonObject.optString("conDoc");// 关联单号
		JSONArray MulitSampleJson = jsonObject.getJSONArray("mulitSampleInfo");

		if (StrKit.isBlank(itemSn)) {
			return (T) Result.fail("样本SN未输入");
		}
		if (StrKit.isBlank(itemQty)) {
			return (T) Result.fail("请输入样本SN并回车");
		}
		boolean testResultFlag = false;// true-ng false-ok
		boolean resFlag = false;
		String isAllItemSave = "Y";// 是否所有项目都有检验结果
		List<Map<String, Object>> tagList1 = new ArrayList<Map<String, Object>>();
		// 删除物料SN多余的检验项目信息
		InspectionDao.delInsItem(docId, dataAuth, itemSn, "1");
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		Map<String, Object> retMap = new HashMap<String, Object>();
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			InspectionDao.editInsSchemeNum("0", "0", docId, dataAuth);
			QmInspectItemInfo insItemInfo = new QmInspectItemInfo();
			insItemInfo.setDocId(docId);
			insItemInfo.setDataAuth(dataAuth);
			insItemInfo.setDeptId(dataAuth);
			// 检验项目结果信息添加
			for (int k = 0; k < MulitSampleJson.length(); k++) {
				JSONObject json = MulitSampleJson.getJSONObject(k);
				if (!StrKit.isNotBlank(json.get("testResult"))) {
					continue;
				}
				insItemInfo.setMemo(json.optString("memo"));
				insItemInfo.setItemSn(itemSn);
				insItemInfo.setTestItemType(json.optString("testItemType"));
//				insItemInfo.setTestItemName(json.optString("itemTypeName"));
				insItemInfo.setTestItemName(json.optString("testItemName"));
				insItemInfo.setTestRange(json.optString("testRange"));
				insItemInfo.setTestUnit(checkStr(json.optString("testUnit")));
				insItemInfo.setTestValue(json.optString("actualVal", ""));
				if (StrKit.isNotBlank(json.get("maxValue"))) {
					insItemInfo.setMaxValue(json.optString("maxValue"));
				}
				if (StrKit.isNotBlank(json.get("minValue"))) {
					String minValue = StrKit.toString(json.get("minValue"));
					if (minValue != "null") {
						insItemInfo.setMinValue(NumberKit.toBigDecimal(minValue));
					}
					if (json.get("minValue") == null || "".equals(json.get("minValue").toString())
							|| "null".equals(json.get("minValue").toString())) {

						insItemInfo.setMinValue(null);
					}
				}

				if (json.optString("testResult").equals("2")) {
					Map<String, Object> typeMap = InspectionDao.getInsPectByDocNo(docNo, dataAuth);
					testResultFlag = true;
					String errorGrade = json.optString("errorGrade", "");
					String[] errorGrades = errorGrade.split(",");
					for (int i = 0; i < errorGrades.length; i++) {

						// 判断检验单抽样方案项目类型信息是否存在
						int count = InspectionDao.checkSchemeInfo(docId, dataAuth,
								StrKit.isBlank(json.getString("testItemType"))
										|| json.get("testItemType").toString().equals("null") ? ""
												: json.get("testItemType").toString(),
								errorGrades[i]);

						// 通过品质单号校验类型
						if (count < 1) {
							// count= InspectionDao.checkSampleType(docNo,
							// dataAuth,StrKit.toString(json.get("testItemType")),errorGrades[i],typeMap.get("INSEPCT_GRADE")==null?"":typeMap.get("INSEPCT_GRADE").toString());
							count = 1;
							if (count > 0) {
								String res = "";
								if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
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
									transactionManager.rollback(transactionStatus);
									throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), res);
								}
								resFlag = true;
							} else {
//								retMap.put("msg", "检验项目类型设置不存在该检验类型");
//						    	retMap.put("rust", "error");
								transactionManager.rollback(transactionStatus);
								throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade
										.getMessageSource().getProText("检验项目类型设置不存在该检验类型", "default_module"));
							}
						}
					}
				}

				insItemInfo.setTestItemSn(StrKit.toString(json.get("testItemSn")));
				// 2024年4月22日 ztf 优化点: 前端传参修改,后端接受修改
				JSONArray badErrorListJsonList = json.getJSONArray("badErrorList");
				ArrayList<String> errorCodeList = new ArrayList<>();
				ArrayList<String> errorCodeNumList = new ArrayList<>();
				for (int i = 0; i < badErrorListJsonList.length(); i++) {
					JSONObject badErrorListItemJson = badErrorListJsonList.getJSONObject(i);
					String errorCode = badErrorListItemJson.getString("errorCode");
					errorCodeList.add(errorCode);
					String errorCodeNum = badErrorListItemJson.getString("num");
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
				insItemInfo.setTestQty(new BigDecimal(StrKit.toString(json.get("testQty"))));
				// insItemInfo.setErrorQty(new
				// BigDecimal(StrKit.toString(json.get("errorQty"))));
				String errorQtyItem = json.optString("errorQty", "0");

				if (errorQtyItem.equals("")) {
					errorQtyItem = "0";
				}
				insItemInfo.setErrorQty(new BigDecimal(errorQtyItem));

				// 判断检验设备有效期
				if (StrKit.isNotBlank(json.get("testDevice"))) {
					Map<String, Object> dateMap = BussDeviceInfo.getExpireDate(StrKit.toString(json.get("testDevice")),
							dataAuth);
					if (null != dateMap && dateMap.size() > 0 && StrKit.isNotBlank(dateMap.get("EXPIRE_DATE"))) {
						if (DateKit.currentTime()
								.after(DateKit.parse(dateMap.get("EXPIRE_DATE").toString(), "yyyy-MM-dd HH:mm:ss"))) {
//						    	retMap.put("msg", modelAction.getText("设备有效期小于当前时间"));
//						    	retMap.put("rust", "error");
//						    	modelAction.setAjaxMap(retMap);
//						    	return modelAction.AJAX;
							transactionManager.rollback(transactionStatus);
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getProText("设备有效期小于当前时间", "default_module"));
						}
					}
				}

				insItemInfo.setTestDevice(StrKit.toString(json.get("testDevice")));
				insItemInfo.setTestWay(checkStr(StrKit.toString(json.get("testWay"))));
				insItemInfo.setTestContent(StrKit.toString(json.get("testContent")));
				insItemInfo.setTestTime(DateKit.currentTime());
				insItemInfo.setTestUser(userPrincipal.getUserId());
				// 检验顺序
				if (StrKit.isNotBlank(json.get("testOrder"))) {
					String testOrder = StrKit.toString(json.get("testOrder"));
					if (testOrder != "null") {
						insItemInfo.setTestOrder(NumberKit.toBigDecimal(testOrder));
					}
				}

				insItemInfo.setCreateUser(userPrincipal.getUserId());
				insItemInfo.setCreateTime(DateKit.currentTime());
				insItemInfo.setItemSn(StrKit.toString(itemSn));
				insItemInfo.setTestResult(StrKit.toString(json.get("testResult")));
//				insItemInfo.setFileList(StrKit.toString(json.get("fileList")));
//				insItemInfo.setImgList(StrKit.toString(json.get("imgList")));
				insItemInfo.setFileList(json.optString("fileList", ""));
				insItemInfo.setImgList(json.optString("imgList", ""));

				// 是否有检验结果，没检验结果就不保存项目
				if (StrKit.isNotBlank(json.get("testResult"))) {
					insItemInfo.setTestResult(StrKit.toString(json.get("testResult")));
					// 删除这个SN的所有检验项目 再新增（防止存储 检验结果未确认的数据）
					InspectionDao.delInsItembyTestSnAndItemSn(docId, StrKit.toString(json.get("testItemSn")), dataAuth,
							itemSn);
					if (InspectionDao.checkSampleSnbyTestSn(StrKit.toString(json.get("testItemSn")), docId, dataAuth,
							itemSn) == 0) {
						insItemInfo.setId(IdKit.fastSimpleUUID());
						InspectionDao.addInsItem(insItemInfo);
					} else {
						insItemInfo.setId(StrKit.toString(json.get("id")));
						InspectionDao.editSampleItemInfo(insItemInfo, itemSn);
					}
				}
				if (StrKit.toString(json.get("testResult")).equals("0")) {
					isAllItemSave = "N";
				}

				// 修改设备使用次数
				BussDeviceInfo.editUsedTimesBySn("1", dataAuth, StrKit.toString(json.get("testDevice")));
			}
			// 修改母本信息数据
			QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
			insParentInfo.setDataAuth(dataAuth);
			insParentInfo.setItemSn(itemSn);
			insParentInfo.setDocId(docId);
			insParentInfo.setDeptId(dataAuth);
			insParentInfo.setEditTime(DateKit.currentTime());
			insParentInfo.setEditUser(userPrincipal.getUserId());
			insParentInfo.setItemQty(new BigDecimal(itemQty));
			insParentInfo.setLossQty(StrKit.isBlank(lossQty) ? null : new BigDecimal(lossQty));
			insParentInfo.setTestQty(StrKit.isBlank(testQty) ? null : new BigDecimal(testQty));
			insParentInfo.setSamplingQty(StrKit.isBlank(samplingQty) ? null : new BigDecimal(samplingQty));
			insParentInfo.setTestStatus("1");
			insParentInfo.setErrorQty(StrKit.isBlank(errorQty) ? null : new BigDecimal(errorQty));
			insParentInfo.setTestTime(DateKit.currentTime());
			insParentInfo.setTestUser(userPrincipal.getUserId());
			insParentInfo.setTestResult(testResultFlag ? "2" : "1");
			InspectionDao.editInsParent(insParentInfo);
			Map<String, String> msMap = new HashMap<String, String>();
			List<Map<String, Object>> parentList = InspectionDao.getParentInfo(docId, dataAuth, null, "");
			retMap.put("parentList", parentList);
			retMap.put("result", "OKO");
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
			transactionManager.commit(transactionStatus);

			return (T) Result.success(retMap);
		} catch (Exception e) {
			LOGGER.error("SaveSampleInfo异常=={}",e);
			// 事务回滚
			transactionManager.rollback(transactionStatus);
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
