package moredev.datacenter.quality.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：FQC样本不良率样式二模型
* @author wy
* 2023-11-02
*/
@BussVirtualTable
@DataVersion
public class FqcHarmTwo   {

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
	* DOC_NO
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* STATUS
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* ITEM_MODEL
	*/
	@BussVirtualColumn(alias = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
	/**
	* TEST_RESULT
	*/
	@BussVirtualColumn(alias = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* ITEM_CODE
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* ITEM_CODE_ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* CUST_ID
	*/
	@BussVirtualColumn(alias = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* CUST_CODE
	*/
	@BussVirtualColumn(alias = "CUST_CODE")
	@JsonProperty("custCode")
	private String custCode;
	/**
	* SUPPLIER_ID
	*/
	@BussVirtualColumn(alias = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* AREA_ID
	*/
	@BussVirtualColumn(alias = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* AREA_SN
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* AREA_NAME
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* CREATE_TIME
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* DATA_AUTH_NAME
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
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
	* 产品BOMID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 产品版本
	*/
	@BussVirtualColumn(alias = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;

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

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getItemModel() {
		return this.itemModel;
	}

	public void setItemModel(String itemModel) {
		this.itemModel = itemModel;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getCustCode() {
		return this.custCode;
	}

	public void setCustCode(String custCode) {
		this.custCode = custCode;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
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

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}


}