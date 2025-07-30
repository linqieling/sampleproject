package moredev.wmsinfo.receivemanagement.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：入库选择制令单虚拟表模型
* @author chs
* 2023-04-13
*/
@BussVirtualTable
@DataVersion
public class PoPreparationView   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 工单号
	*/
	@BussVirtualColumn(alias = "PROJECT_NO")
	@JsonProperty("projectNo")
	private String projectNo;
	/**
	* 生产料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 生产版本
	*/
	@BussVirtualColumn(alias = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 计划数量
	*/
	@BussVirtualColumn(alias = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 阶别
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP_NAME")
	@JsonProperty("productStepName")
	private String productStepName;
	/**
	* 面别
	*/
	@BussVirtualColumn(alias = "PRODUCT_SIDE_BANE")
	@JsonProperty("productSideBane")
	private String productSideBane;
	/**
	* 计划开始时间
	*/
	@BussVirtualColumn(alias = "PLAN_START_TIME")
	@JsonProperty("planStartTime")
	private Date planStartTime;
	/**
	* 计划结束时间
	*/
	@BussVirtualColumn(alias = "PLAN_END_TIME")
	@JsonProperty("planEndTime")
	private Date planEndTime;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getProjectNo() {
		return this.projectNo;
	}

	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public String getProductStepName() {
		return this.productStepName;
	}

	public void setProductStepName(String productStepName) {
		this.productStepName = productStepName;
	}

	public String getProductSideBane() {
		return this.productSideBane;
	}

	public void setProductSideBane(String productSideBane) {
		this.productSideBane = productSideBane;
	}

	public Date getPlanStartTime() {
		return this.planStartTime;
	}

	public void setPlanStartTime(Date planStartTime) {
		this.planStartTime = planStartTime;
	}

	public Date getPlanEndTime() {
		return this.planEndTime;
	}

	public void setPlanEndTime(Date planEndTime) {
		this.planEndTime = planEndTime;
	}


}