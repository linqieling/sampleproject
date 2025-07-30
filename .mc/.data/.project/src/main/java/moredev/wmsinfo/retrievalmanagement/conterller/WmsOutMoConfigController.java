package moredev.wmsinfo.retrievalmanagement.conterller;

import java.util.Map;

import moredev.wmsinfo.retrievalmanagement.service.WmsOutMoConfigService;
import moredev.wmsinfo.retrievalmanagement.service.impl.WmsOutMoConfigServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.common.tools.StrKit;
import com.more.fw.api.result.Result;
import moredev.wmsinfo.retrievalmanagement.service.ProductionPeriodService;
/**
 * @ClassName  JIT备料配置
 * @Description: ...TODO
 * @version v1.0
 * @author lwj
 * @date 2023年6月28日
 */

@RestController
@RequestMapping("/webmvc/api/wmsOutConfig")
public class WmsOutMoConfigController {

    private WmsOutMoConfigService wmsOutMoConfigService=new WmsOutMoConfigServiceImpl();
    /*
    修改JIT备料配置
  */
    @PostMapping("/editWmsOutConfig")
    @ResponseBody 
    public Object editWmsOutConfig(@RequestBody Map map) {

        Map<String, Object> resMap = wmsOutMoConfigService.editWmsOutConfig(map);
        String code=StrKit.toString(resMap.get("code"));
        return "200".equals(code)?Result.success(resMap.get("msg")):Result.fail((String.valueOf(resMap.get("msg"))));
    }




}
