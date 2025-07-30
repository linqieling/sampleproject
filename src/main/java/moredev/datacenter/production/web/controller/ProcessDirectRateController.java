package moredev.datacenter.production.web.controller;

import com.more.fw.api.result.Result;
import moredev.datacenter.production.service.ProcessDirectRateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @ClassName ProcessDirectRateController
 * @Description TODO
 * @Author mkc
 * @Date 2024/4/17 10:04
 */
@RestController
@RequestMapping("/webmvc/api/datacenter/processDirectRate")
public class ProcessDirectRateController {

    @Autowired
    private ProcessDirectRateService processDirectRateService;

    @PostMapping("/getProcessDirectRate")
    @ResponseBody
    public Result<Map<String, Object>> getProcessDirectRate(@RequestBody Map<String, Object> requestMap) {
        Map<String, Object> map = processDirectRateService.getProcessDirectRate(requestMap);
        return Result.success("success", map);
    }
}
