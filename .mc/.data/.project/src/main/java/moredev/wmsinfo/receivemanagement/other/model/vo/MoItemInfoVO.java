package moredev.wmsinfo.receivemanagement.other.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MoItemInfoVO {

	/**
	 * 制令单号
	 */
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	 * 物料名称
	 */
	@JsonProperty("itemName")
	private String itemName;
	/**
	 * 物料料号
	 */
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	 * 物料规格
	 */
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	 * 物料分组
	 */
	@JsonProperty("itemGenre")
	private String itemGenre;
	/**
	 * 物料料号ID
	 */
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	 * 计划数量
	 */
	@JsonProperty("planQty")
	private String planQty;
	/**
	 * 用料数量
	 */
	@JsonProperty("itemQty")
	private String itemQty;

	public String getConnectDoc() {
		return connectDoc;
	}

	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getItemGenre() {
		return itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getPlanQty() {
		return planQty;
	}

	public void setPlanQty(String planQty) {
		this.planQty = planQty;
	}

	public String getItemQty() {
		return itemQty;
	}

	public void setItemQty(String itemQty) {
		this.itemQty = itemQty;
	}

}
