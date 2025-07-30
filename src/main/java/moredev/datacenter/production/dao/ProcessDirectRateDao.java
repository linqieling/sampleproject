package moredev.datacenter.production.dao;

import java.util.List;
import java.util.Map;

/**
 * @ClassName ProcessDirectRateDao
 * @Description TODO
 * @Author mkc
 * @Date 2024/4/17 10:05
 */
public interface ProcessDirectRateDao {
    List<Map<String, Object>> queryProcessDirectRate(Map<String, Object> requestMap);
}
