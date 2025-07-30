package moredev.configinfo.peoplepermissions.dao;

import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * @ClassName: BussPermissions
 * @Description: 人员权限管理dao
 * @author wangxiang
 * @date 2023-01-11 16:14:49
 */
public class BussPermissions {
	
	
	/**
	 * 
	 * @MethodName: permissionIsExistsByUserId
	 * @Description: 判断人员是否存在配置
	 * @author wangxiang
	 * @param userId
	 * @param dataAuth 
	 * @return boolean
	 * @date 2023-01-11 16:16:55
	 */
	public static boolean permissionIsExistsByUserId(String userId, String dataAuth) {
		
		int n =  ServiceFacade.getDaoSupport().queryForInt(" select count(1) from T_CO_USER_COMPETENCE where user_id  = ? AND DATA_AUTH = ?",new Object[] {userId, dataAuth});
		
		if(n > 0) {
			return true;
		}else {
			return false;
		}
	}

}
