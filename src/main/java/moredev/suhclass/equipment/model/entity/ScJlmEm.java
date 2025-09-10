package moredev.suhclass.equipment.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：嘉立铭电测信息模型
 * @author chi.zhang
 * 2025-08-19
 */
@Table("T_SC_JLM_EM")
@DataVersion
public class ScJlmEm implements BaseDomain {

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
	* 测试S/N
	*/
	@Column(name = "SERIAL_NUMBER")
	@JsonProperty("serialNumber")
	private String serialNumber;
	/**
	* 测试结果
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 测试时间
	*/
	@Column(name = "TEST_DATETIME")
	@JsonProperty("testDatetime")
	private String testDatetime;
	/**
	* 上传时间
	*/
	@Column(name = "UPLOAD_DATETIME")
	@JsonProperty("uploadDatetime")
	private BigDecimal uploadDatetime;
	/**
	* 上传路径
	*/
	@Column(name = "UPLOAD_PATH")
	@JsonProperty("uploadPath")
	private String uploadPath;
	/**
	* 传出路径
	*/
	@Column(name = "OUTPUT_PATH")
	@JsonProperty("outputPath")
	private String outputPath;
	/**
	* 是否上传成功
	*/
	@Column(name = "UPLOAD_SUCCESS")
	@JsonProperty("uploadSuccess")
	private String uploadSuccess;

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

	public String getSerialNumber() {
		return this.serialNumber;
	}

	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getTestDatetime() {
		return this.testDatetime;
	}

	public void setTestDatetime(String testDatetime) {
		this.testDatetime = testDatetime;
	}

	public BigDecimal getUploadDatetime() {
		return this.uploadDatetime;
	}

	public void setUploadDatetime(BigDecimal uploadDatetime) {
		this.uploadDatetime = uploadDatetime;
	}

	public String getUploadPath() {
		return this.uploadPath;
	}

	public void setUploadPath(String uploadPath) {
		this.uploadPath = uploadPath;
	}

	public String getOutputPath() {
		return this.outputPath;
	}

	public void setOutputPath(String outputPath) {
		this.outputPath = outputPath;
	}

	public String getUploadSuccess() {
		return this.uploadSuccess;
	}

	public void setUploadSuccess(String uploadSuccess) {
		this.uploadSuccess = uploadSuccess;
	}


}