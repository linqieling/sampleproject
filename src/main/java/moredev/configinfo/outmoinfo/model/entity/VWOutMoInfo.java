package moredev.configinfo.outmoinfo.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：制令单视图模型
* @author mkc
* 2023-04-13
*/
@BussVirtualTable
@DataVersion
public class VWOutMoInfo   {

	/**
	* PM_ID
	*/
	@BussVirtualColumn(alias = "PM_ID")
	@JsonProperty("pmId")
	private String pmId;
	/**
	* MO_NUMBER
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* MODEL_CODE
	*/
	@BussVirtualColumn(alias = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* MODEL_VER
	*/
	@BussVirtualColumn(alias = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* PROJECT_ID
	*/
	@BussVirtualColumn(alias = "PROJECT_ID")
	@JsonProperty("projectId")
	private String projectId;
	/**
	* PRODUCT_STEP
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* AREA_SN
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* PRODUCT_SIDE
	*/
	@BussVirtualColumn(alias = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* PCB_ITEM_CODE
	*/
	@BussVirtualColumn(alias = "PCB_ITEM_CODE")
	@JsonProperty("pcbItemCode")
	private String pcbItemCode;
	/**
	* PLAN_QTY
	*/
	@BussVirtualColumn(alias = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* PM_STATUS
	*/
	@BussVirtualColumn(alias = "PM_STATUS")
	@JsonProperty("pmStatus")
	private String pmStatus;
	/**
	* PLAN_START_TIME
	*/
	@BussVirtualColumn(alias = "PLAN_START_TIME")
	@JsonProperty("planStartTime")
	private Date planStartTime;
	/**
	* INPUT_QTY
	*/
	@BussVirtualColumn(alias = "INPUT_QTY")
	@JsonProperty("inputQty")
	private BigDecimal inputQty;
	/**
	* WOM_ID
	*/
	@BussVirtualColumn(alias = "WOM_ID")
	@JsonProperty("womId")
	private String womId;
	/**
	* WOM_STATUS
	*/
	@BussVirtualColumn(alias = "WOM_STATUS")
	@JsonProperty("womStatus")
	private String womStatus;
	/**
	* PM_PREPARE_INTERVAL
	*/
	@BussVirtualColumn(alias = "PM_PREPARE_INTERVAL")
	@JsonProperty("pmPrepareInterval")
	private BigDecimal pmPrepareInterval;
	/**
	* STANDARD_HOUR
	*/
	@BussVirtualColumn(alias = "STANDARD_HOUR")
	@JsonProperty("standardHour")
	private BigDecimal standardHour;
	/**
	* TOTAL_QTY
	*/
	@BussVirtualColumn(alias = "TOTAL_QTY")
	@JsonProperty("totalQty")
	private BigDecimal totalQty;
	/**
	* CURRENT_QTY
	*/
	@BussVirtualColumn(alias = "CURRENT_QTY")
	@JsonProperty("currentQty")
	private BigDecimal currentQty;
	/**
	* NEXT_QTY
	*/
	@BussVirtualColumn(alias = "NEXT_QTY")
	@JsonProperty("nextQty")
	private BigDecimal nextQty;
	/**
	* NEXT_TIME
	*/
	@BussVirtualColumn(alias = "NEXT_TIME")
	@JsonProperty("nextTime")
	private Date nextTime;
	/**
	* STANDARD_TIME
	*/
	@BussVirtualColumn(alias = "STANDARD_TIME")
	@JsonProperty("standardTime")
	private BigDecimal standardTime;
	/**
	* LOT_NUMBER
	*/
	@BussVirtualColumn(alias = "LOT_NUMBER")
	@JsonProperty("lotNumber")
	private String lotNumber;
	/**
	* EDIT_TIME_WO
	*/
	@BussVirtualColumn(alias = "EDIT_TIME_WO")
	@JsonProperty("editTimeWo")
	private Date editTimeWo;
	/**
	* PANEL_QTY
	*/
	@BussVirtualColumn(alias = "PANEL_QTY")
	@JsonProperty("panelQty")
	private BigDecimal panelQty;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	public String getPmId() {
		return this.pmId;
	}

	public void setPmId(String pmId) {
		this.pmId = pmId;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getProjectId() {
		return this.projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getPcbItemCode() {
		return this.pcbItemCode;
	}

	public void setPcbItemCode(String pcbItemCode) {
		this.pcbItemCode = pcbItemCode;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public String getPmStatus() {
		return this.pmStatus;
	}

	public void setPmStatus(String pmStatus) {
		this.pmStatus = pmStatus;
	}

	public Date getPlanStartTime() {
		return this.planStartTime;
	}

	public void setPlanStartTime(Date planStartTime) {
		this.planStartTime = planStartTime;
	}

	public BigDecimal getInputQty() {
		return this.inputQty;
	}

	public void setInputQty(BigDecimal inputQty) {
		this.inputQty = inputQty;
	}

	public String getWomId() {
		return this.womId;
	}

	public void setWomId(String womId) {
		this.womId = womId;
	}

	public String getWomStatus() {
		return this.womStatus;
	}

	public void setWomStatus(String womStatus) {
		this.womStatus = womStatus;
	}

	public BigDecimal getPmPrepareInterval() {
		return this.pmPrepareInterval;
	}

	public void setPmPrepareInterval(BigDecimal pmPrepareInterval) {
		this.pmPrepareInterval = pmPrepareInterval;
	}

	public BigDecimal getStandardHour() {
		return this.standardHour;
	}

	public void setStandardHour(BigDecimal standardHour) {
		this.standardHour = standardHour;
	}

	public BigDecimal getTotalQty() {
		return this.totalQty;
	}

	public void setTotalQty(BigDecimal totalQty) {
		this.totalQty = totalQty;
	}

	public BigDecimal getCurrentQty() {
		return this.currentQty;
	}

	public void setCurrentQty(BigDecimal currentQty) {
		this.currentQty = currentQty;
	}

	public BigDecimal getNextQty() {
		return this.nextQty;
	}

	public void setNextQty(BigDecimal nextQty) {
		this.nextQty = nextQty;
	}

	public Date getNextTime() {
		return this.nextTime;
	}

	public void setNextTime(Date nextTime) {
		this.nextTime = nextTime;
	}

	public BigDecimal getStandardTime() {
		return this.standardTime;
	}

	public void setStandardTime(BigDecimal standardTime) {
		this.standardTime = standardTime;
	}

	public String getLotNumber() {
		return this.lotNumber;
	}

	public void setLotNumber(String lotNumber) {
		this.lotNumber = lotNumber;
	}

	public Date getEditTimeWo() {
		return this.editTimeWo;
	}

	public void setEditTimeWo(Date editTimeWo) {
		this.editTimeWo = editTimeWo;
	}

	public BigDecimal getPanelQty() {
		return this.panelQty;
	}

	public void setPanelQty(BigDecimal panelQty) {
		this.panelQty = panelQty;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}


}