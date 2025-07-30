package moredev.configinfo.applicationconfiguration.supplierinfo.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：供应商虚拟表模型
* @author wangtianhao
* 2023-02-28
*/
@BussVirtualTable
public class ViewCoSupplier   {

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
	* 供应商名称
	*/
	@BussVirtualColumn(alias = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* 供应商编号
	*/
	@BussVirtualColumn(alias = "SUPPLIER_CODE")
	@JsonProperty("supplierCode")
	private String supplierCode;
	/**
	* 供应商简称
	*/
	@BussVirtualColumn(alias = "SUPPLIER_SHORTNAME")
	@JsonProperty("supplierShortname")
	private String supplierShortname;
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

	public String getSupplierName() {
		return this.supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public String getSupplierCode() {
		return this.supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public String getSupplierShortname() {
		return this.supplierShortname;
	}

	public void setSupplierShortname(String supplierShortname) {
		this.supplierShortname = supplierShortname;
	}

	public String getDataauthname() {
		return this.dataauthname;
	}

	public void setDataauthname(String dataauthname) {
		this.dataauthname = dataauthname;
	}


}