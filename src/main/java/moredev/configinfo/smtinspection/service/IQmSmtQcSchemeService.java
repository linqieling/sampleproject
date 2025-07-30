package moredev.configinfo.smtinspection.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import moredev.configinfo.smtinspection.model.entity.QmSmtQcScheme;
import moredev.configinfo.smtinspection.model.entity.QmSmtQcSchemeTime;

public interface IQmSmtQcSchemeService {

	List<QmSmtQcScheme> checkBySchemeName(QmSmtQcScheme qcScheme);

	List<QmSmtQcScheme> checkByDefault(QmSmtQcScheme qcScheme);

	List<Map<String, Object>> getFactoryCalendarInfo(String projectStep, String dataAuth);

	List<QmSmtQcSchemeTime> getQmSmtQcSchemeTimesBySchemeId(String schemeId, String dataAuth);

	void checkDate(Map<String, BigDecimal> dateMap, List<Map<String, BigDecimal>> workTimeList);
	

}
