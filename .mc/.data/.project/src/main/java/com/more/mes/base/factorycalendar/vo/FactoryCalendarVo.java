package com.more.mes.base.factorycalendar.vo;


import java.util.ArrayList;
import java.util.List;

public class FactoryCalendarVo{
	//工作时间
	private WokTimeVo workTime;
	// 停机时间
	private StopTimeVo stopTimeVo;
	//休息时间
	private RestTimeVo restTimeVo;
	
	private List<CurrentListVo> currentListVos = new ArrayList<CurrentListVo>();
	

	public List<CurrentListVo> getCurrentListVos() {
		return currentListVos;
	}

	public void setCurrentListVos(List<CurrentListVo> currentListVos) {
		this.currentListVos = currentListVos;
	}

	public StopTimeVo getStopTimeVo() {
		return stopTimeVo;
	}

	public void setStopTimeVo(StopTimeVo stopTimeVo) {
		this.stopTimeVo = stopTimeVo;
	}

	public RestTimeVo getRestTimeVo() {
		return restTimeVo;
	}

	public void setRestTimeVo(RestTimeVo restTimeVo) {
		this.restTimeVo = restTimeVo;
	}

	public WokTimeVo getWorkTime() {
		return workTime;
	}

	public void setWorkTime(WokTimeVo workTime) {
		this.workTime = workTime;
	}

	
	
	
}