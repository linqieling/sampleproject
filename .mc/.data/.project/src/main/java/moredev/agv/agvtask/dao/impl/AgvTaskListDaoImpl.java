package moredev.agv.agvtask.dao.impl;

import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvtask.dao.AgvTaskListDao;
import moredev.agv.agvtask.model.entity.AgvTaskList;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AgvTaskListDaoImpl implements AgvTaskListDao {

    @Override
    public Boolean saveAgvTaskList(Map map) {
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;

        Map<String,Object> resMap=new HashMap<>();
        try {

            transactionStatus = transactionManager.getTransaction();
            List<Map> list= (List<Map>) map.get("list");
            AgvTaskList agvTaskList=new AgvTaskList();
            for (Map x:list ) {
                agvTaskList.setId(StrKit.uuid());
                agvTaskList.setConsumeTime(new SimpleDateFormat().parse((String) map.get("ConsumeTime")));
                agvTaskList.setTaskCode(StrKit.toString(map.get("TaskCode")));
                agvTaskList.setTaskType(StrKit.toString(map.get("TaskType")));
                agvTaskList.setDirection(StrKit.toString(map.get("Direction")));
                agvTaskList.setDocNum(StrKit.toString(map.get("DocNum")));
                agvTaskList.setExecuteStatus(StrKit.toString(map.get("ExecuteStatus")));
                agvTaskList.setType(StrKit.toString(map.get("Type")));
                agvTaskList.setToPoint(StrKit.toString(map.get("ToPoint")));
                agvTaskList.setStartTime(new SimpleDateFormat().parse(StrKit.toString(map.get("StartTime"))));
                agvTaskList.setResult(StrKit.toString(map.get("Result")));
                agvTaskList.setRequestId(StrKit.toString(map.get("RequestId")));
                agvTaskList.setPriority(StrKit.toString(map.get("Priority")));
                agvTaskList.setMsg(StrKit.toString(map.get("Msg")));
                agvTaskList.setItemSn(StrKit.toString(map.get("ItemSn")));
                agvTaskList.setGroupId(StrKit.toString(map.get("GroupId")));
                agvTaskList.setFromPoint(StrKit.toString(map.get("FromPoint")));
                ServiceFacade.getDaoSupport().insert(agvTaskList);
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
