package moredev.agv.agvtask.dao.impl;

import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvtask.dao.AgvTaskLogDao;
import moredev.agv.agvtask.model.entity.AgvTaskLog;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AgvTaskLogDaoImpl implements AgvTaskLogDao {

    @Override
    public Boolean saveAgvTaskLog(Map map) {
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;

        Map<String,Object> resMap=new HashMap<>();
        try {

            transactionStatus = transactionManager.getTransaction();
            List<Map> list= (List<Map>) map.get("list");
            AgvTaskLog agvTaskLog=new AgvTaskLog();
            for (Map x:list ) {
                agvTaskLog.setId(StrKit.uuid());
                agvTaskLog.setTaskCode(StrKit.toString(map.get("TaskCode")));
                agvTaskLog.setDirection(StrKit.toString(map.get("Direction")));
                agvTaskLog.setDocNum(StrKit.toString(map.get("DocNum")));
                agvTaskLog.setResult(StrKit.toString(map.get("Result")));
                agvTaskLog.setMsg(StrKit.toString(map.get("Msg")));
                agvTaskLog.setInterfaceAddress(StrKit.toString(map.get("InterfaceAddress")));
                agvTaskLog.setParameter(StrKit.toString(map.get("Parameter")));
                agvTaskLog.setInterfaceName(StrKit.toString(map.get("InterfaceName")));
                ServiceFacade.getDaoSupport().insert(agvTaskLog);
            };
            transactionManager.commit(transactionStatus);
            // 事务提交
        } catch (Exception e) {

            // 事务回滚
            transactionManager.rollback(transactionStatus);
            return false;
        }
        return true;

    }
}
