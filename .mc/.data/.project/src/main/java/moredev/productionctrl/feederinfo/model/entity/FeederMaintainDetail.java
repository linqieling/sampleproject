package moredev.productionctrl.feederinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：FEEDER保养详情模型
 * @author lcz
 * 2024-02-25
 */
@Table("T_FEEDER_MAINTAIN_DETAIL")
@DataVersion
public class FeederMaintainDetail implements BaseDomain {

	/**
	* ID
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* DEPT_ID
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* CREATE_USER
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* CREATE_TIME
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* EDIT_USER
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* EDIT_TIME
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* DATA_AUTH
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 保养主表ID
	*/
	@Column(name = "MAINTAIN_ID")
	@JsonProperty("maintainId")
	private String maintainId;
	/**
	* 保养项目代码
	*/
	@Column(name = "MAINTAIN_ITEM_CODE")
	@JsonProperty("maintainItemCode")
	private String maintainItemCode;
	/**
	* 保养项目名称
	*/
	@Column(name = "MAINTAIN_ITEM_NAME")
	@JsonProperty("maintainItemName")
	private String maintainItemName;
	/**
	* 保养方法
	*/
	@Column(name = "MAINTAIN_WAY")
	@JsonProperty("maintainWay")
	private String maintainWay;
	/**
	* 检验内容
	*/
	@Column(name = "MAINTAIN_CONTENT")
	@JsonProperty("maintainContent")
	private String maintainContent;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	@Override
	public String getCreateUser() {
		return this.createUser;
	}

	@Override
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	@Override
	public Date getCreateTime() {
		return this.createTime;
	}

	@Override
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public String getEditUser() {
		return this.editUser;
	}

	@Override
	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	@Override
	public Date getEditTime() {
		return this.editTime;
	}

	@Override
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	@Override
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getMaintainId() {
		return this.maintainId;
	}

	public void setMaintainId(String maintainId) {
		this.maintainId = maintainId;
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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}