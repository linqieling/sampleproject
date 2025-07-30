package moredev.wmsinfo.purchasemanagement.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;

/**
 * 
 * @ClassName: PurchaseOrderDetailVo
 * @Description:采购单明细虚拟模型 
 * @author wangxiang
 * @date 2022-10-11 09:45:30
 */
public class PurchaseOrderDetailVo extends PurchaseOrderDetail{
	
	
	/**
	 * 物料id
	 */
	@BussVirtualColumn	
	@JsonProperty("coItemId")
	private String coItemId;
	
	/**
	 * 物料料号
	 */
	@BussVirtualColumn	
	@JsonProperty("itemCode")
	private String itemCode;
	
	/**
	 * 物料名称
	 */
	@BussVirtualColumn	
	@JsonProperty("itemName")
	private String itemName;
	
	/**
	 * 物料规格
	 */
	@BussVirtualColumn	
	@JsonProperty("itemSpec")
	private String itemSpec;
	
	
	

	public String getCoItemId() {
		return coItemId;
	}

	public void setCoItemId(String coItemId) {
		this.coItemId = coItemId;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}


	
	
	
}
