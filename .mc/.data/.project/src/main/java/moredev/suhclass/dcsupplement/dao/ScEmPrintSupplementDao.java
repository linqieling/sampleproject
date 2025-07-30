package moredev.suhclass.dcsupplement.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import moredev.mesinfo.packagingproduction.model.entity.SuhPackWuma;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sync.SyncBase;
import java.text.SimpleDateFormat;
import java.util.Random;
import java.util.Date;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.math.BigDecimal;

/**
 * 描述：电测补打标签记录表Dao接口
 * @author lql
 * 2025-05-20
 */
public class ScEmPrintSupplementDao {

//    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(ScEmPrintSupplementDao.class);


    /**
     * 保存无码包装记录信息
     * @param map
     * @return
     * @throws Exception
     */
    public Map<String, Object> saveScEmPrintSupplement(Map<String, Object> map) throws Exception {
        LOGGER.error("[电测补打标签记录接口] 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。进入实现类3333-------------");
        LOGGER.error("[电测补打标签记录接口] 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。进入实现类444-------------");
        LOGGER.error("[电测补打标签记录接口] 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。进入实现类5555555555-------------"+map);
        LOGGER.error("[电测补打标签记录接口] 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。进入实现类666666-------------");

        Map<String, Object> resMap = new HashMap<String, Object>(3);
        LOGGER.error("[电测补打标签记录接口] 。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。。进入实现类777777-------------");

        resMap.put("code","200");
        resMap.put("data", 222);
        resMap.put("msg", "保存成功");
        return resMap;
    }

}
