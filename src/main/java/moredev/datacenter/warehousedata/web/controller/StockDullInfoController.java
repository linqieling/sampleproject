package moredev.datacenter.warehousedata.web.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.stockmateria.WmsStock;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.warehousedata.dao.StockDullInfoDao;
import moredev.datacenter.warehousedata.web.vo.StockDullInfoVo;

/**
 * @Title 库存呆滞报表
 * @Description 库存呆滞报表
 * @ClassName  StockDullInfoController
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-8 zwn 创建类 
 */
@RestController
@RequestMapping("/webmvc/api/stockDullInfo")
public class StockDullInfoController {
	
	
	/**
	 * 呆滞报表查询
	 * @param map
	 * @return
	 */
	@PostMapping("/query")
	public Object qureyStockeDullInfo(@RequestBody Map<String, Object>map){
		//组织机构
		String defDataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		
		//获取到一个对象
		StockDullInfoDao  dullInfoDao = new StockDullInfoDao();
		
		String whCode ="";
		String itemAttr="";
		String itemGenre="";
		String itemType="";
		String abcType="";
		String dataAuth=defDataAuth;

		
		
		//仓库       生产分类	物料分组 	 存货类别  	 ABC类		
		if(map.containsKey("whCode")) {
			whCode = StrKit.isBlankIfStr(map.get("whCode"))?"":StrKit.toString(map.get("whCode"));}
		
		if(map.containsKey("itemAttr")) {
			itemAttr = StrKit.isBlankIfStr(map.get("itemAttr"))?"":StrKit.toString(map.get("itemAttr"));}
		

		if(map.containsKey("itemGenre")) {
			itemGenre = StrKit.isBlankIfStr(map.get("itemGenre"))?"":StrKit.toString(map.get("itemGenre"));}

		if(map.containsKey("itemType")) {
			itemType = StrKit.isBlankIfStr(map.get("itemType"))?"":StrKit.toString(map.get("itemType"));}

		if(map.containsKey("abcType")) {
			abcType = StrKit.isBlankIfStr(map.get("abcType"))?"":StrKit.toString(map.get("abcType"));}
		
		if(map.containsKey("dataAuth")) {
			abcType = StrKit.isBlankIfStr(map.get("dataAuth"))?"":StrKit.toString(map.get("dataAuth"));}
		
		 List<StockDullInfoVo> queryInfo = dullInfoDao.queryInfo(whCode, itemAttr, itemGenre, itemType, abcType,dataAuth);
		
		
		
		return Result.success(queryInfo);
	}

}
