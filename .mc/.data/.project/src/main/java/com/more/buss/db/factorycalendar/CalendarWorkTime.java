package com.more.buss.db.factorycalendar;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM-工厂日历工作时间模型
 * @author luoqinghan
 * 2024-02-25
 */
@Table("T_CO_CALENDAR_WORKTIME")
@DataVersion
public class CalendarWorkTime implements BaseDomain {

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
	* 日历ID
	*/
	@Column(name = "CALENDAR_ID")
	@JsonProperty("calendarId")
	private String calendarId;
	/**
	* 是否跨天 Y N
	*/
	@Column(name = "CROSS_DAY")
	@JsonProperty("crossDay")
	private String crossDay;
	/**
	* 是否加班 Y N
	*/
	@Column(name = "OVERTIME")
	@JsonProperty("overtime")
	private String overtime;
	/**
	* 休息总时长（MIN）
	*/
	@Column(name = "REST_TOTAL_TIME")
	@JsonProperty("restTotalTime")
	private BigDecimal restTotalTime;
	/**
	* 工作开始时间
	*/
	@Column(name = "WORK_BEGIN")
	@JsonProperty("workBegin")
	private Date workBegin;
	/**
	* 班别
	*/
	@Column(name = "WORK_CLASS")
	@JsonProperty("workClass")
	private String workClass;
	/**
	* 工作结束时间
	*/
	@Column(name = "WORK_END")
	@JsonProperty("workEnd")
	private Date workEnd;
	/**
	* 时段
	*/
	@Column(name = "WORK_TIME")
	@JsonProperty("workTime")
	private String workTime;
	/**
	* 工作总时长（MIN）
	*/
	@Column(name = "WORK_TOTAL_TIME")
	@JsonProperty("workTotalTime")
	private BigDecimal workTotalTime;
	/**
	* 车间SN
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 班别类型
	*/
	@Column(name = "WORK_TYPE")
	@JsonProperty("workType")
	private String workType;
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

	public String getCalendarId() {
		return this.calendarId;
	}

	public void setCalendarId(String calendarId) {
		this.calendarId = calendarId;
	}

	public String getCrossDay() {
		return this.crossDay;
	}

	public void setCrossDay(String crossDay) {
		this.crossDay = crossDay;
	}

	public String getOvertime() {
		return this.overtime;
	}

	public void setOvertime(String overtime) {
		this.overtime = overtime;
	}

	public BigDecimal getRestTotalTime() {
		return this.restTotalTime;
	}

	public void setRestTotalTime(BigDecimal restTotalTime) {
		this.restTotalTime = restTotalTime;
	}

	public Date getWorkBegin() {
		return this.workBegin;
	}

	public void setWorkBegin(Date workBegin) {
		this.workBegin = workBegin;
	}

	public String getWorkClass() {
		return this.workClass;
	}

	public void setWorkClass(String workClass) {
		this.workClass = workClass;
	}

	public Date getWorkEnd() {
		return this.workEnd;
	}

	public void setWorkEnd(Date workEnd) {
		this.workEnd = workEnd;
	}

	public String getWorkTime() {
		return this.workTime;
	}

	public void setWorkTime(String workTime) {
		this.workTime = workTime;
	}

	public BigDecimal getWorkTotalTime() {
		return this.workTotalTime;
	}

	public void setWorkTotalTime(BigDecimal workTotalTime) {
		this.workTotalTime = workTotalTime;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getWorkType() {
		return this.workType;
	}

	public void setWorkType(String workType) {
		this.workType = workType;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}