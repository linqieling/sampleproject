package moredev.productionctrl.accefixture.acceitemrecord.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.accefixture.acceitemrecord.web.service.AcceScrapLogservice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName:      AcceMixingLogController
 * @Description:    辅料报废
 * @author:         nyj
 * @date:           2023年3月27日 17:46:39
 * @param
 * @Copyright:
 */
@RestController
@RequestMapping("/webmvc/api/scrap")
public class AcceScrapLogController {
    private static final Logger log = LoggerFactory.getLogger(AcceScrapLogController.class);

    @Autowired
    AcceScrapLogservice acceScrapLogservice;

    /**
     * 根据SN获取信息
     * @param requestJson
     * @return
     */
    @PostMapping("/getInfoBySN")
    public Object getInfoBySN(@RequestBody(required = true) JSONObject requestJson) {
        if (requestJson == null || StrKit.isBlank(requestJson.getString("itemSn"))) {
            return Result.fail("请求参数异常");
        }
        return acceScrapLogservice.getInfoBySN(requestJson.getString("itemSn"));
    }
}
