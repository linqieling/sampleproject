package moredev.configinfo.applicationconfiguration.customerinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：客户虚拟表模型
 * @author lgh
 * 2024-05-09
 */
@BussVirtualTable
@DataVersion
public class ViewCoCustomer {

	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 客户编号
	*/
	@BussVirtualColumn(alias = "CUST_CODE")
	@JsonProperty("custCode")
	private String custCode;
	/**
	* 客户名称
	*/
	@BussVirtualColumn(alias = "CUSTOMER")
	@JsonProperty("customer")
	private String customer;
	/**
	* 客户简称
	*/
	@BussVirtualColumn(alias = "CUST_ABBREVIATION")
	@JsonProperty("custAbbreviation")
	private String custAbbreviation;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATAAUTHNAME")
	@JsonProperty("dataauthname")
	private String dataauthname;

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

	public String getCustCode() {
		return this.custCode;
	}

	public void setCustCode(String custCode) {
		this.custCode = custCode;
	}

	public String getCustomer() {
		return this.customer;
	}

	public void setCustomer(String customer) {
		this.customer = customer;
	}

	public String getCustAbbreviation() {
		return this.custAbbreviation;
	}

	public void setCustAbbreviation(String custAbbreviation) {
		this.custAbbreviation = custAbbreviation;
	}

	public String getDataauthname() {
		return this.dataauthname;
	}

	public void setDataauthname(String dataauthname) {
		this.dataauthname = dataauthname;
	}


}