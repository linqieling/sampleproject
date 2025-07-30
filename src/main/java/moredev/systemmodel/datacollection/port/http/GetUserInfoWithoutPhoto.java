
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
 * N2 Terminal 获取操作员信息（不包含图片流）
 *
 * @author 张庭枫
 * 2023-07-24
 */
public class GetUserInfoWithoutPhoto implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetUserInfoWithoutPhoto.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetUserInfoWithoutPhoto", paramMap);
            String workStation = paramMap.get("workstation")[0];
            String userCode = paramMap.get("usercode")[0];
            List<Map<String, Object>> dataList = DctService.GetUserInfoWithoutPhoto(workStation, userCode);
            return dataList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
