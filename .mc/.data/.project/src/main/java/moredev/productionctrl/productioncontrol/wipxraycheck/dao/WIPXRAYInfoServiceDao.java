package moredev.productionctrl.productioncontrol.wipxraycheck.dao;

import java.util.List;
import java.util.Map;

public interface WIPXRAYInfoServiceDao {

	/**  
	* @Description: 获取产品sn同组别产品sn
	* @param @param proSn
	* @param @param dataAuth
	* @param @return    参数  
	* @return List<Map<String,Object>>    返回类型  
	* @author chs
	* @date 2023年5月16日 
	*/  
	List<Map<String, Object>> getMoAnadProject(String proSn, String dataAuth);

	/**  
	* @Description: getMoAreaSn(String moNumber, String dataAuth)
	* @param @param moNumber
	* @param @param dataAuth
	* @param @return    参数  
	* @return Map<String,Object>    返回类型  
	* @author chs
	* @date 2023年5月16日 
	*/  
	Map<String, Object> getMoAreaSn(String moNumber, String dataAuth);

	/**  
	* @Description: 获取工作中心线体
	* @param @param areaSn
	* @param @param dataAuth
	* @param @return    参数  
	* @return String    返回类型  
	* @author chs
	* @date 2023年5月16日 
	*/  
	String getWorkstationParentSn(String areaSn, String dataAuth);
	

}
