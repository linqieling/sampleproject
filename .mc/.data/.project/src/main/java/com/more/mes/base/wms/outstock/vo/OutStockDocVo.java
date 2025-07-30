package com.more.mes.base.wms.outstock.vo;

import java.util.ArrayList;

import moredev.wmsinfo.logisticcenter.returnmanagement.port.vo.WmsOutstockItemVo;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;

public class OutStockDocVo extends WmsOutstockDoc {
	
		
	ArrayList<WmsOutstockItemVo> outStockItems;
	
	//供应商编码
	private String supplierCode;
	//客户编码
	private String custCode;


	public ArrayList<WmsOutstockItemVo> getOutStockItems() {
		return outStockItems;
	}

	public void setOutStockItems(ArrayList<WmsOutstockItemVo> outStockItems) {
		this.outStockItems = outStockItems;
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
