package moredev.qmsinfo.qualityrestriction.web.handler;

import com.more.fw.sdk.ServiceFacade;

public class QmInspectInfoCheck {
	
	
	/**
	 * 
	 * @MethodName: isExistTestItemSn
	 * @Description: 校验模板名称唯一性
	 * @author lgh
	 * @param temmplateName  模板名称
	 * @return list
	 * @date 2022-09-30 13:57:25
	 */
	public boolean isExistTemmplateName(String temmplateName,String dataAuth) {
		int n = ServiceFacade.getDaoSupport().queryForInt("SELECT COUNT(*) FROM T_QM_TEST_ITEM_TEMPLATE T WHERE T.TEMPLATE_NAME=? AND T.DATA_AUTH=? ",temmplateName,dataAuth);
		if(n == 0 ) {
			return false;
		}else {
			return true;
		}
	}

}
