package moredev.mesinfo.subsidiaryrewarming.web.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.common.cls.command.CommandMessage;
import moredev.mesinfo.subsidiaryrewarming.dao.BussAcceItemDao;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceStockInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;
import moredev.qmsinfo.faimodule.model.entity.QmFaiDocInfo;
import moredev.qmsinfo.faimodule.model.entity.QmFaiSnInfo;
import moredev.qmsinfo.faimodule.model.entity.QmFaiSnItem;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @param
 * @ClassName: FAIservice
 * @Description: 首件检验service
 * @author: nyj
 * @date: 2023年3月6日 10:35:39
 * @Copyright:
 */
@Service
public class AcceThawingLogservice {

    @Autowired
    BussAcceItemDao bussAcceItemDao;

    /**
     * 获取辅料库存信息
     *
     * @param itemId
     * @return
     */
    public Object getPassThawing(JSONArray itemId) {
        List<Map<String, String>> list = new ArrayList<Map<String, String>>();
        for (int i = 0; i < itemId.size(); i++) {
            Map map = bussAcceItemDao.getAcceStockInfoById(itemId.getString(i));
            if (map != null && !map.isEmpty()) {
                list.add(map);
            }
        }
        return Result.success(list);
    }

    /**
     * 放行保存
     * @param flag
     * @param itemIds
     * @param memo
     * @return
     */
    public Object savePassThawing(String flag, JSONArray itemIds, String memo) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        try {
            for (int i = 0; i < itemIds.size(); i++) {
                bussAcceItemDao.editAcceThawingPass(flag, memo, itemIds.getString(i));
            }
            return Result.success(messageSource.getProText("保存成功", "default_module"));
        } catch (Exception ex) {
            ex.printStackTrace();
            return Result.fail(messageSource.getProText("保存失败", "default_module"));
        }
    }


    /**
     * 获取辅料库存信息-详情
     * @param id
     * @return
     */
    public Object getStockInfo(String id) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        AcceStockInfo acceStockInfo = daoSupport.find(id, AcceStockInfo.class);
        return Result.success(messageSource.getProText("获取成功", "default_module"), acceStockInfo);
    }
}
