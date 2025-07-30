package moredev.suhpack;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author 苏航
 * 2024-11-29
 */
public class GetProjectPlanListImpl implements IHttpService<Object> {

    private static final Logger LOGGER = LoggerFactory.getLogger(GetProjectPlanListImpl.class);

    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> resultMap = new HashMap<>();
        try {
            List<Map<String, Object>> dataList = new ArrayList<>();
            String params = context.parseRequestBodyAsJson();
            JSONObject jsonObject = (JSONObject) JSONObject.parse(params);
            if (jsonObject.containsKey("areaSn")){
                Map<String, String[]> paramMap = context.getParamMap();
                String dataAuth = jsonObject.getString("dataAuth");
                String areaSn = jsonObject.getString("areaSn");
//                String event = paramMap.get("event")[0];
                LOGGER.info("调用接口==={}, 入参===d{}w{}", "GetProjectPlanListImpl",dataAuth,areaSn,"");
                dataList = getProjectList(dataAuth,areaSn);
            }
            resultMap.put("code","1");
            resultMap.put("msg","查询成功");
            resultMap.put("res",dataList);
        } catch (Exception e) {
            resultMap.put("code","-1");
            resultMap.put("msg","查询出现异常，请联系MES人员！");
            resultMap.put("res","");
            LOGGER.error("[保存采集信息接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
        }
        return Result.success(resultMap);
    }

    /**
     * 查询改产线的制令单
     * @param areaSn
     * @return
     */
    public List<Map<String, Object>> getProjectList(String dataAuth,String areaSn){
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT\n" +
                "\tt2.project_no,t1.mo_number,t4.item_code,t3.model_ver,t1.plan_qty,TO_CHAR(t1.plan_start_time, 'YYYY-MM-DD HH24:MI:SS') plan_start_time\n" +
                "FROM\n" +
                "\tt_pm_mo_base t1\n" +
                "\tLEFT JOIN t_pm_project_base t2 on t1.project_id = t2.id\n" +
                "\tLEFT JOIN t_co_bom t3 on t2.model_code_id = t3.ID\n" +
                "\tLEFT JOIN t_co_item t4 on t3.item_code_id = t4.id\n" +
                "\tLEFT JOIN t_co_area t5 on t1.area_id = t5.id\n" +
                "WHERE\n" +
                "\tt5.area_sn = ? \n" +
                "\tAND t1.data_auth = ? \n" +
                "\tAND t1.status IN ( '1', '2' ) \n" +
                "ORDER BY\n" +
                "\tt1.plan_start_time ";
        list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{areaSn,dataAuth});
        return list;
    }


}
