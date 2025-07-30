package moredev.agv.agvtask.service;

import java.util.Map;

public interface AgvTaskLogService {
    /*
    保存AGV任务日志信息
   */
    public Map<String, Object> saveAgvTaskLog(Map map);
}
