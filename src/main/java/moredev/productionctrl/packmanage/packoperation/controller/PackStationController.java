package moredev.productionctrl.packmanage.packoperation.controller;

import moredev.productionctrl.packmanage.packoperation.dao.PackStationDao;
import moredev.productionctrl.packmanage.packoperation.service.PackStationService;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

import javax.annotation.Resource;

/**
 *
 * @ClassName: PackStationController
 * @Description: 产品包装接口
 * @author suhang
 * @date 2025-12-25 11:44:45
 */
@RestController
@RequestMapping("/webmvc/api/pack/packstation")
public class PackStationController {

    @Resource
    private PackStationService packStationService;

    /**
     * @Description: 包装逻辑校验并过站
     * @param map
     * @return
     * @return Object
     * @version v1.0
     * @author suhang
     * @date 202512月25日
     */
    @PostMapping("/savePack")
    @ResponseBody
    public Object getPackWorkParentSn(@RequestBody Map<String, Object> map) {
        return packStationService.savePack(map);
    }
}
