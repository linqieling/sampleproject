package com.more.mes.base.factorycalendar.vo;

import java.math.BigDecimal;
import java.util.Date;

/**
* 描述：工厂日历计划停线时间模型
* @author cwx
* 2022-09-02
*/
public class CoCalendarStopTimeVo{

	/**
	* 创建时间
	*/
	private Date createTime;
	/**
	* 创建人
    **/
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
	* 区域SN
	*/
	private String areaSn;
	/**
	* 区域类型
	*/
	private String areaType;
	/**
	* 结束时间
	*/
	private Date endTime;
	/**
	* 备注
	*/
	private String memo;
	/**
	* 停线计划名称
	*/
	private String planName;
	/**
	* 开始时间
	*/
	private Date startTime;
	/**
	* 停线类型
	*/
	private String stopType;
	/**
	* 停线类型
	*/
	private String stopTypeVal;
	/**
	* 时段类型
	*/
	private String timeType;
	/**
	* 时段类型
	*/
	private String timeTypeVal;
	/**
	* 总时长
	*/
	private BigDecimal totalTime;
	/**
	* 每周
	*/
	private String weekDay;
	public Date getCreateTime() {
		return createTime;
	}
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}
	public String getCreateUser() {
		return createUser;
	}
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}
	public String getDataAuth() {
		return dataAuth;
	}
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}
	public String getDeptId() {
		return deptId;
	}
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}
	public Date getEditTime() {
		return editTime;
	}
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}
	public String getEditUser() {
		return editUser;
	}
	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAreaSn() {
		return areaSn;
	}
	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}
	public String getAreaType() {
		return areaType;
	}
	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}
	
	public String getMemo() {
		return memo;
	}
	public void setMemo(String memo) {
		this.memo = memo;
	}
	public String getPlanName() {
		return planName;
	}
	public void setPlanName(String planName) {
		this.planName = planName;
	}
	
	public Date getEndTime() {
		return endTime;
	}
	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}
	public Date getStartTime() {
		return startTime;
	}
	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}
	public String getStopType() {
		return stopType;
	}
	public void setStopType(String stopType) {
		this.stopType = stopType;
	}
	public String getStopTypeVal() {
		return stopTypeVal;
	}
	public void setStopTypeVal(String stopTypeVal) {
		this.stopTypeVal = stopTypeVal;
	}
	public String getTimeType() {
		return timeType;
	}
	public void setTimeType(String timeType) {
		this.timeType = timeType;
	}
	public String getTimeTypeVal() {
		return timeTypeVal;
	}
	public void setTimeTypeVal(String timeTypeVal) {
		this.timeTypeVal = timeTypeVal;
	}
	public BigDecimal getTotalTime() {
		return totalTime;
	}
	public void setTotalTime(BigDecimal totalTime) {
		this.totalTime = totalTime;
	}
	public String getWeekDay() {
		return weekDay;
	}
	public void setWeekDay(String weekDay) {
		this.weekDay = weekDay;
	}
	
	

}