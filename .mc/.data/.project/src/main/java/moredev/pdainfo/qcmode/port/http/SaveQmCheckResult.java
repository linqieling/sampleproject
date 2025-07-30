
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.device.info.BussDeviceInfo;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectItemInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;
import net.bytebuddy.asm.Advice.This;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.http.IHttpService;

/**
 * 保存检验项目结果
 * 
 * @author lcb
 * @Date 2022年11月1日
 */
public class SaveQmCheckResult implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {

		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		HttpServletRequest request = context.getRequest();
		String requestInfo = CommonMethod.paramsString(request, logging);
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		String loginName = request.getParameter("name");
		// 用户ID
		String userId = request.getParameter("userId");
		// 部门ID
		String deptId = request.getParameter("deptId");
		// item检验项字符串
		String jsonString = request.getParameter("mulitSampleInfo");
		// 单据号
		String docNo = context.getRequest().getParameter("docNo");
		// 单据ID
		String docId = context.getRequest().getParameter("docId");
		// 计划数量 即 应抽数量
		String planQty = request.getParameter("planQty");
		// 物料料号，传ID值
		String itemCode = request.getParameter("itemCode");
		// 物料SN
		String itemSn = request.getParameter("itemSn");
		// 物料数量
		String itemQty = request.getParameter("itemQty");
		// 检验数量
		String testQty = request.getParameter("testQty");
		// 损耗数量
		String lossQty = request.getParameter("lossQty");
		// 不良数量
		String errorQty = request.getParameter("errorQty");
		// 抽样数量
		String samplingQty = request.getParameter("samplingQty");
		// 自动审核
		String autoFlag = request.getParameter("autoFlag");
		// 人工/系统 判定
		String judgeMode = request.getParameter("judgeMode");
		// MRB生成 人工/系统 判定
		String mrbGenType = request.getParameter("mrbGenType");
		// 关联单号
		String conDoc = request.getParameter("conDoc");
		// 检验结果true-ng false-ok
		boolean testResultFlag = false;
		JSONObject labelObj = null;
		try {
			jsonString = URLDecoder.decode(jsonString, "UTF-8");
			System.out.println("jsonString" + jsonString);
//    				logging.error("jsonString"+jsonString);
			labelObj = new JSONObject(jsonString);
			System.out.println("val=eee=" + labelObj.get("errorQty"));
		} catch (Exception e1) {
			logging.error("val=eee=", e1);
		}

		if (StrKit.isBlank(itemSn)) {
			return Result.fail(CommonMethod.getMulLaguageString("样本SN未输入"));
		}
		if (StrKit.isBlank(itemQty)) {
			return Result.fail(CommonMethod.getMulLaguageString("请输入样本SN并回车"));
		}
		boolean resFlag = false;
		String isAllItemSave = "Y";// 是否所有项目都有检验结果
		List<Map<String, Object>> tagList1 = new ArrayList<Map<String, Object>>();
		// 删除物料SN多余的检验项目信息
		dataBaseUtils.delInsItem(docId, dataAuth, itemSn, "1");
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		Map<String, Object> retMap = new HashMap<String, Object>();
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			dataBaseUtils.editInsSchemeNum("0", "0", docId, dataAuth);
			QmInspectItemInfo insItemInfo = new QmInspectItemInfo();
			insItemInfo.setDocId(docId);
			insItemInfo.setDataAuth(dataAuth);
			insItemInfo.setDeptId(dataAuth);
			insItemInfo.setItemSn(itemSn);
			insItemInfo.setTestItemType(labelObj.optString("testItemType"));
			insItemInfo.setTestItemName(labelObj.optString("testItemName"));
			insItemInfo.setTestRange(labelObj.optString("testRange"));
			insItemInfo.setTestUnit(checkStr(labelObj.optString("testUnit")));
			insItemInfo.setTestValue(labelObj.optString("actualVal", ""));
			if (StrKit.isNotBlank(labelObj.get("maxValue"))) {
				insItemInfo.setMaxValue(labelObj.optString("maxValue"));
			}
			if (StrKit.isNotBlank(labelObj.get("minValue"))) {
				String minValue = StrKit.toString(labelObj.get("minValue"));
				if (minValue != "null") {
					insItemInfo.setMinValue(NumberKit.toBigDecimal(minValue));
				}
				if (labelObj.get("minValue") == null || "".equals(labelObj.get("minValue").toString())
						|| "null".equals(labelObj.get("minValue").toString())) {
					insItemInfo.setMinValue(null);
				}
			}

			if (labelObj.optString("testResult").equals("2")) {
				Map<String, Object> typeMap = dataBaseUtils.getInsPectByDocNo(docNo, dataAuth);
				testResultFlag = true;
				String errorGrade = labelObj.optString("errorGrade", "");
				String[] errorGrades = errorGrade.split(",");
				for (int i = 0; i < errorGrades.length; i++) {

					// 判断检验单抽样方案项目类型信息是否存在
					int count = dataBaseUtils.checkSchemeInfo(docId, dataAuth,
							StrKit.isBlank(labelObj.getString("testItemType"))
									|| labelObj.get("testItemType").toString().equals("null") ? ""
											: labelObj.get("testItemType").toString(),
							errorGrades[i]);

					// 通过品质单号校验类型
					if (count < 1) {
						// count= InspectionDao.checkSampleType(docNo,
						// dataAuth,StrKit.toString(json.get("testItemType")),errorGrades[i],typeMap.get("INSEPCT_GRADE")==null?"":typeMap.get("INSEPCT_GRADE").toString());
						count = 1;
						if (count > 0) {
							String res = "";
							if ("pg".equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
								res = "OK";
							} else {
								res = "OK";
							}
							if (!res.equals("OK")) {
								transactionManager.rollback(transactionStatus);
								throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), CommonMethod.getMulLaguageString(res));
							}
							resFlag = true;
						} else {
//    								retMap.put("msg", "检验项目类型设置不存在该检验类型");
//    						    	retMap.put("rust", "error");
							transactionManager.rollback(transactionStatus);
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getProText("检验项目类型设置不存在该检验类型", "default_module"));
						}
					}
				}
			}

			insItemInfo.setTestItemSn(StrKit.toString(labelObj.get("testItemSn")));

			insItemInfo.setErrorCode(labelObj.optString("errorCode", ""));
			// insItemInfo.setErrorCode(StrKit.toString(json.get("errorCode")));
			insItemInfo.setTestQty(new BigDecimal(StrKit.toString(labelObj.get("testQty"))));
			// insItemInfo.setErrorQty(new
			// BigDecimal(StrKit.toString(json.get("errorQty"))));
			String errorQtyItem = labelObj.optString("errorQty", "0");

			if (errorQtyItem.equals("")) {
				errorQtyItem = "0";
			}
			insItemInfo.setErrorQty(new BigDecimal(errorQtyItem));
			// 判断检验设备有效期
			if (StrKit.isNotBlank(labelObj.get("testDevice"))) {
				Map<String, Object> dateMap = BussDeviceInfo.getExpireDate(StrKit.toString(labelObj.get("testDevice")),
						dataAuth);
				if (null != dateMap && dateMap.size() > 0 && StrKit.isNotBlank(dateMap.get("EXPIRE_DATE"))) {
					if (DateKit.currentTime()
							.after(DateKit.parse(dateMap.get("EXPIRE_DATE").toString(), "yyyy-MM-dd HH:mm:ss"))) {
						transactionManager.rollback(transactionStatus);
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
								ServiceFacade.getMessageSource().getProText("设备有效期小于当前时间", "default_module"));
					}
				}
			}

			insItemInfo.setTestDevice(StrKit.toString(labelObj.get("testDevice")));
			insItemInfo.setTestWay(checkStr(StrKit.toString(labelObj.get("testWay"))));
			insItemInfo.setTestContent(StrKit.toString(labelObj.get("testContent")));
			insItemInfo.setTestTime(DateKit.currentTime());
			insItemInfo.setTestUser(userId);
			// 检验顺序
			if (StrKit.isNotBlank(labelObj.get("testOrder"))) {
				String testOrder = StrKit.toString(labelObj.get("testOrder"));
				if (testOrder != "null") {
					insItemInfo.setTestOrder(NumberKit.toBigDecimal(testOrder));
				}
			}

			insItemInfo.setCreateUser(userId);
			insItemInfo.setCreateTime(DateKit.currentTime());
			insItemInfo.setItemSn(StrKit.toString(itemSn));
			insItemInfo.setTestResult(StrKit.toString(labelObj.get("testResult")));
			insItemInfo.setFileList(labelObj.optString("fileList", ""));
			insItemInfo.setImgList(labelObj.optString("imgList", ""));
			// 是否有检验结果，没检验结果就不保存项目
			if (StrKit.isNotBlank(labelObj.get("testResult"))) {
				insItemInfo.setTestResult(StrKit.toString(labelObj.get("testResult")));
				// 删除这个SN的所有检验项目 再新增（防止存储 检验结果未确认的数据）
				dataBaseUtils.delInsItembyTestSnAndItemSn(docId, StrKit.toString(labelObj.get("testItemSn")), dataAuth,
						itemSn, loginName, userId);
				if (dataBaseUtils.checkSampleSnbyTestSn(StrKit.toString(labelObj.get("testItemSn")), docId, dataAuth,
						itemSn) == 0) {
					insItemInfo.setId(IdKit.fastSimpleUUID());
					dataBaseUtils.addInsItem(insItemInfo);
				} else {
					insItemInfo.setId(StrKit.toString(labelObj.get("id")));
					dataBaseUtils.editSampleItemInfo(insItemInfo, itemSn);
				}
			}
			if (StrKit.toString(labelObj.get("testResult")).equals("0")) {
				isAllItemSave = "N";
			}

			// 修改设备使用次数
			dataBaseUtils.editUsedTimesBySn("1", dataAuth, StrKit.toString(labelObj.get("testDevice")));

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
			dataBaseUtils.editInsParent(insParentInfo, loginName, userId);
			Map<String, String> msMap = new HashMap<String, String>();
			List<Map<String, Object>> parentList = dataBaseUtils.getParentInfo(docId, dataAuth, null, "");
			retMap.put("parentList", parentList);
			retMap.put("result", "OK");
			msMap.put("msg", CommonMethod.getMulLaguageString("保存成功"));
			if (resFlag) {
				tagList1 = dataBaseUtils.getSchemeInfo(docId, dataAuth);
			}
			dataBaseUtils.getSchemeInfoSub(docNo, dataAuth, userId, docId);
			// 事务提交
			transactionManager.commit(transactionStatus);
			/*
			 * {"code": "200","msg": "保存成功"}
			 */
			CommonMethod.addLogForPost(url, ip, port, requestInfo, new Gson().toJson(Result.success(map)), request);
			return Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			logging.error("===========品质作业-保存检验项目-异常开始===========");
			logging.error("e=" + this.getClass(), e);
			logging.error("===========品质作业-保存检验项目-异常结束===========");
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
