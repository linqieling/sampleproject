package moredev.qmsinfo.qualityrestriction.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.receive.BussInitPrint;

import moredev.common.cls.BussTemplate;

/**
 * 
 * @ClassName: QmInspectPrintController
 * @Description: 检验单打印
 * @author wangxiang
 * @date 2023-05-26 14:50:43
 */
@RestController
@RequestMapping("/webmvc/api/qminspect/print")
public class QmInspectPrintController {
	
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	/**
	 * 
	 * @MethodName: initPrint
	 * @Description: 初始化打印模板
	 * @author wangxiang
	 * @param testStep
	 * @param dataAuth
	 * @return Object
	 * @date 2023-05-26 14:53:35
	 */
	@PostMapping("/initPrint/{testStep}/{dataAuth}")
	@ResponseBody
	public Object initPrint(@PathVariable("testStep") String testStep,@PathVariable("dataAuth") String dataAuth) {
		String houseType = "";
		String tempId = "";
		String imgSrc = "";
		String docType = "";
		if ("1".equals(testStep)) {
			docType = "IQC";
		}else if ("2".equals(testStep)){
			docType = "FQC";
		}else if ("3".equals(testStep)){
			docType = "OQC";
		}else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("检验阶别有误", "default_module"));
		}
		try {
			Map<String, Object> infoMap = null;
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
			// 如果模板id为空，自动生成一个当前单据类型的模板，模板名称为单据类型
			if (StrKit.isBlank(tempId)) {
				tempId = IdKit.fastSimpleUUID();
				Map<String, Object> sqlMap = BussInitPrint.getSqlTextForQm(docType);
				String sqlText = (String) sqlMap.get("sqlText");
				Pattern p = Pattern.compile("\"(.*?)\"");
				Matcher m = p.matcher(sqlText);
				List<Map<String,Object>> dataItemsMapList = new ArrayList<Map<String,Object>>();
				while(m.find()){
					//dataItems里 的map对象
					Map<String,Object> tempMap = new HashMap<String, Object>();
					
					String dataItemsKey = m.group().replace("\"", "");
					if("单据明细".equals(dataItemsKey)) {
						//dataItems里 的itemInfo里的map对象
						List<Map<String,Object>> dataItemsList = new ArrayList<Map<String,Object>>();
						List<String> sqlItemListList = new ArrayList<String>();
						List<String> list = new ArrayList<String>();
						tempMap.put("name",m.group().replace("\"", ""));
						tempMap.put("item",m.group().replace("\"", ""));
						tempMap.put("sourceFlag","Y");
//						tempMap.put("displayWay",subSqlText);
//						while(subSqlTextM.find()) {
//							Map<String,Object> tMap = new HashMap<String, Object>();
//							String t = subSqlTextM.group();
//							tMap.put("controlValue",subSqlTextM.group().replace("\"", ""));
//							tMap.put("columnData",subSqlTextM.group().replace("\"", ""));
//							tMap.put("id","");
//							tMap.put("delId",list);
//							tMap.put("displayWay",subSqlText);
//							tMap.put("key",IdKit.fastSimpleUUID());
//							sqlItemListList.add(subSqlTextM.group().replace("\"", ""));
//							dataItemsList.add(tMap);
//						}
						tempMap.put("sqlItemList", sqlItemListList);
						tempMap.put("itemInfo", dataItemsList);
						tempMap.put("key",IdKit.fastSimpleUUID());
					}else {
						tempMap.put("name",m.group().replace("\"", ""));
						tempMap.put("item",m.group().replace("\"", ""));
						tempMap.put("sourceFlag","N");
						Map<String,Object> blankMap = new HashMap<String, Object>();
						tempMap.put("itemInfo",blankMap);
						tempMap.put("key",IdKit.fastSimpleUUID());
					}
					dataItemsMapList.add(tempMap);
		        }
				//模板信息
				Map<String,Object> map = new HashMap<String, Object>();
				map.put("isDocFlag", "Y");
				map.put("labelName",docType);
				map.put("labelSort","1");
				map.put("sql",sqlText);
				map.put("dataItems", dataItemsMapList);
				BussInitPrint.addTempl(map,tempId,dataAuth);
			}
			
		} catch (Exception e) {
			 throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("初始化打印失败:" , "default_module")+e.getMessage()); 
		}
		return Result.success("初始化模板成功");
	}
	/**  
	* @Description: 获取模板信息
	* @param @param docType
	* @param @return    参数  
	* @return Object    返回类型  
	* @author chs
	* @date 2023年5月12日 
	*/  
	@GetMapping("/getLabelInfo/{testStep}/{dataAuth}")
	@ResponseBody
	public Object getLabelInfo(@PathVariable("testStep") String testStep,@PathVariable("dataAuth") String dataAuth) {
		HttpRequestContext context = HttpRequestContextHolder.getHttpRequestContext();
		HttpServletRequest request = context.getRequest();
		String docType = "";
		if ("1".equals(testStep)) {
			docType = "IQC";
		}else if ("2".equals(testStep)){
			docType = "FQC";
		}else if ("3".equals(testStep)){
			docType = "OQC";
		}else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("检验阶别有误", "default_module"));
		}
		
		String preUrl =  request.getScheme() + "://" + request.getServerName() +":" + request.getServerPort() +"/";
		LabelTemplate labelInfo = BussInitPrint.getLabelInfo(docType,dataAuth);
		String proUrl = labelInfo.getSampleMap();
		//模板未设计
		if(null == proUrl) {
			return Result.success(labelInfo);
		}
		String openFileUrl = ServiceFacade.getStorageService().getOpenFileUrl(proUrl);
		labelInfo.setSampleMap(preUrl + openFileUrl);
		return Result.success(labelInfo);
	}
	/**
	 * 
	 * @Description: 查询字典 
	 */
	@PostMapping("/getDictByTestStep")
	@ResponseBody
	public Object getDict(@RequestBody Map map) {
		Map paramMap = new HashMap();
		String  sql = null;
		List<Map<String, Object>> orderSortList = new ArrayList<Map<String,Object>>();
		String testStep = String.valueOf(map.get("testStep"));//1-IQC 2-FQC 3-OQC 4-首件检验
		try {
			if("1".equals(testStep)) {
				 sql = "SELECT CODE,VALUE FROM SY_DICT_VAL WHERE DICT_CODE = 'PRICESS_MODE' AND CODE = '2'  ";
			}else if ("3".equals(testStep)) {
				sql = "SELECT CODE,VALUE FROM SY_DICT_VAL WHERE DICT_CODE = 'PRICESS_MODE' AND CODE IN ( '1','3') ";
			}else {
				 sql = "SELECT CODE,VALUE FROM SY_DICT_VAL WHERE DICT_CODE = 'PRICESS_MODE'  ";
			}
			orderSortList = daoSupport.convertMapKey(daoSupport.queryForMapList(sql, paramMap), MapKeyCaseType.UPPER);
		}catch (Exception e) {
			e.printStackTrace();
			return Result.fail("查询失败!");
		}
		return Result.success("查询成功!",orderSortList);
	}
}
