package moredev.wmsinfo.retrievalmanagement.dao.impl;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.wmsinfo.retrievalmanagement.dao.WmsOutMoConfigDao;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;

public class WmsOutMoConfigDaoImpl implements WmsOutMoConfigDao {
 private final Log log = LogFactory.getLog(WmsOutMoConfigDaoImpl.class);
    @Override
    public Boolean editWmsOutConfig(Map map) {
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;

        Map<String,Object> resMap=new HashMap<>();
        try {

            String mainId=StrKit.toString(map.get("mainId"));
            String isAuto=StrKit.toString(map.get("isAuto"));//是否全部制令单自动生产领料单
            String isOpen=StrKit.toString(map.get("isOpen"));//是否开启时序备料
            String prepareInterval=StrKit.toString(map.get("prepareInterval"));//备料间隔
            String advanceTime=StrKit.toString(map.get("advanceTime"));//备料提前期
            transactionStatus = transactionManager.getTransaction();

            //修改主表数据
            ServiceFacade.getDaoSupport().executeSQL("UPDATE T_WMS_OUT_MO_CONFIG SET IS_OPEN =?,IS_AUTO =?," +
                    "PREPARE_INTERVAL =?,ADVANCE_TIME =? WHERE ID=?",new Object[]{isOpen,isAuto,Double.valueOf(prepareInterval),Double.valueOf(advanceTime),mainId});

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
