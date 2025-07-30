package com.more.buss.db.wmsinfo.warehousedata;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_库龄分析报表模型
* @author cgc
* 2023-06-01
*/
@BussVirtualTable
@DataVersion
public class StorageAgeAnalysis   {

	/**
	* WH_CODE
	*/
	@BussVirtualColumn(alias = "WH_CODE")
	@JsonProperty("whCode")
	private String whCode;
	/**
	* ITEM_ATTR
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR")
	@JsonProperty("itemAttr")
	private String itemAttr;
	/**
	* ITEM_CODE
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* ITEM_GENRE
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* ITEM_TYPE
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* LIBRARYAGE_PERIOD
	*/
	@BussVirtualColumn(alias = "LIBRARYAGE_PERIOD")
	@JsonProperty("libraryagePeriod")
	private String libraryagePeriod;
	/**
	* LIBRARYAGE_NUM
	*/
	@BussVirtualColumn(alias = "LIBRARYAGE_NUM")
	@JsonProperty("libraryageNum")
	private String libraryageNum;
	/**
	* LIBRARYAGE_RATE
	*/
	@BussVirtualColumn(alias = "LIBRARYAGE_RATE")
	@JsonProperty("libraryageRate")
	private String libraryageRate;
	/**
	* INSTOCK_TIME
	*/
	@BussVirtualColumn(alias = "INSTOCK_TIME")
	@JsonProperty("instockTime")
	private Date instockTime;

	public String getWhCode() {
		return this.whCode;
	}

	public void setWhCode(String whCode) {
		this.whCode = whCode;
	}

	public String getItemAttr() {
		return this.itemAttr;
	}

	public void setItemAttr(String itemAttr) {
		this.itemAttr = itemAttr;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemGenre() {
		return this.itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getLibraryagePeriod() {
		return this.libraryagePeriod;
	}

	public void setLibraryagePeriod(String libraryagePeriod) {
		this.libraryagePeriod = libraryagePeriod;
	}

	public String getLibraryageNum() {
		return this.libraryageNum;
	}

	public void setLibraryageNum(String libraryageNum) {
		this.libraryageNum = libraryageNum;
	}

	public String getLibraryageRate() {
		return this.libraryageRate;
	}

	public void setLibraryageRate(String libraryageRate) {
		this.libraryageRate = libraryageRate;
	}

	public Date getInstockTime() {
		return this.instockTime;
	}

	public void setInstockTime(Date instockTime) {
		this.instockTime = instockTime;
	}


}