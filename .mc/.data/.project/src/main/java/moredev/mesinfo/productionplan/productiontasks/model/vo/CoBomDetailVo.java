package moredev.mesinfo.productionplan.productiontasks.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description: 产品Bom信息业务类
 * @version 1.0
 * @author hqj
 * @date 2023年1月31日 上午9:22:43
 */
public class CoBomDetailVo {

	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;

	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;

	@Column(name = "UNIT")
	@JsonProperty("unit")
	private String unit;

	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private String itemQty;

	@Column(name = "POINT_LOCATION")
	@JsonProperty("pointLocation")
	private String pointLocation;

	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getModelCodeId() {
		return modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getProductStep() {
		return productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemQty() {
		return itemQty;
	}

	public void setItemQty(String itemQty) {
		this.itemQty = itemQty;
	}

	public String getPointLocation() {
		return pointLocation;
	}

	public void setPointLocation(String pointLocation) {
		this.pointLocation = pointLocation;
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

