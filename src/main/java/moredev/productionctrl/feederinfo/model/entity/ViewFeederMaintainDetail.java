package moredev.productionctrl.feederinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：FEEDER履历_保养履历虚拟表模型
 * @author cjf
 * 2023-11-17
 */
@BussVirtualTable
@DataVersion
public class ViewFeederMaintainDetail {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* FEEDER_SN
	*/
	@BussVirtualColumn(alias = "FEEDER_SN")
	@JsonProperty("feederSn")
	private String feederSn;
	/**
	* 创建人名称
	*/
	@BussVirtualColumn(alias = "CREATE_USER_NAME")
	@JsonProperty("createUserName")
	private String createUserName;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private String createTime;
	/**
	* 保养项目代码
	*/
	@BussVirtualColumn(alias = "MAINTAIN_ITEM_CODE")
	@JsonProperty("maintainItemCode")
	private String maintainItemCode;
	/**
	* 保养项目名称
	*/
	@BussVirtualColumn(alias = "MAINTAIN_ITEM_NAME")
	@JsonProperty("maintainItemName")
	private String maintainItemName;
	/**
	* 保养方法
	*/
	@BussVirtualColumn(alias = "MAINTAIN_WAY")
	@JsonProperty("maintainWay")
	private String maintainWay;
	/**
	* 检验内容
	*/
	@BussVirtualColumn(alias = "MAINTAIN_CONTENT")
	@JsonProperty("maintainContent")
	private String maintainContent;
	/**
	* FEEDER_TYPE
	*/
	@BussVirtualColumn(alias = "FEEDER_TYPE")
	@JsonProperty("feederType")
	private String feederType;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* FEEDER_SPEC
	*/
	@BussVirtualColumn(alias = "FEEDER_SPEC")
	@JsonProperty("feederSpec")
	private String feederSpec;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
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

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getFeederSn() {
		return this.feederSn;
	}

	public void setFeederSn(String feederSn) {
		this.feederSn = feederSn;
	}

	public String getCreateUserName() {
		return this.createUserName;
	}

	public void setCreateUserName(String createUserName) {
		this.createUserName = createUserName;
	}

	public String getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getMaintainItemCode() {
		return this.maintainItemCode;
	}

	public void setMaintainItemCode(String maintainItemCode) {
		this.maintainItemCode = maintainItemCode;
	}

	public String getMaintainItemName() {
		return this.maintainItemName;
	}

	public void setMaintainItemName(String maintainItemName) {
		this.maintainItemName = maintainItemName;
	}

	public String getMaintainWay() {
		return this.maintainWay;
	}

	public void setMaintainWay(String maintainWay) {
		this.maintainWay = maintainWay;
	}

	public String getMaintainContent() {
		return this.maintainContent;
	}

	public void setMaintainContent(String maintainContent) {
		this.maintainContent = maintainContent;
	}

	public String getFeederType() {
		return this.feederType;
	}

	public void setFeederType(String feederType) {
		this.feederType = feederType;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getFeederSpec() {
		return this.feederSpec;
	}

	public void setFeederSpec(String feederSpec) {
		this.feederSpec = feederSpec;
	}


}