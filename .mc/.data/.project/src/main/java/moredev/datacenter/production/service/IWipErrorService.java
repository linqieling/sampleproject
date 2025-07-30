package moredev.datacenter.production.service;

import java.util.List;
import java.util.Map;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;

public interface IWipErrorService {


	List<Map<String, Object>> getWipErrorBySome(String sId, String sCode, String sMoNumber, String dataAuth);

}
