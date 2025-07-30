
package moredev.systemmodel.datacollection.port.http;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * N2 Terminal 获取指令信息
 *
 * @author 张庭枫
 * 2023-07-24
 */
public class GetCmd implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetCmd.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetCmd", paramMap);
            String cmdCode = paramMap.get("cmdcode")[0];
            List<Map<String, Object>> dataList = DctService.GetCmd(cmdCode);
            return dataList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
