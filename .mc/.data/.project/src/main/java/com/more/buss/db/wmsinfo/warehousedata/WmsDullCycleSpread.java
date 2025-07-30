package com.more.buss.db.wmsinfo.warehousedata;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_呆滞周期分布模型
* @author mkc
* 2023-09-08
*/
@BussVirtualTable
@DataVersion
public class WmsDullCycleSpread   {

	/**
	* MONTH_COUNT
	*/
	@BussVirtualColumn(alias = "MONTH_COUNT")
	@JsonProperty("monthCount")
	private BigDecimal monthCount;
	/**
	* DULLNUM
	*/
	@BussVirtualColumn(alias = "DULLNUM")
	@JsonProperty("dullnum")
	private BigDecimal dullnum;
	/**
	* DULLPERIOD
	*/
	@BussVirtualColumn(alias = "DULLPERIOD")
	@JsonProperty("dullperiod")
	private String dullperiod;
	/**
	* DULLRATE
	*/
	@BussVirtualColumn(alias = "DULLRATE")
	@JsonProperty("dullrate")
	private String dullrate;

	public BigDecimal getMonthCount() {
		return this.monthCount;
	}

	public void setMonthCount(BigDecimal monthCount) {
		this.monthCount = monthCount;
	}

	public BigDecimal getDullnum() {
		return this.dullnum;
	}

	public void setDullnum(BigDecimal dullnum) {
		this.dullnum = dullnum;
	}

	public String getDullperiod() {
		return this.dullperiod;
	}

	public void setDullperiod(String dullperiod) {
		this.dullperiod = dullperiod;
	}

	public String getDullrate() {
		return this.dullrate;
	}

	public void setDullrate(String dullrate) {
		this.dullrate = dullrate;
	}


}