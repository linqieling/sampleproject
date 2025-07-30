package moredev.configinfo.smtinspection.dao;

import java.util.List;
import java.util.Map;

import moredev.configinfo.smtinspection.model.entity.QmSmtQcScheme;
import moredev.configinfo.smtinspection.model.entity.QmSmtQcSchemeTime;

public interface IQmSmtQcSchemeDao {

	List<QmSmtQcScheme> checkBySchemeName(QmSmtQcScheme qcScheme);

	List<QmSmtQcScheme> checkByDefault(QmSmtQcScheme qcScheme);

	List<Map<String, Object>> getFactoryCalendarInfo(String projectStep, String dataAuth);

	List<QmSmtQcSchemeTime> getQmSmtQcSchemeTimesBySchemeId(String schemeId, String dataAuth);

}
