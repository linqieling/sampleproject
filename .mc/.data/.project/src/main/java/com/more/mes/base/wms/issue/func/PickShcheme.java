package com.more.mes.base.wms.issue.func;

import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName  方案信息公共类
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月15日
 */
public class PickShcheme {
	
	/**
	 * 
	 * @MethodName: isExistPoDoc
	 * @Description: 方案名称是否存在判断
	 * @author lgh
	 * @param schemeName
	 * @param dataAuth
	 * @return boolean
	 * @date 2022-09-19 17:38
	 */
	public boolean isExistSchemeName(String schemeName) {
		int n = ServiceFacade.getDaoSupport().queryForInt("SELECT COUNT(1) FROM T_WMS_PICK_SCHEME WHERE SCHEME_NAME =?",schemeName);
		if(n == 0 ) {
			return false;
		}else {
			return true;
		}
	}

	public int getOnlyDefaultPick(String defalut, String dataAuth) {
		String sql="SELECT COUNT(*) FROM T_WMS_PICK_SCHEME T WHERE T.IS_DEFAULT=? AND T.DATA_AUTH=? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql, defalut,dataAuth);
		return count;
	}

	public int getOnlyDefaultPickId(String defalut, String dataAuth, String id) {
		String sql="SELECT COUNT(*) FROM T_WMS_PICK_SCHEME T WHERE T.IS_DEFAULT=? AND T.DATA_AUTH=? AND ID !=? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql, defalut,dataAuth,id);
		return count;
	}
	
	

}
