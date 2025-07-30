
package moredev.systemmodel.datacollection.port.http;

import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * N2 Terminal 获取品质预警信息
 *
 * @author 张庭枫
 * 2023-07-21
 */
public class GetQcWarnInfo implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetQcWarnInfo.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            String workStation = paramMap.get("workstation")[0];
            String event = paramMap.get("event")[0];
            String dataAuth = paramMap.get("dataAuth")[0];
            LOGGER.info("DCT调用接口==={}, 入参===w{}e{}d{}", "GetQcWarnInfo", workStation,event,dataAuth);
            List<Map<String, Object>> dataList = DctService.GetQcWarnInfo(workStation, event, dataAuth);
            return dataList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
