package moredev.qmsinfo.abnormalquality.model.entity;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * @Title 品质异常实体类
 * @Description 品质异常实体类
 * @ClassName Model
 * @Author yy
 * @Copyright: Copyright © 2011-2020 morewis
 * @ChangeLog: 2021-6-9 yy 创建类 
 */
public class ModelQualityError {
	private String id;// 主键
	private String dataAuth;// 组织机构
	private String userId;// 用户id
	private String userName;// 用户name
	
	private String analysisEmp;// 分析人
	private Date analysisTime;// 分析时间
	private String areaSn;// 生产区域
	private String checkEmp;// 确认人
	private Date checkTime;// 确认时间
	private String custId;// 客户
	private String docNo;// 异常单号
	private String docStatus;// 状态
	private String errorCause;// 产生原因
	private String errorDesc;// 异常描述
	private BigDecimal errorQty;// 不良数量
	private String errorType;// 异常类型
	private String fileName;// 异常附件名称
	private String filePath;// 异常附件路径
	private String fileRealName;// 异常附件存放名称
	private String fileSize;// 异常附件大小
	private String inspectLot;// 检验批号
	private BigDecimal inspectQty;// 检验数量
	private String judgeEmp;// 判定人
	private Date judgeTime;// 判定时间
	private String longMethod;// 长期对策
	private String makeEmp;// 制定人
	private Date makeTime;// 制定时间
	private String memo;// 备注
	private String modelCode;// 机种
	private String modelName;// 机种名称
	private String modelSpec;// 机种规格
	private String moNumber;// 制令单
	private String outflowCause;// 流出原因
	private BigDecimal processTime;// 处理时长（天）
	private String responsibleDept;// 责任部门
	private String responsibleDesc;// 机种名称
	private String resuletCheck;// 执行结果
	private String shortMethod;// 短期对策
	private BigDecimal submitQty;// 送检数量
	private String proSn;//产品SN
	private String productStep;//生产阶别
	private String workStationId;//工序
	
	public ModelQualityError() {
		super();
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	
	public String getProductStep() {
		return productStep;
	}
	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}
	
	public String getWorkStationId() {
		return workStationId;
	}
	public void setWorkStationId(String workStationId) {
		this.workStationId = workStationId;
	}
	public String getDataAuth() {
		return dataAuth;
	}
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	
	public String getProSn() {
		return proSn;
	}
	public void setProSn(String proSn) {
		this.proSn = proSn;
	}
	
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getAnalysisEmp() {
		return analysisEmp;
	}
	public void setAnalysisEmp(String analysisEmp) {
		this.analysisEmp = analysisEmp;
	}
	
	public String getModelSpec() {
		return modelSpec;
	}
	public void setModelSpec(String modelSpec) {
		this.modelSpec = modelSpec;
	}
	
	
	public Date getAnalysisTime() {
		return analysisTime;
	}
	public void setAnalysisTime(Date analysisTime) {
		this.analysisTime = analysisTime;
	}
	public String getAreaSn() {
		return areaSn;
	}
	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}
	public String getCheckEmp() {
		return checkEmp;
	}
	public void setCheckEmp(String checkEmp) {
		this.checkEmp = checkEmp;
	}
	public Date getCheckTime() {
		return checkTime;
	}
	public void setCheckTime(Date checkTime) {
		this.checkTime = checkTime;
	}
	
	public String getCustId() {
		return custId;
	}
	public void setCustId(String custId) {
		this.custId = custId;
	}
	public String getDocNo() {
		return docNo;
	}
	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}
	public String getDocStatus() {
		return docStatus;
	}
	public void setDocStatus(String docStatus) {
		this.docStatus = docStatus;
	}
	public String getErrorCause() {
		return errorCause;
	}
	public void setErrorCause(String errorCause) {
		this.errorCause = errorCause;
	}
	public String getErrorDesc() {
		return errorDesc;
	}
	public void setErrorDesc(String errorDesc) {
		this.errorDesc = errorDesc;
	}
	public String getErrorType() {
		return errorType;
	}
	public void setErrorType(String errorType) {
		this.errorType = errorType;
	}
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	public String getFilePath() {
		return filePath;
	}
	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}
	public String getFileRealName() {
		return fileRealName;
	}
	public void setFileRealName(String fileRealName) {
		this.fileRealName = fileRealName;
	}
	public String getFileSize() {
		return fileSize;
	}
	public void setFileSize(String fileSize) {
		this.fileSize = fileSize;
	}
	public String getInspectLot() {
		return inspectLot;
	}
	public void setInspectLot(String inspectLot) {
		this.inspectLot = inspectLot;
	}
	public String getJudgeEmp() {
		return judgeEmp;
	}
	public void setJudgeEmp(String judgeEmp) {
		this.judgeEmp = judgeEmp;
	}
	public Date getJudgeTime() {
		return judgeTime;
	}
	public void setJudgeTime(Date judgeTime) {
		this.judgeTime = judgeTime;
	}
	public String getLongMethod() {
		return longMethod;
	}
	public void setLongMethod(String longMethod) {
		this.longMethod = longMethod;
	}
	public String getMakeEmp() {
		return makeEmp;
	}
	public void setMakeEmp(String makeEmp) {
		this.makeEmp = makeEmp;
	}
	public Date getMakeTime() {
		return makeTime;
	}
	public void setMakeTime(Date makeTime) {
		this.makeTime = makeTime;
	}
	public String getMemo() {
		return memo;
	}
	public void setMemo(String memo) {
		this.memo = memo;
	}
	public String getModelCode() {
		return modelCode;
	}
	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}
	public String getModelName() {
		return modelName;
	}
	public void setModelName(String modelName) {
		this.modelName = modelName;
	}
	public String getMoNumber() {
		return moNumber;
	}
	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}
	public String getOutflowCause() {
		return outflowCause;
	}
	public void setOutflowCause(String outflowCause) {
		this.outflowCause = outflowCause;
	}
	public String getResponsibleDept() {
		return responsibleDept;
	}
	public void setResponsibleDept(String responsibleDept) {
		this.responsibleDept = responsibleDept;
	}
	public String getResponsibleDesc() {
		return responsibleDesc;
	}
	public void setResponsibleDesc(String responsibleDesc) {
		this.responsibleDesc = responsibleDesc;
	}
	public String getResuletCheck() {
		return resuletCheck;
	}
	public void setResuletCheck(String resuletCheck) {
		this.resuletCheck = resuletCheck;
	}
	public String getShortMethod() {
		return shortMethod;
	}
	public void setShortMethod(String shortMethod) {
		this.shortMethod = shortMethod;
	}
	public BigDecimal getErrorQty() {
		return errorQty;
	}
	public void setErrorQty(BigDecimal errorQty) {
		this.errorQty = errorQty;
	}
	public BigDecimal getInspectQty() {
		return inspectQty;
	}
	public void setInspectQty(BigDecimal inspectQty) {
		this.inspectQty = inspectQty;
	}
	public BigDecimal getProcessTime() {
		return processTime;
	}
	public void setProcessTime(BigDecimal processTime) {
		this.processTime = processTime;
	}
	public BigDecimal getSubmitQty() {
		return submitQty;
	}
	public void setSubmitQty(BigDecimal submitQty) {
		this.submitQty = submitQty;
	}
	
}
