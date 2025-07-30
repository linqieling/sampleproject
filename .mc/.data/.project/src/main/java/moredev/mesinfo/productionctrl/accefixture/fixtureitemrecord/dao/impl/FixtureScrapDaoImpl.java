package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.impl;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.FixtureScrapDao;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureScrapLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureItemService;

@Repository
public class FixtureScrapDaoImpl extends BaseDaoImpl<FixtureSnLog> implements FixtureScrapDao{

	@Override
	public void save(FixtureSnLog entity) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void update(FixtureSnLog entity) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public int update(FixtureSnLog entity, IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void update(FixtureSnLog entity, boolean ignoreNull) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public int update(FixtureSnLog entity, boolean ignoreNull, IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateIncludeFields(FixtureSnLog entity, String[] includeFields, boolean ignoreNull,
			IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateExcludeFields(FixtureSnLog entity, String[] excludeFields, boolean ignoreNull,
			IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void insertOrUpdate(FixtureSnLog entity) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void insertOrUpdate(FixtureSnLog entity, IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void insertOrUpdate(FixtureSnLog entity, boolean ignoreNullWhenUpdate) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void insertOrUpdate(FixtureSnLog entity, boolean ignoreNullWhenUpdate, IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void delete(FixtureSnLog entity) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void delete(Serializable pk) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void delete(Serializable... pkArray) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void delete(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public FixtureSnLog find(Serializable pk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public FixtureSnLog find(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public FixtureSnLog find(Serializable pk, String... excludeFields) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public FixtureSnLog find(IWrapper<FixtureSnLog> wrapper, String... excludeFields) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<FixtureSnLog> findAll() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<FixtureSnLog> findAll(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<FixtureSnLog> findAll(String... excludeFields) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<FixtureSnLog> findAll(IWrapper<FixtureSnLog> wrapper, String... excludeFields) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public long count() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public long count(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public boolean exist(Serializable pk) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean exist(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public FixtureSnLog queryForBean(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<FixtureSnLog> queryForBeanList(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public PagingResult<FixtureSnLog> pageForBeanList(Pager pager, IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Set<FixtureSnLog> queryForBeanSet(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Map<String, Object> queryForMap(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Map<String, Object>> queryForMapList(IWrapper<FixtureSnLog> wrapper) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Date getDbDate() {
		// TODO Auto-generated method stub
		return null;
	}
	
	
	
	
	@Override
    public Object scrapQuery(HttpServletRequest request, Map<String, Object> map) {
    	//结果集
    	Map<String,String> resultMap = new HashMap<String, String>();
    	
    	UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
    	//String dataAuth = "福建摩尔软件有限公司";
    	String item_SN = (String) map.get("AddScrapVal");
    	
    	IWrapper<FixtureStockInfo> queryWrapper = WrapperBuilder.create(FixtureStockInfo.class);
    	queryWrapper = queryWrapper.eq(FixtureStockInfo::getItemSn, item_SN);
    	queryWrapper = queryWrapper.eq(FixtureStockInfo::getDataAuth, dataAuth);
    	FixtureStockInfo fixtureStockInfo = ServiceFacade.getDaoSupport().queryForBean(queryWrapper);
    	
    	String item_code_id = fixtureStockInfo.getItemCodeId();
    	IWrapper<FixtureItem> queryWrapper2 = WrapperBuilder.create(FixtureItem.class);
        queryWrapper2 = queryWrapper2.eq(FixtureItem::getItemCodeId,item_code_id);
        FixtureItem fixtureItem = ServiceFacade.getDaoSupport().queryForBean(queryWrapper2);
        
        
        String  itemCodeId2 = fixtureItem.getItemCodeId();
        IWrapper<CoItem> queryWrapper3 = WrapperBuilder.create(CoItem.class);
        queryWrapper3 = queryWrapper3.eq(CoItem::getId,itemCodeId2);
        CoItem coItem = ServiceFacade.getDaoSupport().queryForBean(queryWrapper3);
        
        resultMap.put("itemType", fixtureItem.getItemType());
        resultMap.put("itemCode", coItem.getItemCode());
        resultMap.put("itemName", coItem.getItemName());
        resultMap.put("itemSpec", coItem.getItemSpec());
        
        
     	//resultMap.put("item_code", item_code);
    	//return fixtureStockInfo;
    	
    	
    	return Result.success(resultMap);
		
	}
    
    @Override
    public Object scrapSave(HttpServletRequest request, Map<String, Object> map) {
    	FixtureSnLog fixureSnLog = new FixtureSnLog();
		String itemCode = (String) map.get("SaveScrapItemCode");// 
		
		String itemSn = (String) map.get("SaveScrapItemSn");// 
		
		String scrapType = (String) map.get("SavescrapType");// 报废类型 数据字典:ACCE_SCRAP_TYPE
		if(scrapType.equals("故障")) scrapType="1";
		else if (scrapType.equals("无法维保")) {
			scrapType = "2";
		}
		else {
			scrapType = "3";
		}
		String scrapSeason = (String) map.get("SaveScrapReason");// 报废原因
		String memo = (String) map.get("SaveScrapMemo");// 备注
		
		
		//插入数据FIXTURE_SCRAP_LOG
		FixtureScrapLog fixtureScrapLog = new FixtureScrapLog();
		
    	String uuid1 = IdKit.simpleUUID();
		fixureSnLog.setId(uuid1);
   	    UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
		fixureSnLog.setDataAuth(dataAuth);

		//fixureSnLog.setId(userPrincipal.getUserId());
		fixureSnLog.setEmpName(userPrincipal.getLoginName());
		
		fixureSnLog.setCreateTime(DateKit.currentTime());
		fixureSnLog.setOperateWay("2");
		fixureSnLog.setOperateCode("报废");// 作业代码
		fixureSnLog.setOperateType("报废");
		fixureSnLog.setItemCode(itemCode);
		fixureSnLog.setItemSn(itemSn);
		fixureSnLog.setMemo(memo);
		//fixureSnLog.setItemTypeDesc(scrapType);
		//fixureSnLog.setStatus("5");
		
		IWrapper<FixtureStockInfo> queryWrapper22 = WrapperBuilder.create(FixtureStockInfo.class);
        queryWrapper22 = queryWrapper22.eq(FixtureStockInfo::getItemSn,itemSn);
        FixtureStockInfo fixtureStockInfo = ServiceFacade.getDaoSupport().queryForBean(queryWrapper22);
        fixureSnLog.setFlatnessOld(fixtureStockInfo.getFlatness());
        fixureSnLog.setTensionLb(fixtureStockInfo.getTensionLb());
        fixureSnLog.setTensionLt(fixtureStockInfo.getTensionLt());
        fixureSnLog.setTensionRb(fixtureStockInfo.getTensionRb());
        fixureSnLog.setTensionRt(fixtureStockInfo.getTensionRt());
        fixureSnLog.setTensionC(fixtureStockInfo.getTensionC());
		FixtureItemService fixtureItemService = new FixtureItemService();
		FixtureItem fixtureItem = fixtureItemService.getFixtureItemByItemCodeId(fixtureStockInfo.getItemCodeId());
		if (null != fixtureItem) {
			fixureSnLog.setItemTypeDesc(fixtureItem.getItemType());
		}
        ServiceFacade.getDaoSupport().insert(fixureSnLog);
        
        
        String uuid2 = IdKit.simpleUUID();
        fixtureScrapLog.setId(uuid2);
        fixtureScrapLog.setDataAuth(dataAuth);
        fixtureScrapLog.setScrapReason(scrapSeason);
        fixtureScrapLog.setScrapType(scrapType);
        fixtureScrapLog.setItemSn(itemSn);
        fixtureScrapLog.setItemCode(itemCode);
        fixtureScrapLog.setMemo(memo);

        ServiceFacade.getDaoSupport().insert(fixtureScrapLog);
        
        //更改库存表制具状态
	    IWrapper<FixtureStockInfo> queryWrapper5 = WrapperBuilder.create(FixtureStockInfo.class);
	    queryWrapper5 = queryWrapper5.eq(FixtureStockInfo::getItemSn,itemSn);
	    
	    List<FixtureStockInfo> list6 = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper5);
		if (list6 != null && !list6.isEmpty()) {
		//修改报修状态为已经报废
			FixtureStockInfo f6=list6.get(0);
			f6.setStatus("5");
			f6.setMemo(memo);
			ServiceFacade.getDaoSupport().update(f6);
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("报废成功","mes_info"));
    }



}
