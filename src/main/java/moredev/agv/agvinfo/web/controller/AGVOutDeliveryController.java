package moredev.agv.agvinfo.web.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.web.service.AGVLineItemService;
import moredev.agv.agvinfo.web.service.AGVOutDeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/webmvc/api/agv/outdelivery")
public class AGVOutDeliveryController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVOutDeliveryController.class);
    @Autowired
    AGVOutDeliveryService agvOutDeliveryService;

    /**
     * AGV出库配送获取物料明细
     * @param jsonObject
     * @return
     */
    @PostMapping("/getItemDetails")
    @ResponseBody
    public Response getItemDetails(@RequestBody JSONObject jsonObject) {
        String docNo = jsonObject.getString("docNo");
        String dataAuth = jsonObject.getString("dataAuth");
        String itemCodeId = jsonObject.getString("itemCodeId");
        if (dataAuth == null || dataAuth.isEmpty() || docNo == null || docNo.isEmpty() || itemCodeId == null || itemCodeId.isEmpty()) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("组织机构或出库单号或物料ID为空", "default_module"));
        }
        try {
            return agvOutDeliveryService.getItemDetails(docNo, itemCodeId, dataAuth);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error(e.getMessage());
            return Result.fail(ServiceFacade.getMessageSource().getProText("获取失败", "default_module"));
        }
    }
}
