package moredev.productionctrl.technologymanagement.techitem.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：管控物料虚拟表模型
* @author cgc1
* 2023-01-04
*/
@BussVirtualTable
public class ViewControlledItem   {

	/**
	* bomId
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 组织机构编码
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private String name;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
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
	/**
	* 生产分类
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR_NAME")
	@JsonProperty("itemAttrName")
	private String itemAttrName;
	/**
	* 物料类别
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE_NAME")
	@JsonProperty("itemGenreName")
	private String itemGenreName;
	/**
	* 物料ABC类
	*/
	@BussVirtualColumn(alias = "ABC_TYPE_NAME")
	@JsonProperty("abcTypeName")
	private String abcTypeName;
	/**
	* 用料阶别
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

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

	public String getItemAttrName() {
		return this.itemAttrName;
	}

	public void setItemAttrName(String itemAttrName) {
		this.itemAttrName = itemAttrName;
	}

	public String getItemGenreName() {
		return this.itemGenreName;
	}

	public void setItemGenreName(String itemGenreName) {
		this.itemGenreName = itemGenreName;
	}

	public String getAbcTypeName() {
		return this.abcTypeName;
	}

	public void setAbcTypeName(String abcTypeName) {
		this.abcTypeName = abcTypeName;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}


}