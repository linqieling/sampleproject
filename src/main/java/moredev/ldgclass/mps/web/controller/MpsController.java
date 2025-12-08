package moredev.ldgclass.mps.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import moredev.ldgclass.mps.dao.MpsDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
/**
 * @author 李帝光
 * @date 2025-12-04
 */

@RestController
@RequestMapping("/webmvc/api/mps")
public class MpsController {
    private static final Logger LOGGER = LoggerFactory.getLogger(MpsController.class);
    @Autowired
    private MpsDao MpsDao;

    // 运算MPS
    @PostMapping("/run")
    @ResponseBody
    public Object runMps(@RequestBody Map<String, Object> map) throws Exception  {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        Map<String, Object> resMap = MpsDao.runMps(userPrincipal, map);
        return Result.success(resMap);
    }

}
