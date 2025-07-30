package moredev.pdainfo.pdahttp.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_APP应用更新模型
 * @author ztf
 * 2024-02-25
 */
@Table("T_CO_AUTO_UPDATE")
@DataVersion
public class CoAutoUpdate implements BaseDomain {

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
	* 文件存放路径
	*/
	@Column(name = "CAU_ADDRESS")
	@JsonProperty("cauAddress")
	private String cauAddress;
	/**
	* 文件存放名称
	*/
	@Column(name = "CAU_FILE_NAME")
	@JsonProperty("cauFileName")
	private String cauFileName;
	/**
	* 备注
	*/
	@Column(name = "CAU_MEMO")
	@JsonProperty("cauMemo")
	private String cauMemo;
	/**
	* 文件名称
	*/
	@Column(name = "CAU_NAME")
	@JsonProperty("cauName")
	private String cauName;
	/**
	* 文件代码
	*/
	@Column(name = "CAU_SN")
	@JsonProperty("cauSn")
	private String cauSn;
	/**
	* 文件原始名称
	*/
	@Column(name = "CAU_SYS_NAME")
	@JsonProperty("cauSysName")
	private String cauSysName;
	/**
	* 类型
	*/
	@Column(name = "CAU_TYPE")
	@JsonProperty("cauType")
	private String cauType;
	/**
	* 上传时间
	*/
	@Column(name = "CAU_UPLOAD_TIME")
	@JsonProperty("cauUploadTime")
	private String cauUploadTime;
	/**
	* 上传人
	*/
	@Column(name = "CAU_UPLOAD_USER")
	@JsonProperty("cauUploadUser")
	private String cauUploadUser;
	/**
	* 版本
	*/
	@Column(name = "CAU_VERSION")
	@JsonProperty("cauVersion")
	private String cauVersion;
	/**
	* 是否强制更新
	*/
	@Column(name = "IS_FORCE")
	@JsonProperty("isForce")
	private String isForce;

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

	public String getCauAddress() {
		return this.cauAddress;
	}

	public void setCauAddress(String cauAddress) {
		this.cauAddress = cauAddress;
	}

	public String getCauFileName() {
		return this.cauFileName;
	}

	public void setCauFileName(String cauFileName) {
		this.cauFileName = cauFileName;
	}

	public String getCauMemo() {
		return this.cauMemo;
	}

	public void setCauMemo(String cauMemo) {
		this.cauMemo = cauMemo;
	}

	public String getCauName() {
		return this.cauName;
	}

	public void setCauName(String cauName) {
		this.cauName = cauName;
	}

	public String getCauSn() {
		return this.cauSn;
	}

	public void setCauSn(String cauSn) {
		this.cauSn = cauSn;
	}

	public String getCauSysName() {
		return this.cauSysName;
	}

	public void setCauSysName(String cauSysName) {
		this.cauSysName = cauSysName;
	}

	public String getCauType() {
		return this.cauType;
	}

	public void setCauType(String cauType) {
		this.cauType = cauType;
	}

	public String getCauUploadTime() {
		return this.cauUploadTime;
	}

	public void setCauUploadTime(String cauUploadTime) {
		this.cauUploadTime = cauUploadTime;
	}

	public String getCauUploadUser() {
		return this.cauUploadUser;
	}

	public void setCauUploadUser(String cauUploadUser) {
		this.cauUploadUser = cauUploadUser;
	}

	public String getCauVersion() {
		return this.cauVersion;
	}

	public void setCauVersion(String cauVersion) {
		this.cauVersion = cauVersion;
	}

	public String getIsForce() {
		return this.isForce;
	}

	public void setIsForce(String isForce) {
		this.isForce = isForce;
	}


}