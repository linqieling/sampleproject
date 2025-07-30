package moredev.systemmodel.datacollection.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;

public class MoNumberInfoVo extends PmMoBase {

	/**
	 * 物料名称
	 */
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	 * 物料规格
	 */
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	/**
	 * bomId
	 */
	@Column(name = "BOM_ID")
	@JsonProperty("bomId")
	private String bomId;

	/**
	 * 物料料号
	 */
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	 * 版本
	 */
	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	
	/**
	 * 面别
	 */
	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	
	/**
	 * 阶别
	 */
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	

	/**
	 * 计划数
	 */
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;

	/**
	 * 不良数
	 */
	@Column(name = "SCRAP_QTY")
	@JsonProperty("scrapQty")
	private BigDecimal scrapQty;

	/**
	 * 产出数量
	 */
	@Column(name = "INPUT_QTY")
	@JsonProperty("inputQty")
	private BigDecimal inputQty;

	/**
	 * 投入数量
	 */
	@Column(name = "OUTPUT_QTY")
	@JsonProperty("outputQty")
	private BigDecimal outputQty;

	/**
	 * 良品数
	 */
	@Column(name = "GOOD_QTY")
	@JsonProperty("goodQty")
	private BigDecimal goodQty;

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

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getModelVer() {
		return modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public BigDecimal getGoodQty() {
		return goodQty;
	}

	public void setGoodQty(BigDecimal goodQty) {
		this.goodQty = goodQty;
	}

	public String getBomId() {
		return bomId;
	}

	public void setBomId(String bomId) {
		this.bomId = bomId;
	}

	public String getProductSide() {
		return productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getProductStep() {
		return productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public BigDecimal getPlanQty() {
		return planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public BigDecimal getScrapQty() {
		return scrapQty;
	}

	public void setScrapQty(BigDecimal scrapQty) {
		this.scrapQty = scrapQty;
	}

	public BigDecimal getInputQty() {
		return inputQty;
	}

	public void setInputQty(BigDecimal inputQty) {
		this.inputQty = inputQty;
	}

	public BigDecimal getOutputQty() {
		return outputQty;
	}

	public void setOutputQty(BigDecimal outputQty) {
		this.outputQty = outputQty;
	}

}
