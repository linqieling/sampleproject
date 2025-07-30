package moredev.configinfo.smtinspectionconfig.dao.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.led.common.Common;

import moredev.configinfo.smtinspectionconfig.dao.IQmSmtQcSettingDao;
import moredev.configinfo.smtinspectionconfig.model.entity.QmSmtQcSetting;

@Repository
public class QmSmtQcSettingDaoImpl implements IQmSmtQcSettingDao{
	
	private static final Logger LOGGER = LoggerFactory.getLogger(Common.class);

	@Override
	public List<QmSmtQcSetting> getQmSmtQcSettingBySettingTypeId(QmSmtQcSetting qmSmtQcSetting) {
		List<QmSmtQcSetting> resList =  null;
		if(qmSmtQcSetting != null) {
			String settingTypeString = qmSmtQcSetting.getSettingType();
			if(settingTypeString.equals("1")) {
				resList= ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(QmSmtQcSetting.class)
						.eq(QmSmtQcSetting::getMoNumber, qmSmtQcSetting.getMoNumber())
						.eq(QmSmtQcSetting::getDataAuth, qmSmtQcSetting.getDataAuth())
						.neq(StrKit.isNotEmpty(qmSmtQcSetting.getId()),QmSmtQcSetting::getId,qmSmtQcSetting.getId()));
			}else if(settingTypeString.equals("2")) {
				resList= ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(QmSmtQcSetting.class)
						.eq(QmSmtQcSetting::getModuleCodeId, qmSmtQcSetting.getModuleCodeId())
						.eq(QmSmtQcSetting::getDataAuth, qmSmtQcSetting.getDataAuth())
						.neq(StrKit.isNotEmpty(qmSmtQcSetting.getId()),QmSmtQcSetting::getId,qmSmtQcSetting.getId()));
			}else if(settingTypeString.equals("3")) {
				resList= ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(QmSmtQcSetting.class)
						.eq(QmSmtQcSetting::getAreaId, qmSmtQcSetting.getAreaId())
						.eq(QmSmtQcSetting::getDataAuth, qmSmtQcSetting.getDataAuth())
						.neq(StrKit.isNotEmpty(qmSmtQcSetting.getId()),QmSmtQcSetting::getId,qmSmtQcSetting.getId()));
			}
		}
		return resList;
	}

}
