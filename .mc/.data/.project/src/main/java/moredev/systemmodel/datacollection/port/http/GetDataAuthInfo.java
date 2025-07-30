
package moredev.systemmodel.datacollection.port.http;

import java.util.HashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;

/**
 * N2 Terminal 获取组织机构信息
 *
 * @author 张庭枫
 * 2023-07-26
 */
public class GetDataAuthInfo implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetDataAuthInfo.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
        	LOGGER.info("DCT调用接口==={}", "GetDataAuthInfo");
            List dataList= DctService.GetDataAuthInfo();
            return dataList;
        } catch (Exception e) {
        	return map.put("Error", e.toString());
        }
    }

}
