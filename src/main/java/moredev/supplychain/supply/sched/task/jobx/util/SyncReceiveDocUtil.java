package moredev.supplychain.supply.sched.task.jobx.util;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.BoolConstants;
import com.more.mes.common.CommonMethod;
import com.more.mes.common.DocTypeConstants;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.desutils.sign.secure.HttpUtil;
import com.more.mes.util.desutils.sign.secure.encrypt.DESUtil;
import com.more.mes.util.log.BussLogger;
import com.more.mes.util.log.ScmLogUtil;

import moredev.common.cls.label.LabelPrinting;
import moredev.common.cls.scm.ScmSyncUtil;
import moredev.supplychain.scmlog.model.entity.SyncCloud;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveErpInfo;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * @Description:SCM同步通用方法工具类
 * @version 1.0
 * @author hqj
 * @date 2022年11月17日 下午3:23:57
 */
public class SyncReceiveDocUtil {
	public static final String VR_CLASS = "G011";
	public static final String VR_VALUE = "1";
	public static final String DOC_STATUS = "1";
	public static final String DISPATCH_SN = "SCPGRKD01_SYS";
	private static final String RES_KEY = "sub_list";
	public void insertWmsReceiveErpInfo(DaoSupport daoSupport, String n2DataAuth, Date nowDate, String docNo,
		String itemId, String itemCode, String poDoc, String poItemSeq, String poPlanNum) {
		WmsReceiveErpInfo wmsReceiveErpInfo = new WmsReceiveErpInfo();
		wmsReceiveErpInfo.setId(IdKit.simpleUUID());
		wmsReceiveErpInfo.setCreateTime(nowDate);
		wmsReceiveErpInfo.setDataAuth(n2DataAuth);
		wmsReceiveErpInfo.setItemId(itemId);
		wmsReceiveErpInfo.setReceiveDoc(docNo);
//		wmsReceiveErpInfo.setItemCode(itemCode);
		wmsReceiveErpInfo.setPoDoc(poDoc);
		wmsReceiveErpInfo.setPoItemSeq(poItemSeq);
		wmsReceiveErpInfo.setPoPlanNum(new BigDecimal(poPlanNum));

		daoSupport.insert(wmsReceiveErpInfo);
	}

	public void insertReceiveItem(DaoSupport daoSupport, String n2DataAuth, Date nowDate, String docNo, String itemId,String itemCodeId,
			String itemCode, String poDoc, String poPlanNum, String whCode, String seq, String docId,
			String whId,String userId,String deptId,String poId) {
		WmsReceiveItem receiveItem = new WmsReceiveItem();
		receiveItem.setId(itemId);
		receiveItem.setDeptId("5f374e50f4b14de2b43227335901bbf2");
		receiveItem.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
		receiveItem.setItemCodeId(itemCodeId);
		receiveItem.setDataAuth(n2DataAuth);
		receiveItem.setCreateTime(nowDate);
		receiveItem.setDocNo(docNo);
//		receiveItem.setWhCode(whCode);
        receiveItem.setAttrGroupId(poId);
		receiveItem.setItemSeq(new BigDecimal(seq));
		receiveItem.setItemCode(itemCode);
		receiveItem.setWhId(whId);
		//入库单主表id
		receiveItem.setReceiveDocId(docId);
		receiveItem.setPlanQty(new BigDecimal(poPlanNum));
		receiveItem.setGiftQty(new BigDecimal(0));
		receiveItem.setReceiveQty(new BigDecimal(0));
		receiveItem.setHandoverQty(new BigDecimal(0));
		receiveItem.setStatus(DOC_STATUS);
		receiveItem.setConnectDoc(poDoc);
		daoSupport.insert(receiveItem);
	}

	public WmsReceiveDoc initReceiveDocByReceiveMap(String n2DataAuth, JSONObject receiveJo) {
		String docNo = (String) receiveJo.get("OUT_CODE");
		String id = (String) receiveJo.get("ID");
		WmsReceiveDoc wmsReceiveDoc = new WmsReceiveDoc();
		wmsReceiveDoc.setId(id);
		wmsReceiveDoc.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
		wmsReceiveDoc.setDeptId("5f374e50f4b14de2b43227335901bbf2");
		wmsReceiveDoc.setDataAuth(n2DataAuth);
		wmsReceiveDoc.setCreateTime(new Date());
		wmsReceiveDoc.setDocNo(docNo);
		wmsReceiveDoc.setDocType(DocTypeConstants.DJ02);
		wmsReceiveDoc.setDocStatus(DOC_STATUS);
		
		wmsReceiveDoc.setPlanReceiveDate(new Date());
		wmsReceiveDoc.setIsUrgent(BoolConstants.FALSE);
		wmsReceiveDoc.setDispatchSn(DISPATCH_SN);
		wmsReceiveDoc.setIsUploadErp(BoolConstants.FALSE);
		wmsReceiveDoc.setMemo((String) receiveJo.get("MEMO"));
		wmsReceiveDoc.setIsSyncMl(BoolConstants.FALSE);
		return wmsReceiveDoc;
	}

	public JSONObject getHttpResponse(JSONObject paramJo, String modelName, String methodName, String dataAuth) {
		Date beginTime = new Date();
		String url = CommonMethod.getScmURL(methodName, modelName, dataAuth);
		JSONObject result = null;
		StackTraceElement[] stackTrace = (new Throwable()).getStackTrace();
		JSONObject resultJo = new JSONObject();
		BussLogger.productInfo(this.getClass(), paramJo.toString());
		BussLogger.productInfo(LabelPrinting.class, methodName + "-请求报文：" + paramJo.toString());
		try {
			String encryString = DESUtil.encrptString(paramJo.toString(), ScmSyncUtil.getScmAppKey(dataAuth));
			resultJo.put("body", encryString);
			HttpUtil util = new HttpUtil();
			BussLogger.productInfo(this.getClass(), url);
			result = util.sendDataToScm(url, resultJo);
			BussLogger.productInfo(LabelPrinting.class, methodName + "-回传报文：" + result.toString()); 
			JSONObject res = result.getJSONObject("res");
//			//当salesStatus为4，即必须审核完成完成后才能同步，默认隔天同步一次日志
			if(modelName.equals("salesOutDataQuery") && methodName.equals("salesOutDataQuery")) {
				JSONArray listJa = res.getJSONArray("msg");
				String syncCloudSql = "select * from T_SYNC_CLOUD where data_auth = ? and model_name = ? and method_name = ?";
				SyncCloud syncCloud = ServiceFacade.getDaoSupport().queryForBean(syncCloudSql, new Object[] {dataAuth,modelName,methodName},SyncCloud.class);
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
					if(listJa.length() != 0) {
						ScmLogUtil.saveScmLog(dataAuth, "", beginTime, new Date(), stackTrace[stackTrace.length - 1].getClassName(),
								paramJo.toString(), result == null ? "2" : "1", result == null ? null : result.toString(),
								modelName, methodName);
					}
				}else {
					String dateStr = syncCloud.getValue();
					Date date = sdf.parse(dateStr);
					Calendar calendarBegin = DateKit.calendar();
					Calendar calendarEnd = DateKit.calendar();
					calendarBegin.setTime(date);
					long diffDays = (calendarEnd.getTimeInMillis() - calendarBegin.getTimeInMillis()) / (1000 * 60 * 60 * 24);
					if(diffDays >= 1 && listJa.length() != 0) {
						ScmLogUtil.saveScmLog(dataAuth, "", beginTime, new Date(), stackTrace[stackTrace.length - 1].getClassName(),
								paramJo.toString(), result == null ? "2" : "1", result == null ? null : result.toString(),
								modelName, methodName);
						
						syncCloud.setValue(sdf.format(calendarEnd.getTime()));
						ServiceFacade.getDaoSupport().update(syncCloud);
					}
				}
			}else if(modelName.equals("OutSalesPrintRecord") && methodName.equals("OutSalesPrintRecord")) {
				JSONArray listJa = res.getJSONArray("data");
				String syncCloudSql = "select * from T_SYNC_CLOUD where data_auth = ? and model_name = ? and method_name = ?";
				SyncCloud syncCloud = ServiceFacade.getDaoSupport().queryForBean(syncCloudSql, new Object[] {dataAuth,modelName,methodName},SyncCloud.class);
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
					if(listJa.length() != 0) {
						ScmLogUtil.saveScmLog(dataAuth, "", beginTime, new Date(), stackTrace[stackTrace.length - 1].getClassName(),
								paramJo.toString(), result == null ? "2" : "1", result == null ? null : result.toString(),
								modelName, methodName);
					}
				}else {
					String dateStr = syncCloud.getValue();
					Date date = sdf.parse(dateStr);
					Calendar calendarBegin = DateKit.calendar();
					Calendar calendarEnd = DateKit.calendar();
					calendarBegin.setTime(date);
					long diffDays = (calendarEnd.getTimeInMillis() - calendarBegin.getTimeInMillis()) / (1000 * 60 * 60 * 24);
					if(diffDays >= 1 && listJa.length() != 0) {
						ScmLogUtil.saveScmLog(dataAuth, "", beginTime, new Date(), stackTrace[stackTrace.length - 1].getClassName(),
								paramJo.toString(), result == null ? "2" : "1", result == null ? null : result.toString(),
								modelName, methodName);
						
						syncCloud.setValue(sdf.format(calendarEnd.getTime()));
						ServiceFacade.getDaoSupport().update(syncCloud);
					}
				}
			}
			else {
				ScmLogUtil.saveScmLog(dataAuth, "", beginTime, new Date(), stackTrace[stackTrace.length - 1].getClassName(),
						paramJo.toString(), result == null ? "2" : "1", result == null ? null : result.toString(),
						modelName, methodName);
			}
//			ScmLogUtil.saveScmLog(dataAuth, "", beginTime, new Date(), stackTrace[stackTrace.length - 1].getClassName(),
//			paramJo.toString(), result == null ? "2" : "1", result == null ? null : result.toString(),
//			modelName, methodName);
		} catch (Exception e) {
			BussLogger.productError(LabelPrinting.class, methodName + "-错误信息：" + e.toString());
			ScmLogUtil.saveScmLog(dataAuth, "", beginTime, new Date(), stackTrace[stackTrace.length - 1].getClassName(),
					paramJo.toString(), result == null ? "2" : "1", result == null ? null : result.toString(),
					modelName, methodName);
			return result;
		}
		return result;
	}

//	public void updateReceveItem(DaoSupport daoSupport, String planNumber, String purchaseCode,
//			ReceiveItem receiveItem) {
//		receiveItem.setPlanQty(receiveItem.getPlanQty().add(new BigDecimal(planNumber)));
//		String connectDoc = receiveItem.getConnectDoc();
//		if (StrKit.isNotBlank(connectDoc) && StrKit.isNotBlank(purchaseCode)) {
//			String[] connectDocs = connectDoc.split(",");
//			if (!StrKit.containsAny(purchaseCode, connectDocs)) {
//				receiveItem.setConnectDoc(connectDoc.concat(",").concat(purchaseCode));
//			}
//		}
//		daoSupport.update(receiveItem);
//	}

	public List<SysParameterIni> getSysParameterListWithScm() {
		return DBUtil.getParameterList(SyncReceiveDocUtil.VR_CLASS, "", SyncReceiveDocUtil.VR_VALUE);
	}

	/**
	 * 
	 * @Description: 获取数据中最下级的sub_list 集合，将该集合中的数据插入detailListArray
	 * @author hqj
	 * @date 2022年11月16日 下午5:35:15
	 * @param jo
	 * @param detailListArray
	 */
	public void getDetailListArray(JSONObject jo, JSONArray detailListArray) {
		if (jo.has(RES_KEY)) {
			JSONArray detailArray = jo.getJSONArray(RES_KEY);
			for (int i = 0; i < detailArray.length(); i++) {
				JSONObject tempJo = detailArray.getJSONObject(i);
				getDetailListArray(tempJo, detailListArray);
			}
		} else {
			detailListArray.put(jo);
		}
	}
}

