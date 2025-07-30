
package moredev.systemmodel.datacollection.port.http;

import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * N2 Terminal 获取时段产量
 *
 * @author 张庭枫
 * 2023-07-25
 */
public class GetTimeOutPut implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetTimeOutPut.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetTimeOutPut", paramMap);
            String workStation = paramMap.get("workstation")[0];
            String dataAuth = paramMap.get("dataAuth")[0];
            List<Map<String, Object>> dataList = null;
            List<Map<String, Object>> groupList = DctService.getWorkGroupInfo(workStation, dataAuth);
            if (null != groupList && groupList.size() > 0) {
                String groupCode = groupList.get(0).get("GROUP_CODE").toString();
                String line = groupList.get(0).get("PARENT_SN").toString();
                dataList = DctService.getWorkGroupInfo(line, groupCode, dataAuth);
            }
            return dataList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
