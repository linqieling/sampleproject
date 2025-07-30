package moredev.configinfo.smtinspectionconfig.dao;

import java.util.List;

import moredev.configinfo.smtinspectionconfig.model.entity.QmSmtQcSetting;

public interface IQmSmtQcSettingDao {

	List<QmSmtQcSetting> getQmSmtQcSettingBySettingTypeId(QmSmtQcSetting qmSmtQcSetting);

}
