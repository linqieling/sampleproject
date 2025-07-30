
package com.more.mes.base.factorycalendar.func;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.factorycalendar.dao.FactoryCalendarDao;
import com.more.mes.base.factorycalendar.vo.CoCalendarStopTimeVo;
import com.more.mes.common.utils.tools.DataUtils;

public class CalendarStopTimeList implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	HttpServletRequest request = context.getRequest();
    	try {
    		CommModelService commModelService = context.getCommModelService(); 
    		//前端的查询条件对象
    		CommSearchDto commSearchDto = commModelService.getCommSearch(request);
    		// 分页对象
    		McPager page = commSearchDto.getMcPager();
        	//组织机构id
            String dataAuth =commSearchDto.getDataAuth();
            if(StrKit.isBlank(dataAuth)) {
            	dataAuth = context.getUserPrincipal().getDataAuth();
            }
            PagingResult pagingResult = null;
          //获取计划停线表头
     		String[] stopHeader = {"计划名称","时段类型","停线类型","开始时间","结束时间","每周计划日","备注"};
     		String[] stopField = {"planName","timeType","stopType","startTime","endTime","weekDay","memo"};
     		List<Map<String, Object>> stopMap = new ArrayList<Map<String,Object>>();
     		for(int i = 0; i < stopHeader.length; i++) {
     			Map<String, Object> map = new HashMap<String, Object>();
     			map.put("headerName", stopHeader[i]);
     			map.put("field", stopField[i]);
     			stopMap.add(map);
     		}
            FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
            String sql = "SELECT T.*,T1.VALUE AS stopType ,T2.VALUE AS timeType FROM T_CO_CALENDAR_STOP_TIME T "
    				+ "LEFT JOIN SY_DICT_VAL T1 ON T1.dict_code = 'STOP_TYPE' AND T.stop_type = T1.code "
    				+ "LEFT JOIN SY_DICT_VAL T2 ON T2.dict_code = 'TIME_TYPE' AND T.time_type = t2.code "
    				+ "WHERE T.DATA_AUTH = :dataAuth ";
            Map<String, Object> paramMap = new HashMap<String, Object>();
            paramMap.put("dataAuth", dataAuth);
            List<WhereDto> searchParaList = commSearchDto.getSearchParaList();
            if(CollectionUtils.isNotEmpty(searchParaList)) {
            	for(WhereDto whereDto :searchParaList) {
                	if(StrKit.isNotBlank(whereDto.getPageSearchColNo())) {	
                		if(whereDto.getPageSearchColNo().trim().equals("areaSn")) {
                			if(StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
                				sql += "and T.AREA_SN"+ DataUtils.getWhereCaseByMap(whereDto,
                        				paramMap);
							}
                		}	
                	}
               	}
            }
            pagingResult = context.getDaoSupport().pageForBeanList(sql,paramMap, page, CoCalendarStopTimeVo.class);
			List<CoCalendarStopTimeVo> items = pagingResult.getItems();
			for (CoCalendarStopTimeVo coCalendarStopTimeVo : items) {
				coCalendarStopTimeVo.setWeekDay(weekDayParse(coCalendarStopTimeVo.getWeekDay()));
			}

            return (T) DataUtils.resultPage(pagingResult,stopMap,null);
		} catch (Exception e) {
			// TODO: handle exception
			return (T) DataUtils.fail("查询失败"+e.getMessage());
		}
    	
	}

	private String weekDayParse(String weekDay) {
		String result = null;
		if (weekDay == null) {
			return result;
		}
		switch (weekDay) {
		case "1":
			result = "周一";
			break;
		case "2":
			result = "周二";
			break;
		case "3":
			result = "周三";
			break;
		case "4":
			result = "周四";
			break;
		case "5":
			result = "周五";
			break;
		case "6":
			result = "周六";
			break;
		case "7":
			result = "周日";
			break;
		default:
			result = weekDay;
			break;
		}

		return result;
	}
}
