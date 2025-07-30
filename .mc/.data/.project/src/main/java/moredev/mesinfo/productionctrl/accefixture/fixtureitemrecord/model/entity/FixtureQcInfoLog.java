package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_制具检验履历模型
 * @author wy
 * 2024-04-09
 */
@Table("T_FIXTURE_QC_INFO_LOG")
@DataVersion
public class FixtureQcInfoLog implements BaseDomain {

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
	* 最后检验记录 0 否 1是
	*/
	@Column(name = "IS_LAST_RECORD")
	@JsonProperty("isLastRecord")
	private String isLastRecord;
	/**
	* 上限值 固定值
	*/
	@Column(name = "MAX_VALUE")
	@JsonProperty("maxValue")
	private BigDecimal maxValue;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 下限值
	*/
	@Column(name = "MIN_VALUE")
	@JsonProperty("minValue")
	private BigDecimal minValue;
	/**
	* 制具检验记录ID
	*/
	@Column(name = "QC_INFO_ID")
	@JsonProperty("qcInfoId")
	private String qcInfoId;
	/**
	* 检验类型 数据字典:FIXTURE_QC_TYPE
	*/
	@Column(name = "QC_TYPE")
	@JsonProperty("qcType")
	private String qcType;
	/**
	* 检验内容
	*/
	@Column(name = "TEST_CONTENT")
	@JsonProperty("testContent")
	private String testContent;
	/**
	* 检验项目代码
	*/
	@Column(name = "TEST_ITEM_CODE")
	@JsonProperty("testItemCode")
	private String testItemCode;
	/**
	* 检验项目名称
	*/
	@Column(name = "TEST_ITEM_NAME")
	@JsonProperty("testItemName")
	private String testItemName;
	/**
	* 检验顺序
	*/
	@Column(name = "TEST_ORDER")
	@JsonProperty("testOrder")
	private BigDecimal testOrder;
	/**
	* 值域 数据字典:TEST_RANGE
	*/
	@Column(name = "TEST_RANGE")
	@JsonProperty("testRange")
	private String testRange;
	/**
	* 检验结果
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 单位 数据字典:TEST_UNIT
	*/
	@Column(name = "TEST_UNIT")
	@JsonProperty("testUnit")
	private String testUnit;
	/**
	* 检验值
	*/
	@Column(name = "TEST_VALUE")
	@JsonProperty("testValue")
	private BigDecimal testValue;
	/**
	* 检验方法
	*/
	@Column(name = "TEST_WAY")
	@JsonProperty("testWay")
	private String testWay;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 制具料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 制具SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 制具类型
	*/
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 操作类型
	*/
	@Column(name = "OPERATE_TYPE")
	@JsonProperty("operateType")
	private String operateType;
	/**
	* 操作时间
	*/
	@Column(name = "OPERATE_TIME")
	@JsonProperty("operateTime")
	private Date operateTime;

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

	public String getIsLastRecord() {
		return this.isLastRecord;
	}

	public void setIsLastRecord(String isLastRecord) {
		this.isLastRecord = isLastRecord;
	}

	public BigDecimal getMaxValue() {
		return this.maxValue;
	}

	public void setMaxValue(BigDecimal maxValue) {
		this.maxValue = maxValue;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public BigDecimal getMinValue() {
		return this.minValue;
	}

	public void setMinValue(BigDecimal minValue) {
		this.minValue = minValue;
	}

	public String getQcInfoId() {
		return this.qcInfoId;
	}

	public void setQcInfoId(String qcInfoId) {
		this.qcInfoId = qcInfoId;
	}

	public String getQcType() {
		return this.qcType;
	}

	public void setQcType(String qcType) {
		this.qcType = qcType;
	}

	public String getTestContent() {
		return this.testContent;
	}

	public void setTestContent(String testContent) {
		this.testContent = testContent;
	}

	public String getTestItemCode() {
		return this.testItemCode;
	}

	public void setTestItemCode(String testItemCode) {
		this.testItemCode = testItemCode;
	}

	public String getTestItemName() {
		return this.testItemName;
	}

	public void setTestItemName(String testItemName) {
		this.testItemName = testItemName;
	}

	public BigDecimal getTestOrder() {
		return this.testOrder;
	}

	public void setTestOrder(BigDecimal testOrder) {
		this.testOrder = testOrder;
	}

	public String getTestRange() {
		return this.testRange;
	}

	public void setTestRange(String testRange) {
		this.testRange = testRange;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getTestUnit() {
		return this.testUnit;
	}

	public void setTestUnit(String testUnit) {
		this.testUnit = testUnit;
	}

	public BigDecimal getTestValue() {
		return this.testValue;
	}

	public void setTestValue(BigDecimal testValue) {
		this.testValue = testValue;
	}

	public String getTestWay() {
		return this.testWay;
	}

	public void setTestWay(String testWay) {
		this.testWay = testWay;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getOperateType() {
		return this.operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public Date getOperateTime() {
		return this.operateTime;
	}

	public void setOperateTime(Date operateTime) {
		this.operateTime = operateTime;
	}


}