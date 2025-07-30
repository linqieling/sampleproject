
package com.more.mes.base.factorycalendar.func;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.factorycalendar.Calendar;
import com.more.buss.db.factorycalendar.CalendarRestTime;
import com.more.buss.db.factorycalendar.CalendarWorkTime;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.factorycalendar.dao.FactoryCalendarDao;
import com.more.mes.util.log.BussLogger;

import net.bytebuddy.asm.Advice.This;

public class CalendarWorkTimeEdit implements FuncService {

	private Logger logging = LoggerFactory.getLogger(This.class);

	SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");

	SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

	SimpleDateFormat time = new SimpleDateFormat("HH:mm:ss");

	/**
	 * 操作功能类源码
	 * 
	 * @context 业务模型相关请求上下文
	 * @return T
	 */
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		// 获取前端传过来的数据
		HttpServletRequest request = context.getRequest();
		String requestPostData = context.getRequestPostData(request);
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		AppToolService appToolService = context.getAppToolService();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		try {
			JSONObject jsonObject = null;
			if (StrKit.isNotEmpty(requestPostData)) {
				jsonObject = new JSONObject(requestPostData);
			} else {
				return (T) Result.fail("参数不能为空");
			}
			String id = jsonObject.optString("id");
			// 查询工厂日历信息
			FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
			Calendar calendar = new Calendar();
			// 修改信息
			String planName = jsonObject.optString("planName");
			String startTime = jsonObject.optString("startTime");
			String endTime = jsonObject.optString("endTime");
			// 备注
			String memo = jsonObject.optString("memo");
			// 车间SN
			String areaSn = jsonObject.optString("areaSn");

			Date startDate = df.parse(startTime);
			Date endDate = df.parse(endTime);
			long count = factoryCalendarDao.getCalendarCount(startDate, endDate, dataAuth, areaSn, id);
			if (count > 0) {
				return (T) Result.fail("有效周期存在交叉，禁止保存");
			}
			if (DateKit.compare(endDate, startDate) < 0) {
				return (T) Result.fail("开始日期不能小于结束日期");
			}
			calendar.setId(id);
			calendar.setAreaSn(areaSn);
			calendar.setEditTime(new Date());
			calendar.setEditUser(userId);
			calendar.setCalendarName(planName);
			calendar.setStartDate(startDate);
			calendar.setEndDate(endDate);
			calendar.setMemo(memo);

			// 获取工作时间
			Date date = new Date();
			String format = df.format(date);
			JSONArray workTimeJsonArray = jsonObject.optJSONArray("workTime");
			List<CalendarWorkTime> workTimesList = new ArrayList<CalendarWorkTime>();
			List<CalendarRestTime> restTimesList = new ArrayList<CalendarRestTime>();
			List<Map<String, Date>> workTimeList = new ArrayList<Map<String, Date>>();
			List<String> workTimeIdList = new ArrayList<String>();
			if (null == workTimeJsonArray || workTimeJsonArray.length() == 0) {
				return (T) Result.fail("工作时间不能为空");
			}
			for (int i = 0; i < workTimeJsonArray.length(); i++) {
				JSONObject workTimeJo = workTimeJsonArray.getJSONObject(i);
				JSONArray restTimeJa = workTimeJo.optJSONArray("restTime");
				workTimeJo.put("workBegin", format + " " + workTimeJo.optString("workBegin") + ":00");
				workTimeJo.put("workEnd", format + " " + workTimeJo.optString("workEnd") + ":00");
				workTimeJo.remove("restTime");
				// 添加工作时间信息
				CalendarWorkTime calendarWorkTime = JsonKit.fromJson(workTimeJo.toString(), CalendarWorkTime.class);
				calendarWorkTime.setAreaSn(areaSn);
				calendarWorkTime.setCalendarId(calendar.getId());
				String workTimeId = calendarWorkTime.getId();
				if (StrKit.isNotBlank(workTimeId)) {
					workTimeIdList.add(workTimeId);
					appToolService.editSysDefCol(calendarWorkTime, userPrincipal);
				} else {
					workTimeId = IdKit.simpleUUID();
					calendarWorkTime.setId(workTimeId);
					appToolService.addSysDefCol(calendarWorkTime, userPrincipal);
				}
				String crossDay = calendarWorkTime.getCrossDay();
				Date workBegin = calendarWorkTime.getWorkBegin();
				Date workEnd = calendarWorkTime.getWorkEnd();
				if ("Y".equals(crossDay)) {
					Map<String, Date> workTimeByBegin = new HashMap<String, Date>();
					workTimeByBegin.put("begin", workBegin);
					workTimeByBegin.put("end", DateKit.endOfDay(workBegin));
					compareDate(workTimeByBegin, workTimeList, "工作时间");
					Map<String, Date> workTimeByEnd = new HashMap<String, Date>();
					workTimeByEnd.put("begin", DateKit.beginOfDay(workEnd));
					workTimeByEnd.put("end", workEnd);
					compareDate(workTimeByEnd, workTimeList, "工作时间");
				} else {
					if (DateKit.compare(workBegin, workEnd) >= 0) {
						return (T) Result.fail("工作开始时间不能等于或晚于结束时间");
					}
					Map<String, Date> workTime = new HashMap<String, Date>();
					workTime.put("begin", workBegin);
					workTime.put("end", workEnd);
					compareDate(workTime, workTimeList, "工作时间");
				}
				List<Map<String, Date>> restTimeList = new ArrayList<Map<String, Date>>();

				if (null != restTimeJa) {
					List<String> restTimeIdList = new ArrayList<String>();
					for (int j = 0; j < restTimeJa.length(); j++) {
						JSONObject restTimeJo = restTimeJa.getJSONObject(j);
						restTimeJo.put("restBegin", format + " " + restTimeJo.optString("restBegin") + ":00");
						restTimeJo.put("restEnd", format + " " + restTimeJo.optString("restEnd") + ":00");
						CalendarRestTime calendarRestTime = JsonKit.fromJson(restTimeJo.toString(),
								CalendarRestTime.class);
						String restId = calendarRestTime.getId();
						if (StrKit.isNotBlank(restId)) {
							restTimeIdList.add(restId);
							appToolService.editSysDefCol(calendarRestTime, userPrincipal);
						} else {
							appToolService.addSysDefCol(calendarRestTime, userPrincipal);
						}
						calendarRestTime.setWorkId(workTimeId);
						Date restBegin = calendarRestTime.getRestBegin();
						Date restEnd = calendarRestTime.getRestEnd();
						Date finalWorkEnd = workEnd;
						Date finnalRestEnd = restEnd;
						if ("Y".equals(crossDay)) {
							// 跨天
							finalWorkEnd = DateKit.dateAddDays(workEnd, 1);
							if (DateKit.compare(restEnd, restBegin) < 0) {
								finnalRestEnd = DateKit.dateAddDays(restEnd, 1);
								Map<String, Date> restTimeByBegin = new HashMap<String, Date>();
								restTimeByBegin.put("begin", restBegin);
								restTimeByBegin.put("end", DateKit.endOfDay(restBegin));
								compareDate(restTimeByBegin, restTimeList, "休息时间");

								Map<String, Date> restTimeByEnd = new HashMap<String, Date>();
								restTimeByEnd.put("begin", DateKit.beginOfDay(restEnd));
								restTimeByEnd.put("end", restEnd);
								compareDate(restTimeByEnd, restTimeList, "休息时间");

								if (DateKit.compare(restBegin, workBegin) < 0
										|| DateKit.compare(finalWorkEnd, finnalRestEnd) < 0) {
									return (T) Result
											.fail(ServiceFacade.getMessageSource().getProText("存在休息时间不在工作时间内的数据", "default_module"));
								}
							} else {
								Map<String, Date> restTime = new HashMap<String, Date>();
								restTime.put("begin", restBegin);
								restTime.put("end", restEnd);
								compareDate(restTime, restTimeList, "休息时间");
								if (DateKit.compare(restEnd, workBegin) < 0) {//休息开始结束时间均为0点后
									finnalRestEnd = DateKit.dateAddDays(restEnd, 1);
									if (DateKit.compare(finalWorkEnd, finnalRestEnd) < 0) {
										return (T) Result
												.fail(ServiceFacade.getMessageSource().getProText("存在休息时间不在工作时间内的数据", "default_module"));
									}
								} else {
									//休息开始结束时间均为0点前
									if (DateKit.compare(restBegin, workBegin) < 0) {
										return (T) Result
												.fail(ServiceFacade.getMessageSource().getProText("存在休息时间不在工作时间内的数据", "default_module"));
									}
								}
							}
						} else {
							if (DateKit.compare(restBegin, restEnd) >= 0) {
								return (T) Result.fail("休息开始时间不能等于或晚于结束时间");
							}
							Map<String, Date> restTime = new HashMap<String, Date>();
							restTime.put("begin", restBegin);
							restTime.put("end", restEnd);
							compareDate(restTime, restTimeList, "休息时间");
							if (DateKit.compare(restBegin, workBegin) < 0 || DateKit.compare(workEnd, restEnd) < 0) {
								return (T) Result
										.fail(ServiceFacade.getMessageSource().getProText("存在休息时间不在工作时间内的数据", "default_module"));
							}
						}
						restTimesList.add(calendarRestTime);
					}
					factoryCalendarDao.deleteByRestIdList(restTimeIdList, workTimeId);
				}
				workTimesList.add(calendarWorkTime);
			}
			context.getDaoSupport().update(calendar);
			factoryCalendarDao.deleteByWorkIdList(workTimeIdList, calendar.getId());
			factoryCalendarDao.insertOrUpdate(workTimesList);
			factoryCalendarDao.insertOrUpdate(restTimesList);

			return (T) Result.success("修改成功");
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("修改失败" + BussLogger.getStackMsg(e));
			return (T) Result.fail("修改失败" + e.getMessage());
		}

	}

	private void compareDate(Map<String, Date> dateMap, List<Map<String, Date>> workTimeList, String msg) {
		boolean flag = true;
		Date startDate = dateMap.get("begin");
		Date endDate = dateMap.get("end");
		for (int i = 0; i < workTimeList.size(); i++) {
			Map<String, Date> tempMap = workTimeList.get(i);
			Date tempStartDate = tempMap.get("begin");
			Date tempEndDate = tempMap.get("end");
			if (compareDate(startDate, tempMap) || compareDate(endDate, tempMap) || compareDate(tempStartDate, dateMap)
					|| compareDate(tempEndDate, dateMap)) {
				flag = false;
				break;
			}
		}
		if (flag) {
			workTimeList.add(dateMap);
		} else {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					msg + ServiceFacade.getMessageSource().getProText("存在交叉，无法保存", "default_module"));
		}
	}

	private boolean compareDate(Date date, Map<String, Date> dateMap) {
		Date tempStartDate = dateMap.get("begin");
		Date tempEndDate = dateMap.get("end");
		boolean result = false;
		if (DateKit.compare(date, tempStartDate) > 0 && DateKit.compare(date, tempEndDate) < 0) {
			result = true;
		}
		return result;
	}
}
