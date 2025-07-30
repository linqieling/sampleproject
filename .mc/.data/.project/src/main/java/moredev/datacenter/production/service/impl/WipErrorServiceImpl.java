package moredev.datacenter.production.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import moredev.datacenter.production.dao.IWipErrorDao;
import moredev.datacenter.production.service.IWipErrorService;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;

@Service
public class WipErrorServiceImpl implements IWipErrorService{
	
	@Autowired
	IWipErrorDao wipErrorDao;



	@Override
	public List<Map<String, Object>> getWipErrorBySome(String sId, String sCode, String sMoNumber, String dataAuth) {
		// TODO Auto-generated method stub
		return wipErrorDao.getWipErrorBySome(sId,sCode,sMoNumber,dataAuth);
	}

}
