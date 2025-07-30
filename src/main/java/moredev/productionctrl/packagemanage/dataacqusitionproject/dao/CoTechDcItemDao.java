package moredev.productionctrl.packagemanage.dataacqusitionproject.dao;

import java.util.List;

import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItem;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItemSub;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;

public interface CoTechDcItemDao {

	int getExistCoTechDcItemByModelCodeIdAndGroupId(String modelCodeId, String groupId, String dataAuth);

	List<CoTechDcItem> getModelCodeIdGroupId(String modelCodeIdTarget, String dataAuth);

	CoTechDcItem getCoTechItemById(String string);

	List<CoTechDcItemSub> getCoTechDcItemSubList(String id);

	void addCoTechDcItem(CoTechDcItem coTechDcItem);

	void addCoTechItemSubList(CoTechDcItemSub coTechDcItemSub2);

	CoGroup getCoGroupById(String groupId);

}
