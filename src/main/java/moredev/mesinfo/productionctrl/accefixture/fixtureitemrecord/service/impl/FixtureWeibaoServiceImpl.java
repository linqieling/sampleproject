package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.impl;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import cn.hutool.core.util.StrUtil;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.impl.FixtureWeiBaoDaoImpl;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureWeibaoService;

@Service
public class FixtureWeibaoServiceImpl extends BaseServiceImpl<FixtureSnLog> implements FixtureWeibaoService{
	
	
	@Autowired
	private FixtureWeiBaoDaoImpl weiBaoDaoImpl;

	



	@Override
	@Transactional
	public Object reportToRepair(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		
		String itemSn = (String) map.get("reportItemSn");
		String reportResion = (String) map.get("reportResion");
		if(StrUtil.isNotEmpty(reportResion)) {
			byte[] reportResionToByte = reportResion.getBytes();
			if(reportResionToByte.length > 250) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("备注:字段长度超过数据库所设置的值(83字)","mes_info"));
			}
		}
	    IWrapper<FixtureStockInfo> queryWrapper = WrapperBuilder.create(FixtureStockInfo.class);
	    queryWrapper = queryWrapper.eq(FixtureStockInfo::getItemSn,itemSn);
	    
	    List<FixtureStockInfo> list = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper);
		if (list != null && !list.isEmpty()) {
		//修改报修状态为已经报修
			FixtureStockInfo f1=list.get(0);
			if(f1.getStatus().equals("7")) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("制具SN已经报修","mes_info"));
			}
			if(f1.getStatus().equals("9")) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("正等待维修确认，无法报修","mes_info"));
			}
		
			
		}
		
		return weiBaoDaoImpl.reportToRpair(request, map);
	}



	/**
	 * @Description: 制具维修
	 * @Param: map 请求参数
	 * @Param: request 网络请求
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-09-29 wzy 创建方法
	 */
	@Override
	@Transactional
	public Object repair(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		String itemSn = (String) map.get("repairItemSn");
		String errorResion = (String) map.get("errorResion");
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
	    IWrapper<FixtureStockInfo> queryWrapper = WrapperBuilder.create(FixtureStockInfo.class);
	    queryWrapper = queryWrapper.eq(FixtureStockInfo::getItemSn,itemSn);
	    queryWrapper = queryWrapper.eq(FixtureStockInfo::getDataAuth,dataAuth);
	    
	    List<FixtureStockInfo> list = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper);
		if (list != null && !list.isEmpty()) {
		//修改报修状态为已经报修
			FixtureStockInfo f1=list.get(0);

			if(f1.getStatus().equals("9")) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("此制具正等待维修确认","mes_info"));
			}
		
			
		}
		return weiBaoDaoImpl.repair(request,map);
	}




	public Object repairConfirm(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		return weiBaoDaoImpl.repairConfirm(request, map);
	}








	public Object baoyangQuery(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub

		return weiBaoDaoImpl.baoyangQuery(request, map);
	}




	@Override
	public Object baoyang(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		return null;
	}



    @Override
	public Object baoyangSave(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		return weiBaoDaoImpl.baoyangSave(request,map);
	}



	
	

}
