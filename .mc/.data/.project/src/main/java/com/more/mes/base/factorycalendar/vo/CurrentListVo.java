package com.more.mes.base.factorycalendar.vo;

import java.util.Date;

public class CurrentListVo{
	//开始时间
	private Date startTime;
	//结束时间
	private Date endTime;
	//类型
	private String type;
	public Date getStartTime() {
		return startTime;
	}
	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}
	public Date getEndTime() {
		return endTime;
	}
	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	
}