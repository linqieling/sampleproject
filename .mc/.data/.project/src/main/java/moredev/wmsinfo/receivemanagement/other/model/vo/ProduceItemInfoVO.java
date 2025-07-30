package moredev.wmsinfo.receivemanagement.other.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ProduceItemInfoVO {

	/**
	 * 出库单号
	 */
	@JsonProperty("docNo")
	private String docNo;
	/**
	 * 关联单号
	 */
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	 * 物料料号
	 */
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	 * 物料名称
	 */
	@JsonProperty("itemName")
	private String itemName;
	/**
	 * 物料规格
	 */
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	 * 物料id
	 */
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	 * 出库数量
	 */
	@JsonProperty("itemQty")
	private String itemQty;
	/**
	 * 计划数量
	 */
	@JsonProperty("planQty")
	private String planQty;

	public String getDocNo() {
		return docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getConnectDoc() {
		return connectDoc;
	}

	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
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

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemQty() {
		return itemQty;
	}

	public void setItemQty(String itemQty) {
		this.itemQty = itemQty;
	}

	public String getPlanQty() {
		return planQty;
	}

	public void setPlanQty(String planQty) {
		this.planQty = planQty;
	}

}
