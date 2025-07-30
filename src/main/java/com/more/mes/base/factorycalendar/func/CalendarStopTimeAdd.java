package com.more.mes.base.factorycalendar.func;

import com.more.buss.db.factorycalendar.CoCalendarStopTime;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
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

public class CalendarStopTimeAdd implements FuncService {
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
        FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
        try {
            //获取日历名称
            String planName = dataByWeb.get("planName");
            if (StrKit.isEmpty(planName)) {
                return (T) Result.fail(ServiceFacade.getMessageSource().getProText("日历名称不能为空", "default_module"));
            }
            if (factoryCalendarDao.countStopCalendarByName(planName, dataAuth, null) > 0) {
                return (T) Result.fail(ServiceFacade.getMessageSource().getProText("计划名称不能重复", "default_module"));
            }
			// 如果时间类型是1（指定时间段），则开始和结束时间不能为空，否则时间类型就是2（按周），开始和结束时间为空
            String timeType = dataByWeb.get("timeType");
            String startTime = dataByWeb.get("startTime");
            if (StrKit.equals(timeType, "1") && StrKit.isEmpty(startTime)) {
                return (T) Result.fail(ServiceFacade.getMessageSource().getProText("起始时间不能为空", "default_module"));
            }
            Date startDate = StrKit.equals(timeType, "1") ? df.parse(startTime) : null;
            String endTime = dataByWeb.get("endTime");
            if (StrKit.equals(timeType, "1") && StrKit.isEmpty(endTime)) {
                return (T) Result.fail(ServiceFacade.getMessageSource().getProText("结束时间不能为空", "default_module"));
            }
            Date endDate = StrKit.equals(timeType, "1") ? df.parse(endTime) : null;
            if (StrKit.equals(timeType, "1") && DateKit.compare(startDate, endDate) > 0) {
                return (T) Result.fail(ServiceFacade.getMessageSource().getProText("起始时间不能大于结束时间", "default_module"));
            }
            String stopType = dataByWeb.get("stopType");
            if (StrKit.isEmpty(stopType)) {
                return (T) Result.fail(ServiceFacade.getMessageSource().getProText("停线类型不能为空", "default_module"));
            }
            if (StrKit.isEmpty(stopType)) {
                return (T) Result.fail(ServiceFacade.getMessageSource().getProText("时段类型不能为空", "default_module"));
            }
            String workDay = dataByWeb.get("weekDay");
            //备注
            String memo = dataByWeb.get("memo");
            //车间SN
            String areaSn = dataByWeb.get("areaSn");
            // 车间类型
            String areaType = dataByWeb.get("areaType");
            CoCalendarStopTime coCalendarStopTime = new CoCalendarStopTime();
            coCalendarStopTime.setId(IdKit.randomUUID().replaceAll("-", ""));
            coCalendarStopTime.setDataAuth(dataAuth);
            coCalendarStopTime.setCreateTime(new Date());
            coCalendarStopTime.setCreateUser(userId);
            coCalendarStopTime.setPlanName(planName);
            coCalendarStopTime.setAreaSn(areaSn);
            coCalendarStopTime.setStartTime(startDate);
            coCalendarStopTime.setEndTime(endDate);
            coCalendarStopTime.setStopType(stopType);
            coCalendarStopTime.setTimeType(timeType);
            coCalendarStopTime.setWeekDay(workDay);
            coCalendarStopTime.setMemo(memo);
            coCalendarStopTime.setAreaType(areaType);
            context.getDaoSupport().insert(coCalendarStopTime);
            return (T) Result.success("添加成功");
        } catch (Exception e) {
            return (T) Result.fail("添加失败" + e.toString());
        }

    }
}
