package moredev.productionctrl.packagemanage.dataacqusitionproject.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.productionctrl.packagemanage.dataacqusitionproject.dao.CoTechDcItemDao;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItem;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItemSub;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;

@Repository
public class CoTechDcItemDaoImpl  implements CoTechDcItemDao{
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@Override
	public int getExistCoTechDcItemByModelCodeIdAndGroupId(String modelCodeId, String groupId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<CoTechDcItem> cIWrapper=WrapperBuilder.create(CoTechDcItem.class);
		cIWrapper.eq(CoTechDcItem::getModelCodeId, modelCodeId)
		.eq(CoTechDcItem::getGroupId, groupId)
		.eq(CoTechDcItem::getDataAuth, dataAuth);
		int count = (int)daoSupport.count(cIWrapper);
		return count;
	}

	@Override
	public List<CoTechDcItem> getModelCodeIdGroupId(String modelCodeIdTarget, String dataAuth) {
		IWrapper<CoTechDcItem> iWrapper=WrapperBuilder.create(CoTechDcItem.class);
		iWrapper.eq(CoTechDcItem::getModelCodeId, modelCodeIdTarget)
		.eq(CoTechDcItem::getDataAuth,dataAuth);
		List<CoTechDcItem> queryForBeanList = daoSupport.queryForBeanList(iWrapper);
		return queryForBeanList;
	}

	@Override
	public CoTechDcItem getCoTechItemById(String id) {
		IWrapper<CoTechDcItem> iWrapper=WrapperBuilder.create(CoTechDcItem.class);
		iWrapper.eq(CoTechDcItem::getId,id);
		CoTechDcItem queryForBeanList = daoSupport.queryForBean(iWrapper);
		return queryForBeanList;
	}
	@Override
	public List<CoTechDcItemSub> getCoTechDcItemSubList(String tiId) {
		// TODO Auto-generated method stub
		IWrapper<CoTechDcItemSub> iWrapper=WrapperBuilder.create(CoTechDcItemSub.class);
		iWrapper.eq(CoTechDcItemSub::getTiId,tiId);
		List<CoTechDcItemSub> queryForBeanList = daoSupport.queryForBeanList(iWrapper);
		return queryForBeanList;
	}

	@Override
	public void addCoTechDcItem(CoTechDcItem coTechDcItem) {
		// TODO Auto-generated method stub
		daoSupport.insert(coTechDcItem);
	}

	@Override
	public void addCoTechItemSubList(CoTechDcItemSub coTechDcItemSub) {
		// TODO Auto-generated method stub
		daoSupport.insert(coTechDcItemSub);
	}

	@Override
	public CoGroup getCoGroupById(String groupId) {
		// TODO Auto-generated method stub\
		IWrapper<CoGroup> iWrapper=WrapperBuilder.create(CoGroup.class);
		iWrapper.eq(CoGroup::getId,groupId);
		CoGroup coGroup  = daoSupport.queryForBean(iWrapper);
		return coGroup;
	}

}
