package moredev.productionctrl.packmanage.productweight.service;

import org.json.JSONObject;

import com.more.fw.sdk.mvc.service.BaseService;

public interface IProductWeightService extends BaseService{
	
	Object productWeightCheck(JSONObject data);
	
	Object productWeightSave(JSONObject data);
	
	Object productWeightPrint(JSONObject data);
}
