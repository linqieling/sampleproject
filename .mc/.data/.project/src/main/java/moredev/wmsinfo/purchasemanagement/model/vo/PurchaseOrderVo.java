package moredev.wmsinfo.purchasemanagement.model.vo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;

/**
 * 
 * @ClassName: PurchaseOrderVo
 * @Description: 采购单虚拟模型
 * @author wangxiang
 * @date 2022-09-05 02:19:59
 */
public class PurchaseOrderVo extends PurchaseOrder {
	
	/**
	 * 供应商名称
	 */
	@BussVirtualColumn	
	@JsonProperty("supplierName")
	private String supplierName;
	
	/**
	 * 供应商编码
	 */
	@BussVirtualColumn	
	@JsonProperty("supplierCode")
	private String supplierCode;
	
	/**
	 * 明细
	 */
	List<PurchaseOrderDetailVo> detailList ;
	

	public String getSupplierName() {
		return supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public String getSupplierCode() {
		return supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public List<PurchaseOrderDetailVo> getDetailList() {
		return detailList;
	}

	public void setDetailList(List<PurchaseOrderDetailVo> detailList) {
		this.detailList = detailList;
	}

	
}
