package moredev.ldgclass;

import moredev.ldgclass.label.dao.KskPrintDao;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import sync.SyncBase;

@RestController
@RequestMapping("/webmvc/api/fxxk/")
public class ldgController {
    @Autowired

    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(ldgController.class);

    @PostMapping("/create/erpSub")
    public Response createErpSub(@RequestBody Map<String, Object> map) throws Exception {
        return Response.success();
    }
}
