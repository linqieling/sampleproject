package moredev.configinfo.bussmodel.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import moredev.configinfo.bussmodel.dao.ICoLowWarningConfigDao;
import moredev.configinfo.bussmodel.service.ICoLowWarningConfigService;
import moredev.wmsinfo.kanban.model.entity.CoLowWarningConfig;


@Service
public class CoLowWarningConfigServiceImpl implements ICoLowWarningConfigService {
	
	@Autowired
	ICoLowWarningConfigDao coLowWarningConfigDao;

	@Override
	public int isExistBySettingType(CoLowWarningConfig info) {
		// TODO Auto-generated method stub
		return coLowWarningConfigDao.isExistBySettingType(info);
	}
	
}
