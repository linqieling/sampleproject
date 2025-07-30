package com.more.mes.base.wms.stockmateria.bean;

/**
 * @ClassName FreeseInfo
 * @Description: 冻结解冻明细信息
 * @version v1.0
 * @author lgh
 * @date 2022年10月20日上午10:00:35
 */
public class FreeseInfo {
	private int Id;
	private String itemSn;
	private String areaName;
	private String supplierName;
	private String customer;
	public int getId() {
		return Id;
	}
	public void setId(int id) {
		Id = id;
	}
	public String getItemSn() {
		return itemSn;
	}
	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}
	public String getAreaName() {
		return areaName;
	}
	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}
	public String getSupplierName() {
		return supplierName;
	}
	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}
	public String getCustomer() {
		return customer;
	}
	public void setCustomer(String customer) {
		this.customer = customer;
	}
	
	
	

}
