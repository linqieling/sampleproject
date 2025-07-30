package moredev.agv.agvtask.dao;

import java.util.Map;

public interface AgvTaskLogDao {
    /*
    保存AGV任务日志信息
   */
    public Boolean saveAgvTaskLog(Map map);
}
