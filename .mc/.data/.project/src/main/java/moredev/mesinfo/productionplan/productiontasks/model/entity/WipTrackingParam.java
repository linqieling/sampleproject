package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：产品相关参数信息表模型
 * @author cjf
 * 2024-02-25
 */
@Table("T_WIP_TRACKING_PARAM")
@DataVersion
public class WipTrackingParam implements BaseDomain {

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
	* 当前工序
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 当前工序ID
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
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 操作员
	*/
	@Column(name = "OPERATOR")
	@JsonProperty("operator")
	private String operator;
	/**
	* 参数编码
	*/
	@Column(name = "PARAM_CODE")
	@JsonProperty("paramCode")
	private String paramCode;
	/**
	* 参数名称
	*/
	@Column(name = "PARAM_NAME")
	@JsonProperty("paramName")
	private String paramName;
	/**
	* 参数值
	*/
	@Column(name = "PARAM_VALUE")
	@JsonProperty("paramValue")
	private String paramValue;
	/**
	* 产品SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 组别ID
	*/
	@Column(name = "SN_RELID")
	@JsonProperty("snRelid")
	private String snRelid;
	/**
	* 工作中心ID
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

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getOperator() {
		return this.operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public String getParamCode() {
		return this.paramCode;
	}

	public void setParamCode(String paramCode) {
		this.paramCode = paramCode;
	}

	public String getParamName() {
		return this.paramName;
	}

	public void setParamName(String paramName) {
		this.paramName = paramName;
	}

	public String getParamValue() {
		return this.paramValue;
	}

	public void setParamValue(String paramValue) {
		this.paramValue = paramValue;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getSnRelid() {
		return this.snRelid;
	}

	public void setSnRelid(String snRelid) {
		this.snRelid = snRelid;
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