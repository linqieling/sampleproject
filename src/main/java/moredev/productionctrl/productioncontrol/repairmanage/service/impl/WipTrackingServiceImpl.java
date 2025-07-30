package moredev.productionctrl.productioncontrol.repairmanage.service.impl;


import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.datacenter.production.dao.WipKeypInfoDao;
import moredev.datacenter.production.dao.WipStationItemDao;
import moredev.productionctrl.empmanage.dao.EmpDutyInfoDao;
import moredev.productionctrl.productioncontrol.repairmanage.dao.WipDetailDao;
import moredev.productionctrl.productioncontrol.repairmanage.dao.WipRepairDao;
import moredev.productionctrl.productioncontrol.repairmanage.dao.WipTrackingDao;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.productionctrl.productioncontrol.repairmanage.service.WipTrackingService;
import moredev.qmsinfo.qualityrestriction.dao.QmInspectInfoDao;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: WipTrackingServiceImpl //类名
 * @Description: 产品在制表Service实现类 //描述
 * @Authour: fxy
 * @Data: 2023/4/7 9:47
 */
@Service
public class WipTrackingServiceImpl extends BaseServiceImpl<WipTracking> implements WipTrackingService {
    @Autowired
    private WipTrackingDao wipTrackingDao;
    @Autowired
    private WipDetailDao wipDetailDao;
    @Autowired
    private EmpDutyInfoDao empDutyInfoDao;
    @Autowired
    private WipKeypInfoDao wipKeypInfoDao;
    @Autowired
    private WipStationItemDao wipStationItemDao;
    @Autowired
    private QmInspectInfoDao qmInspectInfoDao;
    @Autowired
    private WipRepairDao wipRepairDao;
  
    /* 
     * @description:产品追溯--产品SN信息
     * @param proSn
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/4/7 9:54
     */
    @Override
    public Object getProSnMsg(String proSn, String dataAuth) {
        List<Map<String, Object>> resList = wipTrackingDao.getProSnMsg(proSn,dataAuth);
        if (CollectionUtils.isEmpty(resList)){
            return Result.fail(ServiceFacade.getMessageSource().getProText("该产品Sn没有信息","default_module"));
        }
        if (resList.size() > 1){
            return Result.fail(ServiceFacade.getMessageSource().getProText("该产品Sn信息大于1,信息有误","default_module"));
        }
        return Result.success("获取成功",resList);
    }
    /*
     * @description: 导出Excel
     * @param proSn
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/4/10 14:13
     */
    @Override
    public Object exportExcel(String proSn1,String numberAr, String dataAuth) {
        String proSn = StrKit.toString(proSn1);//产品SN
        String numberArr = StrKit.toString(numberAr); //制令单单号
        String[] numbers = {};
        if (StringUtils.isNotBlank(numberArr)) {
            numbers = numberArr.split(",");
        }
        //产品SN基础信息
        List<Map<String, Object>> proSnList = wipTrackingDao.getBaseProSnMsg(proSn, dataAuth);
        //产品批次信息
        List<Map<String, Object>> proLotList = wipTrackingDao.getProLotMsg(proSn, dataAuth);
        //制程信息
        List<Map<String, Object>> processList = wipDetailDao.getProcesses(proSn, dataAuth);
        //查询人员信息
        List<Map<String, Object>> empList = empDutyInfoDao.getEmpInfo(numbers, dataAuth);
        //物料信息
        List<Map<String, Object>> snList = new ArrayList<Map<String, Object>>();
        snList = wipKeypInfoDao.getProSnTreeInfo(proSn, null, "Y", dataAuth);
        snList = selectTree(snList, dataAuth);
        String keypSn = proSn;
        for (Map snMap : snList) {
            if (StringUtils.isBlank(keypSn)) {
                keypSn = StrKit.toString(snMap.get("id"));
            } else {
                keypSn += "," + StrKit.toString(snMap.get("id"));
            }
        }
        String[] proSns = keypSn.split(",");
        List<Map<String, Object>> itemList = wipStationItemDao.getItemTable(proSns, dataAuth);
        //获取品质单号
        List<Map<String, Object>> inspectList = ServiceFacade.getDaoSupport().queryForMapList(
                "SELECT DOC_ID FROM   T_QM_INSPECT_PARENT_INFO where  ITEM_SN = ? AND DATA_AUTH =?", proSn, dataAuth);
        String docId = ""; 
        //質量信息
        if (inspectList != null && !inspectList.isEmpty()) {
            docId = StrKit.toString(inspectList.get(0).get("DOC_ID"));
        }
        List<Map<String, Object>> inspectMsgList = qmInspectInfoDao.queryInspectMsg(docId, dataAuth);
        //维修
        List<Map<String, Object>> repairList = wipRepairDao.getWipRepairMsg(proSn, dataAuth);
        //设备
        List<Map<String, Object>> deviceList = wipDetailDao.getDevice(proSn, dataAuth);
        //Feeder
        List<Map<String, Object>> feederList = wipStationItemDao.getFedder(proSn, dataAuth);
        //仓库作业记录
   List<Map<String, Object>> coItemSnLogList = getCoItemSnLog(proSn, dataAuth);
   List<Map<String, Object>> wipDcItemInfoList = getWipDcItemInfo(proSn, dataAuth);
        try {
            // Create a new workbook
            XSSFWorkbook workbook = new XSSFWorkbook();

            // Create a style for the header row
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Export processList to sheet1
            if (!CollectionUtils.isEmpty(proSnList)) {
                Sheet sheet1 = workbook.createSheet("产品sn基础信息");
                // Create the header row
                Row headerRow = sheet1.createRow(0);
                int headerIndex = 0;
                for (String key : proSnList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : proSnList) {
                    Row row = sheet1.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }
            
            // Export processList to sheet2
            if (!CollectionUtils.isEmpty(proLotList)) {
                Sheet sheet1 = workbook.createSheet("产品批次信息");
                // Create the header row
                Row headerRow = sheet1.createRow(0);
                int headerIndex = 0;
                for (String key : proLotList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : proLotList) {
                    Row row = sheet1.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }
            
            // Export processList to sheet3
            if (!CollectionUtils.isEmpty(processList)) {
                Sheet sheet1 = workbook.createSheet("制程信息");
                // Create the header row
                Row headerRow = sheet1.createRow(0);
                int headerIndex = 0;
                for (String key : processList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : processList) {
                    Row row = sheet1.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export empList to sheet4
            if (!CollectionUtils.isEmpty(empList)) {
                Sheet sheet2 = workbook.createSheet("人员信息");
                // Create the header row
                Row headerRow = sheet2.createRow(0);
                int headerIndex = 0;
                for (String key : empList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : empList) {
                    Row row = sheet2.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export itemList to sheet5
            if (!CollectionUtils.isEmpty(itemList)) {
            	
                Sheet sheet3 = workbook.createSheet("物料信息");
                // Create the header row
                Row headerRow = sheet3.createRow(0);
                int headerIndex = 0;
                for (String key : itemList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : itemList) {
                    Row row = sheet3.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export inspectMsgList to sheet6
            if (!CollectionUtils.isEmpty(inspectMsgList)) {
                Sheet sheet4 = workbook.createSheet("质量信息");
                // Create the header row
                Row headerRow = sheet4.createRow(0);
                int headerIndex = 0;
                for (String key : inspectMsgList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : inspectMsgList) {
                    Row row = sheet4.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export repairList to sheet7
            if (!CollectionUtils.isEmpty(repairList)) {
                Sheet sheet5 = workbook.createSheet("关键件信息");
                // Create the header row
                Row headerRow = sheet5.createRow(0);
                int headerIndex = 0;
                for (String key : repairList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : repairList) {
                    Row row = sheet5.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export deviceList to sheet8
            if (!CollectionUtils.isEmpty(deviceList)) {
                Sheet sheet6 = workbook.createSheet("设备信息");
                // Create the header row
                Row headerRow = sheet6.createRow(0);
                int headerIndex = 0;
                for (String key : deviceList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : deviceList) {
                    Row row = sheet6.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }

            // Export feederList to sheet9
            if (!CollectionUtils.isEmpty(feederList)) {
                Sheet sheet7 = workbook.createSheet("辅具制具信息");
                // Create the header row
                Row headerRow = sheet7.createRow(0);
                int headerIndex = 0;
                for (String key : feederList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : feederList) {
                    Row row = sheet7.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }
            // Export coItemSnLogList to sheet10
            if (!CollectionUtils.isEmpty(coItemSnLogList)) {
                Sheet sheet8 = workbook.createSheet("仓库作业信息");
                // Create the header row
                Row headerRow = sheet8.createRow(0);
                int headerIndex = 0;
                for (String key : coItemSnLogList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : coItemSnLogList) {
                    Row row = sheet8.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }
            // Export coItemSnLogList to sheet11
            if (!CollectionUtils.isEmpty(wipDcItemInfoList)) {
                Sheet sheet9 = workbook.createSheet("数采作业信息");
                // Create the header row
                Row headerRow = sheet9.createRow(0);
                int headerIndex = 0;
                for (String key : wipDcItemInfoList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : wipDcItemInfoList) {
                    Row row = sheet9.createRow(rowIndex++);
                    int cellIndex = 0;
                    for (String key : map.keySet()) {
                        Cell cell = row.createCell(cellIndex++);
                        cell.setCellValue(StrKit.toString(map.get(key)));
                    }
                }
            }
//            if (workbook.getNumberOfSheets() > 0) {
//                Sheet sheet = workbook.getSheetAt(0);
//                if (!(sheet.getPhysicalNumberOfRows() > 0)) {
//                    // workbook中没有数据
//                    return Result.fail(ServiceFacade.getMessageSource().getProText("导出无数据","default_module"));
//                }
//            } else {
//                // workbook中没有数据
//                return Result.fail(ServiceFacade.getMessageSource().getProText("导出无数据","default_module"));
//            }
            // Export the workbook with the name "产品追溯的Excel表格"
            HttpServletResponse response = HttpRequestContextHolder.getHttpRequestContext().getResponse();
            OutputStream fos = response.getOutputStream();
            InputStream inputStream = workbook.getPackagePart().getInputStream();
            response.reset();
            response.setHeader("Content-disposition",
                    "attachment; filename=" + java.net.URLEncoder.encode("产品追溯.xlsx", "UTF-8"));
           // response.setContentType("application/vnd.ms-excel");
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
        return Result.success(ServiceFacade.getMessageSource().getProText("导出成功","default_module"));
    }
    /*
     * @description:
     * @param proSn
     * @param resList
     * @param dataAuth
     * @return: java.util.List<java.util.Map<java.lang.String,java.lang.Object>>
     * @author: fxy
     * @time: 2023/4/6 17:44
     */
    public List<Map<String, Object>> selectTree(List<Map<String, Object>> resList, String dataAuth) {
        for (Map<String, Object> map : resList) {
            map.put("id",map.get("KEYP_SN"));
            map.put("key",map.get("KEYP_SN"));
            map.put("title",map.get("KEYP_SN"));
            map.put("value",map.remove("KEYP_SN"));
            map.put("parent",map.remove("PRO_SN"));
            List<Map<String, Object>> list = wipKeypInfoDao.getProSnTreeInfo(StrKit.toString(map.get("id")), null, "Y", dataAuth);
            if (org.apache.commons.collections.CollectionUtils.isNotEmpty(list)){
                list = selectTree(list,dataAuth);
                resList.addAll(list);
            }
        }
        return resList;
    }
    
    public List<Map<String, Object>> getCoItemSnLog(String proSn, String dataAuth) {
    	String itemSnLogSql="SELECT SN.OPERATE_TYPE AS 作业类型,SN.ITEM_QTY AS 物料数量 , DOC.TYPE_NAME AS 单据类型,SN.CREATE_TIME AS 作业时间 ,SN.EMP_NAME AS 作业人员\r\n" + 
    			"from 	\r\n" + 
    			"T_CO_ITEM_SN_LOG SN\r\n" + 
    			"LEFT JOIN T_WMS_DOC_TYPE DOC ON SN.DOC_TYPE = DOC.TYPE_SN\r\n"+
    			"WHERE SN.ITEM_SN=:proSn \r\n "+
    			"AND SN.DATA_AUTH=:dataAuth"
    			;
    	 DaoSupport daoSupport = ServiceFacade.getDaoSupport();
         Map<String,Object> paramMap = new HashMap<>();
         paramMap.put("proSn",proSn);
         paramMap.put("dataAuth",dataAuth);
         List<Map<String, Object>> list = daoSupport.queryForMapList(itemSnLogSql,paramMap);
         return list;
		
		
	}
    public List<Map<String, Object>> getWipDcItemInfo(String proSn, String dataAuth) {
    	String wipDcItemInfoSql="SELECT coGroup.GROUP_NAME AS 数采工序,\r\n" + 
    			"       wipDc.ITEM_NAME AS 数采项目,\r\n" + 
    			"       wipDc.FIXED_VALUE AS 数采值,\r\n" + 
    			"       dept.Name AS 单位,\r\n" + 
    			"       suser.Name AS 作业人员,\r\n" + 
    			"       wipDc.CREATE_TIME AS 作业时间			 \r\n" + 
    			"FROM T_WIP_DC_ITEM_INFO wipDc\r\n" + 
    			"LEFT JOIN T_CO_GROUP coGroup ON wipDc.GROUP_ID = coGroup.ID\r\n" + 
    			"LEFT JOIN SY_USER suser ON suser.ID = wipDc.CREATE_USER\r\n" + 
    			"LEFT JOIN SY_DEPT dept ON dept.ID = wipDc.DEPT_ID\r\n"+
    			"WHERE wipDc.PRO_SN=:proSn \r\n "+
    			"AND wipDc.DATA_AUTH=:dataAuth"
    			;
    	 DaoSupport daoSupport = ServiceFacade.getDaoSupport();
         Map<String,Object> paramMap = new HashMap<>();
         paramMap.put("proSn",proSn);
         paramMap.put("dataAuth",dataAuth);
         List<Map<String, Object>> list = daoSupport.queryForMapList(wipDcItemInfoSql,paramMap);
         return list;
		
		
	}
}
