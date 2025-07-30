package moredev.datacenter.quality.web.controller;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.more.fw.api.security.UserPrincipal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;

import moredev.datacenter.quality.dao.InspectInfoDao;
import moredev.datacenter.quality.service.InspectInfoService;

@RestController
@RequestMapping("/webmvc/api/datacenter")
public class InspectionInfoController {
	
	@Autowired
    private InspectInfoService inspectInfoService;
	/**
	 * 
	 * @Title: getInspectionInfoBase
	 * @author cgc
	 * @date 2023年2月20日下午7:37:07
	 * @Description:获取检验单基本信息
	 */
	@PostMapping("/getInspectionInfoBase")
	@ResponseBody
	public Map<String, Object> getInspectionInfoBase(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		String docNo = (String) map.get("docNo");
		Map<String, Object> list = InspectInfoDao.getBasicList(docNo, dataAuth);
		return list;
	}
	
	@PostMapping("/getInspectionItemCodeId")
	@ResponseBody
	public Map<String, Object> getInspectionItemCodeId(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		String docNo = (String) map.get("docNo");
		Map<String, Object> list = InspectInfoDao.getInspectionItemCodeId(docNo, dataAuth);
		return list;
	}

	/**
	 * 
	 * @Title: getInspectByItem
	 * @author cgc
	 * @date 2023年2月20日下午7:37:19
	 * @Description:获取同物料料号的检验单号
	 */
	@PostMapping("/getInspectByItem")
	@ResponseBody
	public List<Map<String, Object>> getInspectByItem(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		String itemCode = (String) map.get("itemCode");
		List<Map<String, Object>> list = InspectInfoDao.getInspectByItem(itemCode, dataAuth);
		return list;
	}

	/**
	 * 
	 * @Title: GetSampleByDocNo
	 * @author cgc
	 * @date 2023年2月20日下午8:23:02
	 * @Description:获取样本信息
	 */
	@PostMapping("/GetSampleByDocNo")
	@ResponseBody
	public List<Map<String, Object>> GetSampleByDocNo(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		String docNo = (String) map.get("docNo");
		//String sflag = (String) map.get("sflag");
		List<Map<String, Object>> list = InspectInfoDao.getSampleByDocNo(docNo, dataAuth);
		return list;
	}

	/**
	 * 
	 * @Title: GetSampDetByDocNo
	 * @author cgc
	 * @date 2023年2月20日下午8:23:13
	 * @Description:获取样本检测信息
	 */
	@PostMapping("/GetSampDetByDocNo")
	@ResponseBody
	public List<Map<String, Object>> GetSampDetByDocNo(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		String docNo = (String) map.get("docNo");
		List<Map<String, Object>> list = InspectInfoDao.getSampDetByDocNo(docNo, dataAuth);
		return list;
	}

	/**
	 * 
	 * @Title: getEchartsByItem 
	 * @author cgc
	 * @date 2023年2月21日上午10:13:05
	 * @Description:获取供货合格率
	 */
	@PostMapping("/getEchartsByItem")
	@ResponseBody
	public List<Map<String, Object>> getEchartsByItem(@RequestBody Map map) {
		String dataAuth = (String) map.get("dataAuth");
		String itemCode = (String) map.get("itemCode");
		String docNo = (String) map.get("docNo");
		List<Map<String, Object>> dataList = InspectInfoDao.getEchartsByItem(itemCode, docNo, dataAuth);
		return dataList;
	}
	
	/**
	 * 
	 * @Title: getErrorEcharta 
	 * @author cgc
	 * @date 2023年2月21日上午11:47:47
	 * @Description:检验不良排行
	 */
	@PostMapping("/getErrorEcharta")
	@ResponseBody
	public List<Map> getErrorEcharta(@RequestBody Map map) {
		List<Map<String, Object>> dataList = new ArrayList<Map<String, Object>>();
		Map<String,Object> dataMap = new HashMap<String, Object>();
		List<Map> resList = new ArrayList<Map>();
		Map<String,Object> resMap = new HashMap<String, Object>();		
		double oneCount = 0;
		double totalCount = 0;
		DecimalFormat df = new DecimalFormat("#.00");
		String per = null;
		String errorName = null; 
		String dataAuth = (String) map.get("dataAuth");
		String itemCode = (String) map.get("itemCode");
		List<Map<String, Object>> itemList = InspectInfoDao.getInspectByItem(itemCode,dataAuth);
		String docSn = "";
		dataList = InspectInfoDao.getErrorEchart(itemList, dataAuth);
		for(int i =0;i<dataList.size();i++){
			if(i==10){
				break;
			}
			dataMap = dataList.get(i);
			oneCount =  Double.valueOf(String.valueOf(dataMap.get("ERROR_QTY")));
			totalCount = totalCount + oneCount;
		}
		for(int i =0;i<dataList.size();i++){
			if(i==10){
				break;
			}
			dataMap = dataList.get(i);
			oneCount =  Double.valueOf(String.valueOf(dataMap.get("ERROR_QTY")));
			errorName = String.valueOf(dataMap.get("ERROR_NAME"));
			if(totalCount==0){
				per ="0.00";
			}else{
				per =df.format(((double)oneCount/(double)totalCount)*100);
			}
			
			resMap = new HashMap<String, Object>();
			resMap.put("ENAME", errorName);
			resMap.put("ENUM", oneCount);
			resMap.put("EPER", per);
			resList.add(resMap);
		}
		return resList;
	}
	
	/*
     * @description:导出检验单信息Excel
     * @param jsonObject
     * @return: java.lang.Object
     * @author: gjx
     * @time: 2024/2/6 15:01
     */
    @PostMapping("/exportExcel")
    public Object exportExcel(@RequestParam("docNo") String docNo,@RequestParam("dataAuth") String dataAuth,@RequestParam("itemCode") String itemCode){
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        return inspectInfoService.exportExcel(docNo,dataAuth,itemCode);
    }
}
