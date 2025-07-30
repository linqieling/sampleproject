package moredev.productionctrl.technology.ecnchangemanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_ECN主表信息模型
 * @author hys1
 * 2024-02-25
 */
@Table("T_CO_ECN_INFO")
@DataVersion
public class CoEcnInfo implements BaseDomain {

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
	* 审核意见
	*/
	@Column(name = "AUDIT_MEMO")
	@JsonProperty("auditMemo")
	private String auditMemo;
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
	* 变更范围
	*/
	@Column(name = "CHANGE_RANGE")
	@JsonProperty("changeRange")
	private String changeRange;
	/**
	* 变更原因
	*/
	@Column(name = "CHANGE_REASON")
	@JsonProperty("changeReason")
	private String changeReason;
	/**
	* 变更期限
	*/
	@Column(name = "CHANGE_TERM")
	@JsonProperty("changeTerm")
	private String changeTerm;
	/**
	* 变更类型
	*/
	@Column(name = "CHANGE_TYPE")
	@JsonProperty("changeType")
	private String changeType;
	/**
	* ECN编号
	*/
	@Column(name = "ECN_NO")
	@JsonProperty("ecnNo")
	private String ecnNo;
	/**
	* ECN状态
	*/
	@Column(name = "ECN_STATE")
	@JsonProperty("ecnState")
	private String ecnState;
	/**
	* ECR编号
	*/
	@Column(name = "ECR_NO")
	@JsonProperty("ecrNo")
	private String ecrNo;
	/**
	* 结束时间
	*/
	@Column(name = "END_TIME")
	@JsonProperty("endTime")
	private Date endTime;
	/**
	* 是否已首检
	*/
	@Column(name = "FAI_FLAG", defaultValue = "N")
	@JsonProperty("faiFlag")
	private String faiFlag;
	/**
	* 附件
	*/
	@Column(name = "FILE_PATH")
	@JsonProperty("filePath")
	private String filePath;
	/**
	* 导入方式
	*/
	@Column(name = "IMPORT_TYPE")
	@JsonProperty("importType")
	private String importType;
	/**
	* 产品ID
	*/
	@Column(name = "MODEL_ID")
	@JsonProperty("modelId")
	private String modelId;
	/**
	* 接收部门
	*/
	@Column(name = "RECEIVE_DEPT")
	@JsonProperty("receiveDept")
	private String receiveDept;
	/**
	* 开始时间
	*/
	@Column(name = "START_TIME")
	@JsonProperty("startTime")
	private Date startTime;
	/**
	* 紧急程度
	*/
	@Column(name = "URGENCY")
	@JsonProperty("urgency")
	private String urgency;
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

	public String getAuditMemo() {
		return this.auditMemo;
	}

	public void setAuditMemo(String auditMemo) {
		this.auditMemo = auditMemo;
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

	public String getChangeRange() {
		return this.changeRange;
	}

	public void setChangeRange(String changeRange) {
		this.changeRange = changeRange;
	}

	public String getChangeReason() {
		return this.changeReason;
	}

	public void setChangeReason(String changeReason) {
		this.changeReason = changeReason;
	}

	public String getChangeTerm() {
		return this.changeTerm;
	}

	public void setChangeTerm(String changeTerm) {
		this.changeTerm = changeTerm;
	}

	public String getChangeType() {
		return this.changeType;
	}

	public void setChangeType(String changeType) {
		this.changeType = changeType;
	}

	public String getEcnNo() {
		return this.ecnNo;
	}

	public void setEcnNo(String ecnNo) {
		this.ecnNo = ecnNo;
	}

	public String getEcnState() {
		return this.ecnState;
	}

	public void setEcnState(String ecnState) {
		this.ecnState = ecnState;
	}

	public String getEcrNo() {
		return this.ecrNo;
	}

	public void setEcrNo(String ecrNo) {
		this.ecrNo = ecrNo;
	}

	public Date getEndTime() {
		return this.endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public String getFaiFlag() {
		return this.faiFlag;
	}

	public void setFaiFlag(String faiFlag) {
		this.faiFlag = faiFlag;
	}

	public String getFilePath() {
		return this.filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getImportType() {
		return this.importType;
	}

	public void setImportType(String importType) {
		this.importType = importType;
	}

	public String getModelId() {
		return this.modelId;
	}

	public void setModelId(String modelId) {
		this.modelId = modelId;
	}

	public String getReceiveDept() {
		return this.receiveDept;
	}

	public void setReceiveDept(String receiveDept) {
		this.receiveDept = receiveDept;
	}

	public Date getStartTime() {
		return this.startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public String getUrgency() {
		return this.urgency;
	}

	public void setUrgency(String urgency) {
		this.urgency = urgency;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}