package com.more.mes.base.supplier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.DBUtil;

/**
 * @Title 供应商信息共用类
 * @Description 对供应商信息表进行操作，增删改查
 * @ClassName BussSupplier
 * @Author twq
 * @ChangeLog: 2022-8-16 twq 创建类
 * 
 */
public class BussSupplier {
	private static final Logger log = LoggerFactory.getLogger(BussSupplier.class);

	/**
	 * 根据组织机构与供应商编号获取供应商信息
	 * 
	 * @param supplierCode 供应商编号
	 * @param dataAuth     组织机构
	 * @return
	 */
	public static Map<String, Object> getSupplier(String supplierCode, String dataAuth) {
		String sql = " SELECT  ID FROM  T_CO_SUPPLIER WHERE SUPPLIER_CODE =? AND DATA_AUTH= ? ";
		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql,
				new Object[] { supplierCode, dataAuth });
		return map;
	}

	public static void saveSupplierInfo(UserPrincipal userPrincipal, CoSupplier coSupplier)
			throws JsonProcessingException {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String dataAuth = userPrincipal.getDataAuth();
		CoSupplier supplier = daoSupport.insert(coSupplier);
	}
	
	/**
	 * 
	 * @ClassName: 供应商接口保存信息
	 * @Description: 供应商接口保存信息
	 * @author wzy
	 * @date 2022-11-03 
	 */
	public Map<String, Object> saveSupplierInfoByInterface(List<CoSupplier> supplierList) {
		Map<String, Object> resMap = new HashMap<String, Object>();
		List<Object> resList = new ArrayList<Object>();
		int count=0;
		Map<String, Object> supplierMap;
		try {
			String userId = "";
			for (CoSupplier  coSupplier: supplierList) {
				try {
					if (StrKit.isBlank(coSupplier.getSupplierCode())) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行供应商编码为空","default_module",++count));
						continue;
					}
					if (StrKit.isBlank(coSupplier.getSupplierName())) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行供应商名称为空","default_module",++count));
						continue;
					}
					if (StrKit.isBlank(coSupplier.getDataAuth())) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行组织机构为空","default_module",++count));
						continue;
					}
					userId = StrKit.isBlank(coSupplier.getCreateUser())?coSupplier.getEditUser():coSupplier.getCreateUser();
					if (StrKit.isBlank(userId)) {
						userId =DBUtil.getErpUser(coSupplier.getDataAuth(), coSupplier.getDeptId());
					}
					supplierMap = this.getSupplier(coSupplier.getSupplierCode(), coSupplier.getDataAuth());
					if (null!=supplierMap && !supplierMap.isEmpty()) {
						coSupplier.setId(StrKit.toString(supplierMap.get("ID")));
						coSupplier.setEditTime(DateKit.currentTime());
						coSupplier.setEditUser(userId);
						ServiceFacade.getDaoSupport().update(coSupplier);
					}else {
						coSupplier.setId(IdKit.simpleUUID());
						coSupplier.setCreateTime(DateKit.currentTime());
						coSupplier.setCreateUser(userId);
						ServiceFacade.getDaoSupport().insert(coSupplier);
					}
					resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行更新成功","default_module",++count));
				} catch (Exception e) {
					// TODO: handle exception
					resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行更新失败","default_module",++count));
				}
				
			}	
			resMap.put("type", "1");
			resMap.put("msg", resList);
		} catch (Exception e) {
			// TODO: handle exception
			resMap.put("type", "2");
			resMap.put("msg", ServiceFacade.getMessageSource().getProText("FALSE: 更新失败", "default_module"));
		}
		return resMap;
	}
	
	public List<CoSupplier> getSupplierInfo(String lastTime){
		String sql = "SELECT *\r\n" + 
				"  FROM T_CO_SUPPLIER \r\n";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> tempSupplierInfoMap = new ArrayList<Map<String, Object>>();
		if(StringUtils.isNotBlank(lastTime)) {
			String dbType = daoSupport.getDbType().getName();
			if("pg".equals(dbType)) {
				sql += " WHERE (CREATE_TIME::TIMESTAMP > TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss') AND EDIT_TIME IS NULL)\r\n" + 
						"    OR (EDIT_TIME ::TIMESTAMP> TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			}else {
				sql += " WHERE (CREATE_TIME > TO_DATE(?,'yyyy/mm/dd hh24:mi:ss') AND EDIT_TIME IS NULL)\r\n" + 
						"    OR (EDIT_TIME > TO_DATE(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			}
			return daoSupport.queryForBeanList(sql,new Object[]{lastTime,lastTime},CoSupplier.class);
		}else {
			return daoSupport.queryForBeanList(sql,CoSupplier.class);
		}
	}
}
