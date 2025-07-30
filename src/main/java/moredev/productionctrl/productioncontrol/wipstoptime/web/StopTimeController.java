package moredev.productionctrl.productioncontrol.wipstoptime.web;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import com.more.fw.common.tools.*;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.scm.ItemScmSync;
import com.more.mes.util.log.TableOperateLoger;

import moredev.configinfo.mobilefactory.moudleconfig.dao.AppMoudleDao;
import moredev.mesinfo.productionplan.productiontasks.service.MoOnlineServiceImpl;
import moredev.productionctrl.productioncontrol.wipstoptime.model.entity.WipStopTimeInfo;


/**   
* 
* @ClassName: WipStopTimeController
* @Author: yuhp
* @Date: 2023年3月10日 下午3:00:00 
* @Version: v1.0.0 
* 
*/
@RestController
@RequestMapping("/webmvc/api/stopTime")
public class  StopTimeController {

	private static final Logger LOGGER = LoggerFactory.getLogger(StopTimeController.class);
	
	@Autowired
	private MoOnlineServiceImpl onlineServiceImpl;
	
	DaoSupport daoSupport = ServiceFacade.getDaoSupport(); 
	/**   
	* 
	* @FunctionName: 新增 
	*/
	@PostMapping("/addStopTime")
	public Response addStopTime(@RequestBody WipStopTimeInfo wipStopTimeInfo) {

		LOGGER.info("StopTimeController，addStopTime方法，参数对象:{}", wipStopTimeInfo);
		if (Objects.isNull(wipStopTimeInfo)) {
			throw new RuntimeException("非法参数异常！");
		} 
		Map<String, Object> localCoAreaMap = new HashMap<String, Object>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			// localCoAreaMap =
			// onlineServiceImpl.getAreaInfoById(wipStopTimeInfo.getAreaId());
			String areaId = wipStopTimeInfo.getAreaId();
//			if (null != localCoAreaMap) {
//				return Result.fail("在线制令单未找到");
//			}
			// String areaId = String.valueOf(localCoAreaMap.get("AREA_ID"));
			//校验
			String sql1 = "SELECT * FROM T_WIP_STOP_TIME_INFO WHERE AREA_ID=? AND NOT(( STOP_END < ? ) OR (STOP_BEGIN > ?))";
			List<Map<String, Object>> countNameEND = daoSupport.queryForMapList(sql1,
					new Object[] { areaId, wipStopTimeInfo.getStopBegin(), wipStopTimeInfo.getStopEnd() });
			if (null != countNameEND && countNameEND.size() > 0) {
				return Result.fail("与该线体原有无效时间有交叉，请重新选择无效时间"); 
			}
			String uuid = IdKit.fastSimpleUUID();
			wipStopTimeInfo.setId(uuid);
			wipStopTimeInfo.setStopSource("1");
			wipStopTimeInfo.setCreateTime(DateKit.currentTime());
			wipStopTimeInfo.setCreateUser(userPrincipal.getUserId());
			wipStopTimeInfo.setAreaId(areaId);  
			if (null == wipStopTimeInfo.getStopEnd()) {
				wipStopTimeInfo.setStatus("1");
			} else {
				wipStopTimeInfo.setStatus("2");
			}
			daoSupport.insert(wipStopTimeInfo); 
			TableOperateLoger.SaveTablerOperateLog(wipStopTimeInfo.getClass().getAnnotation(Table.class).value(), userPrincipal.getDataAuth(),
					userPrincipal.getUserId(), userPrincipal.getUserDetails().getName(), "2", JsonKit.toJson(wipStopTimeInfo),
					"moredev.productionctrl.productioncontrol.wipstoptime.web.WipStopTimeController", wipStopTimeInfo.getId(), "1");
			
		}catch (Exception e) {
			LOGGER.info("addStopTime::", e);
			return Result.fail("新增异常");
		}

		return Result.success("新增成功!");
	}

	/**   
	* 
	* @FunctionName: 新增 
	*/
	@PostMapping("/updateStopTime")
	public Response updateStopTime(@RequestBody WipStopTimeInfo wipStopTimeInfo) {

		LOGGER.info("StopTimeController，updateStopTime方法，参数对象:{}", wipStopTimeInfo);
		if (Objects.isNull(wipStopTimeInfo)) {
			throw new RuntimeException("非法参数异常！");
		} 
		Map<String, Object> localCoAreaMap = new HashMap<String, Object>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			localCoAreaMap = onlineServiceImpl.getAreaInfoById(wipStopTimeInfo.getAreaId());
			 String areaId = String.valueOf(localCoAreaMap.get("AREA_ID"));
			//校验
			String sql1 = "SELECT * FROM T_WIP_STOP_TIME_INFO WHERE id != ? and  AREA_ID=? AND NOT(( STOP_END < ? ) OR (STOP_BEGIN > ?))";
			List<Map<String, Object>> countNameEND = daoSupport.queryForMapList(sql1,
					new Object[] { wipStopTimeInfo.getId(),areaId, wipStopTimeInfo.getStopBegin(), wipStopTimeInfo.getStopEnd() });
			if (null != countNameEND && countNameEND.size() > 0) {
				return Result.fail("与该线体原有无效时间有交叉，请重新选择无效时间"); 
			}
			wipStopTimeInfo.setStopSource("1");
			wipStopTimeInfo.setCreateTime(DateKit.currentTime());
			wipStopTimeInfo.setCreateUser(userPrincipal.getUserId());
			wipStopTimeInfo.setAreaId(areaId);  
			if (null == wipStopTimeInfo.getStopEnd()) {
				wipStopTimeInfo.setStatus("1");
			} else {
				wipStopTimeInfo.setStatus("2");
			}
			daoSupport.update(wipStopTimeInfo); 
			TableOperateLoger.SaveTablerOperateLog(wipStopTimeInfo.getClass().getAnnotation(Table.class).value(), userPrincipal.getDataAuth(),
					userPrincipal.getUserId(), userPrincipal.getUserDetails().getName(), "2", JsonKit.toJson(wipStopTimeInfo),
					"moredev.productionctrl.productioncontrol.wipstoptime.web.WipStopTimeController", wipStopTimeInfo.getId(), "1");
			
		}catch (Exception e) {
			LOGGER.error(e.getMessage());
			return Result.fail("修改异常");
		}

		return Result.success("修改成功!");
	}
	/**   
	* 
	* @FunctionName: 维护 
	*/
	@PostMapping("/maintain")
	public Response maintain(@RequestBody WipStopTimeInfo wipStopTimeInfo) {

		LOGGER.info("StopTimeController，maintain方法，参数对象:{}", wipStopTimeInfo);
		if (Objects.isNull(wipStopTimeInfo)) {
			throw new RuntimeException("非法参数异常！");
		} 
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			WipStopTimeInfo updateStopTimeInfo = new WipStopTimeInfo();
			updateStopTimeInfo.setStatus("3");
			updateStopTimeInfo.setMtTime(DateKit.currentTime());
			updateStopTimeInfo.setMtUser(userPrincipal.getUserId());
			updateStopTimeInfo.setMtReason(wipStopTimeInfo.getMtReason());
			updateStopTimeInfo.setId(wipStopTimeInfo.getId());
			daoSupport.update(updateStopTimeInfo); 
			TableOperateLoger.SaveTablerOperateLog(wipStopTimeInfo.getClass().getAnnotation(Table.class).value(), userPrincipal.getDataAuth(),
					userPrincipal.getUserId(), userPrincipal.getUserDetails().getName(), "2", JsonKit.toJson(updateStopTimeInfo),
					"moredev.productionctrl.productioncontrol.wipstoptime.web.WipStopTimeController", updateStopTimeInfo.getId(), "1");
			
		}catch (Exception e) {
			LOGGER.error(e.getMessage());
			return Result.fail("维护异常");
		}

		return Result.success("维护成功!");
	}
	/**   
	* 
	* @FunctionName: 审核 
	*/
	@PostMapping("/audit")
	public Response audit(@RequestBody Map<String,Object> map) {

		LOGGER.info("StopTimeController，maintain方法，参数对象:{}", map);
		if (Objects.isNull(map)) {
			throw new RuntimeException("非法参数异常！");
		} 
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			WipStopTimeInfo updateStopTimeInfo = new WipStopTimeInfo();
			String isAgree = String.valueOf(map.get("isAgree"));
			if (isAgree.equals("1")) {
				updateStopTimeInfo.setStatus("5");
			} else if (isAgree.equals("0")) {
				updateStopTimeInfo.setStatus("4");
			}
		
			updateStopTimeInfo.setAuditTime(DateKit.currentTime());
			updateStopTimeInfo.setAuditUser(userPrincipal.getUserId());
			updateStopTimeInfo.setAuditMemo(StrKit.toString(map.get("auditMemo")));
			updateStopTimeInfo.setId(String.valueOf(map.get("id")));
			daoSupport.update(updateStopTimeInfo); 
			TableOperateLoger.SaveTablerOperateLog(updateStopTimeInfo.getClass().getAnnotation(Table.class).value(), userPrincipal.getDataAuth(),
					userPrincipal.getUserId(), userPrincipal.getUserDetails().getName(), "2", JsonKit.toJson(updateStopTimeInfo),
					"moredev.productionctrl.productioncontrol.wipstoptime.web.WipStopTimeController", updateStopTimeInfo.getId(), "1");
			
		}catch (Exception e) {
			LOGGER.error(e.getMessage());
			return Result.fail("审核异常");
		}

		return Result.success("审核成功!");
	}
	/**   
	* 
	* @throws Exception 
	 * @FunctionName: 新增 
	*/
	@PostMapping("/getGanttDataInfo")
	public Response getGanttDataInfo()  {
		
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		LOGGER.info("StopTimeController，getGanttDataInfo方法，参数对象:{}", data.toString());
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
				.withZone(ZoneId.systemDefault());
		Map<String, Object> ganttChartInfoMap = new HashMap<String, Object>();
		Map<String, Object> localCoAreaMap = new HashMap<String, Object>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			String areaSn = "";
			List<Map<String, Object>> stopTimeInfo = new ArrayList<Map<String, Object>>();
			stopTimeInfo = onlineServiceImpl.getGanttDataInfo();
			List<Map<String, Object>> timeList = new ArrayList<Map<String, Object>>();
			List<List<Map<String, Object>>> timeAllList = new ArrayList<List<Map<String, Object>>>();

			if (stopTimeInfo != null && stopTimeInfo.size() > 0) {
				areaSn = stopTimeInfo.get(0).get("AREA_SN").toString();
				timeList.add(stopTimeInfo.get(0));
				for (int i = 0; i < stopTimeInfo.size(); i++) {
					if (i < stopTimeInfo.size() - 1) {
						String thisEnd = stopTimeInfo.get(i).get("STOP_END").toString().split(" ")[0];
						String nextBegin = stopTimeInfo.get(i + 1).get("STOP_BEGIN").toString().split(" ")[0];
						if (thisEnd.equals(nextBegin)) { // 前一个的结束和后一个开始的时间 是否在同一天
							timeList.add(stopTimeInfo.get(i + 1));
						} else {
							timeAllList.add(timeList);
							timeList = new ArrayList<Map<String, Object>>();
							timeList.add(stopTimeInfo.get(i + 1));
						}
					}
				}
				timeAllList.add(timeList);
			}
			Date allStartTime = null;
			Date allEndTime = null;
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			List<List<Date>> dateAllList = new ArrayList<List<Date>>(); // 横跨几天
			String lastEndDateString = ""; // 前一个的最后一天
			for (int i = 0; i < timeAllList.size(); i++) {
				String startDateString = timeAllList.get(i).get(0).get("STOP_BEGIN").toString().split(" ")[0];
				String endDateString = timeAllList.get(i).get(timeAllList.get(i).size() - 1).get("STOP_END").toString()
						.split(" ")[0];
				// 修改 使用equal() 方法比较值
				// if (lastEndDateString!="") {
				if (!"".equals(lastEndDateString)) {
					//// 两个停线时间 间隔时间的所有日期

					Date lastEndDate = sdf.parse(lastEndDateString);
					Date startDate = sdf.parse(startDateString);
					Long spi = (startDate.getTime()) - (lastEndDate.getTime());

					Long step = spi / (24 * 60 * 60 * 1000);// 相隔天数
					List<Date> dateList = new ArrayList<Date>();
					dateList.add(startDate);
					for (int j = 1; j <= step; j++) {
						dateList.add(new Date(dateList.get(j - 1).getTime() - (24 * 60 * 60 * 1000)));// 比上一天减一
					}
					dateList.remove(0);
					Collections.reverse(dateList);
					dateList.remove(0);
					dateAllList.add(dateList);
					lastEndDateString = "";
				}
				
				Date startDate = sdf.parse(startDateString);

				Date endDate = sdf.parse(endDateString);
				if (i == 0) {
					allStartTime = startDate;
				}
				if (i == timeAllList.size() - 1) {
					allEndTime = endDate;
				}
				// 获取 停线开始时间 和停线结束时间的日期 以及间隔日期
				Long spi = endDate.getTime() - startDate.getTime();
				Long step = spi / (24 * 60 * 60 * 1000);// 相隔天数
				List<Date> dateList = new ArrayList<Date>();
				dateList.add(endDate);
				if (!startDate.equals(endDate)) {
					for (int j = 1; j <= step; j++) {
						dateList.add(new Date(dateList.get(j - 1).getTime() - (24 * 60 * 60 * 1000)));// 比上一天减一
					}
				}

				lastEndDateString = endDateString;
				Collections.reverse(dateList);
				dateAllList.add(dateList);
			}

			float StopTimeinChuo = 0F;
			float workTime = 0F;
			float workCompareStop = 0F;
			List<Map<String, Object>> resultListMapList = new ArrayList<Map<String, Object>>();

			String startString = "";
			for (int i = 0; i < dateAllList.size(); i++) {
				SimpleDateFormat sdfHMS = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				// 停线名 停线日期
				for (int j = 0; j < dateAllList.get(i).size(); j++) {
					Map<String, Object> resultListMap = new HashMap<String, Object>();
					List resultList = new ArrayList<>();
					Map<String, Object> resultMap = new HashMap<String, Object>();
					// 工作时间
					// 获取工作时间
					Date startDate = dateAllList.get(i).get(j);
					SimpleDateFormat sdfWeek = new SimpleDateFormat("EEEE");
					String week = sdfWeek.format(startDate);
					Calendar cal = Calendar.getInstance();
					cal.setTime(startDate);

					int month = cal.get(Calendar.MONTH) + 1;
					Map<String, Object> mapDayWorkTime = new HashMap<String, Object>();
					Date workEndCompare = null;
					Date workStartCompare = null;
					// 获取工作时间
					List<Map> workTimeList = new ArrayList() ;
					workTimeList = onlineServiceImpl.getWorkTimeByCalendar("1",areaSn,"");
					List<Map> _calList = workTimeList.stream().filter(
								x -> String.valueOf(x.get("WORK_CLASS")).equals("晚班")).collect(Collectors.toList());
					if (_calList.size() == 0) {
						String flag="1";
						flag="1";
					 }else {
						 mapDayWorkTime =_calList.get(0); //WORK_CLASS
							
					 }
					 
					List<Date> workTimeStartInDate = new ArrayList<Date>();
					List<Date> workTimeEndInDate = new ArrayList<Date>();
					if (mapDayWorkTime != null && !mapDayWorkTime.isEmpty()) {
						mapDayWorkTime.put("COLOR", "#91d04e");
						mapDayWorkTime.put("NAME", "工作时间-晚班");
						mapDayWorkTime.put("START_TIME",  String.valueOf(mapDayWorkTime.get("WORK_BEGIN").toString().replace("1970-01-01 ", "").replace(".0", "")));
						mapDayWorkTime.put("END_TIME",    String.valueOf(mapDayWorkTime.get("WORK_END").toString().replace("1970-01-01 ", "").replace(".0", "")));
						
						String starTimeWork = "2021-05-06 " + String.valueOf(mapDayWorkTime.get("START_TIME")); // 2021-05-06
																												// 为虚假数据，可更改为1970之后，默认的1970无法正常使用时间戳。
						String endTimeWork = "2021-05-06 " + String.valueOf(mapDayWorkTime.get("END_TIME"));
						String standardTimeWork = "2021-05-06 00:00:00";
						SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						// 与后面计算 相交时间
						workStartCompare = sdfHMS
								.parse("2021-05-06 " + String.valueOf(mapDayWorkTime.get("START_TIME")));
						workEndCompare = sdfHMS.parse("2021-05-06 " + String.valueOf(mapDayWorkTime.get("END_TIME")));
						workTimeStartInDate.add(workStartCompare);
						workTimeEndInDate.add(workEndCompare);
						Date startDateTime = sdfTime.parse(starTimeWork);
						Date endDateTime = sdfTime.parse(endTimeWork);
						Date standDateTime = sdfTime.parse(standardTimeWork);
						float timeChuoStand = standDateTime.getTime();
						float timeChuoStart = startDateTime.getTime();
						float timeChuoEnd = endDateTime.getTime();
						float timeReduce = timeChuoEnd - timeChuoStart;
						workTime += timeReduce;
						// 甘特图 图的开始位置 和 位置长度
						mapDayWorkTime.put("TIME_LENGTH", timeReduce / 1000 / (60 * 60 * 2));
						mapDayWorkTime.put("STARTS_POSITION", (timeChuoStart - timeChuoStand) / 1000 / (60 * 60 * 2));
						resultList.add(mapDayWorkTime);
					}
					Map<String, Object> mapDayWorkTimeMor = new HashMap<String, Object>();
			
					// 获取工作时间
					_calList = workTimeList.stream().filter(
							x -> String.valueOf(x.get("WORK_CLASS")).equals("早班")).collect(Collectors.toList());
					if (_calList.size() == 0) {
						String flag="1";
					 }else {
						 mapDayWorkTimeMor =_calList.get(0); //WORK_CLASS
							
					 }
					//mapDayWorkTimeMor = BussWIPStopTimeInfo.getFactoryDate("早班", String.valueOf(month), week, dataAuth);
					if (mapDayWorkTimeMor != null && !mapDayWorkTimeMor.isEmpty()) {
						mapDayWorkTimeMor.put("COLOR", "#91d04e");
						mapDayWorkTimeMor.put("NAME", "工作时间-早班");
						mapDayWorkTimeMor.put("START_TIME",  String.valueOf(mapDayWorkTimeMor.get("WORK_BEGIN").toString().replace("1970-01-01 ", "").replace(".0", "")));
						mapDayWorkTimeMor.put("END_TIME",    String.valueOf(mapDayWorkTimeMor.get("WORK_END").toString().replace("1970-01-01 ", "").replace(".0", "")));
						
						// mapDayWorkTime.put("START_TIME", "");
						// mapDayWorkTime.put("END_TIME", "");
						String starTimeWork = "2021-05-06 " + String.valueOf(mapDayWorkTimeMor.get("START_TIME")); // 2021-05-06
																													// 为虚假数据，可更改为1970之后，默认的1970无法正常使用时间戳。
						String endTimeWork = "2021-05-06 " + String.valueOf(mapDayWorkTimeMor.get("END_TIME"));
						String standardTimeWork = "2021-05-06 00:00:00";
						SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						// 与后面计算 相交时间
						workStartCompare = sdfHMS
								.parse("2021-05-06 " + String.valueOf(mapDayWorkTimeMor.get("START_TIME")));
						workEndCompare = sdfHMS
								.parse("2021-05-06 " + String.valueOf(mapDayWorkTimeMor.get("END_TIME")));
						workTimeStartInDate.add(workStartCompare);
						workTimeEndInDate.add(workEndCompare);
						Date startDateTime = sdfTime.parse(starTimeWork);
						Date endDateTime = sdfTime.parse(endTimeWork);
						Date standDateTime = sdfTime.parse(standardTimeWork);
						float timeChuoStand = standDateTime.getTime();
						float timeChuoStart = startDateTime.getTime();
						float timeChuoEnd = endDateTime.getTime();
						float timeReduce = timeChuoEnd - timeChuoStart;
						workTime += timeReduce;
						// 甘特图 图的开始位置 和 位置长度
						mapDayWorkTimeMor.put("TIME_LENGTH", timeReduce / 1000 / (60 * 60 * 2));
						mapDayWorkTimeMor.put("STARTS_POSITION",
								(timeChuoStart - timeChuoStand) / 1000 / (60 * 60 * 2));
						resultList.add(mapDayWorkTimeMor);
					}
					Map<String, Object> mapDayWorkTimeAft = new HashMap<String, Object>();
					// 获取工作时间
					_calList = workTimeList.stream().filter(
							x -> String.valueOf(x.get("WORK_CLASS")).equals("午班")).collect(Collectors.toList());
					if (_calList.size() == 0) {
						String flag="1";
					 }else {
						 mapDayWorkTimeAft =_calList.get(0); //WORK_CLASS
							
					 }
					//mapDayWorkTimeAft = BussWIPStopTimeInfo.getFactoryDate("午班", String.valueOf(month), week, dataAuth);
					if (mapDayWorkTimeAft != null && !mapDayWorkTimeAft.isEmpty()) {
						mapDayWorkTimeAft.put("COLOR", "#91d04e");
						mapDayWorkTimeAft.put("NAME", "工作时间-午班");
						mapDayWorkTimeAft.put("START_TIME",  String.valueOf(mapDayWorkTimeAft.get("WORK_BEGIN").toString().replace("1970-01-01 ", "").replace(".0", "")));
						mapDayWorkTimeAft.put("END_TIME",    String.valueOf(mapDayWorkTimeAft.get("WORK_END").toString().replace("1970-01-01 ", "").replace(".0", "")));
						
						// mapDayWorkTime.put("START_TIME", "");
						// mapDayWorkTime.put("END_TIME", "");
						String starTimeWork = "2021-05-06 " + String.valueOf(mapDayWorkTimeAft.get("START_TIME")); // 2021-05-06
																													// 为虚假数据，可更改为1970之后，默认的1970无法正常使用时间戳。
						String endTimeWork = "2021-05-06 " + String.valueOf(mapDayWorkTimeAft.get("END_TIME"));
						String standardTimeWork = "2021-05-06 00:00:00";
						SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						// 与后面计算 相交时间
						workStartCompare = sdfHMS
								.parse("2021-05-06 " + String.valueOf(mapDayWorkTimeAft.get("START_TIME")));
						workEndCompare = sdfHMS
								.parse("2021-05-06 " + String.valueOf(mapDayWorkTimeAft.get("END_TIME")));
						workTimeStartInDate.add(workStartCompare);
						workTimeEndInDate.add(workEndCompare);
						Date startDateTime = sdfTime.parse(starTimeWork);
						Date endDateTime = sdfTime.parse(endTimeWork);
						Date standDateTime = sdfTime.parse(standardTimeWork);
						float timeChuoStand = standDateTime.getTime();
						float timeChuoStart = startDateTime.getTime();
						float timeChuoEnd = endDateTime.getTime();
						float timeReduce = timeChuoEnd - timeChuoStart;
						workTime += timeReduce;
						// 甘特图 图的开始位置 和 位置长度
						mapDayWorkTimeAft.put("TIME_LENGTH", timeReduce / 1000 / (60 * 60 * 2));
						mapDayWorkTimeAft.put("STARTS_POSITION",
								(timeChuoStart - timeChuoStand) / 1000 / (60 * 60 * 2));
						resultList.add(mapDayWorkTimeAft);
					}

					// for (int k = 0; k < timeAllList.get(i).size(); k++) {
					for (int k = 0; k < timeAllList.size(); k++) {
						for (int k2 = 0; k2 < timeAllList.get(k).size(); k2++) {
							String startDateString = timeAllList.get(k).get(k2).get("STOP_BEGIN").toString()
									.split(" ")[0];
							String endDateString = timeAllList.get(k).get(k2).get("STOP_END").toString().split(" ")[0];
							Date startDateStop = sdf.parse(startDateString);
							Date endDateStop = sdf.parse(endDateString);

							String isContinue = "";
							if (dateAllList.get(i).get(j).equals(startDateStop)
									&& dateAllList.get(i).get(j).equals(endDateStop)) {
								// 记录这个时间段，停线时间从开始到结束
								mapDayWorkTime = new HashMap<String, Object>();
								String typeColor = onlineServiceImpl.getStopTypeColor(
										timeAllList.get(k).get(k2).get("STOP_TYPE").toString());
								mapDayWorkTime.put("COLOR", typeColor);
								mapDayWorkTime.put("NAME", timeAllList.get(k).get(k2).get("STOP_TYPE_NAME").toString());
								SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
								mapDayWorkTime.put("START_TIME",
										sdfTime.parse(timeAllList.get(k).get(k2).get("STOP_BEGIN").toString()));
								mapDayWorkTime.put("END_TIME",
										sdfTime.parse(timeAllList.get(k).get(k2).get("STOP_END").toString()));
								String standardTimeWork = timeAllList.get(k).get(k2).get("STOP_BEGIN").toString()
										.split(" ")[0] + " 00:00:00";

								Date startTimeCompare = sdfHMS.parse("2021-05-06 "
										+ timeAllList.get(k).get(k2).get("STOP_BEGIN").toString().split(" ")[1]);
								Date endTimeCompare = sdfHMS.parse("2021-05-06 "
										+ timeAllList.get(k).get(k2).get("STOP_END").toString().split(" ")[1]);
								if (workTimeEndInDate != null && workTimeStartInDate != null) {
									for (int l = 0; l < workTimeEndInDate.size(); l++) {
										if (workTimeStartInDate.get(l).after(startTimeCompare)
												&& workTimeEndInDate.get(l).after(endTimeCompare)
												&& workTimeStartInDate.get(l).before(endTimeCompare)) {
											workCompareStop += endTimeCompare.getTime()
													- workTimeStartInDate.get(l).getTime();
										} else if (workTimeStartInDate.get(l).before(startTimeCompare)
												&& workTimeEndInDate.get(l).after(endTimeCompare)) {
											workCompareStop += endTimeCompare.getTime() - startTimeCompare.getTime();
										} else if (workTimeStartInDate.get(l).before(startTimeCompare)
												&& workTimeEndInDate.get(l).before(endTimeCompare)
												&& workTimeEndInDate.get(l).after(startTimeCompare)) {
											workCompareStop += workTimeEndInDate.get(l).getTime()
													- startTimeCompare.getTime();
										} else if (workTimeStartInDate.get(l).after(startTimeCompare)
												&& workTimeEndInDate.get(l).before(endTimeCompare)) {
											workCompareStop += workTimeEndInDate.get(l).getTime()
													- workTimeStartInDate.get(l).getTime();
										}
									}

								}

								Date standardStopDateTime = sdfTime.parse(standardTimeWork); // 标准时间
								Date startStopDateTime = sdfTime
										.parse(timeAllList.get(k).get(k2).get("STOP_BEGIN").toString());
								Date endStopDateTime = sdfTime
										.parse(timeAllList.get(k).get(k2).get("STOP_END").toString());
								float timeChuoStart = startStopDateTime.getTime();
								float timeChuoEnd = endStopDateTime.getTime();
								float timeChuostandard = standardStopDateTime.getTime();
								float timeReduce = timeChuoEnd - timeChuoStart;
								StopTimeinChuo += timeReduce;
								mapDayWorkTime.put("STARTS_POSITION",
										(timeChuoStart - timeChuostandard) / 1000 / (60 * 60 * 2));
								mapDayWorkTime.put("TIME_LENGTH", timeReduce / 1000 / (60 * 60 * 2));
								resultList.add(mapDayWorkTime);
								isContinue = "Y";
							} else if (dateAllList.get(i).get(j).equals(startDateStop)) {

								// 开始时间 跳转下去 停线时间从当前时间 到0点 break
								mapDayWorkTime = new HashMap<String, Object>();
								String typeColor = onlineServiceImpl.getStopTypeColor(
										timeAllList.get(k).get(k2).get("STOP_TYPE").toString());
								mapDayWorkTime.put("COLOR", typeColor);
								mapDayWorkTime.put("NAME", timeAllList.get(k).get(k2).get("STOP_TYPE_NAME").toString());
								SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
								mapDayWorkTime.put("START_TIME",
										sdfTime.parse(timeAllList.get(k).get(k2).get("STOP_BEGIN").toString()));
								mapDayWorkTime.put("END_TIME",
										sdfTime.parse(timeAllList.get(k).get(k2).get("STOP_END").toString()));

								String standardTimeWork = timeAllList.get(k).get(k2).get("STOP_BEGIN").toString()
										.split(" ")[0] + " 00:00:00";
								Date startTimeCompare = sdfHMS.parse("2021-05-06 "
										+ timeAllList.get(k).get(k2).get("STOP_END").toString().split(" ")[1]);
								Date endTimeCompare = sdfHMS.parse("2021-05-06 23:59:59");
								if (workTimeEndInDate != null && workTimeStartInDate != null) {
									for (int l = 0; l < workTimeEndInDate.size(); l++) {
										if (workTimeStartInDate.get(l).after(startTimeCompare)
												&& workTimeEndInDate.get(l).after(endTimeCompare)
												&& workTimeStartInDate.get(l).before(endTimeCompare)) {
											workCompareStop += endTimeCompare.getTime()
													- workTimeStartInDate.get(l).getTime();
										} else if (workTimeStartInDate.get(l).before(startTimeCompare)
												&& workTimeEndInDate.get(l).after(endTimeCompare)) {
											workCompareStop += endTimeCompare.getTime() - startTimeCompare.getTime();
										} else if (workTimeStartInDate.get(l).before(startTimeCompare)
												&& workTimeEndInDate.get(l).before(endTimeCompare)
												&& workTimeEndInDate.get(l).after(startTimeCompare)) {
											workCompareStop += workTimeEndInDate.get(l).getTime()
													- startTimeCompare.getTime();
										} else if (workTimeStartInDate.get(l).after(startTimeCompare)
												&& workTimeEndInDate.get(l).before(endTimeCompare)) {
											workCompareStop += workTimeEndInDate.get(l).getTime()
													- workTimeStartInDate.get(l).getTime();
										}
									}

								}
								Date standardStopDateTime = sdfTime.parse(standardTimeWork);
								Date startStopDateTime = sdfTime
										.parse(timeAllList.get(k).get(k2).get("STOP_BEGIN").toString());
								Date endStopDateTime = sdfTime
										.parse(timeAllList.get(k).get(k2).get("STOP_BEGIN").toString().split(" ")[0]
												+ " 23:59:59");
								float timeChuoStand = standardStopDateTime.getTime();
								float timeChuoStart = startStopDateTime.getTime();
								float timeChuoEnd = endStopDateTime.getTime();
								float timeReduce = timeChuoEnd - timeChuoStart;
								StopTimeinChuo += timeReduce;
								mapDayWorkTime.put("STARTS_POSITION",
										(timeChuoStart - timeChuoStand) / 1000 / (60 * 60 * 2));
								mapDayWorkTime.put("TIME_LENGTH", timeReduce / 1000 / (60 * 60 * 2));
								resultList.add(mapDayWorkTime);
								break;
							} else if (dateAllList.get(i).get(j).equals(endDateStop)) {
								// 停线时间从0点到结尾时间
								mapDayWorkTime = new HashMap<String, Object>();
								String typeColor = onlineServiceImpl.getStopTypeColor(
										timeAllList.get(k).get(k2).get("STOP_TYPE").toString());
								mapDayWorkTime.put("COLOR", typeColor);
								mapDayWorkTime.put("NAME", timeAllList.get(k).get(k2).get("STOP_TYPE_NAME").toString());
								SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
								mapDayWorkTime.put("START_TIME",
										sdfTime.parse(timeAllList.get(k).get(k2).get("STOP_BEGIN").toString()));
								mapDayWorkTime.put("END_TIME",
										sdfTime.parse(timeAllList.get(k).get(k2).get("STOP_END").toString()));
								String standardTimeWork = timeAllList.get(k).get(k2).get("STOP_END").toString()
										.split(" ")[0] + " 00:00:00";
								Date startTimeCompare = sdfHMS.parse("2021-05-06 00:00:00");
								Date endTimeCompare = sdfHMS.parse("2021-05-06 "
										+ timeAllList.get(k).get(k2).get("STOP_END").toString().split(" ")[1]);
								if (workTimeEndInDate != null && workTimeStartInDate != null) {
									for (int l = 0; l < workTimeEndInDate.size(); l++) {
										if (workTimeStartInDate.get(l).after(startTimeCompare)
												&& workTimeEndInDate.get(l).after(endTimeCompare)
												&& workTimeStartInDate.get(l).before(endTimeCompare)) {
											workCompareStop += endTimeCompare.getTime()
													- workTimeStartInDate.get(l).getTime();
										} else if (workTimeStartInDate.get(l).before(startTimeCompare)
												&& workTimeEndInDate.get(l).after(endTimeCompare)) {
											workCompareStop += endTimeCompare.getTime() - startTimeCompare.getTime();
										} else if (workTimeStartInDate.get(l).before(startTimeCompare)
												&& workTimeEndInDate.get(l).before(endTimeCompare)
												&& workTimeEndInDate.get(l).after(startTimeCompare)) {
											workCompareStop += workTimeEndInDate.get(l).getTime()
													- startTimeCompare.getTime();
										} else if (workTimeStartInDate.get(l).after(startTimeCompare)
												&& workTimeEndInDate.get(l).before(endTimeCompare)) {
											workCompareStop += workTimeEndInDate.get(l).getTime()
													- workTimeStartInDate.get(l).getTime();
										}
									}

								}
								Date startStopDateTime = sdfTime
										.parse(timeAllList.get(k).get(k2).get("STOP_END").toString().split(" ")[0]
												+ " 00:00:00");
								Date endStopDateTime = sdfTime
										.parse(timeAllList.get(k).get(k2).get("STOP_END").toString());
								Date standardStopDateTime = sdfTime.parse(standardTimeWork);
								float timeChuoStand = standardStopDateTime.getTime();
								float timeChuoStart = startStopDateTime.getTime();
								float timeChuoEnd = endStopDateTime.getTime();
								float timeReduce = timeChuoEnd - timeChuoStart;
								StopTimeinChuo += timeReduce;
								mapDayWorkTime.put("STARTS_POSITION",
										(timeChuoStart - timeChuoStand) / 1000 / (60 * 60 * 2));
								mapDayWorkTime.put("TIME_LENGTH", timeReduce / 1000 / (60 * 60 * 2));
								resultList.add(mapDayWorkTime);
								// 结束时间，收尾下一个 不要break
								isContinue = "Y";
							}else if (!"".equals(isContinue)) {
								// 修改 使用equal() 方法进行值比较
								// else if (isContinue!="") {		
								// 停线一整天
								mapDayWorkTime = new HashMap<String, Object>();
								String typeColor = onlineServiceImpl.getStopTypeColor(
										timeAllList.get(k).get(k2).get("STOP_TYPE").toString());
								mapDayWorkTime.put("COLOR", typeColor);
								mapDayWorkTime.put("NAME", timeAllList.get(k).get(k2).get("STOP_TYPE_NAME").toString());
								SimpleDateFormat sdfTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

								mapDayWorkTime.put("START_TIME",
										sdfTime.parse(timeAllList.get(k).get(k2).get("STOP_BEGIN").toString()));
								mapDayWorkTime.put("END_TIME",
										sdfTime.parse(timeAllList.get(k).get(k2).get("STOP_END").toString()));

								String standardTimeWork = timeAllList.get(k).get(k2).get("STOP_BEGIN").toString()
										.split(" ")[0] + " 00:00:00";
								Date startTimeCompare = sdfHMS.parse("2021-05-06 "
										+ timeAllList.get(k).get(k2).get("STOP_END").toString().split(" ")[1]);
								Date endTimeCompare = sdfHMS.parse("2021-05-06 "
										+ timeAllList.get(k).get(k2).get("STOP_END").toString().split(" ")[1]);
								if (workTimeEndInDate != null && workTimeStartInDate != null) {
									for (int l = 0; l < workTimeEndInDate.size(); l++) {
										if (workTimeStartInDate.get(l).after(startTimeCompare)
												&& workTimeEndInDate.get(l).after(endTimeCompare)
												&& workTimeStartInDate.get(l).before(endTimeCompare)) {
											workCompareStop += endTimeCompare.getTime()
													- workTimeStartInDate.get(l).getTime();
										} else if (workTimeStartInDate.get(l).before(startTimeCompare)
												&& workTimeEndInDate.get(l).after(endTimeCompare)) {
											workCompareStop += endTimeCompare.getTime() - startTimeCompare.getTime();
										} else if (workTimeStartInDate.get(l).before(startTimeCompare)
												&& workTimeEndInDate.get(l).before(endTimeCompare)
												&& workTimeEndInDate.get(l).after(startTimeCompare)) {
											workCompareStop += workTimeEndInDate.get(l).getTime()
													- startTimeCompare.getTime();
										} else if (workTimeStartInDate.get(l).after(startTimeCompare)
												&& workTimeEndInDate.get(l).before(endTimeCompare)) {
											workCompareStop += workTimeEndInDate.get(l).getTime()
													- workTimeStartInDate.get(l).getTime();
										}
									}

								}
								Date standardStopDateTime = sdfTime.parse(standardTimeWork);
								Date startStopDateTime = sdfTime
										.parse(timeAllList.get(k).get(k2).get("STOP_BEGIN").toString().split(" ")[0]
												+ " 00:00:00");
								Date endStopDateTime = sdfTime
										.parse(timeAllList.get(k).get(k2).get("STOP_BEGIN").toString().split(" ")[0]
												+ " 23:59:59");
								float timeChuoStand = standardStopDateTime.getTime();
								float timeChuoStart = startStopDateTime.getTime();
								float timeChuoEnd = endStopDateTime.getTime();
								float timeReduce = timeChuoEnd - timeChuoStart;
								StopTimeinChuo += timeReduce;
								mapDayWorkTime.put("STARTS_POSITION",
										(timeChuoStart - timeChuoStand) / 1000 / (60 * 60 * 2));
								mapDayWorkTime.put("TIME_LENGTH", timeReduce / 1000 / (60 * 60 * 2));
								resultList.add(mapDayWorkTime);
								break;
							}
						}
					}
					String dateToday = sdf.format(dateAllList.get(i).get(j));
					resultListMap.put("ganttDate", dateToday);

					resultListMap.put("ganttTime", resultList);
					resultListMapList.add(resultListMap);
				}

			}
			Map<String, Object> ganttChartInfo = new HashMap<String, Object>();

			List<Map<String, Object>> ganttColorList = new ArrayList<Map<String, Object>>();
			Map<String, Object> ganttColor = new HashMap<String, Object>();
			ganttColor.put("COLOR", "#91d04e");
			ganttColor.put("NAME", "工作时间");
			ganttColorList.add(ganttColor);
			ganttColor = new HashMap<String, Object>();
			ganttColor.put("COLOR", "#bbc0c3");
			ganttColor.put("NAME", "休息时间");
			ganttColorList.add(ganttColor);
			ganttColor = new HashMap<String, Object>();
			ganttColor.put("COLOR", "#f4b181");
			ganttColor.put("NAME", "待料、缺料");
			ganttColorList.add(ganttColor);
			ganttColor = new HashMap<String, Object>();
			ganttColor.put("COLOR", "#036fba");
			ganttColor.put("NAME", "设备故障");
			ganttColorList.add(ganttColor);
			ganttColor = new HashMap<String, Object>();
			ganttColor.put("COLOR", "#6e2f9f");
			ganttColor.put("NAME", "人员因素");
			ganttColorList.add(ganttColor);
			ganttColor = new HashMap<String, Object>();
			ganttColor.put("COLOR", "#EEE685");
			ganttColor.put("NAME", "其他问题");
			ganttColorList.add(ganttColor);
			ganttChartInfo.put("areaName", areaSn);
			ganttChartInfo.put("allInvalidTime", StopTimeinChuo / 1000 / 60); // 停线总时间 min
			if (workTime == 0F) {
				ganttChartInfo.put("invalidTimeProport", 0); // 停线时间占工作时间的百分比
			} else {
				ganttChartInfo.put("invalidTimeProport", (workCompareStop / workTime) * 100); // 停线时间占工作时间的百分比
			}
			ganttChartInfo.put("ganttLegend", ganttColorList);
			ganttChartInfo.put("dataList", resultListMapList);
			//获取开始和截止日期
			String startDate="";
			String endDate="";
			if (CollKit.isNotEmpty(resultListMapList)){
				startDate=(String)resultListMapList.get(0).get("ganttDate");
				endDate=(String)resultListMapList.get(resultListMapList.size()-1).get("ganttDate");
			}
			// 遍历 dataList，处理每个元素中的 ganttTime
			resultListMapList.forEach(dataInfo-> {
				List<Map<String, Object>> ganttTimeList = (List<Map<String, Object>>) dataInfo.get("ganttTime");

					ganttTimeList.forEach(ganttTime -> {
						if (ganttTime!=null) {
							long startTime = DateKit.toInstant((Date)ganttTime.get("START_TIME")).toEpochMilli();
							long endTime = DateKit.toInstant((Date)ganttTime.get("END_TIME")).toEpochMilli();
							String startTimeString = formatter.format(Instant.ofEpochMilli(startTime));
							String endTimeString = formatter.format(Instant.ofEpochMilli(endTime));
							ganttTime.put("START_TIME", startTimeString);
							ganttTime.put("END_TIME", endTimeString);
						}
					});

			});
			ganttChartInfoMap.put("ganttChartsList", ganttChartInfo);
			ganttChartInfoMap.put("startDate",startDate);
			ganttChartInfoMap.put("endDate",endDate);

			
		}catch (Exception e) {
			
			return Result.fail("获取线体的甘特图数据失败");
		}
	
		

		
		return Result.success(ganttChartInfoMap);
	}
	/**   
	* 
	* 删除
	*
	*/
	@DeleteMapping("/delete/{id}")
	public Response maintenanceConfirmation(@PathVariable String id) {

		LOGGER.info("参数对象:{}", id);
		if (Objects.isNull(id)) {
			throw new RuntimeException("非法参数异常！");
		}
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String dataAuth = userPrincipal.getDataAuth();
			AppMoudleDao.delAppMoudle(dataAuth, id);
		}catch (Exception e) {
			return Result.fail("删除异常");
		}

		return Result.success("删除成功!");
	}
	/**   
	* 
	* 删除
	*
	*/
	@PostMapping("/test")
	public Response test() {

		try {
			ItemScmSync sync = new ItemScmSync();
			sync.service();
		}catch (Exception e) {
			return Result.fail("删除异常");
		}

		return Result.success("删除成功!");
	}
}
