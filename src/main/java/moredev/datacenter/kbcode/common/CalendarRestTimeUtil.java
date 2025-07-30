package moredev.datacenter.kbcode.common;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 2024/05/29
 * @author lgh
 *
 *
 */
public class CalendarRestTimeUtil {
	
	
	/**
	 * 连续的时间段
	 * @param startDateString
	 * @param endDateString
	 * @return
	 */
	public static List<String> getDateRange(String startDateString, String endDateString) {
        LocalDate startDate = LocalDate.parse(startDateString);
        LocalDate endDate = LocalDate.parse(endDateString);
        List<String> dateRange = new ArrayList<>();
        LocalDate currentDate = startDate;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        while (!currentDate.isAfter(endDate)) {
            dateRange.add(currentDate.format(formatter));
            currentDate = currentDate.plusDays(1);
        }

        return dateRange;
    }
	/**
	 * 计算时间段有多少的休息时间
	 * @param startDate
	 * @param endDate
	 * @param timeList
	 * @return
	 */
	public static List<Map<String, Object>> generateRestTimeList(String date, List<Map<String, Object>> timeList) {
        List<Map<String, Object>> restList = new ArrayList<>();

        DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_DATE;
        LocalDate startDate = LocalDate.parse(date, dateFormatter);

        for (Map<String, Object> time : timeList) {
            String startTimeString = (String) time.get("startTime");
            String endTimeString = (String) time.get("endTime");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ISO_TIME;
            LocalTime startTime = LocalTime.parse(startTimeString, timeFormatter);
            LocalTime endTime = LocalTime.parse(endTimeString, timeFormatter);
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            Map<String, Object> restMap = new HashMap<>();
            restMap.put("restStartTime", startDate.atTime(startTime).format(outputFormatter));
            restMap.put("restEndTime", startDate.atTime(endTime).format(outputFormatter));
            restList.add(restMap);
        }

        return restList;
    }
	
	/**
	 * 合并有交集的休息时间
	 * @param restList
	 * @return
	 */
	public static List<Map<String, Object>> mergeOverlapping(List<Map<String, Object>> restList) {
        List<Map<String, Object>> mergedList = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 将字符串类型的时间转换成Date类型方便比较
        List<Date> startTimes = new ArrayList<>();
        List<Date> endTimes = new ArrayList<>();

        for (Map<String, Object> rest : restList) {
            try {
                startTimes.add(sdf.parse((String) rest.get("restStartTime")));
                endTimes.add(sdf.parse((String) rest.get("restEndTime")));
            } catch (Throwable e) {
               // e.printStackTrace();
            }
        }

        // 对开始时间和结束时间分别排序
        Collections.sort(startTimes);
        Collections.sort(endTimes);

        Date currentStart = startTimes.get(0);
        Date currentEnd = endTimes.get(0);

        for (int i = 1; i < startTimes.size(); i++) {
            if (startTimes.get(i).before(currentEnd)) {
                // 当前时间段与下一个时间段有重叠，更新当前结束时间
                if (endTimes.get(i).after(currentEnd)) {
                    currentEnd = endTimes.get(i);
                }
            } else {
                // 没有重叠，将当前时间段加入结果列表，并更新当前时间段为下一个时间段
                Map<String, Object> mergedMap = new HashMap<>();
                mergedMap.put("restStartTime", sdf.format(currentStart));
                mergedMap.put("restEndTime", sdf.format(currentEnd));
                mergedList.add(mergedMap);

                currentStart = startTimes.get(i);
                currentEnd = endTimes.get(i);
            }
        }

        // 添加最后一个时间段
        Map<String, Object> mergedMap = new HashMap<>();
        mergedMap.put("restStartTime", sdf.format(currentStart));
        mergedMap.put("restEndTime", sdf.format(currentEnd));
        mergedList.add(mergedMap);

        return mergedList;
    }
	
	/** 计算最终休息时长是多久
	 * @param dutyMap
	 * @param restList
	 * @return
	 */
	public static double calculateTotalWorkHours(Map<String, String> dutyMap, List<Map<String, Object>> restList) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        double totalDutyTime = 0;

        try {
            long dutyStartTime = sdf.parse(dutyMap.get("dutyStartTime")).getTime();
            long dutyEndTime = sdf.parse(dutyMap.get("dutyEndTime")).getTime();

            // 过滤掉超出dutyMap时间部分的休息时间
            List<Map<String, Object>> filteredRestList = new ArrayList<>();
            for (Map<String, Object> rest : restList) {
                long restStartTime = sdf.parse((String) rest.get("restStartTime")).getTime();
                long restEndTime = sdf.parse((String) rest.get("restEndTime")).getTime();
                if (restStartTime <= dutyStartTime && restEndTime >= dutyEndTime) {
                    return 0; // 如果休息时间完全覆盖了工作时间，则返回0
                }
                if (restStartTime < dutyStartTime) {
                    rest.put("restStartTime", dutyMap.get("dutyStartTime"));
                }
                if (restEndTime > dutyEndTime) {
                    rest.put("restEndTime", dutyMap.get("dutyEndTime"));
                }
                if (restStartTime < dutyEndTime && restEndTime > dutyStartTime) {
                    filteredRestList.add(rest);
                }
            }

            filteredRestList.sort(Comparator.comparing(o -> (String) o.get("restStartTime")));
            long currentStart = dutyStartTime;
            long currentEnd = dutyStartTime;

            for (Map<String, Object> rest : filteredRestList) {
                long restStartTime = sdf.parse((String) rest.get("restStartTime")).getTime();
                long restEndTime = sdf.parse((String) rest.get("restEndTime")).getTime();

                if (restStartTime > currentEnd) {
                    totalDutyTime += (restStartTime - currentEnd);
                }
                if (restEndTime > currentEnd) {
                    currentEnd = restEndTime;
                }
            }

            if (currentEnd < dutyEndTime) {
                totalDutyTime += (dutyEndTime - currentEnd);
            }

            // 转换为小时 四舍五入保留2为小数
            return Math.round(totalDutyTime / (1000.0 * 60 * 60) * 100.0) / 100.0;
        } catch (Throwable e) {
            return 0;
        }
    }
	
	/**
	 * 指定周几
	 * @param startDateString
	 * @param endDateString
	 * @param monday
	 * @return
	 */
	public static List<String> getMondaysInDateRange(String startDateString, String endDateString, DayOfWeek monday) {
        LocalDate startDate = LocalDate.parse(startDateString);
        LocalDate endDate = LocalDate.parse(endDateString);

        List<String> mondays = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            if (current.getDayOfWeek() == monday) {
                mondays.add(current.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }
            current = current.plusDays(1);
        }
        return mondays;
    }
	
	
	/**
	 * 连续月份
	 * @param startMonth
	 * @param endMonth
	 * @return
	 */
    public static List<String> generateMonthsList(String startTime, String endTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        YearMonth startYearMonth = YearMonth.parse(startTime, formatter);
        YearMonth endYearMonth = YearMonth.parse(endTime, formatter);
        
        List<String> monthsList = new ArrayList<>();
        for (YearMonth yearMonth = startYearMonth; !yearMonth.isAfter(endYearMonth); yearMonth = yearMonth.plusMonths(1)) {
            monthsList.add(yearMonth.format(formatter));
        }
        
        return monthsList;
    }
	
	
}
