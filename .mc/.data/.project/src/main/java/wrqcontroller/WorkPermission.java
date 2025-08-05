package wrqcontroller;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.configinfo.peoplepermissions.model.entity.CoUserCompetence;
import moredev.configinfo.peoplepermissions.model.entity.CoUserWork;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("webmvc/api/work")
public class WorkPermission extends wrqbase {
    private static final Logger LOGGER = LoggerFactory.getLogger(WorkPermission.class);

    @PostMapping("/check")
    public void WorkPermission(@RequestBody UserWorkcenterRequest request) {
        // 打印日志
        LOGGER.info("------------------------工作权限配置接口开始--------------------------------------");
        String dataauth = "FA174AFF136D496A87B65443D22357E3";
        String userid = request.getUserName();
        String groupCodesStr = request.getGroupCodes(); // 获取前端发送的逗号分隔字符串
        LOGGER.info("获取用户id: {}", userid);
        LOGGER.info("获取工作中心编号列表: {}", groupCodesStr);

        // 将逗号分隔的字符串转换为列表
        List<String> workCodes = request.getGroupCodesAsList();
        LOGGER.info("转换后的工作中心编号列表: {}", workCodes);

        // 获取主表ID
        Map<String, Object> map3 = new HashMap<>();
        map3.put("USER_ID", userid);
        String id = getGOD("T_CO_USER_COMPETENCE", map3, "ID");
        LOGGER.info("用户权限表id: {}", id);

        // 获取部门ID
        Map<String, Object> map4 = new HashMap<>();
        map4.put("ID", userid);
        String deptid = getGOD("SY_USER", map4, "DEPT_ID");
        LOGGER.info("获取部门ID: {}",  deptid);

        boolean isNew = false;
        CoUserCompetence coUserCompetence = new CoUserCompetence();
        if (StrKit.isBlank(id)) {
            isNew = true;
            id = GetUUid();
            LOGGER.info("主表记录不存在，将创建新记录，生成的ID: {}", id);
        } else {
            LOGGER.info("主表记录已存在，ID: {}", id);
        }

        coUserCompetence.setId(id);
        if (isNew) {
            coUserCompetence.setDataAuth(dataauth);
            coUserCompetence.setUserId(userid);
            coUserCompetence.setCreateTime(new Date());
            coUserCompetence.setCreateUser("165c5eaf3c7a419fb9f1e45e1fff55db");
            coUserCompetence.setDeptId(deptid);
            coUserCompetence.setPermissionType("1");
            coUserCompetence.setDataVersion(0L);
            LOGGER.info("设置主表新记录属性完成");
        } else {
            coUserCompetence.setEditUser("165c5eaf3c7a419fb9f1e45e1fff55db");
            coUserCompetence.setEditTime(new Date());
            LOGGER.info("更新主表记录属性完成");
        }

        // 插入或更新主表
        ServiceFacade.getDaoSupport().insertOrUpdate(coUserCompetence);
        LOGGER.info("主表插入或更新操作执行完成");

        // 处理子表 T_CO_USER_WORK
        handleUserWork(id, userid, deptid, dataauth, workCodes, isNew);

        LOGGER.info("------------------------主表人员配置结束--------------------------------------");
    }

    private void handleUserWork(String competenceId, String userId, String deptId, String dataAuth, List<String> workCodes, boolean isNew) {
        LOGGER.info("------------------------子表工作中心配置开始--------------------------------------");

        if (!isNew) {
            LOGGER.info("主表已存在，检查子表并更新数据");

            // 先获取子表中已存在的工作中心编码
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("COMPETENCE_ID", competenceId);
            List<Map<String, Object>> existingWorkCodes = getExistingWorkCodes("T_CO_USER_WORK", queryParams);
            LOGGER.info("查询子表已存在的工作中心编码完成，数量: {}", existingWorkCodes.size());

            // 将查询结果转换为字符串集合
            Set<String> existingWorkCodeSet = existingWorkCodes.stream()
                    .map(map -> (String) map.get("WORK_CODE"))
                    .collect(Collectors.toSet());
            LOGGER.info("已存在的工作中心编码: {}", existingWorkCodeSet);

            // 获取需要新增的工作中心编码
            Set<String> workCodesToAdd = workCodes.stream()
                    .filter(workCode -> !existingWorkCodeSet.contains(workCode))
                    .collect(Collectors.toSet());
            LOGGER.info("需要新增的工作中心编码: {}", workCodesToAdd);

            // 插入新的工作中心编码
            for (String workCode : workCodesToAdd) {
                LOGGER.info("开始插入新的工作中心编码: {}", workCode);
                CoUserWork coUserWork = new CoUserWork();
                coUserWork.setId(GetUUid());
                coUserWork.setCompetenceId(competenceId);
                coUserWork.setDeptId(deptId);
                coUserWork.setCreateUser("165c5eaf3c7a419fb9f1e45e1fff55db");
                coUserWork.setCreateTime(new Date());
                coUserWork.setDataAuth(dataAuth);
                coUserWork.setDataVersion(0L);
                coUserWork.setWorkCode(workCode);

                ServiceFacade.getDaoSupport().insert(coUserWork);
                LOGGER.info("新的工作中心编码插入完成: {}", workCode);
            }
        } else {
            LOGGER.info("主表是新增的，将直接插入子表数据");

            // 需要插入的所有工作中心编码
            LOGGER.info("需要插入的所有工作中心编码: {}", workCodes);

            // 插入新的工作中心编码
            for (String workCode : workCodes) {
                LOGGER.info("开始插入新的工作中心编码: {}", workCode);
                CoUserWork coUserWork = new CoUserWork();
                coUserWork.setId(GetUUid());
                coUserWork.setCompetenceId(competenceId);
                coUserWork.setDeptId(deptId);
                coUserWork.setCreateUser("165c5eaf3c7a419fb9f1e45e1fff55db");
                coUserWork.setCreateTime(new Date());
                coUserWork.setDataAuth(dataAuth);
                coUserWork.setDataVersion(0L);
                coUserWork.setWorkCode(workCode);

                ServiceFacade.getDaoSupport().insert(coUserWork);
                LOGGER.info("新的工作中心编码插入完成: {}", workCode);
            }
        }

        LOGGER.info("------------------------子表工作中心配置结束--------------------------------------");
    }

    // 获取现有工作中心编码的方法
    public List<Map<String, Object>> getExistingWorkCodes(String table, Map<String, Object> queryParams) {
        // 构建查询 SQL
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT WORK_CODE FROM ").append(table).append(" WHERE 1=1");

        // 构建查询参数
        queryParams.forEach((key, value) -> {
            sql.append(" AND ").append(key).append(" = ?");
        });

        // 执行查询并返回结果
        return ServiceFacade.getDaoSupport().queryForMapList(sql.toString(), queryParams.values().toArray());
    }
}