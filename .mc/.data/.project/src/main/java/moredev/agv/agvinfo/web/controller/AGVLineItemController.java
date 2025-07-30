package moredev.agv.agvinfo.web.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.web.service.*;
import moredev.common.cls.commonmode.PagingUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@RestController
@RequestMapping("/webmvc/api/agv/lineitem")
public class AGVLineItemController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVLineItemController.class);
    @Autowired
    AGVLineItemService agvLineItemService;

    /**
     * 批量删除线体物料分类
     * @param jsonObject
     * @return
     */
    @PostMapping("/batchDel")
    @ResponseBody
    public Response batchDel(@RequestBody JSONObject jsonObject) {
        JSONArray ids = jsonObject.getJSONArray("ids");
        if (ids == null || ids.isEmpty()) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("未获取到ID", "default_module"));
        }
        try {
            return agvLineItemService.batchDel(ids);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error(e.getMessage());
            return Result.fail(ServiceFacade.getMessageSource().getProText("获取失败", "default_module"));
        }
    }

    @PostMapping("/test")
    @ResponseBody
    public Object test(@RequestBody JSONObject jsonObject) {
        Map<String,Object> paramMap = JsonKit.jsonToMap(jsonObject.toString(), String.class, Object.class);
        AGVInContainerService agvInDeliveryService = new AGVInContainerService();
        Object originSn = paramMap.get("originSn");
        List<String> snList = (ArrayList)paramMap.get("snList");
        if (StrKit.isNotBlank(originSn)) {
            String s = String.valueOf(originSn);
            Map<String, Object> resMap = agvInDeliveryService.inDelivery(s, snList, "");
            if(ResponseCode.SERVER_ERROR.getCode().equals(resMap.get("code"))) {
                resMap.put("msg", resMap.get("msg"));
            }
            return resMap;
        } else {
            return Result.fail("AGV入库配送参数异常:originSn");
        }
    }
}
