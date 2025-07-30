package com.more.buss.db.materialinfo;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：定制件信息模型
* @author trainadmin
* 2022-09-13
*/
@BussVirtualTable
public class CoAttributeCustomized   {

	/**
	* 特性描述
	*/
	@BussVirtualColumn(alias = "ATTR_DESC")
	@JsonProperty("attrDesc")
	private String attrDesc;
	/**
	* 特性组合ID
	*/
	@BussVirtualColumn(alias = "ATTR_GROUP_ID")
	@JsonProperty("attrGroupId")
	private String attrGroupId;
	/**
	* 特性ID
	*/
	@BussVirtualColumn(alias = "ATTR_ID")
	@JsonProperty("attrId")
	private String attrId;
	/**
	* 特性名称
	*/
	@BussVirtualColumn(alias = "ATTR_NAME")
	@JsonProperty("attrName")
	private String attrName;
	/**
	* 特性类型
	*/
	@BussVirtualColumn(alias = "ATTR_TYPE")
	@JsonProperty("attrType")
	private String attrType;
	/**
	* 特性值
	*/
	@BussVirtualColumn(alias = "ATTR_VAL")
	@JsonProperty("attrVal")
	private String attrVal;
	/**
	* 物料编码
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_ID")
	@JsonProperty("itemId")
	private String itemId;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	public String getAttrDesc() {
		return this.attrDesc;
	}

	public void setAttrDesc(String attrDesc) {
		this.attrDesc = attrDesc;
	}

	public String getAttrGroupId() {
		return this.attrGroupId;
	}

	public void setAttrGroupId(String attrGroupId) {
		this.attrGroupId = attrGroupId;
	}

	public String getAttrId() {
		return this.attrId;
	}

	public void setAttrId(String attrId) {
		this.attrId = attrId;
	}

	public String getAttrName() {
		return this.attrName;
	}

	public void setAttrName(String attrName) {
		this.attrName = attrName;
	}

	public String getAttrType() {
		return this.attrType;
	}

	public void setAttrType(String attrType) {
		this.attrType = attrType;
	}

	public String getAttrVal() {
		return this.attrVal;
	}

	public void setAttrVal(String attrVal) {
		this.attrVal = attrVal;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemId() {
		return this.itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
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


}