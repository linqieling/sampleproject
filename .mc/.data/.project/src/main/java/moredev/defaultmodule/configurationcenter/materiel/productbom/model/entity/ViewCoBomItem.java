package moredev.defaultmodule.configurationcenter.materiel.productbom.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：产品BOM明细物料虚拟表模型
 * @author ldt
 * 2024-08-16
 */
@BussVirtualTable
@DataVersion
public class ViewCoBomItem {

	/**
	* 物料ID或产品BOMID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 产品BOM主键ID
	*/
	@BussVirtualColumn(alias = "BOM_ID")
	@JsonProperty("bomId")
	private String bomId;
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
	* 组织机构编码
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 生产分类
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR")
	@JsonProperty("itemAttr")
	private String itemAttr;
	/**
	* 物料分组
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	* 物料来源
	*/
	@BussVirtualColumn(alias = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;
	/**
	* 生产分类值
	*/
	@BussVirtualColumn(alias = "ITEM_ATTR_VAL")
	@JsonProperty("itemAttrVal")
	private String itemAttrVal;
	/**
	* 生产分组值
	*/
	@BussVirtualColumn(alias = "ITEM_GENRE_VAL")
	@JsonProperty("itemGenreVal")
	private String itemGenreVal;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DEPT_NAME")
	@JsonProperty("deptName")
	private String deptName;
	/**
	* 产品版本
	*/
	@BussVirtualColumn(alias = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* DEPT_ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* CREATE_USER
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getBomId() {
		return this.bomId;
	}

	public void setBomId(String bomId) {
		this.bomId = bomId;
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

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getItemAttr() {
		return this.itemAttr;
	}

	public void setItemAttr(String itemAttr) {
		this.itemAttr = itemAttr;
	}

	public String getItemGenre() {
		return this.itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public String getItemSource() {
		return this.itemSource;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

	public String getItemAttrVal() {
		return this.itemAttrVal;
	}

	public void setItemAttrVal(String itemAttrVal) {
		this.itemAttrVal = itemAttrVal;
	}

	public String getItemGenreVal() {
		return this.itemGenreVal;
	}

	public void setItemGenreVal(String itemGenreVal) {
		this.itemGenreVal = itemGenreVal;
	}

	public String getDeptName() {
		return this.deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}


}