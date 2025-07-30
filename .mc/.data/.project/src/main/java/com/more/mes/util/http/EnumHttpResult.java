package com.more.mes.util.http;

public enum EnumHttpResult {

	HTTP_SUCCESS("1", "全部更新成功"),

	HTTP_FAIL("2", "FALSE: 更新失败"),

	HTTP_HALF("3", "更新一半");

	String code;

	String value;

	private EnumHttpResult(String code, String value) {
		this.code = code;
		this.value = value;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}
