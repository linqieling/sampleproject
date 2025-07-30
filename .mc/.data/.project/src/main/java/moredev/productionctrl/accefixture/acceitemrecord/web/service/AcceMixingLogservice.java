package moredev.productionctrl.accefixture.acceitemrecord.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONArray;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;

import moredev.mesinfo.subsidiaryrewarming.dao.BussAcceItemDao;

/**
 * @param
 * @ClassName: FAIservice
 * @Description: 首件检验service
 * @author: nyj
 * @date: 2023年3月6日 10:35:39
 * @Copyright:
 */
@Service
public class AcceMixingLogservice {

    @Autowired
    BussAcceItemDao bussAcceItemDao;

   
    public Object savePassMixing(String flag, JSONArray itemIds, String memo) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
        try {
        	status = transactionManager.getTransaction();
            for (int i = 0; i < itemIds.size(); i++) {
                bussAcceItemDao.editAcceMixingPass(flag, memo, itemIds.getString(i));
            }
            transactionManager.commit(status);
            return Result.success(messageSource.getProText("保存成功", "default_module"));
        } catch (Exception ex) {
            ex.printStackTrace();
            transactionManager.rollback(status);
            return Result.fail(messageSource.getProText("保存失败", "default_module"));
        }
    }
}
