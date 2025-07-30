package moredev.approle.controller;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.approle.dao.AppRoleDao;
import moredev.approle.service.AppRoleService;
import moredev.configinfo.mobilefactory.approle.model.entity.AppRole;
import moredev.configinfo.mobilefactory.appuser.model.entity.AppUser;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.bind.annotation.*;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;

import javax.ws.rs.GET;

@RestController
@RequestMapping("/webmvc/api/appRole")
public class AppRoleController {
    private final Log log = LogFactory.getLog(AppRoleController.class);
    private AppRoleService service = new AppRoleService();

    /*
       新增  
     */  
    @PostMapping("/saveAppRoleConfig")
    @ResponseBody
    public Object saveAppRoleConfig(@RequestBody Map map) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = StrKit.toString(map.get("dataAuth"));
        String userId = userPrincipal.getUserId();
        if (StrKit.isBlank(dataAuth)) {
            // 当前组织机构
            dataAuth = userPrincipal.getDataAuth();
        } 
        String type = StrKit.toString(map.get("type"));//按钮类型
        String roleId = StrKit.toString(map.get("roleId"));//角色Id
        List<Map> list = (List<Map>) map.get("list");//需要操作的对象集合

        try {
            //按钮1 
            if ("1".equals(type)) {
                Map<String, Object> returnMap = service.Type1(roleId, list);
                if ("200".equals(returnMap.get("code"))) {
                    return Result.success(StrKit.toString(returnMap.get("msg")));
                } else {
                    return Result.fail(StrKit.toString(returnMap.get("msg")));
                }
            }
            //按钮2
            else if ("2".equals(type)) {
                Map<String, Object> returnMap = service.Type2(roleId, list);
                if ("200".equals(returnMap.get("code"))) {
                    return Result.success(StrKit.toString(returnMap.get("msg")));
                } else {
                    return Result.fail(StrKit.toString(returnMap.get("msg")));
                }

            }
            //按钮3
            else if ("3".equals(type)) {
                Map<String, Object> returnMap = service.Type3(roleId, list);
                if ("200".equals(returnMap.get("code"))) {
                    return Result.success(StrKit.toString(returnMap.get("msg")));
                } else {
                    return Result.fail(StrKit.toString(returnMap.get("msg")));
                }
            }
            //按钮4
            else if ("4".equals(type)) {
                Map<String, Object> returnMap = service.Type4(roleId, list);
                if ("200".equals(returnMap.get("code"))) {
                    return Result.success(StrKit.toString(returnMap.get("msg")));
                } else {
                    return Result.fail(StrKit.toString(returnMap.get("msg")));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AppRoleController()="+e);
            Result.fail(ServiceFacade.getMessageSource().getProText("配置失败", "default_module"));

        }
        return Result.success(ServiceFacade.getMessageSource().getProText("配置成功", "default_module"));
    }

    /*
       查询当前角色的功能列表
     */
    @PostMapping("/queryRoleByFunId")
    @ResponseBody
    public Object queryRoleByFunId(@RequestBody Map map) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = StrKit.toString(map.get("dataAuth"));
        String roleId = StrKit.toString(map.get("roleId"));
        String userId = userPrincipal.getUserId();
        if (StrKit.isBlank(dataAuth)) {
            // 当前组织机构
            dataAuth = userPrincipal.getDataAuth();
        }

        List<Map<String, Object>> list=new ArrayList<>();
        try {
          list=AppRoleDao.queryFunIdByRole(roleId);
          
        } catch (Exception e) {
            e.printStackTrace();
            Result.fail(ServiceFacade.getMessageSource().getProText("查询失败", "default_module"));

        }
        return Result.success(list);
    }





}

