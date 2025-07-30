package moredev.agv.agvtask.service.impl;

import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvdelivery.model.entity.AgvTaskInfo;
import moredev.agv.agvtask.dao.AgvTaskListDao;
import moredev.agv.agvtask.dao.impl.AgvTaskListDaoImpl;
import moredev.agv.agvtask.model.entity.AgvTaskList;
import moredev.agv.agvtask.service.AgvTaskListService;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AgvTaskListServiceImpl implements AgvTaskListService {

    private AgvTaskListDao agvTaskListDao=new AgvTaskListDaoImpl();
    @Override
    public Map<String, Object> saveAgvTaskList(Map map) {

        Map<String,Object> resMap=new HashMap<>();
        try {
            Boolean flag = agvTaskListDao.saveAgvTaskList(map);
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
