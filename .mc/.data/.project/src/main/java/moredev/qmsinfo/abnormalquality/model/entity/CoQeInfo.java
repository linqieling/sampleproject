package moredev.qmsinfo.abnormalquality.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：品质异常单信息表模型
 * @author gjx
 * 2024-07-02
 */
@Table("T_CO_QE_INFO")
@DataVersion
public class CoQeInfo implements BaseDomain {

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
	* 异常来源
	*/
	@Column(name = "ERROR_FROM")
	@JsonProperty("errorFrom")
	private String errorFrom;
	/**
	* 状态（1-开立，2-异常分析，3-责任判定，4-异常对策，5-关结）
	*/
	@Column(name = "DOC_STATUS", defaultValue = "1")
	@JsonProperty("docStatus")
	private String docStatus;
	/**
	* 处理时长（天）
	*/
	@Column(name = "PROCESS_TIME")
	@JsonProperty("processTime")
	private BigDecimal processTime;
	/**
	* 不良处理方案（产品）
	*/
	@Column(name = "HANDLE_PLAN_PRODUCT")
	@JsonProperty("handlePlanProduct")
	private String handlePlanProduct;
	/**
	* 异常描述
	*/
	@Column(name = "ERROR_DESC")
	@JsonProperty("errorDesc")
	private String errorDesc;
	/**
	* 判定时间
	*/
	@Column(name = "JUDGE_TIME")
	@JsonProperty("judgeTime")
	private Date judgeTime;
	/**
	* 机种
	*/
	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 不良处理附件
	*/
	@Column(name = "HANDLE_FILE")
	@JsonProperty("handleFile")
	private String handleFile;
	/**
	* 不良数量
	*/
	@Column(name = "ERROR_QTY")
	@JsonProperty("errorQty")
	private BigDecimal errorQty;
	/**
	* 异常类型（1-原材不良，2-工艺不良，3-生产不良，4-其他）
	*/
	@Column(name = "ERROR_TYPE")
	@JsonProperty("errorType")
	private String errorType;
	/**
	* 制定时间
	*/
	@Column(name = "MAKE_TIME")
	@JsonProperty("makeTime")
	private Date makeTime;
	/**
	* 客户
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 异常附件
	*/
	@Column(name = "ERROR_FILE")
	@JsonProperty("errorFile")
	private String errorFile;
	/**
	* 处理时间
	*/
	@Column(name = "HANDLE_TIME")
	@JsonProperty("handleTime")
	private Date handleTime;
	/**
	* 分析人
	*/
	@Column(name = "ANALYSIS_EMP")
	@JsonProperty("analysisEmp")
	private String analysisEmp;
	/**
	* 异常附件路径
	*/
	@Column(name = "FILE_PATH")
	@JsonProperty("filePath")
	private String filePath;
	/**
	* 短期对策
	*/
	@Column(name = "SHORT_METHOD")
	@JsonProperty("shortMethod")
	private String shortMethod;
	/**
	* 浪费时间（H）
	*/
	@Column(name = "LOSS_CTIME")
	@JsonProperty("lossCtime")
	private BigDecimal lossCtime;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 执行结果（Y、N）
	*/
	@Column(name = "RESULT_CHECK")
	@JsonProperty("resultCheck")
	private String resultCheck;
	/**
	* 不良处理方式
	*/
	@Column(name = "HANDLE_MODE")
	@JsonProperty("handleMode")
	private String handleMode;
	/**
	* 预防对策附件
	*/
	@Column(name = "COUNTER_FILE")
	@JsonProperty("counterFile")
	private String counterFile;
	/**
	* 产品SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 异常单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 损失描述
	*/
	@Column(name = "LOSS_DESC")
	@JsonProperty("lossDesc")
	private String lossDesc;
	/**
	* 判定人
	*/
	@Column(name = "JUDGE_EMP")
	@JsonProperty("judgeEmp")
	private String judgeEmp;
	/**
	* 长期对策
	*/
	@Column(name = "LONG_METHOD")
	@JsonProperty("longMethod")
	private String longMethod;
	/**
	* 不良处理类型
	*/
	@Column(name = "HANDLE_TYPE")
	@JsonProperty("handleType")
	private String handleType;
	/**
	* 处理人
	*/
	@Column(name = "HANDLE_EMP")
	@JsonProperty("handleEmp")
	private String handleEmp;
	/**
	* 工序
	*/
	@Column(name = "WORK_STATIONID")
	@JsonProperty("workStationid")
	private String workStationid;
	/**
	* 检验批号
	*/
	@Column(name = "INSPECT_LOT")
	@JsonProperty("inspectLot")
	private String inspectLot;
	/**
	* 判定描述
	*/
	@Column(name = "RESPONSIBLE_DESC")
	@JsonProperty("responsibleDesc")
	private String responsibleDesc;
	/**
	* 送检数量
	*/
	@Column(name = "SUBMIT_QTY")
	@JsonProperty("submitQty")
	private BigDecimal submitQty;
	/**
	* 生产阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 检验数量
	*/
	@Column(name = "INSPECT_QTY")
	@JsonProperty("inspectQty")
	private BigDecimal inspectQty;
	/**
	* 流出原因
	*/
	@Column(name = "OUTFLOW_CAUSE")
	@JsonProperty("outflowCause")
	private String outflowCause;
	/**
	* 不良处理方案（物料）
	*/
	@Column(name = "HANDLE_PLAN_ITEM")
	@JsonProperty("handlePlanItem")
	private String handlePlanItem;
	/**
	* 损失确认人
	*/
	@Column(name = "LOSS_EMP")
	@JsonProperty("lossEmp")
	private String lossEmp;
	/**
	* 确认人
	*/
	@Column(name = "CHECK_EMP")
	@JsonProperty("checkEmp")
	private String checkEmp;
	/**
	* 规格
	*/
	@Column(name = "MODEL_SPEC")
	@JsonProperty("modelSpec")
	private String modelSpec;
	/**
	* 分析时间
	*/
	@Column(name = "ANALYSIS_TIME")
	@JsonProperty("analysisTime")
	private Date analysisTime;
	/**
	* 制令单
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 机种名称
	*/
	@Column(name = "MODEL_NAME")
	@JsonProperty("modelName")
	private String modelName;
	/**
	* 浪费金额
	*/
	@Column(name = "LOSS_MONEY")
	@JsonProperty("lossMoney")
	private BigDecimal lossMoney;
	/**
	* 损失确认时间
	*/
	@Column(name = "LOSS_TIME")
	@JsonProperty("lossTime")
	private Date lossTime;
	/**
	* 确认时间
	*/
	@Column(name = "CHECK_TIME")
	@JsonProperty("checkTime")
	private Date checkTime;
	/**
	* 责任部门
	*/
	@Column(name = "RESPONSIBLE_DEPT")
	@JsonProperty("responsibleDept")
	private String responsibleDept;
	/**
	* 责任供应商
	*/
	@Column(name = "RESPONSIBLE_SUPPLIER")
	@JsonProperty("responsibleSupplier")
	private String responsibleSupplier;
	/**
	* 生产区域
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 产生原因
	*/
	@Column(name = "ERROR_CAUSE")
	@JsonProperty("errorCause")
	private String errorCause;
	/**
	* 制定人
	*/
	@Column(name = "MAKE_EMP")
	@JsonProperty("makeEmp")
	private String makeEmp;
	/**
	* 执行确认文件
	*/
	@Column(name = "CHECK_FILE")
	@JsonProperty("checkFile")
	private String checkFile;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 产品料号ID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 单据来源
	*/
	@Column(name = "DOC_SOURCE")
	@JsonProperty("docSource")
	private String docSource;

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

	public String getErrorFrom() {
		return this.errorFrom;
	}

	public void setErrorFrom(String errorFrom) {
		this.errorFrom = errorFrom;
	}

	public String getDocStatus() {
		return this.docStatus;
	}

	public void setDocStatus(String docStatus) {
		this.docStatus = docStatus;
	}

	public BigDecimal getProcessTime() {
		return this.processTime;
	}

	public void setProcessTime(BigDecimal processTime) {
		this.processTime = processTime;
	}

	public String getHandlePlanProduct() {
		return this.handlePlanProduct;
	}

	public void setHandlePlanProduct(String handlePlanProduct) {
		this.handlePlanProduct = handlePlanProduct;
	}

	public String getErrorDesc() {
		return this.errorDesc;
	}

	public void setErrorDesc(String errorDesc) {
		this.errorDesc = errorDesc;
	}

	public Date getJudgeTime() {
		return this.judgeTime;
	}

	public void setJudgeTime(Date judgeTime) {
		this.judgeTime = judgeTime;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getHandleFile() {
		return this.handleFile;
	}

	public void setHandleFile(String handleFile) {
		this.handleFile = handleFile;
	}

	public BigDecimal getErrorQty() {
		return this.errorQty;
	}

	public void setErrorQty(BigDecimal errorQty) {
		this.errorQty = errorQty;
	}

	public String getErrorType() {
		return this.errorType;
	}

	public void setErrorType(String errorType) {
		this.errorType = errorType;
	}

	public Date getMakeTime() {
		return this.makeTime;
	}

	public void setMakeTime(Date makeTime) {
		this.makeTime = makeTime;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getErrorFile() {
		return this.errorFile;
	}

	public void setErrorFile(String errorFile) {
		this.errorFile = errorFile;
	}

	public Date getHandleTime() {
		return this.handleTime;
	}

	public void setHandleTime(Date handleTime) {
		this.handleTime = handleTime;
	}

	public String getAnalysisEmp() {
		return this.analysisEmp;
	}

	public void setAnalysisEmp(String analysisEmp) {
		this.analysisEmp = analysisEmp;
	}

	public String getFilePath() {
		return this.filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getShortMethod() {
		return this.shortMethod;
	}

	public void setShortMethod(String shortMethod) {
		this.shortMethod = shortMethod;
	}

	public BigDecimal getLossCtime() {
		return this.lossCtime;
	}

	public void setLossCtime(BigDecimal lossCtime) {
		this.lossCtime = lossCtime;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getResultCheck() {
		return this.resultCheck;
	}

	public void setResultCheck(String resultCheck) {
		this.resultCheck = resultCheck;
	}

	public String getHandleMode() {
		return this.handleMode;
	}

	public void setHandleMode(String handleMode) {
		this.handleMode = handleMode;
	}

	public String getCounterFile() {
		return this.counterFile;
	}

	public void setCounterFile(String counterFile) {
		this.counterFile = counterFile;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getLossDesc() {
		return this.lossDesc;
	}

	public void setLossDesc(String lossDesc) {
		this.lossDesc = lossDesc;
	}

	public String getJudgeEmp() {
		return this.judgeEmp;
	}

	public void setJudgeEmp(String judgeEmp) {
		this.judgeEmp = judgeEmp;
	}

	public String getLongMethod() {
		return this.longMethod;
	}

	public void setLongMethod(String longMethod) {
		this.longMethod = longMethod;
	}

	public String getHandleType() {
		return this.handleType;
	}

	public void setHandleType(String handleType) {
		this.handleType = handleType;
	}

	public String getHandleEmp() {
		return this.handleEmp;
	}

	public void setHandleEmp(String handleEmp) {
		this.handleEmp = handleEmp;
	}

	public String getWorkStationid() {
		return this.workStationid;
	}

	public void setWorkStationid(String workStationid) {
		this.workStationid = workStationid;
	}

	public String getInspectLot() {
		return this.inspectLot;
	}

	public void setInspectLot(String inspectLot) {
		this.inspectLot = inspectLot;
	}

	public String getResponsibleDesc() {
		return this.responsibleDesc;
	}

	public void setResponsibleDesc(String responsibleDesc) {
		this.responsibleDesc = responsibleDesc;
	}

	public BigDecimal getSubmitQty() {
		return this.submitQty;
	}

	public void setSubmitQty(BigDecimal submitQty) {
		this.submitQty = submitQty;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public BigDecimal getInspectQty() {
		return this.inspectQty;
	}

	public void setInspectQty(BigDecimal inspectQty) {
		this.inspectQty = inspectQty;
	}

	public String getOutflowCause() {
		return this.outflowCause;
	}

	public void setOutflowCause(String outflowCause) {
		this.outflowCause = outflowCause;
	}

	public String getHandlePlanItem() {
		return this.handlePlanItem;
	}

	public void setHandlePlanItem(String handlePlanItem) {
		this.handlePlanItem = handlePlanItem;
	}

	public String getLossEmp() {
		return this.lossEmp;
	}

	public void setLossEmp(String lossEmp) {
		this.lossEmp = lossEmp;
	}

	public String getCheckEmp() {
		return this.checkEmp;
	}

	public void setCheckEmp(String checkEmp) {
		this.checkEmp = checkEmp;
	}

	public String getModelSpec() {
		return this.modelSpec;
	}

	public void setModelSpec(String modelSpec) {
		this.modelSpec = modelSpec;
	}

	public Date getAnalysisTime() {
		return this.analysisTime;
	}

	public void setAnalysisTime(Date analysisTime) {
		this.analysisTime = analysisTime;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getModelName() {
		return this.modelName;
	}

	public void setModelName(String modelName) {
		this.modelName = modelName;
	}

	public BigDecimal getLossMoney() {
		return this.lossMoney;
	}

	public void setLossMoney(BigDecimal lossMoney) {
		this.lossMoney = lossMoney;
	}

	public Date getLossTime() {
		return this.lossTime;
	}

	public void setLossTime(Date lossTime) {
		this.lossTime = lossTime;
	}

	public Date getCheckTime() {
		return this.checkTime;
	}

	public void setCheckTime(Date checkTime) {
		this.checkTime = checkTime;
	}

	public String getResponsibleDept() {
		return this.responsibleDept;
	}

	public void setResponsibleDept(String responsibleDept) {
		this.responsibleDept = responsibleDept;
	}

	public String getResponsibleSupplier() {
		return this.responsibleSupplier;
	}

	public void setResponsibleSupplier(String responsibleSupplier) {
		this.responsibleSupplier = responsibleSupplier;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getErrorCause() {
		return this.errorCause;
	}

	public void setErrorCause(String errorCause) {
		this.errorCause = errorCause;
	}

	public String getMakeEmp() {
		return this.makeEmp;
	}

	public void setMakeEmp(String makeEmp) {
		this.makeEmp = makeEmp;
	}

	public String getCheckFile() {
		return this.checkFile;
	}

	public void setCheckFile(String checkFile) {
		this.checkFile = checkFile;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getDocSource() {
		return this.docSource;
	}

	public void setDocSource(String docSource) {
		this.docSource = docSource;
	}


}