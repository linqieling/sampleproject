package com.more.buss.db.barcodeconfigura;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;

import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.buss.db.barcodeconfigura.CoSnConfigure;

/**
* 描述：条码生成配置模型
* @author luoqinghan
* 2022-11-02
*/
@Table("T_CO_SN_CONFIGURE")
public class CoSnConfigureForm20220914093538  extends CoSnConfigure   {

	/**
	* deptName
	*/
	@BussVirtualColumn(alias = "deptName")
	@JsonProperty("deptname")
	private java.lang.Object deptname;

	public java.lang.Object getDeptname() {
		return this.deptname;
	}

	public void setDeptname(java.lang.Object deptname) {
		this.deptname = deptname;
	}


}