package com.more.mes.base.datacenter.topofdullperiod.controller;

import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.datacenter.topofdullperiod.controller.vo.TopOfDullnfoVo;
import com.more.mes.base.datacenter.topofdullperiod.service.TopOfDullInfoService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @Title 查询库存呆滞top报表信息
 * @Description 查询库存呆滞报表信息
 * @ClassName TopOfDullInfoService
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-8 zwn 创建类 
 */


@RestController
@RequestMapping("/webmvc/api/topOfDullInfo")
public class TopOfDullInfoController {
	
	
	/**
	 * 查询库存呆滞top
	 * @param map
	 * @return
	 */
	@PostMapping("query")
	public Object queryTopDull(@RequestBody Map<String,Object> map ) {
		TopOfDullInfoService topdull = new TopOfDullInfoService();
		
		String whCode ="";
		String itemAttr="";
		String itemGenre="";
		String itemType="";
		String abcType="";
		String dataAuth = "";
		String instockTime = "";
		if(map.containsKey("whCode")) {
			whCode = StrKit.isBlankIfStr(map.get("whCode"))?"":StrKit.toString(map.get("whCode"));}
		
		if (map.containsKey("instockTime")) {
			instockTime = StrKit.isBlankIfStr(map.get("instockTime")) ? "" : StrKit.toString(map.get("instockTime"));
		}

		if(map.containsKey("itemAttr")) {
			itemAttr = StrKit.isBlankIfStr(map.get("itemAttr"))?"":StrKit.toString(map.get("itemAttr"));}
		

		if(map.containsKey("itemGenre")) {
			itemGenre = StrKit.isBlankIfStr(map.get("itemGenre"))?"":StrKit.toString(map.get("itemGenre"));}

		if(map.containsKey("itemType")) {
			itemType = StrKit.isBlankIfStr(map.get("itemType"))?"":StrKit.toString(map.get("itemType"));}

		if(map.containsKey("abcType")) {
			abcType = StrKit.isBlankIfStr(map.get("abcType"))?"":StrKit.toString(map.get("abcType"));}
		
		if (map.containsKey("dataAuth")) {
			dataAuth = StrKit.isBlankIfStr(map.get("dataAuth")) ? "" : StrKit.toString(map.get("dataAuth"));
		}

		List<TopOfDullnfoVo> findTopDull = topdull.findTopDull(whCode, itemAttr, itemGenre, itemType, abcType,
				dataAuth,instockTime, map);
		
		
		return Result.success(findTopDull);
	}

}
