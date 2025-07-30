package com.more.buss.db.testfile;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：检验文档信息表模型
 * @author lj
 * 2024-04-10
 */
@Table("T_QM_FILE")
@DataVersion
public class QmFile implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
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
	* 文档描述
	*/
	@Column(name = "FILE_DESC")
	@JsonProperty("fileDesc")
	private String fileDesc;
	/**
	* 文档显示名称
	*/
	@Column(name = "FILE_DISPLAY_NAME")
	@JsonProperty("fileDisplayName")
	private String fileDisplayName;
	/**
	* 文档名称
	*/
	@Column(name = "FILE_NAME")
	@JsonProperty("fileName")
	private String fileName;
	/**
	* 文档编号
	*/
	@Column(name = "FILE_NO")
	@JsonProperty("fileNo")
	private String fileNo;
	/**
	* 文档路径
	*/
	@Column(name = "FILE_PATH")
	@JsonProperty("filePath")
	private String filePath;
	/**
	* 是否默认 Y/N
	*/
	@Column(name = "IS_DEFAULT")
	@JsonProperty("isDefault")
	private String isDefault;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 检验类型 数据字典:SAMPLE_TYPE
	*/
	@Column(name = "SAMPLE_TYPE")
	@JsonProperty("sampleType")
	private String sampleType;
	/**
	* 检验阶别 数据字典:TEST_STEP
	*/
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* 上传文件
	*/
	@Column(name = "UPLOADFIEL")
	@JsonProperty("uploadfiel")
	private String uploadfiel;
	/**
	* 文件id
	*/
	@Column(name = "FILE_ID")
	@JsonProperty("fileId")
	private String fileId;
	/**
	* 文件url路径
	*/
	@Column(name = "FILE_URL")
	@JsonProperty("fileUrl")
	private String fileUrl;
	/**
	* 文件大小
	*/
	@Column(name = "FILE_SIZE")
	@JsonProperty("fileSize")
	private String fileSize;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 文件版本
	*/
	@Column(name = "FILE_VERSION")
	@JsonProperty("fileVersion")
	private String fileVersion;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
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
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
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

	public String getFileDesc() {
		return this.fileDesc;
	}

	public void setFileDesc(String fileDesc) {
		this.fileDesc = fileDesc;
	}

	public String getFileDisplayName() {
		return this.fileDisplayName;
	}

	public void setFileDisplayName(String fileDisplayName) {
		this.fileDisplayName = fileDisplayName;
	}

	public String getFileName() {
		return this.fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFileNo() {
		return this.fileNo;
	}

	public void setFileNo(String fileNo) {
		this.fileNo = fileNo;
	}

	public String getFilePath() {
		return this.filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getIsDefault() {
		return this.isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getSampleType() {
		return this.sampleType;
	}

	public void setSampleType(String sampleType) {
		this.sampleType = sampleType;
	}

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getUploadfiel() {
		return this.uploadfiel;
	}

	public void setUploadfiel(String uploadfiel) {
		this.uploadfiel = uploadfiel;
	}

	public String getFileId() {
		return this.fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getFileUrl() {
		return this.fileUrl;
	}

	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}

	public String getFileSize() {
		return this.fileSize;
	}

	public void setFileSize(String fileSize) {
		this.fileSize = fileSize;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getFileVersion() {
		return this.fileVersion;
	}

	public void setFileVersion(String fileVersion) {
		this.fileVersion = fileVersion;
	}


}