package com.more.mes.base.errorcode;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:23:51
 * @description
 */
public class BussErrorCode {
	
	/**
	 * 
	 * @Title: isExistErrorCode 
	 * @author cgc
	 * @date 2022年10月31日下午8:29:43
	 * @Description: 不良代码唯一性校验
	 */
	public static void isExistErrorCode(String errorCode, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1) FROM  T_CO_ERROR_CODE where ERROR_CODE=? AND DATA_AUTH=? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, errorCode, dataAuth );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("不良代码已存在", "default_module"));
		}
	}
}
