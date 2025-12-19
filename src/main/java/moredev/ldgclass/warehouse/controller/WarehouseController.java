package moredev.ldgclass.warehouse.controller;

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


/**
 *
 * @author ldg
 * 2025-12-17
 */

@RestController
@RequestMapping("/webmvc/api/warehouse")
public class WarehouseController {
    @Autowired

    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(KskPrintDao.class);

    @PostMapping("/getDoc")
    public Response addAndon(@RequestBody Map<String, Object> map) throws Exception {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        List<Map<String, Object>> resMap;

        String docId = map.get("docId").toString();
        String docNo = map.get("docNo").toString();
        String itemCode = map.get("itemCode").toString();
        String sql;

        // 判断docNo，前两个字母是不是‘DB’
        if (docNo.startsWith("DB")) {
            sql = "SELECT i.item_code, ad.item_sn, ad.item_lot, ad.item_qty\n" +
                    "FROM t_wms_allot_detail ad \n" +
                    "LEFT JOIN t_wms_allot_item ri ON ri.id = ad.item_id\n" +
                    "LEFT JOIN t_co_item i ON i.id = ri.item_code_id\n" +
                    "WHERE ad.doc_no = ?\n" +
                    "AND i.item_code = ?";
            resMap = daoSupport.queryForMapList(sql, new Object[]{docNo, itemCode});
        }else{
            sql = "SELECT i.item_code, rd.item_sn, rd.item_lot, rd.item_qty\n" +
                    "FROM t_wms_receive_detail rd\n" +
                    "LEFT JOIN t_wms_receive_item ri ON ri.id = rd.item_id\n" +
                    "LEFT JOIN t_co_item i ON i.id = rd.item_code_id\n" +
                    "WHERE ri.receive_doc_id = ?\n" +
                    "AND i.item_code = ?";
            resMap = daoSupport.queryForMapList(sql, new Object[]{docId, itemCode});
        }

        return Result.success(resMap);
    }
}
