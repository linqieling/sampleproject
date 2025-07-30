package moredev.datacenter.warehousedata.web.vo;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 库龄分析页面数据
 * @author zwn
 *2022-12-14
 */
public class StockAgeInfoVo  {
	
	
	/**
	* 库龄周期
	*/
	@BussVirtualColumn(alias = "MONTH_COUNT")
	@JsonProperty("monthCount")
	private String monthCount;
	/**
	* 库存数
	*/
	@BussVirtualColumn(alias = "ITEM_QTY")
	@JsonProperty("itemQty")
	private String itemQty;
	/**
	* 比例
	*/
	@BussVirtualColumn(alias = "MONTH_VALUE")
	@JsonProperty("monthValue")
	private String monthValue;

	

	public String getMonthCount() {
		return this.monthCount;
	}

	public void setMonthCount(String monthCount) {
		this.monthCount = monthCount;
	}

	public String getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(String itemQty) {
		this.itemQty = itemQty;
	}

	public String getMonthValue() {
		return this.monthValue;
	}

	public void setMonthValue(String monthValue) {
		this.monthValue = monthValue;
	}

}
