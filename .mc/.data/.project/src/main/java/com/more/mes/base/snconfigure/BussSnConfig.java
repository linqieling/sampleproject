package com.more.mes.base.snconfigure;

import java.util.HashMap;
import java.util.List;
import java.util.Map;



import com.more.buss.db.barcodeconfigura.CoSnConfigure;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Title 条码生成配置公用类
 * @Description 条码生成配置公用类
 * @ClassName BussSnConfig
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-16 wzy 创建类 
 */
public class BussSnConfig {

	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	/**
	 * 配置编码是否重复
	 * @param dataAuth 组织机构
	 * @param DecimalDigits 进制数
	 * @return int
	 */
	public static List<CoSnConfigure> getConfigure(String conCode, String conName, String conType, String dataAuth
			, String id) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = " SELECT ID FROM T_CO_SN_CONFIGURE "
				+ " WHERE DATA_AUTH = ? ";
		if (StrKit.isNotBlank(conName)) {
			sql+=" AND CONFIGURE_NAME =:conName ";
			map.put("conName", conName);
		}
		if (StrKit.isNotBlank(conCode)) {
			sql+=" AND CONFIGURE_CODE =:conCode ";
			map.put("conCode", conCode);
		}
		if (StrKit.isNotBlank(conType)) {
			sql+=" AND CONFIGURE_TYPE =:conType  AND IS_DEFAULT='Y'";
			map.put("conType", conType);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql+=" AND DATA_AUTH =:dataAuth ";
			map.put("dataAuth", dataAuth);
		}
		if (StrKit.isNotBlank(id)) {
			sql+=" AND id <>:id ";
			map.put("id", id);
		}
		return daoSupport.queryForBeanList(sql, map, CoSnConfigure.class);
	}
	
	/**
	 * @Description: 根据类型获取条码生成变量数据
	 * @param type
	 * @return List 获取数据
	 * @Author: wzy
	 * @ChangeLog: 2022-9-16 wzy 创建方法
	 */
	public static List<Map<String, Object>> getBarcodeVariables(int type,String dataAuth) {
		String itemValSql;
		itemValSql = "SELECT T.ID AS CODE,T.VARIABLE_NAME VAL FROM T_CO_BARCODE_VARIABLES T ";
		if (type == 1) {
			itemValSql += " WHERE T.BARCODE_TYPE = '1' ";
		} else {
			itemValSql += " WHERE T.BARCODE_TYPE <> '1' ";
		}
		itemValSql+="AND T.DATA_AUTH= ?";
		List<Map<String, Object>> itemValList = daoSupport.queryForMapList(itemValSql,new Object[] { dataAuth });

		return itemValList;

	}
	
	/**
	 * @Description: 获取存储
	 * @param configureVal
	 * @return List 获取数据
	 * @Author: wzy
	 * @ChangeLog: 2022-9-16 wzy 创建方法
	 */
	public static List<Map<String, Object>> getUserSource(String configureVal) {
		String sql = "select * from USER_SOURCE t where t.name=? ";
		List<Map<String, Object>> tempList = daoSupport.queryForMapList(sql, new Object[] { configureVal });

		return tempList;

	}
	
}
