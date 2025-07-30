package moredev.systemmodel.datacollection.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class TechItemVo {

	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;

	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@BussVirtualColumn(alias = "CONTROL_QTY")
	@JsonProperty("controlQty")
	private BigDecimal controlQty;

	@BussVirtualColumn(alias = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;

	@BussVirtualColumn(alias = "ASSY_SEQ")
	@JsonProperty("assySeq")
	private BigDecimal assySeq;

	@BussVirtualColumn(alias = "BARCODE_RULE")
	@JsonProperty("barcodeRule")
	private String barcodeRule;

	@BussVirtualColumn(alias = "KEYP_SN")
	@JsonProperty("KEYP_SN")
	private String keypSn;

	@BussVirtualColumn(alias = "KEYP_QTY")
	@JsonProperty("KEYP_QTY")
	private BigDecimal keypQty;

	public String getItemType() {
		return itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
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

	public BigDecimal getControlQty() {
		return controlQty;
	}

	public void setControlQty(BigDecimal controlQty) {
		this.controlQty = controlQty;
	}

	public String getItemSource() {
		return itemSource;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

	public BigDecimal getAssySeq() {
		return assySeq;
	}

	public void setAssySeq(BigDecimal assySeq) {
		this.assySeq = assySeq;
	}

	public String getBarcodeRule() {
		return barcodeRule;
	}

	public void setBarcodeRule(String barcodeRule) {
		this.barcodeRule = barcodeRule;
	}

	public String getKeypSn() {
		return keypSn;
	}

	public void setKeypSn(String keypSn) {
		this.keypSn = keypSn;
	}

	public BigDecimal getKeypQty() {
		return keypQty;
	}

	public void setKeypQty(BigDecimal keypQty) {
		this.keypQty = keypQty;
	}

}
