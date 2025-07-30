package moredev.qmsinfo.qualityrestriction.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_检验母本信息模型
 * @author lgh
 * 2024-02-25
 */
@Table("T_QM_INSPECT_PARENT_INFO")
@DataVersion
public class QmInspectParentInfo implements BaseDomain {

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
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 检验结果  数据字典  TEST_RESULT
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 物料数量
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 不良数量
	*/
	@Column(name = "ERROR_QTY")
	@JsonProperty("errorQty")
	private BigDecimal errorQty;
	/**
	* 损耗数量
	*/
	@Column(name = "LOSS_QTY")
	@JsonProperty("lossQty")
	private BigDecimal lossQty;
	/**
	* 检验状态  0  未检验  1  已检验
	*/
	@Column(name = "TEST_STATUS")
	@JsonProperty("testStatus")
	private String testStatus;
	/**
	* 检验人
	*/
	@Column(name = "TEST_USER")
	@JsonProperty("testUser")
	private String testUser;
	/**
	* 检验时间
	*/
	@Column(name = "TEST_TIME")
	@JsonProperty("testTime")
	private Date testTime;
	/**
	* 处理方式  1  接收  2  退料
	*/
	@Column(name = "HANDLE")
	@JsonProperty("handle")
	private String handle;
	/**
	* 抽样数量
	*/
	@Column(name = "SAMPLING_QTY")
	@JsonProperty("samplingQty")
	private BigDecimal samplingQty;
	/**
	* 抽样标识  Y  N
	*/
	@Column(name = "SAMPLING_FLAG")
	@JsonProperty("samplingFlag")
	private String samplingFlag;
	/**
	* 抽样人
	*/
	@Column(name = "SAMPLING_USER")
	@JsonProperty("samplingUser")
	private String samplingUser;
	/**
	* 抽样时间
	*/
	@Column(name = "SAMPLING_TIME")
	@JsonProperty("samplingTime")
	private Date samplingTime;
	/**
	* 还样人
	*/
	@Column(name = "RETURN_USER")
	@JsonProperty("returnUser")
	private String returnUser;
	/**
	* 还样交接人
	*/
	@Column(name = "RETURN_HO_USER")
	@JsonProperty("returnHoUser")
	private String returnHoUser;
	/**
	* 还样时间
	*/
	@Column(name = "RETURN_TIME")
	@JsonProperty("returnTime")
	private Date returnTime;
	/**
	* 检验数量
	*/
	@Column(name = "TEST_QTY")
	@JsonProperty("testQty")
	private BigDecimal testQty;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 抽样交接人
	*/
	@Column(name = "SAMPLING_HO_USER")
	@JsonProperty("samplingHoUser")
	private String samplingHoUser;
	/**
	* 品质状态  数据字典  QC_STATUS
	*/
	@Column(name = "QC_STATUS")
	@JsonProperty("qcStatus")
	private String qcStatus;
	/**
	* 是否检验
	*/
	@Column(name = "IS_INSPECT")
	@JsonProperty("isInspect")
	private String isInspect;
	/**
	* 是否FQC抽检
	*/
	@Column(name = "IS_FQC_CHECK")
	@JsonProperty("isFqcCheck")
	private String isFqcCheck;
	/**
	* 线体
	*/
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 检验单ID
	*/
	@Column(name = "DOC_ID")
	@JsonProperty("docId")
	private String docId;
	/**
	* 检验单号
	*/
	@BussVirtualColumn(alias = "T2DOC_NO")
	@JsonProperty("t2docNo")
	private String t2docNo;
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

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public BigDecimal getErrorQty() {
		return this.errorQty;
	}

	public void setErrorQty(BigDecimal errorQty) {
		this.errorQty = errorQty;
	}

	public BigDecimal getLossQty() {
		return this.lossQty;
	}

	public void setLossQty(BigDecimal lossQty) {
		this.lossQty = lossQty;
	}

	public String getTestStatus() {
		return this.testStatus;
	}

	public void setTestStatus(String testStatus) {
		this.testStatus = testStatus;
	}

	public String getTestUser() {
		return this.testUser;
	}

	public void setTestUser(String testUser) {
		this.testUser = testUser;
	}

	public Date getTestTime() {
		return this.testTime;
	}

	public void setTestTime(Date testTime) {
		this.testTime = testTime;
	}

	public String getHandle() {
		return this.handle;
	}

	public void setHandle(String handle) {
		this.handle = handle;
	}

	public BigDecimal getSamplingQty() {
		return this.samplingQty;
	}

	public void setSamplingQty(BigDecimal samplingQty) {
		this.samplingQty = samplingQty;
	}

	public String getSamplingFlag() {
		return this.samplingFlag;
	}

	public void setSamplingFlag(String samplingFlag) {
		this.samplingFlag = samplingFlag;
	}

	public String getSamplingUser() {
		return this.samplingUser;
	}

	public void setSamplingUser(String samplingUser) {
		this.samplingUser = samplingUser;
	}

	public Date getSamplingTime() {
		return this.samplingTime;
	}

	public void setSamplingTime(Date samplingTime) {
		this.samplingTime = samplingTime;
	}

	public String getReturnUser() {
		return this.returnUser;
	}

	public void setReturnUser(String returnUser) {
		this.returnUser = returnUser;
	}

	public String getReturnHoUser() {
		return this.returnHoUser;
	}

	public void setReturnHoUser(String returnHoUser) {
		this.returnHoUser = returnHoUser;
	}

	public Date getReturnTime() {
		return this.returnTime;
	}

	public void setReturnTime(Date returnTime) {
		this.returnTime = returnTime;
	}

	public BigDecimal getTestQty() {
		return this.testQty;
	}

	public void setTestQty(BigDecimal testQty) {
		this.testQty = testQty;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getSamplingHoUser() {
		return this.samplingHoUser;
	}

	public void setSamplingHoUser(String samplingHoUser) {
		this.samplingHoUser = samplingHoUser;
	}

	public String getQcStatus() {
		return this.qcStatus;
	}

	public void setQcStatus(String qcStatus) {
		this.qcStatus = qcStatus;
	}

	public String getIsInspect() {
		return this.isInspect;
	}

	public void setIsInspect(String isInspect) {
		this.isInspect = isInspect;
	}

	public String getIsFqcCheck() {
		return this.isFqcCheck;
	}

	public void setIsFqcCheck(String isFqcCheck) {
		this.isFqcCheck = isFqcCheck;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getDocId() {
		return this.docId;
	}

	public void setDocId(String docId) {
		this.docId = docId;
	}

	public String getT2docNo() {
		return this.t2docNo;
	}

	public void setT2docNo(String t2docNo) {
		this.t2docNo = t2docNo;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}