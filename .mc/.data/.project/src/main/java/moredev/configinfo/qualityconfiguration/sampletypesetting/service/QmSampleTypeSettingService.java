package moredev.configinfo.qualityconfiguration.sampletypesetting.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.qualityconfiguration.sampletypesetting.dao.QmSampleTypeSettingDao;
import moredev.configinfo.qualityconfiguration.sampletypesetting.model.entity.QmSampleTypeSetting;
import moredev.configinfo.qualityconfiguration.sampletypesetting.model.entity.QmSampleTypeSettingSub;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年11月3日 上午9:21:32
 */
public class QmSampleTypeSettingService {

	/**
	 * 
	 * @Description: 校验新增页面中项目类型明细不存在相同的项目类型
	 * @author hqj
	 * @date 2022年11月3日 上午10:32:15
	 * @param children
	 */
	public void checkRepeat(List<? extends InsertFormDomain> children) {
		Map<String, Object> testItemTypeMap = new HashMap<String, Object>();
		for (InsertFormDomain childrenDomain : children) {
			BaseDomain domain = childrenDomain.getDomain();
			QmSampleTypeSettingSub qmSampleTypeSettingSub = (QmSampleTypeSettingSub) domain;
			String testItemType = qmSampleTypeSettingSub.getTestItemType();
			if (testItemTypeMap.containsKey(testItemType)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("存在相同的项目类型", "default_module"));
			}
		}
	}

	/**
	 * 
	 * @Description:校验检验项目类型设置是否存在
	 * @author hqj
	 * @date 2022年11月3日 上午10:32:41
	 * @param qmSampleTypeSetting
	 * @param dataAuth
	 */
	public void isQmSampleTypeSettingExist(QmSampleTypeSetting qmSampleTypeSetting, String dataAuth) {
		QmSampleTypeSettingDao qmSampleTypeSettingDao = new QmSampleTypeSettingDao();
		long count = qmSampleTypeSettingDao.isQmSampleTypeSettingExist(qmSampleTypeSetting, dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("检验项目类型设置已存在", "default_module"));
		}
	}

	/**
	 * 
	 * @Description: 校验统一阶别下只能存在一个默认设置
	 * @author hqj
	 * @date 2022年11月3日 上午10:32:57
	 * @param qmSampleTypeSetting
	 * @param dataAuth
	 */
	public void isDefaultExist(QmSampleTypeSetting qmSampleTypeSetting, String dataAuth) {
		String id = qmSampleTypeSetting.getId(); // 主键
		String testStep = qmSampleTypeSetting.getTestStep();// 检验阶别
		String isDefault = qmSampleTypeSetting.getIsDefault();
		if ("Y".equals(isDefault)) { // 当前数据为默认设置时
		QmSampleTypeSettingDao qmSampleTypeSettingDao = new QmSampleTypeSettingDao();
		int count = 0;
		if (StrKit.isNotBlank(id)) {
			count = qmSampleTypeSettingDao.isDefaultExist(testStep, dataAuth, id);
		} else {
			count = qmSampleTypeSettingDao.isDefaultExist(testStep, dataAuth);
		}
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同一检测阶别下只能有一个默认设置", "default_module"));
		}
		}

	}

	/**
	 * 
	 * @Description: 校验修改页面中项目类型明细不存在相同的项目类型
	 * @author hqj
	 * @date 2022年11月3日 上午10:33:35
	 * @param children
	 */
	public void checkUpdateRepeat(List<? extends UpdateFormDomain> children) {
		Map<String, Object> testItemTypeMap = new HashMap<String, Object>();
		for (UpdateFormDomain childrenDomain : children) {
			BaseDomain domain = childrenDomain.getDomain();
			QmSampleTypeSettingSub qmSampleTypeSettingSub = (QmSampleTypeSettingSub) domain;
			String testItemType = qmSampleTypeSettingSub.getTestItemType();
			if (testItemTypeMap.containsKey(testItemType)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("存在相同的项目类型", "default_module"));
			}
		}
	}


}

