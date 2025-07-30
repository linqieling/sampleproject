package moredev.configinfo.mobilefactory.moudleconfig.dao;

import java.util.List;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.mobilefactory.approle.model.entity.AppRole;
import moredev.configinfo.mobilefactory.appuser.model.entity.AppUser;
import moredev.configinfo.mobilefactory.moudleconfig.model.entity.AppMoudle;
/**
 * 
 * @author 作者 : yhp
 * @version 创建时间：2022年11月15日 下午3:55:14
 * @description
 */
public class AppMoudleDao {

	
	/**
	 * 
	 * @Title: 批量插入
	 */
	public static void batchInsertMrbAuditUser(List<AppMoudle> appMoudles) {
		 ServiceFacade.getDaoSupport().insert(appMoudles.toArray());
	}
	
	/**
	 * 
	 * @Title: delAppMoudle 
	 * @author yhp
	 * @date 2022年11月1日下午3:49:13
	 * @Description: 删除
	 */
	public static void delAppMoudle(String dataAuth,String id ) {
		String selectSql = "DELETE FROM T_APP_MOUDLE T WHERE T.DATA_AUTH = ?  and t.id = ? ";
		ServiceFacade.getDaoSupport().executeSQL( selectSql , dataAuth,id);
	}
	
	/**
	 * 
	 * @Title: 查询列表
	 */
	public static List<AppMoudle> queryAllAppMoudles(String dataAuth) {		
	    String selectSql = "SELECT * FROM T_APP_MOUDLE T WHERE T.DATA_AUTH = ? " ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<AppMoudle> appMoudles = daoSupport.queryForBeanList(selectSql, new Object[] { dataAuth } , AppMoudle.class);
		return appMoudles;
	}
	/**  
	* @Title: 是否已关联角色 
	*/ 
	public static void isRelateion(String tasMoudleId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		// 构造条件
		IWrapper<AppRole> wp = WrapperBuilder.create(AppRole.class);
		wp.eq(AppRole::getTarMoudleId, tasMoudleId);
		AppRole appRole = daoSupport.queryForBean(wp);
		if (null != appRole ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("当前功能已关联角色，不可删除", "config_info"));
		}
	}
	
	/**  
	* @Title: 删除关联数据 
	*/ 
	public static void deleteRelateion(String tasMoudleId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		// 构造条件
		IWrapper<AppUser> wp = WrapperBuilder.create(AppUser.class);
		wp.eq(AppUser::getTauMoudleId, tasMoudleId);
		daoSupport.delete(wp);
		
		IWrapper<AppRole> wp1 = WrapperBuilder.create(AppRole.class);
		wp1.eq(AppRole::getTarMenuId, tasMoudleId);
		daoSupport.delete(wp1);
	}
}
