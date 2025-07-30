package moredev.qmsinfo.qualityrestriction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：检验项目中间表模型
 * @author wx
 * 2024-02-25
 */
@Table("T_QM_INSPECT_MID_ITEM_INFO")
@DataVersion
public class QmInspectMidItemInfo implements BaseDomain {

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
	* 检验项目代码
	*/
	@Column(name = "TEST_ITEM_SN")
	@JsonProperty("testItemSn")
	private String testItemSn;
	/**
	* 检验项目名称
	*/
	@Column(name = "TEST_ITEM_NAME")
	@JsonProperty("testItemName")
	private String testItemName;
	/**
	* 检验项目类型  数据字典  TEST_ITEM_TYPE
	*/
	@Column(name = "TEST_ITEM_TYPE")
	@JsonProperty("testItemType")
	private String testItemType;
	/**
	* 值域  数据字典  TEST_RANGE
	*/
	@Column(name = "TEST_RANGE")
	@JsonProperty("testRange")
	private String testRange;
	/**
	* 上限值  固定值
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
	* 单位  数据字典  TEST_UNIT
	*/
	@Column(name = "TEST_UNIT")
	@JsonProperty("testUnit")
	private String testUnit;
	/**
	* 检验设备
	*/
	@Column(name = "TEST_DEVICE")
	@JsonProperty("testDevice")
	private String testDevice;
	/**
	* 检验顺序
	*/
	@Column(name = "TEST_ORDER")
	@JsonProperty("testOrder")
	private BigDecimal testOrder;
	/**
	* 检验方法  数据字典  TEST_WAY
	*/
	@Column(name = "TEST_WAY")
	@JsonProperty("testWay")
	private String testWay;
	/**
	* 检验内容
	*/
	@Column(name = "TEST_CONTENT")
	@JsonProperty("testContent")
	private String testContent;
	/**
	* 检验单ID
	*/
	@Column(name = "DOC_ID")
	@JsonProperty("docId")
	private String docId;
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

	public String getTestItemSn() {
		return this.testItemSn;
	}

	public void setTestItemSn(String testItemSn) {
		this.testItemSn = testItemSn;
	}

	public String getTestItemName() {
		return this.testItemName;
	}

	public void setTestItemName(String testItemName) {
		this.testItemName = testItemName;
	}

	public String getTestItemType() {
		return this.testItemType;
	}

	public void setTestItemType(String testItemType) {
		this.testItemType = testItemType;
	}

	public String getTestRange() {
		return this.testRange;
	}

	public void setTestRange(String testRange) {
		this.testRange = testRange;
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

	public String getTestUnit() {
		return this.testUnit;
	}

	public void setTestUnit(String testUnit) {
		this.testUnit = testUnit;
	}

	public String getTestDevice() {
		return this.testDevice;
	}

	public void setTestDevice(String testDevice) {
		this.testDevice = testDevice;
	}

	public BigDecimal getTestOrder() {
		return this.testOrder;
	}

	public void setTestOrder(BigDecimal testOrder) {
		this.testOrder = testOrder;
	}

	public String getTestWay() {
		return this.testWay;
	}

	public void setTestWay(String testWay) {
		this.testWay = testWay;
	}

	public String getTestContent() {
		return this.testContent;
	}

	public void setTestContent(String testContent) {
		this.testContent = testContent;
	}

	public String getDocId() {
		return this.docId;
	}

	public void setDocId(String docId) {
		this.docId = docId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}