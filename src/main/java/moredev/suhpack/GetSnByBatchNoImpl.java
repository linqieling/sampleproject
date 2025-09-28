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
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author suh
 * 电测台获取条码
 */
public class GetSnByBatchNoImpl implements IHttpService<Object> {

    private static final Logger LOGGER = LoggerFactory.getLogger(GetSnByBatchNoImpl.class);

    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> resultMap = new HashMap<>();
        try {
            String params = context.parseRequestBodyAsJson();
            LOGGER.error("[电测台获取条码接口] 进入接口，参数信息 ---------------》"+params);
            JSONObject jsonObject = (JSONObject) JSONObject.parse(params);
            if (!jsonObject.containsKey("batchNo")){
                resultMap.put("code","2");
                resultMap.put("msg","查询失败，参数异常！");
                resultMap.put("sn",null);
                return Result.fail(resultMap.toString());
            }
            String sql;
            List<Map<String, Object>> list = new ArrayList<>();
            String batchNo = jsonObject.getString("batchNo");   //批次号
            if(batchNo.contains("PC-")){
                sql = "SELECT ok_qty FROM t_wip_tracking_lot WHERE  pro_sn = ? ";
                list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
                if (list==null || list.isEmpty()){
                    resultMap.put("code","2");
                    resultMap.put("msg","查询失败，不存在该批次信息，请检查批次条码是否存在！");
                    resultMap.put("sn",null);
                    return Result.fail(resultMap.toString());
                }
                sql = "SELECT\n" +
                        "    COUNT(1)\n" +
                        "FROM\n" +
                        "    t_wip_tracking_lot t1\n" +
                        "LEFT JOIN t_pm_mo_base t2 ON t1.mo_id = t2.id\n" +
                        "LEFT JOIN t_pm_project_base t3 ON t2.project_id = t3.id\n" +
                        "WHERE\n" +
                        "    t1.pro_sn = ?\n" +
                        "\t\tAND CURRENT_DATE >= t3.plan_start::date;";
                int count  = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ batchNo });
//                if (count<=0){
//                    resultMap.put("code","2");
//                    resultMap.put("msg","查询失败，未到开工日期不允许电测！");
//                    resultMap.put("sn",null);
//                    return Result.fail(resultMap.toString());
//                }
                int okQty = Integer.parseInt(String.valueOf(list.get(0).get("ok_qty")));
                sql = "SELECT COUNT(*) qty,test_result FROM t_sc_yj_em WHERE test_batchno = ? GROUP BY test_result ";
                list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
                AtomicInteger okCount = new AtomicInteger(0);
                AtomicInteger ngCount = new AtomicInteger(0);
                if (list!=null && !list.isEmpty()){
                    list.forEach(lis ->{
                        if (lis.get("test_result").equals("ok")){
                            okCount.set(Integer.parseInt(lis.get("qty").toString()));
                        }else {
                            ngCount.set(Integer.parseInt(lis.get("qty").toString()));
                        }
                    });
                }
                //if (okCount.get() >= okQty){
                //    resultMap.put("code","2");
                //    resultMap.put("msg","查询失败，该批次已达上限，请切换条码！");
                //    resultMap.put("sn",null);
                //    return Result.fail(resultMap.toString());
                //}
                resultMap.put("maxCount",99999);
                resultMap.put("sumCount", okCount.get() + ngCount.get() +1);
            }else {
                sql = "SELECT COUNT(1) num FROM t_sc_em_print WHERE em_sn = ? ";
                int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ batchNo });
                if (count == 0){
                    resultMap.put("code","2");
                    resultMap.put("msg","查询失败，该条码不存在！");
                    return resultMap;
                }

                sql = "SELECT COUNT(1) num FROM t_sc_yj_em WHERE test_sn = ? ";
                count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ batchNo });
                if (count > 0){
                    resultMap.put("code","2");
                    resultMap.put("msg","查询失败，该条码已测试，请勿重复测试！");
                    return resultMap;
                }
            }
            resultMap.put("code","1");
            resultMap.put("msg","查询成功");
            resultMap.put("batchNo",batchNo);
        } catch (Exception e) {
            resultMap.put("code","2");
            resultMap.put("msg","查询出现异常，请联系MES人员！");
            resultMap.put("sn","");
            LOGGER.error("[电测获取条码接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
        }
        return Result.success(resultMap);
    }
}
