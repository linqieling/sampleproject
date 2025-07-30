package moredev.productionctrl.packagemanage.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.datacenter.production.model.entity.MidSpotItemInfo;
import moredev.datacenter.warehousedata.model.entity.CoItemSnLog;
import moredev.mesinfo.productionctrl.productioncontrol.plink.model.entity.WipSnRelation;
import moredev.productionctrl.packagemanage.model.entity.CoTechItemRule;
import moredev.productionctrl.productioncontrol.plink.model.entity.WipSnRelationSub;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;

import java.util.List;

public interface TechItemRuleDao extends BaseDao<Object>{
//public interface TechItemRuleDao{

	/**@Description: 查找同一个物料下是否存在 开启的规则
	 * @param itemCodeId
	 * @param isEnabled
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月14日 
	 */
	int getExistByItemCodeIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth,String id);

	/**@Description: 查找产品id配置多少工序
	 * @param modelCodeIdTarget
	 * @param dataAuth
	 * @return
	 * @return List<CoTechItemRule>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月16日 
	 */
	List<CoTechItem> getModelCodeIdGroupId(String modelCodeIdTarget, String dataAuth);

	/**@Description: 获取工序信息
	 * @param ruleId
	 * @return
	 * @return CoGroup
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月16日 
	 */
	CoGroup getCoGroupById(String ruleId);

	CoTechItem getCoTechItemById(String ids);

	List<CoTechItemSub> getCoTechItemSubList(String id);

	void addCoTechItemSubList(CoTechItemSub coTechItemSub);

	void addCoTechItem(CoTechItem coTechItem);

	/**@Description: 查找生产物料中间表数据
	 * @param itemSnScan
	 * @param dataAuth
	 * @return
	 * @return List<MidSpotItemInfo>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月22日 
	 */
	List<MidSpotItemInfo> getMidSpotItemInfoByItemSn(String itemSnScan, String dataAuth);

	/**@Description: TODO methods
	 * @param itemSnScan
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月22日 
	 */
	int getIsExistByItemSn(String itemSnScan, String dataAuth);

	void addWipSnRelation(WipSnRelation wipSnRelation);

	void addCoItemSnLog(CoItemSnLog coItemSnLog);
	
	List<WipSnRelation> getWipSnRelationList(String itemSnScan, String dataAuth);
	/**@Description: 通过主表查询明细表数据
	 * @param wipSnRelationId 主表id
	 * @return
	 * @return List<WipSnRelationSub>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月23日 
	 */
	List<WipSnRelationSub> getWipSnRelationSubList(String wipSnRelationId);

	void addWipSnRelationSub(WipSnRelationSub wipSnRelationSub);

	
	/**@Description: 判断是否存在相同的个体sn
	 * @param itemSnScan
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @param id 
	 * @date 2023年3月24日 
	 */
	int getExistWipSnRelationSubBySn(String itemSnScan, String dataAuth, String id);

	/**@Description: 删除个体sn
	 * @param itemSnScan
	 * @param dataAuth
	 * @param id
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月24日 
	 */
	void deleteWipSnRelationSubBySn(String itemSnScan, String dataAuth, String id);

	/**@Description: 通过ID删除
	 * @param wipSnRelationSub
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月24日 
	 */
	void deleteWipSnRelationSubById(WipSnRelationSub wipSnRelationSub);

	/**@Description: 修改产品组别关联表
	 * @param wipSnRelation
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月11日 
	 */
	void editWipSnRelation(WipSnRelation wipSnRelation);

	int isExistCoTechItemByModelCodeIdAndGroupById(String modelCodeId, String groupId, String dataAuth,String productSide); 

	/**@Description: 查询关键物料信息
	 * @param itemCodeId
	 * @param string
	 * @param dataAuth
	 * @param object
	 * @return
	 * @return List<CoTechItemRule>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年4月25日 
	 */
	CoTechItemRule getCoTechItemRuleByItemCodeIdAndEnabled(String itemCodeId, String string, String dataAuth,
			Object object);

	int getExistByRuleIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id);
	
	
	/**@Description: 关闭已存在开启的关键物料个体规则
	 * @param itemCodeId
	 * @param isEnabled
	 * @param dataAuth
	 * @param id
	 * @return
	 * @return int
	 * @version v1.0
	 * @author yjh
	 * @date 2023年11月1日 
	 */
	int closeExistByRuleIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id);

}
