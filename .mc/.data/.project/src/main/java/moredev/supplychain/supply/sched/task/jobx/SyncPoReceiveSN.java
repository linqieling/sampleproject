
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
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.log.BussLogger;

import moredev.common.cls.scm.ScmSyncUtil;
import moredev.supplychain.supply.sched.task.jobx.util.SyncReceiveDocUtil;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * 
 * @Description:MES调用SCM接口同步送货单打印的SN
 * @author hqj
 * @date 2022年11月16日 上午11:08:20
 */
public class SyncPoReceiveSN implements Job {

	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			List<SysParameterIni> parameterList = DBUtil.getParameterList("G011", null, "1");
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			if (parameterList == null || parameterList.isEmpty()) {
				return;
			}
			String endTime = sdf.format(new Date());
			Calendar calendar = DateKit.calendar();
			calendar.add(Calendar.DATE, -1);
			String beginTime = sdf.format(calendar.getTime());
			for (int i = 0; i < parameterList.size(); i++) {
				String dataAuth = parameterList.get(i).getDataAuth();
				String sqlGetReceiveItem = "SELECT A.ID,B.DOC_NO,T.ITEM_CODE,A.CREATE_USER,D.NAME AS USER_NAME,A.PLAN_QTY,B.ID AS MAIN_ID,B.SUPPLIER_ID \r\n"
						+
						"FROM T_WMS_RECEIVE_ITEM A \r\n" + 
						"LEFT JOIN T_WMS_RECEIVE_DOC B \r\n" +
						"ON A.DATA_AUTH = B.DATA_AUTH  AND A.RECEIVE_DOC_ID = B.ID\r\n" +
						"LEFT JOIN T_WMS_PO_INFO R \r\n" + 
						"ON A.DATA_AUTH = R.DATA_AUTH  AND R.PO_DOC = A.CONNECT_DOC\r\n" + 
						"LEFT JOIN SY_USER D ON A.DATA_AUTH = D.DATA_AUTH \r\n" + 
						"AND A.CREATE_USER = D.ID  \r\n" + 
						"LEFT JOIN T_CO_ITEM T ON A.ITEM_CODE_ID = T.ID\r\n" + 
						"WHERE A.DATA_AUTH = ?\r\n" + 
						"AND B.DOC_TYPE = 'DJ02' \r\n" + 
						"AND B.DOC_STATUS <> '3' ";
				List<Map<String, Object>> lsReceiveItem = daoSupport.queryForMapList(sqlGetReceiveItem,
						new Object[] { dataAuth });
				if (lsReceiveItem == null || lsReceiveItem.isEmpty()) {
					continue;
				}
				for (int j = 0; j < lsReceiveItem.size(); j++) {
					String billCode = (String) lsReceiveItem.get(j).get("DOC_NO");
					String itemCode = (String) lsReceiveItem.get(j).get("ITEM_CODE");
					String userId = (String) lsReceiveItem.get(j).get("CREATE_USER");
					String userName = (String) lsReceiveItem.get(j).get("USER_NAME");
					String supplierId = (String) lsReceiveItem.get(j).get("SUPPLIER_ID");
					String billId = (String) lsReceiveItem.get(j).get("MAIN_ID");
					//循环
//					if (lsReceiveErp == null || lsReceiveErp.isEmpty()) {
//						continue;
//					}
					JSONObject paramJo = new JSONObject();
					// scm提供摩尔号
					paramJo.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
					//默认同步一天内打印的sn，超过的时间的sn将同步失败！！每个打印的sn都有自己的独立的开始时间，同一个单据里的sn开始时间可能不同！！
					// 开始时间
					paramJo.put("beginTime", beginTime);
					// 结束时间s
					paramJo.put("endTime", endTime);
					// 送货单号
					paramJo.put("billCode", billCode);
					// 入库单Id
					paramJo.put("billId", billId);
					//审核完成才进行同步
					paramJo.put("salesStatus", "4");
					outSalesPrintRecord(paramJo, dataAuth, userId, userName, supplierId);

				}
			}
		} catch (Exception e) {
			BussLogger.productError(this.getClass(), "同步送货单发生错误：" + e.getMessage());
			return;
		}
	}

	public String outSalesPrintRecord(JSONObject paramJo, String dataAuth, String userId, String userName,
			String supplierId) {
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			String receiveDoc = (String) paramJo.get("billCode");
			String billId = paramJo.optString("billId");
			paramJo.remove("billId");
			String modelName = "OutSalesPrintRecord";
			String methodName = "OutSalesPrintRecord";
			JSONObject result = syncReceiveDocUtil.getHttpResponse(paramJo, modelName, methodName, dataAuth);
			if(result != null) {
	 			JSONObject res1 = result.getJSONObject("res");
				String respCode = res1.optString("code");
				if (!ResponseCode.SUCCESS.getCode().equals(respCode)) {
					return "NG:" + String.valueOf(res1.get("msg"));
				}
				JSONArray res = res1.getJSONArray("data");
				
				// 物料是否存在
				HashSet<String> itemExists = new HashSet<String>();
				JSONArray detailListArray = new JSONArray();
				for (Object object : res) {
					JSONObject tempJo = (JSONObject) object;
					syncReceiveDocUtil.getDetailListArray(tempJo, detailListArray);
				}
				JSONObject jo = detailListArray.getJSONObject(detailListArray.length()-1);
				String connectDoc = (String) jo.get("bill_code");
				for (int i = 0; i < detailListArray.length(); i++) {
					try {
						JSONObject tempJo = detailListArray.getJSONObject(i);
						String tempSn = (String) tempJo.get("item_sn");
						int tempItemSeq =  (int) tempJo.get("item_number");
						String itemSeq = String.valueOf(tempItemSeq);
						//采购单号
						String docNo = (String) tempJo.optString("bill_code");
						String itemCode = (String) tempJo.get("material_code");
						List<Map<String, Object>> itemInfo = BussReceive.isMidItemExists(tempSn, dataAuth);
//						Object billCode = tempJo.get("bill_code");
						if (itemInfo != null && !itemInfo.isEmpty()) {
							itemExists.add(tempSn);
							BussLogger.productError(this.getClass(), "同步送货单SN插入：" + tempSn + " T_WMS_MID_ITEM 存在");
							continue;
						}
						String sqlGetItemSnInfo = "SELECT *  FROM T_CO_ITEM_SN_INFO A WHERE A.DATA_AUTH = ? AND  A.ITEM_SN = ?";
						List<Map<String, Object>> lsItemSnInfo = daoSupport.queryForMapList(sqlGetItemSnInfo,new Object[] {dataAuth,tempSn});
						if (lsItemSnInfo != null && !lsItemSnInfo.isEmpty()) {
							BussLogger.productError(this.getClass(), "同步送货单SN插入：" + tempSn + " T_CO_ITEM_SN_INFO 存在");
							continue;
						}
						String sqlReceiveItemInfo = "SELECT create_user,id,item_code_id from T_WMS_RECEIVE_ITEM where RECEIVE_DOC_ID = ? and data_auth = ? and ITEM_SEQ = ? ";
						WmsReceiveItem item = ServiceFacade.getDaoSupport().queryForBean(sqlReceiveItemInfo,
								new Object[] { billId, dataAuth, itemSeq }, WmsReceiveItem.class);
						if (item == null) {
							BussLogger.productError(this.getClass(), "采购入库单:" + docNo + "为空");
							continue;
						}
						WmsMidItem wmsMidItem = getWmsMidItem(dataAuth, item.getCreateUser(), receiveDoc, tempSn, tempJo);
						wmsMidItem.setItemCodeId(item.getId());
//						wmsMidItem.setSupplierCode(supplierCode);
//						String supplierSql = "select id from T_CO_SUPPLIER where supplier_code = ? and data_auth = ?";
//						String supplierId = ServiceFacade.getDaoSupport().queryForObject(supplierSql, new Object[] {supplierCode,dataAuth},String.class);
						wmsMidItem.setSupplierId(supplierId);
						wmsMidItem.setItemCodeId(item.getItemCodeId());
						daoSupport.insert(wmsMidItem);
						BussLogger.productInfo(this.getClass(), "同步送货单SN插入：" + tempSn);
					}catch (Exception e) {
						BussLogger.productError(this.getClass(), "同步送货单SN发生错误：" + e.getMessage());
						continue;
					}

				}
			}
		} catch (Exception e) {
			BussLogger.productError(this.getClass(), "同步送货单SN发生错误：" + e.getMessage());
			return "NG:" + e.getMessage();
		}
		return "OK";
	}



	private WmsMidItem getWmsMidItem(String dataAuth, String userId, String receiveDoc, String tempSn,
			 JSONObject jo) throws ParseException {
		String docNo = jo.optString("采购入库");
		BigDecimal itemQty = jo.optBigDecimal("num", BigDecimal.ZERO);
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
		wmsMidItem.setDocNo(docNo);
		wmsMidItem.setItemQty(itemQty);
		wmsMidItem.setItemSeq(new BigDecimal(itemSeq));
		wmsMidItem.setItemLot((String) itemLot);
		wmsMidItem.setItemType("1");
//		wmsMidItem.setItemCode(itemCode);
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
