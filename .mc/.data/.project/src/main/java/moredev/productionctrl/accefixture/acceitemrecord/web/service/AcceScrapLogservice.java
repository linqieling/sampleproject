package moredev.productionctrl.accefixture.acceitemrecord.web.service;

import com.alibaba.fastjson.JSONArray;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import moredev.mesinfo.subsidiaryrewarming.dao.BussAcceItemDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @param
 * @ClassName: FAIservice
 * @Description: 辅料废弃service
 * @author: nyj
 * @date: 2023年3月6日 10:35:39
 * @Copyright:
 */
@Service
public class AcceScrapLogservice {

    @Autowired
    BussAcceItemDao bussAcceItemDao;

    public Object getInfoBySN(String itemSn) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        try {
            Map rsMap = bussAcceItemDao.getAcceStockInfoById(itemSn, userPrincipal.getDataAuth());
            return Result.success(messageSource.getProText("获取成功", "default_module"), rsMap);
        } catch (Exception ex) {
            ex.printStackTrace();
            return Result.fail(messageSource.getProText("获取失败", "default_module"));
        }
    }
}
