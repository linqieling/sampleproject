package moredev.productionctrl.packagemanage.productworkreport.service;

import org.json.JSONObject;

import com.more.fw.sdk.mvc.service.BaseService;

public interface IProductWorkReportService  extends BaseService{
	
	Object getGroupInfo(JSONObject data);
	
	Object getUserWork(JSONObject data);
	
}
