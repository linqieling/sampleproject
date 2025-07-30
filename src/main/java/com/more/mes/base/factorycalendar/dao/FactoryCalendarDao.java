package com.more.mes.base.factorycalendar.dao;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.factorycalendar.Calendar;
import com.more.buss.db.factorycalendar.CalendarRestTime;
import com.more.buss.db.factorycalendar.CalendarWorkTime;
import com.more.buss.db.factorycalendar.CoCalendarStopTime;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.factorycalendar.vo.AreaVo;
import com.more.mes.base.factorycalendar.vo.CalendarWorkTimeVo;
import com.more.mes.base.factorycalendar.vo.CoCalendarStopTimeVo;
import com.more.mes.base.factorycalendar.vo.DeptVo;

import cn.hutool.core.collection.CollectionUtil;
import moredev.common.cls.commonmode.CommonDao;

public class FactoryCalendarDao extends CommonDao {
    private Logger logger = LoggerFactory.getLogger(this.getClass());
    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 查询组织机构数据
     *
     * @param dataAuth
     */
    public List<DeptVo> getDept(String dataAuth) {
        List<DeptVo> deptList = new ArrayList<DeptVo>();
        // 查询组织机构
        String sql = "SELECT id AS id, name AS authName,dep_sn AS authCode,is_auth AS areaType FROM SY_DEPT WHERE IS_AUTH = '1' AND ID = ?";
        DeptVo deptVo = daoSupport.queryForBean(sql, new Object[]{dataAuth}, DeptVo.class);
        // 查询车间数据
        String areaSql = "SELECT id AS id ,area_name AS areaName,area_sn AS areaCode ,'2' AS areaType FROM T_CO_AREA WHERE DATA_AUTH =? AND AREA_TYPE = '0' ";
        List<AreaVo> areaList = daoSupport.queryForBeanList(areaSql, new Object[]{deptVo.getId()}, AreaVo.class);
        for (AreaVo areaVo : areaList) {
            String selectSql = "SELECT id AS id ,area_name AS areaName,area_sn AS areaCode ,'3' AS areaType"
                    + " FROM T_CO_AREA WHERE DATA_AUTH =? AND PARENT_ID =?";
            areaVo.setChildren(daoSupport.queryForBeanList(selectSql,
                    new Object[]{deptVo.getId(), areaVo.getId()}, AreaVo.class));
        }
        deptVo.setChildren(areaList);
        deptList.add(deptVo);
        return deptList;
    }

    /**
     * 查询工作时间
     *
     * @param dataAuth
     * @param areaSn
     * @param nowTime
     * @return list
     */
    public List<CalendarWorkTimeVo> getClaenCalendarWorkTimes(String dataAuth, String areaSn, List<String> calendarIds) {
        String sql = "SELECT T.ID AS id,T.work_class AS workClass ,T1.value AS workClassVal , T.work_begin AS workBegin , "
                + "T.work_end AS workEnd, T.work_time AS workTime,T2.value AS workTimeVal , T.overtime AS overtime,T.CROSS_DAY AS crossDay,"
                + "T3.START_DATE AS startDate,T3.END_DATE AS endDate "
                + "FROM T_CO_CALENDAR_WORKTIME T "
                + "LEFT JOIN SY_DICT_VAL T1 ON T1.dict_code = 'CALW_GROUP' AND T1.code = T.work_class "
                + "LEFT JOIN SY_DICT_VAL T2 ON T2.dict_code = 'CALW_TIME' AND T2.code = t.work_time "
                + "LEFT JOIN T_CO_CALENDAR T3 ON T.CALENDAR_ID = T3.ID "
                + "WHERE T.AREA_SN = ? AND T.CALENDAR_ID = ? ";
        List<CalendarWorkTimeVo> calendarWorkTimeVos = new ArrayList<CalendarWorkTimeVo>();
        if (CollectionUtil.isNotEmpty(calendarIds)) {
            for (String id : calendarIds) {
                List<CalendarWorkTimeVo> calendarWorkTimeList = daoSupport.queryForBeanList(sql, new Object[]{areaSn, id}, CalendarWorkTimeVo.class);
                calendarWorkTimeVos.addAll(calendarWorkTimeList);
            }
        }
        return calendarWorkTimeVos;
    }

    /**
     * 查询修改时间
     *
     * @param nowTime
     * @return list
     */
    public List<CalendarRestTime> getCalendarRestTime(List<String> calendarIds, String dataAuth) {
        String sql = "SELECT * FROM T_CO_CALENDAR_RESTTIME WHERE WORK_ID = ? AND DATA_AUTH =?";
        List<CalendarRestTime> calendarRestTimeList = new ArrayList<CalendarRestTime>();
        if (CollectionUtil.isNotEmpty(calendarIds)) {
            for (String id : calendarIds) {
                List<CalendarRestTime> calendarRestTimes = daoSupport.queryForBeanList(sql, new Object[]{id, dataAuth}, CalendarRestTime.class);
                calendarRestTimeList.addAll(calendarRestTimes);
            }
        }
        return calendarRestTimeList;
    }

    /**
     * 查询修改时间
     *
     * @param nowTime
     * @return list
     */
    public List<CoCalendarStopTimeVo> getStopTimes(List<String> calendarIds, String dataAuth, String areaSn) {
        String sql = "SELECT T.*,T1.VALUE AS stopType ,T2.VALUE AS timeType,T.STOP_TYPE AS stopTypeVal,T.TIME_TYPE AS timeTypeVal FROM T_CO_CALENDAR_STOP_TIME T "
                + "LEFT JOIN SY_DICT_VAL T1 ON T1.dict_code = 'STOP_TYPE' AND T.stop_type = T1.code "
                + "LEFT JOIN SY_DICT_VAL T2 ON T2.dict_code = 'TIME_TYPE' AND T.time_type = t2.code "
                + "WHERE T.AREA_SN = ? AND T.DATA_AUTH = ? ";

        List<CoCalendarStopTimeVo> calendarStopTimeList = daoSupport.queryForBeanList(sql, new Object[]{areaSn, dataAuth}, CoCalendarStopTimeVo.class);
        return calendarStopTimeList;
    }

    /**
     * 查询工厂日历信息
     *
     * @param id
     * @param dataAuth
     * @return Calendar
     */
    public Calendar getCalendar(String id, String dataAuth) {
        String sql = "SELECT * FROM T_CO_CALENDAR WHERE ID = ? AND DATA_AUTH = ?";
        Calendar calendar = daoSupport.queryForBean(sql, new Object[]{id, dataAuth}, Calendar.class);
        return calendar;
    }

    /**
     * 根据车间sn查询工厂日历信息
     *
     * @param id
     * @param dataAuth
     * @return Calendar
     */
    public List<Calendar> getCalendarByAreaSn(String areaSn, String dataAuth) {
        String sql = "SELECT * FROM T_CO_CALENDAR WHERE AREA_SN = ? AND DATA_AUTH = ?";
        List<Calendar> calendars = daoSupport.queryForBeanList(sql, new Object[]{areaSn, dataAuth}, Calendar.class);
        return calendars;
    }

    /**
     * 查询工作时间信息
     *
     * @param id
     * @param dataAuth
     * @return Calendar
     */
    public List<CalendarWorkTime> getWorkCalendar(String calendarId, String dataAuth) {
        String sql = "SELECT * FROM T_CO_CALENDAR_WORKTIME WHERE CALENDAR_ID = ? AND DATA_AUTH = ?";
        List<CalendarWorkTime> calendarWorkTime = daoSupport.queryForBeanList(sql, new Object[]{calendarId, dataAuth}, CalendarWorkTime.class);
        return calendarWorkTime;
    }

    /**
     * 查询休息时间信息
     *
     * @param id
     * @param dataAuth
     * @return Calendar
     */
    public List<CalendarRestTime> getRestCalendar(String calendarId, String dataAuth) {
        String sql = "SELECT * FROM T_CO_CALENDAR_RESTTIME WHERE WORK_ID = ? AND DATA_AUTH = ?";
        List<CalendarRestTime> calendarRestTime = daoSupport.queryForBeanList(sql, new Object[]{calendarId, dataAuth}, CalendarRestTime.class);
        return calendarRestTime;
    }

    /**
     * 查询停机时间信息
     *
     * @param id
     * @param dataAuth
     * @return Calendar
     */
    public CoCalendarStopTime getStopCalendar(String id, String dataAuth) {
        String sql = "SELECT * FROM T_CO_CALENDAR_STOP_TIME WHERE ID = ? AND DATA_AUTH = ?";
        CoCalendarStopTime calendarStopTime = daoSupport.queryForBean(sql, new Object[]{id, dataAuth}, CoCalendarStopTime.class);
        return calendarStopTime;
    }

    public long countStopCalendarByName(String planName, String dataAuth, String id) {
        IWrapper<CoCalendarStopTime> qWrapper = WrapperBuilder.create(CoCalendarStopTime.class);
        qWrapper.eq(CoCalendarStopTime::getPlanName, planName).eq(CoCalendarStopTime::getDataAuth, dataAuth)
                .neq(StrKit.isNotBlank(id), CoCalendarStopTime::getId, id);
        long count = daoSupport.count(qWrapper);
        return count;
    }

    public String getDeptSnByDataAuth(String dataAuth) {
        String sql = "SELECT DEP_SN FROM SY_DEPT WHERE ID = ?";
        Map<String, Object> resMap = daoSupport.queryForMap(sql, new Object[]{dataAuth});
        return resMap.getOrDefault("DEP_SN", "").toString();
    }

    public List<String> getSnListByAreaSn(String areaSn, String dataAuth) {
        List<String> snList = new ArrayList<String>();
        snList.add(areaSn);
        String sql = "SELECT T1.AREA_SN FROM T_CO_AREA T LEFT JOIN T_CO_AREA T1 ON T.PARENT_ID = T1.ID WHERE T.AREA_SN = ? AND T.DATA_AUTH = ? AND T1.AREA_SN IS NOT NULL";
        Map<String, Object> resMap = daoSupport.queryForMap(sql, new Object[]{areaSn, dataAuth});
        if (null != resMap) {
            snList.add(resMap.getOrDefault("AREA_SN", "").toString());
        }
        snList.add(getDeptSnByDataAuth(dataAuth));
        return snList;
    }

    public long getCalendarCount(Date startDate, Date endDate, String dataAuth, String areaSn, String id) {
        IWrapper<Calendar> qWrapper = WrapperBuilder.create(Calendar.class);
        qWrapper.eq(Calendar::getDataAuth, dataAuth).eq(Calendar::getAreaSn, areaSn).neq(StrKit.isNotBlank(id),
                Calendar::getId, id);
        IWrapper<Calendar> qWrapper1 = WrapperBuilder.create(Calendar.class);
        IWrapper<Calendar> qWrapper2 = WrapperBuilder.create(Calendar.class);
        qWrapper2.between(Calendar::getEndDate, startDate, endDate);
        qWrapper1.between(Calendar::getStartDate, startDate, endDate).orGroup(qWrapper2);
        qWrapper.andGroup(qWrapper1);
        long count = daoSupport.count(qWrapper);
        return count;
    }


    public Calendar getCalendarById(String calendarId) {
        Calendar calendar = daoSupport.find(calendarId, Calendar.class);
        return calendar;
    }

    public List<CalendarWorkTime> getCalendarWorkTimeByCalendarId(String calendarId) {
        IWrapper<CalendarWorkTime> qWrapper = WrapperBuilder.create(CalendarWorkTime.class);
        qWrapper.eq(CalendarWorkTime::getCalendarId, calendarId);
        List<CalendarWorkTime> workTimes = daoSupport.queryForBeanList(qWrapper);
        return workTimes;
    }

    public List<CalendarRestTime> getCalendarRestTimeByworkTimeId(String workTimeId) {
        IWrapper<CalendarRestTime> qWrapper = WrapperBuilder.create(CalendarRestTime.class);
        qWrapper.eq(CalendarRestTime::getWorkId, workTimeId);
        List<CalendarRestTime> restTimes = daoSupport.queryForBeanList(qWrapper);
        return restTimes;
    }

    public void insertOrUpdate(List<? extends BaseDomain> list) {
        daoSupport.insertOrUpdate(list.toArray());
    }

    public void deleteByWorkIdList(List<String> workTimeIdList, String calendarId) {
        IWrapper<CalendarWorkTime> workTimeWrapper = WrapperBuilder.create(CalendarWorkTime.class);

        workTimeWrapper.notIn(workTimeIdList.size() > 0, CalendarWorkTime::getId, workTimeIdList)
                .eq(CalendarWorkTime::getCalendarId, calendarId);
        List<CalendarWorkTime> workTimeList = daoSupport.queryForBeanList(workTimeWrapper);
        for (int i = 0; i < workTimeList.size(); i++) {
            CalendarWorkTime calendarWorkTime = workTimeList.get(i);
            IWrapper<CalendarRestTime> restTimeWrapper = WrapperBuilder.create(CalendarRestTime.class);
            restTimeWrapper.eq(CalendarRestTime::getWorkId, calendarWorkTime.getId());
            daoSupport.delete(restTimeWrapper);
        }
        daoSupport.delete(workTimeWrapper);
    }

    public void deleteByRestIdList(List<String> restTimeIdList, String workTimeId) {
        IWrapper<CalendarRestTime> restTimeWrapper = WrapperBuilder.create(CalendarRestTime.class);
        restTimeWrapper.notIn(restTimeIdList.size() > 0, CalendarRestTime::getId, restTimeIdList)
                .eq(CalendarRestTime::getWorkId, workTimeId);
        daoSupport.delete(restTimeWrapper);
    }
}