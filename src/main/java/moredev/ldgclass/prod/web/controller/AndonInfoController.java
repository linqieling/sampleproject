package moredev.ldgclass.prod.web.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import moredev.ldgclass.prod.dao.AndonInfoDao;

import java.util.Date;
import java.util.Map;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import sync.SyncBase;


/**
 *
 * @author ldg
 * 2025-08-12
 */

@RestController
@RequestMapping("/webmvc/api/andon")
public class AndonInfoController {
    @Autowired
    private AndonInfoDao andonInfoDao;

    @PostMapping("/add")
    public Response addAndon(@RequestBody Map<String, Object> map) throws Exception {
    	UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> resMap = andonInfoDao.addAndon(userPrincipal, map);
        return Result.success(resMap);
    }

    @PostMapping("/close")
    public Response closeAndon(@RequestBody Map<String, Object> map) throws Exception {
    	UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> resMap = andonInfoDao.closeAndon(userPrincipal, map);
        return Result.success(resMap);
    }

    @PostMapping("/saveStopTime")
    public Response saveAndonToStopTime(@RequestBody Map<String, Object> map) throws Exception {
    	UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> resMap = andonInfoDao.saveAndonToStopTime(userPrincipal, map);
        return Result.success(resMap);
    }
}
