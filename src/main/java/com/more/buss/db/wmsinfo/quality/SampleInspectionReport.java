package com.more.buss.db.wmsinfo.quality;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_样本检验报表模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class SampleInspectionReport   {

	/**
	* ITEM_SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* ITEM_CODE
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* ITEM_SPEC
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* TEST_RESULT
	*/
	@BussVirtualColumn(alias = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* TEST_RESULT_SHOW
	*/
	@BussVirtualColumn(alias = "TEST_RESULT_SHOW")
	@JsonProperty("testResultShow")
	private String testResultShow;
	/**
	* DOC_NO
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* TEST_STEP
	*/
	@BussVirtualColumn(alias = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* TEST_STEP_SHOW
	*/
	@BussVirtualColumn(alias = "TEST_STEP_SHOW")
	@JsonProperty("testStepShow")
	private String testStepShow;
	/**
	* SAMPLING_QTY
	*/
	@BussVirtualColumn(alias = "SAMPLING_QTY")
	@JsonProperty("samplingQty")
	private BigDecimal samplingQty;
	/**
	* TEST_QTY
	*/
	@BussVirtualColumn(alias = "TEST_QTY")
	@JsonProperty("testQty")
	private BigDecimal testQty;
	/**
	* ERROR_QTY
	*/
	@BussVirtualColumn(alias = "ERROR_QTY")
	@JsonProperty("errorQty")
	private BigDecimal errorQty;
	/**
	* LOSS_QTY
	*/
	@BussVirtualColumn(alias = "LOSS_QTY")
	@JsonProperty("lossQty")
	private BigDecimal lossQty;
	/**
	* CONNECT_DOC
	*/
	@BussVirtualColumn(alias = "CONNECT_DOC")
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	* TEST_USER
	*/
	@BussVirtualColumn(alias = "TEST_USER")
	@JsonProperty("testUser")
	private String testUser;
	/**
	* TEST_USER_SHOW
	*/
	@BussVirtualColumn(alias = "TEST_USER_SHOW")
	@JsonProperty("testUserShow")
	private String testUserShow;
	/**
	* TEST_TIME
	*/
	@BussVirtualColumn(alias = "TEST_TIME")
	@JsonProperty("testTime")
	private Date testTime;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* DATA_AUTH_SHOW
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_SHOW")
	@JsonProperty("dataAuthShow")
	private String dataAuthShow;
	/**
	* AREA_NAME
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getTestResultShow() {
		return this.testResultShow;
	}

	public void setTestResultShow(String testResultShow) {
		this.testResultShow = testResultShow;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getTestStepShow() {
		return this.testStepShow;
	}

	public void setTestStepShow(String testStepShow) {
		this.testStepShow = testStepShow;
	}

	public BigDecimal getSamplingQty() {
		return this.samplingQty;
	}

	public void setSamplingQty(BigDecimal samplingQty) {
		this.samplingQty = samplingQty;
	}

	public BigDecimal getTestQty() {
		return this.testQty;
	}

	public void setTestQty(BigDecimal testQty) {
		this.testQty = testQty;
	}

	public BigDecimal getErrorQty() {
		return this.errorQty;
	}

	public void setErrorQty(BigDecimal errorQty) {
		this.errorQty = errorQty;
	}

	public BigDecimal getLossQty() {
		return this.lossQty;
	}

	public void setLossQty(BigDecimal lossQty) {
		this.lossQty = lossQty;
	}

	public String getConnectDoc() {
		return this.connectDoc;
	}

	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}

	public String getTestUser() {
		return this.testUser;
	}

	public void setTestUser(String testUser) {
		this.testUser = testUser;
	}

	public String getTestUserShow() {
		return this.testUserShow;
	}

	public void setTestUserShow(String testUserShow) {
		this.testUserShow = testUserShow;
	}

	public Date getTestTime() {
		return this.testTime;
	}

	public void setTestTime(Date testTime) {
		this.testTime = testTime;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthShow() {
		return this.dataAuthShow;
	}

	public void setDataAuthShow(String dataAuthShow) {
		this.dataAuthShow = dataAuthShow;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}


}