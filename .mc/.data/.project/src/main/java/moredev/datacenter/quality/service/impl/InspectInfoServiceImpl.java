/**
 *
 */
package moredev.datacenter.quality.service.impl;


import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.datacenter.quality.dao.InspectInfoDao;
import moredev.datacenter.quality.service.InspectInfoService;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

/**
 * @ClassName: InspectInfoServiceImpl //类名
 * @Description: 检验单信息Service类 //描述
 * @Authour: gjx
 * @Data: 2024/2/6 14:12
 */
@Service
public class InspectInfoServiceImpl extends BaseServiceImpl<QmInspectInfo> implements InspectInfoService {


    @Autowired
    private InspectInfoDao inspectInfoDao;


    /*
     * @description: 导出Excel
     * @param proSn
     * @param dataAuth
     * @return: java.lang.Object
     * @author: gjx
     * @time: 2024/2/6 14:14
     */
    @Override
    public Object exportExcel(String docNo1, String dataAuth, String itemCode) {
        String docNo = StrKit.toString(docNo1);//检验单号
        List<Map<String, Object>> dataList;
        List<Map<String, Object>> itemList = InspectInfoDao.getInspectByItem(itemCode, dataAuth);
//		String sqlWhere = null;
//		Object[] obj = new Object[itemList.size()+1];
//		for(int i=0;i<itemList.size();i++){
//			if(sqlWhere == null){
//				sqlWhere = "?";
//			}else{
//				sqlWhere =  sqlWhere + "," + "?";
//			}
//			obj[i] = String.valueOf(itemList.get(i).get("DOC_NO"));
//		}
//		obj[itemList.size()]=dataAuth;
//		String totalCountSql = "";
//		String dbType = ServiceFacade.getDaoSupport().getDbType().getName();
//		if ("oracle".equals(dbType) || "dm".equals(dbType)) {
//			totalCountSql = " SELECT\r\n" +
//					"	COUNT(REGEXP_SUBSTR( TC1.ERROR_CODE, '[^,]+', 1, l )) ERRORCODE\r\n" +
//					"FROM\r\n" +
//					"	T_QM_INSPECT_ITEM_INFO TC1\r\n" +
//					"LEFT JOIN T_QM_INSPECT_INFO T3 ON\r\n" +
//					"	T3.ID = TC1.DOC_ID, \r\n" +
//					"	(\r\n" +
//					"	SELECT\r\n" +
//					"		LEVEL l\r\n" +
//					"	FROM\r\n" +
//					"		DUAL\r\n" +
//					"	CONNECT BY\r\n" +
//					"		LEVEL <= 100 ) b\r\n" +
//					"WHERE\r\n" +
//					"	T3.DOC_NO IN ( " + sqlWhere + " ) AND  \r\n" +
//					"	TC1.DATA_AUTH = ?\r\n" +
//					"	AND l <= LENGTH(TC1.ERROR_CODE) - LENGTH( REPLACE ( TC1.ERROR_CODE, ',', '' ) )+ 1";
//		}else {
//			totalCountSql = "SELECT\r\n" +
//					"    COUNT(substrings) AS ERRORCODE\r\n" +
//					"FROM\r\n" +
//					"    T_QM_INSPECT_ITEM_INFO TC1\r\n" +
//					"LEFT JOIN \r\n" +
//					"    T_QM_INSPECT_INFO T3 ON T3.ID = TC1.DOC_ID\r\n" +
//					"CROSS JOIN\r\n" +
//					"    GENERATE_SERIES(1, 100) AS b(l)\r\n" +
//					"CROSS JOIN LATERAL\r\n" +
//					"    REGEXP_MATCHES(TC1.ERROR_CODE, '[^,]+', 'g') AS substrings\r\n" +
//					"WHERE\r\n" +
//					"  T3.DOC_NO IN ( " + sqlWhere + " ) \r\n" +
//					"  AND TC1.DATA_AUTH = ? \r\n" +
//					"  AND b.l <= LENGTH(TC1.ERROR_CODE) - LENGTH(REPLACE(TC1.ERROR_CODE, ',', '')) + 1;";
//		}

//		List<Map<String, Object>> totalCountList =  ServiceFacade.getDaoSupport().queryForMapList(totalCountSql,obj);
//		String totalCount;
//		totalCount = StrKit.toString(totalCountList.get(0).get("ERRORCODE"));
//		Object errorCodeObj = totalCountList.get(0).get("ERRORCODE");
//		if (errorCodeObj != null) {
//		    totalCount = String.valueOf(errorCodeObj);
//		} else {
//		    // 处理获取到空值的情况
//		    totalCount = "1";  // 或者使用其他默认值
//		}
        //获取检验阶别
        int testStep = inspectInfoDao.getTestStep(docNo, dataAuth);
        //检验单基本信息
        List<Map<String, Object>> inspectInfoList;
        if (testStep == 2 || testStep == 3) {
            inspectInfoList = inspectInfoDao.getBasicInspectInfoMsg(docNo, dataAuth);
        } else {
            inspectInfoList = inspectInfoDao.getIqcBasicInspectInfoMsg(docNo, dataAuth);
        }
        //蔡仁雄，bug：36459，数据单值代码翻译
        //样本检测信息
        List<Map<String, Object>> sampDetByDocNoList = inspectInfoDao.getSampDetByDocNoInfoMsg(docNo, dataAuth);
        //同物料检验单号信息
        List<Map<String, Object>> inspectByItemList;
        if (testStep == 2 || testStep == 3) {
            inspectByItemList = inspectInfoDao.getInspectByItemInfoMsg(itemCode, dataAuth);
        } else {
            inspectByItemList = inspectInfoDao.getIqcInspectByItemInfoMsg(itemCode, dataAuth);
        }
        //样本信息 
        List<Map<String, Object>> sampleByDocNoList;
        if (testStep == 2 || testStep == 3) {
            sampleByDocNoList = inspectInfoDao.getSampleByDocNoInfoMsg(docNo, dataAuth);
        } else {
            sampleByDocNoList = inspectInfoDao.getIqcSampleByDocNoInfoMsg(docNo, dataAuth);
        }
        //检验不良排行
        List<Map<String, Object>> errorEchartDatetList = inspectInfoDao.getErrorEchart(itemList, dataAuth);
        List<Map<String, Object>> errorEchartList = new ArrayList<>();
        double oneCount;
        double totalCount = 0;
        String per;
        String errorName;
        DecimalFormat df = new DecimalFormat("#.00");
        for (int i = 0; i < errorEchartDatetList.size(); i++) {
            if (i == 10) {
                break;
            }
            oneCount = Double.parseDouble(String.valueOf(errorEchartDatetList.get(i).get("ERROR_QTY")));
            totalCount = totalCount + oneCount;
        }
        for (int i = 0; i < errorEchartDatetList.size(); i++) {
            if (i == 10) {
                break;
            }
            oneCount = Double.parseDouble(String.valueOf(errorEchartDatetList.get(i).get("ERROR_QTY")));
            errorName = String.valueOf(errorEchartDatetList.get(i).get("ERROR_NAME"));
            if (totalCount == 0) {
                per = "0.00";
            } else {
                per = df.format((oneCount / totalCount) * 100);
            }

            Map<String, Object> resMap = new HashMap<>();
            resMap.put("不良名称", errorName);
            resMap.put("不良数量", oneCount);
            resMap.put("百分比", per + "%");
            errorEchartList.add(resMap);
        }

        try {
            // Create a new workbook
            XSSFWorkbook workbook = new XSSFWorkbook();

            // Create a style for the header row
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Export processList to sheet1
            if (!CollectionUtils.isEmpty(inspectInfoList)) {
                Sheet sheet1 = workbook.createSheet("检验单基本信息");
                // Create the header row
                Row headerRow = sheet1.createRow(0);
                int headerIndex = 0;
                for (String key : inspectInfoList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : inspectInfoList) {
                    Row row = sheet1.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export processList to sheet2
            if (!CollectionUtils.isEmpty(sampDetByDocNoList)) {
                Sheet sheet1 = workbook.createSheet("样本检测信息");
                // Create the header row
                Row headerRow = sheet1.createRow(0);
                int headerIndex = 0;
                for (String key : sampDetByDocNoList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : sampDetByDocNoList) {
                    Row row = sheet1.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export processList to sheet3
            if (!CollectionUtils.isEmpty(sampleByDocNoList)) {
                Sheet sheet1 = workbook.createSheet("样本信息");
                // Create the header row
                Row headerRow = sheet1.createRow(0);
                int headerIndex = 0;
                for (String key : sampleByDocNoList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : sampleByDocNoList) {
                    Row row = sheet1.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export processList to sheet4
            if (!CollectionUtils.isEmpty(errorEchartList)) {
                Sheet sheet1 = workbook.createSheet("检验不良排行");
                // Create the header row
                Row headerRow = sheet1.createRow(0);
                int headerIndex = 0;
                for (String key : errorEchartList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : errorEchartList) {
                    Row row = sheet1.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export processList to sheet5
            if (!CollectionUtils.isEmpty(inspectByItemList)) {
                Sheet sheet1 = workbook.createSheet("同物料检验单号信息");
                // Create the header row
                Row headerRow = sheet1.createRow(0);
                int headerIndex = 0;
                for (String key : inspectByItemList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : inspectByItemList) {
                    Row row = sheet1.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            HttpServletResponse response = HttpRequestContextHolder.getHttpRequestContext().getResponse();
            OutputStream fos = response.getOutputStream();
            InputStream inputStream = workbook.getPackagePart().getInputStream();
            response.reset();
            response.setHeader("Content-disposition",
                    "attachment; filename=" + java.net.URLEncoder.encode("检验单信息.xlsx", "UTF-8"));
            response.setContentType("application/msexcel");
            workbook.write(fos);
            fos.close();
            inputStream.close();
            response.reset();


        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return Result.success(ServiceFacade.getMessageSource().getProText("导出成功", "default_module"));
    }
}
