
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
 * N2 Terminal 根据工作中心SN获取工作中心的归属数据（车间/线体）
 *
 * @author 张庭枫
 * 2023-07-20
 */
public class GetWorkstationBelongInfo implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetWorkstationBelongInfo.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetWorkstationBelongInfo", paramMap);
            String workStation = paramMap.get("workstation")[0];
            List<Map<String, Object>> dataList = DctService.getWorkstationBelongInfo(workStation);
            return dataList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
