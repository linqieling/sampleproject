package moredev.ldgclass.prod.web.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import moredev.ldgclass.prod.dao.zdjApiSendDao;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;

import java.util.Map;

/**
 *
 * @author 李帝光
 * 2025-11-13
 */
@RestController
@RequestMapping("/webmvc/api/zdj/api")
public class zdjApiSendController {
    @Autowired
    private zdjApiSendDao zdjApiSendDao;
    /**
     * 关闭批次
     * @return
     */
    @PostMapping("/close")
    public Response closeLot(@RequestBody Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = zdjApiSendDao.sendZdjCloseLot(map);
        return Result.success(resMap);
    }
     /**
     * 发送工单
     * @return
     */
    @PostMapping("/start")
    public Response sendLotInfo(@RequestBody Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = zdjApiSendDao.sendZdjLotInfo(map);
        return Result.success(resMap);
    }
     /**
     * 发送质检
     * @return
     */
    @PostMapping("/qc")
    public Response sendQc(@RequestBody Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = zdjApiSendDao.sendZdjQcInfo(map);
        return Result.success(resMap);
    }
    /**
     * 发送质检结果
     * @return
     */
    @PostMapping("/qcOk")
    public Response sendQcOk(@RequestBody Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = zdjApiSendDao.sendZdjQcOk(map);
        return Result.success(resMap);
    }
}
