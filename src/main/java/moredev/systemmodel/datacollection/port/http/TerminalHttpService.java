
package moredev.systemmodel.datacollection.port.http;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.sdk.ServiceFacade;

/**
 *
 * N2 Terminal数据接口
 * @author 张庭枫
 * 2023-07-19
 */
public class TerminalHttpService implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(TerminalHttpService.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		HashMap<String, Object> map = new HashMap<>();
        try {
        	Map<String, String[]> paramMap = context.getParamMap();
        	LOGGER.info("DCT调用接口==={}, 入参==={}", "TerminalHttpService", paramMap);
            String sql = paramMap.get("sql")[0];
            LOGGER.info("=======本次输入的sql语句:{}========", sql);
            List<Map<String, Object>> maps = ServiceFacade.getDaoSupport().queryForMapList(sql);
//            List<Map<String, Object>> collect = maps.stream().peek(MapKit::toCamelCaseMap).collect(Collectors.toList());
//            return collect;
            return maps;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
	}

}
