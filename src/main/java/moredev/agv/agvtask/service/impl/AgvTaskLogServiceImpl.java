package moredev.agv.agvtask.service.impl;

import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.sdk.ServiceFacade;

import moredev.agv.agvtask.dao.AgvTaskListDao;
import moredev.agv.agvtask.dao.AgvTaskLogDao;
import moredev.agv.agvtask.dao.impl.AgvTaskLogDaoImpl;
import moredev.agv.agvtask.service.AgvTaskLogService;

import java.util.HashMap;
import java.util.Map;

public class AgvTaskLogServiceImpl implements AgvTaskLogService {
    private AgvTaskLogDao agvTaskLogDao=new AgvTaskLogDaoImpl();
    @Override
    public Map<String, Object> saveAgvTaskLog(Map map) {

        Map<String,Object> resMap=new HashMap<>();
        try {
            Boolean flag = agvTaskLogDao.saveAgvTaskLog(map);
            if (!flag)
            {
                resMap.put("code",500);
                resMap.put("msg","保存失败");
                return resMap;
            }
        } catch (Exception e) {

            resMap.put("code",500);
            resMap.put("msg","保存失败");
            return resMap;
        }
        resMap.put("code",200);
        resMap.put("msg","保存成功");
        return resMap;

    }
}
