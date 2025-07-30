package moredev.mesinfo.productionplan.productiontasks.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年2月9日 下午3:47:44
 */
public class StandTimeVo {
	@Column(name = "ID")
	@JsonProperty("id")
	private String id;

	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;

	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	@Column(name = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;

	@Column(name = "STAND_TIME")
	@JsonProperty("standTime")
	private String standTime;

	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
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

	public String getStandTime() {
		return standTime;
	}

	public void setStandTime(String standTime) {
		this.standTime = standTime;
	}

	public String getProductSide() {
		return productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

}

