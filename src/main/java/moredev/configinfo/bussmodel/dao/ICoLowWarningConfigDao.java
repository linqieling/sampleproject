package moredev.configinfo.bussmodel.dao;

import moredev.wmsinfo.kanban.model.entity.CoLowWarningConfig;

public interface ICoLowWarningConfigDao {
	
	int isExistBySettingType(CoLowWarningConfig info);
}
