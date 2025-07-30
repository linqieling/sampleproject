package com.more.mes.base.wms.receive.vo;

import java.util.ArrayList;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

public class ReceiveDocVo extends WmsReceiveDoc{
	
	//入库单物料列表
	private ArrayList<WmsReceiveItemVo> receiveItems;
	//供应商编码
	private String supplierCode;
	//客户编码
	private String custCode;


	public ArrayList<WmsReceiveItemVo> getReceiveItems() {
		return receiveItems;
	}

	public void setReceiveItems(ArrayList<WmsReceiveItemVo> receiveItems) {
		this.receiveItems = receiveItems;
	}

	public String getSupplierCode() {
		return supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public String getCustCode() {
		return custCode;
	}

	public void setCustCode(String custCode) {
		this.custCode = custCode;
	}



}
