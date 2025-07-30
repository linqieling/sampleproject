package com.more.mes.base.materialinfo.func;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.materialinfo.CoBom;
import com.more.mes.base.materialinfo.BussMaterialInfo;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;

@RestController
@RequestMapping("/webmvc/api/material")
public class MaterialInfoCommonController {

	/**
	 * 
	 * @MethodName: queryCoItemVerList
	 * @Description: 获取物料拥有的BOM列表
	 * @author wangxiang
	 * @param coItemId
	 * @return List<CoBom>
	 * @date 2022-08-26 05:42:26
	 */
	@GetMapping("/bomlistbyitem/{coItemId}")
	@ResponseBody
    public List<CoBom> queryBomListByItem(@PathVariable("coItemId") String coItemId) {

		BussMaterialInfo buss = new BussMaterialInfo();
		
        return buss.queryBomListByItem(coItemId);
	}
	/**
	 * 
	 * @MethodName: queryCoItemVerList
	 * @Description: 获取物料拥有的BOM列表
	 * @author yuhp
	 * @param coItemId
	 * @return List<CoBom>
	 * @date 2022-08-26 05:42:26
	 */
	@GetMapping("/{coItemId}")
	@ResponseBody
    public List<CoItem> queryItemInfo(@PathVariable("coItemId") String coItemId) {

		BussMaterialInfo buss = new BussMaterialInfo();
		
        return buss.queryItemInfo(coItemId);
	}
}
