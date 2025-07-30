package moredev.datacenter.warehousedata.web.controller;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONObject;  
import org.json.JSONArray;  
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import net.bytebuddy.asm.Advice.This;
import cn.hutool.core.date.DateUtil;
import moredev.datacenter.quality.dao.InspectInfoDao;
import moredev.datacenter.warehousedata.dao.GetInventoryStatisDao;
import moredev.datacenter.warehousedata.dao.StockTurnoverDao;
import moredev.datacenter.warehousedata.service.GetInventoryStatis;
import sun.misc.BASE64Decoder;

@RestController
@RequestMapping("/webmvc/api/getInventoryStatis")
public class GetInventoryStatisController {
	

	private static Logger logging = LoggerFactory.getLogger(This.class);
	/**Base64转pdf
	 * @param context
	 * @return
	 */
	@PostMapping("/enCode")
	public Object test(ModelRequestContext context,HttpServletResponse  response){
		String base64Content="" ;
		String filePath ="";
    	try {
    	//获取 请求  响应
		HttpRequestContext context1 = HttpRequestContextHolder.getHttpRequestContext();
		String requestPostData = context1.getRequestPostData();
		JSONObject jsonObject = new JSONObject(requestPostData);
		Map<String,Object> map =  new HashMap<>();
		for(Object key:jsonObject.keySet()) {
			String name = key.toString();
			map.put(name, jsonObject.get(name));
		}
		
		
		//
    	 filePath =map.containsKey("filePath")?StrKit.toString(map.get("filePath")) : "1.pdf";
    	 if(!filePath.contains(".pdf")) {
    		 filePath +=  ".pdf";
    	 }
    	 base64Content= map.containsKey("base64Content")?StrKit.toString(map.get("base64Content")) : "";
		} catch (Exception e) {
		  return e.toString();
		}
    	//bese  转pdf
    	BASE64Decoder decoder = new BASE64Decoder();
        byte[] bytes;
        File file ;
        try {
            bytes = decoder.decodeBuffer(base64Content);// base64编码内容转换为字节数组
             file = new File(filePath);
//            File path = file.getParentFile();
        } catch (IOException e) {
            throw new RuntimeException("base64转换pdf失败：base64转换为字节数组失败");
        }
        
        //写明下载文件的大小
        response.setContentLength((int)bytes.length);
        //设置下载框默认文件名
//        response.setHeader("Content-Disposition", "attachment;filename="+filePath);
       //知名response的返回对象为文件流
        response.setContentType("application/octet-stream");
        //读取文件到response  先把文件内容读到缓存区 再读到response中的输出流 给前端
        
        
           
        try (
                ByteArrayInputStream byteInputStream = new ByteArrayInputStream(bytes);
                BufferedInputStream bis = new BufferedInputStream(byteInputStream);
//                FileOutputStream fos = new FileOutputStream(file);
//                BufferedOutputStream bos = new BufferedOutputStream(fos);
        ) {
        	OutputStream outputStream = response.getOutputStream();
            byte[] buffer = new byte[1024];
            int length = bis.read(buffer);
            while (length != -1) {
            	outputStream.write(buffer, 0, length);
                length = bis.read(buffer);
            }
            outputStream.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    	
    	
    	    	
    	
    	
    	return Result.success(filePath);
	}
		
	
	
	/**盘点准确率报表
	 * @param context
	 * @return
	 */
	@PostMapping("/query")
	public Object queryList(ModelRequestContext context){
		
		//获取前端传过来的数据
//    	Map<String, String> dataByWeb = DataUtils.getDataByWeb(context);
//		String requestPostData = context1.getRequestPostData();
//		String dataAuth = context.getUserPrincipal().getDataAuth();
//    	String userId = context.getUserPrincipal().getUserId();
    	
//    	String userId = "";
    	HttpRequestContext httpRequestContext = HttpRequestContextHolder.getHttpRequestContext();
    	String requestPostData = httpRequestContext.getRequestPostData();
//    	String userId = httpRequestContext.getUserPrincipal().getUserId();
    	String dataAuth = httpRequestContext.getUserPrincipal().getDataAuth();
    	JSONObject jsonObject = new JSONObject(requestPostData);
		Map<String,Object> dataByWeb =  new HashMap<>();
		
		for(Object key:jsonObject.keySet()) {
			String name = key.toString();
			dataByWeb.put(name, jsonObject.get(name));
		}

    	

    	String[] createTime = {"2022-12-05 ","2022-12-12 "};
    	String flag="week"; 
    	String[] itemId = null;
    	String[] whId= null;
    	String[] districtId= null;
    	String[] whKeeperId = null;
    	String[] cTimeArr = null; 
    	String[] iTimeArr = null ;
    	String[] aTimeArr = null ;
    	String dataAuthParam="";
    	String targetAccuracy = "";
    	String targetRatio  ="";
    	
    	
    	flag = dataByWeb.containsKey("flag")?StrKit.toString(dataByWeb.get("flag")) : "day";
    	cTimeArr = dataByWeb.containsKey("cTimeArr")?StrKit.toString(dataByWeb.get("cTimeArr")).replace("{", "").replace("}", "").split(",") : null;
    	iTimeArr = dataByWeb.containsKey("iTimeArr")?StrKit.toString(dataByWeb.get("iTimeArr")).replace("{", "").replace("}", "").split(",") : null;
    	aTimeArr = dataByWeb.containsKey("aTimeArr")?StrKit.toString(dataByWeb.get("aTimeArr")).replace("{", "").replace("}", "").split(",") : null;
    	dataAuthParam = dataByWeb.containsKey("dataAuthParam")?StrKit.toString(dataByWeb.get("dataAuthParam")) : "";
    	targetAccuracy = dataByWeb.containsKey("targetAccuracy")?StrKit.toString(dataByWeb.get("targetAccuracy")) : "";
    	targetRatio = dataByWeb.containsKey("targetRatio")?StrKit.toString(dataByWeb.get("targetRatio")) : "";
    	
    	whId = dataByWeb.containsKey("whId")?StrKit.toString(dataByWeb.get("whId")).replace("{", "").replace("}", "").split(",") : null;
    	itemId = dataByWeb.containsKey("itemId")?StrKit.toString(dataByWeb.get("itemId")).replace("{", "").replace("}", "").split(",") : null;
    	districtId = dataByWeb.containsKey("districtId")?StrKit.toString(dataByWeb.get("districtId")).replace("{", "").replace("}", "").split(",") : null;
    	whKeeperId = dataByWeb.containsKey("whKeeperId")?StrKit.toString(dataByWeb.get("whKeeperId")).replace("{", "").replace("}", "").split(",") : null;
//    	userId=dataByWeb.containsKey("userId")?StrKit.toString(dataByWeb.get("userId")) : "";
    	
    	List<Map<String,Object>> inventoryStatisDatas ;
    	try {
    		if (StrKit.equals("week", flag)) {
    			GetInventoryStatisDao getStatisData = new GetInventoryStatisDao();
       		 inventoryStatisDatas = getStatisData.getInventoryStatisDatas("day", itemId, whId, districtId, whKeeperId, cTimeArr, 
           			iTimeArr, aTimeArr, dataAuthParam, dataAuth, targetAccuracy,targetRatio);
       	//修改周的标识方式  2023.10.31
       		List<Map<String, Object>> dataList = inventoryStatisDatas;
       		if (StrKit.equals("week", flag)) {
       			if (dataList != null && dataList.size() > 0) {
       				Map<String, Object> result = new HashMap<String, Object>();
       				/*
       				 * for (int i = 0; i < dataList.size(); i++) { Map map = dataList.get(i); Date
       				 * date = null; date = sdf.parse(map.get("TEMP_DATE").toString());
       				 * cd.setTime(date); int week = cd.get(Calendar.WEEK_OF_YEAR); map.put("WEEK",
       				 * week); }
       				 */
       				// 筛选出只有STATIS_DATE字段的数组
       				Object[] arr = dataList.stream().map(x -> x.get("statisDate")).toArray();
       				// 新建两个数组
       				List<List<String>> wrapList = new ArrayList<List<String>>();
       				List<String> contentList = new ArrayList<String>();
       				// 长度7个的时候为一组
       				for (int i = 0; i < arr.length; i++) {
       					contentList.add(arr[i].toString());
       					if (contentList.size() == 7) {
       						wrapList.add(contentList);
       						contentList = new ArrayList<String>();
       					} else if (arr.length - 1 == i) {
       						wrapList.add(contentList);
       					}
       				}
       				// wrapList:[[11-01, 11-02, 11-03, 11-04, 11-05, 11-06, 11-07], [11-08, 11-09,
       				// 11-10, 11-11, 11-12, 11-13, 11-14], [11-15, 11-16, 11-17, 11-18, 11-19,
       				// 11-20, 11-21], [11-22, 11-23, 11-24, 11-25, 11-26, 11-27, 11-28], [11-29,
       				// 11-30]]
       				// contentList:[11-29, 11-30]
       				String week;
       				for (int i = 0; i < wrapList.size(); i++) {
       					List<String> wrapMap = wrapList.get(i);
       					week = wrapMap.get(0) + "~" + wrapMap.get(wrapMap.size() - 1);

       					for (int j = 0; j < dataList.size(); j++) {
       						long dateStatis = DateUtil.parse(dataList.get(j).get("statisDate").toString(), "yyyy-MM-dd")
       								.getTime();
       						long dateFirst = DateUtil.parse(wrapMap.get(0), "yyyy-MM-dd").getTime();
       						long dateLast = DateUtil.parse(wrapMap.get(wrapMap.size() - 1), "yyyy-MM-dd").getTime();
       						if (dateStatis >= dateFirst && dateStatis <= dateLast) {
       							Map map = dataList.get(j);
       							map.put("WEEK", week);
       						}
       					}
       				}

       				Map<String, List<Map>> glist = dataList.stream()
       						.collect(Collectors.groupingBy(e -> e.get("WEEK").toString()));
       				dataList.clear();
       				glist.forEach((k, slist) -> {
       					Map<String, Object> nmap = new HashMap<String, Object>();
       					DoubleSummaryStatistics sumcc = slist.stream().collect(
       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("totalCount").toString())));
       					DoubleSummaryStatistics sumaa = slist.stream().collect(
       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("acoCount").toString())));
       					nmap.put("dataAuthName", slist.get(0).get("dataAuthName"));// 组织机构
       					nmap.put("statisDate", slist.get(0).get("WEEK"));// 统计日期
       					nmap.put("tempDate", slist.get(0).get("tempDate"));// 临时日期，排序用
       					nmap.put("targetRate", slist.get(0).get("targetRate"));// 目标率
       					nmap.put("acoCount", sumaa.getSum());// OK样本数
//       					nmap.put("NG_COUNT", sumbb.getSum());// NG样本数
       					nmap.put("totalCount", sumcc.getSum());// 总批数

       					// BigDecimal sumaCount = new BigDecimal(sumaa.getSum());
       					// BigDecimal sumcCount = new BigDecimal(sumcc.getSum());
       					// 修改 不应使用“ BigDecimal (double)”，使用 BigDecimal.valueOf(b);
       					BigDecimal sumbCount = BigDecimal.valueOf(sumaa.getSum() * 100);
       					BigDecimal sumcCount = BigDecimal.valueOf(sumcc.getSum());

       					if (sumcc.getSum() * 100 != 0) {
       						Double correctRate = sumbCount.divide(sumcCount, 4, BigDecimal.ROUND_HALF_UP).doubleValue();
       						nmap.put("accuracyRate", correctRate);// 合格率
       					} else {
       						nmap.put("accuracyRate", 0);// 合格率
       					}
       					dataList.add(nmap);
       				});
       			}
       		}
       		dataList.sort(Comparator.comparing(m -> m.get("tempDate").toString()));
       		inventoryStatisDatas = dataList;
			}else {
				GetInventoryStatisDao getStatisData = new GetInventoryStatisDao();
	    		 inventoryStatisDatas = getStatisData.getInventoryStatisDatas(flag, itemId, whId, districtId, whKeeperId, cTimeArr, 
	        			iTimeArr, aTimeArr, dataAuthParam, dataAuth, targetAccuracy,targetRatio);
	        	
			}
    		
		} catch (Exception e) {
			return Result.fail("500", ServiceFacade.getMessageSource().getProText("请先设置报表时间段", "default_module"));
		}
    	
    	
    	return Result.success(inventoryStatisDatas);
	}
	
	/**盘点准确率导出
	 * @param context
	 * @return 
	 */
	@PostMapping("/accurancyExportExcel")
	public Object accurancyExportExcel(ModelRequestContext context){
		Object inventoryStatisDatasMap = queryList(context);
		JSONObject jsonObject = new JSONObject(inventoryStatisDatasMap);
		JSONArray dataArray = jsonObject.getJSONArray("data");  
		List<Map<String, Object>> inventoryStatisDatas = new ArrayList<>(); 
		for (int i = 0; i < dataArray.length(); i++) {  
	        // 获取当前对象并转换为JSONObject  
	        JSONObject item = dataArray.getJSONObject(i);
	        Map<String, Object> map = new HashMap<>();
	        for (String key : JSONObject.getNames(item)) { 
	            map.put(key, item.get(key));  
	        }  
	        inventoryStatisDatas.add(map);  
	    }
		List<Map<String, Object>> orderedInventoryStatisDatas = new ArrayList<>();
		// 定义您想要的顺序  
		String[] order = {"dataAuthName", "statisDate", "totalCount", "acoCount", "accuracyRate", "targetRate"};  
		for (Map<String, Object> data : inventoryStatisDatas) {  
		    // 创建一个新的LinkedHashMap来保持顺序  
		    Map<String, Object> orderedMap = new LinkedHashMap<>();  
		      
		    for (String key : order) {  
		        if (data.containsKey(key) && !"tempDate".equals(key)) {   
		            orderedMap.put(key, data.get(key));  
		        }  
		    }  
		    orderedInventoryStatisDatas.add(orderedMap);  
		}
		List<Map<String, Object>> neworderedInventoryStatisDatas = GetInventoryStatis.accurancyKeyReplacer(orderedInventoryStatisDatas);
		try {
			// Create a new workbook
	        XSSFWorkbook workbook = new XSSFWorkbook();
	     // Create a style for the header row
	        CellStyle headerStyle = workbook.createCellStyle();
	        Font headerFont = workbook.createFont();
	        headerFont.setBold(true);
	        headerStyle.setFont(headerFont);
	        
	     // Export processList to sheet1
	        if (!CollectionUtils.isEmpty(neworderedInventoryStatisDatas)) {
	            Sheet sheet1 = workbook.createSheet("库存准确率");
	            // Create the header row
	            Row headerRow = sheet1.createRow(0);
	            int headerIndex = 0;
	            for (String key : neworderedInventoryStatisDatas.get(0).keySet()) {
	                Cell cell = headerRow.createCell(headerIndex++);
	                cell.setCellValue(key);
	                cell.setCellStyle(headerStyle);
	            }
	            // Create the data rows
	            int rowIndex = 1;
	            for (Map<String, Object> map : neworderedInventoryStatisDatas) {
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
	                "attachment; filename=" + java.net.URLEncoder.encode("库存准确率.xlsx", "UTF-8"));
	        response.setContentType("application/msexcel");
	        workbook.write(fos);
	        fos.close();
	        inputStream.close();
	        response.reset();
		} catch (Exception e) {
			// TODO: handle exception
		}
		
    	return Result.success(ServiceFacade.getMessageSource().getProText("导出成功","default_module"));
	}
	
	
	
	/**
	 * 测试库存周转率分析模块功能
	 * @param context
	 * @return
	 */
	@PostMapping("/list")
	public Object findList(ModelRequestContext context){
		
		//获取前端传过来的数据
		HttpRequestContext httpRequestContext = HttpRequestContextHolder.getHttpRequestContext();
    	String requestPostData = httpRequestContext.getRequestPostData();
    	JSONObject jsonObject = new JSONObject(requestPostData);
		Map<String,Object> dataByWeb =  new HashMap<>();
		
		for(Object key:jsonObject.keySet()) {
			String name = key.toString();
			if (!StrKit.isBlank(StrKit.toString(jsonObject.get(name)))) {
				dataByWeb.put(name, jsonObject.get(name));
			}
		}
		String userId = "";
    	
    	String[] createTime =  {"2022-12-05 ","2022-12-12 "} ;
    	String flag="week"; 
    	String itemCode = null;
    	String[] whCode= null;
    	String[] timeArr = {"2022-12-05 ","2022-12-12 "} ; 
    	String dataAuthParam="";
    	String targetRatio  ="";
    	String dataAuth="";
    	
    	flag = dataByWeb.containsKey("flag")?StrKit.toString(dataByWeb.get("flag")) : "day";
    	itemCode = dataByWeb.containsKey("itemCode")?StrKit.toString(dataByWeb.get("itemCode")) : "";
    	whCode = dataByWeb.containsKey("whCode")?StrKit.toString(dataByWeb.get("whCode")).replace("{", "").replace("}", "").split(",") : null;
    	timeArr = dataByWeb.containsKey("timeArr")?StrKit.toString(dataByWeb.get("timeArr")).replace("{", "").replace("}", "").split(",") :createTime ;
    	dataAuthParam = dataByWeb.containsKey("dataAuthParam")?StrKit.toString(dataByWeb.get("dataAuthParam")) : "";
    	targetRatio = dataByWeb.containsKey("targetRatio")?StrKit.toString(dataByWeb.get("targetRatio")) : "";
    	dataAuth = dataByWeb.containsKey("dataAuth")?StrKit.toString(dataByWeb.get("dataAuth")) : "";
    	String data="flag==="+flag+","+"itemCode==="+itemCode+","+"whCode==="+whCode+","+"timeArr==="+timeArr+","+"dataAuthParam==="+dataAuthParam+","+"targetRatio==="+targetRatio+","+"dataAuth==="+dataAuth;
    	logging.error("data==="+data);
    	StockTurnoverDao stockTurnoverDao = new StockTurnoverDao();
    	List statisDatasNew=new ArrayList<>();
		try {
			if (StrKit.equals("week", flag)) {
				statisDatasNew = stockTurnoverDao.getStatisDatasNew(itemCode, whCode, timeArr, dataAuth, dataAuthParam, "day", targetRatio);
				//修改周的标识方式  2023.10.31
	       		List<Map<String, Object>> dataList = statisDatasNew;
	       		if (StrKit.equals("week", flag)) {
	       			if (dataList != null && dataList.size() > 0) {
	       				Map<String, Object> result = new HashMap<String, Object>();
	       				/*
	       				 * for (int i = 0; i < dataList.size(); i++) { Map map = dataList.get(i); Date
	       				 * date = null; date = sdf.parse(map.get("TEMP_DATE").toString());
	       				 * cd.setTime(date); int week = cd.get(Calendar.WEEK_OF_YEAR); map.put("WEEK",
	       				 * week); }
	       				 */
	       				// 筛选出只有STATIS_DATE字段的数组
	       				Object[] arr = dataList.stream().map(x -> x.get("tempDate")).toArray();
	       				// 新建两个数组
	       				List<List<String>> wrapList = new ArrayList<List<String>>();
	       				List<String> contentList = new ArrayList<String>();
	       				// 长度7个的时候为一组
	       				for (int i = 0; i < arr.length; i++) {
	       					contentList.add(arr[i].toString());
	       					if (contentList.size() == 7) {
	       						wrapList.add(contentList);
	       						contentList = new ArrayList<String>();
	       					} else if (arr.length - 1 == i) {
	       						wrapList.add(contentList);
	       					}
	       				}
	       				// wrapList:[[11-01, 11-02, 11-03, 11-04, 11-05, 11-06, 11-07], [11-08, 11-09,
	       				// 11-10, 11-11, 11-12, 11-13, 11-14], [11-15, 11-16, 11-17, 11-18, 11-19,
	       				// 11-20, 11-21], [11-22, 11-23, 11-24, 11-25, 11-26, 11-27, 11-28], [11-29,
	       				// 11-30]]
	       				// contentList:[11-29, 11-30]
	       				String week;
	       				for (int i = 0; i < wrapList.size(); i++) {
	       					List<String> wrapMap = wrapList.get(i);
	       					week = wrapMap.get(0) + "~" + wrapMap.get(wrapMap.size() - 1);

	       					for (int j = 0; j < dataList.size(); j++) {
	       						long dateStatis = DateUtil.parse(dataList.get(j).get("tempDate").toString(), "yyyy-MM-dd")
	       								.getTime();
	       						long dateFirst = DateUtil.parse(wrapMap.get(0), "yyyy-MM-dd").getTime();
	       						long dateLast = DateUtil.parse(wrapMap.get(wrapMap.size() - 1), "yyyy-MM-dd").getTime();
	       						if (dateStatis >= dateFirst && dateStatis <= dateLast) {
	       							Map map = dataList.get(j);
	       							map.put("WEEK", week);
	       						}
	       					}
	       				}

	       				Map<String, List<Map>> glist = dataList.stream()
	       						.collect(Collectors.groupingBy(e -> e.get("WEEK").toString()));
	       				dataList.clear();
	       				glist.forEach((k, slist) -> {
	       					Map<String, Object> nmap = new HashMap<String, Object>();
	       					DoubleSummaryStatistics sumcc = slist.stream().collect(
	       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("outQty").toString())));
	       					DoubleSummaryStatistics sumaa = slist.stream().collect(
	       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("avgStock").toString())));
	       					DoubleSummaryStatistics sumbegin = slist.stream().collect(
	       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("outQty").toString())));
	       					DoubleSummaryStatistics sumend = slist.stream().collect(
	       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("outQty").toString())));
	       					
	       					nmap.put("statisDate", slist.get(0).get("WEEK"));// 统计日期
	       					nmap.put("tempDate", slist.get(0).get("tempDate"));// 临时日期，排序用
//	       					nmap.put("targetRate", slist.get(0).get("targetRate"));// 目标率
	       					nmap.put("avgStock", sumaa.getSum());// 评价样本数
	       					nmap.put("outQty", sumcc.getSum());// 总批数
	       					nmap.put("beginStock", sumbegin.getSum());// 开始数
	       					nmap.put("endStock", sumend.getSum());// 结束数
	       					nmap.put("dataAuthName",slist.get(0).get("dataAuthName"));//组织机构名称

	       					// BigDecimal sumaCount = new BigDecimal(sumaa.getSum());
	       					// BigDecimal sumcCount = new BigDecimal(sumcc.getSum());
	       					// 修改 不应使用“ BigDecimal (double)”，使用 BigDecimal.valueOf(b);
	       					BigDecimal sumbCount = BigDecimal.valueOf(sumaa.getSum() * 100);
	       					BigDecimal sumcCount = BigDecimal.valueOf(sumcc.getSum());
	       					
	       					Double turnoverRatio = 0.0;
	       					if (sumcc.getSum() * 100 != 0) {
	       						turnoverRatio = sumbCount.divide(sumcCount, 4, BigDecimal.ROUND_HALF_UP).doubleValue();
	       						nmap.put("turnoverRatio", turnoverRatio);// 
	       					} else {
	       						nmap.put("turnoverRatio", 0);// 
	       					}
	       					BigDecimal dayCount = new BigDecimal(slist.size());
	       					if (slist.size() != 0 &&  turnoverRatio != 0) {
	                            // day = dayCount.divide(new BigDecimal(turnoverRate), 4, BigDecimal.ROUND_HALF_UP).doubleValue();
	       						Double day = dayCount.divide(BigDecimal.valueOf(turnoverRatio), 2, BigDecimal.ROUND_HALF_UP).doubleValue();
	                            nmap.put("DAY", day);// 周转天数
	                        } else {
	                            nmap.put("DAY", 0);// 周转天数
	                        }
	       					dataList.add(nmap);
	       				});
	       			}
	       		}
	       		dataList.sort(Comparator.comparing(m -> m.get("tempDate").toString()));
	       		statisDatasNew = dataList;
			}else {
				statisDatasNew = stockTurnoverDao.getStatisDatasNew(itemCode, whCode, timeArr, dataAuth, dataAuthParam, flag, targetRatio);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
//			e.printStackTrace();
			return Result.fail("500", ServiceFacade.getMessageSource().getProText("请先设置报表时间段", "default_module"));
		}
    	
    	
    	return Result.success(statisDatasNew);
	}
	
	/**
	 * 库存周转率导出
	 * @param context
	 * @return
	 */
	@PostMapping("/exportExcel")
	public Object exportExcel(ModelRequestContext context){
		
		//获取前端传过来的数据
		HttpRequestContext httpRequestContext = HttpRequestContextHolder.getHttpRequestContext();
    	String requestPostData = httpRequestContext.getRequestPostData();
    	JSONObject jsonObject = new JSONObject(requestPostData);
		Map<String,Object> dataByWeb =  new HashMap<>();
		
		for(Object key:jsonObject.keySet()) {
			String name = key.toString();
			if (!StrKit.isBlank(StrKit.toString(jsonObject.get(name)))) {
				dataByWeb.put(name, jsonObject.get(name));
			}
		}
		String userId = "";
    	
    	String[] createTime =  {"2022-12-05 ","2022-12-12 "} ;
    	String flag="week"; 
    	String itemCode = null;
    	String[] whCode= null;
    	String[] timeArr = {"2022-12-05 ","2022-12-12 "} ; 
    	String dataAuthParam="";
    	String targetRatio  ="";
    	String dataAuth="";
    	
    	flag = dataByWeb.containsKey("flag")?StrKit.toString(dataByWeb.get("flag")) : "day";
    	itemCode = dataByWeb.containsKey("itemCode")?StrKit.toString(dataByWeb.get("itemCode")) : "";
    	whCode = dataByWeb.containsKey("whCode")?StrKit.toString(dataByWeb.get("whCode")).replace("{", "").replace("}", "").split(",") : null;
    	timeArr = dataByWeb.containsKey("timeArr")?StrKit.toString(dataByWeb.get("timeArr")).replace("{", "").replace("}", "").split(",") :createTime ;
    	dataAuthParam = dataByWeb.containsKey("dataAuthParam")?StrKit.toString(dataByWeb.get("dataAuthParam")) : "";
    	targetRatio = dataByWeb.containsKey("targetRatio")?StrKit.toString(dataByWeb.get("targetRatio")) : "";
    	dataAuth = dataByWeb.containsKey("dataAuth")?StrKit.toString(dataByWeb.get("dataAuth")) : "";
    	
    	StockTurnoverDao stockTurnoverDao = new StockTurnoverDao();
    	List statisDatasNew=new ArrayList<>();
		try {
			if (StrKit.equals("week", flag)) {
				statisDatasNew = stockTurnoverDao.getStatisDatasNew(itemCode, whCode, timeArr, dataAuth, dataAuthParam, "day", targetRatio);
				//修改周的标识方式  
	       		List<Map<String, Object>> dataList = statisDatasNew;
	       		if (StrKit.equals("week", flag)) {
	       			if (dataList != null && dataList.size() > 0) {
	       				Map<String, Object> result = new HashMap<String, Object>();

	       				// 筛选出只有STATIS_DATE字段的数组
	       				Object[] arr = dataList.stream().map(x -> x.get("tempDate")).toArray();
	       				// 新建两个数组
	       				List<List<String>> wrapList = new ArrayList<List<String>>();
	       				List<String> contentList = new ArrayList<String>();
	       				// 长度7个的时候为一组
	       				for (int i = 0; i < arr.length; i++) {
	       					contentList.add(arr[i].toString());
	       					if (contentList.size() == 7) {
	       						wrapList.add(contentList);
	       						contentList = new ArrayList<String>();
	       					} else if (arr.length - 1 == i) {
	       						wrapList.add(contentList);
	       					}
	       				}

	       				String week;
	       				for (int i = 0; i < wrapList.size(); i++) {
	       					List<String> wrapMap = wrapList.get(i);
	       					week = wrapMap.get(0) + "~" + wrapMap.get(wrapMap.size() - 1);

	       					for (int j = 0; j < dataList.size(); j++) {
	       						long dateStatis = DateUtil.parse(dataList.get(j).get("tempDate").toString(), "yyyy-MM-dd")
	       								.getTime();
	       						long dateFirst = DateUtil.parse(wrapMap.get(0), "yyyy-MM-dd").getTime();
	       						long dateLast = DateUtil.parse(wrapMap.get(wrapMap.size() - 1), "yyyy-MM-dd").getTime();
	       						if (dateStatis >= dateFirst && dateStatis <= dateLast) {
	       							Map map = dataList.get(j);
	       							map.put("WEEK", week);
	       						}
	       					}
	       				}

	       				Map<String, List<Map>> glist = dataList.stream()
	       						.collect(Collectors.groupingBy(e -> e.get("WEEK").toString()));
	       				dataList.clear();
	       				glist.forEach((k, slist) -> {
	       					Map<String, Object> nmap = new HashMap<String, Object>();
	       					DoubleSummaryStatistics sumcc = slist.stream().collect(
	       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("outQty").toString())));
	       					DoubleSummaryStatistics sumaa = slist.stream().collect(
	       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("avgStock").toString())));
	       					DoubleSummaryStatistics sumbegin = slist.stream().collect(
	       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("outQty").toString())));
	       					DoubleSummaryStatistics sumend = slist.stream().collect(
	       							Collectors.summarizingDouble(e -> Double.parseDouble(e.get("outQty").toString())));

	       					nmap.put("dataAuthName",slist.get(0).get("dataAuthName"));//组织机构名称
	       					nmap.put("statisDate", slist.get(0).get("WEEK"));// 统计日期
//	       					nmap.put("tempDate", slist.get(0).get("tempDate"));// 临时日期，排序用
//	       					nmap.put("targetRate", slist.get(0).get("targetRate"));// 目标率
	       					nmap.put("avgStock", sumaa.getSum());// 评价样本数
	       					nmap.put("outQty", sumcc.getSum());// 总批数
	       					nmap.put("beginStock", sumbegin.getSum());// 开始数
	       					nmap.put("endStock", sumend.getSum());// 结束数
	       					
	       					// 修改 不应使用“ BigDecimal (double)”，使用 BigDecimal.valueOf(b);
	       					BigDecimal sumbCount = BigDecimal.valueOf(sumaa.getSum() * 100);
	       					BigDecimal sumcCount = BigDecimal.valueOf(sumcc.getSum());
	       					
	       					Double turnoverRatio = 0.0;
	       					if (sumcc.getSum() * 100 != 0) {
	       						turnoverRatio = sumbCount.divide(sumcCount, 4, BigDecimal.ROUND_HALF_UP).doubleValue();
	       						nmap.put("turnoverRatio", turnoverRatio);// 
	       					} else {
	       						nmap.put("turnoverRatio", 0);// 
	       					}
	       					BigDecimal dayCount = new BigDecimal(slist.size());
	       					if (slist.size() != 0 &&  turnoverRatio != 0) {
	                            // day = dayCount.divide(new BigDecimal(turnoverRate), 4, BigDecimal.ROUND_HALF_UP).doubleValue();
	       						Double day = dayCount.divide(BigDecimal.valueOf(turnoverRatio), 2, BigDecimal.ROUND_HALF_UP).doubleValue();
	                            nmap.put("DAY", day);// 周转天数
	                        } else {
	                            nmap.put("DAY", 0);// 周转天数
	                        }
	       					dataList.add(nmap);
	       					
	       				});
	       			}
	       		}
	       		dataList.sort(Comparator.comparing(m -> m.get("tempDate").toString()));
	       		statisDatasNew = dataList;
			}else {
				statisDatasNew = stockTurnoverDao.getStatisDatasNew(itemCode, whCode, timeArr, dataAuth, dataAuthParam, flag, targetRatio);
			}
			List<Map<String, Object>> turnoverRatioList = statisDatasNew;
			List<Map<String, Object>> newTurnoverRatioList = GetInventoryStatis.KeyReplacer(turnoverRatioList);
			// Create a new workbook
            XSSFWorkbook workbook = new XSSFWorkbook();
         // Create a style for the header row
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
         // Export processList to sheet1
            if (!CollectionUtils.isEmpty(newTurnoverRatioList)) {
                Sheet sheet1 = workbook.createSheet("库存周转率");
                // Create the header row
                Row headerRow = sheet1.createRow(0);
                int headerIndex = 0;
                for (String key : newTurnoverRatioList.get(0).keySet()) {
                    Cell cell = headerRow.createCell(headerIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                // Create the data rows
                int rowIndex = 1;
                for (Map<String, Object> map : newTurnoverRatioList) {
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
                    "attachment; filename=" + java.net.URLEncoder.encode("库存周转率.xlsx", "UTF-8"));
            response.setContentType("application/msexcel");
            workbook.write(fos);
            fos.close();
            inputStream.close();
            response.reset();
//			return zzlList;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
//            throw new RuntimeException(e);
            }
    	
    	
    	return Result.success(ServiceFacade.getMessageSource().getProText("导出成功","default_module"));
		
	}
	
	/**
	 * 从【仓库管理目标设置】中获取目标值
	 * @param context
	 * @return
	 */
	@PostMapping("/getTargetValue")
	public Object getTargetValue(ModelRequestContext context){
		
		//获取前端传过来的数据
		HttpRequestContext httpRequestContext = HttpRequestContextHolder.getHttpRequestContext();
    	String requestPostData = httpRequestContext.getRequestPostData();
    	JSONObject jsonObject = new JSONObject(requestPostData);
		
		String targetCode = "";
    	
    	targetCode = jsonObject.getString("targetCode");
    	
    	StockTurnoverDao stockTurnoverDao = new StockTurnoverDao();

    	List targetValue=new ArrayList<>();
		try {
			targetValue = stockTurnoverDao.queryTargetValue(targetCode);
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			}
    	 	
    	return targetValue;
	}
	
	
    /**
     * 
     * @Title: getDataAuths 
     * @author cgc
     * @date 2023年3月3日下午2:05:35
     * @Description: 获取用户的所有组织机构
     */
	@PostMapping("/getDataAuths")
	@ResponseBody
	public List<Map<String, Object>> getDataAuths() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = userPrincipal.getUserId();
		List<Map<String, Object>> list = InspectInfoDao.getDataAuths(userId);
		String datas = "";
		for (Map<String, Object> map : list) {
			datas = datas + "'" + map.get("dept_id") + "',";
		}
		datas = datas.substring(0,datas.length()-1);
		list = MapKeyToUpperCase.upperCaseMapList(list);
		return list;
	}

}
