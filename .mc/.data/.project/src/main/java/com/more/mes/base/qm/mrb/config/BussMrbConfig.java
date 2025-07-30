package com.more.mes.base.qm.mrb.config;

import java.util.List;
import java.util.Map;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
/**
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:08:05
 * @description
 */
public class BussMrbConfig {
	/**
	 * 
	 * @Title: isExistAddMRBConfig 
	 * @author cgc
	 * @date 2022年11月1日下午1:33:04  
	 * @Description: 新增MRB生成配置唯一性校验
	 */
	public static void isExistAddMrbConfig(String addType, String abcType, String itemCode, String itemGenre,
			String dataAuth) {      
		String sql = " select  COUNT(1)  FROM  T_QM_MRB_ITEM where ADD_TYPE = ? AND DATA_AUTH = ? ";
		if(!StrKit.isBlank(abcType)) {
			sql += "AND ABC_TYPE = ? ";  
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, abcType);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("MRB自动生成配置已存在", "default_module"));
			}
		}else if(!StrKit.isBlank(itemCode)) {
			sql += "AND ITEM_CODE_ID = ? ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, itemCode);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("MRB自动生成配置已存在", "default_module"));
			}
		}else if(!StrKit.isBlank(itemGenre)) {	
			sql += "AND ITEM_GENRE = ? ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, itemGenre);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("MRB自动生成配置已存在", "default_module"));
			}
		}
	}
	
	/**
	 * 
	 * @Title: isExistEditMRBConfig 
	 * @author cgc
	 * @date 2022年11月1日下午1:33:37
	 * @Description:修改MRB生成配置唯一性校验
	 */
	public static void isExistEditMrbConfig(String addType, String abcType, String itemCode, String itemGenre,
			String dataAuth, String id) {
		String sql = " select  COUNT(1)  FROM  T_QM_MRB_ITEM where ADD_TYPE = ? AND DATA_AUTH = ? AND ID != ?";
		if(!StrKit.isBlank(abcType)) {
			sql += "AND ABC_TYPE = ? ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, id, abcType);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("MRB自动生成配置已存在", "default_module"));
			}
		}else if(!StrKit.isBlank(itemCode)) {
			sql += "AND ITEM_CODE_ID = ? ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, id, itemCode);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("MRB自动生成配置已存在", "default_module"));
			}
		}else if(!StrKit.isBlank(itemGenre)) {	
			sql += "AND ITEM_GENRE = ? ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, id, itemGenre);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("MRB自动生成配置已存在", "default_module"));
			}
		}
	}

	/**
     * @Description: 校验数据是否存在在mrb生成配置中
     * @Param: itemCode 物料料号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2020-8-28 wzy 创建方法
     */
	public static int selMrbInfoByItemCode(String itemCode, String dataAuth) {
		String sql=" SELECT COUNT(1) FROM T_QM_MRB_ITEM "
				+ " WHERE (ITEM_CODE_ID=? OR  ABC_TYPE=( "
				+ " SELECT T.ABC_TYPE FROM T_CO_ITEM_EXTEND T "
				+ " WHERE T.ITEM_ID=? AND T.DATA_AUTH=? "
				+ " ) OR ITEM_GENRE = ( "
				+ " SELECT T.ITEM_GENRE FROM T_CO_ITEM_EXTEND T "
				+ " WHERE T.ITEM_ID=? AND T.DATA_AUTH=? ) ) "
				+ " AND STATUS='1'  AND DATA_AUTH=? ";
		
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] {itemCode,itemCode,dataAuth,itemCode ,dataAuth,dataAuth});
			
		return count;
	}

	/**
	 * 
	 * @Title: getAuditUser 
	 * @author cgc
	 * @date 2022年11月15日下午3:01:07
	 * @Description:获取默认评审人员
	 */
	public static List<Map<String, Object>> getAuditUser(String dataAuth) {
		
		String sql = "SELECT DEPT_ID,USER_ID,ID FROM T_QM_MRB_AUDIT_USER WHERE DATA_AUTH = ?";
	
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {dataAuth });

		return MapKeyToUpperCase.upperCaseMapList(list); 
	}
}
