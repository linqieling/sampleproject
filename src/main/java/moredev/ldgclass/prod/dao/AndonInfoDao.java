package moredev.ldgclass.prod.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import moredev.ldgclass.prod.model.entity.AndonInfo;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;
import sync.SyncBase;

/**
 *
 * @author ldg
 * 2025-08-12
 */

@Service
public class AndonInfoDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(AndonInfoDao.class);
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    public Map<String, Object> addAndon(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        LOGGER.info("[添加安灯停机记录] -----------11111111111111111-------------");
        AndonInfo andonInfo = new AndonInfo();
        andonInfo.setStartTime(new Date());
        andonInfo.setArea(String.valueOf(map.get("area")));
        andonInfo.setDeviceNo(String.valueOf(map.get("deviceNo")));
        andonInfo.setPeople(new BigDecimal((Integer) map.get("peopleNum")));
        andonInfo.setProblem(String.valueOf(map.get("problem")));
        andonInfo.setId(SyncBase.GetUUid());
        andonInfo.setDeptId(userPrincipal.getDeptId());
        andonInfo.setCreateUser(userPrincipal.getUserId());
        andonInfo.setCreateTime(new Date());
        andonInfo.setDataAuth(userPrincipal.getDataAuth());
        andonInfo.setDataVersion(Long.valueOf("0"));
        andonInfo.setSource("1");
        if (map.get("groupId") != null){
            andonInfo.setGroupId(String.valueOf(map.get("groupId")));

            // 查询工序名称
            String sql = "SELECT group_name FROM t_co_group WHERE id = ?";
            String groupName = (String) daoSupport.queryForObject(sql, new Object[]{andonInfo.getGroupId()}, String.class);
            andonInfo.setGroupName(groupName);
        }

        daoSupport.insert(andonInfo);

        Map<String, Object> resMap = new HashMap<String, Object>();
        resMap.put("code","200");
        resMap.put("msg", "新增安灯停机数据成功");
        return resMap;
    }

    public Map<String, Object> closeAndon(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        LOGGER.info("[关闭安灯停机] -----------11111111111111111-------------");
        Date nowData = new Date();
        String id = String.valueOf(map.get("id"));
        String sql = "SELECT start_time FROM t_andon_info WHERE id = ?";
        Date startTime = (Date) daoSupport.queryForObject(sql, new Object[]{id}, Date.class);

        // 计算停机分钟数
        long diff = nowData.getTime() - startTime.getTime();
        long minutes = diff / (60 * 1000);

        AndonInfo andonInfo = new AndonInfo();
        andonInfo.setId(id);
        andonInfo.setEndTime(nowData);
        andonInfo.setEditUser(userPrincipal.getUserId());
        andonInfo.setEditTime(nowData);
        andonInfo.setTotalTime(new BigDecimal(minutes));

        daoSupport.update(andonInfo);

        Map<String, Object> resMap = new HashMap<String, Object>();
        resMap.put("code","200");
        resMap.put("msg", "关闭成功");
        return resMap;
    }
}
