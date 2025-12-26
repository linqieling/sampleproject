package moredev.qmsinfo.faimodule.web.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import moredev.qmsinfo.faimodule.web.service.FAIservice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @ClassName:      FAIController
 * @Description:    首件检验
 * @author:         nyj
 * @date:           2023年3月3日 17:46:39
 * @param
 * @Copyright:
 */
@RestController
@RequestMapping("/webmvc/api/FAIInfo")
public class FAIController {
    private static final Logger log = LoggerFactory.getLogger(FAIController.class);

    @Autowired
    FAIservice fAIservice;

    /**
     * 获取生产阶别
     * @param areaId
     * @return
     */
    @PostMapping("/getStepCode")
    public Object getStepCode(@RequestParam(name = "areaId", required = true) String areaId) {
        return fAIservice.getStepCode(areaId);
    }

    /**
     * 获取方案信息
     * @Editer: YJH | 2023/12/12 | 根据业务要求，传入的dataAuth应该是当前数据项的组织机构
     * @Description：为了代码的复用性，原代码可能有其他地方可能会引用，对dataAuth进行判断，如果为空，就用用户登录的组织机构
     * @param schemeId
     * @param itemCodeId
     * @return
     */
    @PostMapping("/getSchemeInfo")
    public Object getSchemeInfo(@RequestParam(name = "schemeId", required = true) String schemeId,
                                @RequestParam(name = "itemCodeId", required = true) String itemCodeId,
                                @RequestParam(name = "dataAuth", required = false) String dataAuth) {
        return fAIservice.getSchemeInfo(schemeId, itemCodeId, dataAuth);
    }

    /**
     * 获取产品SN检验项目
     * @Editer: YJH | 2023/12/12 | 根据业务要求，传入的dataAuth应该是当前数据项的组织机构
     * @Description：为了代码的复用性，原代码可能有其他地方可能会引用，对dataAuth进行判断，如果为空，就用用户登录的组织机构
     * @param proSn
     * @param itemCodeId
     * @param moNumber
     * @param detailFlag
     * @param qcGroup
     * @param dataId
     * @param dataAuth
     * @return
     */
    @PostMapping("/getFAITestItem")
    public Object getFAITestItem(@RequestParam(name = "proSn", required = true) String proSn,
                                 @RequestParam(name = "itemCodeId", required = true) String itemCodeId,
                                 @RequestParam(name = "moNumber", required = true) String moNumber,
                                 @RequestParam(name = "detailFlag", required = false) String detailFlag,
                                 @RequestParam(name = "qcGroup", required = true) String qcGroup,
                                 @RequestParam(name = "dataId", required = true) String dataId,
                                 @RequestParam(name = "dataAuth", required = false) String dataAuth,
                                 @RequestParam(name = "testType", required = false) String testType
                                 ) {
        return fAIservice.getFAITestItem(proSn, itemCodeId, moNumber, detailFlag, qcGroup, dataId, dataAuth,testType);
    }
    
    

    /**
     * 检验完成-保存
     * @param dataId
     * @return
     */
    @PostMapping("/editFAICheckInspection")
    public Object editFAICheckInspection(@RequestParam(name = "dataId", required = true) String dataId) {
        log.error("dataId==="+dataId);
        return fAIservice.editFAICheckInspection(dataId);
    }

    /**
     * 获取抽检产品信息
     * @param dataId
     * @return
     */
    @PostMapping("/getFAITestProInfo")
    public Object getFAITestProInfo(@RequestParam(name = "dataId", required = true) String dataId) {
        return fAIservice.getFAITestProInfo(dataId);
    }

    /**
     * 检验保存
     * @param dataId
     * @param testResult
     * @param proSn
     * @param jsonObject
     * @return
     */
    @PostMapping("/examineProFAIInspection")
    public Object examineProFAIInspection(
                                          @RequestParam(name = "dataId", required = true) String dataId,
                                          @RequestParam(name = "testResult", required = true) String testResult,
                                          @RequestParam(name = "proSn", required = true) String proSn,
                                          @RequestBody JSONObject jsonObject) {
        JSONArray subInfo = jsonObject.getJSONArray("subInfo");
        if (subInfo.size() > 0) {
            return fAIservice.examineProFAIInspection(dataId, testResult, proSn, subInfo);
        } else {
            MessageSource messageSource = ServiceFacade.getMessageSource();
            return Result.fail(messageSource.getProText("检验项目不能为空", "default_module"));
        }

    }

    /**
     * 获取检验单状态
     * @param dataId
     * @return
     */
    @PostMapping("/getFAIExmaineStatus")
    public Object getFAIExmaineStatus(@RequestParam(name = "dataId", required = true) String dataId) {
        return fAIservice.getFAIExmaineStatus(dataId);
    }

    /**
     * 获取产品检验信息
     * @param dataId
     * @param proSn
     * @return
     */
    @PostMapping("/getFAIProTestInfo")
    public Object getFAIProTestInfo(@RequestParam(name = "dataId", required = true) String dataId,
                                    @RequestParam(name = "proSn", required = true) String proSn) {
        return fAIservice.getFAIProTestInfo(dataId, proSn);
    }

    /**
     * 审核
     * @param dataId
     * @param schemeId
     * @param itemCodeId
     * @param flag
     * @return
     */
    @PostMapping("/verifyFAIInspection")
    public Object verifyFAIInspection(@RequestParam(name = "dataId", required = true) String dataId,
                                    @RequestParam(name = "schemeId", required = true) String schemeId,
                                    @RequestParam(name = "itemCodeId", required = true) String itemCodeId,
                                    @RequestParam(name = "flag", required = true) String flag) {
        return fAIservice.verifyFAIInspection(dataId, schemeId, itemCodeId, flag);
    }
    
    /**
     * 获取方案信息
     * @param schemeId 
     * @param itemCodeId
     * @return
     */
	@RequestMapping(value = "/savePictureAndFile", method = RequestMethod.POST)
	@ResponseBody
    public Object savePictureAndFile(@RequestBody Map<String, Object> map) {

        return fAIservice.savePictureAndFile(map);
    }

    /**
     * 根据条件获取方案信息
     *
     * @param itemCodeId  物料ID
     * @param productSide 生产面别
     * @param qcGroup     抽检工序
     * @param productStep 生产阶别
     * @return 方案信息
     */ 
    @PostMapping("/getSchemeInfoByCondition")
    public Object getSchemeInfoByCondition(@RequestParam(name = "itemCodeId") String itemCodeId,
                                           @RequestParam(name = "productSide") String productSide,
                                           @RequestParam(name = "qcGroup") String qcGroup,
                                           @RequestParam(name = "productStep") String productStep) {
        return fAIservice.getSchemeInfoByCondition(itemCodeId, productSide, qcGroup, productStep);

    }
}
