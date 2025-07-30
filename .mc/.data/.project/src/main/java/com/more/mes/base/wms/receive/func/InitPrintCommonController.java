package com.more.mes.base.wms.receive.func;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

//import org.json.JSONArray;
//import org.json.JSONObject;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.BeanKit;
import com.more.fw.common.tools.JsonKit;
import moredev.wmsinfo.receivemanagement.service.WmsRecevicePrintInfoService;
import org.apache.poi.ss.formula.functions.T;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.base.wms.receive.BussInitPrint;
import com.more.mes.common.utils.print.PrintHelper;

import moredev.common.cls.BussTemplate;
import moredev.common.cls.ScmTempPrint;
import moredev.datacenter.logistics.model.entity.DocPrintLog;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectSn;
import moredev.mesinfo.productionplan.productiontasks.service.ProjectBaseService;

/**
 * @author chs
 * @ClassName: InitPrintCommonController
 * @Description: 初始化打印
 * @date 2023年5月11日
 */
@RestController
@RequestMapping("/webmvc/api/print")
public class InitPrintCommonController {
    @Resource
    ProjectBaseService projectBaseService;

    @Autowired
    WmsRecevicePrintInfoService recevicePrintInfoService;

    private static final Logger logger = LoggerFactory.getLogger(InitPrintCommonController.class);

    /**
     * @param @return 参数
     * @return Object 返回类型
     * @Description: 仓库打印-初始化
     * @author chs
     * @date 2023年5月11日
     */
    @GetMapping("/initPrint/{docType}/{dataAuth}")
    @ResponseBody
    public Object initPrint(@PathVariable("docType") String docType, @PathVariable("dataAuth") String dataAuth) {
        // String dataAuth =
        // HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        String houseType = "";
        String tempId = "";
        String imgSrc = "";
        try {
            Map<String, Object> infoMap = null;
            // 获取入库的单据类型
            // Map<String, Object> infoMap = BussReceive.getdocType(docNo, dataAuth);
            // if (null != infoMap && infoMap.size() > 0) {
            // // 类型
            // houseType = "receive";
            // // 单据类型
            // docType = StrKit.toString(infoMap.get("DOC_TYPE"));
            // }
            // 获取出库的单据类型
            // infoMap = BussOutStock.getdocType(docNo, dataAuth);
            // if (null!=infoMap && infoMap.size()>0) {
            // //类型
            // houseType="outStock";
            // //单据类型
            // docType=StringUtils.toString(infoMap.get("DOC_TYPE"));
            // }
            // 获取调拨的单据类型
            // List<Map<String,String>> infoList = BussAllot.getAllotInfo(docNo, dataAuth);
            // if (null!=infoList && infoList.size()>0) {
            // //类型
            // houseType="allot";
            // //单据类型
            // docType=StringUtils.toString(infoList.get(0).get("DOC_TYPE"));
            // }
            // 获取采购管理的单据类型
            // infoList = BussPo.getPoInfo(docNo, dataAuth);
            // if (null!=infoList && infoList.size()>0) {
            // //类型
            // houseType="poDoc";
            // //单据类型
            // docType="poDoc";
            // }

            // 根据单据类型获取模板
            if (StrKit.isNotBlank(docType)) {
                infoMap = BussTemplate.getTemplateByName(docType, dataAuth);
            }
            if (null != infoMap && infoMap.size() > 0) {
                // 模板id
                tempId = StrKit.toString(infoMap.get("ID"));
                // 缩略图
                imgSrc = StrKit.toString(infoMap.get("SAMPLE_MAP"));
                return Result.success("模板已存在");
            }
            // 如果模板id爲空，自动生成一个当前单据类型的模板，模板名称为单据类型
            if (StrKit.isBlank(tempId)) {
                tempId = IdKit.fastSimpleUUID();
                Map<String, Object> sqlMap = BussInitPrint.getSqlText(docType);
                String sqlText = (String) sqlMap.get("sqlText");
                String subSqlText = (String) sqlMap.get("subSqlText");
                Pattern p = Pattern.compile("\"(.*?)\"");
                Matcher m = p.matcher(sqlText);
                Matcher subSqlTextM = p.matcher(subSqlText);
                List<Map<String, Object>> dataItemsMapList = new ArrayList<Map<String, Object>>();
                while (m.find()) {
                    // dataItems里 的map对象
                    Map<String, Object> tempMap = new HashMap<String, Object>();

                    String dataItemsKey = m.group().replace("\"", "");
                    if ("单据明细".equals(dataItemsKey)) {
                        // dataItems里 的itemInfo里的map对象
                        List<Map<String, Object>> dataItemsList = new ArrayList<Map<String, Object>>();
                        List<String> sqlItemListList = new ArrayList<String>();
                        List<String> list = new ArrayList<String>();
                        tempMap.put("name", m.group().replace("\"", ""));
                        tempMap.put("item", m.group().replace("\"", ""));
                        tempMap.put("sourceFlag", "Y");
                        tempMap.put("displayWay", subSqlText);
                        while (subSqlTextM.find()) {
                            Map<String, Object> tMap = new HashMap<String, Object>();
                            String t = subSqlTextM.group();
                            tMap.put("controlValue", subSqlTextM.group().replace("\"", ""));
                            tMap.put("columnData", subSqlTextM.group().replace("\"", ""));
                            tMap.put("id", "");
                            tMap.put("delId", list);
                            tMap.put("displayWay", subSqlText);
                            tMap.put("key", IdKit.fastSimpleUUID());
                            sqlItemListList.add(subSqlTextM.group().replace("\"", ""));
                            dataItemsList.add(tMap);
                        }
                        tempMap.put("sqlItemList", sqlItemListList);
                        tempMap.put("itemInfo", dataItemsList);
                        tempMap.put("key", IdKit.fastSimpleUUID());
                    } else {
                        tempMap.put("name", m.group().replace("\"", ""));
                        tempMap.put("item", m.group().replace("\"", ""));
                        tempMap.put("sourceFlag", "N");
                        Map<String, Object> blankMap = new HashMap<String, Object>();
                        tempMap.put("itemInfo", blankMap);
                        tempMap.put("key", IdKit.fastSimpleUUID());
                    }
                    dataItemsMapList.add(tempMap);
                }
                // 模板信息
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("isDocFlag", "Y");
                map.put("labelName", docType);
                map.put("labelSort", "1");
                map.put("sql", sqlText);
                map.put("dataItems", dataItemsMapList);
                // 单据模板信息
                List<Map<String, Object>> docMap = new ArrayList<Map<String, Object>>();

                BussInitPrint.addTempl(map, tempId, dataAuth);
            }
        } catch (Exception e) {
            // TODO: handle exception
            logger.error(e.getMessage());
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("初始化打印失败", "default_module"));
        }
        // resMap.put("houseType", houseType);
        // resMap.put("tempId", tempId);
        // resMap.put("docType", docType);
        // resMap.put("imgSrc", imgSrc);
        // CommMethod.mapToEscapeJs(resMap);
        // modelAction.setAjaxMap(resMap);
        // return modelAction.AJAX;
        return Result.success("初始化模板成功");
    }

    /**
     * @param @param  docType
     * @param @return 参数
     * @return Object 返回类型
     * @Description: 获取模板信息
     * @author chs
     * @date 2023年5月12日
     */
    @GetMapping("/getLabelInfo/{labelTemplateId}/{dataAuth}")
    @ResponseBody
    public Object getLabelInfo(@PathVariable("labelTemplateId") String labelTemplateId, @PathVariable("dataAuth") String dataAuth) {
        HttpRequestContext context = HttpRequestContextHolder.getHttpRequestContext();

        // String dataAuth = context.getUserPrincipal().getDataAuth();
        HttpServletRequest request = context.getRequest();
        String preUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + "/";
        LabelTemplate labelInfo = null;
        try {
            labelInfo = BussInitPrint.getLabelInfo(labelTemplateId, dataAuth);
        } catch (Exception e) {
            return Result.fail(ServiceFacade.getMessageSource().getProText("标签模板获取失败", "default_module"));
        }
        String proUrl = labelInfo.getSampleMap();
        // 模板未设计
        if (null == proUrl) {
            return Result.success(labelInfo);
        }
        String openFileUrl = ServiceFacade.getStorageService().getOpenFileUrl(proUrl);
        labelInfo.setSampleMap(preUrl + openFileUrl);
        return Result.success(labelInfo);
    }

    /**
     * @param @param  <T>
     * @param @return 参数
     * @return T 返回类型
     * @Description: 单据标签打印
     * @author chs
     * @date 2023年5月12日
     */
    @PostMapping("/docPrint")
    @ResponseBody
    public Object localPrint() {

        String jsnStr = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        JSONObject jsonObject = JSONObject.parseObject(jsnStr);
        // new JSONObject(jsnStr);
        return docPrint(jsonObject);

    }

    /**
     * @param @param  <T>
     * @param @return 参数
     * @return T 返回类型
     * @Description: 单据标签打印
     * @author chs
     * @date 2023年5月12日
     */
    @PostMapping("/docPrintAll")
    @ResponseBody
    public Object localPrintAll(@RequestBody Map<String, Object> resMap) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();// 获取组织机构
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus status = null;
        try {
            status = transactionManager.getTransaction();
            Result<List<String>> result = BeanKit.copyProperties(recevicePrintInfoService.addWmsRecevicePrintInfo(resMap), Result.class);
            if (!result.isSuccess()) {
                transactionManager.rollback(status);
                return result;
            }
            List<Map<String, Object>> addPrintItemArrList = (List) resMap.get("addPrintItemList");
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("labelId", addPrintItemArrList.get(0).get("templateId"));
            jsonObject.put("itemSn", JSONArray.parseArray(JsonKit.toJson(result.getData())));
            jsonObject.put("addType", "1");
            jsonObject.put("dataAuth", dataAuth);
            JSONObject resultJson = BeanKit.copyProperties(docPrint(jsonObject), JSONObject.class);
            if (StrKit.equals(resultJson.getString("code"), "500")) {
                transactionManager.rollback(status);
                return Result.fail("打印失败");
            } else {
                transactionManager.commit(status);
                return resultJson;
            }

        } catch (Exception e) {
            logger.error("打印失败", e);
            transactionManager.rollback(status);
        }
        return Result.fail("打印失败");
    }

    private Object docPrint(JSONObject jsonObject) {
        DaoSupport daoSupport = HttpRequestContextHolder.getHttpRequestContext().getDaoSupport();
//        String itemSn = jsonObject.getString("itemSn");
        Object itemSn = jsonObject.get("itemSn");
        String itemCode = jsonObject.getString("itemCode");
        String itemNum = jsonObject.getString("itemNum");// 1
        String addType = jsonObject.getString("addType");
        String labelId = jsonObject.getString("labelId");
        String labelVal = jsonObject.getString("labelVal");
        String labelInfo = jsonObject.getString("labelInfo");
        String dataAuth = jsonObject.getString("dataAuth");
        String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
        Map<String, Object> resMap = new HashMap<String, Object>();
        try {
            String splitSource = "1";
            BussTemplateDao bussTemplateDao = new BussTemplateDao();
            Map<String, Object> labelDetailInfo = null;
            //判断传入的“itemSn”的类型
            if (itemSn instanceof JSONArray) {
                labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, jsonObject.getJSONArray("itemSn"), dataAuth, addType,
                        null);
            } else {
                labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, jsonObject.getString("itemSn"), dataAuth, addType,
                        null);
            }

            if (addType.equals("3")) {
                JSONArray optJSONArray = jsonObject.getJSONArray("labelInfo");
                labelDetailInfo.put("resultList", optJSONArray);
            }
            // 标签子集数据
            List<Map<String, Object>> subList = new ArrayList<Map<String, Object>>();

            // 模板是否是清单打印
            Map<String, Object> temMap = (Map<String, Object>) labelDetailInfo.get("labelData");
            String isDocFlag = StrKit.toString(temMap.get("DOC_FLAG"));
            if ("Y".equals(isDocFlag)) {
                // 数据项数据
                List<Map<String, Object>> resultList = (List<Map<String, Object>>) labelDetailInfo.get("resultList");
                resultList.forEach(result -> {
                    for (String keyString : result.keySet()) {
//                        System.out.println(result.get(keyString));

                        if (result.get(keyString) == null || result.get(keyString).toString().equals("null")) {
                            result.put(keyString, "");
                        }

                    }

                });
                // 获取子集数据源
                List<Map<String, Object>> moreSourceByScm = bussTemplateDao.getMoreSourceByScm(labelId, dataAuth);
                String identicalKey;
                if (null != moreSourceByScm && moreSourceByScm.size() > 0) {
                    // 获取自己数据源的sql语句
                    String sqlText;
                    PrintHelper helper = new PrintHelper();
                    for (Map<String, Object> map : resultList) {
                        for (Entry<String, Object> entry : map.entrySet()) {
                            // 单个标签子集数据
                            Map<String, Object> subMap = new HashMap<String, Object>();
                            for (Map<String, Object> subsetMap : moreSourceByScm) {
                                // 获取数据项名称
                                String dataItemsName = StrKit.toString(subsetMap.get("DATA_ITEMS_NAME"));
                                if (entry.getKey().equals(dataItemsName)) {
                                    // 获取查询sql
                                    sqlText = StrKit.toString(subsetMap.get("SQL_TEXT"));
                                    // 获取
                                    // 获取打印数据-子集数据源信息
                                    List<Map<String, Object>> subLabelInfo = bussTemplateDao.getSubLabelInfo(labelId,
                                            sqlText, StrKit.toString(entry.getValue()),
                                            subsetMap.get("DATA_ITEMS_ALIAS").toString(), dataAuth);
                                    // Map<String, Object> infoMap = subLabelInfo.get(0);
                                    subLabelInfo.forEach(infoMap -> {
                                        for (String keyString : infoMap.keySet()) {
                                            if (infoMap.get(keyString) == null) {
                                                infoMap.put(keyString, "");
                                            }

                                        }
                                    });

                                    // subLabelInfo.clear();
                                    // subLabelInfo.add(infoMap);

                                    subMap.put(entry.getKey(), subLabelInfo);
                                    subMap.put("maxCount", subLabelInfo.size());
                                    subMap.put("minCount", 0);
                                    break;
                                }
                            }
                            subList.add(subMap);
                        }
                    }
                }
            }

            labelDetailInfo.put("subList", subList);
            ScmTempPrint scmTempPrint = new ScmTempPrint();
            resMap = scmTempPrint.generateHtml(labelDetailInfo, 0, 0);
            Map<String, Object> saveLabelDetailInfo = null;
            //判断传入的“itemSn”的类型
            if (itemSn instanceof JSONArray) {
                saveLabelDetailInfo = this.saveDocPrintLog(labelId, jsonObject.getJSONArray("itemSn"), dataAuth,
                        userId, labelVal, daoSupport);
            } else {
                saveLabelDetailInfo = this.saveDocPrintLog(labelId, jsonObject.getString("itemSn"), dataAuth,
                        userId, labelVal, daoSupport);
            }

            String code = StrKit.toString(saveLabelDetailInfo.get("code"));
            if ("200".equals(code)) {
                return resMap;
            } else {
                return Result.fail("打印失败");
            }
        } catch (Exception e) {
            // TODO: handle exception
            logger.error("打印失败" + e.getMessage());
            return Result.fail("打印失败");
        }
    }

    /**
     * @param @param  labelId
     * @param @param  itemSn
     * @param @param  dataAuth
     * @param @param  userId
     * @param @param  labelVal
     * @param @param  daoSupport
     * @param @return 参数
     * @return Map<String, Object> 返回类型
     * @Description: 保存单据打印
     * @author chs
     * @date 2023年5月25日
     */
    private Map<String, Object> saveDocPrintLog(String labelId, String docNo, String dataAuth, String userId,
                                                String labelVal, DaoSupport daoSupport) {
        Map<String, Object> labelMap = new HashMap<String, Object>();
        // TODO Auto-generated method stub
        DocPrintLog docPrintLog = new DocPrintLog();
        docPrintLog.setId(IdKit.fastSimpleUUID());
        docPrintLog.setDocNo(docNo);
        docPrintLog.setDataAuth(dataAuth);
        docPrintLog.setCreateUser(userId);
        docPrintLog.setLabelId(labelId);
        docPrintLog.setLabelVal(labelVal);
        daoSupport.insert(docPrintLog);
        labelMap.put("code", "200");
        return labelMap;
    }

    /**
     * @param @param  labelId
     * @param @param  inputStrList
     * @param @param  dataAuth
     * @param @param  userId
     * @param @param  labelVal
     * @param @param  daoSupport
     * @param @return 参数
     * @return Map<String, Object> 返回类型
     * @Description: 保存单据打印
     * @author chs
     * @date 2023年5月25日
     */
    private Map<String, Object> saveDocPrintLog(String labelId, List<Object> inputStrList, String dataAuth, String userId,
                                                String labelVal, DaoSupport daoSupport) {
        Map<String, Object> labelMap = new HashMap<String, Object>();
        List<DocPrintLog> docPrintLogList = new ArrayList<DocPrintLog>();
        for (int i = 0; i < inputStrList.size(); i++) {
            DocPrintLog docPrintLog = new DocPrintLog();
            docPrintLog.setId(IdKit.fastSimpleUUID());
            docPrintLog.setDocNo(StrKit.toString(inputStrList.get(i)));
            docPrintLog.setDataAuth(dataAuth);
            docPrintLog.setCreateUser(userId);
            docPrintLog.setLabelId(labelId);
            docPrintLog.setLabelVal(labelVal);
            docPrintLogList.add(docPrintLog);
//            daoSupport.insert(docPrintLog);
        }
        daoSupport.insertBatch(docPrintLogList);
        labelMap.put("code", "200");
        return labelMap;
    }

    /**
     * @Description: 工单号段信息打印
     * @author zy
     * @date 2023-7-21
     */
    @PostMapping("/proSnPrint")
    @ResponseBody
    public Response proSnPrint() {
        String jsonStr = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        JSONObject jsonObject = JSONObject.parseObject(jsonStr);
        String addType = jsonObject.getString("addType");
        String labelId = jsonObject.getString("labelId");
//        JSONArray array=jsonObject.getJSONArray("itemList");
//        String testString=jsonObject.getJSONArray("itemList").toJSONString();
        List<PmProjectSn> listPmProjectSn = JSONArray.parseArray(jsonObject.getJSONArray("itemList").toJSONString(),
                PmProjectSn.class);

        // 获取选中数据的工单信息基础表id
//        String id;
        String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
        // 开启事务
//        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
//        JdbcTransactionStatus status = null;
        try {
            String projectSnId;
            Boolean hasPrint;
            Boolean res;
            Map<String, Object> resMap = new HashMap<String, Object>();
            StringBuilder bodyInfo = new StringBuilder();

//            status = transactionManager.getTransaction();
            for (int i = 0; i < listPmProjectSn.size(); i++) {
                PmProjectSn pmProjectSn = listPmProjectSn.get(i);
                projectSnId = pmProjectSn.getId();
                hasPrint = pmProjectSn.getPrintTime() == null ? true : false;
                // 修改工单号段信息表
                res = projectBaseService.proSnPrint(projectSnId, userId, hasPrint);
                if (!res) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), "修改失败");
                }
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("addType", addType);
                map.put("labelId", labelId);
                map.put("projectSnId", pmProjectSn.getId());
                map.put("itemSn", pmProjectSn.getProSn());
                map.put("dataAuth", pmProjectSn.getDataAuth());
                map.put("hasPrint", hasPrint);
                JSONObject jsonObject2 = new JSONObject(map);
                // 记录打印日志
                resMap = publicPrintMethod(jsonObject2, userId);
                String bodyInfoItem = resMap.get("bodyInfo").toString();
                bodyInfo.append(bodyInfoItem);

            }
            resMap.put("bodyInfo", bodyInfo.toString());
            return Result.success("success", resMap);
        } catch (Throwable e) {
            // TODO: handle exception
            logger.error("打印失败" + e.getMessage());
//            transactionManager.rollback(status);
            return Result.fail("打印失败");
        }
    }

    @PostMapping("/acceStockInfoPrint")
    @ResponseBody
    public Response acceStockInfoPrint() {
        String jsonStr = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        JSONObject jsonObject = JSONObject.parseObject(jsonStr);
        String addType = jsonObject.getString("addType");
        String labelId = jsonObject.getString("labelId");
        List acceStockInfos = JSONArray.parseArray(jsonObject.getJSONArray("itemList").toJSONString());
        String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
        String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        try {
            String projectSnId;
            Boolean hasPrint;
            Boolean res;
            Map<String, Object> resMap = new HashMap<String, Object>();
            StringBuilder bodyInfo = new StringBuilder();
            for (int i = 0; i < acceStockInfos.size(); i++) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("addType", addType);
                map.put("labelId", labelId);
                map.put("itemSn", acceStockInfos.get(i));
                map.put("dataAuth", dataAuth);
                JSONObject jsonObject2 = new JSONObject(map);
                // 记录打印日志
                resMap = publicPrintMethod(jsonObject2, userId);
                String bodyInfoItem = resMap.get("bodyInfo").toString();
                bodyInfo.append(bodyInfoItem);
            }
            resMap.put("bodyInfo", bodyInfo.toString());
            return Result.success("success", resMap);
        } catch (Throwable e) {
            // TODO: handle exception
            logger.error("打印失败" + e.getMessage());
//            transactionManager.rollback(status);
            return Result.fail("打印失败");
        }
    }

    public Map<String, Object> publicPrintMethod(JSONObject jsonObject, String userId) {
        String itemSn = jsonObject.getString("itemSn");
        String addType = jsonObject.getString("addType");
        String labelId = jsonObject.getString("labelId");
        String labelVal = jsonObject.getString("labelVal");
        String dataAuth = jsonObject.getString("dataAuth");
        String projectSnId = jsonObject.getString("projectSnId");
        String hasPrint = jsonObject.getString("hasPrint");
        DaoSupport daoSupport = HttpRequestContextHolder.getHttpRequestContext().getDaoSupport();
        Map<String, Object> resMap = new HashMap<String, Object>();
        BussTemplateDao bussTemplateDao = new BussTemplateDao();
        Map<String, Object> labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, itemSn, dataAuth, addType,
                null);
        if (StrKit.isBlank(addType) && addType.equals("3")) {
            JSONArray optJSONArray = jsonObject.getJSONArray("labelInfo");
            labelDetailInfo.put("resultList", optJSONArray);
        }
        // 标签子集数据
        List<Map<String, Object>> subList = new ArrayList<Map<String, Object>>();

        // 模板是否是清单打印
        Map<String, Object> temMap = (Map<String, Object>) labelDetailInfo.get("labelData");
        String isDocFlag = StrKit.toString(temMap.get("DOC_FLAG"));
        if ("Y".equals(isDocFlag)) {
            // 数据项数据
            List<Map<String, Object>> resultList = (List<Map<String, Object>>) labelDetailInfo.get("resultList");
            resultList.forEach(result -> {
                for (String keyString : result.keySet()) {
                    // System.out.println(result.get(keyString));
                    if (result.get(keyString) == null || result.get(keyString).toString().equals("null")) {
                        result.put(keyString, "");
                    }
                }

            });
            // 获取子集数据源
            List<Map<String, Object>> moreSourceByScm = bussTemplateDao.getMoreSourceByScm(labelId, dataAuth);
            String identicalKey;
            if (null != moreSourceByScm && moreSourceByScm.size() > 0) {
                // 获取自己数据源的sql语句
                String sqlText;
                PrintHelper helper = new PrintHelper();
                for (Map<String, Object> map : resultList) {
                    for (Entry<String, Object> entry : map.entrySet()) {
                        // 单个标签子集数据
                        Map<String, Object> subMap = new HashMap<String, Object>();
                        for (Map<String, Object> subsetMap : moreSourceByScm) {
                            // 获取数据项名称
                            String dataItemsName = StrKit.toString(subsetMap.get("DATA_ITEMS_NAME"));
                            if (entry.getKey().equals(dataItemsName)) {
                                // 获取查询sql
                                sqlText = StrKit.toString(subsetMap.get("SQL_TEXT"));
                                // 获取
                                // 获取打印数据-子集数据源信息
                                List<Map<String, Object>> subLabelInfo = bussTemplateDao.getSubLabelInfo(labelId,
                                        sqlText, StrKit.toString(entry.getValue()),
                                        subsetMap.get("DATA_ITEMS_ALIAS").toString(), dataAuth);
                                // Map<String, Object> infoMap = subLabelInfo.get(0);
                                subLabelInfo.forEach(infoMap -> {
                                    for (String keyString : infoMap.keySet()) {
                                        if (infoMap.get(keyString) == null) {
                                            infoMap.put(keyString, "");
                                        }
                                    }
                                });

                                // subLabelInfo.clear();
                                // subLabelInfo.add(infoMap);

                                subMap.put(entry.getKey(), subLabelInfo);
                                subMap.put("maxCount", subLabelInfo.size());
                                subMap.put("minCount", 0);
                                break;
                            }
                        }
                        subList.add(subMap);
                    }
                }
            }
        }

        labelDetailInfo.put("subList", subList);
        // 更新打印日志
        ScmTempPrint scmTempPrint = new ScmTempPrint();
        resMap = scmTempPrint.generateHtml(labelDetailInfo, 0, 0);
        Map<String, Object> saveLabelDetailInfo = this.saveDocPrintLog(labelId, itemSn, dataAuth,
                userId, labelVal, daoSupport);
        String code = StrKit.toString(saveLabelDetailInfo.get("code"));
        if ("200".equals(code)) {
            return resMap;
        } else {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), "插入失败");
        }
    }
}
