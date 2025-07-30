package com.more.buss.db.wmsinfo.warehouseinformation;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：库位信息表模型
 * @author crx
 * 2024-04-23
 */
@BussVirtualTable
@DataVersion
public class WmsWarehouseLocationOv {

	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 库位编码
	*/
	@BussVirtualColumn(alias = "MKEY")
	@JsonProperty("mkey")
	private String mkey;
	/**
	* 库位名称
	*/
	@BussVirtualColumn(alias = "VAL")
	@JsonProperty("val")
	private String val;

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


}