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
import com.kingdee.bos.webapi.sdk.K3CloudApi;
import java.text.SimpleDateFormat;
import com.google.gson.Gson;
import com.kingdee.bos.webapi.entity.RepoRet;


@RestController
@RequestMapping("/webmvc/api/fxxk/")
public class ldgController extends SyncBase {
    @Autowired

    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(ldgController.class);

    //金蝶连接对象
    K3CloudApi client = new K3CloudApi();

    @PostMapping("/create/erpSub")
    public Response createErpSub(@RequestBody Map<String, Object> map) throws Exception {
        Map<String, Object> resMap = new HashMap<String, Object>();
        /*
        {
            "mainCode": "01-30049-01",
            "subCode": "0300-8-25B",
            "isValid": "Y",
            "mainNum": 111.1,
            "subNum": 222.2,
            "startDate": 1766733636000,
            "endDate": 1766733636000
        }
        */

        String isValid = String.valueOf(map.get("isValid"));

        if (!"Y".equals(isValid)) {
            resMap.put("code","1");
            return Result.success(resMap);
        }
        String mainCode = String.valueOf(map.get("mainCode"));
        String subCode = String.valueOf(map.get("subCode"));
        Double mainNum = Double.valueOf(String.valueOf(map.get("mainNum")));
        Double subNum = Double.valueOf(String.valueOf(map.get("subNum")));

        // 时间戳转换为日期 格式为yyyy-MM-dd HH:mm:ss
        Long startDate = Long.valueOf(String.valueOf(map.get("startDate")));
        Long endDate = Long.valueOf(String.valueOf(map.get("endDate")));
        Date startDateObj = new Date(startDate);
        Date endDateObj = new Date(endDate);
        // 格式化日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startDateStr = sdf.format(startDateObj);
        String endDateStr = sdf.format(endDateObj);

        String jsonData = "{\n" +
                "    \"NeedUpDateFields\": [],\n" +
                "    \"NeedReturnFields\": [],\n" +
                "    \"IsDeleteEntry\": \"true\",\n" +
                "    \"SubSystemId\": \"\",\n" +
                "    \"IsAutoSubmitAndAudit\": \"true\",\n" +
                "    \"IsVerifyBaseDataField\": \"false\",\n" +
                "    \"IsEntryBatchFill\": \"true\",\n" +
                "    \"ValidateFlag\": \"true\",\n" +
                "    \"NumberSearch\": \"true\",\n" +
                "    \"IsAutoAdjustField\": \"true\",\n" +
                "    \"InterationFlags\": \"\",\n" +
                "    \"IgnoreInterationFlag\": \"\",\n" +
                "    \"IsControlPrecision\": \"false\",\n" +
                "    \"ValidateRepeatJson\": \"false\",\n" +
                "    \"Model\": {\n" +
                "        \"FID\": 0,\n" +
                "        \"FUseOrgId\": {\n" +
                "            \"FNumber\": \"100\"\n" +
                "        },\n" +
                "        \"FName\": \"" + mainCode + "替换" + subCode + "\",\n" +
                "        \"FCreateOrgId\": {\n" +
                "            \"FNumber\": \"100\"\n" +
                "        },\n" +
                "        \"FReplacePolicy\": \"1\",\n" +
                "        \"FReplaceType\": \"1\",\n" +
                "        \"FBillType\": {\n" +
                "            \"FNUMBER\": \"TDFA01_SYS\"\n" +
                "        },\n" +
                "        \"FCreatorId\": {\n" +
                "            \"FUserID\": 16394\n" +
                "        },\n" +
                "        \"FCreateDate\": \"2025-12-25 15:54:25\",\n" +
                "        \"FReplaceSource\": \"0\",\n" +
                "        \"FRepType\": \"0\",\n" +
                "        \"FEntity\": [\n" +
                "            {\n" +
                "                \"FPriority\": 1,\n" +
                "                \"FSubMaterialID\": {\n" +
                "                    \"FNumber\": \"" + subCode + "\"\n" +
                "                },\n" +
                "                \"FSubNumerator\": " + subNum + ", \n" +
                "                \"FSubDenominator\": 1.0,\n" +
                "                \"FEffectDate\": \"" + startDateStr + "\",\n" +
                "                \"FExpireDate\": \"" + endDateStr + "\",\n" +
                "                \"FSubBomEntryId\": 0,\n" +
                "                \"FSUBNETDEMANDRATE\": 0.0\n" +
                "            }\n" +
                "        ],\n" +
                "        \"FEntityMainItems\": [\n" +
                "            {\n" +
                "                \"FMainPriority\": 0,\n" +
                "                \"FMaterialID\": {\n" +
                "                    \"FNumber\": \"" + mainCode + "\"\n" +
                "                },\n" +
                "                \"FNumerator\": " + mainNum + ",\n" +
                "                \"FDenominator\": 1.0,\n" +
                "                \"FBomEntryId\": 0,\n" +
                "                \"FNETDEMANDRATE\": 0.0\n" +
                "            }\n" +
                "        ]\n" +
                "    }\n" +
                "}";

        try{
            //业务对象标识
            String formId = "ENG_Substitution";
            //调用接口
            String resultJson = client.save(formId,jsonData);
            //用于记录结果
            Gson gson = new Gson();
            //对返回结果进行解析和校验
            RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
            if (repoRet.getResult().getResponseStatus().isIsSuccess()) {
                resMap.put("code","1");
                resMap.put("msg","ok");
            } else {
                resMap.put("code","2");
                resMap.put("msg","回传失败！"+gson.toJson(repoRet.getResult().getResponseStatus()));
         }


        } catch (Exception e) {
            resMap.put("code","2");
            resMap.put("msg","回传失败!"+e.getMessage());
        }

        resMap.put("jsonData",jsonData);
        return Result.success(resMap);
    }
}
