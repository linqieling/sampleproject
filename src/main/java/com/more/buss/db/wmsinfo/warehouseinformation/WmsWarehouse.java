package com.more.buss.db.wmsinfo.warehouseinformation;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：仓库信息表模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class WmsWarehouse   {

	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* MKEY
	*/
	@BussVirtualColumn(alias = "MKEY")
	@JsonProperty("mkey")
	private String mkey;
	/**
	* VAL
	*/
	@BussVirtualColumn(alias = "VAL")
	@JsonProperty("val")
	private String val;
	/**
	* 仓库名称
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getMkey() {
		return this.mkey;
	}

	public void setMkey(String mkey) {
		this.mkey = mkey;
	}

	public String getVal() {
		return this.val;
	}

	public void setVal(String val) {
		this.val = val;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}


}