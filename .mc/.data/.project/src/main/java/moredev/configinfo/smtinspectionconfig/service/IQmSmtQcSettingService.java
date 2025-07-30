package moredev.configinfo.smtinspectionconfig.service;

import java.util.List;

import moredev.configinfo.smtinspectionconfig.model.entity.QmSmtQcSetting;

public interface IQmSmtQcSettingService {

	List<QmSmtQcSetting> getQmSmtQcSettingBySettingTypeId(QmSmtQcSetting qmSmtQcSetting);

}
