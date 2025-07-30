package moredev.datacenter.production.service;

import java.util.List;

import org.springframework.stereotype.Service;

import moredev.datacenter.production.dao.MoProTraceDao;
import moredev.datacenter.production.model.entity.ViewScMoProcessInfo;

@Service
public class ProductRetrospectService {
	
	private MoProTraceDao moProTraceDao = new MoProTraceDao();
	

	public  List<ViewScMoProcessInfo> getProcessTabList1(String proSn, String dataAuth) {
		List<ViewScMoProcessInfo> resultList = moProTraceDao.getProcessTabList1( proSn, dataAuth);
		return resultList;
	}
	
}
