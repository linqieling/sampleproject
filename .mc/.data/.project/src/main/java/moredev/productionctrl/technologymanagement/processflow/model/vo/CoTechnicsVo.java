package moredev.productionctrl.technologymanagement.processflow.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年1月18日 上午10:53:04
 */
public class CoTechnicsVo extends CoTechnics {
	/**
	 * 生产阶别显示值
	 */
	@Column(name = "PRODUCT_STEP_VALUE")
	@JsonProperty("productStepValue")
	private String productStepValue;
	/**
	 * 生产面别显示值
	 */
	@Column(name = "PRODUCT_SIDE_VALUE")
	@JsonProperty("productSideValue")
	private String productSideValue;
	/**
	 * 组织机构名称
	 */
	@Column(name = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	 * 有效标识
	 */
	@Column(name = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;

	public String getProductStepValue() {
		return productStepValue;
	}

	public void setProductStepValue(String productStepValue) {
		this.productStepValue = productStepValue;
	}

	public String getProductSideValue() {
		return productSideValue;
	}

	public void setProductSideValue(String productSideValue) {
		this.productSideValue = productSideValue;
	}

	public String getDataAuthName() {
		return dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getIsValid() {
		return isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}

}

