package moredev.agv.container.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.math.BigDecimal;

/**
 * 
 * @Title 容器绑定SN的VO
 * @description 容器绑定SN的VO
 * @ClassName ContainerSnVo.java
 * @author mkc
 * @version 1.0 developer 2023年6月6日 上午9:16:38 created
 * @see ContainerSnVo.java
 * @since 2023年6月6日 上午9:16:38
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class ContainerSnVo {
	/**
	 * 库存物料信息表主键
	 */
	@Column(name = "ID")
	@JsonProperty("id")
	private String id;
	/**
	 * 物料SN
	 */
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	 * 物料料号
	 */
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	 * 单据号
	 */
	@Column(name = "IN_DOC")
	@JsonProperty("inDoc")
	private String inDoc;
	/**
	 * 单据类型
	 */
	@Column(name = "TYPE_NAME")
	@JsonProperty("typeName")
	private String typeName;
	/**
	 * 仓库
	 */
	@Column(name = "AREA_NAME1")
	@JsonProperty("areaName1")
	private String areaName1;
	/**
	 * 库区
	 */
	@Column(name = "AREA_NAME2")
	@JsonProperty("areaName2")
	private String areaName2;
	/**
	 * 库位
	 */
	@Column(name = "AREA_NAME3")
	@JsonProperty("areaName3")
	private String areaName3;
	/**
	 * 物料数量
	 */
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	 * 物料批次
	 */
	@Column(name = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	 * 关联单号
	 */
	@Column(name = "CONNECT_DOC")
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	 * AGV容器ID
	 */
	@Column(name = "AGV_CONTAINER_ID")
	@JsonProperty("agvContainerId")
	private String agvContainerId;
	/**
	 * AGV容器
	 */
	@Column(name = "CONTAINER_NAME")
	@JsonProperty("containerName")
	private String containerName;
	/**
	 * 物料类型
	 */
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getItemSn() {
		return itemSn;
	}
	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}
	public String getItemCode() {
		return itemCode;
	}
	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}
	public String getInDoc() {
		return inDoc;
	}
	public void setInDoc(String inDoc) {
		this.inDoc = inDoc;
	}
	public String getTypeName() {
		return typeName;
	}
	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}
	public String getAreaName1() {
		return areaName1;
	}
	public void setAreaName1(String areaName1) {
		this.areaName1 = areaName1;
	}
	public String getAreaName2() {
		return areaName2;
	}
	public void setAreaName2(String areaName2) {
		this.areaName2 = areaName2;
	}
	public String getAreaName3() {
		return areaName3;
	}
	public void setAreaName3(String areaName3) {
		this.areaName3 = areaName3;
	}
	public BigDecimal getItemQty() {
		return itemQty;
	}
	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}
	public String getItemLot() {
		return itemLot;
	}
	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}
	public String getConnectDoc() {
		return connectDoc;
	}
	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}
	public String getAgvContainerId() {
		return agvContainerId;
	}
	public void setAgvContainerId(String agvContainerId) {
		this.agvContainerId = agvContainerId;
	}
	public String getContainerName() {
		return containerName;
	}
	public void setContainerName(String containerName) {
		this.containerName = containerName;
	}
	public String getItemType() {
		return itemType;
	}
	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}
}
