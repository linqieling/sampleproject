package moredev.mesinfo.productionplan.productiontasks.web.controller;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSON;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.receive.BussInitPrint;

import moredev.common.cls.BussTemplate;

@RestController
@RequestMapping("/webmvc/api/project/print")
public class ProjectPrintController {
	@GetMapping("/initPrint/{docType}/{dataAuth}")
	@ResponseBody
	public Object initPrint(@PathVariable("docType") String docType,@PathVariable("dataAuth") String dataAuth) {
	String houseType = "";
	String tempId = "";
	String imgSrc = "";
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
			Map<String, Object> sqlMap = BussInitPrint.getSqlTextForPj(docType);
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
//					tempMap.put("displayWay",subSqlText);
//					while(subSqlTextM.find()) {
//						Map<String,Object> tMap = new HashMap<String, Object>();
//						String t = subSqlTextM.group();
//						tMap.put("controlValue",subSqlTextM.group().replace("\"", ""));
//						tMap.put("columnData",subSqlTextM.group().replace("\"", ""));
//						tMap.put("id","");
//						tMap.put("delId",list);
//						tMap.put("displayWay",subSqlText);
//						tMap.put("key",IdKit.fastSimpleUUID());
//						sqlItemListList.add(subSqlTextM.group().replace("\"", ""));
//						dataItemsList.add(tMap);
//					}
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
		 throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("初始化打印失败:", "default_module")+e.getMessage()); 
	}
	return Result.success("初始化模板成功");
}
	@GetMapping("/getLabelInfo/{docType}/{dataAuth}")
	@ResponseBody
	public Object getLabelInfo(@PathVariable("docType") String docType,@PathVariable("dataAuth") String dataAuth) {
		HttpRequestContext context = HttpRequestContextHolder.getHttpRequestContext();
		
//		String dataAuth = context.getUserPrincipal().getDataAuth();
		HttpServletRequest request = context.getRequest();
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
	
}
