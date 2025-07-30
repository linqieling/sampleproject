
package moredev.pdainfo.commonmode.port.http;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import moredev.systemmodel.datacollection.port.http.DctService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自动更新
 *
 * @author 张庭枫
 * 2023-08-01
 */
public class DmpAutoUpdate implements IHttpService<Object> {

    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            String type = paramMap.get("type")[0];
            List<Map<String, Object>> list = DctService.getAppAutoUpdateVersion(type);
            return list;
        } catch (Exception e) {
//            return new Object[0];
        	map.put("Error", e.toString());
        	return map;
        }
    }
}
