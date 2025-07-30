package moredev.configinfo.smtinspection.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.smtinspection.dao.IQmSmtQcSchemeDao;
import moredev.configinfo.smtinspection.model.entity.QmSmtQcScheme;
import moredev.configinfo.smtinspection.model.entity.QmSmtQcSchemeTime;
import moredev.configinfo.smtinspection.service.IQmSmtQcSchemeService;
@Service
public class QmSmtQcSchemeServiceImpl implements IQmSmtQcSchemeService{
	
	@Autowired
	IQmSmtQcSchemeDao iQmSmtQcSchemeDao;

	@Override
	public List<QmSmtQcScheme> checkBySchemeName(QmSmtQcScheme qcScheme) {
		// TODO Auto-generated method stub
		return iQmSmtQcSchemeDao.checkBySchemeName(qcScheme);
	}

	@Override
	public List<QmSmtQcScheme> checkByDefault(QmSmtQcScheme qcScheme) {
		return iQmSmtQcSchemeDao.checkByDefault(qcScheme);
	}

	@Override
	public List<Map<String, Object>> getFactoryCalendarInfo(String projectStep, String dataAuth) {
		return iQmSmtQcSchemeDao.getFactoryCalendarInfo(projectStep,dataAuth);

	}

	@Override
	public List<QmSmtQcSchemeTime> getQmSmtQcSchemeTimesBySchemeId(String schemeId, String dataAuth) {
		// TODO Auto-generated method stub
		return iQmSmtQcSchemeDao.getQmSmtQcSchemeTimesBySchemeId(schemeId,dataAuth);
	}

	@Override
	public void checkDate(Map<String, BigDecimal> dateMap, List<Map<String, BigDecimal>> workTimeList) {
		// TODO Auto-generated method stub
		boolean flag = true;
		BigDecimal startDate = dateMap.get("begin");
		BigDecimal endDate = dateMap.get("end");
		for (int i = 0; i < workTimeList.size(); i++) {
			Map<String, BigDecimal> tempMap = workTimeList.get(i);
			BigDecimal tempStartDate = tempMap.get("begin");
			BigDecimal tempEndDate = tempMap.get("end");
			if (compareDate(startDate, tempMap) || compareDate(endDate, tempMap) || compareDate(tempStartDate, dateMap)
					|| compareDate(tempEndDate, dateMap)) {
				flag = false;
				break;
			}
		}
		if (flag) {
			workTimeList.add(dateMap);
		} else {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("时间存在交叉，无法保存", "default_module"));
		}
	}

	private boolean compareDate(BigDecimal date, Map<String, BigDecimal> dateMap) {
		BigDecimal tempStartDate = dateMap.get("begin");
		BigDecimal tempEndDate = dateMap.get("end");
		boolean result = false;
		if (date.compareTo(tempStartDate) > 0 && date.compareTo(tempEndDate) < 0) {
			result = true;
		}
		return result;
	}

}
