package moredev.qualitycenter.badcauseconfiguration.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.qualitycenter.badcauseconfiguration.model.entity.CoErrorReason;

public interface IErrorReasonDao extends BaseDao<CoErrorReason> {

	/**
	 * @Description: 获取不良代码是否存在
	 * @Param: reasonCode 不良代码
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @Chan 2023-3-7
	 */
	long findErrorReason(String reasonCode, String dataAuth);
}
