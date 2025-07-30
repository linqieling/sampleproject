package moredev.common.cls.command;

import java.sql.Types;

public class PostgreSqlTypeConvert implements ITypeConvert {
	public PostgreSqlTypeConvert() {
	}

	public int sqlTypeConvert(String fieldType) {
		String t = fieldType.toLowerCase();
		if (t.contains("date")) {
			return Types.DATE;
		} else if (t.contains("timestamp with timezone")) {
			return Types.TIMESTAMP_WITH_TIMEZONE;
		} else if (t.contains("int2") || t.contains("int4")) {
			return Types.INTEGER;
		} else if (t.contains("int")) {
			return Types.BIGINT;
		} else if (t.contains("numeric")) {
			return Types.NUMERIC;
		} else if (t.contains("bool")) {
			return Types.BOOLEAN;
		} else if (t.contains("float4")) {
			return Types.FLOAT;
		} else if (t.contains("float8")) {
			return Types.DOUBLE;
		} else {
			return Types.VARCHAR;
		}
	}
}