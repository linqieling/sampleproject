package moredev.qualitycenter.errorduty.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.qualitycenter.errorduty.model.entity.CoErrorDuty;

public interface IErrorDutyDao extends BaseDao<CoErrorDuty> {
	/**
	 * @Description: 获取不良责任代码是否存在
	 * @Param: dutyCode 不良代码
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @Chan 2023-3-9
	 */
	long findErrorDuty(String dutyCode, String dataAuth);
}
