package moredev.productionctrl.packagemanage.dataacqusitionproject.service;

import java.util.Map;

import com.more.fw.api.result.Response;

public interface CoTechDcItemService {

	/**@Description: 通过 产品ID和工序id 是否是唯一的
	 * @param modelCodeId
	 * @param groupId
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月4日 
	 */
	int getExistCoTechDcItemByModelCodeIdAndGroupId(String modelCodeId, String groupId, String dataAuth);

	/**@Description: 复制功能
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月4日 
	 */
	Response duplicateCoTechDcItem(Map<String, Object> map);

}
