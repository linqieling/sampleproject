package moredev.common.cls.command;

import java.sql.Types;

public class OracleTypeConvert implements ITypeConvert {
	public OracleTypeConvert() {
	}

	/**
	 * oracle字段类型转java类型
	 *
	 * @param fieldType oracle字段类型
	 * @return
	 */
	public int sqlTypeConvert(String fieldType) {
		String t = fieldType.toLowerCase();
		if (t.equals("char")) {
			return Types.CHAR;
		} else if (t.contains("blob")) {
			return Types.BLOB;
		} else if (t.contains("clob")) {
			return Types.CLOB;
		} else if (t.contains("date")) {
			return Types.DATE;
		} else if (t.contains("number")) {
			return Types.DECIMAL;
		} else if (t.contains("long") || t.contains("raw")) {
			return Types.VARBINARY;
		} else if (t.contains("nclob") || t.contains("nvarchar2")) {
			return Types.OTHER;
		} else if (t.contains("smallint")) {
			return Types.SMALLINT;
		} else if (t.contains("timestamp")) {
			return Types.TIMESTAMP;
		} else {
			return Types.VARCHAR;
		}
	}
}
