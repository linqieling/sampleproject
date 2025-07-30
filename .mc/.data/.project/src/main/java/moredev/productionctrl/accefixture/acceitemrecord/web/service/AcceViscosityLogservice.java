package moredev.productionctrl.accefixture.acceitemrecord.web.service;

import com.alibaba.fastjson.JSONArray;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserAuthDetail;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import moredev.mesinfo.subsidiaryrewarming.dao.BussAcceItemDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @param
 * @ClassName: FAIservice
 * @Description: 首件检验service
 * @author: nyj
 * @date: 2023年3月6日 10:35:39
 * @Copyright:
 */
@Service
public class AcceViscosityLogservice {

    @Autowired
    BussAcceItemDao bussAcceItemDao;

    /**
     * 禁用保存
     * @param ids
     * @return
     */
    public Object banAcceViscositySn(JSONArray ids) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        String flag = "9";
        try {
            for (int i = 0; i < ids.size(); i++) {
                bussAcceItemDao.editAcceStockStatus(flag, ids.getString(i));
            }
            return Result.success(messageSource.getProText("保存成功", "default_module"));
        } catch (Exception ex) {
            ex.printStackTrace();
            return Result.fail(messageSource.getProText("保存失败", "default_module"));
        }
    }

    /**
     * 解禁保存
     * @param ids
     * @return
     */
    public Object releaseAcceViscositySn(JSONArray ids) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        String flag = "1";
        try {
            for (int i = 0; i < ids.size(); i++) {
                bussAcceItemDao.editAcceStockStatus(flag, ids.getString(i));
            }
            return Result.success(messageSource.getProText("保存成功", "default_module"));
        } catch (Exception ex) {
            ex.printStackTrace();
            return Result.fail(messageSource.getProText("保存失败", "default_module"));
        }
    }

    /**
     * 获取用户所属组织机构列表
     * @return
     */
    public Object getUserDataAuth() {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        List<UserAuthDetail> userAuthDetails = userPrincipal.getUserAuthDetails();
        return Result.success("success", userAuthDetails);
    }
}
