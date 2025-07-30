package com.more.mes.base.wms.receive.vo;

import java.math.BigDecimal;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * 
 * @ClassName: WmsReceiveItemVo
 * @Description: 物料清单虚拟模型
 * @author wangxiang
 * @date 2022-09-08 09:58:25
 */
public class WmsReceiveItemVo extends WmsReceiveItem {
	
	//项次
	private  BigDecimal itemSeq;
	//采购单号
	private String poDoc;
	//物料规格
	private String itemSpec;
	//仓库编码
	private String areaSn;
	
	 
	
	public BigDecimal getItemSeq() {
		return itemSeq;
	}
	public void setItemSeq(BigDecimal itemSeq) {
		this.itemSeq = itemSeq;
	}
	public String getPoDoc() {
		return poDoc;
	}
	public void setPoDoc(String poDoc) {
		this.poDoc = poDoc;
	}
	public String getItemSpec() {
		return itemSpec;
	}
	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}
	public String getAreaSn() {
		return areaSn;
	}
	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}
}
