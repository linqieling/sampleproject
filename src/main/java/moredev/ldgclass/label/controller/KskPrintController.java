package moredev.ldgclass.label.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import moredev.ldgclass.label.dao.KskPrintDao;
import moredev.huayang.gatherinfo.web.controller.HuayangPrintController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author 李帝光
 * @date 2025-11-19
 */
@RestController
@RequestMapping("/webmvc/api/print")
public class KskPrintController {
    private static final Logger LOGGER = LoggerFactory.getLogger(HuayangPrintController.class);
    @Autowired
    private KskPrintDao KskPrintDao;

     /**
     *  KSK打印
     * @return
     */
    @PostMapping("/ksk")
    @ResponseBody
    public Object kskPrint(@RequestBody Map<String, Object> map) throws Exception  {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> resMap = KskPrintDao.saveKskPrint(userPrincipal, map);
        return Result.success(resMap);
    }

     /**
     *  KSK扫描出库,ksk绑定翼连条码
     * @return
     */
    @PostMapping("/kskToFlSn")
    @ResponseBody
    public Object kskToFlSn(@RequestBody Map<String, Object> map) throws Exception  {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> resMap = KskPrintDao.saveKskToFlSn(userPrincipal, map);
        return Result.success(resMap);
    }

    /**
     *  KSK子箱打印
     * @return
     */
    @PostMapping("/kskChild")
    @ResponseBody
    public Object kskChildPrint(@RequestBody Map<String, Object> map) throws Exception  {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> resMap = KskPrintDao.saveKskChild(userPrincipal, map);
        return Result.success(resMap);
    }

     /**
     *  KSK打印删除
     * @return
     */
    @PostMapping("/kskDel")
    @ResponseBody
    public Object kskDelPrint(@RequestBody Map<String, Object> map) throws Exception  {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> resMap = KskPrintDao.delKskPrint(userPrincipal, map);
        return Result.success(resMap);
    }

     /**
     *  连接器打印
     * @return
     */
    @PostMapping("/ljq")
    @ResponseBody
    public Object ljqPrint(@RequestBody Map<String, Object> map) throws Exception  {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> resMap = KskPrintDao.saveLjqPrint(userPrincipal, map);
        return Result.success(resMap);
    }

}
