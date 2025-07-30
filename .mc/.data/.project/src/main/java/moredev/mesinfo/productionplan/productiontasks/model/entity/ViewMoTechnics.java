package moredev.mesinfo.productionplan.productiontasks.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：制令单上线工艺虚拟表模型
* @author hqj
* 2023-09-12
*/
@BussVirtualTable
@DataVersion
public class ViewMoTechnics   {

	/**
	* 工艺ID
	*/
	@BussVirtualColumn(alias = "MKEY")
	@JsonProperty("mkey")
	private String mkey;
	/**
	* 工艺名称
	*/
	@BussVirtualColumn(alias = "VAL")
	@JsonProperty("val")
	private String val;
	/**
	* 工艺编码
	*/
	@BussVirtualColumn(alias = "TECHNICS_CODE")
	@JsonProperty("technicsCode")
	private String technicsCode;
	/**
	* 工艺面别
	*/
	@BussVirtualColumn(alias = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* 结束工序ID
	*/
	@BussVirtualColumn(alias = "END_GROUP_ID")
	@JsonProperty("endGroupId")
	private String endGroupId;
	/**
	* 结束工序名称
	*/
	@BussVirtualColumn(alias = "END_GROUP_NAME")
	@JsonProperty("endGroupName")
	private String endGroupName;
	/**
	* 开始工序ID
	*/
	@BussVirtualColumn(alias = "START_GROUP_ID")
	@JsonProperty("startGroupId")
	private String startGroupId;
	/**
	* 开始工序名称
	*/
	@BussVirtualColumn(alias = "START_GROUP_NAME")
	@JsonProperty("startGroupName")
	private String startGroupName;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 生产阶别
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* TECH_TYPE
	*/
	@BussVirtualColumn(alias = "TECH_TYPE")
	@JsonProperty("techType")
	private String techType;
	/**
	* CREATE_USER
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* DEPT_ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;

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

	public String getTechnicsCode() {
		return this.technicsCode;
	}

	public void setTechnicsCode(String technicsCode) {
		this.technicsCode = technicsCode;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getEndGroupId() {
		return this.endGroupId;
	}

	public void setEndGroupId(String endGroupId) {
		this.endGroupId = endGroupId;
	}

	public String getEndGroupName() {
		return this.endGroupName;
	}

	public void setEndGroupName(String endGroupName) {
		this.endGroupName = endGroupName;
	}

	public String getStartGroupId() {
		return this.startGroupId;
	}

	public void setStartGroupId(String startGroupId) {
		this.startGroupId = startGroupId;
	}

	public String getStartGroupName() {
		return this.startGroupName;
	}

	public void setStartGroupName(String startGroupName) {
		this.startGroupName = startGroupName;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getTechType() {
		return this.techType;
	}

	public void setTechType(String techType) {
		this.techType = techType;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}


}