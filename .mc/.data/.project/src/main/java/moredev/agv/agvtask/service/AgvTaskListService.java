package moredev.agv.agvtask.service;

import java.util.Map;

public interface AgvTaskListService {

    /*
      保存AGV任务列表信息
     */
    public Map<String, Object> saveAgvTaskList(Map map);

}
