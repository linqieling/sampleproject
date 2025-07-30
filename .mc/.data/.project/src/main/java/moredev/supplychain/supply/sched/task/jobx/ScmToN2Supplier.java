package moredev.supplychain.supply.sched.task.jobx;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.google.common.base.Supplier;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.buss.db.supcusinfo.CoSupplier;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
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
import springfox.documentation.spring.web.json.Json;

public class ScmToN2Supplier  implements Job{

	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		// TODO Auto-generated method stub
		try {
		} catch (Exception e) {
			return;
		}
	}
	public String supplierPrintRecord(String dataAuth,String supplierCode) {
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			List<SysParameterIni> parameterList = DBUtil.getParameterList("G011", null, "1");
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			if (parameterList == null || parameterList.isEmpty()) {
				return null;
			}
			String invitationStatus = "";

			JSONObject paramJo = new JSONObject();
			// scm提供摩尔号
			paramJo.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(dataAuth));
			// 供应商编码
			paramJo.put("supplierCode", supplierCode);
			String sql = "Select SUPPLIER_NAME FROM T_CO_SUPPLIER WHERE SUPPLIER_CODE =? AND DATA_AUTH = ?";
			String supplierName = ServiceFacade.getDaoSupport().queryForObject(sql, new Object[] {supplierCode,dataAuth},String.class);
			// 供应商名称
			paramJo.put("supplierName", supplierName);
			SyncReceiveDocUtil syncReceiveDocUtil = new SyncReceiveDocUtil();
			String modelName = "supplierSync";
			String methodName = "supplierSync";
			JSONObject result = syncReceiveDocUtil.getHttpResponse(paramJo, modelName, methodName, dataAuth);
			if(result != null && supplierCode != null) {
				JSONObject res1 = result.getJSONObject("res");
				JSONArray res2 =   (JSONArray) res1.get("msg");
				//判断供应商是否已经加入
			    for(int  i = 0 ; i < res2.length(); i ++) {
			    	 JSONObject jsonObject = res2.getJSONObject(i);
			    	 if(supplierCode.equals(jsonObject.getString("SUPPLIER_CODE"))) {
			    		 invitationStatus=jsonObject.getString("INVITATION_STATUS"); 
			    		 break;
			    	 }
			    }
			}
			return invitationStatus;
		} catch (Exception e) {
//			BussLogger.productError(this.getClass(), "同步送货单SN发生错误：" + e.getMessage());
			return null;
		}
	}
}
