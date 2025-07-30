package moredev.productionctrl.accefixture.acceitemrecord.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.result.Result;
import moredev.productionctrl.accefixture.acceitemrecord.web.service.AcceMixingLogservice;
import moredev.productionctrl.accefixture.acceitemrecord.web.service.AcceViscosityLogservice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName:      AcceViscosityLogController
 * @Description:    辅料粘力
 * @author:         nyj
 * @date:           2023年3月28日 17:46:39
 * @param
 * @Copyright:
 */
@RestController
@RequestMapping("/webmvc/api/viscosity")
public class AcceViscosityLogController {
    private static final Logger log = LoggerFactory.getLogger(AcceViscosityLogController.class);

    @Autowired
    AcceViscosityLogservice acceViscosityLogservice;

    /**
     * 禁用保存
     * @param requestJson
     * @return
     */
    @PostMapping("/banAcceViscositySn")
    public Object banAcceViscositySn(@RequestBody(required = true) JSONObject requestJson) {
        if (requestJson == null || requestJson.getJSONArray("ids") == null ||
                requestJson.getJSONArray("ids").size() == 0) {
            return Result.fail("请求参数异常");
        }
        return acceViscosityLogservice.banAcceViscositySn(requestJson.getJSONArray("ids"));
    }

    /**
     * 解禁保存
     * @param requestJson
     * @return
     */
    @PostMapping("/releaseAcceViscositySn")
    public Object releaseAcceViscositySn(@RequestBody(required = true) JSONObject requestJson) {
        if (requestJson == null || requestJson.getJSONArray("ids") == null ||
                requestJson.getJSONArray("ids").size() == 0) {
            return Result.fail("请求参数异常");
        }
        return acceViscosityLogservice.releaseAcceViscositySn(requestJson.getJSONArray("ids"));
    }

    /**
     * 获取用户所属组织机构列表
     * @return
     */
    @GetMapping("/getUserDataAuth")
    public Object getUserDataAuth() {
        return acceViscosityLogservice.getUserDataAuth();
    }
}
