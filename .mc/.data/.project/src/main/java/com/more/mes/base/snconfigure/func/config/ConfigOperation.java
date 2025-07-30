package com.more.mes.base.snconfigure.func.config;

import com.more.buss.db.barcodeconfigura.CoSnConfigure;
import com.more.fw.api.orm.DaoSupport;
import com.more.mes.base.snconfigure.vo.BarcodeConfigDetailVo;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class ConfigOperation {
 
	/**
	 * 存储支持
	 */
	private DaoSupport daoSupport;

	public ConfigOperation(DaoSupport daoSupport) {
		this.daoSupport = daoSupport;
	}

	/**
	 * 校验条码配置编码是否重复
	 * 
	 * @param configureCode 需要校验的权限编码
	 * @return
	 */
	public boolean validConfigCodeRepeat(String configureCode, String dataAuth) {
		String sql = "SELECT COUNT(1) FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_CODE = ? AND T.DATA_AUTH = ? ";
		int queryForInt = daoSupport.queryForInt(sql, new Object[] { configureCode, dataAuth });
		return queryForInt < 1;
	}

	/**
	 * 校验修改的条码配置编码是否重复
	 * 
	 * @param id            当前修改的配置ID
	 * @param configureCode 当前需要校验的配置编码
	 * @return
	 */
	public boolean validConfigCodeRepeat(String id, String configureCode, String dataAuth) {
		String sql = "SELECT COUNT(1) FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_CODE = ? AND T.ID != ? AND T.DATA_AUTH = ? ";
		int queryForInt = daoSupport.queryForInt(sql, new Object[] { configureCode, id, dataAuth });
		return queryForInt < 1;
	}

	/**
	 * 校验条码配置名称是否重复
	 * 
	 * @param configureCode 需要校验的权限名称
	 * @return
	 */
	public boolean validConfigNameRepeat(String configureName, String dataAuth) {
		String sql = "SELECT COUNT(1) FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_NAME = ? AND T.DATA_AUTH = ? ";
		int queryForInt = daoSupport.queryForInt(sql, new Object[] { configureName, dataAuth });
		return queryForInt < 1;
	}

	/**
	 * 校验修改的条码配置编码是否重复
	 * 
	 * @param id            当前修改的配置ID
	 * @param configureCode 当前需要校验的配置名称
	 * @return
	 */
	public boolean validConfigNameRepeat(String id, String configureName, String dataAuth) {
		String sql = "SELECT COUNT(1) FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_NAME = ? AND T.ID != ? AND T.DATA_AUTH = ? ";
		int queryForInt = daoSupport.queryForInt(sql, new Object[] { configureName, id, dataAuth });
		return queryForInt < 1;
	}

	/**
	 * 校验条码配置是否有默认配置
	 * 
	 * @param configureType
	 * @param defaultFlag
	 * @return
	 */
	public boolean validHasConfigDefaultByType(String configureType, String defaultFlag, String dataAuth) {
		String sql = "SELECT COUNT(1) FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE = ? AND T.IS_DEFAULT = ? AND T.DATA_AUTH = ? ";
		int queryForInt = daoSupport.queryForInt(sql, new Object[] { configureType, defaultFlag, dataAuth });
		return queryForInt > 0;
	}

	/**
	 * 校验条码配置是否有
	 *
	 * @param id            需要忽略的ID
	 * @param configureType
	 * @param defaultFlag
	 * @return
	 */
	public boolean validHasConfigDefaultByType(String id, String configureType, String defaultFlag, String dataAuth) {
		String sql = "SELECT COUNT(1) FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE = ? AND T.IS_DEFAULT = ? AND T.ID != ? AND T.DATA_AUTH = ? ";
		int queryForInt = daoSupport.queryForInt(sql, new Object[] { configureType, defaultFlag, id, dataAuth });
		return queryForInt > 0;
	}

	/**
	 * 根据指定配置类型，获取条码配置默认配置
	 * 
	 * @param configureType
	 * @param defaultFlag
	 * @return
	 */
	public List<CoSnConfigure> getConfigDefaultByType(String configureType, String dataAuth) {
		String sql = "SELECT T.* FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE = ? AND T.IS_DEFAULT = 'Y' AND T.DATA_AUTH = ? ";
		List<CoSnConfigure> queryForInt = daoSupport.queryForBeanList(sql, new Object[] { configureType, dataAuth },
				CoSnConfigure.class);
		return queryForInt;
	}

	public CoSnConfigure getConfigureByType(String configureType, String configureId, boolean defaultFlag) {
		return null;
	}
	
	/**
	 * 获取指定条码配置下所有的配置明细信息
	 * 
	 * @param dataId   条码配置主键ID
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<BarcodeConfigDetailVo> getConfigDetailList(String dataId, String dataAuth) {
//		String sql = "SELECT T.* FROM T_CO_SN_CONFIGURE_DETAIL T WHERE T.CONFIGURE_ID = ? AND T.DATA_AUTH = ? ";
//		sql += "ORDER BY T.CONFIGURE_SEQ";
		//去除组织机构过滤
		String sql = "SELECT T.* FROM T_CO_SN_CONFIGURE_DETAIL T WHERE T.CONFIGURE_ID = ? ORDER BY T.CONFIGURE_SEQ";
		List<BarcodeConfigDetailVo> queryForBeanList = daoSupport.queryForBeanList(sql,
				new Object[] { dataId}, BarcodeConfigDetailVo.class);
		return queryForBeanList;
	}
	/**
	 * 根据类型检查指定的配置是否有被引用到
	 * 
	 * @param type     业务类型 1：T_WMS_DOC_TYPE 2：T_WMS_DISPATCH_TYPE
	 *                 3：T_CO_ASSISTANTTOOL
	 * @param idList   指定的配置ID
	 * @param dataAuth 组织机构
	 * @return true: 有引用关联 false: 无引用关联
	 */
	public boolean configHasReferenceByType(String type, List<String> idList, String dataAuth) {
		return false;
//		String existSql = "";
//		if (Objects.deepEquals("1", type)) {
//			existSql = "SELECT T.ID FROM T_WMS_DOC_TYPE T WHERE T.DOC_SN_RULE=? AND T.DATA_AUTH=? ";
//		} else if (Objects.deepEquals("2", type)) {
//			existSql = "SELECT T.ID FROM T_WMS_DISPATCH_TYPE T WHERE T.CREATE_RULE=?  AND T.DATA_AUTH=? ";
//		} else {
//			existSql = "SELECT T.ID FROM T_CO_ASSISTANTTOOL T WHERE T.CREATE_RULE=?  AND T.DATA_AUTH=? ";
//		}
//		List<Map<String, Object>> queryForMapListMsRowMapper = daoSupport.queryForMapListMsRowMapper(existSql, null);
//		return !CollectionUtils.isEmpty(queryForMapListMsRowMapper);
	}
	
	/**
	 * 批量删除条码配置信息
	 * 
	 * @param idList   需要删除的配置信息ID集合
	 * @param dataAuth 组织机构
	 * @return
	 */
	public boolean delConfigByBatch(List<String> idList, String dataAuth) throws Exception {
		if (CollectionUtils.isEmpty(idList)) {
			throw new Exception("删除条码配置信息失败，未指定配置ID");
		}
		String join = StringUtils.join(idList, "','");
		String sql = "DELETE FROM T_CO_SN_CONFIGURE T WHERE T.ID IN ('" + join + "') AND T.DATA_AUTH = ?";
		daoSupport.executeSQL(sql, new Object[] { dataAuth });
		return true;
	}

	/**
	 * 批量删除条码配置明细信息
	 * 
	 * @param idList   需要删除的条码配置ID集合
	 * @param dataAuth 组织机构
	 * @return
	 */
	public boolean delConfigDetailByBatch(List<String> idList, String dataAuth) throws Exception {
		if (CollectionUtils.isEmpty(idList)) {
			throw new Exception("删除条码配置明细信息失败，未指定配置ID");
		}
		String join = StringUtils.join(idList, "','");
		String sql = "DELETE FROM T_CO_SN_CONFIGURE_DETAIL T WHERE T.CONFIGURE_ID IN ('" + join
				+ "') AND T.DATA_AUTH = ?";
		daoSupport.executeSQL(sql, new Object[] { dataAuth });
		return true;
	}

} 
