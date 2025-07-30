package moredev.mesinfo.productionplan.productiontasks.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import moredev.mesinfo.productionplan.productiontasks.model.entity.CoMaterialOnline;
import moredev.mesinfo.productionplan.productiontasks.service.MaterialOnlineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


/**
 * @ClassName: MaterialOnlineController //类名
 * @Description: 制令单在线料站表 //描述
 * @Authour: fxy
 * @Data: 2023/3/30 16:16
 */
@RestController
@RequestMapping("/webmvc/api/materialOnline")
public class MaterialOnlineController {
    @Autowired
    private MaterialOnlineService materialOnlineService;
    /* 
     * @description:获取在线料表子表数据
     * @param dataId
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/30 16:44
     */
    @PostMapping("/getItemReplaceForMainId")
    public Object getItemReplaceForMainId(@RequestParam String dataId){
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return materialOnlineService.getItemReplaceForMainId(dataId,userPrincipal.getDataAuth());
    }
    /*
     * @description:新增在线物料变更记录
     * @param map
     * @return: java.lang.Object
     * @author: Kira
     * @time: 2023/4/4 14:56
     */
    @PostMapping("/addMaterialChangeLog")
    public Object addMaterialChangeLog(@RequestBody Map map){
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return materialOnlineService.addMaterialChangeLog(map,userPrincipal.getDataAuth());
    }
}
