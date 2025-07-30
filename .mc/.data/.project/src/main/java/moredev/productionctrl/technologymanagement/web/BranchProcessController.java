package moredev.productionctrl.technologymanagement.web;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsBranchProcess;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@RequestMapping("/webmvc/api/BranchProcess")
@RestController
public class BranchProcessController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BranchProcessController.class);

    @PostMapping("/getBranchProcess")
    public Object getBranchProcess() {
        String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        //获取工艺ID
        String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        JSONObject jsonObject = new JSONObject(requestPostData);
        String tech_id = (String) jsonObject.get("techId");
        //分页器
//        String pageNo = (String) jsonObject.get("pageNo");
//        String pageSize = (String) jsonObject.get("pageSize");
//        Pager pager = Pager.byPage(StrKit.toInt(pageNo, 1), StrKit.toInt(pageSize, 10));
        //查询获取工艺信息
//        Map<String, Object> technicsForMap = ServiceFacade.getDaoSupport().queryForMap(WrapperBuilder.create(CoTechnics.class)
//                .eq(CoTechnics::getId, tech_id));
//        Map<String, Object> newMap = new HashMap<>();
//        if (technicsForMap != null) {
//            newMap.put("technicsCode", technicsForMap.get("TECHNICS_CODE"));
//            newMap.put("technicsName", technicsForMap.get("TECHNICS_NAME"));
//        }
        //查询获取工序信息列表
        String sql = "SELECT\n" +
                "\tT1.GROUP_ID,\n" +
                "\tT1.GROUP_CODE,\n" +
                "\tT1.GROUP_NAME,\n" +
                "\tT1.DEMAND_COUNT,\n" +
                "\tT2.RULE_NAME,\n" +
                "\tT3.ITEM_NAME,\n" +
                "\tT3.ITEM_CODE\n" +
                "FROM\n" +
                "\tT_CO_TECHNICS_BRANCH_PROCESS T1\n" +
                "\tLEFT JOIN T_CO_BARCODE_RULE T2 ON T2.ID = T1.BARCODE_ID\n" +
                "\tLEFT JOIN T_CO_ITEM T3 ON T3.ID = T1.ITEM_CODE_ID \n" +
                "WHERE\n" +
                "\tT1.TECH_ID = ? \n" +
                "\tAND T1.DATA_AUTH = ?";
        List<Map<String, Object>> mapList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{tech_id, dataAuth});
//        PagingResult<Map<String, Object>> branchProcessForMapList = ServiceFacade.getDaoSupport().pageForMapList(sql, pager, new Object[]{tech_id, dataAuth});
//        newMap.put("List", branchProcessForMapList);
        List<Map<String, Object>> maps = mapList.stream().map(item -> {
            Map<String, Object> caseMap = MapKit.toCamelCaseMap(item);
            return caseMap;
        }).collect(Collectors.toList());
        return Result.success(maps);
    }


    @PostMapping("/addBranchProcessInfo")
    public Object addBranchProcessInfo(OpenRequestContext context) {
        AppToolService appToolService = HttpRequestContextHolder.getHttpRequestContext().getAppToolService();
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        JSONArray jsonArray = new JSONArray(requestPostData);
        // 使用 Gson 将 JSONArray 转换为 List<Student>
        Type studentListType = new TypeToken<ArrayList<CoTechnicsBranchProcess>>() {
        }.getType();
        List<CoTechnicsBranchProcess> branchProcessList = new Gson().fromJson(jsonArray.toString(), studentListType);
        //同一工序允许维护多个半成品料号，但条码规则需不一样
//        HashMap<Integer, String> hashMap = new HashMap<>();
//                if (hashMap.containsKey())

        for (CoTechnicsBranchProcess branchProcess : branchProcessList) {
            appToolService.addSysDefCol(branchProcess, userPrincipal);
//            ServiceFacade.getDaoSupport().insert(branchProcess);
        }
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        try {
            transactionStatus = transactionManager.getTransaction();
            String sql = "INSERT INTO table_name (\n" +
                    "  BARCODE_ID,\n" +
                    "  EDIT_TIME,\n" +
                    "  TECH_ID,\n" +
                    "  GROUP_CODE,\n" +
                    "  DEMAND_COUNT,\n" +
                    "  GROUP_ID,\n" +
                    "  ID,\n" +
                    "  EDIT_USER,\n" +
                    "  DATA_VERSION,\n" +
                    "  DATA_AUTH,\n" +
                    "  CREATE_USER,\n" +
                    "  ITEM_CODE_ID,\n" +
                    "  GROUP_NAME,\n" +
                    "  CREATE_TIME,\n" +
                    "  DEPT_ID\n" +
                    ") VALUES (";
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            if (!Objects.isNull(transactionManager)) {
                transactionManager.rollback(transactionStatus);
            }
            LOGGER.error("【添加分支工序半成品信息】失败，失败原因：" + e.getMessage(), e);
            return Result.fail("添加分支工序半成品信息失败");
        }
        return Result.success("添加成功!");
    }

    @PostMapping("/getBarcodeRuleList")
    public Object getBarcodeRuleList() {
        String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        JSONObject jsonObject = new JSONObject(requestPostData);
        //分页器
        String pageNo = (String) jsonObject.get("pageNo");
        String pageSize = (String) jsonObject.get("pageSize");
        Pager pager = Pager.byPage(StrKit.toInt(pageNo, 1), StrKit.toInt(pageSize, 10));
        String sql = "SELECT\n" +
                "\tT1.RULE_NAME,\n" +
                "\tT1.IS_DEFAULT,\n" +
                "\tT1.CREATE_TIME,\n" +
                "\tT2.VALUE AS TBR_ANALYTIC_TYPE,\n" +
                "\tT3.VALUE AS BARCODE_TYPE\n" +
                "FROM\n" +
                "\tT_CO_BARCODE_RULE T1\n" +
                "LEFT JOIN (SELECT CODE, VALUE FROM SY_DICT_VAL WHERE DICT_CODE = 'TBR_ANALYTIC_TYPE') T2 ON T2.CODE = T1.ANALYTIC_TYPE\n" +
                "LEFT JOIN (SELECT CODE, VALUE FROM SY_DICT_VAL WHERE DICT_CODE = 'BARCODE_TYPE') T3 ON T3.CODE = T1.BARCODE_TYPE\n" +
                "WHERE\n" +
                "\tDATA_AUTH = ?";
        PagingResult<Map<String, Object>> pageForMapList = ServiceFacade.getDaoSupport().pageForMapList(sql, pager, new Object[]{dataAuth});
        return Result.success(pageForMapList);
    }

    @PostMapping("/getCoItemList")
    public Object getCoItemList() {
        String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        JSONObject jsonObject = new JSONObject(requestPostData);
        //分页器
        String pageNo = (String) jsonObject.get("pageNo");
        String pageSize = (String) jsonObject.get("pageSize");
        Pager pager = Pager.byPage(StrKit.toInt(pageNo, 1), StrKit.toInt(pageSize, 10));
        String sql = "SELECT ITEM_CODE, ITEM_NAME, ITEM_SPEC FROM T_CO_ITEM WHERE DATA_AUTH = ?";
        PagingResult<Map<String, Object>> pageForMapList = ServiceFacade.getDaoSupport().pageForMapList(sql, pager, new Object[]{dataAuth});
        return Result.success(pageForMapList);
    }
}
