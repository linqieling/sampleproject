package moredev.datacenter.production.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.result.Result;
import moredev.datacenter.production.service.ProductRealTimeInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName:      ProductRealTimeInfoController
 * @Description:    生产实时信息
 * @author:         nyj
 * @date:           2023年4月3日 09:45:51
 * @param
 * @Copyright:
 */
@RestController
@RequestMapping("/webmvc/api/production/productRealTimeInfo")
public class ProductRealTimeInfoController {
	
    private static final Logger log = LoggerFactory.getLogger(ProductRealTimeInfoController.class);

    @Autowired
    ProductRealTimeInfoService productRealTimeInfoService;

    /**
     * 根据制令单获取工序
     * @param requestJson
     * @return
     */
    @PostMapping("/queryGroupQty")
    public Object queryGroupQty(@RequestBody(required = true) JSONObject requestJson) {
        if (requestJson == null || requestJson.getString("moNumber") == null ||
                requestJson.getString("queryFlag") == null || requestJson.getString("querySn") == null) {
            return Result.fail("请求参数异常");
        }
        // ZTF_TODO:2023/9/7 增加dataAuth入参
        return productRealTimeInfoService.queryGroupQty(requestJson.getString("moNumber"),
                requestJson.getString("queryFlag"), requestJson.getString("querySn"),
                requestJson.getString("dataAuth"),requestJson.getString("areaName"));
    }

    /**
     * 生产实时信息 根据制令单、工序、工序顺序或者产品信息
     * @param requestJson
     * @return
     */
//    @PostMapping("/queryTracking")
//    public Object queryTracking(@RequestBody(required = true) JSONObject requestJson) {
//        if (requestJson == null || requestJson.getString("moNumber") == null ||
//                requestJson.getString("groupCode") == null || requestJson.getString("groupSeq") == null ||
//                requestJson.getString("querySn") == null ) {
//            return Result.fail("请求参数异常");
//        }
//        return productRealTimeInfoService.queryTracking(requestJson.getString("moNumber"),
//                requestJson.getString("groupCode"), requestJson.getString("groupSeq"),
//                requestJson.getString("querySn"));
//    }
}
