package com.more.mes.base.factorycalendar.vo;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.factorycalendar.CalendarRestTime;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import net.bytebuddy.asm.Advice.This;

public class RestTimeVo{
	//表头
	private List<Map<String, Object>> titleHandler;
		
	private List<CalendarRestTime> data = new ArrayList<CalendarRestTime>();

	public List<Map<String, Object>> getTitleHandler() {
		return titleHandler;
	}

	public void setTitleHandler(List<Map<String, Object>> titleHandler) {
		this.titleHandler = titleHandler;
	}

	public List<CalendarRestTime> getData() {
		return data;
	}

	public void setData(List<CalendarRestTime> data) {
		this.data = data;
	}
}