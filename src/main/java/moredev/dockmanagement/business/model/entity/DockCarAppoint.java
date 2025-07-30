package moredev.dockmanagement.business.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：车辆预约表模型
 * @author hqj
 * 2024-01-09
 */
@Table("T_DOCK_CAR_APPOINT")
@DataVersion
public class DockCarAppoint implements BaseDomain {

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
	* 车辆预约单号
	*/
	@Column(name = "APPOINT_DOC_NUM")
	@JsonProperty("appointDocNum")
	private String appointDocNum;
	/**
	* 预约类型
	*/
	@Column(name = "APPOINT_TYPE")
	@JsonProperty("appointType")
	private String appointType;
	/**
	* 姓名
	*/
	@Column(name = "NAME")
	@JsonProperty("name")
	private String name;
	/**
	* 手机号
	*/
	@Column(name = "PHONE")
	@JsonProperty("phone")
	private String phone;
	/**
	* 车牌号
	*/
	@Column(name = "CAR_NUMBER")
	@JsonProperty("carNumber")
	private String carNumber;
	/**
	* 车位ID
	*/
	@Column(name = "PARKING_PLACE_ID")
	@JsonProperty("parkingPlaceId")
	private String parkingPlaceId;
	/**
	* 单据号
	*/
	@Column(name = "CONNECT_DOC_NO")
	@JsonProperty("connectDocNo")
	private String connectDocNo;
	/**
	* 预约开始时间
	*/
	@Column(name = "APPOINT_BEGIN")
	@JsonProperty("appointBegin")
	private Date appointBegin;
	/**
	* 预约结束时间
	*/
	@Column(name = "APPOINT_END")
	@JsonProperty("appointEnd")
	private Date appointEnd;
	/**
	* 实际开始时间
	*/
	@Column(name = "REALTIME_BEGIN")
	@JsonProperty("realtimeBegin")
	private Date realtimeBegin;
	/**
	* 实际结束时间
	*/
	@Column(name = "REALTIME_END")
	@JsonProperty("realtimeEnd")
	private Date realtimeEnd;
	/**
	* 调度审核时间
	*/
	@Column(name = "DISPATCH_AUDIT_TIME")
	@JsonProperty("dispatchAuditTime")
	private Date dispatchAuditTime;
	/**
	* 调度审核人
	*/
	@Column(name = "DISPATCH_AUDIT_USER")
	@JsonProperty("dispatchAuditUser")
	private String dispatchAuditUser;
	/**
	* 门卫进出场审核人
	*/
	@Column(name = "DOORKEEPER_AUDIT_USER")
	@JsonProperty("doorkeeperAuditUser")
	private String doorkeeperAuditUser;
	/**
	* 审核状态
	*/
	@Column(name = "AUDIT_STATUS", defaultValue = "1")
	@JsonProperty("auditStatus")
	private String auditStatus;
	/**
	* 用户唯一识别码（微信小程序）
	*/
	@Column(name = "UNION_ID")
	@JsonProperty("unionId")
	private String unionId;
	/**
	* 原单ID（保留方便后续拓展）
	*/
	@Column(name = "PARENT_APPOINT_DOC_ID")
	@JsonProperty("parentAppointDocId")
	private String parentAppointDocId;
	/**
	* 微信指定小程序的唯一识别码（当前小程序）消息推送使用
	*/
	@Column(name = "OPEN_ID")
	@JsonProperty("openId")
	private String openId;
	/**
	* 备注
	*/
	@Column(name = "REMARKS")
	@JsonProperty("remarks")
	private String remarks;
	/**
	* 物流公司
	*/
	@Column(name = "LOGISTICS_COMPANY")
	@JsonProperty("logisticsCompany")
	private String logisticsCompany;
	/**
	* 单据来源
	*/
	@Column(name = "DOC_SOURCE")
	@JsonProperty("docSource")
	private String docSource;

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

	public String getAppointDocNum() {
		return this.appointDocNum;
	}

	public void setAppointDocNum(String appointDocNum) {
		this.appointDocNum = appointDocNum;
	}

	public String getAppointType() {
		return this.appointType;
	}

	public void setAppointType(String appointType) {
		this.appointType = appointType;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhone() {
		return this.phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getCarNumber() {
		return this.carNumber;
	}

	public void setCarNumber(String carNumber) {
		this.carNumber = carNumber;
	}

	public String getParkingPlaceId() {
		return this.parkingPlaceId;
	}

	public void setParkingPlaceId(String parkingPlaceId) {
		this.parkingPlaceId = parkingPlaceId;
	}

	public String getConnectDocNo() {
		return this.connectDocNo;
	}

	public void setConnectDocNo(String connectDocNo) {
		this.connectDocNo = connectDocNo;
	}

	public Date getAppointBegin() {
		return this.appointBegin;
	}

	public void setAppointBegin(Date appointBegin) {
		this.appointBegin = appointBegin;
	}

	public Date getAppointEnd() {
		return this.appointEnd;
	}

	public void setAppointEnd(Date appointEnd) {
		this.appointEnd = appointEnd;
	}

	public Date getRealtimeBegin() {
		return this.realtimeBegin;
	}

	public void setRealtimeBegin(Date realtimeBegin) {
		this.realtimeBegin = realtimeBegin;
	}

	public Date getRealtimeEnd() {
		return this.realtimeEnd;
	}

	public void setRealtimeEnd(Date realtimeEnd) {
		this.realtimeEnd = realtimeEnd;
	}

	public Date getDispatchAuditTime() {
		return this.dispatchAuditTime;
	}

	public void setDispatchAuditTime(Date dispatchAuditTime) {
		this.dispatchAuditTime = dispatchAuditTime;
	}

	public String getDispatchAuditUser() {
		return this.dispatchAuditUser;
	}

	public void setDispatchAuditUser(String dispatchAuditUser) {
		this.dispatchAuditUser = dispatchAuditUser;
	}

	public String getDoorkeeperAuditUser() {
		return this.doorkeeperAuditUser;
	}

	public void setDoorkeeperAuditUser(String doorkeeperAuditUser) {
		this.doorkeeperAuditUser = doorkeeperAuditUser;
	}

	public String getAuditStatus() {
		return this.auditStatus;
	}

	public void setAuditStatus(String auditStatus) {
		this.auditStatus = auditStatus;
	}

	public String getUnionId() {
		return this.unionId;
	}

	public void setUnionId(String unionId) {
		this.unionId = unionId;
	}

	public String getParentAppointDocId() {
		return this.parentAppointDocId;
	}

	public void setParentAppointDocId(String parentAppointDocId) {
		this.parentAppointDocId = parentAppointDocId;
	}

	public String getOpenId() {
		return this.openId;
	}

	public void setOpenId(String openId) {
		this.openId = openId;
	}

	public String getRemarks() {
		return this.remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getLogisticsCompany() {
		return this.logisticsCompany;
	}

	public void setLogisticsCompany(String logisticsCompany) {
		this.logisticsCompany = logisticsCompany;
	}

	public String getDocSource() {
		return this.docSource;
	}

	public void setDocSource(String docSource) {
		this.docSource = docSource;
	}


}