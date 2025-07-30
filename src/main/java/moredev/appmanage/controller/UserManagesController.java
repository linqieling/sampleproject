package moredev.appmanage.controller;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.appmanage.dao.UserManageDao;
import moredev.configinfo.mobilefactory.appuser.model.entity.AppUser;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.bind.annotation.*;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;

import javax.ws.rs.GET;

@RestController
@RequestMapping("/webmvc/api/userManage")
public class UserManagesController {
    private final Log log = LogFactory.getLog(UserManagesController.class);
    /*
       新增
     */
    @PostMapping("/addUserManage")
    @ResponseBody
    public Object addUserManage(@RequestBody Map map) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth =  StrKit.toString(map.get("dataAuth"));
        String userId = userPrincipal.getUserId();
        if (StrKit.isBlank(dataAuth)) {
            // 当前组织机构 
            dataAuth = userPrincipal.getDataAuth();
        }
        List<Map>records = (List<Map>) map.get("records");
        
  
        try {

            UserManageDao.delUserManageByUser(userId);

            records.forEach(x->{  
                AppUser appUser=new AppUser();
                appUser.setTauFunId(StrKit.toString(x.get("tasFunId")));
                appUser.setTauMoudleId(StrKit.toString(x.get("tarMoudleId")));
                appUser.setTauSeq(new BigDecimal(StrKit.toString(x.get("tasSeq"))));
                appUser.setTauUserId(userId);
                UserManageDao.saveUserManage(appUser);
            });

        }catch (Exception e) 
        {
            e.printStackTrace();
            Result.fail(ServiceFacade.getMessageSource().getProText("保存失败", "default_module"));

        }
        return Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
    }
    /*
       删除
     */
    @PostMapping("/delUserManage")
    @ResponseBody
    public Object delUserManage(@RequestBody Map map) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String[]ids=StrKit.toString(map.get("ids")).split(",");//ID
        log.error("ids="+map.get("ids"));
        try {

            for (int i = 0; i <ids.length; i++) {
                AppUser appUser=new AppUser();
                appUser.setId(ids[i]);
                UserManageDao.delUserManage(appUser);
            }
        }catch (Exception e)
        {
            e.printStackTrace();
            Result.fail(ServiceFacade.getMessageSource().getProText("删除失败", "default_module"));

        }
        return Result.success(ServiceFacade.getMessageSource().getProText("删除成功", "default_module"));
    }

}

