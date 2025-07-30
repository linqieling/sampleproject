package com.more.mes.base.wms.recheck.info.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**  
* @ClassName: RecheckItemVo  
* @Description: 获取库存物料的Vo  
* @author chs
* @date 2022年10月21日  
*    
*/  
public class RecheckItemVo {
	
	@JsonProperty("supplierId")
	private String supplierId;
	
	@JsonProperty("custId")
	private String custId;
	
	@JsonProperty("itemId")
	private String itemId;
	
	@JsonProperty("itemSn")
	private String itemSn;
	
	@JsonProperty("whId")
	private String whId;
	
	@JsonProperty("itemLot")
	private String itemLot;
	
	@JsonProperty("isOver")
	private String isOver;
	
	@JsonProperty("endtime")
	private String endtime;
	
	@JsonProperty("begintime")
	private String begintime;
	
	@JsonProperty("offset")
	private int offset;
	
	@JsonProperty("limit")
	private int  limit;

	public String getSupplierId() {
		return supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getItemSn() {
		return itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getWhId() {
		return whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
	}

	public String getItemLot() {
		return itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}

	public String getIsOver() {
		return isOver;
	}

	public void setIsOver(String isOver) {
		this.isOver = isOver;
	}

	public String getEndtime() {
		return endtime;
	}

	public void setEndtime(String endtime) {
		this.endtime = endtime;
	}

	public String getBegintime() {
		return begintime;
	}

	public void setBegintime(String begintime) {
		this.begintime = begintime;
	}

	public int getOffset() {
		return offset;
	}

	public void setOffset(int offset) {
		this.offset = offset;
	}

	public int getLimit() {
		return limit;
	}

	public void setLimit(int limit) {
		this.limit = limit;
	}
	
	
}
