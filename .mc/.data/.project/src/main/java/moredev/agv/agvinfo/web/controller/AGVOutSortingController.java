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
import moredev.agv.agvinfo.web.service.AGVInContainerService;
import moredev.agv.agvinfo.web.service.AGVLineItemService;
import moredev.agv.agvinfo.web.service.AGVOutSortingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AGV分拣出库
 */
@RestController
@RequestMapping("/webmvc/api/agv/outsorting")
public class AGVOutSortingController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AGVOutSortingController.class);

    @Autowired
    AGVOutSortingService agvOutSortingService;

    /**
     * 获取物料信息
     * @param jsonObject
     * @return
     */
    @PostMapping("/getItemListInfo")
    @ResponseBody
    public Response getItemListInfo(@RequestBody JSONObject jsonObject) {
        String workstationId = jsonObject.getString("workstationId");
        String outDocId = jsonObject.getString("outDocId");
        String itemCodeId = jsonObject.getString("itemCodeId");
        if (StrKit.isBlank(workstationId)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("区域ID为空", "default_module"));
        }
        try {
            return agvOutSortingService.getItemListInfo(workstationId, outDocId, itemCodeId);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error(e.getMessage());
            return Result.fail(ServiceFacade.getMessageSource().getProText("获取失败", "default_module"));
        }
    }

    /**
     * 分拣
     * @param jsonObject
     * @return
     */
    @PostMapping("/dosorting")
    @ResponseBody
    public Response doSorting(@RequestBody JSONObject jsonObject) {
        try {
            String workstationId = jsonObject.getString("workstationId");
            boolean isOrigin = jsonObject.getString("isOrigin") == "false" ? false : true;
            boolean isPrint = jsonObject.getString("isPrint") == "false" ? false : true;
            JSONArray itemInfoList = jsonObject.getJSONArray("itemInfoList");
            int printNum = jsonObject.getInteger("printNum");
            if (StrKit.isBlank(workstationId)) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("区域ID为空", "default_module"));
            }
            if (itemInfoList == null || itemInfoList.isEmpty()) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("物料信息为空", "default_module"));
            }
            return agvOutSortingService.doSorting(workstationId, isOrigin, isPrint, printNum, itemInfoList);
        } catch (ExtApiException ex) {
            LOGGER.error(ex.getMessage());
            return Result.fail(ex.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error(e.getMessage());
            return Result.fail(ServiceFacade.getMessageSource().getProText("参数异常", "default_module"));
        }
    }
}
