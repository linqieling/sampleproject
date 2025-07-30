package moredev.configinfo.bussmodel.service;

import moredev.wmsinfo.kanban.model.entity.CoLowWarningConfig;

public interface ICoLowWarningConfigService {
	int isExistBySettingType(CoLowWarningConfig info);
}
