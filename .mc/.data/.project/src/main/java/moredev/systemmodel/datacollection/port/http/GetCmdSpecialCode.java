
package moredev.systemmodel.datacollection.port.http;

import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * N2 Terminal 获取特殊指令代码
 *
 * @author 张庭枫
 * 2023-07-25
 */
public class GetCmdSpecialCode implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetCmdSpecialCode.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
        	LOGGER.info("DCT调用接口==={}", "GetCmdSpecialCode");
            List<Map<String, Object>> dataList = DctService.GetCmdSpecial(null);
            return dataList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }
}
