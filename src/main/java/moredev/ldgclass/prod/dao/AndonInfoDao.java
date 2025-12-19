package moredev.ldgclass.prod.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;
import moredev.ldgclass.prod.model.entity.AndonInfo;
import moredev.productionctrl.productioncontrol.wipstoptime.model.entity.WipStopTimeInfo;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.RoundingMode;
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

        // 计算停机分钟数,保留一位小数
        long diff = nowData.getTime() - startTime.getTime();
        BigDecimal milliseconds = new BigDecimal(diff);
        BigDecimal minutesDecimal = milliseconds.divide(new BigDecimal(60000), 1, RoundingMode.HALF_UP);

        AndonInfo andonInfo = new AndonInfo();
        andonInfo.setId(id);
        andonInfo.setEndTime(nowData);
        andonInfo.setEditUser(userPrincipal.getUserId());
        andonInfo.setEditTime(nowData);
        andonInfo.setTotalTime(minutesDecimal);

        daoSupport.update(andonInfo);

        Map<String, Object> resMap = new HashMap<String, Object>();
        resMap.put("code","200");
        resMap.put("msg", "关闭成功");
        return resMap;
    }

    // 保存安灯停机记录到线体无效时间表
    public Map<String, Object> saveAndonToStopTime(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();

        String andonId = String.valueOf(map.get("id"));
        String sql = "SELECT * FROM t_andon_info WHERE id = ? LIMIT 1";
        Map<String, Object> sqlMap = daoSupport.queryForMap(sql, new Object[]{andonId});
        if (sqlMap == null || sqlMap.isEmpty()){
            resMap.put("code","2");
            resMap.put("msg", "安灯停机记录不存在");
            return resMap;
        }

        String solution = sqlMap.get("solution") != null ? sqlMap.get("solution").toString() : "";
        if (solution.isEmpty()){
            resMap.put("code","1");
            resMap.put("msg", "未维护不同步");
            return resMap;
        }

        String id = sqlMap.get("id") != null ? sqlMap.get("id").toString() : SyncBase.GetUUid();

        WipStopTimeInfo wipStopTimeInfo = new WipStopTimeInfo();
        wipStopTimeInfo.setId(id);
        wipStopTimeInfo.setCreateTime(SyncBase.strParseDate(sqlMap.get("create_time") != null ? sqlMap.get("create_time").toString() : "0"));
        wipStopTimeInfo.setCreateUser(sqlMap.get("create_user") != null ? sqlMap.get("create_user").toString() : "");
        wipStopTimeInfo.setDataAuth(sqlMap.get("data_auth") != null ? sqlMap.get("data_auth").toString() : "");
        wipStopTimeInfo.setDeptId(sqlMap.get("dept_id") != null ? sqlMap.get("dept_id").toString() : "");
        wipStopTimeInfo.setEditUser(sqlMap.get("edit_user") != null ? sqlMap.get("edit_user").toString() : "");
        wipStopTimeInfo.setEditTime(SyncBase.strParseDate(sqlMap.get("edit_time") != null ? sqlMap.get("edit_time").toString() : "0"));
        wipStopTimeInfo.setMtReason(solution);
        wipStopTimeInfo.setMtTime(SyncBase.strParseDate(sqlMap.get("edit_time") != null ? sqlMap.get("edit_time").toString() : "0"));
        wipStopTimeInfo.setStatus("3");
        wipStopTimeInfo.setStopBegin(SyncBase.strParseDate(sqlMap.get("start_time") != null ? sqlMap.get("start_time").toString() : "0"));
        wipStopTimeInfo.setStopEnd(SyncBase.strParseDate(sqlMap.get("end_time") != null ? sqlMap.get("end_time").toString() : "0"));

        String stopSource = sqlMap.get("source") != null ? sqlMap.get("source").toString() : "";
        if ("0".equals(stopSource)){
            wipStopTimeInfo.setStopSource("2");
        } else {
            wipStopTimeInfo.setStopSource("1");
        }

        wipStopTimeInfo.setStopTime(new BigDecimal(sqlMap.get("total_time") != null ? sqlMap.get("total_time").toString() : "0"));
        wipStopTimeInfo.setGroupName(sqlMap.get("group_name") != null ? sqlMap.get("group_name").toString() : "");
        wipStopTimeInfo.setAndonType(sqlMap.get("andon_type") != null ? sqlMap.get("andon_type").toString() : "");
        wipStopTimeInfo.setArea(sqlMap.get("area") != null ? sqlMap.get("area").toString() : "");
        wipStopTimeInfo.setDeviceNo(sqlMap.get("device_no") != null ? sqlMap.get("device_no").toString() : "");

        // 查询是否存在
        sql = "SELECT COUNT(*) FROM t_wip_stop_time_info WHERE id = ? LIMIT 1";
        Long count = (Long) daoSupport.queryForObject(sql, new Object[]{id}, Long.class);
        if (count != null && count > 0){
            daoSupport.update(wipStopTimeInfo);
        }else {
            daoSupport.insert(wipStopTimeInfo);
        }



        resMap.put("code","1");
        resMap.put("msg", "保存成功");
        return resMap;
    }
}
