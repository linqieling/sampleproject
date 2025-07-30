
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
 * N2 Terminal 通过工作中心获取组织机构
 *
 * @author 张庭枫
 * 2023-07-26
 */
public class GetOrgByStation implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetOrgByStation.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetOrgByStation", paramMap);
            String workStation = paramMap.get("workstation")[0];
            Map<String, Object> dataList = DctService.selGroupCode(workStation);
            return dataList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
