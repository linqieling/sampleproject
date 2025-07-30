
package moredev.systemmodel.datacollection.port.http;

import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * N2 Terminal 记录硬件信号状态
 *
 * @author 张庭枫
 * 2023-07-26
 */
public class SignLogger implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(SignLogger.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
//            String requestPostData = context.getRequestPostData();
//            JSONObject jsonObject = new JSONObject(requestPostData);
//            String controllerIp = (String) jsonObject.get("controllerIp");
//            String workStation = (String) jsonObject.get("workStation");
//            String sensor = (String) jsonObject.get("sensor");
//            String smema = (String) jsonObject.get("smema");
//            String redGreenLight = (String) jsonObject.get("redGreenLight");
//            String yellow = (String) jsonObject.get("yellow");
//            String scaner = (String) jsonObject.get("scaner");
//            String call = (String) jsonObject.get("call");
//            String pass = (String) jsonObject.get("pass");
//            String lastTime = (String) jsonObject.get("lastTime");
        	Map<String, String[]> paramMap = context.getParamMap();
        	LOGGER.info("DCT调用接口==={}, 入参==={}", "SignLogger", paramMap);
        	String controllerIp = paramMap.get("controllerIp")[0];
        	String workStation = paramMap.get("workStation")[0];
        	String sensor = paramMap.get("sensor")[0];
        	String smema = paramMap.get("smema")[0];
        	String redGreenLight = paramMap.get("redGreenLight")[0];
        	String yellow = paramMap.get("yellow")[0];
        	String scaner = paramMap.get("scaner")[0];
        	String call = paramMap.get("call")[0];
        	String pass = paramMap.get("pass")[0];
        	String lastTime = paramMap.get("lastTime")[0];
            Map<String, String> mapData = new HashMap<>();
            mapData.put("controllerIp", controllerIp);
            mapData.put("workStation", workStation);
            mapData.put("sensor", sensor);
            mapData.put("smema", smema);
            mapData.put("redGreenLight", redGreenLight);
            mapData.put("yellow", yellow);
            mapData.put("scaner", scaner);
            mapData.put("call", call);
            mapData.put("pass", pass);
            mapData.put("lastTime", lastTime);

            String result = loggerSign(mapData);
            map.put("Result", result);
            return map;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

    /**
     * 记录DCT硬件信号日志
     *
     * @param mapData 入参
     * @return {@link String}
     */
    public static String loggerSign(Map<String, String> mapData) {
        try {
            DaoSupport daoSupport = ServiceFacade.getDaoSupport();
            //收集
            String controllerIp = null != mapData.get("controllerIp") ? mapData.get("controllerIp") : "N/A";
            String workStation = null != mapData.get("workStation") ? mapData.get("workStation") : "N/A";
            String sensor = null != mapData.get("sensor") ? mapData.get("sensor") : "N/A";
            String smema = null != mapData.get("smema") ? mapData.get("smema") : "N/A";
            String redGreenLight = null != mapData.get("redGreenLight") ? mapData.get("redGreenLight") : "N/A";
            String yellow = null != mapData.get("yellow") ? mapData.get("yellow") : "N/A";
            String scaner = null != mapData.get("scaner") ? mapData.get("scaner") : "N/A";
            String call = null != mapData.get("call") ? mapData.get("call") : "N/A";
            String pass = null != mapData.get("pass") ? mapData.get("pass") : "N/A";
            String lastTime = null != mapData.get("lastTime") ? mapData.get("lastTime") : "N/A";
            //执行记录
            //根据停机装置IP和工作中心查询是否有记录存在
            String sqlStr = "SELECT\r\n" +
                    "ID\r\n" +
                    "FROM T_CS_DCT_ACTUALSIGN \r\n" +
                    "WHERE TCDA_CONTROLLER_IP=?\r\n" +
                    "AND TCDA_WORKSTATION=?";
            List<Map<String, Object>> dataList = daoSupport.queryForMapList(sqlStr, new Object[]{controllerIp, workStation});
            if (null == dataList || dataList.size() <= 0) {
                //执行新增
                sqlStr = "INSERT INTO T_CS_DCT_ACTUALSIGN\r\n" +
                        "(\r\n" +
                        "ID,\r\n" +
                        "TCDA_CONTROLLER_IP,\r\n" +
                        "TCDA_WORKSTATION,\r\n" +
                        "TCDA_SENSOR,\r\n" +
                        "TCDA_SMEMA,\r\n" +
                        "TCDA_RED_GREEN,\r\n" +
                        "TCDA_YELLOW,\r\n" +
                        "TCDA_SCANER,\r\n" +
                        "TCDA_CALL,\r\n" +
                        "TCDA_PASS,\r\n" +
                        "TCDA_LAST_COLLECT_TIME\r\n" +
                        ")VALUES\r\n" +
                        "(\r\n" +
                        "f_c_getnewid(),\r\n" +
                        "?,\r\n" +
                        "?,\r\n" +
                        "?,\r\n" +
                        "?,\r\n" +
                        "?,\r\n" +
                        "?,\r\n" +
                        "?,\r\n" +
                        "?,\r\n" +
                        "?,\r\n" +
                        "?\r\n" +
                        ")";
                int isSuc = daoSupport.executeSQL(sqlStr, new Object[]{
                        controllerIp,
                        workStation,
                        sensor,
                        smema,
                        redGreenLight,
                        yellow,
                        scaner,
                        call,
                        pass,
                        lastTime
                });
                if (isSuc <= 0) {
                    return "NG";
                }
            } else {
                //执行更新
                //获取记录ID
                String id = dataList.get(0).get("ID").toString();
                sqlStr = "UPDATE T_CS_DCT_ACTUALSIGN\r\n" +
                        "SET TCDA_CONTROLLER_IP=?,\r\n" +
                        "TCDA_WORKSTATION=?,\r\n" +
                        "TCDA_SENSOR=?,\r\n" +
                        "TCDA_SMEMA=?,\r\n" +
                        "TCDA_RED_GREEN=?,\r\n" +
                        "TCDA_YELLOW=?,\r\n" +
                        "TCDA_SCANER=?,\r\n" +
                        "TCDA_CALL=?,\r\n" +
                        "TCDA_PASS=?,\r\n" +
                        "TCDA_LAST_COLLECT_TIME=?\r\n" +
                        "WHERE ID=?";
                int isSuc = daoSupport.executeSQL(sqlStr, new Object[]{
                        controllerIp,
                        workStation,
                        sensor,
                        smema,
                        redGreenLight,
                        yellow,
                        scaner,
                        call,
                        pass,
                        lastTime,
                        id
                });
                if (isSuc <= 0) {
                    return "NG";
                }
            }
            return "OK";
        } catch (Exception e) {
            BussLogger.productError(SignLogger.class, e);
            return "NG:" + e.getMessage();
        }
    }

}
