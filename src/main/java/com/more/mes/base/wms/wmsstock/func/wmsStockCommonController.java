package com.more.mes.base.wms.wmsstock.func;

import java.io.*;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.google.gson.JsonParseException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.*;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.stockmateria.WmsStock;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.PagingResultVo;
import com.more.mes.base.wms.wmsstock.BussItemTrace;
import com.more.mes.base.wms.wmsstock.BussWmsStock;

/**
 * @author chs
 * @ClassName: wmsStockCommonController
 * @Description: 物料查询公用Controller
 * @date 2022年10月12日
 */
@RestController
@RequestMapping("/webmvc/api/wms/wmsStock")
public class wmsStockCommonController {
 
    private static final Logger LOGGER = LoggerFactory.getLogger(wmsStockCommonController.class);

    /**
     * @param @return 参数
     * @return WmsStock    返回类型
     * @throws
     * @Title: getWmsStockDetails
     * @Description: 根据汇总表传过来的参数筛选出明细内容
     * @author chs
     * @date 2022年10月12日
     */
    @PostMapping("/getWmsStockDetailsByItemCode")
    @ResponseBody
    public List<WmsStock> getWmsStockDetailsByItemCode() {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        JSONObject data = new JSONObject(requestPostData);
        String dataAuth = userPrincipal.getDataAuth();
        String itemCode = data.optString("itemCode");
        List<WmsStock> wmsStocks = BussWmsStock.getWmsStockDetailsByitemCode(itemCode, dataAuth);
        return wmsStocks;
    }


    /**
     * @param @return 参数
     * @return List<WmsStock>    返回类型
     * @Description: 切换到明细标签时查询详细表所有内容
     * @author chs
     * @date 2022年10月12日
     */
    @PostMapping("/getWmsStockDetails")
    @ResponseBody
    public List<WmsStock> getWmsStockDetails() {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
        String dataAuth = userPrincipal.getDataAuth();
        List<WmsStock> wmsStocks = BussWmsStock.getWmsStockDetails(dataAuth);
        return wmsStocks;
    }


    /**
     * @param @param request
     * @param @param itemSn    参数
     * @return void    返回类型
     * @Description: 获取物料基本信息和同批次物料
     * @author chs
     * @date 2022年10月26日
     */
    @PostMapping("/getItemBaseInfoAndSameLotItemInfo")
    @ResponseBody
    public Map getItemBaseInfoAndSameLotItemInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
        PagingResult<Map<String, Object>> pagingResult;
        PagingResultVo<Map<String, Object>> sameLotItemInfoPagingResultVo = new PagingResultVo<Map<String, Object>>();
        //String dataAuth =  HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        Map<String, Object> resultMap = new HashMap<String, Object>();
        String itemSn = (String) map.get("searchInputVal");
        String dataAuth = (String) map.get("dataAuth");
        int offset = (int) map.get("tableSameItemoffset");
        int limit = (int) map.get("tableSameItemlimit");
        List<Map<String, Object>> baseInfo = BussItemTrace.getItemBaseInfo(itemSn, dataAuth);
        if (baseInfo.size() == 0) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("未获取到物料基本信息和同批次物料", "default_module"));
        } else {
            String itemLot = (String) baseInfo.get(0).get("ITEM_LOT");
            String itemCodeId = (String) baseInfo.get(0).get("ITEM_CODE_ID");
            Pager pager = Pager.byPage(offset, limit);
            pagingResult = BussItemTrace.getSameLotItemInfo(itemCodeId, itemLot, dataAuth, pager);
            BeanUtils.copyProperties(pagingResult, sameLotItemInfoPagingResultVo);
            sameLotItemInfoPagingResultVo.setTotal(pagingResult.getTotalRecord());
            resultMap.put("code", "200");
            resultMap.put("sameLotItemInfo", sameLotItemInfoPagingResultVo);
            resultMap.put("baseInfo", baseInfo.get(0));
            return resultMap;
        }

    }

    /**
     * @param @param request
     * @param @param itemSn    参数
     * @return void    返回类型
     * @Description: 物料追溯--查询物料追溯履历
     * @author chs
     * @date 2022年10月26日
     */
    @PostMapping("/getItemSnLogInfo")
    @ResponseBody
    public Object getItemSnLogInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
        PagingResult<Map<String, Object>> pagingResult;
        PagingResultVo<Map<String, Object>> itemSnLogInfoPagingResultVo = new PagingResultVo<Map<String, Object>>();
        //String dataAuth =  HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        String itemSn = (String) map.get("searchInputVal");
        String dataAuth = (String) map.get("dataAuth");
        int offset = (int) map.get("tableAntecedentsoffset");
        int limit = (int) map.get("tableAntecedentslimit");

        Pager pager = Pager.byPage(offset, limit);
        pagingResult = BussItemTrace.getItemSnLogInfo(itemSn, dataAuth, pager);
        BeanUtils.copyProperties(pagingResult, itemSnLogInfoPagingResultVo);
        itemSnLogInfoPagingResultVo.setTotal(pagingResult.getTotalRecord());
        return itemSnLogInfoPagingResultVo;
    }


    /**
     * @param @param request
     * @param @param itemSn    参数
     * @return void    返回类型
     * @Description: 获取物料追溯产品信息
     * @author chs
     * @date 2022年10月26日
     */
    @PostMapping("/getProductInfo")
    @ResponseBody
    public Object getProductInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
        PagingResult<Map<String, Object>> pagingResult;
        PagingResultVo<Map<String, Object>> productInfoPagingResultVo = new PagingResultVo<Map<String, Object>>();
        //String dataAuth =  HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        String itemSn = (String) map.get("searchInputVal");
        String dataAuth = (String) map.get("dataAuth");
        int offset = (int) map.get("tableProductoffset");
        int limit = (int) map.get("tableProductlimit");
        Pager pager = Pager.byPage(offset, limit);
        pagingResult = BussItemTrace.getProductInfo(itemSn, dataAuth, pager);
        BeanUtils.copyProperties(pagingResult, productInfoPagingResultVo);
        productInfoPagingResultVo.setTotal(pagingResult.getTotalRecord());
        return productInfoPagingResultVo;
    }


    /**
     * @param @param request
     * @param @param itemSn    参数
     * @return void    返回类型
     * @Description: 物料追溯--查询物料追溯质量信息
     * @author chs
     * @date 2022年10月26日
     */
    @PostMapping("/getQualityInfo")
    @ResponseBody
    public Object getQualityInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
        PagingResult<Map<String, Object>> pagingResult;
        PagingResultVo<Map<String, Object>> qualityInfoPagingResultVo = new PagingResultVo<Map<String, Object>>();
        //String dataAuth =  HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        String itemSn = (String) map.get("searchInputVal");
        String dataAuth = (String) map.get("dataAuth");
        int offset = (int) map.get("tableQuityoffset");
        int limit = (int) map.get("tableQuitylimit");
        Pager pager = Pager.byPage(offset, limit);
        pagingResult = BussItemTrace.getQualityInfo(itemSn, dataAuth, pager);
        BeanUtils.copyProperties(pagingResult, qualityInfoPagingResultVo);
        qualityInfoPagingResultVo.setTotal(pagingResult.getTotalRecord());
        return qualityInfoPagingResultVo;
    }

    @PostMapping("/outputExcel")
    @ResponseBody
    public Object outputExcel(@RequestBody Map<String, Object> map)
            throws JsonParseException, JsonMappingException, IOException, ExecutionException, InterruptedException {
        HttpServletResponse response = HttpRequestContextHolder.getHttpRequestContext().getResponse();
        ServletOutputStream outputStream = response.getOutputStream();
        String itemSn = (String) map.get("itemSn");
        String dataAuth = (String) map.get("dataAuth");
        // 获取基础表格
        String path = ServiceFacade.getAppToolService().getExtResourcesPath();
        String url = path + "/物料追溯导出.xlsx";
        ExcelWriter excelWriter = EasyExcel.write(outputStream).withTemplate(url).build();

        try {
            DaoSupport daoSupport = ServiceFacade.getDaoSupport();
            // 查询基本信息和查询同批次物料号
            Map<String, Object> itemBaseInfoAndSameLotItemInfo = getItemBaseInfoAndSameLotItemInfo(dataAuth, itemSn);
            Map<String, Object> baseInfo = (Map<String, Object>) itemBaseInfoAndSameLotItemInfo.get("baseInfo");
            List<Map<String, Object>> sameLotItemInfo = (List<Map<String, Object>>) itemBaseInfoAndSameLotItemInfo.get("sameLotItemInfo");
            List<List<Object>> baseInfoExcelDataList = new ArrayList<>();
            List<Object> baseInfoExcelData = new ArrayList<>();
            // 获取数据
            baseInfoExcelData.add(itemSn);
            baseInfoExcelData.add(baseInfo.get("ITEM_CODE"));
            baseInfoExcelData.add(baseInfo.get("ITEM_NAME"));
            baseInfoExcelData.add(baseInfo.get("ITEM_SPEC"));
            baseInfoExcelData.add(baseInfo.get("SUPPLIER_NAME"));
            baseInfoExcelData.add(baseInfo.get("ITEM_LOT"));
            baseInfoExcelData.add(baseInfo.get("ITEM_QTY"));
            baseInfoExcelData.add(baseInfo.get("STATUS_VALUE"));
            baseInfoExcelData.add(baseInfo.get("QC_VALUE"));
            baseInfoExcelData.add(baseInfo.get("PRODUCT_DATE"));
            baseInfoExcelData.add(baseInfo.get("INVALID_DATE"));
            baseInfoExcelData.add(baseInfo.get("INSTOCK_TIME"));
            baseInfoExcelData.add(baseInfo.get("TRACE_CODE"));
            baseInfoExcelDataList.add(baseInfoExcelData);
            // 写入基本信息
            if (CollKit.isNotEmpty(baseInfoExcelDataList)) {
                excelWriter.write(baseInfoExcelDataList, EasyExcel.writerSheet(0).build());
            }

            List<List<Object>> sameLotItemInfoExcelLDataList = new ArrayList<>();
            for (Map<String, Object> sameLotItem : sameLotItemInfo) {
                List<Object> sameLotItemInfoExcelLData = new ArrayList<>();
                // 获取数据
                sameLotItemInfoExcelLData.add(sameLotItem.get("ITEM_SN"));
                sameLotItemInfoExcelLData.add(sameLotItem.get("STATUS_VALUE"));
                sameLotItemInfoExcelLDataList.add(sameLotItemInfoExcelLData);
            }
            // 写入 同批次物料
            if (CollKit.isNotEmpty(sameLotItemInfoExcelLDataList)) {
                excelWriter.write(sameLotItemInfoExcelLDataList, EasyExcel.writerSheet(1).build());
            }

            // 使用多线程优化
            fetchInfo(dataAuth, itemSn, excelWriter);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            excelWriter.finish();
            IoKit.close(outputStream);
        }
        response.setHeader("Content-disposition",
                "attachment; filename=" + java.net.URLEncoder.encode("物料追溯导出", "UTF-8") + ".xlsx");
        response.setContentType("application/msexcel");
        return Result.success();
    }

    public void fetchInfo(String dataAuth, String itemSn, ExcelWriter excelWriter) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        ExecutorService executorService = Executors.newFixedThreadPool(3); // 创建一个包含3个线程的线程池
        try {
            // 定义三个Future
            // 获取履历信息
            Future<List<List<Object>>> coItemSnLogFuture = executorService.submit(() -> {
                // 蔡仁雄，bug：37856，新增单据名称输出
                List<Map<String, Object>> coItemSnLogs = getCoItemSnLogs(dataAuth, itemSn);
                // 整理写入数据
                List<List<Object>> coItemSnLogExcelDataList = new ArrayList<>();
                for (Map<String, Object> coItemSnLog : coItemSnLogs) {
                    ArrayList<Object> coItemSnLogExcelData = new ArrayList<>();
                    coItemSnLogExcelData.add(coItemSnLog.get("OPERATE_TYPE"));
                    coItemSnLogExcelData.add(coItemSnLog.get("DOC_NO"));
                    coItemSnLogExcelData.add(coItemSnLog.get("ITEM_QTY"));
                    coItemSnLogExcelData.add(coItemSnLog.get("TYPE_NAME"));
                    coItemSnLogExcelData.add(DateKit.format((Date) coItemSnLog.get("CREATE_TIME"), "yyyy-MM-dd HH:mm:ss"));
                    coItemSnLogExcelData.add(coItemSnLog.get("EMP_NAME"));
                    coItemSnLogExcelDataList.add(coItemSnLogExcelData);
                }
                return coItemSnLogExcelDataList;
            });

            // 获取产品信息
            Future<ArrayList<List<Object>>> wipItemTraceInfoFuture = executorService.submit(() -> {
                List<Map<String, Object>> wipItemTraceInfos = getWipItemTraceInfos(dataAuth, itemSn);
                // 整理写入数据
                ArrayList<List<Object>> wipItemTraceInfoExcelDataList = new ArrayList<>();
                for (Map<String, Object> wipItemTraceInfo : wipItemTraceInfos) {
                    ArrayList<Object> wipItemTraceInfoExcelData = new ArrayList<>();
                    wipItemTraceInfoExcelData.add(wipItemTraceInfo.get("PRO_SN"));
                    wipItemTraceInfoExcelData.add(wipItemTraceInfo.get("MO_NUMBER"));
                    wipItemTraceInfoExcelData.add(wipItemTraceInfo.get("PROJECT_NO"));
                    wipItemTraceInfoExcelData.add(wipItemTraceInfo.get("ITEM_CODE"));
                    wipItemTraceInfoExcelDataList.add(wipItemTraceInfoExcelData);
                }
                return wipItemTraceInfoExcelDataList;
            });

            // 获取质量信息
            Future<ArrayList<List<Object>>> qualityInfoFuture = executorService.submit(() -> {
                List<Map<String, Object>> qualityInfoList = getQualityInfoList(dataAuth, itemSn);
                // 整理写入数据
                ArrayList<List<Object>> qualityInfoExcelDataList = new ArrayList<>();
                for (Map<String, Object> qualityInfo : qualityInfoList) {
                    ArrayList<Object> qualityInfoExcelData = new ArrayList<>();
                    qualityInfoExcelData.add(qualityInfo.get("DOC_NO"));
                    qualityInfoExcelData.add(qualityInfo.get("TEST_STEP_NAME"));
                    qualityInfoExcelData.add(qualityInfo.get("SAMPLE_TYPE_NAME"));
                    qualityInfoExcelData.add(qualityInfo.get("STATUS_NAME"));
                    qualityInfoExcelData.add(qualityInfo.get("TEST_RESULT_NAME"));
                    qualityInfoExcelData.add(qualityInfo.get("CUST_NAME"));
                    qualityInfoExcelData.add(qualityInfo.get("SUPPLIER_NAME"));
                    qualityInfoExcelData.add(qualityInfo.get("SEND_USER_NAME"));
                    qualityInfoExcelData.add(qualityInfo.get("SEND_END_TIME"));
                    qualityInfoExcelDataList.add(qualityInfoExcelData);
                }
                return qualityInfoExcelDataList;
            });

            // 等待所有任务完成并获取结果
            List<List<Object>> coItemSnLogExcelDataList = coItemSnLogFuture.get();
            // 写入Excel
            if (CollKit.isNotEmpty(coItemSnLogExcelDataList)) {
                excelWriter.write(coItemSnLogExcelDataList, EasyExcel.writerSheet(2).build());
            }
            ArrayList<List<Object>> wipItemTraceInfoExcelDataList = wipItemTraceInfoFuture.get();
            // 写入Excel
            if (CollKit.isNotEmpty(wipItemTraceInfoExcelDataList)) {
                excelWriter.write(wipItemTraceInfoExcelDataList, EasyExcel.writerSheet(3).build());
            }
            ArrayList<List<Object>> qualityInfoExcelDataList = qualityInfoFuture.get();
            // 写入Excel
            if (CollKit.isNotEmpty(qualityInfoExcelDataList)) {
                excelWriter.write(qualityInfoExcelDataList, EasyExcel.writerSheet(4).build());
            }
        } catch (Exception e) {
            LOGGER.error("物料追溯导出异常=={}",e);
        } finally {
            // 关闭线程池
            executorService.shutdown();
        }
    }

    private List<Map<String, Object>> getWipItemTraceInfos(String dataAuth, String itemSn) {
        String sql = "SELECT\n" +
                "\tTWITI.PRO_SN ,\n" +
                "\tTWITI.MO_NUMBER ,\n" +
                "\tTPPB.PROJECT_NO ,\n" +
                "\tTCI.ITEM_CODE \n" +
                "FROM\n" +
                "\tT_WIP_ITEM_TRACE_INFO TWITI\n" +
                "LEFT JOIN T_PM_MO_BASE TPMB ON\n" +
                "\tTPMB.MO_NUMBER = TWITI.MO_NUMBER\n" +
                "LEFT JOIN T_PM_PROJECT_BASE TPPB ON \n" +
                "\tTPPB.ID = TPMB.PROJECT_ID \n" +
                "LEFT JOIN T_CO_ITEM TCI ON\n" +
                "\tTCI.ID = TWITI.ITEM_CODE_ID\n" +
                "WHERE\n" +
                "\t1 = 1 ";
        String sqlTable = "TWITI";
        return getSqlDataMapList(dataAuth, itemSn, sql, sqlTable);
    }

    private List<Map<String, Object>> getCoItemSnLogs(String dataAuth, String itemSn) {
        // 蔡仁雄，bug：37856，新增单据名称输出
        String sql = "SELECT DISTINCT \n" +
                "\tTCISL.OPERATE_TYPE ,\n" +
                "\tTCISL.DOC_NO ,\n" +
                "\tTCISL.ITEM_QTY ,\n" +
                "\tTWDT.TYPE_SN ,\n" +
                "\tTWDT.TYPE_NAME ,\n" +
                "\tTCISL.CREATE_TIME ,\n" +
                "\tTCISL.EMP_NAME \n" +
                "FROM\n" +
                "\tT_CO_ITEM_SN_LOG TCISL\n" +
                "LEFT JOIN T_WMS_DOC_TYPE TWDT ON\n" +
                "\tTWDT.TYPE_SN = TCISL.DOC_TYPE\n" +
                "\tAND TWDT.DATA_AUTH = TCISL.DATA_AUTH\n" +
                "WHERE 1=1 ";
        String sqlTable = "TCISL";
        return getSqlDataMapList(dataAuth, itemSn, sql, sqlTable);
    }

    private static List<Map<String, Object>> getSqlDataMapList(String dataAuth, String itemSn, String sql, String sqlTable) {
        List<Map<String, Object>> mapList;
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        if (StrKit.isNotBlank(dataAuth)) {
            sql += "AND " + sqlTable + ".DATA_AUTH = ? AND " + sqlTable + ".ITEM_SN = ? ";
            mapList = daoSupport.queryForMapList(sql, new Object[]{dataAuth, itemSn});
        } else {
            sql += "AND " + sqlTable + ".ITEM_SN = ? ";
            mapList = daoSupport.queryForMapList(sql, new Object[]{itemSn});
        }

        return convertMapListKey(mapList, MapKeyCaseEnum.UPPER);
    }

    /**
     * 功能描述：获取质量信息
     *
     * @param dataAuth 组织机构
     * @param itemSn   项目sn
     * @return {@link List }<{@link Map }<{@link String }, {@link Object }>>
     * @author ztf
     * @date 2024/02/20
     */
    private List<Map<String, Object>> getQualityInfoList(String dataAuth, String itemSn) {
        List<Map<String, Object>> mapList;
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT\n" +
                "\tDISTINCT T.DOC_NO DOC_NO,\n" +
                "\tT2.VALUE TEST_STEP_NAME,\n" +
                "\tT3.VALUE SAMPLE_TYPE_NAME,\n" +
                "\tT4.VALUE STATUS_NAME,\n" +
                "\tT1.ITEM_SN,\n" +
                "\tT5.VALUE TEST_RESULT_NAME,\n" +
                "\tT6.CUSTOMER CUST_NAME,\n" +
                "\tT7.SUPPLIER_NAME SUPPLIER_NAME,\n" +
                "\tT8.NAME || '(' || T8.LOGIN_NAME || ')' SEND_USER_NAME,\n" +
                "\tTO_CHAR(T.SEND_END_TIME, 'YYYY-MM-DD HH24:MI:SS') SEND_END_TIME,\n" +
                "\tT.DATA_AUTH,\n" +
                "\tT.CREATE_USER,\n" +
                "\tT.DEPT_ID\n" +
                "FROM\n" +
                "\tT_QM_INSPECT_INFO T\n" +
                "LEFT JOIN T_QM_INSPECT_PARENT_INFO T1 ON\n" +
                "\tT1.DOC_ID = T.ID\n" +
                "LEFT JOIN SY_DICT_VAL T2 ON\n" +
                "\tT2.CODE = T.TEST_STEP\n" +
                "\tAND T2.DICT_CODE = 'TEST_STEP'\n" +
                "LEFT JOIN SY_DICT_VAL T3 ON\n" +
                "\tT3.CODE = T.SAMPLE_TYPE\n" +
                "\tAND T3.DICT_CODE = 'SAMPLE_TYPE'\n" +
                "LEFT JOIN SY_DICT_VAL T4 ON\n" +
                "\tT4.CODE = T.STATUS\n" +
                "\tAND T4.DICT_CODE = 'LIST_FLAG'\n" +
                "LEFT JOIN SY_DICT_VAL T5 ON\n" +
                "\tT5.CODE = T.TEST_RESULT\n" +
                "\tAND T5.DICT_CODE = 'TEST_RESULT'\n" +
                "LEFT JOIN T_CO_CUSTOMER T6 ON\n" +
                "\tT.CUST_ID = T6.ID\n" +
                "LEFT JOIN T_CO_SUPPLIER T7 ON\n" +
                "\tT.SUPPLIER_ID = T7.ID\n" +
                "\tAND T7.DATA_AUTH = T.DATA_AUTH\n" +
                "LEFT JOIN SY_USER T8 ON\n" +
                "\tT8.ID = T.SEND_USER ";
        if (StrKit.isNotBlank(dataAuth)) {
            sql += "WHERE T.DATA_AUTH = ? AND T1.ITEM_SN = ?";
            mapList = daoSupport.queryForMapList(sql, new Object[]{dataAuth, itemSn});
        } else {
            sql += "WHERE T1.ITEM_SN = ?";
            mapList = daoSupport.queryForMapList(sql, new Object[]{itemSn});
        }
        return convertMapListKey(mapList, MapKeyCaseEnum.UPPER);
    }


    /**
     * 功能描述：查询基本信息和查询同批次物料号
     *
     * @param dataAuth 组织机构
     * @param itemSn   物料SN
     * @return {@link Map }<{@link String }, {@link Object }>
     * @author ztf
     * @date 2024/02/20
     */
    public Map<String, Object> getItemBaseInfoAndSameLotItemInfo(String dataAuth, @NotNull String itemSn) {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        List<Map<String, Object>> baseInfo = BussItemTrace.getItemBaseInfo(itemSn, dataAuth);
        if (CollKit.isNotEmpty(baseInfo)) {
            String itemLot = (String) baseInfo.get(0).get("ITEM_LOT");
            String itemCodeId = (String) baseInfo.get(0).get("ITEM_CODE_ID");
            List<Map<String, Object>> sameLotItemInfo = getSameLotItemInfo(itemCodeId, itemLot, dataAuth);
            resultMap.put("sameLotItemInfo", sameLotItemInfo);
        } else {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("未获取到物料基本信息和同批次物料", "default_module"));
        }
        resultMap.put("baseInfo", baseInfo.get(0));
        return resultMap;
    }

    /**
     * 功能描述：获取相同批次项目信息
     *
     * @param itemCodeId 物料ID
     * @param itemLot    批次
     * @param dataAuth   组织机构
     * @return {@link List }<{@link Map }<{@link String }, {@link Object }>>
     * @author ztf
     * @date 2024/02/20
     */
    public List<Map<String, Object>> getSameLotItemInfo(String itemCodeId, String itemLot, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = " SELECT  T.ITEM_SN \"ITEM_SN\",T.STATUS \"STATUS\",SDV.VALUE AS \"STATUS_VALUE\" FROM T_WMS_STOCK_INFO T\r\n"
                + " LEFT JOIN SY_DICT_VAL SDV ON T.STATUS = SDV.CODE AND SDV.DICT_CODE='ITEM_SN_STATUS' \r\n"
                + " WHERE  T.ITEM_LOT=? AND T.ITEM_CODE_ID = ?  ";
        List<Map<String, Object>> mapList;
        if (StrKit.isNotBlank(dataAuth)) {
            sql += "AND T.DATA_AUTH =?";
            mapList = daoSupport.queryForMapList(sql, new Object[]{itemLot, itemCodeId, dataAuth});
        } else {
            mapList = daoSupport.queryForMapList(sql, new Object[]{itemLot, itemCodeId});
        }
        return mapList;
    }

    /**
     * 将给定的mapList中的每个map的key进行大小写转换，返回转换后的mapList
     * ztf 2024年1月26日
     *
     * @param mapList  需要转换的map列表
     * @param caseEnum 转换类型，可选值为大写、小写
     * @param <V>      map中value的类型
     * @return 转换后的mapList
     */
    public static <V> List<Map<String, V>> convertMapListKey(List<Map<String, V>> mapList, MapKeyCaseEnum caseEnum) {
        if (CollKit.isEmpty(mapList)) {
            return mapList;
        }

        List<Map<String, V>> convertedList = new ArrayList<>();
        for (Map<String, V> map : mapList) {
            if (MapKit.isEmpty(map)) {
                convertedList.add(map);
            } else {
                Map<String, V> convertedMap = MapKit.convertMapKey(map, caseEnum);
                convertedList.add(convertedMap);
            }
        }
        return convertedList;
    }
}
