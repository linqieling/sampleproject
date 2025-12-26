package sync;

import com.google.gson.Gson;
import com.kingdee.bos.webapi.entity.RepoRet;
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 同步erp公用继承类
 * @author 苏航
 *
 */
public class SyncBase {

    //创建默认为admin
    String createUser = "92cb9e0ea164219de0530c05a0bec331"; // 创建人
    String dataAuth = "FA174AFF136D496A87B65443D22357E3";//组织机构
    String deptId = "5f374e50f4b14de2b43227335901bbf2";//部门
    private final static Log log = LogFactory.getLog(SyncBase.class); 

    //mes数据库连接
    //public final static String connectionUrl = "jdbc:sqlserver://192.168.0.92:1433;databaseName=BPWMOM;user=sa;password=sa;";//正式
    //public final static String connectionUrl = "jdbc:sqlserver://192.168.0.92:1433;databaseName=BPWMOM_Test2;user=sa;password=sa;";//测试

    /**
     * erp单据查询公用类
     * @param client
     * @param fromId
     * @param keys
     * @param filter
     * @return
     * @throws JobExecutionException
     */
    public static List<Map<String,Object>> getErpInfo(K3CloudApi client, String fromId, String keys, String filter) throws JobExecutionException {
        List<Map<String,Object>> list = new ArrayList<>();
        //请求参数，要求为json字符串
        StringBuffer sbf = new StringBuffer();
        sbf.append("{ ");
        sbf.append("\"FormId\":\""+fromId+"\",");
        sbf.append("\"FieldKeys\":\""+keys+"\",");
        sbf.append("\"FilterString\": \""+filter+"\",");
        sbf.append("\"OrderString\":\"\",");
        sbf.append("\"TopRowCount\":0,");
        sbf.append("\"StartRow\":0,");
        sbf.append("\"Limit\":10000,");
        sbf.append("\"SubSystemId\":\"\"");
        sbf.append(" }");
        try {
            //调用接口
            List<List<Object>> lists = client.executeBillQuery(sbf.toString());
            String [] keyArr = keys.split(",");
            list = IntStream.range(0,lists.size())
                    .mapToObj(i -> {
                        Map<String, Object> resMap = new HashMap<>();
                        IntStream.range(0, keyArr.length).forEach(j ->
                                resMap.put(keyArr[j], lists.get(i).get(j))
                        );
                        return resMap;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("【同步公共继承类】：获取erp公共方法："+ printError(e));
            throw new JobExecutionException(e.getMessage());
        }
        return list;
    }

    
    /**
     * 下推公用类
     * @param client
     * @param docNo
     * @param ruleId
     * @param formId
     * @return
     * @throws JobExecutionException
     */
    public static int pushErpOrder(K3CloudApi client,String docNo,String ruleId,String formId) throws JobExecutionException {
        String jsonData = "{\"Ids\":\"\",\"Numbers\":[\""+docNo+"\"],\"EntryIds\":\"\",\"RuleId\":\""+ruleId+"\",\"TargetBillTypeId\":\"\",\"TargetOrgId\":0,\"TargetFormId\":\"\",\"IsEnableDefaultRule\":\"false\",\"IsDraftWhenSaveFail\":\"false\",\"CustomParams\":{}}";
        try{
            log.info("【同步公共继承类】 下推成功json----------->"+jsonData);
            //调用接口
            String resultJson = client.push(formId,jsonData);
            //用于记录结果
            Gson gson = new Gson();
            //对返回结果进行解析和校验
            RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
            if (repoRet.getResult().getResponseStatus().isIsSuccess()) {
                return 1;
            } else {
                throw new JobExecutionException("【同步公共继承类】 下推失败！接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
            }
        } catch (Exception e) {
            throw new JobExecutionException(e.getMessage());
        }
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
     * 获取当前时间的字符串
     * @return
     */
    public static String getCurrDateStr(){
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return now.format(formatter);
    }

    
    /**
     * 字符串转date(指定格式)
     * @return
     */
    public static Date strParseDate(String dateStr) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = formatter.parse(dateStr);
        return date;
    }

    /**
     * 字符串转date
     * @return
     */
    public static Date parseDate(String dateStr) {
        Date date = null;
        try {
            // 格式1：带毫秒（原有格式）
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
            date = sdf.parse(dateStr);
        } catch (ParseException e1) {
            // 格式1解析失败，尝试格式2：不带毫秒（你的入参格式）
            try {
                SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
                date = sdf2.parse(dateStr);
            } catch (ParseException e2) {
                // 可选：继续添加更多格式（如需，按同样方式嵌套即可，改动量极小）
                // 例如：再尝试常规年月日时分秒格式
                try {
                    SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    date = sdf3.parse(dateStr);
                } catch (ParseException e3) {
                    // 所有格式都失败，保持date为null，打印最终异常
                    e3.printStackTrace();
                }
            }
        }
        return date;
    }  

    /**
     * 获取最新的bomid
     * @param itemId
     * @param modelVer
     * @return
     */
    public String getBomIdByCreateTime(String itemId,String modelVer){
        String sql = "SELECT id FROM t_co_bom WHERE item_code_id = ? and model_ver = ? ORDER BY erp_create_time desc LIMIT 1";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{itemId,modelVer});
        if (null != list && list.size() > 0){
            return list.get(0).get("id").toString();
        }
        return "";
    }
    
  
    /**
     * 获取ID
     * @param tableName
     * @param columnName
     * @param columnVal
     * @return
     */
    public static String getOldId(String tableName,String columnName,String columnVal){
        String sql = "SELECT id FROM "+tableName+" WHERE "+columnName+" = '"+columnVal+"' ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ });
        if (null == list || list.size() <= 0) return "";
        return String.valueOf(list.get(0).get("id"));      
    }

    /**
     * 获取bomId
     * @param itemId
     * @param modelVer
     * @return
     */
    public static String getBomId(String itemId,String modelVer){
        String sql = "SELECT id FROM t_co_bom WHERE model_ver = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{modelVer});
//        String sql = "SELECT id FROM t_co_bom WHERE item_code_id = ? and model_ver = ? ";
//        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{itemId,modelVer});
        if (null == list || list.size() <= 0) return "";
        return String.valueOf(list.get(0).get("id"));
    }

    /**
     * 获取详情Id
     * @param tableName
     * @param columnName1
     * @param columnName2
     * @param val1
     * @param val2
     * @return
     */
    public static String getDetailId(String tableName,String columnName1,String columnName2,String val1,String val2){
        String sql = "SELECT id FROM "+tableName+" WHERE "+columnName1+" = ? and "+columnName2+" = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{val1,val2});
        if (null == list || list.size() <= 0) return "";
        return String.valueOf(list.get(0).get("id"));
    }

    /**
     * 获取详情id多条件
     * @param tableName
     * @param columnNameArr
     * @param columnValArr
     * @return
     */
    public static String getDetailId(String tableName,String[] columnNameArr,String[] columnValArr){
        String sql = "SELECT id FROM "+tableName+" WHERE ";
        for (int i = 0; i < columnNameArr.length; i++) {
            sql += " "+columnNameArr[i]+" = '"+columnValArr[i]+"' ";
            if (i < columnNameArr.length -1 )sql += "AND";
        }
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{});
        if (null == list || list.size() <= 0) return "";
        return String.valueOf(list.get(0).get("id"));
    }


    /**
     * 获取最大的时间
     * @param tableName
     * @param columnName
     * @param orderByColumn
     * @return
     */
    public String getMaxTime(String tableName,String columnName,String orderByColumn) throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String maxTime = "";
        String sql = "SELECT "+columnName+" FROM "+tableName+" WHERE "+columnName+" IS NOT NULL ORDER BY "+orderByColumn+" DESC LIMIT 1";
        return getTiemStr(columnName, simpleDateFormat, maxTime, sql);
    }

    /**
     * 获取最大的时间带and条件
     * @param tableName
     * @param columnName
     * @param orderByColumn
     * @return
     */
    public String getMaxTimeWhereAnd(String tableName,String columnName,String columnName2,String columnVal,String orderByColumn) throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String maxTime = "";
        String sql = "SELECT "+columnName+" FROM "+tableName+" WHERE "+columnName+" IS NOT NULL AND "+columnName2+" = '"+columnVal+"' ORDER BY "+orderByColumn+" DESC LIMIT 1";
        return getTiemStr(columnName, simpleDateFormat, maxTime, sql);
    }


    private String getTiemStr(String columnName, SimpleDateFormat simpleDateFormat, String maxTime, String sql) throws ParseException {
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ });
//        log.info("【同步公用继承类】：list-----------》,columnName:------->"+columnName+",----list:"+ list.toString());
        if(null != list && list.size() > 0){
            maxTime = String.valueOf(list.get(0).get(columnName));
            // 将字符串解析为 Date 对象
            Date date = simpleDateFormat.parse(maxTime);
            // 创建 Calendar 对象，并设置为解析后的时间
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            // 减去10秒
            calendar.add(Calendar.SECOND, -10);
            // 获取减去10秒后的时间
            Date newDate = calendar.getTime();
        	return simpleDateFormat.format(newDate);
        }
//        log.info("【同步公用继承类】：查询返回时间------》"+maxTime);
        return maxTime;
    } 

    // 辅助方法，用于从JSON字符串中提取指定键的值 
    static String extractValueFromJson(String json, String key) {
        int startIndex = json.indexOf("\"" + key + "\":");
        if (startIndex == -1) {
            throw new IllegalArgumentException("Key not found in JSON: " + key);
        }
        startIndex += key.length() + 3; // 跳过键名和冒号以及双引号
        int endIndex = json.indexOf(",", startIndex);
        if (endIndex == -1) {
            endIndex = json.length(); // 如果没有找到逗号，则取到字符串末尾
        }
        return json.substring(startIndex, endIndex).trim(); // 提取值并去除前后空格
    }


    /**
     * 打印异常信息
     * @return
     */
    public static String printError(Exception e){
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }


    /**
     * 获取详情id多条件 
     * @param tableName
     * @param columnNameArr
     * @param columnValArr
     * @return
     */
    public static String getDetailIds(String tableName, String[] columnNameArr, String[] columnValArr, BigDecimal itemSeq){
        String sql = "SELECT id FROM "+tableName+" WHERE item_seq = ? AND ";
        for (int i = 0; i < columnNameArr.length; i++) {
            sql += " "+columnNameArr[i]+" = '"+columnValArr[i]+"' ";
            if (i < columnNameArr.length -1 )sql += "AND";
        }
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{itemSeq});
        if (null == list || list.size() <= 0) return "";
        return String.valueOf(list.get(0).get("id"));
    }

    
    public static List<Map<String,Object>>  receiveList(String docNo,String itemCodeId,String connectDoc){
        String sql = "SELECT * FROM t_wms_receive_item WHERE doc_no = ? AND item_code_id = ? AND connect_doc = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo, itemCodeId, connectDoc});

        return list;
    }



}
