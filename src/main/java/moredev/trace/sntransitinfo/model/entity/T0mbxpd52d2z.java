package moredev.trace.sntransitinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：产品过站详情虚拟表模型
 * @author lql
 * 2025-11-12
 */
@BussVirtualTable
@DataVersion
public class T0mbxpd52d2z {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 创建人ID
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人ID
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 修改时间
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* CUST_ID
	*/
	@BussVirtualColumn(alias = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* ERROR_FLAG
	*/
	@BussVirtualColumn(alias = "ERROR_FLAG")
	@JsonProperty("errorFlag")
	private String errorFlag;
	/**
	* 工序编码
	*/
	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 工序ID
	*/
	@BussVirtualColumn(alias = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 工序名称
	*/
	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 工序顺序
	*/
	@BussVirtualColumn(alias = "GROUP_SEQ")
	@JsonProperty("groupSeq")
	private BigDecimal groupSeq;
	/**
	* IN_TIME
	*/
	@BussVirtualColumn(alias = "IN_TIME")
	@JsonProperty("inTime")
	private Date inTime;
	/**
	* IS_REWORK
	*/
	@BussVirtualColumn(alias = "IS_REWORK")
	@JsonProperty("isRework")
	private String isRework;
	/**
	* IS_SCRAP
	*/
	@BussVirtualColumn(alias = "IS_SCRAP")
	@JsonProperty("isScrap")
	private String isScrap;
	/**
	* LINK_QTY
	*/
	@BussVirtualColumn(alias = "LINK_QTY")
	@JsonProperty("linkQty")
	private BigDecimal linkQty;
	/**
	* MODEL_CODE_ID
	*/
	@BussVirtualColumn(alias = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* NG_QTY
	*/
	@BussVirtualColumn(alias = "NG_QTY")
	@JsonProperty("ngQty")
	private BigDecimal ngQty;
	/**
	* OPERATOR
	*/
	@BussVirtualColumn(alias = "OPERATOR")
	@JsonProperty("operator")
	private String operator;
	/**
	* PROJECT_ID
	*/
	@BussVirtualColumn(alias = "PROJECT_ID")
	@JsonProperty("projectId")
	private String projectId;
	/**
	* 产品批次
	*/
	@BussVirtualColumn(alias = "PRO_LOT")
	@JsonProperty("proLot")
	private String proLot;
	/**
	* 产品数量
	*/
	@BussVirtualColumn(alias = "PRO_QTY")
	@JsonProperty("proQty")
	private BigDecimal proQty;
	/**
	* 产品SN
	*/
	@BussVirtualColumn(alias = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* ROUTE_END
	*/
	@BussVirtualColumn(alias = "ROUTE_END")
	@JsonProperty("routeEnd")
	private String routeEnd;
	/**
	* SCRAP_QTY
	*/
	@BussVirtualColumn(alias = "SCRAP_QTY")
	@JsonProperty("scrapQty")
	private BigDecimal scrapQty;
	/**
	* SC_END
	*/
	@BussVirtualColumn(alias = "SC_END")
	@JsonProperty("scEnd")
	private String scEnd;
	/**
	* SN_RELID
	*/
	@BussVirtualColumn(alias = "SN_RELID")
	@JsonProperty("snRelid")
	private String snRelid;
	/**
	* SN_TYPE
	*/
	@BussVirtualColumn(alias = "SN_TYPE")
	@JsonProperty("snType")
	private String snType;
	/**
	* TECH_ID
	*/
	@BussVirtualColumn(alias = "TECH_ID")
	@JsonProperty("techId")
	private String techId;
	/**
	* TEST_COUNT
	*/
	@BussVirtualColumn(alias = "TEST_COUNT")
	@JsonProperty("testCount")
	private BigDecimal testCount;
	/**
	* WORK_STATIONID
	*/
	@BussVirtualColumn(alias = "WORK_STATIONID")
	@JsonProperty("workStationid")
	private String workStationid;
	/**
	* WORK_STATIONSN
	*/
	@BussVirtualColumn(alias = "WORK_STATIONSN")
	@JsonProperty("workStationsn")
	private String workStationsn;
	/**
	* WT_ID
	*/
	@BussVirtualColumn(alias = "WT_ID")
	@JsonProperty("wtId")
	private String wtId;
	/**
	* DATA_VERSION
	*/
	@BussVirtualColumn(alias = "DATA_VERSION")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 检测时间
	*/
	@BussVirtualColumn(alias = "TEST_TIME")
	@JsonProperty("testTime")
	private Date testTime;
	/**
	* 检测结果
	*/
	@BussVirtualColumn(alias = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* TEST_USER_ID
	*/
	@BussVirtualColumn(alias = "TEST_USER_ID")
	@JsonProperty("testUserId")
	private String testUserId;
	/**
	* 检测登录名
	*/
	@BussVirtualColumn(alias = "TEST_LOGIN_NAME")
	@JsonProperty("testLoginName")
	private String testLoginName;
	/**
	* 检测姓名
	*/
	@BussVirtualColumn(alias = "TEST_NAME")
	@JsonProperty("testName")
	private String testName;
	/**
	* 创建人登录名
	*/
	@BussVirtualColumn(alias = "CREATE_USER_LOGIN_NAME")
	@JsonProperty("createUserLoginName")
	private String createUserLoginName;
	/**
	* 创建人姓名
	*/
	@BussVirtualColumn(alias = "CREATE_USER_NAME")
	@JsonProperty("createUserName")
	private String createUserName;
	/**
	* 物料代码
	*/
	@BussVirtualColumn(alias = "CB_ITEM_CODE")
	@JsonProperty("cbItemCode")
	private String cbItemCode;
	/**
	* 计划数量
	*/
	@BussVirtualColumn(alias = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 工单状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 产出数量
	*/
	@BussVirtualColumn(alias = "OUTPUT_QTY")
	@JsonProperty("outputQty")
	private BigDecimal outputQty;
	/**
	* 投入数量
	*/
	@BussVirtualColumn(alias = "INPUT_QTY")
	@JsonProperty("inputQty")
	private BigDecimal inputQty;
	/**
	* 车间
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getErrorFlag() {
		return this.errorFlag;
	}

	public void setErrorFlag(String errorFlag) {
		this.errorFlag = errorFlag;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupId() {
		return this.groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public BigDecimal getGroupSeq() {
		return this.groupSeq;
	}

	public void setGroupSeq(BigDecimal groupSeq) {
		this.groupSeq = groupSeq;
	}

	public Date getInTime() {
		return this.inTime;
	}

	public void setInTime(Date inTime) {
		this.inTime = inTime;
	}

	public String getIsRework() {
		return this.isRework;
	}

	public void setIsRework(String isRework) {
		this.isRework = isRework;
	}

	public String getIsScrap() {
		return this.isScrap;
	}

	public void setIsScrap(String isScrap) {
		this.isScrap = isScrap;
	}

	public BigDecimal getLinkQty() {
		return this.linkQty;
	}

	public void setLinkQty(BigDecimal linkQty) {
		this.linkQty = linkQty;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public BigDecimal getNgQty() {
		return this.ngQty;
	}

	public void setNgQty(BigDecimal ngQty) {
		this.ngQty = ngQty;
	}

	public String getOperator() {
		return this.operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public String getProjectId() {
		return this.projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getProLot() {
		return this.proLot;
	}

	public void setProLot(String proLot) {
		this.proLot = proLot;
	}

	public BigDecimal getProQty() {
		return this.proQty;
	}

	public void setProQty(BigDecimal proQty) {
		this.proQty = proQty;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getRouteEnd() {
		return this.routeEnd;
	}

	public void setRouteEnd(String routeEnd) {
		this.routeEnd = routeEnd;
	}

	public BigDecimal getScrapQty() {
		return this.scrapQty;
	}

	public void setScrapQty(BigDecimal scrapQty) {
		this.scrapQty = scrapQty;
	}

	public String getScEnd() {
		return this.scEnd;
	}

	public void setScEnd(String scEnd) {
		this.scEnd = scEnd;
	}

	public String getSnRelid() {
		return this.snRelid;
	}

	public void setSnRelid(String snRelid) {
		this.snRelid = snRelid;
	}

	public String getSnType() {
		return this.snType;
	}

	public void setSnType(String snType) {
		this.snType = snType;
	}

	public String getTechId() {
		return this.techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public BigDecimal getTestCount() {
		return this.testCount;
	}

	public void setTestCount(BigDecimal testCount) {
		this.testCount = testCount;
	}

	public String getWorkStationid() {
		return this.workStationid;
	}

	public void setWorkStationid(String workStationid) {
		this.workStationid = workStationid;
	}

	public String getWorkStationsn() {
		return this.workStationsn;
	}

	public void setWorkStationsn(String workStationsn) {
		this.workStationsn = workStationsn;
	}

	public String getWtId() {
		return this.wtId;
	}

	public void setWtId(String wtId) {
		this.wtId = wtId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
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

	public String getTestUserId() {
		return this.testUserId;
	}

	public void setTestUserId(String testUserId) {
		this.testUserId = testUserId;
	}

	public String getTestLoginName() {
		return this.testLoginName;
	}

	public void setTestLoginName(String testLoginName) {
		this.testLoginName = testLoginName;
	}

	public String getTestName() {
		return this.testName;
	}

	public void setTestName(String testName) {
		this.testName = testName;
	}

	public String getCreateUserLoginName() {
		return this.createUserLoginName;
	}

	public void setCreateUserLoginName(String createUserLoginName) {
		this.createUserLoginName = createUserLoginName;
	}

	public String getCreateUserName() {
		return this.createUserName;
	}

	public void setCreateUserName(String createUserName) {
		this.createUserName = createUserName;
	}

	public String getCbItemCode() {
		return this.cbItemCode;
	}

	public void setCbItemCode(String cbItemCode) {
		this.cbItemCode = cbItemCode;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getOutputQty() {
		return this.outputQty;
	}

	public void setOutputQty(BigDecimal outputQty) {
		this.outputQty = outputQty;
	}

	public BigDecimal getInputQty() {
		return this.inputQty;
	}

	public void setInputQty(BigDecimal inputQty) {
		this.inputQty = inputQty;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}


}