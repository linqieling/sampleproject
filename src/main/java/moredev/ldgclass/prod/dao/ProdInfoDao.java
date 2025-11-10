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

    // 获取制令单号
    public Map<String, Object> getMoByLotNo(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        String lotNo = String.valueOf(map.get("productSn"));
        String sql = "SELECT mo_number FROM t_wip_tracking WHERE pro_sn = ?";
        String moNumber = (String) daoSupport.queryForObject(sql, new Object[]{lotNo}, String.class);

        Map<String, Object> resMap = new HashMap<String, Object>();
        resMap.put("moNumber", moNumber);
        return resMap;
    }

    // 获取设备名称
    public Map<String, Object> getDeviceByMo(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        String moId = String.valueOf(map.get("moNumberId"));
        String sql = "SELECT dv.device_name\n" +
                "FROM t_pm_mo_base mb\n" +
                "LEFT JOIN t_pm_project_base pb ON pb.id = mb.project_id\n" +
                "LEFT JOIN t_co_device dv ON dv.id = pb.prod_device\n" +
                "WHERE mb.id = ?";
        String deviceName = (String) daoSupport.queryForObject(sql, new Object[]{moId}, String.class);

        Map<String, Object> resMap = new HashMap<String, Object>();
        resMap.put("deviceName", deviceName);
        return resMap;
    }

    // 更新工单设备
    public Map<String, Object> updateProjectDevice(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();

        String moId = String.valueOf(map.get("moNumberId"));
        String deviceId = String.valueOf(map.get("deviceId"));

        // 查询工单号
        String sql = "SELECT project_id FROM t_pm_mo_base WHERE id = ?";
        String projectId = (String) daoSupport.queryForObject(sql, new Object[]{moId}, String.class);

        if (projectId == null) {
            resMap.put("code", 2);
            resMap.put("msg", "更新错误，工单号查询失败！");
            return resMap;
        }

        sql = "UPDATE t_pm_project_base SET prod_device = ? WHERE id = ?";
        daoSupport.executeSQL(sql, new Object[]{deviceId, projectId});
        resMap.put("code", 1);
        resMap.put("msg", "更新成功！");
        return resMap;
    }
}
