package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.impl;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.impl.FixtureScrapDaoImpl;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.AddScrapService;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureScarpService;
import net.bytebuddy.asm.Advice.This;

@Service
public class FixtureScrapyServiceImpl extends BaseServiceImpl<FixtureSnLog> implements FixtureScarpService {
	
	
	@Autowired
	private FixtureScrapDaoImpl daoImpl;
	
	@Override
	public Object scrapQuery(HttpServletRequest request, Map<String, Object> map) {
		
		String itemSn = (String) map.get("AddScrapVal");// SN
		
	    IWrapper<FixtureStockInfo> queryWrapper5 = WrapperBuilder.create(FixtureStockInfo.class);
	    queryWrapper5 = queryWrapper5.eq(FixtureStockInfo::getItemSn,itemSn);
	    List<FixtureStockInfo> list = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper5);
		if (list == null || list.isEmpty()) {

			return Result.fail(ServiceFacade.getMessageSource().getProText("制具不存在","mes_info"));
		}
		return daoImpl.scrapQuery(request, map);
		
	}
	
	@Override
	@Transactional
	public Object scrapSave(HttpServletRequest request, Map<String, Object> map) {
		
		String itemCode = (String) map.get("SaveScrapItemCode");// 辅料料号
		
		String itemSn = (String) map.get("SaveScrapItemSn");// 辅料SN
		
		String scrapType = (String) map.get("SavescrapType");// 报废类型 数据字典:ACCE_SCRAP_TYPE
		String scrapSeason = (String) map.get("SaveScrapReason");// 报废原因
		String memo = (String) map.get("SaveScrapMemo");// 备注
		
		if(itemCode==null || itemCode.equals("")) {
			
			return Result.fail(ServiceFacade.getMessageSource().getProText("制具不存在","mes_info"));
		}
		// 判断SN是否已报废
	    IWrapper<FixtureStockInfo> queryWrapper5 = WrapperBuilder.create(FixtureStockInfo.class);
	    queryWrapper5 = queryWrapper5.eq(FixtureStockInfo::getItemSn,itemSn);
	    queryWrapper5 = queryWrapper5.eq(FixtureStockInfo::getStatus,"5");
	    List<FixtureStockInfo> list = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper5);
		if (list != null && !list.isEmpty()) {
		
			return Result.fail(ServiceFacade.getMessageSource().getProText("制具已报废","mes_info"));
		}
		
		IWrapper<FixtureStockInfo> queryWrapper44 = WrapperBuilder.create(FixtureStockInfo.class);
		queryWrapper44 = queryWrapper44.eq(FixtureStockInfo::getItemSn,itemSn);
	    queryWrapper44 = queryWrapper44.eq(FixtureStockInfo::getStatus,"4");
	    List<FixtureStockInfo> list2 = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper44);
		if (list2 != null && !list2.isEmpty()) {
		
			return Result.fail(ServiceFacade.getMessageSource().getProText("制具在线，不能报废","mes_info"));
		}
//		// 判断SN是否上线状态
		
//        return "669666service";
		return this.daoImpl.scrapSave(request, map);
	}



}
