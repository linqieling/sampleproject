package moredev.configinfo.smtinspectionconfig.web.controller;

import java.util.Arrays;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import cn.hutool.core.lang.Assert;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;

/**
 * SMT巡检方案设置 Controller
 *
 * @author ztf
 * @date 2024/02/29
 */
@Controller
@RequestMapping("/webmvc/api/qmSmtSchemeConfig")
public class QmSmtSchemeConfigController {

    @PostMapping("/verifyMoStatus")
    public Object verifyMoStatus(@RequestBody Map<String, String> requestMap) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        String moNumber = Assert.notBlank(requestMap.get("moNumber"),
                () -> new ExtApiException(
                        ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("制令单号为空", "default_module")
                ));
        String hiddenMoStatus = Assert.notBlank(requestMap.get("hiddenMoStatus"),
                () -> new ExtApiException(
                        ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("限制制令单状态为空", "default_module")
                ));
        IWrapper<PmMoBase> pmMoBaseIWrapper = WrapperBuilder.create(PmMoBase.class)
                .eq(PmMoBase::getMoNumber, moNumber)
                .in(PmMoBase::getStatus, Arrays.asList("1",hiddenMoStatus)).eq(PmMoBase::getDataAuth, dataAuth);
        long count = daoSupport.count(pmMoBaseIWrapper);
        if (count < 1L) {
            return Result.fail(ResponseCode.BAD_REQUEST,
                    ServiceFacade.getMessageSource().getProText("制令单状态校验不通过", "default_module"));
        }
        return Result.success(ServiceFacade.getMessageSource().getProText("制令单状态校验通过", "default_module"));
    }

}
