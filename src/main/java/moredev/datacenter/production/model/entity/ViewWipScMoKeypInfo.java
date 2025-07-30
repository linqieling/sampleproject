package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：产品追溯关键件虚拟表模型
* @author fxy
* 2023-04-12
*/
@BussVirtualTable
@DataVersion
public class ViewWipScMoKeypInfo   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* MO_NUMBER
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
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
	* 组件SN
	*/
	@BussVirtualColumn(alias = "KEYP_SN")
	@JsonProperty("keypSn")
	private String keypSn;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 组装顺序
	*/
	@BussVirtualColumn(alias = "ASSY_SEQ")
	@JsonProperty("assySeq")
	private BigDecimal assySeq;
	/**
	* 组件数量
	*/
	@BussVirtualColumn(alias = "KEYP_QTY")
	@JsonProperty("keypQty")
	private BigDecimal keypQty;
	/**
	* KEYP_TYPE
	*/
	@BussVirtualColumn(alias = "KEYP_TYPE")
	@JsonProperty("keypType")
	private String keypType;
	/**
	* GROUP_CODE
	*/
	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 工作中心
	*/
	@BussVirtualColumn(alias = "WORKSTATION_SN")
	@JsonProperty("workstationSn")
	private String workstationSn;
	/**
	* 工作中心名称
	*/
	@BussVirtualColumn(alias = "WORKSTATION_NAME")
	@JsonProperty("workstationName")
	private String workstationName;
	/**
	* 组装工序
	*/
	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* STATUS
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 生产面别
	*/
	@BussVirtualColumn(alias = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* 物料来源
	*/
	@BussVirtualColumn(alias = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;
	/**
	* 物料类型
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* MODEL_CODE
	*/
	@BussVirtualColumn(alias = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 操作员
	*/
	@BussVirtualColumn(alias = "OPERATION_USER")
	@JsonProperty("operationUser")
	private String operationUser;
	/**
	* 操作时间
	*/
	@BussVirtualColumn(alias = "KEYP_TIME")
	@JsonProperty("keypTime")
	private String keypTime;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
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

	public String getKeypSn() {
		return this.keypSn;
	}

	public void setKeypSn(String keypSn) {
		this.keypSn = keypSn;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getAssySeq() {
		return this.assySeq;
	}

	public void setAssySeq(BigDecimal assySeq) {
		this.assySeq = assySeq;
	}

	public BigDecimal getKeypQty() {
		return this.keypQty;
	}

	public void setKeypQty(BigDecimal keypQty) {
		this.keypQty = keypQty;
	}

	public String getKeypType() {
		return this.keypType;
	}

	public void setKeypType(String keypType) {
		this.keypType = keypType;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getWorkstationSn() {
		return this.workstationSn;
	}

	public void setWorkstationSn(String workstationSn) {
		this.workstationSn = workstationSn;
	}

	public String getWorkstationName() {
		return this.workstationName;
	}

	public void setWorkstationName(String workstationName) {
		this.workstationName = workstationName;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getItemSource() {
		return this.itemSource;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getOperationUser() {
		return this.operationUser;
	}

	public void setOperationUser(String operationUser) {
		this.operationUser = operationUser;
	}

	public String getKeypTime() {
		return this.keypTime;
	}

	public void setKeypTime(String keypTime) {
		this.keypTime = keypTime;
	}


}