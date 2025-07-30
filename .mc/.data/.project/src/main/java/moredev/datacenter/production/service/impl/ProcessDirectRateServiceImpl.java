package moredev.datacenter.production.service.impl;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.datacenter.production.dao.ProcessDirectRateDao;
import moredev.datacenter.production.service.ProcessDirectRateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName ProcessDirectRateServiceImpl
 * @Description TODO
 * @Author mkc
 * @Date 2024/4/17 10:05
 */
@Service
public class ProcessDirectRateServiceImpl implements ProcessDirectRateService {
    @Autowired
    ProcessDirectRateDao processDirectRateDao;

    @Override
    public Map<String, Object> getProcessDirectRate(Map<String, Object> requestMap) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        if (ObjectKit.isNull(requestMap.get("startTime")) || ObjectKit.isNull(requestMap.get("endTime"))) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("筛选时间错误", "default_module"));
        }
        requestMap.put("userId", userPrincipal.getUserId());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        requestMap.put("startTime", sdf.format(requestMap.get("startTime")));
        requestMap.put("endTime", sdf.format(requestMap.get("endTime")));
        List<Map<String, Object>> list = processDirectRateDao.queryProcessDirectRate(requestMap);

        Map<String, Object> resultMap = new HashMap<>();
        // 按照维度和给定的时间范围获取所有的连续日期
        List<String> datesBetween = getDatesBetween(requestMap.get("startTime").toString(), requestMap.get("endTime").toString(), requestMap.getOrDefault("chooseDate", "1").toString());
        resultMap.put("echartsXaxis", datesBetween);
        List<Map<String, Object>> seriesData = new ArrayList<>();
        // 对数据库结果集根据线体名称进行分组
        list.stream().map(e -> MapKit.convertMapKey(e, MapKeyCaseEnum.UPPER)).collect(Collectors.groupingBy(e -> ObjectKit.isNotEmpty(e.get("GROUP_NAME")) ? e.get("GROUP_NAME") : "")).forEach((k, v) -> {
            Map<String, Object> seriesMap = new HashMap<>();
            List<String> seriesList = new ArrayList<>();
            seriesMap.put("name", k);
            seriesMap.put("type", "line");
            // 连续日期集合对照分组后的数据进行数据完善补全
            datesBetween.forEach(e -> {
                Double directRate = v.stream().filter(d -> StrKit.equals(e, d.get("STATIS_DATE").toString())).collect(Collectors.averagingDouble(e2 -> Double.parseDouble(e2.getOrDefault("DIRECT_RATE", 0).toString())));
                seriesList.add(String.valueOf(Math.round(directRate)));
            });
            seriesMap.put("data", seriesList);
            seriesData.add(seriesMap);
        });
        resultMap.put("seriesData", seriesData);
        return resultMap;
    }

    private List<String> getDatesBetween(String startTime, String endTime, String type) {
        List<String> continueDateList = new ArrayList<>();
        String pattern;
        LocalDate start = LocalDate.parse(startTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        LocalDate end = LocalDate.parse(endTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        long size;
        TemporalUnit unit;
        if (StrKit.equals(type, "1")) {
            pattern = "yyyy-MM-dd";
            size = ChronoUnit.DAYS.between(start, end);
            unit = ChronoUnit.DAYS;
        } else if (StrKit.equals(type, "2")) {
            pattern = "yyyy-MM-dd";
            size = ChronoUnit.WEEKS.between(start, end);
            unit = ChronoUnit.WEEKS;
        } else {
            pattern = "yyyy-MM";
            size = ChronoUnit.MONTHS.between(LocalDate.of(start.getYear(), start.getMonth(), 1), LocalDate.of(end.getYear(), end.getMonth(), 1));
            unit = ChronoUnit.MONTHS;
        }
        for (int i = 0; i < size + 1; i++) {
            String startDate = start.plus(i, unit).format(DateTimeFormatter.ofPattern(pattern));
            // 周的要特殊处理
            if (StrKit.equals(type, "2")) {
                String endDate = end.isBefore(start.plus(i, unit).plusDays(6)) ? end.format(DateTimeFormatter.ofPattern(pattern)) : start.plus(i, unit).plusDays(6).format(DateTimeFormatter.ofPattern(pattern));
                continueDateList.add(startDate + '~' + endDate);
            } else {
                continueDateList.add(startDate);
            }
        }
        return continueDateList;
    }
}
