package moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_设备租借_文档管理模型
 * @author gyx
 * 2024-02-25
 */
@Table("T_CO_DEVICE_FILECTRL")
@DataVersion
public class CoDeviceFilectrl implements BaseDomain {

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
	* 文件大小
	*/
	@Column(name = "FIFE_SIZE")
	@JsonProperty("fifeSize")
	private String fifeSize;
	/**
	* 文件路径
	*/
	@Column(name = "FIFE_URL")
	@JsonProperty("fifeUrl")
	private String fifeUrl;
	/**
	* 文件名称
	*/
	@Column(name = "FILE_NAME")
	@JsonProperty("fileName")
	private String fileName;
	/**
	* 文档类型
	*/
	@Column(name = "FILE_TYPE")
	@JsonProperty("fileType")
	private String fileType;
	/**
	* 操作
	*/
	@Column(name = "OPERATION", defaultValue = "删除")
	@JsonProperty("operation")
	private String operation;
	/**
	* 备注
	*/
	@Column(name = "REMARK")
	@JsonProperty("remark")
	private String remark;
	/**
	* 租借单ID
	*/
	@Column(name = "RENT_ID")
	@JsonProperty("rentId")
	private String rentId;
	/**
	* 文件
	*/
	@Column(name = "FILE_ANNEX")
	@JsonProperty("fileAnnex")
	private String fileAnnex;
	/**
	* 文件存储id
	*/
	@Column(name = "FILE_ID")
	@JsonProperty("fileId")
	private String fileId;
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

	public String getFifeSize() {
		return this.fifeSize;
	}

	public void setFifeSize(String fifeSize) {
		this.fifeSize = fifeSize;
	}

	public String getFifeUrl() {
		return this.fifeUrl;
	}

	public void setFifeUrl(String fifeUrl) {
		this.fifeUrl = fifeUrl;
	}

	public String getFileName() {
		return this.fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFileType() {
		return this.fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}

	public String getOperation() {
		return this.operation;
	}

	public void setOperation(String operation) {
		this.operation = operation;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getRentId() {
		return this.rentId;
	}

	public void setRentId(String rentId) {
		this.rentId = rentId;
	}

	public String getFileAnnex() {
		return this.fileAnnex;
	}

	public void setFileAnnex(String fileAnnex) {
		this.fileAnnex = fileAnnex;
	}

	public String getFileId() {
		return this.fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}