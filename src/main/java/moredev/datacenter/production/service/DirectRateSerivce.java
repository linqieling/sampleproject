package moredev.datacenter.production.service;

import java.util.Map;

/**
 * @ClassName DirectRateSerivce
 * @Description TODO
 * @Author mkc
 * @Date 2024/4/16 10:02
 */
public interface DirectRateSerivce {
    Map<String, Object> getDirectRateData(Map<String, Object> requestMap);
}
