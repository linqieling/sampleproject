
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
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.BoolConstants;
import com.more.mes.common.DocTypeConstants;
import moredev.common.cls.label.LabelPrinting;
import com.more.mes.util.log.BussLogger;

import moredev.common.cls.scm.ScmSyncUtil;
import moredev.supplychain.scmlog.model.entity.SyncCloud;
import moredev.supplychain.supply.sched.task.jobx.util.SyncReceiveDocUtil;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;

/**
 * 
 * @Description:MES获取SCM到货单信息
 * @author hqj
 * @date 2022年11月17日 下午3:10:02
 */
public class SyncPoRecive implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			List<SysParameterIni> sysParameterInis = syncReceiveDocUtil.getSysParameterListWithScm();
			if (sysParameterInis == null || sysParameterInis.isEmpty()) {
				BussLogger.productError(this.getClass(), "purchaseInSyncOut-没有组织机构");
				return;
			}
   			SimpleDateFormat sdfFull = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String endTime = sdfFull.format(new Date());
			for (int i = 0; i < sysParameterInis.size(); i++) {
				String dataAuth = String.valueOf(sysParameterInis.get(i).getDataAuth());
				JSONObject finalParamJo = new JSONObject();
				JSONObject paramJo = new JSONObject();
				String modelName = "purchaseInSyncOut";
				String methodName = "purchaseInSyncOut";
				String beginTimeSql = "select value from T_SYNC_CLOUD where data_auth = ? and model_name = ? and method_name = ?";
				String beginTime = ServiceFacade.getDaoSupport().queryForObject(beginTimeSql, new Object[] {dataAuth,modelName,methodName},String.class);
				if(beginTime == null) {
					Calendar calendar = DateKit.calendar();
					calendar.add(Calendar.DATE, -3);
					beginTime = sdfFull.format(calendar.getTime());
				}
				paramJo.put("createTimeStart", beginTime);
				paramJo.put("createTimeEnd", endTime);
				finalParamJo.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
				finalParamJo.put("map", paramJo);
				purchaseInSyncOut(daoSupport, finalParamJo, dataAuth);
			}
		} catch (Exception e) {
			BussLogger.productError(this.getClass(), "purchaseInSyncOut-发生错误：" + e.getMessage());
			return;
		}
  }

	public void purchaseInSyncOut(DaoSupport daoSupport, JSONObject paramJo, String dataAuth) {
		try {
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			String modelName = "purchaseInSyncOut";
			String methodName = "purchaseInSyncOut";
			JSONObject result = syncReceiveDocUtil.getHttpResponse(paramJo, modelName, methodName, dataAuth);
			if(result != null) {
				String syncCloudSql = "select * from T_SYNC_CLOUD where data_auth = ? and model_name = ? and method_name = ?";
				SyncCloud syncCloud = ServiceFacade.getDaoSupport().queryForBean(syncCloudSql, new Object[] {dataAuth,modelName,methodName},SyncCloud.class);
				//更新同步时间
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				if(syncCloud == null) {
					syncCloud = new SyncCloud();
					syncCloud.setCreateTime(DateKit.currentTime());
					syncCloud.setId(IdKit.fastSimpleUUID());
					syncCloud.setDataAuth(dataAuth);
					syncCloud.setModelName(modelName);
					syncCloud.setMethodName(methodName);
					syncCloud.setValue(sdf.format(DateKit.currentTime()));
					ServiceFacade.getDaoSupport().insert(syncCloud);
				}else {
					Calendar calendar = DateKit.calendar();
					calendar.add(calendar.SECOND, -5);
					String date = sdf.format(calendar.getTime());
					syncCloud.setValue(date);
					ServiceFacade.getDaoSupport().update(syncCloud);
				}
				JSONObject res = result.getJSONObject("res");
				Date nowDate = new Date();
				String code = res.optString("code");
				if (!ResponseCode.SUCCESS.getCode().equals(code)) {
					return;
				}
				JSONArray listJa = res.getJSONArray("list");
				for (Object object : listJa) {
					JSONObject jo = (JSONObject) object;
					//入库单
					String docNo = jo.optString("IN_CODE");
					//供应商编码
					String supplierCode = jo.optString("SUPPLIER_CODE");
					//采购单号
					String tPurchaseCode = jo.optString("PURCHASE_CODE");
					// 查看入库单表中是否存在相同单据
					String sqlGetReceiveDoc = "SELECT *  FROM T_WMS_RECEIVE_DOC A WHERE A.DATA_AUTH = ?  AND A.DOC_NO = ?";
					List<Map<String, Object>> lsReceiveDoc = daoSupport.queryForMapList(sqlGetReceiveDoc,
							new Object[] { dataAuth, docNo });
					if (lsReceiveDoc != null && !lsReceiveDoc.isEmpty()) {
						continue;
					}
					//查看是否是该组织机构上传的单据
					String poDocSql = "SELECT * from T_WMS_PO_INFO where PO_DOC = ? AND DATA_AUTH = ?";
					Map<String, Object> lsPoDoc = daoSupport.queryForMap(poDocSql,
							new Object[] { tPurchaseCode, dataAuth });
					if(lsPoDoc == null || lsPoDoc.isEmpty()) {
						continue;
					}	
					// 向入库单据表中插入记录
					String docId = IdKit.fastSimpleUUID();
					String userId = (String) lsPoDoc.get("create_user");
					String deptId = (String) lsPoDoc.get("dept_id");
					String supplierId = (String) lsPoDoc.get("supplier_id");
					insertReceiveDoc(daoSupport, dataAuth, jo, docNo, supplierCode,docId,userId,deptId,supplierId);
					JSONArray detailJa = (JSONArray) jo.get("DETAIL");
					for (Object detail : detailJa) {
						try {
							JSONObject detailJo = (JSONObject) detail;
							String itemId = null;
							String poDetailItemSql = "SELECT * from T_WMS_PO_DETAIL where id = ?";
							//采购明细id
							String poDetailId = detailJo.optString("EXT_COLUMN4");
							PurchaseOrderDetail purchaseOrderDetail = ServiceFacade.getDaoSupport().queryForBean(poDetailItemSql, new Object[] {poDetailId},PurchaseOrderDetail.class);
							String itemCode = detailJo.optString("MATERIAL_CODE");
							String itemCodeId = purchaseOrderDetail.getItemCodeId();
	                        String poId =  (String) lsPoDoc.get("id");
							String poItemSeq = detailJo.optString("ITEM_NUMBER");
							String planNumber = detailJo.optString("PLAN_NUMBER", "0");
							//物料行id
							itemId = IdKit.simpleUUID();
							String whId = purchaseOrderDetail.getWhId();
							String whCodeSql = "SELECT area_sn from T_WMS_AREA where id = ?";
							String whCode = ServiceFacade.getDaoSupport().queryForObject(whCodeSql,new Object[] {whId} , String.class);
							syncReceiveDocUtil.insertReceiveItem(daoSupport, dataAuth, nowDate, docNo, itemId, itemCodeId,
										itemCode, tPurchaseCode, planNumber, whCode, poItemSeq, docId,whId,userId,deptId,poId);
						}catch(Exception e) {
							BussLogger.cloudError(new LabelPrinting().getClass(), "同步送货清单云标签接口：" + e.getMessage());
							continue;
						}
					}
				}
			}
		} catch (Exception e) {
			BussLogger.cloudError(new LabelPrinting().getClass(), "同步送货清单云标签接口：" + e.getMessage());
			return;
		}
		return;
	}
	private void insertReceiveDoc(DaoSupport daoSupport, String dataAuth, JSONObject jo, String docNo,
			String supplierCode,String DocId,String userId,String deptId,String supplierId) {
			WmsReceiveDoc wmsReceiveDoc = new WmsReceiveDoc();
			wmsReceiveDoc.setId(DocId);
			wmsReceiveDoc.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
			wmsReceiveDoc.setDeptId("5f374e50f4b14de2b43227335901bbf2");
			wmsReceiveDoc.setDataAuth(dataAuth);
			wmsReceiveDoc.setCreateTime(new Date());
			wmsReceiveDoc.setDocNo(docNo);
			wmsReceiveDoc.setDocType(DocTypeConstants.DJ02);
			wmsReceiveDoc.setDocStatus(SyncReceiveDocUtil.DOC_STATUS);
			wmsReceiveDoc.setSupplierId(supplierId);
//			wmsReceiveDoc.setSupplierCode(supplierCode);
			wmsReceiveDoc.setPlanReceiveDate(new Date());
			wmsReceiveDoc.setIsUrgent(BoolConstants.FALSE);
			wmsReceiveDoc.setDispatchSn(SyncReceiveDocUtil.DISPATCH_SN);
			wmsReceiveDoc.setIsUploadErp(BoolConstants.FALSE);
			wmsReceiveDoc.setIsSyncMl(BoolConstants.FALSE);
			wmsReceiveDoc.setDocSource("2");
			wmsReceiveDoc.setScmReceiveType("0");
			daoSupport.insert(wmsReceiveDoc);
		
	}
}
