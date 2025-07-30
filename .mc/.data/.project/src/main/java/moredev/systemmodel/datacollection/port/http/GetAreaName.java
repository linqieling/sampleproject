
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
 * N2 Terminal获取车间、线体、工作中心名称
 *
 * @author 张庭枫
 * 2023-07-26
 */
public class GetAreaName implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetAreaName.class);

 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetAreaName", paramMap);
            String areaSn = paramMap.get("areaid")[0];
            String dataAuth = paramMap.get("dataAuth")[0];
            List<Map<String, Object>> workList = DctService.GetAreaName(areaSn, dataAuth, "2");
            return workList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
