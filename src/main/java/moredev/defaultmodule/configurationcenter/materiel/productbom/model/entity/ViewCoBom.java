package moredev.defaultmodule.configurationcenter.materiel.productbom.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：关键物料管控产品BOM虚拟表模型
* @author cgc
* 2023-03-16
*/
@BussVirtualTable
@DataVersion
public class ViewCoBom   {

	/**
	* 产品BOMID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构编码
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 版本
	*/
	@BussVirtualColumn(alias = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 产品名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 产品规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 机型
	*/
	@BussVirtualColumn(alias = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DEPT_NAME")
	@JsonProperty("deptName")
	private String deptName;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 有效标识
	*/
	@BussVirtualColumn(alias = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;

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

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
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

	public String getItemModel() {
		return this.itemModel;
	}

	public void setItemModel(String itemModel) {
		this.itemModel = itemModel;
	}

	public String getDeptName() {
		return this.deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getIsValid() {
		return this.isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}


}