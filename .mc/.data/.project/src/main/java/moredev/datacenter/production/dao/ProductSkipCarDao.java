package moredev.datacenter.production.dao;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;

public class ProductSkipCarDao {
	
	public static void isExistProductSkipCarCode(String productSkipCarCode, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT COUNT(1) FROM T_WIP_STATION_TRUCK T WHERE T.TRUCK_NO =?   AND T.DATA_AUTH =? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, productSkipCarCode, dataAuth );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("生产料车编码已经存在，请更换", "default_module"));
		}
	}
	
	public static void isExistProductSkipCarCodeEdit(String productSkipCarCode, String dataAuth, String id) {
		// TODO Auto-generated method stub
		String sql = "SELECT COUNT(1) FROM T_WIP_STATION_TRUCK T WHERE T.TRUCK_NO =?   AND T.DATA_AUTH =?  AND T.ID!=? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, productSkipCarCode, dataAuth , id);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("生产料车编码已经存在，请更换", "default_module"));
		}
	}
}
