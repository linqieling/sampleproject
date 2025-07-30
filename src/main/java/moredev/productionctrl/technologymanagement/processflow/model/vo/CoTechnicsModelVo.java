package moredev.productionctrl.technologymanagement.processflow.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:工艺与产品料号关联信息表业务对象
 * @version 1.0
 * @author hqj
 * @date 2023年1月12日 下午5:54:20
 */
public class CoTechnicsModelVo {
 
	/**
	 * 工艺与产品料号关联信息表主键
	 */
	@Column(name = "ID")
	@JsonProperty("id")
	private String id;

	/**
	 * 产品id
	 */
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;

	/**
	 * 工艺id
	 */
	@Column(name = "TECH_ID")
	@JsonProperty("techId")
	private String techId;

	/**
	 * 产品料号ID
	 */
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	
	/**
	 * 产品料号
	 */
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	/**
	 * 产品版本
	 */
	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;

	/**
	 * 产品名称
	 */
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	 * 产品规格
	 */
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	 * 组织机构名称
	 */
	@Column(name = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;

	/**
	 * 工艺类型
	 */
	@Column(name = "TECH_TYPE")
	@JsonProperty("techType")
	private String techType;

	/**
	 * 生产阶别
	 */
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;

	/**
	 * 生产面别
	 */
	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;

	public String getTechType() {
		return techType;
	}

	public void setTechType(String techType) {
		this.techType = techType;
	}

	public String getProductStep() {
		return productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getProductSide() {
		return productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getModelCodeId() {
		return modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getTechId() {
		return techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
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

	public String getDataAuthName() {
		return dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

}

