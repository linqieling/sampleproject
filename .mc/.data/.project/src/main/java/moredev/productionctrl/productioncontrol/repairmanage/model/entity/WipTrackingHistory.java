package moredev.productionctrl.productioncontrol.repairmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：产品在制历史记录模型
 * @author csj
 * 2024-02-25
 */
@Table("T_WIP_TRACKING_HISTORY")
@DataVersion
public class WipTrackingHistory implements BaseDomain {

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
	* 客户编码
	*/
	@Column(name = "CUST_CODE")
	@JsonProperty("custCode")
	private String custCode;
	/**
	* 品质状态 0正常 1不良 2维修 3报废
	*/
	@Column(name = "ERROR_FLAG")
	@JsonProperty("errorFlag")
	private String errorFlag;
	/**
	* 当前工序
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 流程工序ID（T_CO_TECHNICS_ROUTE_GROUP）
	*/
	@Column(name = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 当前工序顺序
	*/
	@Column(name = "GROUP_SEQ")
	@JsonProperty("groupSeq")
	private BigDecimal groupSeq;
	/**
	* 过站时间
	*/
	@Column(name = "IN_TIME")
	@JsonProperty("inTime")
	private Date inTime;
	/**
	* 是否返工（Y、N）
	*/
	@Column(name = "IS_REWORK")
	@JsonProperty("isRework")
	private String isRework;
	/**
	* 是否报废（Y、N）
	*/
	@Column(name = "IS_SCRAP")
	@JsonProperty("isScrap")
	private String isScrap;
	/**
	* 产品批次
	*/
	@Column(name = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 关联数量
	*/
	@Column(name = "LINK_QTY")
	@JsonProperty("linkQty")
	private BigDecimal linkQty;
	/**
	* 产品料号ID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 下个工序
	*/
	@Column(name = "NEXT_GROUP_CODE")
	@JsonProperty("nextGroupCode")
	private String nextGroupCode;
	/**
	* 下个工序顺序
	*/
	@Column(name = "NEXT_GROUP_SEQ")
	@JsonProperty("nextGroupSeq")
	private BigDecimal nextGroupSeq;
	/**
	* 不良数量
	*/
	@Column(name = "NG_QTY")
	@JsonProperty("ngQty")
	private BigDecimal ngQty;
	/**
	* 操作员
	*/
	@Column(name = "OPERATOR")
	@JsonProperty("operator")
	private String operator;
	/**
	* 产品数量
	*/
	@Column(name = "PRO_QTY")
	@JsonProperty("proQty")
	private BigDecimal proQty;
	/**
	* 产品SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 流程结束（Y、N）
	*/
	@Column(name = "ROUTE_END")
	@JsonProperty("routeEnd")
	private String routeEnd;
	/**
	* 报废数量
	*/
	@Column(name = "SCRAP_QTY")
	@JsonProperty("scrapQty")
	private BigDecimal scrapQty;
	/**
	* 单面结束（Y、N）
	*/
	@Column(name = "SC_END")
	@JsonProperty("scEnd")
	private String scEnd;
	/**
	* 组别ID
	*/
	@Column(name = "SN_RELID")
	@JsonProperty("snRelid")
	private String snRelid;
	/**
	* SN类型 数据字典 SN_TYPE
	*/
	@Column(name = "SN_TYPE")
	@JsonProperty("snType")
	private String snType;
	/**
	* 当前工序测试次数
	*/
	@Column(name = "TEST_COUNT")
	@JsonProperty("testCount")
	private BigDecimal testCount;
	/**
	* 工作中心
	*/
	@Column(name = "WORK_STATIONID")
	@JsonProperty("workStationid")
	private String workStationid;
	/**
	* 工作中心SN
	*/
	@Column(name = "WORK_STATIONSN")
	@JsonProperty("workStationsn")
	private String workStationsn;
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

	public String getCustCode() {
		return this.custCode;
	}

	public void setCustCode(String custCode) {
		this.custCode = custCode;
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

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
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

	public String getNextGroupCode() {
		return this.nextGroupCode;
	}

	public void setNextGroupCode(String nextGroupCode) {
		this.nextGroupCode = nextGroupCode;
	}

	public BigDecimal getNextGroupSeq() {
		return this.nextGroupSeq;
	}

	public void setNextGroupSeq(BigDecimal nextGroupSeq) {
		this.nextGroupSeq = nextGroupSeq;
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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}