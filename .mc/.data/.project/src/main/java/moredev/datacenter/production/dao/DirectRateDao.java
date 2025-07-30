package moredev.datacenter.production.dao;

import java.util.List;
import java.util.Map;

/**
 * @ClassName DirectRateDao
 * @Description TODO
 * @Author mkc
 * @Date 2024/4/16 10:04
 */
public interface DirectRateDao {
    List<Map<String, Object>> queryDirectRateData(Map<String, Object> requestMap);
}
