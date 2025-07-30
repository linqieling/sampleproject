package moredev.supplychain.scmlog.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description: 采购单同步时采购单据的业务对象
 * @version 1.0
 * @author hqj
 * @date 2024年2月23日 上午10:28:19
 */
public class PoDocInfoVo {
	@Column(name = "PURCHASE_CODE")
	@JsonProperty("purchaseCode")
	private String purchaseCode;

	@Column(name = "EXT_COLUMN1")
	@JsonProperty("extColumn1")
	private String extColumn1;

	@Column(name = "SUPPLIER_CODE")
	@JsonProperty("supplierCode")
	private String supplierCode;

	@Column(name = "PURCHASE_STATUS")
	@JsonProperty("purchaseStatus")
	private String purchaseStatus;

	@Column(name = "RECEIVE_DATE")
	@JsonProperty("receiveDate")
	private String receiveDate;

	@Column(name = "PURCHASE_STYLE")
	@JsonProperty("purchaseStyle")
	private String purchaseStyle;

	public String getPurchaseStyle() {
		return purchaseStyle;
	}

	public void setPurchaseStyle(String purchaseStyle) {
		this.purchaseStyle = purchaseStyle;
	}

	public String getPurchaseCode() {
		return purchaseCode;
	}

	public void setPurchaseCode(String purchaseCode) {
		this.purchaseCode = purchaseCode;
	}

	public String getExtColumn1() {
		return extColumn1;
	}

	public void setExtColumn1(String extColumn1) {
		this.extColumn1 = extColumn1;
	}

	public String getSupplierCode() {
		return supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public String getPurchaseStatus() {
		return purchaseStatus;
	}

	public void setPurchaseStatus(String purchaseStatus) {
		this.purchaseStatus = purchaseStatus;
	}

	public String getReceiveDate() {
		return receiveDate;
	}

	public void setReceiveDate(String receiveDate) {
		this.receiveDate = receiveDate;
	}

}

