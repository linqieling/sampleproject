package moredev.configinfo.mobilefactory.appshowmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：功能配置模型
 * @author yhp
 * 2024-02-25
 */
@Table("T_APP_SHOWMANAGE")
@DataVersion
public class AppShowmanage implements BaseDomain {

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
	* 类ID
	*/
	@Column(name = "TAS_CLASS_CODE_ID")
	@JsonProperty("tasClassCodeId")
	private String tasClassCodeId;
	/**
	* 数据内容
	*/
	@Column(name = "TAS_DATA_CONTENT")
	@JsonProperty("tasDataContent")
	private String tasDataContent;
	/**
	* 数据类型
	*/
	@Column(name = "TAS_DATA_TYPE")
	@JsonProperty("tasDataType")
	private String tasDataType;
	/**
	* 显示方式
	*/
	@Column(name = "TAS_DISPLAY_MODE")
	@JsonProperty("tasDisplayMode")
	private String tasDisplayMode;
	/**
	* 功能链接
	*/
	@Column(name = "TAS_FUNCTION_LINK")
	@JsonProperty("tasFunctionLink")
	private String tasFunctionLink;
	/**
	* 功能细项
	*/
	@Column(name = "TAS_FUN_NAME")
	@JsonProperty("tasFunName")
	private String tasFunName;
	/**
	* 是否默认显示
	*/
	@Column(name = "TAS_IS_DEFAULT")
	@JsonProperty("tasIsDefault")
	private String tasIsDefault;
	/**
	* 菜单ID
	*/
	@Column(name = "TAS_MENU_ID")
	@JsonProperty("tasMenuId")
	private String tasMenuId;
	/**
	* 功能模块ID
	*/
	@Column(name = "TAS_MOUDLE_ID")
	@JsonProperty("tasMoudleId")
	private String tasMoudleId;
	/**
	* 图片ID
	*/
	@Column(name = "TAS_PIC_ID")
	@JsonProperty("tasPicId")
	private String tasPicId;
	/**
	* 图片路径
	*/
	@Column(name = "TAS_PIC_PATH")
	@JsonProperty("tasPicPath")
	private String tasPicPath;
	/**
	* 显示顺序
	*/
	@Column(name = "TAS_SEQ")
	@JsonProperty("tasSeq")
	private BigDecimal tasSeq;
	/**
	* 显示类型
	*/
	@Column(name = "TAS_SHOW_TYPE")
	@JsonProperty("tasShowType")
	private String tasShowType;
	/**
	* 是否启用
	*/
	@Column(name = "TAS_STATUS")
	@JsonProperty("tasStatus")
	private String tasStatus;
	/**
	* 是否配置数据源
	*/
	@Column(name = "TAS_DATA_CONFIG", defaultValue = "0")
	@JsonProperty("tasDataConfig")
	private String tasDataConfig;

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

	public String getTasClassCodeId() {
		return this.tasClassCodeId;
	}

	public void setTasClassCodeId(String tasClassCodeId) {
		this.tasClassCodeId = tasClassCodeId;
	}

	public String getTasDataContent() {
		return this.tasDataContent;
	}

	public void setTasDataContent(String tasDataContent) {
		this.tasDataContent = tasDataContent;
	}

	public String getTasDataType() {
		return this.tasDataType;
	}

	public void setTasDataType(String tasDataType) {
		this.tasDataType = tasDataType;
	}

	public String getTasDisplayMode() {
		return this.tasDisplayMode;
	}

	public void setTasDisplayMode(String tasDisplayMode) {
		this.tasDisplayMode = tasDisplayMode;
	}

	public String getTasFunctionLink() {
		return this.tasFunctionLink;
	}

	public void setTasFunctionLink(String tasFunctionLink) {
		this.tasFunctionLink = tasFunctionLink;
	}

	public String getTasFunName() {
		return this.tasFunName;
	}

	public void setTasFunName(String tasFunName) {
		this.tasFunName = tasFunName;
	}

	public String getTasIsDefault() {
		return this.tasIsDefault;
	}

	public void setTasIsDefault(String tasIsDefault) {
		this.tasIsDefault = tasIsDefault;
	}

	public String getTasMenuId() {
		return this.tasMenuId;
	}

	public void setTasMenuId(String tasMenuId) {
		this.tasMenuId = tasMenuId;
	}

	public String getTasMoudleId() {
		return this.tasMoudleId;
	}

	public void setTasMoudleId(String tasMoudleId) {
		this.tasMoudleId = tasMoudleId;
	}

	public String getTasPicId() {
		return this.tasPicId;
	}

	public void setTasPicId(String tasPicId) {
		this.tasPicId = tasPicId;
	}

	public String getTasPicPath() {
		return this.tasPicPath;
	}

	public void setTasPicPath(String tasPicPath) {
		this.tasPicPath = tasPicPath;
	}

	public BigDecimal getTasSeq() {
		return this.tasSeq;
	}

	public void setTasSeq(BigDecimal tasSeq) {
		this.tasSeq = tasSeq;
	}

	public String getTasShowType() {
		return this.tasShowType;
	}

	public void setTasShowType(String tasShowType) {
		this.tasShowType = tasShowType;
	}

	public String getTasStatus() {
		return this.tasStatus;
	}

	public void setTasStatus(String tasStatus) {
		this.tasStatus = tasStatus;
	}

	public String getTasDataConfig() {
		return this.tasDataConfig;
	}

	public void setTasDataConfig(String tasDataConfig) {
		this.tasDataConfig = tasDataConfig;
	}


}