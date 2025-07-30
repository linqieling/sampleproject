package moredev.configinfo.smtinspectionconfig.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import moredev.configinfo.smtinspectionconfig.dao.IQmSmtQcSettingDao;
import moredev.configinfo.smtinspectionconfig.model.entity.QmSmtQcSetting;
import moredev.configinfo.smtinspectionconfig.service.IQmSmtQcSettingService;

@Service
public class QmSmtQcSettingServiceImpl implements IQmSmtQcSettingService{
	
	@Autowired
	IQmSmtQcSettingDao iQmSmtQcSettingDao ;

	@Override
	public List<QmSmtQcSetting> getQmSmtQcSettingBySettingTypeId(QmSmtQcSetting qmSmtQcSetting) {
		// TODO Auto-generated method stub
		return iQmSmtQcSettingDao.getQmSmtQcSettingBySettingTypeId(qmSmtQcSetting);
	}

}
