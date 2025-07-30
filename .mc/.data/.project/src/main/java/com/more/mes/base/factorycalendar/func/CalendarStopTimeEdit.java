package com.more.mes.base.factorycalendar.func;

import com.more.buss.db.factorycalendar.CoCalendarStopTime;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.factorycalendar.dao.FactoryCalendarDao;
import com.more.mes.common.utils.tools.DataUtils;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class CalendarStopTimeEdit implements FuncService {

    private Logger logging = LoggerFactory.getLogger(This.class);

    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    /**
     * 操作功能类源码
     *
     * @return T
     * @context 业务模型相关请求上下文
     */
    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        //获取前端传过来的数据
        Map<String, String> dataByWeb = DataUtils.getDataByWeb(context);
        String dataAuth = context.getUserPrincipal().getDataAuth();
        String userId = context.getUserPrincipal().getUserId();
        try {
            String id = dataByWeb.get("id");
            //获取停机时间信息
            FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
            CoCalendarStopTime stopCalendar = factoryCalendarDao.getStopCalendar(id, dataAuth);
            //修改信息
            //获取日历名称
            String planName = dataByWeb.get("planName");
            if (StrKit.isEmpty(planName)) {
                return (T) Result.fail("日历名称不能为空");
            }
            if (factoryCalendarDao.countStopCalendarByName(planName, dataAuth, id) > 0) {
                return (T) Result.fail(ServiceFacade.getMessageSource().getProText("计划名称不能重复", "default_module"));
            }
            // 如果时间类型是1（指定时间段），则开始和结束时间不能为空，否则时间类型就是2（按周），开始和结束时间为空
            String timeType = dataByWeb.get("timeType");
            String startTime = dataByWeb.get("startTime");
            if (StrKit.equals(timeType, "1") && StrKit.isEmpty(startTime)) {
                return (T) Result.fail("起始时间不能为空");
            }
            Date startDate = StrKit.equals(timeType, "1") ? df.parse(startTime) : null;
            String endTime = dataByWeb.get("endTime");
            if (StrKit.equals(timeType, "1") && StrKit.isEmpty(endTime)) {
                return (T) Result.fail("结束时间不能为空");
            }
            Date endDate = StrKit.equals(timeType, "1") ? df.parse(endTime) : null;
            String stopType = dataByWeb.get("stopType");
            if (StrKit.isEmpty(stopType)) {
                return (T) Result.fail("停线类型不能为空");
            }
            if (StrKit.isEmpty(stopType)) {
                return (T) Result.fail("时段类型不能为空");
            }
            String workDay = dataByWeb.get("weekDay");
            //备注
            String memo = dataByWeb.get("memo");
            stopCalendar.setEditTime(new Date());
            stopCalendar.setEditUser(userId);
            stopCalendar.setPlanName(planName);
            stopCalendar.setStartTime(startDate);
            stopCalendar.setEndTime(endDate);
            stopCalendar.setStopType(stopType);
            stopCalendar.setTimeType(timeType);
            stopCalendar.setWeekDay(workDay);
            stopCalendar.setMemo(memo);
            context.getDaoSupport().update(stopCalendar);
            return (T) Result.success("修改成功");
        } catch (Exception e) {
            // TODO: handle exception
            return (T) Result.fail("修改失败" + e.getMessage());
        }
    }
}
