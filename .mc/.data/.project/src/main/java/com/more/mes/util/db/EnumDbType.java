package com.more.mes.util.db;


public enum EnumDbType {
	
	PG_DB_TYPE("pg", "pg数据库"),
	
	ORACLE_DB_TYPE("oracle","oracle数据库");
	
	private String dbType;
	
	private String dbValue;
	
	private EnumDbType(String _dbType,String _dbValue) {
		this.dbType = _dbType;
		this.dbValue = _dbValue;
	}
	 
	public String getDbType() {
	
		return dbType;
	}
	
	public String getDbValue() {
		
		return dbValue;
	}

}
