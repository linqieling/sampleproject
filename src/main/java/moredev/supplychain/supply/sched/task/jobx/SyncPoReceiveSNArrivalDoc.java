
package moredev.supplychain.supply.sched.task.jobx;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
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
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.util.log.BussLogger;

import moredev.common.cls.label.LabelPrinting;
import moredev.common.cls.scm.ScmSyncUtil;
import moredev.supplychain.scmlog.model.entity.SyncCloud;
import moredev.supplychain.supply.sched.task.jobx.util.SyncReceiveDocUtil;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * 
 * @Description:MES获取SCM到货单打印的SN
 * @author hqj
 * @date 2022年11月18日 上午10:39:54
 */
public class SyncPoReceiveSNArrivalDoc implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
		try {			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
 			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			List<SysParameterIni> sysParameterListWithScm = syncReceiveDocUtil.getSysParameterListWithScm();
			if (sysParameterListWithScm == null || sysParameterListWithScm.isEmpty()) {
				return;
			}
			SimpleDateFormat sdfFull = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String endTime = DateKit.date().toDateStr();
			String methodName = "bePutInStoragePrintRecord";
			String modelName = "bePutInStoragePrintRecord";
			for (int i = 0; i < sysParameterListWithScm.size(); i++) {
				String dataAuth = sysParameterListWithScm.get(i).getDataAuth();
//				String dataAuth = "FA174AFF136D496A87B65443D22357E3";
				JSONObject paramJo = new JSONObject();
				String beginTimeSql = "select value from T_SYNC_CLOUD where data_auth = ? and model_name = ? and method_name = ?";
				String beginTime = ServiceFacade.getDaoSupport().queryForObject(beginTimeSql, new Object[] {dataAuth,methodName,modelName},String.class);
				if(beginTime == null) {
					Calendar calendar = DateKit.calendar();
					calendar.add(Calendar.DATE, -3);
					beginTime = sdfFull.format(calendar.getTime());
				}
				// scm提供摩尔号
				paramJo.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
				paramJo.put("status", "1");
				paramJo.put("beginTime", beginTime);
				paramJo.put("endTime", endTime);
				materialPrintingRecord(daoSupport, paramJo, dataAuth);
			}
		} catch (Exception e) {
			BussLogger.productError(this.getClass(), "同步送货单发生错误：" + e.getMessage());
			return;
		}
  }

	public String materialPrintingRecord(DaoSupport daoSupport, JSONObject paramJo,String dataAuth) {
		try {
			String methodName = "bePutInStoragePrintRecord";
			String modelName = "bePutInStoragePrintRecord";
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			String receiveDoc = paramJo.optString("inCode");
			paramJo.put("status", "1");
			JSONObject result = syncReceiveDocUtil.getHttpResponse(paramJo, modelName, methodName, dataAuth);
			if(result != null) {
				String syncCloudSql = "select * from T_SYNC_CLOUD where data_auth = ? and model_name = ? and method_name = ?";
				SyncCloud syncCloud = ServiceFacade.getDaoSupport().queryForBean(syncCloudSql, new Object[] {dataAuth,modelName,methodName},SyncCloud.class);
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				//更新同步时间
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
				String code = res.optString("code");
				if (!ResponseCode.SUCCESS.getCode().equals(code)) {
					return "NG:" + String.valueOf(res.get("msg"));
				}

				JSONArray dataArray = res.getJSONArray("data");
				// 物料是否存在
				HashSet<String> itemExists = new HashSet<String>();
				JSONArray datailListArray = new JSONArray();
				// 进行新增数据
				if(dataArray.isEmpty()) {
					return "数据为空";
				}
				for (Object object : dataArray) {
					JSONObject jo = (JSONObject) object;
					syncReceiveDocUtil.getDetailListArray(jo, datailListArray);
				}
				if (!datailListArray.isEmpty()) {
					for (int i = 0; i < datailListArray.length(); i++) {
						try {
							JSONObject dataJo = datailListArray.getJSONObject(i);
							String tempSn = dataJo.optString("item_sn");
							String itemCode = dataJo.optString("material_code");
							String docNo = dataJo.optString("bill_code");
							String itemSeq = dataJo.optString("item_number");
							List<Map<String, Object>> itemInfo = BussReceive.isMidItemExists(tempSn, dataAuth);
							if (itemInfo != null && !itemInfo.isEmpty()) {
								itemExists.add(tempSn);
								BussLogger.productError(this.getClass(), "同步送货单SN插入：" + tempSn + " T_WMS_MID_ITEM 存在");
								continue;
							}
							String sqlGetItemSnInfo = "SELECT *  FROM T_CO_ITEM_SN_INFO A WHERE A.DATA_AUTH = ?  AND A.ITEM_SN = ?";
							List<Map<String, Object>> lsItemSnInfo = daoSupport.queryForMapList(sqlGetItemSnInfo,
									new Object[] { dataAuth, tempSn });
							if (lsItemSnInfo != null && !lsItemSnInfo.isEmpty()) {
								BussLogger.productError(this.getClass(), "同步送货单SN插入：" + tempSn + " T_CO_ITEM_SN_INFO 存在");
								continue;
							}
							
							String sqlReceiveItemInfo = "SELECT  dept_id,create_user,id,item_code_id  from T_WMS_RECEIVE_ITEM where doc_No = ? and data_auth = ? and ITEM_SEQ = ?";
							WmsReceiveItem item = ServiceFacade.getDaoSupport().queryForBean(sqlReceiveItemInfo,
									new Object[] { docNo, dataAuth, itemSeq }, WmsReceiveItem.class);
							if (item == null) {
								BussLogger.productError(this.getClass(), "采购入库单:" + docNo + "为空");
								continue;
							}
							String sqlGetSupplierCode = "SELECT A.SUPPLIER_ID FROM T_WMS_RECEIVE_DOC A WHERE A.DATA_AUTH = ? AND A.doc_no = ?";
							Map<String,Object> supplierMap  = daoSupport.queryForMap(sqlGetSupplierCode, new Object[] {dataAuth,docNo});
							String supplierId = (String) supplierMap.get("SUPPLIER_ID");
							WmsMidItem wmsMidItem = getWmsMidItem(dataAuth, item.getCreateUser(), receiveDoc, tempSn, dataJo);
							wmsMidItem.setDocNo(docNo);
							wmsMidItem.setDeptId(item.getDeptId());
							wmsMidItem.setItemCodeId(item.getItemCodeId());
							wmsMidItem.setSupplierId(supplierId);
							daoSupport.insert(wmsMidItem);
						}catch(Exception e){
							BussLogger.productError(LabelPrinting.class, "发生错误" + e.toString());
							continue;
						}
			
					}
				}
			}
		} catch (Exception e) {
			BussLogger.cloudError(new LabelPrinting().getClass(), "同步送货清单云标签接口：" + e.getMessage());
			BussLogger.productError(LabelPrinting.class, "发生错误" + e.toString());
			e.printStackTrace();
			return "NG:" + e.getMessage();
		}
		return "OK";
	}



	private WmsMidItem getWmsMidItem(String dataAuth, String userId, String receiveDoc, String tempSn,
			 JSONObject jo) throws ParseException {
		String billCode = jo.optString("bill_code");
		int itemQty = jo.optInt("num");
		int itemSeq = jo.optInt("item_number");
		String itemLot = jo.optString("item_lot");
		String itemCode = jo.optString("material_code");
		String proDuceDate = jo.optString("crate_date");
		String packFirst = jo.optString("first_sn");
		String packSecond = jo.optString("second_sn");
		String packThird = jo.optString("third_sn");
		String custCode = jo.optString("customer_code");
		String unit = jo.optString("unit");
		String createDate = jo.optString("crate_date");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");  
	    Date proDuceDateNow = sdf.parse(proDuceDate); 
	    Date createDateNow = sdf.parse(createDate); 
	    
		WmsMidItem wmsMidItem = new WmsMidItem();
		wmsMidItem.setItemSn(tempSn);
		wmsMidItem.setDocNo(billCode);
		wmsMidItem.setItemQty(new BigDecimal(itemQty));
		wmsMidItem.setItemSeq(new BigDecimal(itemSeq));
		wmsMidItem.setItemLot((String) itemLot);
		wmsMidItem.setItemType("1");
//		wmsMidItem.setItemCode(itemCode);
//		wmsMidItem.setSupplierCode(supplierCode);
		wmsMidItem.setProduceDate(proDuceDateNow);
		//wmsMidItem.setProduceDate(StrKit.isNotBlank(proDuceDate) ? new Date(proDuceDate) : null);
		wmsMidItem.setPackFirst(packFirst);
		wmsMidItem.setPackSecond(packSecond);
		wmsMidItem.setPackThird(packThird);
//		wmsMidItem.setCustCode(custCode);
		wmsMidItem.setDataAuth(dataAuth);
		wmsMidItem.setUnit(unit);
		wmsMidItem.setStatus("0");
		wmsMidItem.setCreateTime(new Date());
		wmsMidItem.setCreateUser(userId);
		wmsMidItem.setCreateDate(createDateNow);
		//wmsMidItem.setCreateDate(StrKit.isNotBlank(createDate) ? new Date(createDate) : null);
		wmsMidItem.setReceiveDoc(receiveDoc);
		return wmsMidItem;
	}

}
