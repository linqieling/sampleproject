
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
 * N2 Terminal获取语种类型
 *
 * @author 张庭枫
 * 2023-07-26
 */
public class GetLanguageType implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetLanguageType.class);
	
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
        	LOGGER.info("DCT调用接口==={}", "GetLanguage");
            List<Map<String, Object>> languageList = DctService.GetLanguageType();
            return languageList;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
