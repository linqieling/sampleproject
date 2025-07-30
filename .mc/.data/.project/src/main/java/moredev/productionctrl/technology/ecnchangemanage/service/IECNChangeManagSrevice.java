package moredev.productionctrl.technology.ecnchangemanage.service;

import org.json.JSONObject;

import com.more.fw.sdk.mvc.service.BaseService;

import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnInfo;

public interface IECNChangeManagSrevice extends BaseService<CoEcnInfo>{
	
	Object getProjectDetails(JSONObject data);
	
	Object saveEcnInfo(JSONObject data);
	
	Object getECNItem(JSONObject data);
	
	Object editECNInfo(JSONObject data);
	
	Object deleteECNInfo(JSONObject data);
	
	Object submitExamine(JSONObject data);
	
	Object examine(JSONObject data);

	Object getStockInfo(String modelCode, String dataAuth);

	Object getProQty(String modelCode, String dataAuth);

	Object getOutInfo(String modelCode, String dataAuth);
}
