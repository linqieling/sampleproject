package moredev.systemmodel.datacollection.enumeration;

public enum EnumCollectionType {

	INIT_WORK("initWrokstation", "初始化工作中心"),

	INPUT_STRING("inputString", "输入值"),

	INIT_DOC_INFO("initDocInfo", "初始化单据信息"),

	INIT_DOC_NO("initDocNo", "初始化单据"),

	ADD_SYS_PARAM("addSysParam", "添加参数");

	private String type; 
 
	private String value;

	private EnumCollectionType(String _type, String _value) {
		this.type = _type;
		this.value = _value;
	}

	public String getType() {

		return type;
	}

	public String getValue() {

		return value;
	}
}
