package com.more.mes.base.qm.mrb.info.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:51:27
 * @description
 */
public class QmInspectItemInfoVo {
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;

	@Column(name = "TEST_ITEM_TYPE")
	@JsonProperty("testItemType")
	private String testItemType;
	
	@Column(name = "TEST_ITEM_SN")
	@JsonProperty("testItemSn")
	private String testItemSn;
	
	@Column(name = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;
	
	@Column(name = "ERROR_NAME")
	@JsonProperty("errorName")
	private String errorName;
	
	@Column(name = "ERROR_LEVEL")
	@JsonProperty("errorLevel")
	private String errorLevel;
	
	@Column(name = "ERROR_QTY")
	@JsonProperty("errorQty")
	private String errorQty;

	public String getItemSn() {
		return itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getTestItemType() {
		return testItemType;
	}

	public void setTestItemType(String testItemType) {
		this.testItemType = testItemType;
	}

	public String getTestItemSn() {
		return testItemSn;
	}

	public void setTestItemSn(String testItemSn) {
		this.testItemSn = testItemSn;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorName() {
		return errorName;
	}

	public void setErrorName(String errorName) {
		this.errorName = errorName;
	}

	public String getErrorLevel() {
		return errorLevel;
	}

	public void setErrorLevel(String errorLevel) {
		this.errorLevel = errorLevel;
	}

	public String getErrorQty() {
		return errorQty;
	}

	public void setErrorQty(String errorQty) {
		this.errorQty = errorQty;
	}


}
