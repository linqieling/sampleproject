package moredev.datacenter.warehousedata.web.handler;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import moredev.datacenter.warehousedata.service.StockAgeInfoService;
import moredev.datacenter.warehousedata.web.vo.StockAgeInfoVo;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Title 库龄分析报表
 * @Description 库龄分析报表类
 * @ClassName StockAgeInfoService
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-7 zwn 创建类
 */
@RestController
@RequestMapping("/webmvc/api/stockAgeInfo")
public class StockAgeInfoController {


    /**
     * 根据条件查询 库龄分析结果
     *
     * @param map
     * @return
     */
    @PostMapping("/query")
    public Object queryInfo(@RequestBody Map<String, Object> map) {

        StockAgeInfoService stockagServoce = new StockAgeInfoService();
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String defDataAuth = userPrincipal.getDataAuth();

        String whCode = "";
        String itemAttr = "";
        String itemCode = "";
        String itemGenre = "";
        String itemType = "";
        String[] instockTime = null;
        String dataAuth = defDataAuth;
        try {


            if (map.containsKey("whCode")) {
                whCode = StrKit.isBlankIfStr(map.get("whCode")) ? "" : StrKit.toString(map.get("whCode"));
            }

            if (map.containsKey("itemAttr")) {
                itemAttr = StrKit.isBlankIfStr(map.get("itemAttr")) ? "" : StrKit.toString(map.get("itemAttr"));
            }

            if (map.containsKey("itemCode")) {
                itemCode = StrKit.isBlankIfStr(map.get("itemCode")) ? "" : StrKit.toString(map.get("itemCode"));
            }

            if (map.containsKey("itemGenre")) {
                itemGenre = StrKit.isBlankIfStr(map.get("itemGenre")) ? "" : StrKit.toString(map.get("itemGenre"));
            }

            if (map.containsKey("itemType")) {
                itemType = StrKit.isBlankIfStr(map.get("itemType")) ? "" : StrKit.toString(map.get("itemType"));
            }
            if (map.containsKey("instockTime")) {
                String instock = StrKit.toString(map.get("instockTime"));
                if (!StrKit.isBlankIfStr(map.get("instockTime"))) {
                    instockTime = StrKit.toString(map.get("instockTime")).replace("{", "").replace("}", "").split(",");
                }
            }

            if (map.containsKey("dataAuth")) {
                dataAuth = StrKit.isBlankIfStr(map.get("dataAuth")) ? "" : StrKit.toString(map.get("dataAuth"));
            }

            List<StockAgeInfoVo> censusStockAgeInfo = stockagServoce.censusStockAgeInfo(whCode, itemAttr, itemCode, itemGenre, itemType, instockTime, dataAuth);

            // bug：37671，蔡仁雄，接口手动排序
            if (StrKit.isNotBlank(map.get("libraryagePeriodSort"))) {
                censusStockAgeInfo.sort(Comparator.comparing(StockAgeInfoVo::getMonthCount, StrKit.equals(map.get("libraryagePeriodSort").toString(), "desc") ? Comparator.reverseOrder() : Comparator.naturalOrder()));
            }
            if (StrKit.isNotBlank(map.get("libraryageNumSort"))) {
                censusStockAgeInfo = censusStockAgeInfo.stream().sorted((e1, e2) -> {
                    if (StrKit.equals(map.get("libraryageNumSort").toString(), "desc")) {
                        return Double.compare(Double.parseDouble(e2.getItemQty()), Double.parseDouble(e1.getItemQty()));
                    } else {
                        return Double.compare(Double.parseDouble(e1.getItemQty()), Double.parseDouble(e2.getItemQty()));
                    }
                }).collect(Collectors.toList());
            }
            if (StrKit.isNotBlank(map.get("libraryageRateSort"))) {
                censusStockAgeInfo = censusStockAgeInfo.stream().sorted((e1, e2) -> {
                    if (StrKit.equals(map.get("libraryageRateSort").toString(), "desc")) {
                        return Double.compare(Double.parseDouble(e2.getItemQty()), Double.parseDouble(e1.getItemQty()));
                    } else {
                        return Double.compare(Double.parseDouble(e1.getItemQty()), Double.parseDouble(e2.getItemQty()));
                    }
                }).collect(Collectors.toList());
            }

            return Result.success(censusStockAgeInfo);
        } catch (Exception e) {
            return Result.fail("666", e.toString());
        }
    }


}
 