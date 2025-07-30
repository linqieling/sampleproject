package moredev.configinfo.ipqcinspection.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_IPQC巡检单据检验项目模型
 * @author cqf
 * 2024-10-12
 */
@Table("T_QM_IPQC_DOC_ITEM")
@DataVersion
public class QmIpqcDocItem implements BaseDomain {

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
	* 单据号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 检验项目
	*/
	@Column(name = "TEST_ITEM_ID")
	@JsonProperty("testItemId")
	private String testItemId;
	/**
	* 检验结果
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 备注
	*/
	@Column(name = "REMARK")
	@JsonProperty("remark")
	private String remark;
	/**
	* 实际值
	*/
	@Column(name = "ACTUAL_VALUE")
	@JsonProperty("actualValue")
	private String actualValue;
	/**
	* IPQC巡检单号ID
	*/
	@Column(name = "IPQC_DOC_ID")
	@JsonProperty("ipqcDocId")
	private String ipqcDocId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 检验项目类型（数据来源：IPQC巡检检验项目）
	*/
	@Column(name = "TEST_ITEM_TYPE")
	@JsonProperty("testItemType")
	private String testItemType;
	/**
	* 检验项目代码（数据来源：IPQC巡检检验项目）
	*/
	@Column(name = "TEST_ITEM_CODE")
	@JsonProperty("testItemCode")
	private String testItemCode;
	/**
	* 检验项目名称（数据来源：IPQC巡检检验项目）
	*/
	@Column(name = "TEST_ITEM_NAME")
	@JsonProperty("testItemName")
	private String testItemName;
	/**
	* 检验项目值域（数据来源：IPQC巡检检验项目）
	*/
	@Column(name = "TEST_ITEM_RANGE")
	@JsonProperty("testItemRange")
	private String testItemRange;
	/**
	* 检验项目上限值/固定值（数据来源：IPQC巡检检验项目）
	*/
	@Column(name = "TEST_ITEM_MAX_VALUE")
	@JsonProperty("testItemMaxValue")
	private String testItemMaxValue;
	/**
	* 检验项目下限值（数据来源：IPQC巡检检验项目）
	*/
	@Column(name = "TEST_ITEM_MIN_VALUE")
	@JsonProperty("testItemMinValue")
	private BigDecimal testItemMinValue;
	/**
	* 检验项目检验内容（数据来源：IPQC巡检检验项目）
	*/
	@Column(name = "TEST_ITEM_CONTENT")
	@JsonProperty("testItemContent")
	private String testItemContent;
	/**
	* 检验项目单位数据（数据来源：IPQC巡检检验项目）
	*/
	@Column(name = "TEST_ITEM_UNIT")
	@JsonProperty("testItemUnit")
	private String testItemUnit;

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

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getTestItemId() {
		return this.testItemId;
	}

	public void setTestItemId(String testItemId) {
		this.testItemId = testItemId;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getActualValue() {
		return this.actualValue;
	}

	public void setActualValue(String actualValue) {
		this.actualValue = actualValue;
	}

	public String getIpqcDocId() {
		return this.ipqcDocId;
	}

	public void setIpqcDocId(String ipqcDocId) {
		this.ipqcDocId = ipqcDocId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getTestItemType() {
		return this.testItemType;
	}

	public void setTestItemType(String testItemType) {
		this.testItemType = testItemType;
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

	public String getTestItemRange() {
		return this.testItemRange;
	}

	public void setTestItemRange(String testItemRange) {
		this.testItemRange = testItemRange;
	}

	public String getTestItemMaxValue() {
		return this.testItemMaxValue;
	}

	public void setTestItemMaxValue(String testItemMaxValue) {
		this.testItemMaxValue = testItemMaxValue;
	}

	public BigDecimal getTestItemMinValue() {
		return this.testItemMinValue;
	}

	public void setTestItemMinValue(BigDecimal testItemMinValue) {
		this.testItemMinValue = testItemMinValue;
	}

	public String getTestItemContent() {
		return this.testItemContent;
	}

	public void setTestItemContent(String testItemContent) {
		this.testItemContent = testItemContent;
	}

	public String getTestItemUnit() {
		return this.testItemUnit;
	}

	public void setTestItemUnit(String testItemUnit) {
		this.testItemUnit = testItemUnit;
	}


}