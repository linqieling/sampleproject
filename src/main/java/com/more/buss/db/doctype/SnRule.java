package com.more.buss.db.doctype;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：单据类型生成规则模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class SnRule   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构值
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 配置代码
	*/
	@BussVirtualColumn(alias = "CONFIGURE_CODE")
	@JsonProperty("configureCode")
	private String configureCode;
	/**
	* 配置名称
	*/
	@BussVirtualColumn(alias = "CONFIGURE_NAME")
	@JsonProperty("configureName")
	private String configureName;
	/**
	* 配置类型值
	*/
	@BussVirtualColumn(alias = "CONFIGURE_TYPE")
	@JsonProperty("configureType")
	private String configureType;
	/**
	* 配置类型
	*/
	@BussVirtualColumn(alias = "CONFIGURE_TYPE_NAME")
	@JsonProperty("configureTypeName")
	private String configureTypeName;
	/**
	* 是否默认
	*/
	@BussVirtualColumn(alias = "IS_DEFAULT")
	@JsonProperty("isDefault")
	private String isDefault;
	/**
	* 备注
	*/
	@BussVirtualColumn(alias = "MEMO")
	@JsonProperty("memo")
	private String memo;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getConfigureCode() {
		return this.configureCode;
	}

	public void setConfigureCode(String configureCode) {
		this.configureCode = configureCode;
	}

	public String getConfigureName() {
		return this.configureName;
	}

	public void setConfigureName(String configureName) {
		this.configureName = configureName;
	}

	public String getConfigureType() {
		return this.configureType;
	}

	public void setConfigureType(String configureType) {
		this.configureType = configureType;
	}

	public String getConfigureTypeName() {
		return this.configureTypeName;
	}

	public void setConfigureTypeName(String configureTypeName) {
		this.configureTypeName = configureTypeName;
	}

	public String getIsDefault() {
		return this.isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}


}