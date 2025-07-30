package com.more.mes.base.qm.mrb.reviewer;

import java.util.List;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;


import moredev.defaultmodule.mrbitem.model.entity.QmMrbAuditUser;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:55:14
 * @description
 */
public class BussReviewer {

	
	/**
	 * 
	 * @Title: addMrbAuditUser 
	 * @author cgc
	 * @date 2022年11月1日下午3:49:13
	 * @Description: 保存默认评审人员列表
	 */
	public static void addMrbAuditUser(List<QmMrbAuditUser> mrbAuditUsers) {
		 ServiceFacade.getDaoSupport().insert(mrbAuditUsers.toArray());
	}
	
	/**
	 * 
	 * @Title: delMrbAuditUser 
	 * @author cgc
	 * @date 2022年11月1日下午3:49:13
	 * @Description: 清除默认评审人员列表
	 */
	public static void delMrbAuditUser(String dataAuth) {
		String selectSql = "DELETE FROM T_QM_MRB_AUDIT_USER T WHERE T.DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL( selectSql , dataAuth);
	}
	
	/**
	 * 
	 * @Title: queryAllQmMrbAuditUser 
	 * @author cgc
	 * @date 2022年11月1日下午4:49:51
	 * @Description:查询默认审核人列表
	 */
	public static List<QmMrbAuditUser> queryAllQmMrbAuditUser(String dataAuth) {		
	    String selectSql = "SELECT * FROM T_QM_MRB_AUDIT_USER T WHERE T.DATA_AUTH = ? " ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<QmMrbAuditUser> qmMrbAuditUsers = daoSupport.queryForBeanList(selectSql, new Object[] { dataAuth } , QmMrbAuditUser.class);
		return qmMrbAuditUsers;
	}
}
