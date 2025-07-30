package moredev.qmsinfo.qualityrestriction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_检验项目结果信息模型
 * @author ztf
 * 2024-04-22
 */
@Table("T_QM_INSPECT_ITEM_INFO")
@DataVersion
public class QmInspectItemInfo implements BaseDomain {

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
	* 不良代码
	*/
	@Column(name = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;
	/**
	* 不良数量
	*/
	@Column(name = "ERROR_QTY")
	@JsonProperty("errorQty")
	private BigDecimal errorQty;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 样本子集SN
	*/
	@Column(name = "ITEM_SUB_SN")
	@JsonProperty("itemSubSn")
	private String itemSubSn;
	/**
	* 上限值  固定值
	*/
	@Column(name = "MAX_VALUE")
	@JsonProperty("maxValue")
	private String maxValue;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 不良等级列表
	*/
	@Column(name = "ERROR_LEVEL_TEST")
	@JsonProperty("errorLevelTest")
	private String errorLevelTest;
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
	* 检验设备
	*/
	@Column(name = "TEST_DEVICE")
	@JsonProperty("testDevice")
	private String testDevice;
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
	* 检验项目类型  数据字典  TEST_ITEM_TYPE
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
	* 值域  数据字典  TEST_RANGE
	*/
	@Column(name = "TEST_RANGE")
	@JsonProperty("testRange")
	private String testRange;
	/**
	* 检验结果  数据字典  TEST_RESULT
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 检验时间
	*/
	@Column(name = "TEST_TIME")
	@JsonProperty("testTime")
	private Date testTime;
	/**
	* 单位  数据字典  TEST_UNIT
	*/
	@Column(name = "TEST_UNIT")
	@JsonProperty("testUnit")
	private String testUnit;
	/**
	* 检验人
	*/
	@Column(name = "TEST_USER")
	@JsonProperty("testUser")
	private String testUser;
	/**
	* 测试值
	*/
	@Column(name = "TEST_VALUE")
	@JsonProperty("testValue")
	private String testValue;
	/**
	* 检验方法  数据字典  TEST_WAY
	*/
	@Column(name = "TEST_WAY")
	@JsonProperty("testWay")
	private String testWay;
	/**
	* 检验数量
	*/
	@Column(name = "TEST_QTY")
	@JsonProperty("testQty")
	private BigDecimal testQty;
	/**
	* 图片列表
	*/
	@Column(name = "IMG_LIST")
	@JsonProperty("imgList")
	private String imgList;
	/**
	* 文件列表
	*/
	@Column(name = "FILE_LIST")
	@JsonProperty("fileList")
	private String fileList;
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
	/**
	* 测试值列表
	*/
	@Column(name = "TEST_VALUE_LIST")
	@JsonProperty("testValueList")
	private String testValueList;
	/**
	* 不良代码列表
	*/
	@Column(name = "ERROR_CODE_LIST")
	@JsonProperty("errorCodeList")
	private String errorCodeList;
	/**
	* 不良代码数量列表
	*/
	@Column(name = "ERROR_CODE_NUM_LIST")
	@JsonProperty("errorCodeNumList")
	private String errorCodeNumList;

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

	public String getErrorCode() {
		return this.errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public BigDecimal getErrorQty() {
		return this.errorQty;
	}

	public void setErrorQty(BigDecimal errorQty) {
		this.errorQty = errorQty;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemSubSn() {
		return this.itemSubSn;
	}

	public void setItemSubSn(String itemSubSn) {
		this.itemSubSn = itemSubSn;
	}

	public String getMaxValue() {
		return this.maxValue;
	}

	public void setMaxValue(String maxValue) {
		this.maxValue = maxValue;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getErrorLevelTest() {
		return this.errorLevelTest;
	}

	public void setErrorLevelTest(String errorLevelTest) {
		this.errorLevelTest = errorLevelTest;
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

	public String getTestDevice() {
		return this.testDevice;
	}

	public void setTestDevice(String testDevice) {
		this.testDevice = testDevice;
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

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public Date getTestTime() {
		return this.testTime;
	}

	public void setTestTime(Date testTime) {
		this.testTime = testTime;
	}

	public String getTestUnit() {
		return this.testUnit;
	}

	public void setTestUnit(String testUnit) {
		this.testUnit = testUnit;
	}

	public String getTestUser() {
		return this.testUser;
	}

	public void setTestUser(String testUser) {
		this.testUser = testUser;
	}

	public String getTestValue() {
		return this.testValue;
	}

	public void setTestValue(String testValue) {
		this.testValue = testValue;
	}

	public String getTestWay() {
		return this.testWay;
	}

	public void setTestWay(String testWay) {
		this.testWay = testWay;
	}

	public BigDecimal getTestQty() {
		return this.testQty;
	}

	public void setTestQty(BigDecimal testQty) {
		this.testQty = testQty;
	}

	public String getImgList() {
		return this.imgList;
	}

	public void setImgList(String imgList) {
		this.imgList = imgList;
	}

	public String getFileList() {
		return this.fileList;
	}

	public void setFileList(String fileList) {
		this.fileList = fileList;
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

	public String getTestValueList() {
		return this.testValueList;
	}

	public void setTestValueList(String testValueList) {
		this.testValueList = testValueList;
	}

	public String getErrorCodeList() {
		return this.errorCodeList;
	}

	public void setErrorCodeList(String errorCodeList) {
		this.errorCodeList = errorCodeList;
	}

	public String getErrorCodeNumList() {
		return this.errorCodeNumList;
	}

	public void setErrorCodeNumList(String errorCodeNumList) {
		this.errorCodeNumList = errorCodeNumList;
	}


}