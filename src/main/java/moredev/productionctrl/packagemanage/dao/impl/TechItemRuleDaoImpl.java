package moredev.productionctrl.packagemanage.dao.impl;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.datacenter.production.model.entity.MidSpotItemInfo;
import moredev.datacenter.warehousedata.model.entity.CoItemSnLog;
import moredev.mesinfo.productionctrl.productioncontrol.plink.model.entity.WipSnRelation;
import moredev.productionctrl.packagemanage.dao.TechItemRuleDao;
import moredev.productionctrl.packagemanage.model.entity.CoTechItemRule;
import moredev.productionctrl.productioncontrol.plink.model.entity.WipSnRelationSub;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TechItemRuleDaoImpl extends BaseDaoImpl<Object> implements TechItemRuleDao {
    //public class TechItemRuleDaoImpl  implements TechItemRuleDao {
    DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    @Override
    public int getExistByItemCodeIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id) {
        // TODO Auto-generated method stub
        IWrapper<CoTechItemRule> iWrapper = WrapperBuilder.create(CoTechItemRule.class);
        iWrapper.eq(CoTechItemRule::getItemCodeId, itemCodeId)
                .eq(CoTechItemRule::getDataAuth, dataAuth)
                .eq(CoTechItemRule::getIsEnabled, "Y")
                .neq(StrKit.isNotBlank(id), CoTechItemRule::getId, id);
        int count = (int) daoSupport.count(iWrapper);
        return count;
    }

    @Override
    public List<CoTechItem> getModelCodeIdGroupId(String modelCodeIdTarget, String dataAuth) {
        // TODO Auto-generated method stub
        IWrapper<CoTechItem> iWrapper = WrapperBuilder.create(CoTechItem.class);
        iWrapper.eq(CoTechItem::getModelCodeId, modelCodeIdTarget)
                .eq(CoTechItem::getDataAuth, dataAuth);
        List<CoTechItem> queryForBeanList = daoSupport.queryForBeanList(iWrapper);
        return queryForBeanList;
    }

    @Override
    public CoGroup getCoGroupById(String ruleId) {
        // TODO Auto-generated method stub
        IWrapper<CoGroup> iWrapper = WrapperBuilder.create(CoGroup.class);
        iWrapper.eq(CoGroup::getId, ruleId);
        CoGroup queryForBean = daoSupport.queryForBean(iWrapper);
        return queryForBean;
    }

    @Override
    public CoTechItem getCoTechItemById(String id) {
        // TODO Auto-generated method stub
        IWrapper<CoTechItem> iWrapper = WrapperBuilder.create(CoTechItem.class);
        iWrapper.eq(CoTechItem::getId, id);
        CoTechItem queryForBeanList = daoSupport.queryForBean(iWrapper);
        return queryForBeanList;
    }

    @Override
    public List<CoTechItemSub> getCoTechItemSubList(String id) {
        // TODO Auto-generated method stub
        IWrapper<CoTechItemSub> iWrapper = WrapperBuilder.create(CoTechItemSub.class);
        iWrapper.eq(CoTechItemSub::getTiId, id);
        List<CoTechItemSub> queryForBeanList = daoSupport.queryForBeanList(iWrapper);
        return queryForBeanList;
    }

    @Override
    public void addCoTechItemSubList(CoTechItemSub coTechItemSub) {
        // TODO Auto-generated method stub
        daoSupport.insert(coTechItemSub);
    }

    @Override
    public void addCoTechItem(CoTechItem coTechItem) {
        // TODO Auto-generated method stub
        daoSupport.insert(coTechItem);
    }

    @Override
    public List<MidSpotItemInfo> getMidSpotItemInfoByItemSn(String itemSnScan, String dataAuth) {
        // TODO Auto-generated method stub
        IWrapper<MidSpotItemInfo> iWrapper = WrapperBuilder.create(MidSpotItemInfo.class);
        iWrapper.eq(MidSpotItemInfo::getItemSn, itemSnScan)
                .eq(MidSpotItemInfo::getDataAuth, dataAuth);
        List<MidSpotItemInfo> queryForBeanList = daoSupport.queryForBeanList(iWrapper);
        return queryForBeanList;
    }

    @Override
    public int getIsExistByItemSn(String itemSnScan, String dataAuth) {
        // TODO Auto-generated method stub
        IWrapper<WipSnRelation> iWrapper = WrapperBuilder.create(WipSnRelation.class);
        iWrapper.eq(WipSnRelation::getItemSn, itemSnScan)
                .eq(WipSnRelation::getDataAuth, dataAuth);
        int count = (int) daoSupport.count(iWrapper);
        return count;
    }

    @Override
    public void addWipSnRelation(WipSnRelation wipSnRelation) {
        // TODO Auto-generated method stub
        daoSupport.insert(wipSnRelation);
    }

    @Override
    public void addCoItemSnLog(CoItemSnLog coItemSnLog) {
        // TODO Auto-generated method stub
        daoSupport.insert(coItemSnLog);
    }

    @Override
    public List<WipSnRelationSub> getWipSnRelationSubList(String wipSnRelationId) {
        // TODO Auto-generated method stub
        IWrapper<WipSnRelationSub> iWrapper = WrapperBuilder.create(WipSnRelationSub.class);
        iWrapper.eq(WipSnRelationSub::getSnRelid, wipSnRelationId);
        List<WipSnRelationSub> queryForBeanList = daoSupport.queryForBeanList(iWrapper);
        return queryForBeanList;
    }

    @Override
    public void addWipSnRelationSub(WipSnRelationSub wipSnRelationSub) {
        // TODO Auto-generated method stub
        daoSupport.insert(wipSnRelationSub);
    }

    @Override
    public List<WipSnRelation> getWipSnRelationList(String itemSnScan, String dataAuth) {
        // TODO Auto-generated method stub
        IWrapper<WipSnRelation> iWrapper = WrapperBuilder.create(WipSnRelation.class);
        iWrapper.eq(WipSnRelation::getItemSn, itemSnScan)
                .eq(WipSnRelation::getDataAuth, dataAuth);
        List<WipSnRelation> queryForBeanList = daoSupport.queryForBeanList(iWrapper);
        return queryForBeanList;
    }

    @Override
    public int getExistWipSnRelationSubBySn(String itemSnScan, String dataAuth, String id) {
        // TODO Auto-generated method stub
        IWrapper<WipSnRelationSub> iWrapper = WrapperBuilder.create(WipSnRelationSub.class);
        iWrapper.eq(WipSnRelationSub::getProSn, itemSnScan)
                .eq(WipSnRelationSub::getDataAuth, dataAuth)
                .neq(StrKit.isNotBlank(id), WipSnRelationSub::getSnRelid, id);
        int count = (int) daoSupport.count(iWrapper);
        return count;
    }


    @Override
    public void deleteWipSnRelationSubBySn(String itemSnScan, String dataAuth, String id) {
        // TODO Auto-generated method stub
        String sql = "DELETE FROM T_WIP_SN_RELATION_SUB T WHERE T.PRO_SN=? AND T.DATA_AUTH=? AND T.SN_RELID=?";
        daoSupport.executeSQL(sql, itemSnScan, dataAuth, id);
    }

    @Override
    public void deleteWipSnRelationSubById(WipSnRelationSub wipSnRelationSub) {
        // TODO Auto-generated method stub
        daoSupport.delete(wipSnRelationSub);
    }

    @Override
    public void editWipSnRelation(WipSnRelation wipSnRelation) {
        // TODO Auto-generated method stub
        daoSupport.update(wipSnRelation);
    }

    @Override
    public int isExistCoTechItemByModelCodeIdAndGroupById(String modelCodeId, String groupId, String dataAuth, String productSide) {
        // TODO Auto-generated method stub
        IWrapper<CoTechItem> cIWrapper = WrapperBuilder.create(CoTechItem.class);
        cIWrapper.eq(CoTechItem::getModelCodeId, modelCodeId)
                .eq(CoTechItem::getGroupId, groupId)
                .eq(CoTechItem::getDataAuth, dataAuth);
        if(StrKit.isNotBlank(productSide)){
            cIWrapper.eq(CoTechItem::getProductSide, productSide);
        } 
        int count = (int) daoSupport.count(cIWrapper);
        return count;
    }

    @Override
    public CoTechItemRule getCoTechItemRuleByItemCodeIdAndEnabled(String itemCodeId, String string,
                                                                  String dataAuth, Object object) {
        IWrapper<CoTechItemRule> iWrapper = WrapperBuilder.create(CoTechItemRule.class);
        iWrapper.eq(CoTechItemRule::getItemCodeId, itemCodeId)
                .eq(CoTechItemRule::getDataAuth, dataAuth)
                .eq(CoTechItemRule::getIsEnabled, "Y");
        CoTechItemRule queryForBean = daoSupport.queryForBean(iWrapper);
        return queryForBean;
    }

    @Override
    public int getExistByRuleIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id) {
        IWrapper<CoTechItemRule> iWrapper = WrapperBuilder.create(CoTechItemRule.class);
        iWrapper.eq(CoTechItemRule::getItemCodeId, itemCodeId)
                .eq(CoTechItemRule::getDataAuth, dataAuth)
                .eq(CoTechItemRule::getIsEnabled, "Y")
                .neq(StrKit.isNotBlank(id), CoTechItemRule::getId, id);
        int count = (int) daoSupport.count(iWrapper);
        return count;
    }

    @Override
    public int closeExistByRuleIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id) {
        IWrapper<CoTechItemRule> iWrapper = WrapperBuilder.create(CoTechItemRule.class);
        iWrapper.eq(CoTechItemRule::getItemCodeId, itemCodeId)
                .eq(CoTechItemRule::getDataAuth, dataAuth)
                .eq(CoTechItemRule::getIsEnabled, "Y")
                .neq(StrKit.isNotBlank(id), CoTechItemRule::getId, id);
        CoTechItemRule queryForBean = null;
        queryForBean = daoSupport.queryForBean(iWrapper);//获取带该对象
        int flag = 0;
        if (queryForBean != null) {//不为空则进行修改
            queryForBean.setIsEnabled("N");//关闭规则
            flag = daoSupport.update(queryForBean);//更新
        }
        return flag;
    }


}
