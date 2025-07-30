package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：产品追溯维修虚拟表模型
* @author lgh
* 2023-10-12
*/
@BussVirtualTable
@DataVersion
public class ViewWipRepairInfo   {

	/**
	* 工作中心
	*/
	@BussVirtualColumn(alias = "WORKSTATION_SN")
	@JsonProperty("workstationSn")
	private String workstationSn;
	/**
	* 维修结果
	*/
	@BussVirtualColumn(alias = "REPAIR_RESULT")
	@JsonProperty("repairResult")
	private String repairResult;
	/**
	* 制令单
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 产品料号名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 生产面别
	*/
	@BussVirtualColumn(alias = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* PRO_LOT
	*/
	@BussVirtualColumn(alias = "PRO_LOT")
	@JsonProperty("proLot")
	private String proLot;
	/**
	* 维修开始时间
	*/
	@BussVirtualColumn(alias = "REPAIR_START_TIME")
	@JsonProperty("repairStartTime")
	private Date repairStartTime;
	/**
	* 维修结束时间
	*/
	@BussVirtualColumn(alias = "REPAIR_END_TIME")
	@JsonProperty("repairEndTime")
	private Date repairEndTime;
	/**
	* 维修时长（min）
	*/
	@BussVirtualColumn(alias = "REPAIR_TIME")
	@JsonProperty("repairTime")
	private BigDecimal repairTime;
	/**
	* 是否超时
	*/
	@BussVirtualColumn(alias = "IS_TIME_OUT")
	@JsonProperty("isTimeOut")
	private String isTimeOut;
	/**
	* 不良代码
	*/
	@BussVirtualColumn(alias = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;
	/**
	* 不良点位
	*/
	@BussVirtualColumn(alias = "EC_POINT")
	@JsonProperty("ecPoint")
	private String ecPoint;
	/**
	* NG_QTY
	*/
	@BussVirtualColumn(alias = "NG_QTY")
	@JsonProperty("ngQty")
	private BigDecimal ngQty;
	/**
	* 不良点数
	*/
	@BussVirtualColumn(alias = "EC_POINT_QTY")
	@JsonProperty("ecPointQty")
	private BigDecimal ecPointQty;
	/**
	* PRO_SN
	*/
	@BussVirtualColumn(alias = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 品质状态
	*/
	@BussVirtualColumn(alias = "ERROR_FLAG")
	@JsonProperty("errorFlag")
	private String errorFlag;
	/**
	* 维修状态
	*/
	@BussVirtualColumn(alias = "REPAIR_STATUS")
	@JsonProperty("repairStatus")
	private String repairStatus;

	public String getWorkstationSn() {
		return this.workstationSn;
	}

	public void setWorkstationSn(String workstationSn) {
		this.workstationSn = workstationSn;
	}

	public String getRepairResult() {
		return this.repairResult;
	}

	public void setRepairResult(String repairResult) {
		this.repairResult = repairResult;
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

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getProLot() {
		return this.proLot;
	}

	public void setProLot(String proLot) {
		this.proLot = proLot;
	}

	public Date getRepairStartTime() {
		return this.repairStartTime;
	}

	public void setRepairStartTime(Date repairStartTime) {
		this.repairStartTime = repairStartTime;
	}

	public Date getRepairEndTime() {
		return this.repairEndTime;
	}

	public void setRepairEndTime(Date repairEndTime) {
		this.repairEndTime = repairEndTime;
	}

	public BigDecimal getRepairTime() {
		return this.repairTime;
	}

	public void setRepairTime(BigDecimal repairTime) {
		this.repairTime = repairTime;
	}

	public String getIsTimeOut() {
		return this.isTimeOut;
	}

	public void setIsTimeOut(String isTimeOut) {
		this.isTimeOut = isTimeOut;
	}

	public String getErrorCode() {
		return this.errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getEcPoint() {
		return this.ecPoint;
	}

	public void setEcPoint(String ecPoint) {
		this.ecPoint = ecPoint;
	}

	public BigDecimal getNgQty() {
		return this.ngQty;
	}

	public void setNgQty(BigDecimal ngQty) {
		this.ngQty = ngQty;
	}

	public BigDecimal getEcPointQty() {
		return this.ecPointQty;
	}

	public void setEcPointQty(BigDecimal ecPointQty) {
		this.ecPointQty = ecPointQty;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getErrorFlag() {
		return this.errorFlag;
	}

	public void setErrorFlag(String errorFlag) {
		this.errorFlag = errorFlag;
	}

	public String getRepairStatus() {
		return this.repairStatus;
	}

	public void setRepairStatus(String repairStatus) {
		this.repairStatus = repairStatus;
	}


}