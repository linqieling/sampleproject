package moredev.devicemanagementsystem.devicemanagement.devicelease.dao;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年2月9日 上午10:34:11
 * @description 租赁单位公共类
 */
public class LeasingUnitDao {
	/**
	 * 
	 * @Title: isExistLeasingUnitCode 
	 * @author cgc
	 * @date 2023年2月9日上午10:34:27
	 * @Description:新增唯一性校验
	 */
	public static void isExistLeasingUnitCode(String code, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1) FROM T_CO_DEVICE_HIREUNIT WHERE NUIT_CODE=? AND DATA_AUTH=?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, code, dataAuth );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getPlatText("单位编号已存在"));
		}
	}
	/**
	 * 
	 * @Title: isExistLeasingUnitCodeEdit 
	 * @author cgc
	 * @date 2023年2月9日上午10:39:52
	 * @Description:修改唯一性校验
	 */
	public static void isExistLeasingUnitCodeEdit(String id, String code, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1) FROM T_CO_DEVICE_HIREUNIT WHERE NUIT_CODE=? AND DATA_AUTH=? AND ID != ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, code, dataAuth,id);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getPlatText("单位编号已存在"));
		}
	}

	public static void delDeviceLeaseDoc(String id) {
		String sql = "delete from T_CO_DEVICE_FILECTRL where ID = ?";
		ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {id});
	}
}
