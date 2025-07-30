package moredev.agv.agvinfo.web.service;

import com.alibaba.fastjson.JSONArray;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.model.entity.AgvLineItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Iterator;

@Service
public class AGVLineItemService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVLineItemService.class);

    /**
     * 批量删除线体物料分类
     * @param ids
     * @return
     */
    public Response batchDel(JSONArray ids) {
        //数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        try {
            transactionStatus = transactionManager.getTransaction();
            for (Iterator iterator = ids.iterator(); iterator.hasNext();) {
                String id = (String) iterator.next();
                // 执行删除逻辑
                AgvLineItem agvLineItem = new AgvLineItem();
                agvLineItem.setId(id);
                daoSupport.delete(agvLineItem);
            }
            //事务提交
            transactionManager.commit(transactionStatus);
            return Result.success(ServiceFacade.getMessageSource().getProText("批量删除成功", "default_module"));
        } catch (Exception ex) {
            //事务回滚
            transactionManager.rollback(transactionStatus);
            LOGGER.error("AGVLineItemService.batchDel func exception:" + ex.toString());
            return Result.fail(ServiceFacade.getMessageSource().getProText("删除失败", "default_module"));
        }
    }
}
