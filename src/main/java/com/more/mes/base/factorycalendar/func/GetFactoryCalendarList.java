
package com.more.mes.base.factorycalendar.func;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.factorycalendar.Calendar;
import com.more.buss.db.factorycalendar.CalendarRestTime;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.factorycalendar.dao.FactoryCalendarDao;
import com.more.mes.base.factorycalendar.vo.CalendarWorkTimeVo;
import com.more.mes.base.factorycalendar.vo.CoCalendarStopTimeVo;
import com.more.mes.base.factorycalendar.vo.CurrentListVo;
import com.more.mes.base.factorycalendar.vo.FactoryCalendarVo;
import com.more.mes.base.factorycalendar.vo.RestTimeVo;
import com.more.mes.base.factorycalendar.vo.StopTimeVo;
import com.more.mes.base.factorycalendar.vo.WokTimeVo;
import com.more.mes.common.utils.tools.DataUtils;
import com.more.mes.util.log.BussLogger;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 查询工厂日历图表数据
 * @Description 查询工厂日历图表数据
 * @ClassName GetFactoryCalendarList
 * @Author luoqinghan
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-8 luoqinghan 创建类
 */
public class GetFactoryCalendarList implements FuncService {

	private Logger logging = LoggerFactory.getLogger(This.class);

	SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
	SimpleDateFormat dfs = new SimpleDateFormat("HH:mm:ss");
	boolean flag = false;

	/**
	 * 操作功能类源码
	 * 
	 * @context 业务模型相关请求上下文
	 * @return T
	 */
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		// 获取web参数
		Map<String, String> dataByWeb = DataUtils.getDataByWeb(context);
		String dataAuth = dataByWeb.get("dataAuth");
		if(StrKit.isBlank(dataAuth)) {
			dataAuth = context.getUserPrincipal().getDataAuth();
		}
		// 判断车间sn是否为空
		String areaSn = dataByWeb.get("areaSn");
		if (StrKit.isEmpty(areaSn)) {
			return (T) Result.fail("车间sn不能为空");
		}
		String nowDateStr = dataByWeb.get("nowDate");
		if (StrKit.isEmpty(nowDateStr)) {
			return (T) Result.fail("当前日期不能为空");
		}

		try {
			FactoryCalendarVo factoryCalendarVo = new FactoryCalendarVo();

			FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
			List<String> snList = factoryCalendarDao.getSnListByAreaSn(areaSn, dataAuth);
			for (int i = 0; i < snList.size(); i++) {
				// 工作时间与停机时间均有数据则直接返回
				// ZTF_TODO:2023/9/26 修改&& 为 ||
				if (null != factoryCalendarVo.getWorkTime() || null != factoryCalendarVo.getStopTimeVo()) {
					break;
				}
				String tempSn = snList.get(i);
				if (StrKit.isNotBlank(tempSn)) {
					FactoryCalendarVo tempFactoryCalendarVo = getFactoryCalendarVo(dataAuth, tempSn, nowDateStr);
					if (null == factoryCalendarVo.getWorkTime()
							&& !CollKit.isEmpty(tempFactoryCalendarVo.getWorkTime().getData())) {
						if (flag) {
							factoryCalendarVo.setWorkTime(tempFactoryCalendarVo.getWorkTime());
						}
						factoryCalendarVo.setRestTimeVo(tempFactoryCalendarVo.getRestTimeVo());
						factoryCalendarVo.setStopTimeVo(tempFactoryCalendarVo.getStopTimeVo());
						/*if (null == factoryCalendarVo.getStopTimeVo()
								&& !CollKit.isEmpty(tempFactoryCalendarVo.getStopTimeVo().getData())) {
							factoryCalendarVo.setStopTimeVo(tempFactoryCalendarVo.getStopTimeVo());
						}*/
					}
				}
			}
			
			Date nowDate = DateKit.endOfDay(new Date());
			List<CurrentListVo> collect  = getCurrentListVos(factoryCalendarVo.getWorkTime(),
					factoryCalendarVo.getStopTimeVo(), factoryCalendarVo.getRestTimeVo(),
					nowDate);
			//排序
			List<CurrentListVo> currentListVos = collect.stream().sorted(Comparator.comparing(CurrentListVo::getStartTime))
					.collect(Collectors.toList());
			fillCurrentListVos(currentListVos, nowDate);

			factoryCalendarVo.setCurrentListVos(currentListVos);
//			RestTimeVo restTimeVo = factoryCalendarVo.getRestTimeVo();
//			if (null != restTimeVo) {
//				restTimeVo.setData(null);
//			}
//			factoryCalendarVo.setRestTimeVo(restTimeVo);
			return (T) Result.success("查询成功", factoryCalendarVo);
		} catch (Exception e) {
			logging.error("查询工厂日历图表信息错误，" + BussLogger.getStackMsg(e));
			return (T) Result.fail("查询工厂日历图表信息错误，" + e.toString());
		}
	}
	public FactoryCalendarVo  getworkTime(Map<String, String> parmMap) {
		// 获取web参数
		//Map<String, String> dataByWeb = DataUtils.getDataByWeb(context);
		String dataAuth =  parmMap.get("dataAuth");
		
		// 判断车间sn是否为空
		String areaSn =  parmMap.get("areaSn");
		
		String nowDateStr =  parmMap.get("nowDate");
		
		try {
			FactoryCalendarVo factoryCalendarVo = new FactoryCalendarVo();

			FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
			List<String> snList = factoryCalendarDao.getSnListByAreaSn(areaSn, dataAuth);
			for (int i = 0; i < snList.size(); i++) {
				// 工作时间与停机时间均有数据则直接返回
				if (null != factoryCalendarVo.getWorkTime() && null != factoryCalendarVo.getStopTimeVo()) {
					break;
				}
				String tempSn = snList.get(i);
				if (StrKit.isNotBlank(tempSn)) {
					FactoryCalendarVo tempFactoryCalendarVo = getFactoryCalendarVo(dataAuth, tempSn, nowDateStr);
					if (null == factoryCalendarVo.getWorkTime()
							&& !CollKit.isEmpty(tempFactoryCalendarVo.getWorkTime().getData())) {
						factoryCalendarVo.setWorkTime(tempFactoryCalendarVo.getWorkTime());
						factoryCalendarVo.setRestTimeVo(tempFactoryCalendarVo.getRestTimeVo());
						factoryCalendarVo.setStopTimeVo(tempFactoryCalendarVo.getStopTimeVo());
						/*if (null == factoryCalendarVo.getStopTimeVo()
								&& !CollKit.isEmpty(tempFactoryCalendarVo.getStopTimeVo().getData())) {
							factoryCalendarVo.setStopTimeVo(tempFactoryCalendarVo.getStopTimeVo());
						}*/
					}
				}
			}
			Date nowDate = DateKit.parseDate(nowDateStr);
			List<CurrentListVo> collect  = getCurrentListVos(factoryCalendarVo.getWorkTime(),
					factoryCalendarVo.getStopTimeVo(), factoryCalendarVo.getRestTimeVo(),
					nowDate);
			//排序
			List<CurrentListVo> currentListVos = collect.stream().sorted(Comparator.comparing(CurrentListVo::getStartTime))
					.collect(Collectors.toList());
			fillCurrentListVos(currentListVos, nowDate);

			factoryCalendarVo.setCurrentListVos(currentListVos);
			RestTimeVo restTimeVo = factoryCalendarVo.getRestTimeVo();
			if (null != restTimeVo) {
				restTimeVo.setData(null);
			}
			factoryCalendarVo.setRestTimeVo(restTimeVo);
			return factoryCalendarVo;
		} catch (Exception e) {
			logging.error("查询工厂日历图表信息错误，" + BussLogger.getStackMsg(e));
			return null;
		}

	}

	private void fillCurrentListVos(List<CurrentListVo> currentListVos, Date nowDate) {
		if(currentListVos.size() == 0) {
			CurrentListVo tempCurrentListVo = new CurrentListVo();
			tempCurrentListVo.setType("C1");
			tempCurrentListVo.setStartTime(DateKit.beginOfDay(nowDate));
			tempCurrentListVo.setEndTime(DateKit.endOfDay(nowDate));
			currentListVos.add(tempCurrentListVo);
			return;
		}
		CurrentListVo currentListVo = currentListVos.get(0);
		Date startTime = currentListVo.getStartTime();
		if (DateKit.compare(startTime, DateKit.beginOfDay(startTime)) > 0) {
			CurrentListVo tempCurrentListVo = new CurrentListVo();
			tempCurrentListVo.setType("C1");
			tempCurrentListVo.setStartTime(DateKit.beginOfDay(startTime));
			tempCurrentListVo.setEndTime(startTime);
			currentListVos.add(0, tempCurrentListVo);
		}
		CurrentListVo lastCurrentListVo = currentListVos.get(currentListVos.size() - 1);
		Date lastEndTime = lastCurrentListVo.getEndTime();
		if (DateKit.compare(lastEndTime, DateKit.endOfDay(lastEndTime)) < 0) {
			CurrentListVo tempCurrentListVo = new CurrentListVo();
			tempCurrentListVo.setType("C1");
			tempCurrentListVo.setStartTime(lastEndTime);
			tempCurrentListVo.setEndTime(DateKit.endOfDay(lastEndTime));
			currentListVos.add(tempCurrentListVo);
		}

		for (int i = 1; i < currentListVos.size(); i++) {
			CurrentListVo nowCurrentListVo = currentListVos.get(i);
			CurrentListVo preCurrentListVo = currentListVos.get(i - 1);
			Date nowStartTime = nowCurrentListVo.getStartTime();
			Date preEndTime = preCurrentListVo.getEndTime();
			if (DateKit.compare(preEndTime, nowStartTime) < 0) {
				CurrentListVo tempCurrentListVo = new CurrentListVo();
				tempCurrentListVo.setType("C1");
				tempCurrentListVo.setStartTime(preEndTime);
				tempCurrentListVo.setEndTime(nowStartTime);
				currentListVos.add(i, tempCurrentListVo);
			}
		}
	}

	private List<CurrentListVo> getCurrentListVos(WokTimeVo workTime, StopTimeVo stopTimeVo, RestTimeVo restTimeVo,
			Date nowDate) {
		List<CurrentListVo> currentListVos = new LinkedList<CurrentListVo>();
//		Date nowDate = new Date();
		if (null != workTime) {
			List<CalendarWorkTimeVo> workTimeDatas = workTime.getData();
			for (int i = 0; i < workTimeDatas.size(); i++) {
				CalendarWorkTimeVo calendarWorkTimeVo = workTimeDatas.get(i);
				String crossDay = calendarWorkTimeVo.getCrossDay();
				Date workBegin = commonDateFormat(nowDate, calendarWorkTimeVo.getWorkBegin());
				Date workEnd = commonDateFormat(nowDate, calendarWorkTimeVo.getWorkEnd());
				// 跨天
				if ("Y".equals(crossDay)) {
					CurrentListVo startCurrentListVo = new CurrentListVo();
					startCurrentListVo.setStartTime(workBegin);
					startCurrentListVo.setEndTime(DateKit.endOfDay(workBegin));
					CurrentListVo endCurrentListVo = new CurrentListVo();
					endCurrentListVo.setStartTime(DateKit.beginOfDay(workEnd));
					endCurrentListVo.setEndTime(workEnd);
					String workClassType ="A" + calendarWorkTimeVo.getWorkClass();//甘特图中班别以A开头
					startCurrentListVo.setType(workClassType);
					endCurrentListVo.setType(workClassType);
					
					addCurrentListVos(startCurrentListVo, currentListVos);
					addCurrentListVos(endCurrentListVo, currentListVos);
				} else {
					CurrentListVo currentListVo = new CurrentListVo();
					currentListVo.setStartTime(workBegin);
					currentListVo.setEndTime(workEnd);
					String workClassType ="A" + calendarWorkTimeVo.getWorkClass();//甘特图中班别以A开头
					currentListVo.setType(workClassType);
					addCurrentListVos(currentListVo, currentListVos);
				}
			}
		}
		if (null != restTimeVo) {
			List<CalendarRestTime> restTimeDatas = restTimeVo.getData();
			for (int i = 0; i < restTimeDatas.size(); i++) {
				CalendarRestTime calendarRestTime = restTimeDatas.get(i);
				Date restBegin = commonDateFormat(nowDate, calendarRestTime.getRestBegin());
				Date restEnd = commonDateFormat(nowDate, calendarRestTime.getRestEnd());
				// 跨天
				if (DateKit.compare(restBegin, restEnd) > 0) {
					CurrentListVo startCurrentListVo = new CurrentListVo();
					startCurrentListVo.setStartTime(restBegin);
					startCurrentListVo.setEndTime(DateKit.endOfDay(restBegin));
					CurrentListVo endCurrentListVo = new CurrentListVo();
					endCurrentListVo.setStartTime(DateKit.beginOfDay(restEnd));
					endCurrentListVo.setEndTime(restEnd);
					startCurrentListVo.setType("C1");//休息为C1
					endCurrentListVo.setType("C1");
					addCurrentListVos(startCurrentListVo, currentListVos);
					addCurrentListVos(endCurrentListVo, currentListVos);
				} else {
					CurrentListVo currentListVo = new CurrentListVo();
					currentListVo.setStartTime(restBegin);
					currentListVo.setEndTime(restEnd);
					currentListVo.setType("C1");
					addCurrentListVos(currentListVo, currentListVos);
				}
			}
		}
		if (null != stopTimeVo) {
			List<CoCalendarStopTimeVo> stopTimeDatas = stopTimeVo.getData();
			for (int i = 0; i < stopTimeDatas.size(); i++) {
				CoCalendarStopTimeVo coCalendarStopTimeVo = stopTimeDatas.get(i);
				Date startTime = coCalendarStopTimeVo.getStartTime();
				Date endTime = coCalendarStopTimeVo.getEndTime();
				String timeTypeVal = coCalendarStopTimeVo.getTimeTypeVal();
				CurrentListVo currentListVo = new CurrentListVo();
				String stopType = "B" + coCalendarStopTimeVo.getStopTypeVal(); //甘特图停线以B开头		
				currentListVo.setType(stopType);
				//
				if ("1".equals(timeTypeVal)) {
					// 指定时间
				
					if (DateKit.compare(DateKit.beginOfDay(startTime), DateKit.beginOfDay(nowDate)) <= 0 && DateKit.compare(DateKit.beginOfDay(nowDate), endTime) <= 0) {
						if (DateKit.compare(startTime, DateKit.beginOfDay(nowDate)) < 0) {
							startTime = DateKit.beginOfDay(nowDate);
						}
						if (DateKit.compare(endTime, DateKit.endOfDay(nowDate)) > 0) {
							endTime = DateKit.endOfDay(nowDate);
						}
						currentListVo.setStartTime(startTime);
						currentListVo.setEndTime(endTime);
						addCurrentListVos(currentListVo, currentListVos);
					}
				} else if ("2".equals(timeTypeVal)) {
					// 每周
						String weekDay = coCalendarStopTimeVo.getWeekDay();
						int dayOfWeek = DateKit.dayOfWeek(nowDate) - 1;
						String nowDay = dayOfWeek + "";
						if (dayOfWeek == 0) {
							nowDay = "7";
						}
						if (nowDay.equals(weekDay)) {
						if (StrKit.isBlankIfStr(startTime))
							continue;
							// 图表数据
							startTime = commonDateFormat(nowDate, startTime);
							endTime = commonDateFormat(nowDate, endTime);
							currentListVo.setStartTime(startTime);
							currentListVo.setEndTime(endTime);
							addCurrentListVos(currentListVo, currentListVos);
						}										
				}
			}
		}
		return currentListVos;
	}

	private Date commonDateFormat(Date date, Date formatDate) {
		String nowDate = DateKit.formatDate(date);
		String time = DateKit.formatTime(formatDate);
		return DateKit.parseDateTime(nowDate + " " + time);
	}

	private void addCurrentListVos(CurrentListVo currentListVo, List<CurrentListVo> currentListVos) {
		// list中无数据直接添加
		if (currentListVos.size() == 0) {
			currentListVos.add(currentListVo);
			return;
		}
		Date startTime = currentListVo.getStartTime();
		Date endTime = currentListVo.getEndTime();
		String type = currentListVo.getType();
		List<CurrentListVo> lastCurrentListVos = new ArrayList<CurrentListVo>();

		// 对已有数据进行整理
		for (int i = 0; i < currentListVos.size(); i++) {
			CurrentListVo tempCurrentListVo = currentListVos.get(i);
			// 传入数据 被包含，且传入类型优先级较低，直接返回，不再添加
			if (isBetween(startTime, tempCurrentListVo.getStartTime(), tempCurrentListVo.getEndTime())
					&& isBetween(endTime, tempCurrentListVo.getStartTime(), tempCurrentListVo.getEndTime())
					&& typeCompare(tempCurrentListVo.getType(), type)) {
				return;
			}
			// 被传入数据覆盖且类型小于传入类型，删除list中的数据
			if (isBetween(tempCurrentListVo.getStartTime(), startTime, endTime)
					&& isBetween(tempCurrentListVo.getEndTime(), startTime, endTime)
					&& typeCompare(type, tempCurrentListVo.getType())) {
				currentListVos.remove(i);
				i--;
			}
		}

		// 至此只存在交叉数据，不存在覆盖数据
		int tempIndex = 0;
		boolean flag = false;
		for (int i = 0; i < currentListVos.size(); i++) {
//			// tempIndex 不为0 跳出循环，代表数据
//			if (tempIndex != 0) {
//				break;
//			}
			CurrentListVo tempCurrentListVo = currentListVos.get(i);
			Date tempStartTime = tempCurrentListVo.getStartTime();
			Date tempEndTime = tempCurrentListVo.getEndTime();
			String tempType = tempCurrentListVo.getType();
			// 传入的结束时间早于当前结束时间 则当前数据所在位置为需要插入的位置
			if (DateKit.compare(endTime, tempEndTime) <= 0) {
				// 不为第一个 与前一个时间比较覆盖
				if (i != 0) {
					CurrentListVo preTempCurrentListVo = currentListVos.get(i - 1);
					// 与前一个数据比
					dateRevise(currentListVo, preTempCurrentListVo, lastCurrentListVos);
				}
				// 与后一个数据比
				dateRevise(currentListVo, tempCurrentListVo, lastCurrentListVos);
				tempIndex = i + 1;
				flag = true;
				break;
			}
		}
		if (!flag) {
			tempIndex = currentListVos.size();
			lastCurrentListVos.add(currentListVo);
		}

		for (int i = lastCurrentListVos.size() - 1; i >= 0; i--) {
			currentListVos.add(tempIndex, lastCurrentListVos.get(i));
		}
	}

	/**
	 * 
	 * @Description:对传入的时间数据进行比较修正
	 * @author hqj
	 * @date 2023年1月4日 下午3:50:31
	 * @param preCurrentListVo
	 * @param afterCurrentListVo
	 * @param lastCurrentListVos
	 */
	private void dateRevise(CurrentListVo currentListVo, CurrentListVo compareCurrentListVo,
			List<CurrentListVo> lastCurrentListVos) {
		String type = currentListVo.getType();
		Date startTime = currentListVo.getStartTime();
		Date endTime = currentListVo.getEndTime();
		String compareType = compareCurrentListVo.getType();
		Date compareStartTime = compareCurrentListVo.getStartTime();
		Date compareEndTime = compareCurrentListVo.getEndTime();

		if (isBetween(startTime, compareStartTime, compareEndTime)) {
			if (isBetween(endTime, compareStartTime, compareEndTime)) {
				// currentListVo 被 compareCurrentListVo包含
				if (typeCompare(type, compareType)) {
					compareCurrentListVo.setEndTime(startTime);
					listAdd(lastCurrentListVos, currentListVo);
					// 以当前时间的结束时间、上一时间的结束时间添加一个时间
					CurrentListVo otherCurrentListVo = new CurrentListVo();
					otherCurrentListVo.setStartTime(endTime);
					otherCurrentListVo.setEndTime(compareEndTime);
					otherCurrentListVo.setType(compareType);
					listAdd(lastCurrentListVos, otherCurrentListVo);
				}
			} else {
				// currentListVo 与 compareCurrentListVo相交
				if (typeCompare(type, compareType)) {
					compareCurrentListVo.setEndTime(startTime);
				} else {
					currentListVo.setStartTime(compareEndTime);
				}
				listAdd(lastCurrentListVos, currentListVo);
			}
		} else if (isBetween(endTime, compareStartTime, compareEndTime)) {
			if (typeCompare(type, compareType)) {
				compareCurrentListVo.setStartTime(endTime);
			} else {
				currentListVo.setEndTime(compareStartTime);
			}
			listAdd(lastCurrentListVos, currentListVo);
		} else {
			listAdd(lastCurrentListVos, currentListVo);
		}
	}

	private void listAdd(List<CurrentListVo> currentListVos, CurrentListVo currentListVo) {
		boolean flag = true;
		Date startTime = currentListVo.getStartTime();
		Date endTime = currentListVo.getEndTime();
		String type = currentListVo.getType();
		for (int i = 0; i < currentListVos.size(); i++) {
			CurrentListVo tempCurrentListVo = currentListVos.get(i);
			Date tempStartTime = tempCurrentListVo.getStartTime();
			Date tempEndTime = tempCurrentListVo.getEndTime();
			String tempType = tempCurrentListVo.getType();
			if (DateKit.compare(startTime, tempStartTime) == 0 && DateKit.compare(endTime, tempEndTime) == 0) {
				flag = false;
				if (typeCompare(type,tempType)) {
					currentListVos.remove(i);
					currentListVos.add(i, currentListVo);
				}
				break;
			}
		}
		if (flag) {
			currentListVos.add(currentListVo);
		}
	}

	private boolean typeCompare(String type, String compareType) {
		boolean result = false;
        
		if (type.startsWith("B")) {
			result = true;//停线的不需要排序，任意取其一就行;停线优先级高于休息，班别
		}
		if (type.equals("C1")&&compareType.startsWith("A")) {
			result = true;//休息优先级高于班别
		}
		return result;
	}

	private boolean isBetween(Date date, Date beginDate, Date endDate) {
		boolean result = false;
		if (DateKit.compare(date, beginDate) > 0 && DateKit.compare(date, endDate) < 0) {
			result = true;
		}
		return result;
	}

	private FactoryCalendarVo getFactoryCalendarVo(String dataAuth, String areaSn, String nowDateStr)
			throws ParseException {
		FactoryCalendarDao factoryCalendarDao = new FactoryCalendarDao();
		// 查询该车间sn所属的日历时间
		List<Calendar> calendarByAreaSn = factoryCalendarDao.getCalendarByAreaSn(areaSn, dataAuth);
		// 查询工作时间
		List<Calendar> calendarList = new ArrayList<Calendar>();
		Date nowDate = df.parse(nowDateStr);
		for (Calendar calendar : calendarByAreaSn) {
			String start = df.format(calendar.getStartDate());
			Date startTime = df.parse(start);
			String end = df.format(calendar.getEndDate());
			Date endTime = df.parse(end);
			if (nowDate.compareTo(startTime) < 0) {
				calendarList.add(calendar);
			}
			if (nowDate.compareTo(endTime) > 0) {
				calendarList.add(calendar);
			}
		}
		calendarByAreaSn.removeAll(calendarList);
		List<String> calendarIds = new ArrayList<String>();
		if(calendarByAreaSn.size() == 0) {
			calendarIds = calendarList.stream().map(Calendar::getId).collect(Collectors.toList());
		}else {
			calendarIds = calendarByAreaSn.stream().map(Calendar::getId).collect(Collectors.toList());
		}

		// 获取工作时间表头
		FactoryCalendarVo factoryCalendarVo = new FactoryCalendarVo();
		String[] titleHeader = { "班别", "时段", "开始时间", "结束时间", "是否加班" };
		String[] titleField = { "workClassVal", "workTimeVal", "workBegin", "workEnd", "overtime" };
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		for (int i = 0; i < titleHeader.length; i++) {
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("headerName", titleHeader[i]);
			map.put("field", titleField[i]);
			listMap.add(map);
		}

		List<CalendarWorkTimeVo> data = factoryCalendarDao.getClaenCalendarWorkTimes(dataAuth, areaSn, calendarIds);
		// 取出时间和类型
		List<CurrentListVo> currentListVos = new ArrayList<CurrentListVo>();
		List<CalendarWorkTimeVo> nowData = new ArrayList<CalendarWorkTimeVo>();
		WokTimeVo workTime = new WokTimeVo();
		String workClassType = "";
		if (calendarByAreaSn.size() != 0) {
			for (CalendarWorkTimeVo calendarWorkTimeVo : data) {
				// 修改时间格式
				calendarWorkTimeVo.setWorkBegin(calendarWorkTimeVo.getWorkBegin());
	
				calendarWorkTimeVo.setWorkEnd(calendarWorkTimeVo.getWorkEnd());
				// 图表数据
				CurrentListVo currentListVo = new CurrentListVo();
				currentListVo.setStartTime(calendarWorkTimeVo.getWorkBegin());
				currentListVo.setEndTime(calendarWorkTimeVo.getWorkEnd());
				/*if (calendarWorkTimeVo.getWorkClass().equals("1") || calendarWorkTimeVo.getWorkClass().equals("2")) {
					currentListVo.setType("0");
				} else {
					currentListVGetFactoryCalendarListo.setType("1");
				}*/
				workClassType ="A" + calendarWorkTimeVo.getWorkClass();//甘特图中班别以A开头
				currentListVo.setType(workClassType);
	
				currentListVos.add(currentListVo);
				workTime.setTitleHandler(listMap);
				workTime.setData(data);
				factoryCalendarVo.setWorkTime(workTime);
			}
		}
			
			List<String> workTimeIdList = data.stream().map(CalendarWorkTimeVo::getId).collect(Collectors.toList());
			// 获取休息时间表头
			String[] restHeader = { "开始时间", "结束时间" };
			String[] restField = { "restBegin", "restEnd" };
			List<Map<String, Object>> restMap = new ArrayList<Map<String, Object>>();
		if (calendarByAreaSn.size() != 0) {
			for (int i = 0; i < restHeader.length; i++) {
				Map<String, Object> map = new HashMap<String, Object>();
				map.put("headerName", restHeader[i]);
				map.put("field", restField[i]);
				restMap.add(map);
			}
		}
		RestTimeVo restTimeVo = new RestTimeVo();
		// 获取休息时间数据
		List<CalendarRestTime> calendarRestTimes = factoryCalendarDao.getCalendarRestTime(workTimeIdList, dataAuth);
		List<CalendarRestTime> newRestTimes = new ArrayList<>();
		if (calendarByAreaSn.size() != 0) {
			for (CalendarRestTime calendarRestTime : calendarRestTimes) {
				// 修改时间格式
				calendarRestTime.setRestBegin(calendarRestTime.getRestBegin());
				calendarRestTime.setRestEnd(calendarRestTime.getRestEnd());
				newRestTimes.add(calendarRestTime);
				// 图表数据
				CurrentListVo currentListVo = new CurrentListVo();
				currentListVo.setStartTime(calendarRestTime.getRestBegin());
				currentListVo.setEndTime(calendarRestTime.getRestEnd());
				currentListVo.setType("C1");//休息以C1代表
				currentListVos.add(currentListVo);
			}
			restTimeVo.setTitleHandler(restMap);
			restTimeVo.setData(newRestTimes);
			factoryCalendarVo.setRestTimeVo(restTimeVo);
		}
		// 获取计划停线表头
		String[] stopHeader = { "计划名称", "时段类型", "停线类型", "开始时间", "结束时间" };
		String[] stopField = { "planName", "timeType", "stopType", "startTime", "endTime" };
		List<Map<String, Object>> stopMap = new ArrayList<Map<String, Object>>();
		for (int i = 0; i < stopHeader.length; i++) {
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("headerName", stopHeader[i]);
			map.put("field", stopField[i]);
			stopMap.add(map);
		}
		StopTimeVo stopTimeVo = new StopTimeVo();
		List<CoCalendarStopTimeVo> stopTimes = factoryCalendarDao.getStopTimes(calendarIds, dataAuth, areaSn);
		List<CoCalendarStopTimeVo> stopTimeVos = new ArrayList<CoCalendarStopTimeVo>();
		for (CoCalendarStopTimeVo coCalendarStopTimeVo : stopTimes) {
			String timeTypeVal = coCalendarStopTimeVo.getTimeTypeVal();

			if ("1".equals(timeTypeVal)) {
				String start = df.format(coCalendarStopTimeVo.getStartTime());
				Date startTime = df.parse(start);
				String end = df.format(coCalendarStopTimeVo.getEndTime());
				Date endTime = df.parse(end);
				if(nowDate.compareTo(startTime) >= 0 && nowDate.compareTo(endTime) <= 0) {
					if(nowDate.compareTo(startTime) > 0) {
					  coCalendarStopTimeVo.setStartTime(nowDate);
					}
					if(nowDate.compareTo(endTime) < 0) {
						  coCalendarStopTimeVo.setEndTime(DateKit.endOfDay(nowDate));
					}
					stopTimeVos.add(coCalendarStopTimeVo);
				}
			} else if ("2".equals(timeTypeVal)) {
				String weekDay = coCalendarStopTimeVo.getWeekDay();
				int dayOfWeek = DateKit.dayOfWeek(nowDate) - 1;
				String nowDay = dayOfWeek + "";
				if (dayOfWeek == 0) {
					nowDay = "7";
				}
				if (nowDay.equals(weekDay)) {
					stopTimeVos.add(coCalendarStopTimeVo);
				}
			}

		}
		//stopTimes.removeAll(stopTimeVos);
		for (CoCalendarStopTimeVo calendarStopTimeVo : stopTimes) {
			// 修改时间格式


			String timeTypeVal = calendarStopTimeVo.getTimeTypeVal();

			if ("1".equals(timeTypeVal)) {
				calendarStopTimeVo.setStartTime(calendarStopTimeVo.getStartTime());
				calendarStopTimeVo.setEndTime(calendarStopTimeVo.getEndTime());
				String start = df.format(calendarStopTimeVo.getStartTime());
				Date startTime = df.parse(start);
				String end = df.format(calendarStopTimeVo.getEndTime());
				Date endTime = df.parse(end);
				if(nowDate.compareTo(startTime) >= 0 && nowDate.compareTo(endTime) <= 0) {
					if(nowDate.compareTo(startTime) > 0) {
						calendarStopTimeVo.setStartTime(nowDate);
					}
					if(nowDate.compareTo(endTime) < 0) {
						calendarStopTimeVo.setEndTime(DateKit.endOfDay(nowDate));
					}
					// 图表数据
					CurrentListVo currentListVo = new CurrentListVo();
					currentListVo.setStartTime(calendarStopTimeVo.getStartTime());
					currentListVo.setEndTime(calendarStopTimeVo.getEndTime());
					//int parseInt = Integer.parseInt(calendarStopTimeVo.getStopTypeVal());
					//parseInt += 2;
					//String stopType =String.valueOf(parseInt);
					String stopType = "B" + calendarStopTimeVo.getStopTypeVal(); //甘特图停线以B开头
					currentListVo.setType(stopType);
					currentListVos.add(currentListVo);
				}
			}else if ("2".equals(timeTypeVal)) {
				String weekDay = calendarStopTimeVo.getWeekDay();
				int dayOfWeek = DateKit.dayOfWeek(nowDate) - 1;
				String nowDay = dayOfWeek + "";
				if (dayOfWeek == 0) {
					nowDay = "7";
				}
				if (nowDay.equals(weekDay)) {
					// 图表数据

					CurrentListVo currentListVo = new CurrentListVo();
					currentListVo.setStartTime(DateKit.beginOfWeek(nowDate));
					currentListVo.setEndTime(DateKit.endOfWeek(nowDate));
					//int parseInt = Integer.parseInt(calendarStopTimeVo.getStopTypeVal());
					//parseInt += 2;
					//String stopType = String.valueOf(parseInt);
					String stopType = "B" + calendarStopTimeVo.getStopTypeVal(); //甘特图停线以B开头
					currentListVo.setType(stopType);
					currentListVos.add(currentListVo);
				}
			}
		}
		// 甘特图数据进行排序
		List<CurrentListVo> nowCurrentListVos = currentListVos.stream()
				.sorted(Comparator.comparing(CurrentListVo::getStartTime)).collect(Collectors.toList());
		List<CurrentListVo> nowCurrentList = new ArrayList<CurrentListVo>();
		for (int i = 0; i < nowCurrentListVos.size(); i++) {
			// 拿出当前数据
			CurrentListVo currentListVo = nowCurrentListVos.get(i);
			// 如果不是最后一条拿出下一条数据
			if (i != nowCurrentListVos.size() - 1) {
				CurrentListVo nextCurrentListVo = nowCurrentListVos.get(i + 1);
				if (currentListVo.getEndTime().after(nextCurrentListVo.getStartTime())) {
					currentListVo.setEndTime(nextCurrentListVo.getStartTime());
				}
				nowCurrentList.add(currentListVo);
			} else {
				nowCurrentList.add(currentListVo);
			}
		}
		List<CurrentListVo> collect = nowCurrentList.stream().sorted(Comparator.comparing(CurrentListVo::getStartTime))
				.collect(Collectors.toList());
		
		if(calendarByAreaSn.size() == 0){
			workTime.setTitleHandler(listMap);
			workTime.setData(data);
			factoryCalendarVo.setWorkTime(workTime);
			flag = false;
		}else {
			flag = true;
			}		
		factoryCalendarVo.setCurrentListVos(collect);
		stopTimeVo.setTitleHandler(stopMap);
		stopTimeVo.setData(stopTimes);
		factoryCalendarVo.setStopTimeVo(stopTimeVo);
		return factoryCalendarVo;
	}


}
