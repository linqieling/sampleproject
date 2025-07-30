package moredev.suhclass.gatherinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：气密测试数据模型
 * @author suh
 * 2025-01-12
 */
@Table("T_SUH_AIRTIGHT_INFO")
@DataVersion
public class SuhAirtightInfo implements BaseDomain {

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
	* sn条码
	*/
	@Column(name = "SN")
	@JsonProperty("sn")
	private String sn;
	/**
	* 测试时间
	*/
	@Column(name = "TEST_TIME")
	@JsonProperty("testTime")
	private Date testTime;
	/**
	* 测试结果
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 测试类型
	*/
	@Column(name = "TEST_TYPE")
	@JsonProperty("testType")
	private String testType;
	/**
	* 压力值
	*/
	@Column(name = "STRESS_VALUE")
	@JsonProperty("stressValue")
	private String stressValue;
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

	public String getSn() {
		return this.sn;
	}

	public void setSn(String sn) {
		this.sn = sn;
	}

	public Date getTestTime() {
		return this.testTime;
	}

	public void setTestTime(Date testTime) {
		this.testTime = testTime;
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

	public String getStressValue() {
		return this.stressValue;
	}

	public void setStressValue(String stressValue) {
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