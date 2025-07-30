package moredev.wmsinfo.buildarea.dao;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年5月29日 上午9:43:08
 * @description
 */
public class WmsElecVechileDao {
	
	/**
	 * 
	 * @Title: isExistWmsElecVechile 
	 * @author cgc
	 * @date 2023年5月29日上午9:43:14
	 * @Description: 电子料车新增唯一性检验
	 */
	public static void isExistWmsElecVechile(String skipSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select count(1) from T_WMS_ELEC_VECHILE t where t.skip_sn=? AND T.DATA_AUTH = ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, skipSn, dataAuth );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("料车SN已存在", "default_module"));
		}
	}
	
	/**
	 * 
	 * @Title: updateIsExistWmsElecVechile 
	 * @author cgc
	 * @date 2023年5月29日上午9:48:41
	 * @Description:电子料车修改唯一性检验
	 */
	public static void updateIsExistWmsElecVechile(String skipSn, String id,String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select count(1) from T_WMS_ELEC_VECHILE where skip_sn=? and id != ? and DATA_AUTH = ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, skipSn,id, dataAuth );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("料车SN已存在", "default_module"));
		}
	}
}
