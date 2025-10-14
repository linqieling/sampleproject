package moredev.ldgclass.prod.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
/**
 *
 * @author 李帝光
 * 2025-09-16
 */

@Service
public class ProdInfoDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(AndonInfoDao.class);
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    public Map<String, Object> getMoByLotNo(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        String lotNo = String.valueOf(map.get("productSn"));
        String sql = "SELECT mo_number FROM t_wip_tracking WHERE pro_sn = ?";
        String moNumber = (String) daoSupport.queryForObject(sql, new Object[]{lotNo}, String.class);

        Map<String, Object> resMap = new HashMap<String, Object>();
        resMap.put("moNumber", moNumber);
        return resMap;
    }
}
