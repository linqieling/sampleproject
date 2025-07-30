package moredev.productionctrl.packagemanage.service;

import com.more.fw.api.result.Response;
import com.more.fw.sdk.mvc.service.BaseService;

import java.util.Map;


public interface TechItemRuleService extends BaseService<Object> {
//public interface TechItemRuleService  {

	int getExistByItemCodeIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth,String id);

	/**@Description:关键物料管控复制功能
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月16日 
	 */
	Response duplicateCotecItem(Map<String, Object> map);

	/**@Description: 关联
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月24日 
	 */
	Response materialAssociation(Map<String, Object> map);

	
	/**@Description:解绑
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月24日 
	 */
	Response unbindingSn(Map<String, Object> map);

	Response deleteDescription(Map<String, Object> map);

	/**@Description: 判断关键物料管控中产品ID和工序ID是否唯一
	 * @param modelCodeId
	 * @param groupId
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月12日 
	 */
	int isExistCoTechItemByModelCodeIdAndGroupById(String modelCodeId, String groupId, String dataAuth,String productSide); 

	int getExistByRuleIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id);
	
	/**@Description: 关闭已存在开启的关键物料个体规则
	 * @param 
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author yjh
	 * @date 2023年11月1日 
	 */
	Response closeExistByRuleIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id);
}
