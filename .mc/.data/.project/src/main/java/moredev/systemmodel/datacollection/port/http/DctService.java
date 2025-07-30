package moredev.systemmodel.datacollection.port.http;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.enums.DbType;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.IoKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import cn.hutool.core.io.IoUtil;

/**
 * DCT集成HTTP方法
 *
 * @author 张庭枫
 */
public class DctService {
 
    /**
     * 根据SN获取制令单号
     *
     * @param sn       制令单号
     * @param dataAuth 组织机构
     * @return {@link Map}<{@link String}, {@link Object}>
     */
    public static Map<String, Object> getMoNumberBySn(String sn, String dataAuth) {
        String sql = "SELECT   \r\n"
                + "A.MO_NUMBER as WT_MO_NUMBER   \r\n"
                + "FROM T_WIP_TRACKING A   \r\n"
                + "WHERE A.PRO_SN=?  \r\n"
                + "AND A.DATA_AUTH=?  \r\n";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.ORACLE.getValue()){
            sql += " AND ROWNUM=1 ";
        } else if(ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.POSTGRESQL.getValue()){
            sql += " limit 1 ";
        } else if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.DM.getValue()){
            sql += " limit 1 ";
        } else {
            // 其他默认ORACLE
            sql += " AND ROWNUM=1 ";
        }
        return daoSupport.queryForMap(sql, new Object[]{sn, dataAuth});
    }


    /**
     * 根据机种和工序获取ESOP信息
     *
     * @param sqlWhere where条件
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetEsopInfoByWhere(String sqlWhere) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT\n" +
                "  T.GROUP_NAME AS CSI_GROUP,\n" +
                "  T.MODEL_CODE AS CSI_MODEL_CODE,\n" +
                "  T.PRODUCT_STEP AS CSI_PRODUCT_STEP,\n" +
                "  T.PRODUCT_SIDE AS CSI_PROCESS_FACE,\n" +
                "  T.FILE_URL AS CSI_ADDRESS,\n" +
                "  T.FILE_CODE,\n" +
                "  T.ANNEX AS CSI_SYS_NAME,\n" +
                "  T.G_NAME AS CSI_FILE_NAME\n" +
                "FROM\n" +
                "  (\n" +
                "  \tSELECT B.* FROM \n" +
                "    (SELECT\n" +
                "      B.GROUP_NAME, \n" +
                "      B.GROUP_CODE, \n" +
                "      F.ITEM_CODE AS MODEL_CODE,\n" +
                "      C.PRODUCT_STEP,\n" +
                "      C.PRODUCT_SIDE,\n" +
                "      A.DATA_AUTH,\n" +
                "      A.FILE_URL,\n" +
                "      A.FILE_CODE,\n" +
                "      A.FILE_NAME AS ANNEX,\n" +
                "      G.FILE_NAME AS G_NAME\n" +
                "    FROM\n" +
                "      T_CO_ESOP_FILE_MODEL_INFO_SUB D\n" +
                "      LEFT JOIN T_CO_ESOP_INFO A ON D.ESOP_FILE_ID = A.ID\n" +
                "\t\t\tLEFT JOIN T_CO_ESOP_MODEL_INFO C ON C.ID = D.ESOP_MODEL_ID\n" +
                "\t\t\tLEFT JOIN T_CO_GROUP B ON B.ID = C.GROUP_ID\n" +
                "\t\t\tLEFT JOIN T_CO_BOM E ON E.ID = C.MODEL_CODE_ID\n" +
                "\t\t\tLEFT JOIN T_CO_ITEM F ON F.ID = E.ITEM_CODE_ID\n" +
                "\t\t\tLEFT JOIN T_CO_ESOP_FILE_INFO G ON G.ID = A.FILE_ID \n" +
                "\tWHERE \n" +
                "\t    D.IS_VALID='Y'\n" +
                "      AND D.IS_DEFAULT='Y'\n" +
                "      AND A.FILE_VER IS NOT NULL\n" +
                "    ORDER BY\n" +
                "      A.FILE_VER DESC ) B\n" +
                "    WHERE\n" +
                "      1=1 %s \n" +
                "  ) T";
        if (null == sqlWhere) {
            sqlWhere = "";
        }
        List<Map<String, Object>> maps = daoSupport.convertMapKey(daoSupport.queryForMapList(String.format(sql, sqlWhere.replaceAll("(?<=^|\\s)\\w+\\.", ""))), MapKeyCaseType.UPPER);
        List<Map<String, Object>> splitMaps = new ArrayList<>();
        for (Map<String, Object> item : maps) {
            String csiAddress = (String) item.get("CSI_ADDRESS");
            String csiSysName = (String) item.get("CSI_SYS_NAME");
            if (csiAddress != null && !csiAddress.isEmpty() && csiSysName != null && !csiSysName.isEmpty()) {
                String[] addresses = csiAddress.split(",");
                String[] sysNames = csiSysName.split(",");
                int length = Math.min(addresses.length, sysNames.length);
                for (int i = 0; i < length; i++) {
                    Map<String, Object> newItem = new HashMap<>(item);
                    newItem.put("CSI_ADDRESS", addresses[i].trim());
                    newItem.put("CSI_SYS_NAME", sysNames[i].trim());
                    splitMaps.add(newItem);
                }
            } else {
                splitMaps.add(item);
            }
        }
        
        return splitMaps.parallelStream().peek(item -> {
            String csiAddress = (String) item.get("CSI_ADDRESS");
            if (StrKit.isNotBlank(csiAddress)) {
                // 找到最后一个 "/" 的索引位置
                int lastIndex = csiAddress.lastIndexOf("/");

                // 检查边界条件
                if (lastIndex != -1) {
                    Map<String, Object> updatedItem = new HashMap<>();
                    updatedItem.put("CSI_ADDRESS", csiAddress.substring(1, lastIndex + 1));
                    updatedItem.put("CSI_FILE_NAME", csiAddress.substring(lastIndex + 1));
                    item.putAll(updatedItem);
                }
            }
        }).collect(Collectors.toList());
    }

    /**
     * 根据工作中心SN获取工作中心的归属数据（车间/线体）
     *
     * @param areaSn 区域编码
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getWorkstationBelongInfo(String areaSn) {
        String sql = "SELECT  \r\n" +
                "          A.AREA_SN AS WORKSTATION_SN,  \r\n" +
                "          A.AREA_NAME AS WORKSTATION_NAME,  \r\n" +
                "          coalesce(B.AREA_SN,coalesce(D.AREA_SN,' ')) AS LINE_SN,  \r\n" +
                "          coalesce(B.AREA_NAME,coalesce(D.AREA_NAME,' ')) AS LINE_NAME,  \r\n" +
                "          coalesce(C.AREA_SN,' ') AS WORKSHOP_SN,  \r\n" +
                "          coalesce(C.AREA_NAME,' ') AS WORKSHOP_NAME   \r\n" +
                "          FROM T_CO_AREA A  \r\n" +
                "          LEFT JOIN T_CO_AREA B ON A.PARENT_SN=B.AREA_SN AND B.AREA_TYPE='1'  \r\n" +
                "          LEFT JOIN T_CO_AREA C ON B.PARENT_SN=C.AREA_SN AND C.AREA_TYPE='0'  \r\n" +
                "          LEFT JOIN T_CO_AREA D ON A.PARENT_SN=D.AREA_SN AND D.AREA_TYPE='0'  \r\n" +
                "          WHERE A.AREA_SN=?  \r\n" +
                "          AND A.AREA_TYPE='2'";

        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{areaSn});
    }


    /**
     * 获取工序
     *
     * @param workStation 工作中心
     * @param dataAuth    组织机构
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getWorkGroupInfo(String workStation, String dataAuth) {
        String sql = "SELECT    \r\n" +
                "T.DATA_AUTH,    \r\n" +
                "T.AREA_SN AS CA_ID,    \r\n" +
                "T.GROUP_CODE,    \r\n" +
                "T.PARENT_SN  as CA_PARENTAREAID,   \r\n" +
                "A.GROUP_NAME   \r\n" +
                "FROM T_CO_AREA T   \r\n" +
                "LEFT JOIN T_CO_GROUP A ON T.GROUP_CODE = A.GROUP_CODE AND T.DATA_AUTH=A.DATA_AUTH  \r\n" +
                "WHERE  1=1";
        Map<String, Object> whereMap = new HashMap<>();
        if (StrKit.isNotBlank(dataAuth)) {
            sql += " AND T.DATA_AUTH=:dataAuth ";
            whereMap.put("dataAuth", dataAuth);
        }
        if (StrKit.isNotBlank(workStation)) {
            sql += " AND T.ID=:workStation ";
            whereMap.put("workStation", workStation);
        }
        return ServiceFacade.getDaoSupport().queryForMapList(sql, whereMap);
    }

    /**
     * 获取dmp信息
     *
     * @param dmpId DMP服务ID
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getDmpInfo(String dmpId) {
        String strSql = "SELECT  \r\n" +
                "            A.DMP_ID,  \r\n" +
                "            A.IP,  \r\n" +
                "            A.PORT,  \r\n" +
                "            B.DMP_REMARK  \r\n" +
                "            FROM T_DMP_IP_REFERENCE A  \r\n" +
                "            LEFT JOIN T_DMP_SERVICE B ON A.DMP_ID=B.DMP_ID  ";
        Map<String, Object> whereMap = new HashMap<>();
        if (StrKit.isNotBlank(dmpId)) {
            strSql += " WHERE A.DMP_ID=:dmpId ";
            whereMap.put("dmpId", dmpId);
        }
        return ServiceFacade.getDaoSupport().queryForMapList(strSql, whereMap);
    }

    /**
     * 获取制令单信息
     *
     * @param moNumber 制令单号
     * @param dataAuth 组织机构
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getMoInfo(String moNumber, String dataAuth) {
    	String sql = "SELECT\r\n" + 
        		"	coalesce( B.ITEM_CODE, '' ) AS CI_ITEM_CODE,\r\n" + 
        		"	coalesce( B.ITEM_NAME, '' ) AS CI_ITEM_NAME,\r\n" + 
        		"	coalesce( B.ITEM_SPEC, '' ) AS CI_ITEM_SPEC,\r\n" + 
        		"	coalesce( A.PLAN_QTY, 0 ) AS PM_TARGET_QTY,\r\n" + 
        		"	coalesce( A.OUTPUT_QTY, 0 ) AS PM_FINISH_COUNT,\r\n" + 
        		"	A.MODEL_CODE_ID\r\n" + 
        		"FROM\r\n" + 
        		"	T_PM_MO_BASE A\r\n" + 
        		"	LEFT JOIN T_CO_BOM C ON A.MODEL_CODE_ID = C.ID\r\n" + 
        		"	LEFT JOIN T_CO_ITEM B ON C.ITEM_CODE_ID = B.ID\r\n" + 
        		"	AND A.DATA_AUTH = B.DATA_AUTH "+
                "WHERE\r\n" +
                "    LOWER(A.MO_NUMBER)=LOWER(?)\r\n" +
                "    AND A.DATA_AUTH=?";
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{moNumber, dataAuth});
    }

    /**
     * 获取车间的生产工序和组织机构, 父级编码
     *
     * @param areaSn 线别
     * @return {@link Map}<{@link String}, {@link Object}>
     */
    public static Map<String, Object> selGroupCode(String areaSn) {
        String sql = " SELECT ID, GROUP_CODE,DATA_AUTH,PARENT_SN FROM T_CO_AREA WHERE AREA_SN=? ";
        return ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{areaSn});
    }

    /**
     * 校验当前线别是否有在线制令单
     *
     * @param areaId   线别id
     * @param dataAuth 组织机构
     * @return {@link Map}
     */
    public static Map<String, Object> getOnlineMo(String areaId, String dataAuth) {
        String sql = "SELECT T.MO_NUMBER, TCI.ITEM_CODE, T.MODEL_VER, T.PRODUCT_STEP, T.PRODUCT_SIDE\r\n" +
                "FROM T_PM_MO_ONLINE T\r\n" +
                "LEFT JOIN T_CO_BOM TCB ON TCB.ID = T.MODEL_CODE_ID\r\n" +
                "LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TCB.ITEM_CODE_ID\r\n" +
                "WHERE T.AREA_ID = ?\r\n" +
                "AND T.DATA_AUTH = ?";
        return ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{areaId, dataAuth});
    }

    /**
     * 获取班别
     *
     * @param dataAuth 组织机构
     * @param areaSn   线体
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getworkClassByAreaSN(String dataAuth, String areaSn) {
        String sql = " SELECT   \r\n" +
                "B.WORK_CLASS   \r\n" +
                "FROM T_CO_CALENDAR_LINE A   \r\n" +
                "INNER JOIN T_CO_CALENDAR_WORKTIME B ON A.CALENDAR_ID=B.CALENDAR_ID  AND A.DATA_AUTH=B.DATA_AUTH  \r\n" +
                "WHERE A.AREA_SN=:areaSn   \r\n" +
                "AND A.DATA_AUTH=:dataAuth  \r\n" +
                "AND    \r\n" +
                "(   \r\n" +
                "--非跨天   \r\n" +
                "( B.CROSS_DAY='N'    \r\n" +
                "AND TO_CHAR(:date,'HH24:MI')>=TO_CHAR(B.WORK_BEGIN,'HH24:MI')    \r\n" +
                "AND TO_CHAR(:date,'HH24:MI')<=TO_CHAR(B.WORK_END,'HH24:MI'))   \r\n" +
                "OR    \r\n" +
                "--跨天   \r\n" +
                "(B.CROSS_DAY='Y'    \r\n" +
                "AND (TO_CHAR(:date,'HH24:MI')>=TO_CHAR(B.WORK_BEGIN,'HH24:MI') AND TO_CHAR(:date,'HH24:MI')<=TO_CHAR('23:59:59'))   \r\n" +
                "AND (TO_CHAR(:date,'HH24:MI')<=TO_CHAR(B.WORK_END,'HH24:MI') AND TO_CHAR(:date,'HH24:MI')>=TO_CHAR('00:00:00'))   \r\n" +
                ")   \r\n" +
                ")   \r\n" +
                "AND TO_CHAR(B.WORK_BEGIN,'HH24:MI') IS NOT NULL   \r\n" +
                "AND TO_CHAR(B.WORK_END,'HH24:MI') IS NOT NULL ";
        Map<String, Object> map = new HashMap<>();
        map.put("areaSn", areaSn);
        map.put("dataAuth", dataAuth);
        if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.ORACLE.getValue()){
            map.put("date", "SYSDATE");
        } else if(ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.POSTGRESQL.getValue()){
            map.put("date", "now()");
        } else if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.DM.getValue()){
            map.put("date", "now()");
        } else {
            // 其他默认ORACLE
            map.put("date", "SYSDATE");
        }
        return ServiceFacade.getDaoSupport().queryForMapList(sql, map);
    }

    /**
     * 获取负责人
     *
     * @param areaSn    编码
     * @param dataAuth  组织机构
     * @param calwGroup 班别
     * @return {@link Map}<{@link String}, {@link Object}>
     */
    public static Map<String, Object> selMainEmp(String areaSn, String dataAuth, String calwGroup) {

        String sql = "select MAIN_EMP\r\n" +
                "  from T_CO_AREA_CHARGE\r\n" +
                " where AREA_ID = (select ID from T_CO_AREA where data_auth=? and AREA_SN=? )\r\n" +
                " and DATA_AUTH = ? AND WORK_CLASS=? ";

        return ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{dataAuth, areaSn, dataAuth, calwGroup});
    }

    /**
     * 获取品质预警信息
     *
     * @param workStation 工作中心编码
     * @param dataAuth    组织机构
     * @param event       工作中心编码
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetQcWarnInfo(String workStation, String event, String dataAuth) {
        String paramsFlag = "";
        List<Object> params = new ArrayList();
        params.add(workStation);
        params.add(dataAuth);
        params.add(dataAuth);
        for (String s : event.split(",")) {
            if ("".equals(paramsFlag)) {
                paramsFlag = "?";
            } else {
                paramsFlag += ",?";
            }
            params.add(s);
        }
        String strSql = "SELECT    \r\n" +
                "A.EVENT AS WEVENT,    \r\n" +
                "A.ALARM_TYPE AS WTYPE,    \r\n" +
                "A.MO_NUMBER AS WMONUMBER,    \r\n" +
                "TO_CHAR(A.ALARM_TIME,'YYYY-MM-DD HH24:MI:SS') AS WTIME,    \r\n" +
                "A.CONTENT AS WCONTENT    \r\n" +
                "FROM T_QC_WARNING_LOG A    \r\n" +
                "WHERE A.AREA_ID IN (   \r\n" +
                "SELECT   \r\n" +
                "B.PARENT_ID   \r\n" +
                "FROM T_CO_AREA B    \r\n" +
                "WHERE B.AREA_SN=?   \r\n" +
                "AND B.AREA_TYPE='2'   \r\n" +
                "AND B.DATA_AUTH=? \r\n" +
                ")   \r\n" +
                "AND A.DATA_AUTH=?  \r\n" +
				"AND A.STATUS='Y' AND A.EVENT IN (" + paramsFlag + ")";
        return ServiceFacade.getDaoSupport().queryForMapList(strSql, params.toArray());
    }

    /**
     * 获取多语言信息
     *
     * @param type 多语言类型
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetLanguage(String type) {
        String strSql = "SELECT\r\n" + "A.MSGNAME AS LAN_OLD,\r\n" + "A.%s LAN_REPLACE\r\n" + "FROM MS_LANGUAGE A";
        return ServiceFacade.getDaoSupport().queryForMapList(String.format(strSql, type));
    }

    /**
     * 获取工作中心业务命令
     *
     * @param workStation 工作中心编码
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetWorkStationCmd(String workStation) {
        String strSql = "SELECT   \r\n" +
                "    E.TCL_CODE,  \r\n" +
                "    E.TCL_NAME  \r\n" +
                "    FROM T_WORKSTATION A  \r\n" +
                "    INNER JOIN T_WORKSTATION_CMD B ON A.TW_STATIONSN = B.TW_STATIONSN  \r\n" +
                "    INNER JOIN T_COMMAND_SET C ON B.TCS_CODE = C.TCS_CODE  \r\n" +
                "    INNER JOIN T_COMMAND_SET_DETAIL D ON C.TCS_CODE = D.TCS_CODE  \r\n" +
                "    INNER JOIN T_COMMAND_LIST E ON D.TCL_CODE = E.TCL_CODE   \r\n" +
                "    WHERE TCL_TYPE='B'   \r\n" +
                "    AND A.TW_STATIONSN=? ";
        return ServiceFacade.getDaoSupport().queryForMapList(strSql, new Object[]{workStation});
    }

    /**
     * 获取工序
     *
     * @param dataAuth 组织机构
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getGroupInfo(String dataAuth) {
        String sql = "SELECT   \r\n" +
                " A.GROUP_CODE,   \r\n" +
                " A.GROUP_NAME   \r\n" +
                " FROM T_CO_GROUP A "
                + " WHERE 1 =1  ";
        Map<String, Object> whereMap = new HashMap<String, Object>();
        if (StrKit.isNotBlank(dataAuth)) {
            sql += " AND A.DATA_AUTH=:dataAuth ";
            whereMap.put("dataAuth", dataAuth);
        }
        return ServiceFacade.getDaoSupport().queryForMapList(sql, whereMap);
    }

    /**
     * 获取指令信息
     *
     * @param cmdCode cmd代码
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetCmd(String cmdCode) {
        String strSql = "SELECT A.TCL_CODE,A.TCL_NAME FROM T_COMMAND_LIST A";
        return ServiceFacade.getDaoSupport().queryForMapList(strSql);
    }

    /**
     * 获取用户信息
     *
     * @param workStation 工作中心编码
     * @param userCode    用户
     * @param urlString
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetUserInfo(String workStation, String userCode, String urlString) {
        String photoNameKey = "PHOTO_NAME";
        String photoKey = "PHOTO";
        String strSql = "SELECT\r\n" +
                "      A.LOGIN_NAME,\r\n" +
                "      A.NAME,\r\n" +
                "      A.PHOTO,\r\n" +
                "      A.PHOTO_NAME,\r\n" +
                "      T.JOB_NAME AS ROLE_NAME\r\n" +
                "      FROM SY_USER A\r\n" +
                "      LEFT JOIN (\r\n" +
                "      SELECT\r\n" +
                "      A.USER_ID,\r\n" +
                "      B.ID AS JOB_ID,\r\n" +
                "      B.JOB_NAME\r\n" +
                "      FROM T_CO_USER_JOB A\r\n" +
                "      LEFT JOIN T_CO_JOB B ON A.JOB_ID=B.ID\r\n" +
                "      WHERE B.ID IS NOT NULL\r\n" +
                "      AND B.ID IN (\r\n" +
                "      SELECT\r\n" +
                "      A.JOB_ID\r\n" +
                "      FROM T_CO_JOB_CMDLIST A\r\n" +
                "      WHERE A.CMJ_TCS_CODE IN (\r\n" +
                "      SELECT\r\n" +
                "      A.TCS_CODE\r\n" +
                "      FROM T_WORKSTATION_CMD A\r\n" +
                "      WHERE A.TW_STATIONSN=?\r\n" +
                "      )\r\n" +
                "      )\r\n" +
                "      )T ON T.USER_ID=A.ID\r\n" +
                "      WHERE LOWER(A.LOGIN_NAME)=LOWER(?) ";
        if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.ORACLE.getValue()){
            strSql += " AND ROWNUM=1 ";
        } else if(ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.POSTGRESQL.getValue()){
            strSql += " limit 1 ";
            photoNameKey = "photo_name";
            photoKey = "photo";
        } else if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.DM.getValue()){
            strSql += " limit 1 ";
        } else {
            // 其他默认ORACLE
            strSql += " AND ROWNUM=1 ";
        }

        List<Map<String, Object>> maps = ServiceFacade.getDaoSupport().queryForMapList(strSql, new Object[]{workStation, userCode});
        if (maps.size() > 0) {
            Map<String, Object> stringObjectMap = maps.get(0);
            String photoName = (String) stringObjectMap.get(photoNameKey);
            urlString += photoName;
            try {
                URL url = new URL(urlString);
                // 获取输入流
                InputStream inputStream = url.openStream();
                // 将输入流转换为字节数组
                byte[] imageBytes = IoKit.readBytes(inputStream);
                List<Integer> integerList = new ArrayList<>();

                for (byte b : imageBytes) {
                    int value = b;
                    integerList.add(value);
                }
                // 处理二进制图片流
                stringObjectMap.put(photoKey, integerList);
                // 关闭流
                IoUtil.close(inputStream);
            } catch (Exception e) {
                //e.printStackTrace();
            }
        }
        return maps;
    }

    /**
     * @Description: 获取用户信息
     * @Param: workStation 工作中心
     * @Return: userCode
     * @Author: wzy
     * @ChangeLog: 2021-02-25 wzy 创建方法 GetUserInfoWithoutPhoto
     */
    public static List<Map<String, Object>> GetUserInfoWithoutPhoto(String workStation, String userCode) {

        String sql = "SELECT\r\n" + "      A.LOGIN_NAME,\r\n" + "      A.NAME,\r\n" + "      A.PHOTO_NAME,\r\n"
                + "      T.JOB_NAME AS ROLE_NAME\r\n" + "      FROM SY_USER A\r\n" + "      LEFT JOIN (\r\n"
                + "      SELECT\r\n" + "      A.USER_ID,\r\n" + "      B.ID AS JOB_ID,\r\n" + "      B.JOB_NAME\r\n"
                + "      FROM SY_USER_JOB A\r\n" + "      LEFT JOIN SY_JOB B ON A.JOB_ID=B.ID\r\n"
                + "      WHERE B.ID IS NOT NULL\r\n" + "      AND B.ID IN (\r\n" + "      SELECT\r\n"
                + "      A.JOB_ID\r\n" + "      FROM T_CO_JOB_CMDLIST A\r\n" + "      WHERE A.CMJ_TCS_CODE IN (\r\n"
                + "      SELECT\r\n" + "      A.TCS_CODE\r\n" + "      FROM T_WORKSTATION_CMD A\r\n"
                + "      WHERE A.TW_STATIONSN=?\r\n" + "      )\r\n" + "      )\r\n" + "      )T ON T.USER_ID=A.ID\r\n"
                + "      WHERE LOWER(A.LOGIN_NAME)=LOWER(?) ";
        if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.ORACLE.getValue()){
            sql += " AND ROWNUM=1 ";
        } else if(ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.POSTGRESQL.getValue()){
            sql += " limit 1 ";
        } else if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.DM.getValue()){
            sql += " limit 1 ";
        } else {
            // 其他默认ORACLE
            sql += " AND ROWNUM=1 ";
        }
        return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{workStation, userCode});
    }

    /**
     * 根据编码查询数据字典的数据
     *
     * @param dictCode 数据字典编码
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getDictVal(String dictCode) {
        return getDictVal(dictCode, null);
    }

    /**
     * 根据编码查询数据字典的数据
     *
     * @param dictCode 数据字典编码
     * @param code     数据字典数据
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getDictVal(String dictCode, Object code[]) {
        String dictValSql = "SELECT T.CODE,T.VALUE VAL FROM SY_DICT_VAL T WHERE T.DICT_CODE=:dictCode ";
        Map<String, Object> map = new HashMap<>();
        map.put("dictCode", dictCode);
        if (null != code && code.length > 0) {
            if (code.length > 1) {
                dictValSql += " AND CODE IN ('" + StringUtils.join(code, "','") + "') ORDER BY T.DISP_INDX ";
            } else {
                if (code[0] != null && StringUtils.isBlank(code[0].toString())) {
                    dictValSql += " ORDER BY T.DISP_INDX";
                } else {
                    dictValSql += " AND CODE=:CODE ORDER BY T.DISP_INDX";
                    map.put("CODE", code[0]);
                }
            }

        } else {
            dictValSql += " ORDER BY T.DISP_INDX";

        }
        return ServiceFacade.getDaoSupport().queryForMapList(dictValSql, map);
    }

    /**
     * 获取时段产量
     *
     * @param areaSn    线别编码
     * @param groupCode 工序编码
     * @param dataAuth  组织机构
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getWorkGroupInfo(
            String areaSn, String groupCode, String dataAuth) {
        String[] workSn = areaSn.split(",");
        String sql = "SELECT   \r\n" +
                "            T.PTIME,   \r\n" +
                "            T.PVALUE, "
                + "			 T.AREA_SN,"
                + "			 T.GROUP_CODE  \r\n" +
                "            FROM (   \r\n" +
                "            SELECT    \r\n" +
                "            TO_CHAR(A.BEGIN_TIME,'HH24') PTIME,    \r\n" +
                "            coalesce(SUM(coalesce(A.OK_QTY,0)+coalesce(A.OK_QTY_2,0)),0) PVALUE,A.AREA_SN,A.GROUP_CODE    \r\n" +
                "            FROM T_MID_GROUP_STATISTIC A    \r\n" +
                "            WHERE A.AREA_SN" + " IN ('" + StringUtils.join(workSn, "','") + "') " +
                "            AND  A.WORK_DATE>=nowdate        " +
                "            GROUP BY A.AREA_SN,TO_CHAR(A.BEGIN_TIME,'HH24'),A.GROUP_CODE   \r\n" +
                "            ) T   \r\n" +
                "            ORDER BY T.AREA_SN, T.PTIME ASC ";
        Map<String, Object> whereMap = new HashMap<String, Object>();
        if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.ORACLE.getValue()){
            sql = sql.replace("nowdate", "trunc(SYSDATE)");
        } else if(ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.POSTGRESQL.getValue()){
            sql = sql.replace("nowdate", "date_trunc('day',now())");
        } else if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.DM.getValue()){
            sql = sql.replace("nowdate", "TRUNC(now(),'DAY')");
        } else {
            // 其他默认ORACLE
            sql = sql.replace("nowdate", "trunc(SYSDATE)");
        }
        return ServiceFacade.getDaoSupport().queryForMapList(sql, whereMap);
    }

    /**
     * 获取特殊定义指令信息
     *
     * @param cmdCode cmd代码
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetCmdSpecial(String cmdCode) {

        String strSql = "SELECT A.TCL_CODE,A.TCL_SPECIAL FROM T_COMMAND_LIST_SPECIAL A";
        return ServiceFacade.getDaoSupport().queryForMapList(strSql);

    }

    /**
     * 获取用户工种信息
     *
     * @param workStation 工作中心
     * @param userCode    用户登录名
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    static public List<Map<String, Object>> GetUserJob(String workStation, String userCode) {
        String strSql;
        if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.ORACLE.getValue()){
            strSql = "SELECT\r\n" + "      LISTAGG(T.JOB_NAME,'|') within group(order by T.JOB_NAME) AS JOB_NAME\r\n"
                    + "      FROM SY_USER A\r\n" + "      LEFT JOIN (\r\n" + "      SELECT\r\n" + "      A.USER_ID,\r\n"
                    + "      B.ID AS JOB_ID,\r\n" + "      B.JOB_NAME\r\n" + "      FROM T_CO_USER_JOB A\r\n"
                    + "      LEFT JOIN T_CO_JOB B ON A.JOB_ID=B.ID\r\n" + "      WHERE B.ID IS NOT NULL\r\n"
                    + "      AND B.ID IN (\r\n" + "      SELECT\r\n" + "      A.JOB_ID\r\n"
                    + "      FROM T_CO_JOB_CMDLIST A\r\n" + "      WHERE A.CMJ_TCS_CODE IN (\r\n" + "      SELECT\r\n"
                    + "      A.TCS_CODE\r\n" + "      FROM T_WORKSTATION_CMD A\r\n" + "      WHERE A.TW_STATIONSN=?\r\n"
                    + "      )\r\n" + "      )\r\n" + "      )T ON T.USER_ID=A.ID\r\n"
                    + "      WHERE LOWER(A.LOGIN_NAME)=LOWER(?)";
        } else if(ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.POSTGRESQL.getValue()){
            strSql = "SELECT\r\n" + "     string_agg( T.JOB_NAME, '|'  ORDER BY T.JOB_NAME ) AS JOB_NAME  \r\n"
                    + "      FROM SY_USER A\r\n" + "      LEFT JOIN (\r\n" + "      SELECT\r\n" + "      A.USER_ID,\r\n"
                    + "      B.ID AS JOB_ID,\r\n" + "      B.JOB_NAME\r\n" + "      FROM T_CO_USER_JOB A\r\n"
                    + "      LEFT JOIN T_CO_JOB B ON A.JOB_ID=B.ID\r\n" + "      WHERE B.ID IS NOT NULL\r\n"
                    + "      AND B.ID IN (\r\n" + "      SELECT\r\n" + "      A.JOB_ID\r\n"
                    + "      FROM T_CO_JOB_CMDLIST A\r\n" + "      WHERE A.CMJ_TCS_CODE IN (\r\n" + "      SELECT\r\n"
                    + "      A.TCS_CODE\r\n" + "      FROM T_WORKSTATION_CMD A\r\n" + "      WHERE A.TW_STATIONSN=?\r\n"
                    + "      )\r\n" + "      )\r\n" + "      )T ON T.USER_ID=A.ID\r\n"
                    + "      WHERE LOWER(A.LOGIN_NAME)=LOWER(?)";
        } else if (ServiceFacade.getDaoSupport().getDbType().getValue() == DbType.DM.getValue()){
            strSql = "SELECT\r\n" + "      LISTAGG(T.JOB_NAME,'|') within group(order by T.JOB_NAME) AS JOB_NAME\r\n"
                    + "      FROM SY_USER A\r\n" + "      LEFT JOIN (\r\n" + "      SELECT\r\n" + "      A.USER_ID,\r\n"
                    + "      B.ID AS JOB_ID,\r\n" + "      B.JOB_NAME\r\n" + "      FROM T_CO_USER_JOB A\r\n"
                    + "      LEFT JOIN T_CO_JOB B ON A.JOB_ID=B.ID\r\n" + "      WHERE B.ID IS NOT NULL\r\n"
                    + "      AND B.ID IN (\r\n" + "      SELECT\r\n" + "      A.JOB_ID\r\n"
                    + "      FROM T_CO_JOB_CMDLIST A\r\n" + "      WHERE A.CMJ_TCS_CODE IN (\r\n" + "      SELECT\r\n"
                    + "      A.TCS_CODE\r\n" + "      FROM T_WORKSTATION_CMD A\r\n" + "      WHERE A.TW_STATIONSN=?\r\n"
                    + "      )\r\n" + "      )\r\n" + "      )T ON T.USER_ID=A.ID\r\n"
                    + "      WHERE LOWER(A.LOGIN_NAME)=LOWER(?)";
        } else {
            // 其他默认ORACLE
            strSql = "SELECT\r\n" + "      LISTAGG(T.JOB_NAME,'|') within group(order by T.JOB_NAME) AS JOB_NAME\r\n"
                    + "      FROM SY_USER A\r\n" + "      LEFT JOIN (\r\n" + "      SELECT\r\n" + "      A.USER_ID,\r\n"
                    + "      B.ID AS JOB_ID,\r\n" + "      B.JOB_NAME\r\n" + "      FROM T_CO_USER_JOB A\r\n"
                    + "      LEFT JOIN T_CO_JOB B ON A.JOB_ID=B.ID\r\n" + "      WHERE B.ID IS NOT NULL\r\n"
                    + "      AND B.ID IN (\r\n" + "      SELECT\r\n" + "      A.JOB_ID\r\n"
                    + "      FROM T_CO_JOB_CMDLIST A\r\n" + "      WHERE A.CMJ_TCS_CODE IN (\r\n" + "      SELECT\r\n"
                    + "      A.TCS_CODE\r\n" + "      FROM T_WORKSTATION_CMD A\r\n" + "      WHERE A.TW_STATIONSN=?\r\n"
                    + "      )\r\n" + "      )\r\n" + "      )T ON T.USER_ID=A.ID\r\n"
                    + "      WHERE LOWER(A.LOGIN_NAME)=LOWER(?)";
        }
        return ServiceFacade.getDaoSupport().queryForMapList(strSql, new Object[]{workStation, userCode});
    }

    /**
     * 获取语种类型
     *
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetLanguageType() {
        String strSql = "SELECT LANGUAGE_CODE, LANGUAGE_EN_NAME LANGUAGE_TYPE\r\n" +
                " FROM MS_LANGUAGE_TYPE";
        return ServiceFacade.getDaoSupport().queryForMapList(strSql);
    }

    /**
     * 获取组织机构
     *
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetDataAuthInfo() {
        String strSql = "SELECT  \r\n" +
                "  A.ID AS O_CODE,  \r\n" +
                "  A.NAME AS O_NAME  \r\n" +
                "  FROM SY_DEPT A\r\n" +
                "  where a.IS_AUTH='1'";
        return ServiceFacade.getDaoSupport().queryForMapList(strSql);
    }

    /**
     * 获取车间、线体，工作中心名称
     *
     * @param dataAuth 组织机构
     * @param areaSn   区域编码
     * @param type     类型
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> GetAreaName(String areaSn, String dataAuth,
                                                        String type) {
        String sql = "SELECT t.DATA_AUTH,t.AREA_SN AS CA_ID ,t.AREA_NAME AS CA_NAME "
                + " FROM T_CO_AREA   T "
                + " WHERE 1=1 ";
        Map<String, Object> whereSql = new HashMap<>();
        if (StringUtils.isNotBlank(areaSn)) {
            sql += " AND T.AREA_SN=:areaSn ";
            whereSql.put("areaSn", areaSn);
        }
        if (StringUtils.isNotBlank(dataAuth)) {
            sql += " AND T.DATA_AUTH=:dataAuth ";
            whereSql.put("dataAuth", dataAuth);
        }
        if (StringUtils.isNotBlank(type)) {
            sql += " AND T.AREA_TYPE=:type ";
            whereSql.put("type", type);
        }
        return ServiceFacade.getDaoSupport().queryForMapList(sql, whereSql);
    }


    /**
     * 获取APP更新的版本号
     *
     * @param apptype apptype
     * @return {@link List}<{@link Map}<{@link String}, {@link Object}>>
     */
    public static List<Map<String, Object>> getAppAutoUpdateVersion(String apptype) {
        return ServiceFacade.getDaoSupport()
                .queryForMapList("SELECT T.CAU_SYS_NAME,T.CAU_VERSION,T.CAU_ADDRESS,T.CAU_FILE_NAME,T.IS_FORCE  FROM T_CO_AUTO_UPDATE T WHERE T.CAU_TYPE=? ",
                        new Object[]{apptype});
    }
}
