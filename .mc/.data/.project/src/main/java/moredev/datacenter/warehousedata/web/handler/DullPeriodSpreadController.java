package moredev.datacenter.warehousedata.web.handler;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import moredev.datacenter.warehousedata.service.DullPeriodSpreadService;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @Title 呆滞周期分布显示DullPeriodSpread
 * @Description 呆滞周期分布显示
 * @ClassName DullPeriodSpread
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-6 zwn 创建类
 */
@RestController
@RequestMapping("/webmvc/api/dullPeriodSpread")
public class DullPeriodSpreadController {

    private Logger logging = LoggerFactory.getLogger(This.class);


    //	@GetMapping("/query")
    @RequestMapping(value = "/query", method = RequestMethod.POST)
    public Object queryData(HttpServletRequest request, @RequestBody Map<String, Object> map) {
        //获取默认组织机构
        String defDataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        //获取到呆滞周期对象类
        DullPeriodSpreadService dullpsService = new DullPeriodSpreadService();
        String whCode = "";
        String itemAttr = "";
        String itemCode = "";
        String itemGenre = "";
        String itemType = "";
        String dullPeriod = "";
        String dullNum = "";
        String dullRate = "";
        String dataAuth = defDataAuth;  //组织机构编码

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

        if (map.containsKey("dullPeriod")) {
            dullPeriod = StrKit.isBlankIfStr(map.get("dullPeriod")) ? "" : StrKit.toString(map.get("dullPeriod"));
        }

        if (map.containsKey("dullNum")) {
            dullNum = StrKit.isBlankIfStr(map.get("dullNum")) ? "" : StrKit.toString(map.get("dullNum"));
        }

        if (map.containsKey("dullRate")) {
            dullRate = StrKit.isBlankIfStr(map.get("dullRate")) ? "" : StrKit.toString(map.get("dullRate"));
        }

        if (map.containsKey("dataAuth")) {
            dataAuth = StrKit.isBlankIfStr(map.get("dataAuth")) ? "" : StrKit.toString(map.get("dataAuth"));
        }


        List<Map<String, Object>> dullpsList = dullpsService.censusDullPeriodSpread(whCode, itemAttr, itemCode, itemGenre, itemType, dullPeriod, dullNum, dullRate, dataAuth);

        // bug：37671，蔡仁雄，接口手动排序
        if (StrKit.isNotBlank(map.get("dullperiodSort"))) {
            dullpsList = dullpsList.stream().sorted((e1, e2) -> {
                if (StrKit.equals(map.get("dullperiodSort").toString(), "desc")) {
                    return e2.get("dullperiod").toString().compareTo(e1.get("dullperiod").toString());
                } else {
                    return e1.get("dullperiod").toString().compareTo(e2.get("dullperiod").toString());
                }
            }).collect(Collectors.toList());
        }
        if (StrKit.isNotBlank(map.get("dullnumSort"))) {
            dullpsList = dullpsList.stream().sorted((e1, e2) -> {
                if (StrKit.equals(map.get("dullnumSort").toString(), "desc")) {
                    return Double.compare(Double.parseDouble(e2.get("dullnum").toString()), Double.parseDouble(e1.get("dullnum").toString()));
                } else {
                    return Double.compare(Double.parseDouble(e1.get("dullnum").toString()), Double.parseDouble(e2.get("dullnum").toString()));
                }
            }).collect(Collectors.toList());
        }
        if (StrKit.isNotBlank(map.get("dullrateSort"))) {
            dullpsList = dullpsList.stream().sorted((e1, e2) -> {
                if (StrKit.equals(map.get("dullrateSort").toString(), "desc")) {
                    return Double.compare(Double.parseDouble(e2.get("dullnum").toString()), Double.parseDouble(e1.get("dullnum").toString()));
                } else {
                    return Double.compare(Double.parseDouble(e1.get("dullnum").toString()), Double.parseDouble(e2.get("dullnum").toString()));
                }
            }).collect(Collectors.toList());
        }
        return Result.success(dullpsList);


    }


}
