package moredev.datacenter.quality.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：首件检验样本不良数据分析报表模型
* @author ztf
* 2023-11-02
*/
@BussVirtualTable
@DataVersion
public class FirstBadData   {

	/**
	* 检验单号
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "DOC_STATUS")
	@JsonProperty("docStatus")
	private String docStatus;
	/**
	* 检验结果
	*/
	@BussVirtualColumn(alias = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* TEST_RESULT_NAME
	*/
	@BussVirtualColumn(alias = "TEST_RESULT_NAME")
	@JsonProperty("testResultName")
	private String testResultName;
	/**
	* 机种料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 线别
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 样本数
	*/
	@BussVirtualColumn(alias = "TOTAL_COUNT")
	@JsonProperty("totalCount")
	private BigDecimal totalCount;
	/**
	* 不良样本数
	*/
	@BussVirtualColumn(alias = "ACO_COUNT")
	@JsonProperty("acoCount")
	private BigDecimal acoCount;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* DATA_AUTH_NAME
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* ITEM_MODEL
	*/
	@BussVirtualColumn(alias = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
	/**
	* AREA_SN
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* CREATE_TIME
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 产品ID
	*/
	@BussVirtualColumn(alias = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 产品版本
	*/
	@BussVirtualColumn(alias = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getDocStatus() {
		return this.docStatus;
	}

	public void setDocStatus(String docStatus) {
		this.docStatus = docStatus;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getTestResultName() {
		return this.testResultName;
	}

	public void setTestResultName(String testResultName) {
		this.testResultName = testResultName;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public BigDecimal getTotalCount() {
		return this.totalCount;
	}

	public void setTotalCount(BigDecimal totalCount) {
		this.totalCount = totalCount;
	}

	public BigDecimal getAcoCount() {
		return this.acoCount;
	}

	public void setAcoCount(BigDecimal acoCount) {
		this.acoCount = acoCount;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getItemModel() {
		return this.itemModel;
	}

	public void setItemModel(String itemModel) {
		this.itemModel = itemModel;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}


}