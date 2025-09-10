package moredev.ldgclass.equipment.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：自动机配方管理信息模型
 * @author chi.zhang
 * 2025-09-04
 */
@Table("T_SC_ZDJPF_EM")
@DataVersion
public class ScZdjpfEm implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 配方编号
	*/
	@Column(name = "RECIPE_ID")
	@JsonProperty("recipeId")
	private String recipeId;
	/**
	* 自动机设备编号
	*/
	@Column(name = "AUTOMATION_DEVICE")
	@JsonProperty("automationDevice")
	private String automationDevice;
	/**
	* 配方地址
	*/
	@Column(name = "RECIPE_ADDRESS")
	@JsonProperty("recipeAddress")
	private String recipeAddress;
	/**
	* 配方名
	*/
	@Column(name = "RECIPE_NAME")
	@JsonProperty("recipeName")
	private String recipeName;
	/**
	* 自动机工位
	*/
	@Column(name = "AUTOMATION_STATION")
	@JsonProperty("automationStation")
	private String automationStation;
	/**
	* 首次配方上传确认
	*/
	@Column(name = "FIRST_RECIPE_UPLOAD_CONFIRM")
	@JsonProperty("firstRecipeUploadConfirm")
	private String firstRecipeUploadConfirm;
	/**
	* 配方上传日期
	*/
	@Column(name = "RECIPE_UPLOAD_DATETIME")
	@JsonProperty("recipeUploadDatetime")
	private Date recipeUploadDatetime;
	/**
	* 审核配方上传确认
	*/
	@Column(name = "SECOND_RECIPE_UPLOAD_CONFIRM")
	@JsonProperty("secondRecipeUploadConfirm")
	private String secondRecipeUploadConfirm;
	/**
	* 内容
	*/
	@Column(name = "CONTENT")
	@JsonProperty("content")
	private String content;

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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getRecipeId() {
		return this.recipeId;
	}

	public void setRecipeId(String recipeId) {
		this.recipeId = recipeId;
	}

	public String getAutomationDevice() {
		return this.automationDevice;
	}

	public void setAutomationDevice(String automationDevice) {
		this.automationDevice = automationDevice;
	}

	public String getRecipeAddress() {
		return this.recipeAddress;
	}

	public void setRecipeAddress(String recipeAddress) {
		this.recipeAddress = recipeAddress;
	}

	public String getRecipeName() {
		return this.recipeName;
	}

	public void setRecipeName(String recipeName) {
		this.recipeName = recipeName;
	}

	public String getAutomationStation() {
		return this.automationStation;
	}

	public void setAutomationStation(String automationStation) {
		this.automationStation = automationStation;
	}

	public String getFirstRecipeUploadConfirm() {
		return this.firstRecipeUploadConfirm;
	}

	public void setFirstRecipeUploadConfirm(String firstRecipeUploadConfirm) {
		this.firstRecipeUploadConfirm = firstRecipeUploadConfirm;
	}

	public Date getRecipeUploadDatetime() {
		return this.recipeUploadDatetime;
	}

	public void setRecipeUploadDatetime(Date recipeUploadDatetime) {
		this.recipeUploadDatetime = recipeUploadDatetime;
	}

	public String getSecondRecipeUploadConfirm() {
		return this.secondRecipeUploadConfirm;
	}

	public void setSecondRecipeUploadConfirm(String secondRecipeUploadConfirm) {
		this.secondRecipeUploadConfirm = secondRecipeUploadConfirm;
	}

	public String getContent() {
		return this.content;
	}

	public void setContent(String content) {
		this.content = content;
	}


}