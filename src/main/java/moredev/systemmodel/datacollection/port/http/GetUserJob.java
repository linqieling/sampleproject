
package moredev.systemmodel.datacollection.port.http;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;

/**
 * N2 Terminal获取用户工种信息
 *
 * @author 张庭枫
 * 2023-07-25
 */
public class GetUserJob implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetUserJob.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetUserJob", paramMap);
//            String fileter = paramMap.get("fileter")[0];
//            String districtName = paramMap.get("districtName")[0];
            String workStation = paramMap.get("workstation")[0];
            String userCode = paramMap.get("usercode")[0];
            List<Map<String, Object>> dataList = DctService.GetUserJob(workStation, userCode);
            return dataList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
