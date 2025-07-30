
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
 * 获取特殊定义指令信息
 *
 * @author 张庭枫
 * 2023-07-25
 */
public class GetCmdSpecial implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetCmdSpecial.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetCmdSpecial", paramMap);
            String cmdCode = paramMap.get("cmdcode")[0];
            List<Map<String, Object>> dataList = DctService.GetCmdSpecial(cmdCode);
            return dataList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }
}
