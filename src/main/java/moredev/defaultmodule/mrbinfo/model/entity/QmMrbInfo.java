package moredev.defaultmodule.mrbinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_MRB信息表模型
 * @author gjx
 * 2024-01-31
 */
@Table("T_QM_MRB_INFO")
@DataVersion
public class QmMrbInfo implements BaseDomain {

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
	* 预警提醒方式
	*/
	@Column(name = "ALARM_TYPE")
	@JsonProperty("alarmType")
	private String alarmType;
	/**
	* 审核意见
	*/
	@Column(name = "AUDIT_COMMENT")
	@JsonProperty("auditComment")
	private String auditComment;
	/**
	* 审核文件
	*/
	@Column(name = "AUDIT_FILE")
	@JsonProperty("auditFile")
	private String auditFile;
	/**
	* 审核文件名称
	*/
	@Column(name = "AUDIT_FILE_NAME")
	@JsonProperty("auditFileName")
	private String auditFileName;
	/**
	* 审核文件路径
	*/
	@Column(name = "AUDIT_FILE_PATH")
	@JsonProperty("auditFilePath")
	private String auditFilePath;
	/**
	* 审核时间
	*/
	@Column(name = "AUDIT_TIME")
	@JsonProperty("auditTime")
	private Date auditTime;
	/**
	* 审核人
	*/
	@Column(name = "AUDIT_USER")
	@JsonProperty("auditUser")
	private String auditUser;
	/**
	* MRB单据号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 单据来源
	*/
	@Column(name = "DOC_SOURCE", defaultValue = "1")
	@JsonProperty("docSource")
	private String docSource;
	/**
	* 评审结果
	*/
	@Column(name = "REVIEW_RESULT")
	@JsonProperty("reviewResult")
	private String reviewResult;
	/**
	* 单据状态
	*/
	@Column(name = "STATUS", defaultValue = "0")
	@JsonProperty("status")
	private String status;
	/**
	* 预警提醒方式2
	*/
	@Column(name = "ALARMTYPE2")
	@JsonProperty("alarmtype2")
	private String alarmtype2;
	/**
	* 检验单号ID
	*/
	@Column(name = "DOC_ID")
	@JsonProperty("docId")
	private String docId;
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

	public String getAlarmType() {
		return this.alarmType;
	}

	public void setAlarmType(String alarmType) {
		this.alarmType = alarmType;
	}

	public String getAuditComment() {
		return this.auditComment;
	}

	public void setAuditComment(String auditComment) {
		this.auditComment = auditComment;
	}

	public String getAuditFile() {
		return this.auditFile;
	}

	public void setAuditFile(String auditFile) {
		this.auditFile = auditFile;
	}

	public String getAuditFileName() {
		return this.auditFileName;
	}

	public void setAuditFileName(String auditFileName) {
		this.auditFileName = auditFileName;
	}

	public String getAuditFilePath() {
		return this.auditFilePath;
	}

	public void setAuditFilePath(String auditFilePath) {
		this.auditFilePath = auditFilePath;
	}

	public Date getAuditTime() {
		return this.auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
	}

	public String getAuditUser() {
		return this.auditUser;
	}

	public void setAuditUser(String auditUser) {
		this.auditUser = auditUser;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getDocSource() {
		return this.docSource;
	}

	public void setDocSource(String docSource) {
		this.docSource = docSource;
	}

	public String getReviewResult() {
		return this.reviewResult;
	}

	public void setReviewResult(String reviewResult) {
		this.reviewResult = reviewResult;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getAlarmtype2() {
		return this.alarmtype2;
	}

	public void setAlarmtype2(String alarmtype2) {
		this.alarmtype2 = alarmtype2;
	}

	public String getDocId() {
		return this.docId;
	}

	public void setDocId(String docId) {
		this.docId = docId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}