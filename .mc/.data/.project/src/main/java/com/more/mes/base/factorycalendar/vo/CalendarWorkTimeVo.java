package com.more.mes.base.factorycalendar.vo;

import java.math.BigDecimal;
import java.util.Date;

import com.more.fw.api.buss.orm.model.BaseDomain;

/**
* 描述：PM-工厂日历工作时间模型
* @author luoqinghan
* 2022-09-07
*/
public class CalendarWorkTimeVo   implements BaseDomain  {

	/**
	* 创建时间
	*/
	private Date createTime;
	/**
	* 创建人
	*/
	private String createUser;
	/**
	* 组织机构
	*/
	private String dataAuth;
	/**
	* 部门
	*/
	private String deptId;
	/**
	* 修改时间
	*/
	private Date editTime;
	/**
	* 修改人
	*/
	private String editUser;
	/**
	* 主键
	*/
	private String id;
	/**
	* 日历ID
	*/
	private String calendarId;
	/**
	* 是否跨天 Y N
	*/
	private String crossDay;
	/**
	* 是否加班 Y N
	*/
	private String overtime;
	/**
	* 休息总时长（MIN）
	*/
	private BigDecimal restTotalTime;
	/**
	* 工作开始时间
	*/
	private Date workBegin;
	/**
	* 班别
	*/
	private String workClass;
	/**
	* 班别val
	*/
	private String workClassVal;
	/**
	* 工作结束时间
	*/
	private Date workEnd;
	/**
	* 时段
	*/
	private String workTime;
	/**
	* 班别类型
	*/
	private String workType;
	/**
	* 时段val
	*/
	private String workTimeVal;
	/**
	* 工作总时长（MIN）
	*/
	private BigDecimal workTotalTime;

	/**
	 * 开始日期
	 */
	private Date startDate;
	
	/**
	 * 结束日期
	 */
	private Date endDate;
	
	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public Date getEndDate() {
		return endDate;
	}

	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}

	public String getWorkType() {
		return workType;
	}

	public void setWorkType(String workType) {
		this.workType = workType;
	}

	public String getWorkClassVal() {
		return workClassVal;
	}

	public void setWorkClassVal(String workClassVal) {
		this.workClassVal = workClassVal;
	}

	public String getWorkTimeVal() {
		return workTimeVal;
	}

	public void setWorkTimeVal(String workTimeVal) {
		this.workTimeVal = workTimeVal;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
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

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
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

	
	public String getWorkClass() {
		return this.workClass;
	}

	public void setWorkClass(String workClass) {
		this.workClass = workClass;
	}

	public Date getWorkBegin() {
		return workBegin;
	}

	public void setWorkBegin(Date workBegin) {
		this.workBegin = workBegin;
	}

	public Date getWorkEnd() {
		return workEnd;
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


}