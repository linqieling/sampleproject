
package moredev.supplychain.supply.sched.task.jobx;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.common.cls.label.LabelPrinting;
import com.more.mes.util.log.BussLogger;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.common.cls.scm.ScmSyncUtil;
import moredev.supplychain.scmlog.model.entity.SyncCloud;
import moredev.supplychain.supply.sched.task.jobx.util.SyncReceiveDocUtil;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;

/**
 * 
 * @Description:BC-MES获取SCM供应商的到货单信息
 * @author hqj
 * @date 2022年11月16日 上午11:09:30
 */
public class ScmToN2Sync implements Job {

	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			List<SysParameterIni> parameterList = syncReceiveDocUtil.getSysParameterListWithScm();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			if (parameterList != null & !parameterList.isEmpty()) {
				for (int index = 0; index < parameterList.size(); index++) {
					String dataAuth = parameterList.get(index).getDataAuth();
					// N2同步云标签
					String sql = "SELECT COUNT(0) FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS='WMS040' AND T.VR_VALUE='1' AND T.DATA_AUTH=? ";
					int count = daoSupport.queryForInt(sql, new Object[] { dataAuth });
					if (count > 0) {
						Calendar calendar = DateKit.calendar();
						//默认同步一天的数据，如果一天内单据未审核，数据将同步失败
						calendar.add(Calendar.DATE, -1);
						String beginTime = sdf.format(calendar.getTime());
						JSONObject params = new JSONObject();
						Date nowDate = new Date();
						Calendar calendarEnd = Calendar.getInstance();
						calendarEnd.add(Calendar.DATE, 0);
						params.put("beginDate",beginTime);
						params.put("endDate", DateKit.date(calendarEnd).toDateStr());
						params.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
						//审核完成才同步
                        params.put("salesStatus","4");
						scmToN2SyncFun(daoSupport, syncReceiveDocUtil, dataAuth, params, nowDate);
					}
				}
			}
		} catch (Exception e) {
			BussLogger.productError(this.getClass(), "发生错误：" + e.toString());
			e.printStackTrace();
		}
	}

	public void scmToN2SyncFun(DaoSupport daoSupport, SyncReceiveDocUtil syncReceiveDocUtil, String dataAuth,
			JSONObject params, Date nowDate) throws Exception {
		String modelName = "salesOutDataQuery";
		String methodName = "salesOutDataQuery";
		JSONObject result = syncReceiveDocUtil.getHttpResponse(params, modelName, methodName, dataAuth);
		if(result != null) {
			boolean flag = result.optBoolean("success", false);
			if (flag) {
				JSONObject objectResult = result.getJSONObject("res");
				String code = objectResult.optString("code");
				if (ResponseCode.SUCCESS.getCode().equals(code)) {
					JSONArray receiveList = objectResult.getJSONArray("msg");
					for (int j = 0; j < receiveList.length(); j++) {
						JSONObject tempJo = receiveList.getJSONObject(j);
						JSONObject receiveJo = tempJo.getJSONObject("list");
						if (receiveJo != null && !receiveJo.isEmpty()) {
							String status = receiveJo.optString("VALUE");
							//if (!"审核通过".equals(status)) {
							//	continue;
							//}
							String docNo = receiveJo.optString("OUT_CODE", null);
							String sqlGetReceiveDoc = "SELECT *  FROM T_WMS_RECEIVE_DOC A"
									+ " WHERE A.DATA_AUTH = ? AND A.DOC_NO = ?";
							List<Map<String, Object>> lsReceiveDoc = daoSupport
									.queryForMapList(sqlGetReceiveDoc, new Object[] { dataAuth, docNo });
							//判断是否下载过
							if (lsReceiveDoc != null && !lsReceiveDoc.isEmpty()) {
								continue;
							}
							//采购单号
							String tPurchasCode = receiveJo.optString("PURCHASE_CODE", null);
							JSONArray detailArray = tempJo.getJSONArray("OUT_DETAIL");
							if (StrKit.isBlank(tPurchasCode)) {
								if (null != detailArray && detailArray.length() != 0) {
									tPurchasCode = detailArray.getJSONObject(detailArray.length() - 1)
											.optString("PURCHASE_CODE");
								}
							}
							//判断是不是该组织机构上传的采购单号
							String poDocSql = "SELECT * from T_WMS_PO_INFO where PO_DOC = ? AND DATA_AUTH = ?";
							PurchaseOrder lsPoDoc = daoSupport.queryForBean(poDocSql,
									new Object[] { tPurchasCode, dataAuth },PurchaseOrder.class);
							if(lsPoDoc == null) {
								continue;
							}
							String userId  = lsPoDoc.getCreateUser();
							String deptId = lsPoDoc.getDeptId();
							WmsReceiveDoc wmsReceiveDoc = syncReceiveDocUtil.initReceiveDocByReceiveMap(dataAuth,
									receiveJo);
							wmsReceiveDoc.setScmReceiveType("1");
//							wmsReceiveDoc.setSupplierCode(lsPoDoc.getSupplierCode());
							wmsReceiveDoc.setSupplierId(lsPoDoc.getSupplierId());
							daoSupport.insert(wmsReceiveDoc);

							for (int k = 0; k < detailArray.length(); k++) {
								try {
									String itemId = null;
									JSONObject detailJo = detailArray.getJSONObject(k);
									String poDetailItemSql = "SELECT * from T_WMS_PO_DETAIL where id = ?";
									//采购单明细id
									String podetailId = detailJo.optString("EXT_COLUMN4");
									PurchaseOrderDetail purchaseOrderDetail = ServiceFacade.getDaoSupport().queryForBean(poDetailItemSql, new Object[] {podetailId},PurchaseOrderDetail.class);
									String itemCode = detailJo.optString("MATERIAL_CODE", null);
									CoItem coItem = BaseInfoDao.getItem(itemCode, dataAuth);
									String itemCodeId = purchaseOrderDetail.getItemCodeId();
									//采购单id
	                                String poId = lsPoDoc.getId();
									String poDoc = detailJo.optString("PURCHASE_CODE", null);
									String poItemSeq = detailJo.optString("ITEM_NUMBER", null);
									// 需要转换成数值，当无值时给默认值0
									String poPlanNum = detailJo.optString("PLAN_NUMBER", "0");
									// 存在数据，对数据更新
									itemId = IdKit.simpleUUID();
									String whId = purchaseOrderDetail.getWhId();
									String whCodeSql = "SELECT area_sn from T_WMS_AREA where id = ?";
									String whCode = ServiceFacade.getDaoSupport().queryForObject(whCodeSql,new Object[] {whId} , String.class);
									syncReceiveDocUtil.insertReceiveItem(daoSupport, dataAuth, nowDate, docNo, itemId, itemCodeId,
											itemCode, poDoc, poPlanNum, whCode, poItemSeq, wmsReceiveDoc.getId(),whId,userId,deptId,poId);
								}catch(Exception e) {
									BussLogger.cloudError(new LabelPrinting().getClass(), "同步送货清单云标签接口：" + e.getMessage());
									continue;
								}
//								syncReceiveDocUtil.insertWmsReceiveErpInfo(daoSupport, dataAuth, nowDate,
//										docNo, itemId,
//										itemCode, poDoc, poItemSeq, poPlanNum);
							}
						}
					}
				}
			}
		}
	}
}
