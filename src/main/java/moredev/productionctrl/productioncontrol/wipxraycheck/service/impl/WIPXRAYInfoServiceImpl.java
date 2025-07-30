package moredev.productionctrl.productioncontrol.wipxraycheck.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import moredev.productionctrl.productioncontrol.wipxraycheck.dao.WIPXRAYInfoServiceDao;
import moredev.productionctrl.productioncontrol.wipxraycheck.service.WIPXRAYInfoService;


@Service
public class WIPXRAYInfoServiceImpl implements WIPXRAYInfoService{
	
	
	@Autowired
	private WIPXRAYInfoServiceDao WIPXRAYInfoServiceDao;
	
	@Override
	public List<Map<String, Object>> getMoAnadProject(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		
		return WIPXRAYInfoServiceDao.getMoAnadProject( proSn,  dataAuth);
	}

	@Override
	public Map<String, Object> getMoAreaSn(String moNumber, String dataAuth) {
		// TODO Auto-generated method stub
		return WIPXRAYInfoServiceDao.getMoAreaSn( moNumber,  dataAuth);
	}
	
	@Override
	public String getWorkstationParentSn(String areaSn, String dataAuth) {
		// TODO Auto-generated method stub
		return WIPXRAYInfoServiceDao.getWorkstationParentSn( areaSn,  dataAuth);
	}
}
