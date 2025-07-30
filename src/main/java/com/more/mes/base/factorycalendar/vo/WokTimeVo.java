package com.more.mes.base.factorycalendar.vo;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import net.bytebuddy.asm.Advice.This;

/**
 * 工程日历图表vo对象
 * @author 罗青寒
 *
 */
public class WokTimeVo{
	
	//表头
	private List<Map<String, Object>> titleHandler;
	
	private List<CalendarWorkTimeVo> data = new ArrayList<CalendarWorkTimeVo>();

	public List<Map<String, Object>> getTitleHandler() {
		return titleHandler;
	}

	public void setTitleHandler(List<Map<String, Object>> titleHandler) {
		this.titleHandler = titleHandler;
	}

	public List<CalendarWorkTimeVo> getData() {
		return data;
	}

	public void setData(List<CalendarWorkTimeVo> data) {
		this.data = data;
	}

}