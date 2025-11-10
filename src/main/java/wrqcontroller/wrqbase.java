package wrqcontroller;
import com.more.fw.sdk.ServiceFacade;
import java.util.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
public class wrqbase {
    private static final Logger LOGGER = LoggerFactory.getLogger(wrqbase.class);
 
    /**
     * 根据传输字段map动态获取字符串字段
     * author：wrq
     * */
    public static String getGOD(String tableName, Map<String, Object> map, String targetField) {
        Iterator<String> it = map.keySet().iterator();
        StringBuffer conditionStr = new StringBuffer();
        while (it.hasNext()) {
            String key = it.next();
            String value = map.get(key).toString();
            // 转义单引号  
            value = value.replace("'", "''");
            if (it.hasNext()) {
                conditionStr.append(key + " = '" + value + "' and ");
            } else {
                conditionStr.append(key + " = '" + value + "' ");
            }
        }
        String sql = "SELECT " + targetField + " FROM " + tableName + " WHERE " + conditionStr;
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{});
        if (null == list || list.size() <= 0) {
            return "";
        }
        return String.valueOf(list.get(0).get(targetField));
    }

    /**
     * 获取当前时间的字符串
     * @return
     */
    public static String getCurrDateStr(){
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return now.format(formatter);
    }

    /**
     * 获取一个uuid
     * @return
     */
    public static String GetUUid(){
        UUID uuid = UUID.randomUUID();
        String id  = uuid.toString().replaceAll("-","");
        return id;
    }

    /**
     * 格式化日期时间为 "yyyy-MM-dd HH:mm:ss" 格式的字符串
     *
     * @param dateTime 要格式化的日期时间对象
     * @return 格式化后的日期时间字符串
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return dateTime.format(formatter);
    }

    List<Map<String,Object>> getExistingWorkCodes(String table, Map<String, Object> queryParams) {
        // 构建查询 SQL
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT WORK_CODE FROM ").append(table).append(" WHERE 1=1");
        // 构建查询参数
        queryParams.forEach((key, value) -> {
            sql.append(" AND ").append(key).append(" = ?");
        });
        // 执行查询并返回结果
        return ServiceFacade.getDaoSupport().queryForMapList(sql.toString(), queryParams.values().toArray(), String.class);
    }
    /**
     * 字符串转date
     * @return
     */
    public static Date parseDate(String dateStr) {
        try {
            // 先尝试使用原始方法解析
            LocalDateTime localDateTime = LocalDateTime.parse(dateStr);
            return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeParseException e) {
            // 如果原始方法解析失败，则尝试使用新的格式解析
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");
                LocalDateTime localDateTime = LocalDateTime.parse(dateStr, formatter);
                return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
            } catch (DateTimeParseException ex) {
                // 如果两种解析方式都失败，则返回null
                return null;
            }
        }
    }

    /**
     * 校验员工号
     * @return
     */
    public Map<String,Object> checkEmp(Map<String, Object> params){

            Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure("p_c_check_emp", params);
            // 获取结果
//            String res = String.valueOf(result.get("RES"));
            return result;
        }
    }


