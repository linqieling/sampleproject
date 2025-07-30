package com.more.mes.base.qm.testitem.config.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**  
* @ClassName: QmTestItemSettingSubVo  
* @Description: 检验模板中的数据(这里用一句话描述这个类的作用)  
* @author chs
* @date 2022年9月29日  
*    
*/  
public class QmTestItemSettingSubVo {
	
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	
	@Column(name = "TEST_ITEM_SN")
	@JsonProperty("testItemSn")
	private String testItemSn;

	@Column(name = "TEST_ITEM_NAME")
	@JsonProperty("testItemName")
	private String testItemName;

	@Column(name = "TEST_ITEM_TYPE")
	@JsonProperty("testItemType")
	private String testItemType;
	
	@Column(name = "TEST_RANGE")
	@JsonProperty("testRange")
	private String testRange;
	
	@Column(name = "MAX_VALUE")
	@JsonProperty("maxValue")
	private String maxValue;
	
	@Column(name = "MIN_VALUE")
	@JsonProperty("minValue")
	private String minValue;
	
	@Column(name = "TEST_UNIT")
	@JsonProperty("testUnit")
	private String testUnit;
	
	@Column(name = "UNIT")
	@JsonProperty("unit")
	private String unit;
	
	@Column(name = "TEST_DEVICE_TYPE")
	@JsonProperty("testDeviceType")
	private String testDeviceType;
	
	@Column(name = "TEST_ORDER")
	@JsonProperty("testOrder")
	private String testOrder;
	
	@Column(name = "TEST_WAY")
	@JsonProperty("testWay")
	private String testWay;
	
	@Column(name = "TEST_CONTENT")
	@JsonProperty("testContent")
	private String testContent;

	public String getTestStep() {
		return testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getTestItemSn() {
		return testItemSn;
	}

	public void setTestItemSn(String testItemSn) {
		this.testItemSn = testItemSn;
	}

	public String getTestItemName() {
		return testItemName;
	}

	public void setTestItemName(String testItemName) {
		this.testItemName = testItemName;
	}

	public String getTestItemType() {
		return testItemType;
	}

	public void setTestItemType(String testItemType) {
		this.testItemType = testItemType;
	}

	public String getTestRange() {
		return testRange;
	}

	public void setTestRange(String testRange) {
		this.testRange = testRange;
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

	public String getTestUnit() {
		return testUnit;
	}

	public void setTestUnit(String testUnit) {
		this.testUnit = testUnit;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getTestDeviceType() {
		return testDeviceType;
	}

	public void setTestDeviceType(String testDeviceType) {
		this.testDeviceType = testDeviceType;
	}

	public String getTestOrder() {
		return testOrder;
	}

	public void setTestOrder(String testOrder) {
		this.testOrder = testOrder;
	}

	public String getTestWay() {
		return testWay;
	}

	public void setTestWay(String testWay) {
		this.testWay = testWay;
	}

	public String getTestContent() {
		return testContent;
	}

	public void setTestContent(String testContent) {
		this.testContent = testContent;
	}
}
