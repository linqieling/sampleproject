
package moredev.systemmodel.datacollection.port.http;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * N2 Terminal 获取操作员信息
 *
 * @author 张庭枫
 * 2023-07-24
 */
public class GetUserInfo implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetUserInfo.class);
 
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
       // try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetUserInfo", paramMap);
            String workStation = paramMap.get("workstation")[0];
            String userCode = paramMap.get("usercode")[0];
            LOGGER.info("DCT调用接口GetUserInfo 2");
            HttpServletRequest request = context.getRequest();
        	String url = request.getScheme() + "://" + request.getServerName() +":" + request.getServerPort() + "/admin/res/";
            List<Map<String, Object>> dataList = DctService.GetUserInfo(workStation, userCode, url);
            return dataList;
        //} catch (Exception e) {
        //    map.put("Error", e.toString());
        //    return map;
       // }
    }

}
