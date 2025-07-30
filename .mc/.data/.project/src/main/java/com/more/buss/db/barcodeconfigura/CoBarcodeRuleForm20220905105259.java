package com.more.buss.db.barcodeconfigura;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.buss.db.barcodeconfigura.CoBarcodeRule;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：条码规则模型
* @author luoqinghan
* 2022-12-06
*/
@Table("T_CO_BARCODE_RULE")
public class CoBarcodeRuleForm20220905105259  extends CoBarcodeRule   {

	/**
	* name3
	*/
	@BussVirtualColumn(alias = "name3")
	@JsonProperty("name3")
	private java.lang.Object name3;
	/**
	* NAME
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private java.lang.Object name;

	public java.lang.Object getName3() {
		return this.name3;
	}

	public void setName3(java.lang.Object name3) {
		this.name3 = name3;
	}

	public java.lang.Object getName() {
		return this.name;
	}

	public void setName(java.lang.Object name) {
		this.name = name;
	}


}