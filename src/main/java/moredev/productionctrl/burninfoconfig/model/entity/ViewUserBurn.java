package moredev.productionctrl.burninfoconfig.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：工作中心烧录虚拟表模型
* @author yhp
* 2023-04-18
*/
@BussVirtualTable
@DataVersion
public class ViewUserBurn   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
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
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATAAUTH")
	@JsonProperty("dataauth")
	private String dataauth;
	/**
	* 工作中心编码
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 工作中心名称
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 父级区域编码
	*/
	@BussVirtualColumn(alias = "PARENT_SN")
	@JsonProperty("parentSn")
	private String parentSn;
	/**
	* 工序编码
	*/
	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* PRODUCT_STEP
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* GROUP_TYPE
	*/
	@BussVirtualColumn(alias = "GROUP_TYPE")
	@JsonProperty("groupType")
	private String groupType;
	/**
	* GROUP_TYPE_NAME
	*/
	@BussVirtualColumn(alias = "GROUP_TYPE_NAME")
	@JsonProperty("groupTypeName")
	private String groupTypeName;
	/**
	* PRODUCT_STEP_NAME
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP_NAME")
	@JsonProperty("productStepName")
	private String productStepName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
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

	public String getDataauth() {
		return this.dataauth;
	}

	public void setDataauth(String dataauth) {
		this.dataauth = dataauth;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getParentSn() {
		return this.parentSn;
	}

	public void setParentSn(String parentSn) {
		this.parentSn = parentSn;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getGroupType() {
		return this.groupType;
	}

	public void setGroupType(String groupType) {
		this.groupType = groupType;
	}

	public String getGroupTypeName() {
		return this.groupTypeName;
	}

	public void setGroupTypeName(String groupTypeName) {
		this.groupTypeName = groupTypeName;
	}

	public String getProductStepName() {
		return this.productStepName;
	}

	public void setProductStepName(String productStepName) {
		this.productStepName = productStepName;
	}


}