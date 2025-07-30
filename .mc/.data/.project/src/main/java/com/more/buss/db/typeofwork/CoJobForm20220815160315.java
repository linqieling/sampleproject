package com.more.buss.db.typeofwork;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.buss.db.typeofwork.CoJob;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：工种信息模型
* @author htz
* 2022-12-28
*/
@Table("T_CO_JOB")
public class CoJobForm20220815160315  extends CoJob   {

	/**
	* NAME2
	*/
	@BussVirtualColumn(alias = "NAME2")
	@JsonProperty("name2")
	private java.lang.Object name2;
	/**
	* NAME
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private java.lang.Object name;

	public java.lang.Object getName2() {
		return this.name2;
	}

	public void setName2(java.lang.Object name2) {
		this.name2 = name2;
	}

	public java.lang.Object getName() {
		return this.name;
	}

	public void setName(java.lang.Object name) {
		this.name = name;
	}


}