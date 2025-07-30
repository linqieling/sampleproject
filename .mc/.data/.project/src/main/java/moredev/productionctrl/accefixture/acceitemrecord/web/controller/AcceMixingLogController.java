package moredev.productionctrl.accefixture.acceitemrecord.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.result.Result;
import moredev.mesinfo.subsidiaryrewarming.web.service.AcceThawingLogservice;
import moredev.productionctrl.accefixture.acceitemrecord.web.service.AcceMixingLogservice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName:      AcceMixingLogController
 * @Description:    辅料搅拌
 * @author:         nyj
 * @date:           2023年3月27日 17:46:39
 * @param
 * @Copyright:
 */
@RestController
@RequestMapping("/webmvc/api/mixing")
public class AcceMixingLogController {
    private static final Logger log = LoggerFactory.getLogger(AcceMixingLogController.class);

    @Autowired
    AcceMixingLogservice fAIservice;

    /**
     * 放行保存
     * @param requestJson
     * @return
     */
    @PostMapping("/savePassMixing")
    public Object savePassMixing(@RequestBody(required = true) JSONObject requestJson) {
        if (requestJson == null || requestJson.getJSONArray("itemIds") == null ||
                requestJson.getJSONArray("itemIds").size() == 0 || requestJson.getString("memo") == null) {
            return Result.fail("请求参数异常");
        }
        return fAIservice.savePassMixing("Y", requestJson.getJSONArray("itemIds"), requestJson.getString("memo"));
    }
}
