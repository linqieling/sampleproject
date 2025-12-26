package moredev.qmsinfo.faimodule.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：首件检验单信息模型
 * @author ly
 * 2025-12-24
 */
@Table("T_QM_FAI_DOC_INFO")
@DataVersion
public class QmFaiDocInfo implements BaseDomain {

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
	* 审核时间
	*/
	@Column(name = "CHECK_TIME")
	@JsonProperty("checkTime")
	private Date checkTime;
	/**
	* 审核人
	*/
	@Column(name = "CHECK_USER")
	@JsonProperty("checkUser")
	private String checkUser;
	/**
	* 生成来源
	*/
	@Column(name = "DATA_SOURCE")
	@JsonProperty("dataSource")
	private String dataSource;
	/**
	* 首检单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 状态
	*/
	@Column(name = "DOC_STATUS")
	@JsonProperty("docStatus")
	private String docStatus;
	/**
	* ECN编号
	*/
	@Column(name = "ECN_NO")
	@JsonProperty("ecnNo")
	private String ecnNo;
	/**
	* 首检类型
	*/
	@Column(name = "FAI_TYPE")
	@JsonProperty("faiType")
	private String faiType;
	/**
	* 机型
	*/
	@Column(name = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 检验完成时间
	*/
	@Column(name = "QC_END_TIME")
	@JsonProperty("qcEndTime")
	private Date qcEndTime;
	/**
	* 检验完成人
	*/
	@Column(name = "QC_END_USER")
	@JsonProperty("qcEndUser")
	private String qcEndUser;
	/**
	* 抽检工序
	*/
	@Column(name = "QC_GROUP")
	@JsonProperty("qcGroup")
	private String qcGroup;
	/**
	* 抽检数量
	*/
	@Column(name = "QC_QTY")
	@JsonProperty("qcQty")
	private BigDecimal qcQty;
	/**
	* 开始检验时间
	*/
	@Column(name = "QC_START_TIME")
	@JsonProperty("qcStartTime")
	private Date qcStartTime;
	/**
	* 检验方案ID
	*/
	@Column(name = "SCHEME_ID")
	@JsonProperty("schemeId")
	private String schemeId;
	/**
	* 检验结果
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 检验模式
	*/
	@Column(name = "TRIG_REASON")
	@JsonProperty("trigReason")
	private String trigReason;
	/**
	* 工作中心ID
	*/
	@Column(name = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;
	/**
	* 班别
	*/
	@Column(name = "WORK_CLASS")
	@JsonProperty("workClass")
	private String workClass;
	/**
	* 在线设备
	*/
	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;
	/**
	* 更换前工艺
	*/
	@Column(name = "BEFORE_TECH")
	@JsonProperty("beforeTech")
	private String beforeTech;
	/**
	* 更换后工艺
	*/
	@Column(name = "AFTER_TECH")
	@JsonProperty("afterTech")
	private String afterTech;
	/**
	* 变更原因
	*/
	@Column(name = "CHANGE_REASON")
	@JsonProperty("changeReason")
	private String changeReason;
	/**
	* 产品过站数
	*/
	@Column(name = "PASS_QTY")
	@JsonProperty("passQty")
	private BigDecimal passQty;
	/**
	* 是否停线
	*/
	@Column(name = "IS_STOP", defaultValue = "N")
	@JsonProperty("isStop")
	private String isStop;
	/**
	* 解除停线原因
	*/
	@Column(name = "RELIEVE_MEMO")
	@JsonProperty("relieveMemo")
	private String relieveMemo;
	/**
	* 解除停线时间
	*/
	@Column(name = "RELIEVE_TIME")
	@JsonProperty("relieveTime")
	private Date relieveTime;
	/**
	* 解除停线人员
	*/
	@Column(name = "RELIEVE_USER")
	@JsonProperty("relieveUser")
	private String relieveUser;
	/**
	* 线体ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 产品料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 在线制令单ID_弃
	*/
	@Column(name = "MO_NUMBER_ID")
	@JsonProperty("moNumberId")
	private String moNumberId;
	/**
	* 工单号ID_弃
	*/
	@Column(name = "PROJECT_NO_ID")
	@JsonProperty("projectNoId")
	private String projectNoId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 工单号
	*/
	@Column(name = "PROJECT_NO")
	@JsonProperty("projectNo")
	private String projectNo;
	/**
	* 在线制令单
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 产品料号_弃
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 线体SN_弃
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 检验类型
	*/
	@Column(name = "TEST_TYPE")
	@JsonProperty("testType")
	private String testType;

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

	public Date getCheckTime() {
		return this.checkTime;
	}

	public void setCheckTime(Date checkTime) {
		this.checkTime = checkTime;
	}

	public String getCheckUser() {
		return this.checkUser;
	}

	public void setCheckUser(String checkUser) {
		this.checkUser = checkUser;
	}

	public String getDataSource() {
		return this.dataSource;
	}

	public void setDataSource(String dataSource) {
		this.dataSource = dataSource;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getDocStatus() {
		return this.docStatus;
	}

	public void setDocStatus(String docStatus) {
		this.docStatus = docStatus;
	}

	public String getEcnNo() {
		return this.ecnNo;
	}

	public void setEcnNo(String ecnNo) {
		this.ecnNo = ecnNo;
	}

	public String getFaiType() {
		return this.faiType;
	}

	public void setFaiType(String faiType) {
		this.faiType = faiType;
	}

	public String getItemModel() {
		return this.itemModel;
	}

	public void setItemModel(String itemModel) {
		this.itemModel = itemModel;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Date getQcEndTime() {
		return this.qcEndTime;
	}

	public void setQcEndTime(Date qcEndTime) {
		this.qcEndTime = qcEndTime;
	}

	public String getQcEndUser() {
		return this.qcEndUser;
	}

	public void setQcEndUser(String qcEndUser) {
		this.qcEndUser = qcEndUser;
	}

	public String getQcGroup() {
		return this.qcGroup;
	}

	public void setQcGroup(String qcGroup) {
		this.qcGroup = qcGroup;
	}

	public BigDecimal getQcQty() {
		return this.qcQty;
	}

	public void setQcQty(BigDecimal qcQty) {
		this.qcQty = qcQty;
	}

	public Date getQcStartTime() {
		return this.qcStartTime;
	}

	public void setQcStartTime(Date qcStartTime) {
		this.qcStartTime = qcStartTime;
	}

	public String getSchemeId() {
		return this.schemeId;
	}

	public void setSchemeId(String schemeId) {
		this.schemeId = schemeId;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getTrigReason() {
		return this.trigReason;
	}

	public void setTrigReason(String trigReason) {
		this.trigReason = trigReason;
	}

	public String getWorkstationId() {
		return this.workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getWorkClass() {
		return this.workClass;
	}

	public void setWorkClass(String workClass) {
		this.workClass = workClass;
	}

	public String getDeviceId() {
		return this.deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getBeforeTech() {
		return this.beforeTech;
	}

	public void setBeforeTech(String beforeTech) {
		this.beforeTech = beforeTech;
	}

	public String getAfterTech() {
		return this.afterTech;
	}

	public void setAfterTech(String afterTech) {
		this.afterTech = afterTech;
	}

	public String getChangeReason() {
		return this.changeReason;
	}

	public void setChangeReason(String changeReason) {
		this.changeReason = changeReason;
	}

	public BigDecimal getPassQty() {
		return this.passQty;
	}

	public void setPassQty(BigDecimal passQty) {
		this.passQty = passQty;
	}

	public String getIsStop() {
		return this.isStop;
	}

	public void setIsStop(String isStop) {
		this.isStop = isStop;
	}

	public String getRelieveMemo() {
		return this.relieveMemo;
	}

	public void setRelieveMemo(String relieveMemo) {
		this.relieveMemo = relieveMemo;
	}

	public Date getRelieveTime() {
		return this.relieveTime;
	}

	public void setRelieveTime(Date relieveTime) {
		this.relieveTime = relieveTime;
	}

	public String getRelieveUser() {
		return this.relieveUser;
	}

	public void setRelieveUser(String relieveUser) {
		this.relieveUser = relieveUser;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getMoNumberId() {
		return this.moNumberId;
	}

	public void setMoNumberId(String moNumberId) {
		this.moNumberId = moNumberId;
	}

	public String getProjectNoId() {
		return this.projectNoId;
	}

	public void setProjectNoId(String projectNoId) {
		this.projectNoId = projectNoId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getProjectNo() {
		return this.projectNo;
	}

	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getTestType() {
		return this.testType;
	}

	public void setTestType(String testType) {
		this.testType = testType;
	}


}