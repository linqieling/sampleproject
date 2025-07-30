package moredev.mesinfo.subsidiaryrewarming.web.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import moredev.mesinfo.subsidiaryrewarming.web.service.AcceThawingLogservice;
import moredev.qmsinfo.faimodule.web.service.FAIservice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName:      FAIController
 * @Description:    辅料回温
 * @author:         nyj
 * @date:           2023年3月3日 17:46:39
 * @param
 * @Copyright:
 */
@RestController
@RequestMapping("/webmvc/api/thawing")
public class AcceThawingLogController {
    private static final Logger log = LoggerFactory.getLogger(AcceThawingLogController.class);

    @Autowired
    AcceThawingLogservice fAIservice;

    /**
     * 获取辅料库存信息
     * @param requestJson
     * @return
     */
    @PostMapping("/getPassThawing")
    public Object getPassThawing(@RequestBody(required = true) JSONObject requestJson) {
        if (requestJson == null || requestJson.getJSONArray("itemIds") == null ||
                requestJson.getJSONArray("itemIds").size() == 0 ) {
            return Result.fail("请求参数异常");
        }
        return fAIservice.getPassThawing(requestJson.getJSONArray("itemIds"));
    }

    /**
     * 获取辅料库存信息-详情
     * @param id
     * @return
     */
    @PostMapping("/getStockInfo")
    public Object getStockInfo(@RequestParam(name="id", required = true) String id) {
        return fAIservice.getStockInfo(id);
    }

    /**
     * 放行保存
     * @param requestJson
     * @return
     */
    @PostMapping("/savePassThawing")
    public Object savePassThawing(@RequestBody(required = true) JSONObject requestJson) {
        if (requestJson == null || requestJson.getJSONArray("itemIds") == null ||
                requestJson.getJSONArray("itemIds").size() == 0 || requestJson.getString("memo") == null) {
            return Result.fail("请求参数异常");
        }
        return fAIservice.savePassThawing("Y", requestJson.getJSONArray("itemIds"), requestJson.getString("memo"));
    }
}
