package moredev.suhclass.gatherinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：电测数据信息模型
 * @author suh
 * 2025-01-13
 */
@Table("T_SUH_ELECTRICAL_MEASUREMENT")
@DataVersion
public class SuhElectricalMeasurement implements BaseDomain {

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
	* 测试机台编号
	*/
	@Column(name = "TEST_WORKBENCH")
	@JsonProperty("testWorkbench")
	private String testWorkbench;
	/**
	* 仪器型号
	*/
	@Column(name = "MODEL")
	@JsonProperty("model")
	private String model;
	/**
	* 产品编码
	*/
	@Column(name = "PRODUCT_CODE")
	@JsonProperty("productCode")
	private String productCode;
	/**
	* 开短路判定值
	*/
	@Column(name = "OPEN_SHORT")
	@JsonProperty("openShort")
	private String openShort;
	/**
	* 直流电阻上限值
	*/
	@Column(name = "CONDUCTANCE_MAX")
	@JsonProperty("conductanceMax")
	private String conductanceMax;
	/**
	* 直流电阻下限值
	*/
	@Column(name = "CONDUCTANCE_MIN")
	@JsonProperty("conductanceMin")
	private String conductanceMin;
	/**
	* 交流电压规格
	*/
	@Column(name = "AC_SPEC")
	@JsonProperty("acSpec")
	private String acSpec;
	/**
	* AC测试频率
	*/
	@Column(name = "AC_FREQUENCY")
	@JsonProperty("acFrequency")
	private String acFrequency;
	/**
	* AC测试时间
	*/
	@Column(name = "AC_TIME")
	@JsonProperty("acTime")
	private String acTime;
	/**
	* AC测试参数
	*/
	@Column(name = "AC_PARAM")
	@JsonProperty("acParam")
	private String acParam;
	/**
	* 直流电压规格
	*/
	@Column(name = "DC_SPEC")
	@JsonProperty("dcSpec")
	private String dcSpec;
	/**
	* DC测试时间
	*/
	@Column(name = "DCTIME")
	@JsonProperty("dctime")
	private String dctime;
	/**
	* DC测试参数
	*/
	@Column(name = "DC_PARAM")
	@JsonProperty("dcParam")
	private String dcParam;
	/**
	* 气密
	*/
	@Column(name = "AIRTIGHT")
	@JsonProperty("airtight")
	private String airtight;
	/**
	* 卡扣
	*/
	@Column(name = "CLASP")
	@JsonProperty("clasp")
	private String clasp;
	/**
	* 学习网络
	*/
	@Column(name = "NETWORK")
	@JsonProperty("network")
	private String network;
	/**
	* 条码
	*/
	@Column(name = "SN")
	@JsonProperty("sn")
	private String sn;
	/**
	* 测试开始时间
	*/
	@Column(name = "START_TIME")
	@JsonProperty("startTime")
	private Date startTime;
	/**
	* 测试结束时间
	*/
	@Column(name = "END_TIME")
	@JsonProperty("endTime")
	private Date endTime;
	/**
	* 测试结果
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 检测类型
	*/
	@Column(name = "TEST_TYPE")
	@JsonProperty("testType")
	private String testType;
	/**
	* 测试值
	*/
	@Column(name = "TEST_VALUE")
	@JsonProperty("testValue")
	private String testValue;
	/**
	* 压力值
	*/
	@Column(name = "STRESS_VALUE")
	@JsonProperty("stressValue")
	private BigDecimal stressValue;
	/**
	* 通道
	*/
	@Column(name = "PASSAGE")
	@JsonProperty("passage")
	private String passage;
	/**
	* 单位
	*/
	@Column(name = "UNIT")
	@JsonProperty("unit")
	private String unit;
	/**
	* 延时
	*/
	@Column(name = "DELAY")
	@JsonProperty("delay")
	private String delay;
	/**
	* 充气
	*/
	@Column(name = "AERATION")
	@JsonProperty("aeration")
	private String aeration;
	/**
	* 平衡
	*/
	@Column(name = "BALANCE")
	@JsonProperty("balance")
	private String balance;
	/**
	* 测量
	*/
	@Column(name = "MEASURE")
	@JsonProperty("measure")
	private String measure;
	/**
	* 排气
	*/
	@Column(name = "VENTING")
	@JsonProperty("venting")
	private String venting;
	/**
	* 平衡上限
	*/
	@Column(name = "BALANCE_MAX")
	@JsonProperty("balanceMax")
	private String balanceMax;
	/**
	* 平衡下限
	*/
	@Column(name = "BALANCE_MIN")
	@JsonProperty("balanceMin")
	private String balanceMin;
	/**
	* 测量下限
	*/
	@Column(name = "TEST_MIN")
	@JsonProperty("testMin")
	private String testMin;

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

	public String getTestWorkbench() {
		return this.testWorkbench;
	}

	public void setTestWorkbench(String testWorkbench) {
		this.testWorkbench = testWorkbench;
	}

	public String getModel() {
		return this.model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public String getProductCode() {
		return this.productCode;
	}

	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}

	public String getOpenShort() {
		return this.openShort;
	}

	public void setOpenShort(String openShort) {
		this.openShort = openShort;
	}

	public String getConductanceMax() {
		return this.conductanceMax;
	}

	public void setConductanceMax(String conductanceMax) {
		this.conductanceMax = conductanceMax;
	}

	public String getConductanceMin() {
		return this.conductanceMin;
	}

	public void setConductanceMin(String conductanceMin) {
		this.conductanceMin = conductanceMin;
	}

	public String getAcSpec() {
		return this.acSpec;
	}

	public void setAcSpec(String acSpec) {
		this.acSpec = acSpec;
	}

	public String getAcFrequency() {
		return this.acFrequency;
	}

	public void setAcFrequency(String acFrequency) {
		this.acFrequency = acFrequency;
	}

	public String getAcTime() {
		return this.acTime;
	}

	public void setAcTime(String acTime) {
		this.acTime = acTime;
	}

	public String getAcParam() {
		return this.acParam;
	}

	public void setAcParam(String acParam) {
		this.acParam = acParam;
	}

	public String getDcSpec() {
		return this.dcSpec;
	}

	public void setDcSpec(String dcSpec) {
		this.dcSpec = dcSpec;
	}

	public String getDctime() {
		return this.dctime;
	}

	public void setDctime(String dctime) {
		this.dctime = dctime;
	}

	public String getDcParam() {
		return this.dcParam;
	}

	public void setDcParam(String dcParam) {
		this.dcParam = dcParam;
	}

	public String getAirtight() {
		return this.airtight;
	}

	public void setAirtight(String airtight) {
		this.airtight = airtight;
	}

	public String getClasp() {
		return this.clasp;
	}

	public void setClasp(String clasp) {
		this.clasp = clasp;
	}

	public String getNetwork() {
		return this.network;
	}

	public void setNetwork(String network) {
		this.network = network;
	}

	public String getSn() {
		return this.sn;
	}

	public void setSn(String sn) {
		this.sn = sn;
	}

	public Date getStartTime() {
		return this.startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getEndTime() {
		return this.endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getTestType() {
		return this.testType;
	}

	public void setTestType(String testType) {
		this.testType = testType;
	}

	public String getTestValue() {
		return this.testValue;
	}

	public void setTestValue(String testValue) {
		this.testValue = testValue;
	}

	public BigDecimal getStressValue() {
		return this.stressValue;
	}

	public void setStressValue(BigDecimal stressValue) {
		this.stressValue = stressValue;
	}

	public String getPassage() {
		return this.passage;
	}

	public void setPassage(String passage) {
		this.passage = passage;
	}

	public String getUnit() {
		return this.unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getDelay() {
		return this.delay;
	}

	public void setDelay(String delay) {
		this.delay = delay;
	}

	public String getAeration() {
		return this.aeration;
	}

	public void setAeration(String aeration) {
		this.aeration = aeration;
	}

	public String getBalance() {
		return this.balance;
	}

	public void setBalance(String balance) {
		this.balance = balance;
	}

	public String getMeasure() {
		return this.measure;
	}

	public void setMeasure(String measure) {
		this.measure = measure;
	}

	public String getVenting() {
		return this.venting;
	}

	public void setVenting(String venting) {
		this.venting = venting;
	}

	public String getBalanceMax() {
		return this.balanceMax;
	}

	public void setBalanceMax(String balanceMax) {
		this.balanceMax = balanceMax;
	}

	public String getBalanceMin() {
		return this.balanceMin;
	}

	public void setBalanceMin(String balanceMin) {
		this.balanceMin = balanceMin;
	}

	public String getTestMin() {
		return this.testMin;
	}

	public void setTestMin(String testMin) {
		this.testMin = testMin;
	}


}