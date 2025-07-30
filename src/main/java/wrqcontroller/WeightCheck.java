package wrqcontroller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
 
@RestController
@RequestMapping("webmvc/api/weight")
    public class WeightCheck extends wrqbase{
        private static final Logger LOGGER = LoggerFactory.getLogger(WeightCheck.class);
    @PostMapping("/check")
    public WeightResponse checkWeight(@RequestBody WeightRequest weightRequest) {
        // 打印日志
        LOGGER.info("------------------------重量判断开始--------------------------------------");
  
        String modelCode = weightRequest.getmodelCode();
        LOGGER.info("获取重量下限和上限，产品料号: {}", modelCode);

        Map<String, Object> map = new HashMap<>();
        map.put("ITEM_CODE", modelCode);
        String weightLowerStr = getGOD("T_CO_ITEM", map, "MIN_WEIGHT");
        String weightUpperStr = getGOD("T_CO_ITEM", map, "MAX_WEIGHT");

        // 将字符串转换为 BigDecimal
        BigDecimal weightLower = new BigDecimal(weightLowerStr);
        BigDecimal weightUpper = new BigDecimal(weightUpperStr);
        LOGGER.info("产品料号: {}，重量下限为{}，重量上限为", modelCode,weightLower,weightUpper);

        WeightResponse weightResponse = new WeightResponse();
        weightResponse.setWeightLower(weightLower); // 示例重量下限
        weightResponse.setWeightUpper(weightUpper); // 示例重量上限

        return weightResponse;

    }




}


