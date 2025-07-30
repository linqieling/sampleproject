package moredev.configinfo.ipqcinspection.service.impl;


import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;

import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.ipqcinspection.dao.IQmIpqcItemDao;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcScheme;
import moredev.configinfo.ipqcinspection.service.IQmIpqcItemService;

/**
 * @ClassName
 * @Description: IQPC巡检项目
 * @version v1.0
 * @author lgh
 * @date 2023年2月27日
 */
@Service
public  class QmIpqcItemServiceImpl  implements IQmIpqcItemService {
	@Autowired
	IQmIpqcItemDao ipqcItemDao;
	
	@Override
	public int isExistIpqcItemCode(String ipqcItemCode, String dataAuth) {
		// TODO Auto-generated method stub
		int count=ipqcItemDao.isExistIpqcItemCode(ipqcItemCode,dataAuth);
		return count;
	}

	@Override
	public List<Map<String, Object>> getFactoryCalendarInfo(String areaType, String areaSn) {
		// TODO Auto-generated method stub
		try {			
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String dbType = ServiceFacade.getDaoSupport().getDbType().getName();
			List<Map<String,Object>> resultList=null;
			if (StrKit.equals(areaType, "1")) {
				List<Map<String,Object>> areaCaList = ipqcItemDao.getAreaCa(areaSn, userPrincipal.getDataAuth());
				String calendarId="";
				if (areaCaList.size()>0) {
					calendarId= areaCaList.get(0).get("CALENDAR_ID").toString();
					resultList=ipqcItemDao.getFactoryCalendarInfo(areaSn,calendarId);
				}
			}else {
				resultList=ipqcItemDao.getFactoryCalendarInfo1(areaSn,userPrincipal.getDataAuth());				
			}
			return resultList;
		} catch (Exception e) {
			// TODO: handle exception
			return null;
		}
		
	}

	@Override
	public int getInspectionPlanByArea(String areaSn, String itemCodeId, String dataAuth,String id) {
		// TODO Auto-generated method stub
		int count=ipqcItemDao.getInspectionPlanByArea(areaSn,itemCodeId,dataAuth,id);
		return count;
	}

	@Override
	public int getInspectionPlanBySchemeName(String schemeName, String dataAuth) {
		// TODO Auto-generated method stub
		int count=ipqcItemDao.getInspectionPlanBySchemeName(schemeName,dataAuth);
		return count;
	}

	@Override
	public List<QmIpqcScheme> getInspectionPlanByArea(String areaSn, String modelCodeId, String dataAuth) {
		List<QmIpqcScheme> count=ipqcItemDao.getInspectionPlanByArea(areaSn,modelCodeId,dataAuth);
		return count;
	}

}
