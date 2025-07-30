package moredev.common.cls.command;

import java.sql.Types;

public class MySqlTypeConvert implements ITypeConvert {
	public MySqlTypeConvert() {
	}

	/**
	 * mysql字段类型转java类型
	 *
	 * @param fieldType mysql字段类型
	 * @return
	 */
	public int sqlTypeConvert(String fieldType) {
		String t = fieldType.toLowerCase();
		if (t.contains("bigint")) {
			return Types.BIGINT;
		} else if (t.contains("tinyblob")) {
			return Types.BINARY;
		} else if (t.contains("bit")) {
			return Types.BIT;
		} else if (t.contains("date") || t.contains("year")) {
			return Types.DATE;
		} else if (t.contains("enum") || t.contains("set") || t.contains("char")) {
			return Types.CHAR;
		} else if (t.contains("double") || t.contains("real")) {
			return Types.DOUBLE;
		} else if (t.contains("mediumint") || t.contains("int")) {
			return Types.INTEGER;
		} else if (t.contains("blob")) {
			return Types.BLOB;
		} else if (t.contains("smallint")) {
			return Types.SMALLINT;
		} else if (t.contains("timestamp") || t.contains("datetime")) {
			return Types.TIMESTAMP;
		} else if (t.contains("tinyint")) {
			return Types.TINYINT;
		} else if (t.contains("varbinary") || t.contains("binary")) {
			return Types.VARBINARY;
		} else {
			return Types.VARCHAR;
		}
	}
}
