package com.more.mes.base.basic.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年9月19日 下午3:52:09
 */
public class SelectorDataSourceVo {

	@Column(name = "VALUE")
	@JsonProperty("value")
	private String value;

	@Column(name = "LABEL")
	@JsonProperty("label")
	private String label;

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

}

