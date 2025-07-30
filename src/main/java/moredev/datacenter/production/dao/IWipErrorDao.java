package moredev.datacenter.production.dao;

import java.util.List;
import java.util.Map;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;

public interface IWipErrorDao {


	List<Map<String, Object>> getWipErrorBySome(String sId, String sCode, String sMoNumber, String dataAuth);

}
