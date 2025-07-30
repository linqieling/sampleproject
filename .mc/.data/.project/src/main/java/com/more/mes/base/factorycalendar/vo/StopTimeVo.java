package com.more.mes.base.factorycalendar.vo;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.factorycalendar.CalendarRestTime;
import com.more.buss.db.factorycalendar.CoCalendarStopTime;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import net.bytebuddy.asm.Advice.This;

public class StopTimeVo{
	//表头
	private List<Map<String, Object>> titleHandler;
			
	private List<CoCalendarStopTimeVo> data = new ArrayList<CoCalendarStopTimeVo>();

	public List<Map<String, Object>> getTitleHandler() {
		return titleHandler;
	}

	public void setTitleHandler(List<Map<String, Object>> titleHandler) {
		this.titleHandler = titleHandler;
	}

	public List<CoCalendarStopTimeVo> getData() {
		return data;
	}

	public void setData(List<CoCalendarStopTimeVo> data) {
		this.data = data;
	}
}