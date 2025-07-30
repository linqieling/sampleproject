package com.more.mes.base.datacenter.topofdullperiod.controller.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.Table;

/**
 * 呆滞topVO模型
 * @author zwn
 *2022-12-14
 */
@Table("TopOfDullnfoVo")
public class TopOfDullnfoVo {
	
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料名
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 物料分组
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 物料分类
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* ABC类型
	*/
	@BussVirtualColumn(alias = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* 呆滞天数
	*/
	@BussVirtualColumn(alias = "DULL_CYCLE")
	@JsonProperty("dullCycle")
	private String dullCycle;
	/**
	* abc值
	*/
	@BussVirtualColumn(alias = "ABC_VALUE")
	@JsonProperty("abcValue")
	private String abcValue;
	/**
	* 分组值
	*/
	@BussVirtualColumn(alias = "GENRE_VALUE")
	@JsonProperty("genreValue")
	private String genreValue;
	/**
	* 物料值
	*/
	@BussVirtualColumn(alias = "ITEM_VALUE")
	@JsonProperty("itemValue")
	private String itemValue;
	/**
	* 物料qty
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private String itemQty;



	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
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

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
	}

	public String getDullCycle() {
		return this.dullCycle;
	}

	public void setDullCycle(String dullCycle) {
		this.dullCycle = dullCycle;
	}

	public String getAbcValue() {
		return this.abcValue;
	}

	public void setAbcValue(String abcValue) {
		this.abcValue = abcValue;
	}

	public String getGenreValue() {
		return this.genreValue;
	}

	public void setGenreValue(String genreValue) {
		this.genreValue = genreValue;
	}

	public String getItemValue() {
		return this.itemValue;
	}

	public void setItemValue(String itemValue) {
		this.itemValue = itemValue;
	}

	public String getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(String itemQty) {
		this.itemQty = itemQty;
	}



}
