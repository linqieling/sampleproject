package moredev.productionctrl.packmanage.productweight.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.dao.BaseDao;

public interface IProductWeightDao extends BaseDao {
	
	Object[] checkSnAct(UserPrincipal userPrincipal, String proSn, String workStationId, String workStationSn);
	
	Map<String,Object> getMoNumByProductSn(UserPrincipal userPrincipal,String moNumber);
	
	Map<String,Object> saveSnAct(UserPrincipal userPrincipal, String proSn, String workStationId, 
			String workStationSn,String moNumber,String isInout,String nextGroupId);
	
	List<Map<String, Object>> getPrintLable(String templateId);	
}
