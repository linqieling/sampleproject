
package com.more.mes.util.db;

import com.more.fw.api.orm.DaoSupport;

public class PostOraDbOperationUtil{

	/**
	 * 查询指定表名是否在对应的数据库中
	 * 
	 * @param tableName    表名（小写）
	 * @param dataBaseName 指定模式
	 * @param daoSupport   操作数据库
	 * @return true: 存在 false：不存在
	 * @throws Exception
	 */
	public static boolean tableExistInDataBase(String tableName, String dataBaseName, DaoSupport daoSupport)
			throws Exception {

		String sql = "SELECT COUNT(*) FROM ALL_TABLES WHERE OWNER = UPPER(?) AND TABLE_NAME = UPPER(?) ";

		int queryForInt = daoSupport.queryForInt(sql,new Object[] { dataBaseName, tableName.toLowerCase() });
		if (queryForInt == 1) {
			return true;
		}
		return false;
	}
	/**
	 * 校验指定的列名是否在对应的表中存在
	 * 
	 * @param clomnName    列名
	 * @param tableName    表名
	 * @param dataBaseName 数据库名
	 * @param daoSupport   指定模式
	 * @return true: 存在 false：不存在
	 * @throws Exception
	 */
	public static boolean clomnNameExistInTable(String clomnName, String tableName, String dataBaseName,
			DaoSupport daoSupport) throws Exception {
		String sql = "SELECT COUNT(*) FROM ALL_TABLES WHERE OWNER = UPPER(?) AND TABLE_NAME = UPPER(?) AND COLUMN_NAME = ? ";

		int queryForInt = daoSupport.queryForInt(sql,
				new Object[] { dataBaseName, tableName.toLowerCase(), clomnName.toLowerCase(),clomnName.toLowerCase() });
		if (queryForInt == 1) {
			return true;
		}
		return false;
	}
}
