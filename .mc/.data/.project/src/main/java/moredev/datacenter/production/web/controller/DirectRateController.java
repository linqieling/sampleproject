package moredev.datacenter.production.web.controller;

import com.more.fw.api.result.Result;
import moredev.datacenter.production.service.DirectRateSerivce;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @ClassName GetDirectRateController
 * @Description TODO
 * @Author mkc
 * @Date 2024/4/16 9:58
 */
@RestController
@RequestMapping("/webmvc/api/datacenter/directRate")
public class DirectRateController {
    @Autowired
    private DirectRateSerivce directRateSerivce;

    @PostMapping("/getDirectRateData")
    @ResponseBody
    public Result<Map<String, Object>> getDirectRateData(@RequestBody Map<String, Object> requestMap) {
        Map<String, Object> map = directRateSerivce.getDirectRateData(requestMap);
        return Result.success("success", map);
    }
}
