
package com.more.mes.scm;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.CommonMethod;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.desutils.sign.secure.HttpUtil;
import com.more.mes.util.desutils.sign.secure.encrypt.DESUtil;
import com.more.mes.util.log.ScmLogUtil;

import moredev.common.cls.scm.ScmSyncUtil;
import moredev.supplychain.scmlog.model.vo.PoDetailInfoVo;
import moredev.supplychain.scmlog.model.vo.PoDocInfoVo;
import moredev.supplychain.supply.sched.task.jobx.ScmToN2Supplier;
import moredev.wmsinfo.purchasemanagement.dao.BussPurchase;

/**
 * @Title 将采购单同步到供应链
 * @ClassName: PoInfoScmSync
 * @Description: 将采购单同步到供应链
 * @author wzy
 * @date 2022-11-11
 */
public class PoInfoScmSync implements Job {
	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		// TODO

		// 组织机构
		String dataAuth;
		// 调用参数
//		Map<String, String> paramMap = new HashMap<String, String>();
//		// 是否将采购单同步到供应链
//		List<SysParameterIni> isSyncList;
		// 请求参数
		Map<String, Object> resultMap;
		// http请求
		HttpUtil util = new HttpUtil();
		// 接口模块名称
		String modelName = "purchaseCodeInfoSync";
		// 接口方法名称
		String methodName = "purchaseCodeInfoSync";
//		SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
		// 是否同步SCM接口
		List<SysParameterIni> parList = DBUtil.getParameterList("G011", "", "1");
		Date createTime;
		if (CollKit.isNotEmpty(parList)) {
			for (SysParameterIni sysParameterIni : parList) {
				try {
					createTime = DateKit.currentTime();
					dataAuth = sysParameterIni.getDataAuth();
					// 获取SCM的url
					String url = CommonMethod.getScmURL(methodName, modelName, dataAuth);
//					// N2同步云标签
//					isSyncList = DBUtil.getParameterList("WMS040", dataAuth, "2");
//					if (CollKit.isNotEmpty(isSyncList)) {
						resultMap = new HashMap<String, Object>();
						// 获取需要同步的采购单信息
					List<PoDocInfoVo> poList = BussPurchase.getPoInfoBySync(dataAuth);
//						BussLogger.productInfo(this.getClass(), "purchaseCodeInfoSync" + poList);
//						BussLogger.productInfo(this.getClass(), "purchaseCodeInfoSync dataAuth :" + dataAuth);
						if (CollKit.isNotEmpty(poList)) {
						for (PoDocInfoVo poMap : poList) {
								ScmToN2Supplier n2Supplier = new ScmToN2Supplier();
								// 获取需要同步的采购单信息的明细信息
							List<PoDetailInfoVo> itemList = BussPurchase
									.getPoDetailBySync(StrKit.toString(poMap.getExtColumn1()), dataAuth);
								if (null == itemList || itemList.size() == 0) {
									continue;
								}
							String supplierCode = (String) poMap.getSupplierCode();
								String invitationStatus = n2Supplier.supplierPrintRecord(dataAuth, supplierCode);

								if ("已加入".equals(invitationStatus)) {

								poMap.setPurchaseStatus("3");
								poMap.setPurchaseStyle("2");
								}
								JSONObject poJo = new JSONObject(JsonKit.toJson(poMap));
								poJo.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
								poJo.put("detailList", itemList);
							String bodyString = poJo.toString();
								String encryString = DESUtil.encrptString(bodyString,
										ScmSyncUtil.getScmAppKey(dataAuth));
								resultMap.put("body", encryString);
								JSONObject obj = new JSONObject(resultMap);
								JSONObject result1 = util.sendDataToScm(url, obj);
								if (result1 == null) {
									continue;
								}
								boolean flag = (boolean) result1.get("success");
//								String content = null;
								if (flag) {
									JSONObject objectResult = (JSONObject) result1.get("res");
//									content = JsonKit.toJson(objectResult);
									// 全部新增成功
									if (objectResult.get("code").equals("200")) {
									BussPurchase.updatePoInfoBySync(poMap.getPurchaseCode(),
												dataAuth);
									}
								}
								// 添加供应链接口日志信息
								ScmLogUtil.saveScmLog(dataAuth, "", createTime, DateKit.currentTime(),
										this.getClass().getName(), bodyString, flag ? "1" : "2", result1.toString(),
										"purchaseCodeInfoSync", "purchaseCodeInfoSync");
							}
						}
//					}
				} catch (Exception e) {
					// TODO: handle exception
					ScmLogUtil.saveScmLog("", "", null, DateKit.currentTime(), this.getClass().getName(), "", "2",
							e.toString(), "purchaseCodeInfoSync", "purchaseCodeInfoSync");
					e.printStackTrace();
					continue;
				}
			}
		}

	}
}
