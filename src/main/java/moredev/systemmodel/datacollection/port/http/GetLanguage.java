
package moredev.systemmodel.datacollection.port.http;

import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.http.IHttpServiceContext;

import java.util.Map;

/**
 * N2 Termianl 多语言
 *
 * @author 张庭枫
 * 2023-07-21
 */
public class GetLanguage implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetLanguage.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetLanguage", paramMap);
            String type = paramMap.get("lanType")[0];
            return DctService.GetLanguage(type);
        } catch (Exception e) {
            return new Object[0];
        }
    }

}
