package com.more.mes.base.barcodeconfigura;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.barcodeconfigura.BarcodeVal;
import com.more.buss.db.barcodeconfigura.CoSnConfigureDetail;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

/**
 * @Title 条码变量公用类
 * @Description 条码变量公用类
 * @ClassName BussVariables
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-14 wzy 创建类
 */
public class BussVariables {
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 校验进制数是否重复
	 * 
	 * @param dataAuth      组织机构
	 * @param DecimalDigits 进制数
	 * @return int
	 */
	public int checkDecimalDigits(String dataAuth, BigDecimal DecimalDigits) {

		String sql = " SELECT COUNT(*) FROM T_CO_BARCODE_VARIABLES  WHERE DATA_AUTH = ? AND DECIMAL_DIGITS = ? ";

		//executeSQL();
		//List<Map<String,Object>> queryForMapList = daoSupport.queryForMapList(sql, new Object[] { dataAuth, DecimalDigits });
		int i = daoSupport.queryForInt(sql, new Object[] { dataAuth, DecimalDigits });
		
		return i;
	}
	
	/**
	 * 
	 * @Title: checkVariableName 
	 * @author cgc
	 * @date 2023年8月29日下午2:00:30
	 * @Description:判断变量名称是否重复
	 */
	public int checkVariableName(String dataAuth, String variableName) {

		String sql = " SELECT COUNT(*) FROM T_CO_BARCODE_VARIABLES  WHERE DATA_AUTH = ? AND VARIABLE_NAME = ? ";
		int i = daoSupport.queryForInt(sql, new Object[] { dataAuth, variableName });
		return i;
	}

	/**
	 * 校验进制数是否重复
	 * 
	 * @param dataAuth      组织机构
	 * @param DecimalDigits 进制数
	 * @param id            条码变量id
	 * @return int
	 */
	public int checkDecimalDigitsNoId(String dataAuth, BigDecimal DecimalDigits, String id) {
		String sql = " SELECT count(*) FROM T_CO_BARCODE_VARIABLES "
				+ " WHERE DATA_AUTH = ? AND DECIMAL_DIGITS = ? AND ID <> ? ";
		return daoSupport.queryForInt(sql, new Object[] { dataAuth, DecimalDigits, id });
		
	}

	/**
	 * 获取条码变量信息
	 * 
	 * @param dataAuth 组织机构
	 * @param userId   用户id
	 * @return list
	 */
	public List<Map<String, Object>> getVariablesInfo(String dataAuth, String userId) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = " SELECT T.ID,T.VARIABLE_NAME,T3.VALUE AS BARCODE_TYPE, "
				+ " T.DECIMAL_DIGITS,T.DATA_AUTH,T4.NAME AS DATA_AUTH_NAME, "
				+ " T.CREATE_TIME,T1.NAME AS CREATE_USER, " + " T.EDIT_TIME,T2.NAME AS EDIT_USER "
				+ " FROM T_CO_BARCODE_VARIABLES T " + " LEFT JOIN SY_USER T1 " + " ON T1.ID = T.CREATE_USER "
				+ " LEFT JOIN SY_USER T2 " + " ON T2.ID = T.EDIT_USER " + " LEFT JOIN SY_DICT_VAL T3 "
				+ " ON T3.DICT_CODE = 'VARIABLES_TYPE' " + " AND T3.CODE =T.BARCODE_TYPE " + " LEFT JOIN SY_DEPT T4 "
				+ " ON T4.ID = T.DATA_AUTH " + " WHERE 1=1 ";
		if (!StrKit.isBlank(dataAuth)) {
			sql += " AND T.DATA_AUTH=:dataAuth ";
			map.put("dataAuth", dataAuth);
		}
		return daoSupport.queryForMapList(sql, map);
	}

	/**
	 * 获取条码变量明细信息
	 * 
	 * @param bvId 条码变量ID
	 * @return list
	 */
	public List<BarcodeVal> getBarcodeValInfo(String bvId) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = " SELECT T.ID,T.DATA_AUTH,T.DISPLAY_VAL,T.ORIGINAL_VALUE,T.SEQ,T.BV_ID "
				+ " FROM T_CO_BARCODE_VAL T " + " WHERE 1=1 ";
		if (!StrKit.isBlank(bvId)) {
			sql += " AND T.bv_Id=:bvId ";
			map.put("bvId", bvId);
		}
		sql +=" ORDER BY T.SEQ";
		return daoSupport.queryForBeanList(sql, map, BarcodeVal.class);
	}

	/**
	 * 删除条码变量信息
	 * 
	 * @param bvId 条码变量ID
	 * @return list
	 */
	public void delVariablesInfo(String bvId) {
		String sql = " DELETE " + " FROM T_CO_BARCODE_VARIABLES T " + " WHERE ID = ? ";

		daoSupport.executeSQL(sql, new Object[] { bvId });
	}

	/**
	 * 删除条码变量明细信息
	 * 
	 * @param bvId 条码变量ID
	 * @return list
	 */
	public void delBarcodeValInfo(String bvId) {
		String sql = " DELETE " + " FROM T_CO_BARCODE_VAL T " + " WHERE BV_ID = ? ";
		daoSupport.executeSQL(sql, new Object[] { bvId });
	}

	public void hasUseInSnConfigure(String bvid) {
		IWrapper<CoSnConfigureDetail> qWrapper = WrapperBuilder.create(CoSnConfigureDetail.class);
		qWrapper.eq(CoSnConfigureDetail::getItemValue, bvid);
		long count = daoSupport.count(qWrapper);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("条码数据项已使用，不能删除", "default_module"));
		}
	}
}
