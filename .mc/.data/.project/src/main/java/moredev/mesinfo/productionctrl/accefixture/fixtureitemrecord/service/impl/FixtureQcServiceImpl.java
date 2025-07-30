package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.FixtureQcDao;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.impl.FixtureQcDaoImpl;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureQcInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureQcService;

@Service
public class FixtureQcServiceImpl extends BaseServiceImpl<FixtureQcInfo> implements FixtureQcService{
	
	@Autowired
	private FixtureQcDaoImpl daoImpl;

	@Autowired
	FixtureQcDao fixtureQcDao;
	/**
	 * 
	 * @MethodName: saveInvInfo
	 * @Description: 入库检验
	 * @author yly
	 * @return Object
	 * @date 2023-6-2
	 */
	@Override
	@Transactional
	public Object saveFixtureQcInfo(HttpServletRequest request, Map<String, Object> map) {
		String itemSn = (String) map.get("itemSn");

        FixtureStockInfo fixtureStockInfo =  daoImpl.getFixtureStockInfoBySn(itemSn);
        if(fixtureStockInfo==null) {
        	return Result.fail(ServiceFacade.getMessageSource().getProText("制具不存在","mes_info"));
        }
        
		List<FixtureQcInfo> fixtureQcInfos = daoImpl.getFixtureQcInfosBySn(itemSn);
        if(fixtureQcInfos!=null && fixtureQcInfos.size()>0) {
        	if("1".equals(fixtureQcInfos.get(0).getAuditResult())) {
        		return Result.fail(ServiceFacade.getMessageSource().getProText("制具已审核通过","mes_info"));
        	}
          	if("2".equals(fixtureQcInfos.get(0).getAuditResult())) {
        		return Result.fail(ServiceFacade.getMessageSource().getProText("制具已审核拒绝","mes_info"));
        	}
        }
//        else if ("2".equals(fixtureStockInfo.getTestStatus())) {
//        	return Result.fail(ServiceFacade.getMessageSource().getProText("制具已经审核","mes_info"));
//        }
//        else if(!"3".equals(fixtureStockInfo.getStatus())) {
//        	return Result.fail(ServiceFacade.getMessageSource().getProText("制具不是未入库状态","mes_info"));
//        }
 
		return daoImpl.saveFixtureQcInfo(request,map);
		
		
		
		
	}


	/**
	 * 
	 * @MethodName:getFixtureStock
	 * @Description: 获取库存信息
	 * @author yly
	 * @return Object
	 * @date 2022-09-29
	 */
	@Override
	@Transactional
	public Object getFixtureStock(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		
		return daoImpl.getFixtureStock(request,map);
	}

	/**
	 * 
	 * @MethodName: examine
	 * @Description: 审核
	 * @author yly
	 * @return Object
	 * @date 2022-09-29
	 */
	//审核
	@Override
	@Transactional
	public Object examine(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		String auditResult = (String) map.get("examineResult");
		String itemSn = (String) map.get("itemSn");
		
		List<FixtureQcInfo> fixtureQcInfos = daoImpl.getFixtureQcInfosBySn(itemSn);

        if(fixtureQcInfos!=null && fixtureQcInfos.size()>0) {
        	if("1".equals(fixtureQcInfos.get(0).getAuditResult())) {
        		return Result.fail(ServiceFacade.getMessageSource().getProText("制具已审核通过","mes_info"));
        	}
          	if("2".equals(fixtureQcInfos.get(0).getAuditResult())) {
        		return Result.fail(ServiceFacade.getMessageSource().getProText("制具已审核拒绝","mes_info"));
        	}
        }

		
		return daoImpl.examine(request,map);
	}

	/**
	 * 
	 * @MethodName: saveInvInfo
	 * @Description: 保存盘点信息
	 * @param inventoryDoc      盘点单主表信息
	 * @param inventoryDocQuery 盘点单主表查询信息
	 * @param invIsItem         是否物料分盘
	 * @param userPrincipal     用户登录信息
	 * @author wzy
	 * @return Object
	 * @date 2022-09-29
	 */
	@Override
	@Transactional
	//重新检验
	public Object saveFixtureReQcInfo(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		
		String itemSn = (String) map.get("itemSn");
		FixtureStockInfo fixtureStockInfo =  daoImpl.getFixtureStockInfoBySn(itemSn);
        if(!"2".equals(fixtureStockInfo.getTestStatus())) {
        	return Result.fail(ServiceFacade.getMessageSource().getProText("制具已经审核", "mes_info"));
        }
        

        List<FixtureQcInfo> fixtureQcInfos = daoImpl.getFixtureQcInfosBySn(itemSn);
        if(fixtureQcInfos!=null && fixtureQcInfos.size()>0) {
        	if(      (!"2".equals(fixtureQcInfos.get(0).getAuditResult()))  &&   (!"NO".equals(fixtureQcInfos.get(0).getTestResult()))) {
        		return Result.fail(ServiceFacade.getMessageSource().getProText("只有审核拒绝或检测结果为NO才可以重新检验","mes_info"));
        	}
        }
		return daoImpl.saveFixtureReQcInfo(request,map);
	}

	public Object saveTestValue(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		return daoImpl.saveTestValue(request,map);
	}

	/**
	 * 
	 * @MethodName: saveInvInfo
	 * @Description: 保存盘点信息
	 * @param inventoryDoc      盘点单主表信息
	 * @param inventoryDocQuery 盘点单主表查询信息
	 * @param invIsItem         是否物料分盘
	 * @param userPrincipal     用户登录信息
	 * @author wzy
	 * @return Object
	 * @date 2022-09-29
	 */
	@Transactional
	public Object init(Map<String, Object> map) {
		// TODO Auto-generated method stub
		return daoImpl.init(map);
	}


	@Override
	public void saveFixtureQcInfoNew(List<FixtureQcInfo> fixtureQcInfoList) {
		// TODO Auto-generated method stub
		fixtureQcDao.saveFixtureQcInfoNew(fixtureQcInfoList);
	}
	
	@Override
	public void editFixtureQcInfoNew(List<FixtureQcInfo> fixtureQcInfoList) {
		// TODO Auto-generated method stub
		fixtureQcDao.editFixtureQcInfoNew(fixtureQcInfoList);
	}
	
	@Override
	public void editFixtureQcStatus(String userId,Date date,String temSn,String dataAuth) {
		// TODO Auto-generated method stub
		fixtureQcDao.editFixtureQcStatus(userId,date,temSn,dataAuth);
	}
	
	@Override
	public void saveFixtureSnLogNew(FixtureSnLog fixtureSnLog) {
		// TODO Auto-generated method stub
		fixtureQcDao.saveFixtureSnLogNew(fixtureSnLog);
	}
	
	@Override
	public void updateIsLastRecord(String itemSn,String dataAuth) {
		// TODO Auto-generated method stub
		fixtureQcDao.updateIsLastRecord(itemSn,dataAuth);
	}
}
