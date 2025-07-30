package moredev.datacenter.production.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import moredev.datacenter.production.service.WipKeypInfoService;
import moredev.productionctrl.productioncontrol.repairmanage.service.WipTrackingService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;



/**
 * @ClassName: ProductTraceabilityController //类名
 * @Description: 产品追溯 //描述
 * @Authour: fxy
 * @Data: 2023/4/6 16:15
 */
@RestController
@RequestMapping("/webmvc/api/production/productTraceability")
public class ProductTraceabilityController {
    @Autowired
    private WipKeypInfoService wipKeypInfoService;
    @Autowired
    private WipTrackingService wipTrackingService;

    /* 
     * @description:产品追溯--产品SN树结构
     * @param jsonObject
     * @return: java.lang.Object
     * @author: fxy 
     * @time: 2023/4/6 16:32
     */
    @PostMapping("/proSnTreeInfo")
    public Object proSnTreeInfo(@RequestBody JSONObject jsonObject){
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return wipKeypInfoService.proSnTreeInfo(jsonObject,StrKit.toString(jsonObject.get("dataAuth")));
    }
    /*
     * @description:产品追溯--产品SN信息
     * @param jsonObject
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/4/7 9:52
     */
    @PostMapping("/queryProSnMsg")
    public Object queryProSnMsg(@RequestBody JSONObject jsonObject){
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return wipTrackingService.getProSnMsg(StrKit.toString(jsonObject.get("proSn")),StrKit.toString(jsonObject.get("dataAuth")));
    }
    /*
     * @description:导出产品追溯Excel
     * @param jsonObject
     * @return: java.lang.Object
     * @author: Kira
     * @time: 2023/4/11 15:29
     */
    @PostMapping("/exportExcel")
    public Object exportExcel(@RequestParam("proSn") String proSn,@RequestParam("numberArr") String numberArr,@RequestParam("dataAuth") String dataAuth){
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return wipTrackingService.exportExcel(proSn,numberArr,dataAuth);
    }
}
 