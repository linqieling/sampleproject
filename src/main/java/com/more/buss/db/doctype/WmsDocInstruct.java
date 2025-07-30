package com.more.buss.db.doctype;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_单据关联指令信息模型
* @author chs
* 2023-04-06
*/
@BussVirtualTable
@DataVersion
public class WmsDocInstruct   {

	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 指令集编码
	*/
	@BussVirtualColumn(alias = "TCS_CODE")
	@JsonProperty("tcsCode")
	private String tcsCode;
	/**
	* 指令集名称
	*/
	@BussVirtualColumn(alias = "TCS_NAME")
	@JsonProperty("tcsName")
	private String tcsName;
	/**
	* 指令编码
	*/
	@BussVirtualColumn(alias = "TCL_CODE")
	@JsonProperty("tclCode")
	private String tclCode;
	/**
	* 指令名称
	*/
	@BussVirtualColumn(alias = "TCL_NAME")
	@JsonProperty("tclName")
	private String tclName;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getTcsCode() {
		return this.tcsCode;
	}

	public void setTcsCode(String tcsCode) {
		this.tcsCode = tcsCode;
	}

	public String getTcsName() {
		return this.tcsName;
	}

	public void setTcsName(String tcsName) {
		this.tcsName = tcsName;
	}

	public String getTclCode() {
		return this.tclCode;
	}

	public void setTclCode(String tclCode) {
		this.tclCode = tclCode;
	}

	public String getTclName() {
		return this.tclName;
	}

	public void setTclName(String tclName) {
		this.tclName = tclName;
	}


}