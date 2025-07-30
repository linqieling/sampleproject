package com.more.mes.base.forbiddenitem.service;

import com.more.buss.db.forbiddenmaterials.CoItemForbidden;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.forbiddenitem.BussForbiddenitem;

/**
 * @ClassName  禁用料校验
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月15日下午1:35:45
 */
public class ForbiddenItemService {
	BussForbiddenitem bussForbiddenitem=new BussForbiddenitem();
	public String checkForbiddenType(CoItemForbidden coItemForbidden, String dataAuth,String id) {
		String  msg="";
		int count=0;
		//禁用类型
		String forBiddenType =StrKit.toString(coItemForbidden.getForbiddenType()); 
		//禁用料物料料号
		String itemId =StrKit.toString(coItemForbidden.getItemCodeId());
		//工单号
		String projectNo =StrKit.toString(coItemForbidden.getProjectNo());
		//产品ID
		String modelId =StrKit.toString(coItemForbidden.getModelCodeId());
		if ("1".equals(forBiddenType)) {
		  count=bussForbiddenitem.onlyItemCode(itemId,dataAuth,id);
		  if(count >0) {
		    msg="同一个组织机构下，禁用类型为全局禁用料不可重复"; 
		  }
		}else if ("2".equals(forBiddenType)) {
		  count=bussForbiddenitem.onlyPorjectNo(itemId,projectNo,dataAuth,id);
		  msg="同一个组织机构下，禁用类型为工单，工单不可重复"; 
		}else {
		  count=bussForbiddenitem.onlyItemId(itemId,modelId,dataAuth,id);
		  msg="同一个组织机构下，禁用类型为产品，产品不可重复"; 
		}
		if(count==0) {
			msg="OK";
		}
		return msg;
	}

}
