package com.more.buss.db.materialinfo;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：产品BOM信息主表模型
* @author wx
* 2022-08-22
*/
@Table("T_CO_BOM")
public class CoBom160741  extends CoBom   {

	/**
	* CREATENAME
	*/
	@BussVirtualColumn(alias = "CREATENAME")
	@JsonProperty("createname")
	private java.lang.Object createname;
	/**
	* EDITNAME
	*/
	@BussVirtualColumn(alias = "EDITNAME")
	@JsonProperty("editname")
	private java.lang.Object editname;
	/**
	* deptname
	*/
	@BussVirtualColumn(alias = "deptname")
	@JsonProperty("deptname")
	private java.lang.Object deptname;

	public java.lang.Object getCreatename() {
		return this.createname;
	}

	public void setCreatename(java.lang.Object createname) {
		this.createname = createname;
	}

	public java.lang.Object getEditname() {
		return this.editname;
	}

	public void setEditname(java.lang.Object editname) {
		this.editname = editname;
	}

	public java.lang.Object getDeptname() {
		return this.deptname;
	}

	public void setDeptname(java.lang.Object deptname) {
		this.deptname = deptname;
	}


}