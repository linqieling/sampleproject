package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.Column;

@BussVirtualTable
public class ProSnInfoVo {

	@Column(name = "MKEY")
	@JsonProperty("mkey")
	private String mkey;

	@Column(name = "VAL")
	@JsonProperty("val")
	private String val;

	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;

	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;

	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;

	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;

	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;

	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;

	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;

	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;

	@Column(name = "PRO_QTY")
	@JsonProperty("proQty")
	private String proQty;

	@Column(name = "IS_SCRAP")
	@JsonProperty("isScrap")
	private String isScrap;

	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;

	@Column(name = "NEXT_GROUP_ID")
	@JsonProperty("nextGroupId")
	private String nextGroupId;

	@Column(name = "NEXT_GROUP_CODE")
	@JsonProperty("nextGroupCode")
	private String nextGroupCode;

	public String getMkey() {
		return mkey;
	}

	public void setMkey(String mkey) {
		this.mkey = mkey;
	}

	public String getVal() {
		return val;
	}

	public void setVal(String val) {
		this.val = val;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getModelCode() {
		return modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getAreaSn() {
		return areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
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

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getProductSide() {
		return productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getModelVer() {
		return modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getProQty() {
		return proQty;
	}

	public void setProQty(String proQty) {
		this.proQty = proQty;
	}

	public String getIsScrap() {
		return isScrap;
	}

	public void setIsScrap(String isScrap) {
		this.isScrap = isScrap;
	}

	public String getProductStep() {
		return productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getNextGroupId() {
		return nextGroupId;
	}

	public void setNextGroupId(String nextGroupId) {
		this.nextGroupId = nextGroupId;
	}

	public String getNextGroupCode() {
		return nextGroupCode;
	}

	public void setNextGroupCode(String nextGroupCode) {
		this.nextGroupCode = nextGroupCode;
	}

	public String getModelCodeId() {
		return modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

}
