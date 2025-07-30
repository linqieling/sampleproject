package moredev.suhpack;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;

import java.util.HashMap;
import java.util.Map;

/**
 * @author suh
 * 关闭批次号
 * 2025-05-22
 */
public class CloseBatchNo implements IHttpService<Object> {

    private static final Logger LOGGER = LoggerFactory.getLogger(CloseBatchNo.class);

    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> resultMap = new HashMap<>();
        try {
            String params = context.parseRequestBodyAsJson();
            LOGGER.error("[电测台获取条码接口] 进入接口，参数信息 ---------------》"+params);
            JSONObject jsonObject = (JSONObject) JSONObject.parse(params);
            if (!jsonObject.containsKey("batchNo")){
                resultMap.put("code","2");
                resultMap.put("msg","关闭失败，参数异常！");
                resultMap.put("error","");
                return Result.fail(resultMap.toString());
            }
            String batchNo = jsonObject.getString("batchNo");   //批次号


            resultMap.put("code","1");
            resultMap.put("msg","关闭成功");
        } catch (Exception e) {
            resultMap.put("code","2");
            resultMap.put("msg","关闭失败，请联系MES人员！");
            resultMap.put("error",e.getMessage());
            LOGGER.error("[电测获取条码接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
        }
        return Result.success(resultMap);
    }
}
