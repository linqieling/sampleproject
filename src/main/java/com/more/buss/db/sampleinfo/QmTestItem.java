package com.more.buss.db.sampleinfo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_检验项目基础信息表模型
 * @author chi.zhang
 * 2025-12-10
 */
@Table("T_QM_TEST_ITEM")
@DataVersion
public class QmTestItem implements BaseDomain {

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
	* 是否默认项目
	*/
	@Column(name = "IS_DEFAULT")
	@JsonProperty("isDefault")
	private String isDefault;
	/**
	* 上限值固定值
	*/
	@Column(name = "MAX_VALUE")
	@JsonProperty("maxValue")
	private String maxValue;
	/**
	* 下限值
	*/
	@Column(name = "MIN_VALUE")
	@JsonProperty("minValue")
	private BigDecimal minValue;
	/**
	* 检验内容
	*/
	@Column(name = "TEST_CONTENT")
	@JsonProperty("testContent")
	private String testContent;
	/**
	* 检验设备类型
	*/
	@Column(name = "TEST_DEVICE_TYPE")
	@JsonProperty("testDeviceType")
	private String testDeviceType;
	/**
	* 检验项目名称
	*/
	@Column(name = "TEST_ITEM_NAME")
	@JsonProperty("testItemName")
	private String testItemName;
	/**
	* 检验项目代码
	*/
	@Column(name = "TEST_ITEM_SN")
	@JsonProperty("testItemSn")
	private String testItemSn;
	/**
	* 检验项目类型
	*/
	@Column(name = "TEST_ITEM_TYPE")
	@JsonProperty("testItemType")
	private String testItemType;
	/**
	* 检验顺序
	*/
	@Column(name = "TEST_ORDER")
	@JsonProperty("testOrder")
	private BigDecimal testOrder;
	/**
	* 值域
	*/
	@Column(name = "TEST_RANGE")
	@JsonProperty("testRange")
	private String testRange;
	/**
	* 检验阶别
	*/
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* 单位数据
	*/
	@Column(name = "TEST_UNIT")
	@JsonProperty("testUnit")
	private String testUnit;
	/**
	* 检验方法
	*/
	@Column(name = "TEST_WAY")
	@JsonProperty("testWay")
	private String testWay;
	/**
	* 必传文件标识
	*/
	@Column(name = "UPLOADFILE_FLAG")
	@JsonProperty("uploadfileFlag")
	private String uploadfileFlag;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 事业部类型：1线束，2连接器
	*/
	@Column(name = "BUSINESS_TYPE", defaultValue = "1")
	@JsonProperty("businessType")
	private String businessType;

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

	public String getIsDefault() {
		return this.isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getMaxValue() {
		return this.maxValue;
	}

	public void setMaxValue(String maxValue) {
		this.maxValue = maxValue;
	}

	public BigDecimal getMinValue() {
		return this.minValue;
	}

	public void setMinValue(BigDecimal minValue) {
		this.minValue = minValue;
	}

	public String getTestContent() {
		return this.testContent;
	}

	public void setTestContent(String testContent) {
		this.testContent = testContent;
	}

	public String getTestDeviceType() {
		return this.testDeviceType;
	}

	public void setTestDeviceType(String testDeviceType) {
		this.testDeviceType = testDeviceType;
	}

	public String getTestItemName() {
		return this.testItemName;
	}

	public void setTestItemName(String testItemName) {
		this.testItemName = testItemName;
	}

	public String getTestItemSn() {
		return this.testItemSn;
	}

	public void setTestItemSn(String testItemSn) {
		this.testItemSn = testItemSn;
	}

	public String getTestItemType() {
		return this.testItemType;
	}

	public void setTestItemType(String testItemType) {
		this.testItemType = testItemType;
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

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getTestUnit() {
		return this.testUnit;
	}

	public void setTestUnit(String testUnit) {
		this.testUnit = testUnit;
	}

	public String getTestWay() {
		return this.testWay;
	}

	public void setTestWay(String testWay) {
		this.testWay = testWay;
	}

	public String getUploadfileFlag() {
		return this.uploadfileFlag;
	}

	public void setUploadfileFlag(String uploadfileFlag) {
		this.uploadfileFlag = uploadfileFlag;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getBusinessType() {
		return this.businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}


}