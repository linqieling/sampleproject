
package moredev.systemmodel.datacollection.port.http;

import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * N2 Terminal 根据工作中心获取制令单和负责人
 *
 * @author 张庭枫
 * 2023-07-21
 */
public class GetMoAndEmpByWorkstation implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetMoAndEmpByWorkstation.class);
  
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> map = new HashMap<>();
        try {
            String requestPostData = context.getRequestPostData();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetMoAndEmpByWorkstation", requestPostData);
            JSONObject jsonObject = new JSONObject(requestPostData);
            String workStation = (String) jsonObject.get("workstation");
            String dataAuth = (String) jsonObject.get("dataAuth");
            Map<String, Object> workMap = DctService.selGroupCode(workStation);
            Map<String, Object> resMap = new HashMap<>();
            resMap.put("MONUMBER", "");
            resMap.put("EMP", "");
            // 获取在线制令单的数据
            Map<String, Object> moMap = DctService.getOnlineMo(StrKit.toString(workMap.get("ID")),
                    StrKit.toString(workMap.get("DATA_AUTH")));
            if (null != moMap && moMap.size() > 0) {
                resMap.put("MONUMBER", moMap.get("MO_NUMBER"));
            }
            // 班别
            List<Map<String, Object>> workList = DctService.getworkClassByAreaSN(
                    StrKit.toString(workMap.get("PARENT_SN")), StrKit.toString(workMap.get("DATA_AUTH")));
            String calwGroup = "";
            if (workList != null && workList.size() > 0) {
                calwGroup = workList.get(0).get("WORK_CLASS").toString();
            }
            // 负责人信息
            Map<String, Object> empMap = DctService.selMainEmp(StrKit.toString(workMap.get("PARENT_SN")),
                    StrKit.toString(workMap.get("DATA_AUTH")), calwGroup);
            if (null != empMap && empMap.size() > 0) {
                resMap.put("EMP", empMap.get("MAIN_EMP"));
            }
            List<Map<String, Object>> list = new ArrayList<>();
            list.add(resMap);
            return list;
        } catch (Exception e) {
            map.put("Error", e.toString());
            return map;
        }
    }

}
