package moredev.wmsinfo.retrievalmanagement.service.impl;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import moredev.wmsinfo.retrievalmanagement.dao.ProductionPeriodDao;
import moredev.wmsinfo.retrievalmanagement.dao.WmsOutMoConfigDao;
import moredev.wmsinfo.retrievalmanagement.dao.impl.WmsOutMoConfigDaoImpl;
import moredev.wmsinfo.retrievalmanagement.service.WmsOutMoConfigService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

public class WmsOutMoConfigServiceImpl implements WmsOutMoConfigService {
    private final Log log = LogFactory.getLog(WmsOutMoConfigServiceImpl.class);
    private WmsOutMoConfigDao wmsOutMoConfigDao=new WmsOutMoConfigDaoImpl();
    @Override
    public Map<String, Object> editWmsOutConfig(Map map) {
        Map<String,Object> resMap=new HashMap<>();
        log.error("map="+map);
        Boolean aBoolean = wmsOutMoConfigDao.editWmsOutConfig(map);
        Object o = aBoolean ? resMap.put("code", 200) : resMap.put("code", 500);
        return resMap;
    }
}
 