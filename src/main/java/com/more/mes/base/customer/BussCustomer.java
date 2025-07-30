package com.more.mes.base.customer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.supcusinfo.CoCustomer;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.DBUtil;

/**
 * 
 * @ClassName: BussCustomer
 * @Description: 客户信息数据操作类
 * @author wangxiang
 * @date 2022-08-16 03:55:06
 */
public class BussCustomer {
	
//	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	/**
	 * 
	 * @MethodName: isExistCode
	 * @Description: 客户编号是否存在性判断
	 * @author wangxiang
	 * @param custCode  客户编号
	 * @param dataAuth	组织机构
	 * @return boolean	存在返回true,不存在false
	 * @date 2022-08-16 04:09:06
	 */
	public boolean isExistCode(String custCode,String dataAuth) {
		int n = ServiceFacade.getDaoSupport().queryForInt("SELECT COUNT(1) FROM T_CO_CUSTOMER WHERE DATA_AUTH = ? AND CUST_CODE =?", dataAuth,custCode);
		if(n == 0 ) {
			return false;
		}else {
			return true;
		}
	}
	
	/**
	 * 
	 * @MethodName: isExistCode
	 * @Description: 客户编号是否存在性判断
	 * @author wzy
	 * @param custCode  客户编号
	 * @param dataAuth	组织机构
	 * @return boolean	存在返回true,不存在false
	 * @date 2022-08-16 04:09:06
	 */
	public CoCustomer getCustInfo(String custCode,String dataAuth) {
		return ServiceFacade.getDaoSupport().queryForBean("SELECT ID FROM T_CO_CUSTOMER WHERE DATA_AUTH = ? AND CUST_CODE =?", new Object[] {dataAuth,custCode},CoCustomer.class);
		
	}
	
	/**
	 * 
	 * @ClassName: 客户接口保存信息
	 * @Description: 客户接口保存信息
	 * @author wzy
	 * @date 2022-11-07 
	 */
	public Map<String, Object> saveCustInfoByInterface(List<CoCustomer> custList) {
		Map<String, Object> resMap = new HashMap<String, Object>();
		List<Object> resList = new ArrayList<Object>();
		CoCustomer customer;
		int count=0;
		Map<String, Object> supplierMap;
		try {
			String userId = "";
			for (CoCustomer coCustomer : custList) {
				try {
					if (StrKit.isBlank(coCustomer.getCustCode())) { 
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行客户编码为空","default_module",++count));
						continue;
					}
					if (StrKit.isBlank(coCustomer.getCustomer())) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行客户名称为空","default_module",++count));
						continue;
					}
					if (StrKit.isBlank(coCustomer.getDataAuth())) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行组织机构为空","default_module",++count));
						continue;
					}
					
					userId = StrKit.isBlank(coCustomer.getCreateUser())?coCustomer.getEditUser():coCustomer.getCreateUser();
					if (StrKit.isBlank(userId)) {
						userId =DBUtil.getErpUser(coCustomer.getDataAuth(), coCustomer.getDeptId());
					}
					customer = this.getCustInfo(coCustomer.getCustCode(), coCustomer.getDataAuth());
					if (null!=customer) {
						coCustomer.setId(customer.getId());
						coCustomer.setEditUser(userId);
						coCustomer.setEditTime(DateKit.currentTime());
						ServiceFacade.getDaoSupport().update(coCustomer);
					}else {
						
						coCustomer.setCreateUser(userId);
						coCustomer.setId(IdKit.simpleUUID());
						coCustomer.setCreateTime(DateKit.currentTime());
						ServiceFacade.getDaoSupport().insert(coCustomer);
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
                           
}
