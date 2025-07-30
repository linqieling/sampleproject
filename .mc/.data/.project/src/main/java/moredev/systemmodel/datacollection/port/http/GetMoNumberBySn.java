
package moredev.systemmodel.datacollection.port.http;

import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * N2 Terminal根据SN获取制令单信息
 *
 * @author 张庭枫
 * 2023-07-19
 */
public class GetMoNumberBySn implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetMoNumberBySn.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetMoNumberBySn", paramMap);
            String sn = paramMap.get("sn")[0];
            String dataAuth = paramMap.get("dataAuth")[0];
            Map<String, Object> workMap = DctService.getMoNumberBySn(sn, dataAuth);
            return workMap;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
