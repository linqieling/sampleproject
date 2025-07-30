package moredev.agv.agvinfo.web.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.web.service.AGVFZDeliveryService;
import moredev.agv.agvinfo.web.service.AGVOutSortingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 生产领料FZ类物料调度
 */
@RestController
@RequestMapping("/webmvc/api/agv/fzdelivery")
public class AGVFZDeliveryController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVFZDeliveryController.class);

    @Autowired
    AGVFZDeliveryService agvfzDeliveryService;

    /**
     * 人工叫料修改顺序
     * @param jsonObject
     * @return
     */
    @PostMapping("/manualForItem")
    @ResponseBody
    public Response manualForItem(@RequestBody JSONObject jsonObject) {
        String areaId = jsonObject.getString("areaId");
        String moNumberId = jsonObject.getString("moNumberId");
        JSONArray itemCodeIds = jsonObject.getJSONArray("itemCodeId");
        if (StrKit.isBlank(areaId)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("参数异常", "default_module"));
        }
        try {
            return agvfzDeliveryService.manualForItem(areaId, moNumberId, itemCodeIds);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error(e.getMessage());
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 人工补料
     * @param jsonObject
     * @return
     */
    @PostMapping("/manualSupplement")
    @ResponseBody
    public Response manualSupplement(@RequestBody JSONObject jsonObject) {
        JSONArray itemList = jsonObject.getJSONArray("itemList");
        String itemType = jsonObject.getString("itemType");
        if (itemList == null || itemList.isEmpty() || !StrKit.isNotBlank(itemType)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("参数异常", "default_module"));
        }
        try {
            return agvfzDeliveryService.manualSupplement(itemType, itemList);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error(e.getMessage());
            return Result.fail(e.getMessage());
        }
    }
}
