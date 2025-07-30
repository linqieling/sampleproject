package moredev.qmsinfo.qualityrestriction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_检验单信息模型
 * @author lj
 * 2024-07-25
 */
@Table("T_QM_INSPECT_INFO")
@DataVersion
public class QmInspectInfo implements BaseDomain {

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
	* 实抽数量
	*/
	@Column(name = "REAL_QTY")
	@JsonProperty("realQty")
	private BigDecimal realQty;
	/**
	* 不良数量
	*/
	@Column(name = "ERROR_QTY")
	@JsonProperty("errorQty")
	private BigDecimal errorQty;
	/**
	* 大气压kPa
	*/
	@Column(name = "PRESSURE")
	@JsonProperty("pressure")
	private BigDecimal pressure;
	/**
	* 温度℃
	*/
	@Column(name = "TEMPERATURE")
	@JsonProperty("temperature")
	private BigDecimal temperature;
	/**
	* 湿度%RH
	*/
	@Column(name = "HUMIDITY")
	@JsonProperty("humidity")
	private BigDecimal humidity;
	/**
	* 检验结果  数据字典  TEST_RESULT
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 检验开始时间
	*/
	@Column(name = "TEST_START_TIME")
	@JsonProperty("testStartTime")
	private Date testStartTime;
	/**
	* 检验完成时间
	*/
	@Column(name = "TEST_END_TIME")
	@JsonProperty("testEndTime")
	private Date testEndTime;
	/**
	* 送检完成人
	*/
	@Column(name = "SEND_USER")
	@JsonProperty("sendUser")
	private String sendUser;
	/**
	* 送检完成时间
	*/
	@Column(name = "SEND_END_TIME")
	@JsonProperty("sendEndTime")
	private Date sendEndTime;
	/**
	* 检验规则
	*/
	@Column(name = "CONFIG_ID")
	@JsonProperty("configId")
	private String configId;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 客户ID
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 评审结果  数据字典  REVIEW_RESULT
	*/
	@Column(name = "REVIEW_RESULT")
	@JsonProperty("reviewResult")
	private String reviewResult;
	/**
	* 单据来源  数据字典  DOC_SOURCE
	*/
	@Column(name = "DOC_SOURCE")
	@JsonProperty("docSource")
	private String docSource;
	/**
	* 关联单号
	*/
	@Column(name = "CONNECT_DOC")
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	* 审核人
	*/
	@Column(name = "AUDIT_USER")
	@JsonProperty("auditUser")
	private String auditUser;
	/**
	* 审核时间
	*/
	@Column(name = "AUDIT_TIME")
	@JsonProperty("auditTime")
	private Date auditTime;
	/**
	* 撤销人
	*/
	@Column(name = "CANCEL_USER")
	@JsonProperty("cancelUser")
	private String cancelUser;
	/**
	* 撤销时间
	*/
	@Column(name = "CANCEL_TIME")
	@JsonProperty("cancelTime")
	private Date cancelTime;
	/**
	* 附件名称
	*/
	@Column(name = "FILE_NAME")
	@JsonProperty("fileName")
	private String fileName;
	/**
	* 附件路径
	*/
	@Column(name = "FILE_PATH")
	@JsonProperty("filePath")
	private String filePath;
	/**
	* 附件显示名称
	*/
	@Column(name = "FILE_DISPLAY_NAME")
	@JsonProperty("fileDisplayName")
	private String fileDisplayName;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 检验等级
	*/
	@Column(name = "INSEPCT_GRADE")
	@JsonProperty("insepctGrade")
	private String insepctGrade;
	/**
	* 单据类型  数据字典  QM_DOC_TYPE
	*/
	@Column(name = "DOC_TYPE")
	@JsonProperty("docType")
	private String docType;
	/**
	* 区域
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 检验人
	*/
	@Column(name = "TEST_USER")
	@JsonProperty("testUser")
	private String testUser;
	/**
	* 设置主表ID
	*/
	@Column(name = "TYPE_SETTING_ID")
	@JsonProperty("typeSettingId")
	private String typeSettingId;
	/**
	* 是否生成评审单
	*/
	@Column(name = "IS_REVIEW")
	@JsonProperty("isReview")
	private String isReview;
	/**
	* 检验单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 检验阶别  数据字典  TEST_STEP
	*/
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* 检验类型  数据字典  SAMPLE_TYPE
	*/
	@Column(name = "SAMPLE_TYPE")
	@JsonProperty("sampleType")
	private String sampleType;
	/**
	* 是否加急YN
	*/
	@Column(name = "IS_URGENT")
	@JsonProperty("isUrgent")
	private String isUrgent;
	/**
	* 抽样方案ID
	*/
	@Column(name = "PLAN_ID")
	@JsonProperty("planId")
	private String planId;
	/**
	* 送检部门
	*/
	@Column(name = "SEND_DEPT")
	@JsonProperty("sendDept")
	private String sendDept;
	/**
	* 单据状态  数据字典  QM_DOC_STATUS
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 送检数量
	*/
	@Column(name = "SEND_QTY")
	@JsonProperty("sendQty")
	private BigDecimal sendQty;
	/**
	* 应抽数量
	*/
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 让步接收说明1
	*/
	@BussVirtualColumn(alias = "AUDIT_COMMENT")
	@JsonProperty("auditComment")
	private String auditComment;
	/**
	* 评审文件
	*/
	@BussVirtualColumn(alias = "AUDIT_FILE")
	@JsonProperty("auditFile")
	private String auditFile;
	/**
	* 物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 让步接收判定2
	*/
	@BussVirtualColumn(alias = "MRB_RESULT")
	@JsonProperty("mrbResult")
	private String mrbResult;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "T2ITEM_NAME")
	@JsonProperty("t2itemName")
	private String t2itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "T2ITEM_SPEC")
	@JsonProperty("t2itemSpec")
	private String t2itemSpec;
	/**
	* 审核登录名
	*/
	@BussVirtualColumn(alias = "T3LOGIN_NAME")
	@JsonProperty("t3loginName")
	private String t3loginName;
	/**
	* 创建登录名
	*/
	@BussVirtualColumn(alias = "T4LOGIN_NAME")
	@JsonProperty("t4loginName")
	private String t4loginName;
	/**
	* 让步接收说明
	*/
	@BussVirtualColumn(alias = "T5AUDIT_COMMENT")
	@JsonProperty("t5auditComment")
	private String t5auditComment;
	/**
	* 审核文件
	*/
	@BussVirtualColumn(alias = "T5AUDIT_FILE")
	@JsonProperty("t5auditFile")
	private String t5auditFile;
	/**
	* 审核文件名
	*/
	@BussVirtualColumn(alias = "T5AUDIT_FILE_NAME")
	@JsonProperty("t5auditFileName")
	private String t5auditFileName;
	/**
	* 审核文件路径
	*/
	@BussVirtualColumn(alias = "T5AUDIT_FILE_PATH")
	@JsonProperty("t5auditFilePath")
	private String t5auditFilePath;
	/**
	* 让步接收判定
	*/
	@BussVirtualColumn(alias = "T5REVIEW_RESULT")
	@JsonProperty("t5reviewResult")
	private String t5reviewResult;
	/**
	* 供应商ID
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "T2ITEM_CODE")
	@JsonProperty("t2itemCode")
	private String t2itemCode;
	/**
	* 供应商编号
	*/
	@BussVirtualColumn(alias = "T6SUPPLIER_CODE")
	@JsonProperty("t6supplierCode")
	private String t6supplierCode;
	/**
	* 抽检工序
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 抽检配置ID
	*/
	@Column(name = "SCHEME_ID")
	@JsonProperty("schemeId")
	private String schemeId;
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

	public BigDecimal getRealQty() {
		return this.realQty;
	}

	public void setRealQty(BigDecimal realQty) {
		this.realQty = realQty;
	}

	public BigDecimal getErrorQty() {
		return this.errorQty;
	}

	public void setErrorQty(BigDecimal errorQty) {
		this.errorQty = errorQty;
	}

	public BigDecimal getPressure() {
		return this.pressure;
	}

	public void setPressure(BigDecimal pressure) {
		this.pressure = pressure;
	}

	public BigDecimal getTemperature() {
		return this.temperature;
	}

	public void setTemperature(BigDecimal temperature) {
		this.temperature = temperature;
	}

	public BigDecimal getHumidity() {
		return this.humidity;
	}

	public void setHumidity(BigDecimal humidity) {
		this.humidity = humidity;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public Date getTestStartTime() {
		return this.testStartTime;
	}

	public void setTestStartTime(Date testStartTime) {
		this.testStartTime = testStartTime;
	}

	public Date getTestEndTime() {
		return this.testEndTime;
	}

	public void setTestEndTime(Date testEndTime) {
		this.testEndTime = testEndTime;
	}

	public String getSendUser() {
		return this.sendUser;
	}

	public void setSendUser(String sendUser) {
		this.sendUser = sendUser;
	}

	public Date getSendEndTime() {
		return this.sendEndTime;
	}

	public void setSendEndTime(Date sendEndTime) {
		this.sendEndTime = sendEndTime;
	}

	public String getConfigId() {
		return this.configId;
	}

	public void setConfigId(String configId) {
		this.configId = configId;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getReviewResult() {
		return this.reviewResult;
	}

	public void setReviewResult(String reviewResult) {
		this.reviewResult = reviewResult;
	}

	public String getDocSource() {
		return this.docSource;
	}

	public void setDocSource(String docSource) {
		this.docSource = docSource;
	}

	public String getConnectDoc() {
		return this.connectDoc;
	}

	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}

	public String getAuditUser() {
		return this.auditUser;
	}

	public void setAuditUser(String auditUser) {
		this.auditUser = auditUser;
	}

	public Date getAuditTime() {
		return this.auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
	}

	public String getCancelUser() {
		return this.cancelUser;
	}

	public void setCancelUser(String cancelUser) {
		this.cancelUser = cancelUser;
	}

	public Date getCancelTime() {
		return this.cancelTime;
	}

	public void setCancelTime(Date cancelTime) {
		this.cancelTime = cancelTime;
	}

	public String getFileName() {
		return this.fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFilePath() {
		return this.filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getFileDisplayName() {
		return this.fileDisplayName;
	}

	public void setFileDisplayName(String fileDisplayName) {
		this.fileDisplayName = fileDisplayName;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getInsepctGrade() {
		return this.insepctGrade;
	}

	public void setInsepctGrade(String insepctGrade) {
		this.insepctGrade = insepctGrade;
	}

	public String getDocType() {
		return this.docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getTestUser() {
		return this.testUser;
	}

	public void setTestUser(String testUser) {
		this.testUser = testUser;
	}

	public String getTypeSettingId() {
		return this.typeSettingId;
	}

	public void setTypeSettingId(String typeSettingId) {
		this.typeSettingId = typeSettingId;
	}

	public String getIsReview() {
		return this.isReview;
	}

	public void setIsReview(String isReview) {
		this.isReview = isReview;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getSampleType() {
		return this.sampleType;
	}

	public void setSampleType(String sampleType) {
		this.sampleType = sampleType;
	}

	public String getIsUrgent() {
		return this.isUrgent;
	}

	public void setIsUrgent(String isUrgent) {
		this.isUrgent = isUrgent;
	}

	public String getPlanId() {
		return this.planId;
	}

	public void setPlanId(String planId) {
		this.planId = planId;
	}

	public String getSendDept() {
		return this.sendDept;
	}

	public void setSendDept(String sendDept) {
		this.sendDept = sendDept;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getSendQty() {
		return this.sendQty;
	}

	public void setSendQty(BigDecimal sendQty) {
		this.sendQty = sendQty;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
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

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getMrbResult() {
		return this.mrbResult;
	}

	public void setMrbResult(String mrbResult) {
		this.mrbResult = mrbResult;
	}

	public String getT2itemName() {
		return this.t2itemName;
	}

	public void setT2itemName(String t2itemName) {
		this.t2itemName = t2itemName;
	}

	public String getT2itemSpec() {
		return this.t2itemSpec;
	}

	public void setT2itemSpec(String t2itemSpec) {
		this.t2itemSpec = t2itemSpec;
	}

	public String getT3loginName() {
		return this.t3loginName;
	}

	public void setT3loginName(String t3loginName) {
		this.t3loginName = t3loginName;
	}

	public String getT4loginName() {
		return this.t4loginName;
	}

	public void setT4loginName(String t4loginName) {
		this.t4loginName = t4loginName;
	}

	public String getT5auditComment() {
		return this.t5auditComment;
	}

	public void setT5auditComment(String t5auditComment) {
		this.t5auditComment = t5auditComment;
	}

	public String getT5auditFile() {
		return this.t5auditFile;
	}

	public void setT5auditFile(String t5auditFile) {
		this.t5auditFile = t5auditFile;
	}

	public String getT5auditFileName() {
		return this.t5auditFileName;
	}

	public void setT5auditFileName(String t5auditFileName) {
		this.t5auditFileName = t5auditFileName;
	}

	public String getT5auditFilePath() {
		return this.t5auditFilePath;
	}

	public void setT5auditFilePath(String t5auditFilePath) {
		this.t5auditFilePath = t5auditFilePath;
	}

	public String getT5reviewResult() {
		return this.t5reviewResult;
	}

	public void setT5reviewResult(String t5reviewResult) {
		this.t5reviewResult = t5reviewResult;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getT2itemCode() {
		return this.t2itemCode;
	}

	public void setT2itemCode(String t2itemCode) {
		this.t2itemCode = t2itemCode;
	}

	public String getT6supplierCode() {
		return this.t6supplierCode;
	}

	public void setT6supplierCode(String t6supplierCode) {
		this.t6supplierCode = t6supplierCode;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getSchemeId() {
		return this.schemeId;
	}

	public void setSchemeId(String schemeId) {
		this.schemeId = schemeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}