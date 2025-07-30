package com.more.buss.db.factorycalendar;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM-工厂日历主表模型
 * @author cwx
 * 2024-02-25
 */
@Table("T_CO_CALENDAR")
@DataVersion
public class Calendar implements BaseDomain {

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
	* 区域编码
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 区域类型
	*/
	@Column(name = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;
	/**
	* 日历名称
	*/
	@Column(name = "CALENDAR_NAME")
	@JsonProperty("calendarName")
	private String calendarName;
	/**
	* 结束日期
	*/
	@Column(name = "END_DATE")
	@JsonProperty("endDate")
	private Date endDate;
	/**
	* 日历默认标志
	*/
	@Column(name = "IS_DEFAULT")
	@JsonProperty("isDefault")
	private String isDefault;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 开始月份
	*/
	@Column(name = "MONTH_BEGIN")
	@JsonProperty("monthBegin")
	private String monthBegin;
	/**
	* 结束月份
	*/
	@Column(name = "MONTH_END")
	@JsonProperty("monthEnd")
	private String monthEnd;
	/**
	* 周六上班 Y N
	*/
	@Column(name = "SAT_WORK")
	@JsonProperty("satWork")
	private String satWork;
	/**
	* 开始日期
	*/
	@Column(name = "START_DATE")
	@JsonProperty("startDate")
	private Date startDate;
	/**
	* 周日上班 Y N
	*/
	@Column(name = "SUN_WORK")
	@JsonProperty("sunWork")
	private String sunWork;
	/**
	* 周起始日
	*/
	@Column(name = "WEEK_BEGIN")
	@JsonProperty("weekBegin")
	private String weekBegin;
	/**
	* 线体
	*/
	@BussVirtualColumn(alias = "T2AREA_SN")
	@JsonProperty("t2areaSn")
	private String t2areaSn;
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

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaType() {
		return this.areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}

	public String getCalendarName() {
		return this.calendarName;
	}

	public void setCalendarName(String calendarName) {
		this.calendarName = calendarName;
	}

	public Date getEndDate() {
		return this.endDate;
	}

	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}

	public String getIsDefault() {
		return this.isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getMonthBegin() {
		return this.monthBegin;
	}

	public void setMonthBegin(String monthBegin) {
		this.monthBegin = monthBegin;
	}

	public String getMonthEnd() {
		return this.monthEnd;
	}

	public void setMonthEnd(String monthEnd) {
		this.monthEnd = monthEnd;
	}

	public String getSatWork() {
		return this.satWork;
	}

	public void setSatWork(String satWork) {
		this.satWork = satWork;
	}

	public Date getStartDate() {
		return this.startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public String getSunWork() {
		return this.sunWork;
	}

	public void setSunWork(String sunWork) {
		this.sunWork = sunWork;
	}

	public String getWeekBegin() {
		return this.weekBegin;
	}

	public void setWeekBegin(String weekBegin) {
		this.weekBegin = weekBegin;
	}

	public String getT2areaSn() {
		return this.t2areaSn;
	}

	public void setT2areaSn(String t2areaSn) {
		this.t2areaSn = t2areaSn;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}