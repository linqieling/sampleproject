package moredev.mesinfo.productionplan.productiontasks.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * 
 * @Title 工艺参数VO
 * @description 工艺参数VO
 * @ClassName TechnicsParamVo.java
 * @author mkc
 * @version 1.0 developer 2023年4月27日 下午2:16:45 created
 * @see TechnicsParamVo.java
 * @since 2023年4月27日 下午2:16:45
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class TechnicsParamVo {
	@Column(name = "ID")
	@JsonProperty("id")
	private String id;
	
	/**
	 * 产品料号
	 */
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	
	/**
	 * 产品版本
	 */
	@Column(name = "ITEM_VER")
	@JsonProperty("itemVer")
	private String itemVer;
	
	/**
	 * 生产面别
	 */
	@Column(name = "PRODUCT_SIDE_NAME")
	@JsonProperty("productSideName")
	private String productSideName;
	
	/**
	 * 生产工序
	 */
	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	
	/**
	 * 工序参数名称
	 */
	@Column(name = "PARAM_NAME")
	@JsonProperty("paramName")
	private String paramName;
	
	/**
	 * 工序参数编码
	 */
	@Column(name = "PARAM_CODE")
	@JsonProperty("paramCode")
	private String paramCode;
	
	/**
	 * 是否展示
	 */
	@Column(name = "IS_DISPLAY")
	@JsonProperty("isDisplay")
	private String isDisplay;
	
	/**
	 * 参数属性
	 */
	@Column(name = "PARAM_ATTR")
	@JsonProperty("paramAttr")
	private String paramAttr;
	
	/**
	 * 参数属性名称
	 */
	@Column(name = "PARAM_ATTR_NAME")
	@JsonProperty("paramAttrName")
	private String paramAttrName;
	
	/**
	 * 值域类型
	 */
	@Column(name = "PARAM_RANGE")
	@JsonProperty("paramRange")
	private String paramRange;
	
	/**
	 * 值域类型名称
	 */
	@Column(name = "PARAM_RANGE_NAME")
	@JsonProperty("paramRangeName")
	private String paramRangeName;
	
	/**
	 * 上限值/固定值
	 */
	@Column(name = "MAX_VALUE")
	@JsonProperty("maxValue")
	private String maxValue;
	
	/**
	 * 下限值
	 */
	@Column(name = "MIN_VALUE")
	@JsonProperty("minValue")
	private String minValue;
	
	/**
	 * 单位
	 */
	@Column(name = "PARAM_UNIT")
	@JsonProperty("paramUnit")
	private String paramUnit;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemVer() {
		return itemVer;
	}

	public void setItemVer(String itemVer) {
		this.itemVer = itemVer;
	}

	public String getProductSideName() {
		return productSideName;
	}

	public void setProductSideName(String productSideName) {
		this.productSideName = productSideName;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getParamName() {
		return paramName;
	}

	public void setParamName(String paramName) {
		this.paramName = paramName;
	}

	public String getParamCode() {
		return paramCode;
	}

	public void setParamCode(String paramCode) {
		this.paramCode = paramCode;
	}

	public String getIsDisplay() {
		return isDisplay;
	}

	public void setIsDisplay(String isDisplay) {
		this.isDisplay = isDisplay;
	}

	public String getParamAttr() {
		return paramAttr;
	}

	public void setParamAttr(String paramAttr) {
		this.paramAttr = paramAttr;
	}

	public String getParamAttrName() {
		return paramAttrName;
	}

	public void setParamAttrName(String paramAttrName) {
		this.paramAttrName = paramAttrName;
	}

	public String getParamRange() {
		return paramRange;
	}

	public void setParamRange(String paramRange) {
		this.paramRange = paramRange;
	}

	public String getParamRangeName() {
		return paramRangeName;
	}

	public void setParamRangeName(String paramRangeName) {
		this.paramRangeName = paramRangeName;
	}

	public String getMaxValue() {
		return maxValue;
	}

	public void setMaxValue(String maxValue) {
		this.maxValue = maxValue;
	}

	public String getMinValue() {
		return minValue;
	}

	public void setMinValue(String minValue) {
		this.minValue = minValue;
	}

	public String getParamUnit() {
		return paramUnit;
	}

	public void setParamUnit(String paramUnit) {
		this.paramUnit = paramUnit;
	}
	
	
}
