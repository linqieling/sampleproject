package moredev.agv.container.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.math.BigDecimal;

/**
 * 
 * @Title 容器VO
 * @description 容器VO
 * @ClassName AgvContainerVo.java
 * @author mkc
 * @version 1.0 developer 2023年6月6日 上午9:39:31 created
 * @see AgvContainerVo.java
 * @since 2023年6月6日 上午9:39:31
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class AgvContainerVo {
	/**
	 * 主键
	 */
	@Column(name = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 容器SN
	*/
	@Column(name = "CONTAINER_SN")
	@JsonProperty("containerSn")
	private String containerSn;
	/**
	* 容器料号ID
	*/
	@Column(name = "CONTAINER_CODE_ID")
	@JsonProperty("containerCodeId")
	private String containerCodeId;
	/**
	 * 容量
	 */
	@Column(name = "VOLUME")
	@JsonProperty("volume")
	private BigDecimal volume;
	/**
	 * 容器类型
	 */
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	 * 容器名称
	 */
	@Column(name = "CONTAINER_NAME")
	@JsonProperty("containerName")
	private String containerName;
	/**
	 * 容器料号
	 */
	@Column(name = "CONTAINER_CODE")
	@JsonProperty("containerCode")
	private String containerCode;
	/**
	 * 容器规格
	 */
	@Column(name = "CONTAINER_SPEC")
	@JsonProperty("containerSpec")
	private String containerSpec;
	/**
	 * 库存ID
	 */
	@Column(name = "STOCK_ID")
	@JsonProperty("stockId")
	private String stockId;
	/**
	 * 配送库位ID
	 */
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	 * 配送库位名称
	 */
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	 * 1级优先级库位类型
	 */
	@Column(name = "FIRST_STORAGE_TYPE")
	@JsonProperty("firstStorageType")
	private String firstStorageType;
	/**
	 * 2级优先级库位类型
	 */
	@Column(name = "SECOND_STORAGE_TYPE")
	@JsonProperty("secondStorageType")
	private String secondStorageType;
	/**
	 * 3级优先级库位类型
	 */
	@Column(name = "THREE_STORAGE_TYPE")
	@JsonProperty("threeStorageType")
	private String threeStorageType;
	/**
	 * 4级优先级库位类型
	 */
	@Column(name = "FOUR_STORAGE_TYPE")
	@JsonProperty("fourStorageType")
	private String fourStorageType;
	/**
	 * 5级优先级库位类型
	 */
	@Column(name = "FIVE_STORAGE_TYPE")
	@JsonProperty("fiveStorageType")
	private String fiveStorageType;
	/**
	 * 6级优先级库位类型
	 */
	@Column(name = "SIX_STORAGE_TYPE")
	@JsonProperty("sixStorageType")
	private String sixStorageType;
	/**
	 * 7级优先级库位类型
	 */
	@Column(name = "SEVEN_STORAGE_TYPE")
	@JsonProperty("sevenStorageType")
	private String sevenStorageType;
	/**
	 * 8级优先级库位类型
	 */
	@Column(name = "EIGHT_STORAGE_TYPE")
	@JsonProperty("eightStorageType")
	private String eightStorageType;
	/**
	 * 9级优先级库位类型
	 */
	@Column(name = "NINE_STORAGE_TYPE")
	@JsonProperty("nineStorageType")
	private String nineStorageType;
	/**
	 * 是否同楼层优先配送
	 */
	@Column(name = "IS_SF_DELIVERY")
	@JsonProperty("isSfDelivery")
	private String isSfDelivery;
	/**
	 * 待转区（堆垛区）
	 */
	@Column(name = "STACKING_AREA")
	@JsonProperty("stackingArea")
	private String stackingArea;
	/**
	 * 绑定库位ID
	 */
	@Column(name = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;
	/**
	 * 入库仓ID
	 */
	@Column(name = "IN_WH_ID")
	@JsonProperty("inWhId")
	private String inWhId;
	/**
	 * 次优先入库仓ID
	 */
	@Column(name = "SECOND_IN_WH")
	@JsonProperty("secondInWh")
	private String secondInWh;
	/**
	 * 配送仓ID
	 */
	@Column(name = "DELIVERY_WH_ID")
	@JsonProperty("deliveryWhId")
	private String deliveryWhId;
	/**
	 * 当前库位楼层
	 */
	@Column(name = "FLOOR")
	@JsonProperty("floor")
	private String floor;
	/**
	 * 待转区库容
	 */
	@Column(name = "STACKING_AREA_VOLUME")
	@JsonProperty("stackingAreaVolume")
	private BigDecimal stackingAreaVolume;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getContainerSn() {
		return containerSn;
	}
	public void setContainerSn(String containerSn) {
		this.containerSn = containerSn;
	}
	public String getContainerCodeId() {
		return containerCodeId;
	}
	public void setContainerCodeId(String containerCodeId) {
		this.containerCodeId = containerCodeId;
	}
	public BigDecimal getVolume() {
		return volume;
	}
	public void setVolume(BigDecimal volume) {
		this.volume = volume;
	}
	public String getItemType() {
		return itemType;
	}
	public void setItemType(String itemType) {
		this.itemType = itemType;
	}
	public String getContainerName() {
		return containerName;
	}
	public void setContainerName(String containerName) {
		this.containerName = containerName;
	}
	public String getContainerCode() {
		return containerCode;
	}
	public void setContainerCode(String containerCode) {
		this.containerCode = containerCode;
	}
	public String getContainerSpec() {
		return containerSpec;
	}
	public void setContainerSpec(String containerSpec) {
		this.containerSpec = containerSpec;
	}
	public String getStockId() {
		return stockId;
	}
	public void setStockId(String stockId) {
		this.stockId = stockId;
	}
	public String getAreaId() {
		return areaId;
	}
	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}
	public String getAreaName() {
		return areaName;
	}
	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}
	public String getFirstStorageType() {
		return firstStorageType;
	}
	public void setFirstStorageType(String firstStorageType) {
		this.firstStorageType = firstStorageType;
	}
	public String getSecondStorageType() {
		return secondStorageType;
	}
	public void setSecondStorageType(String secondStorageType) {
		this.secondStorageType = secondStorageType;
	}
	public String getIsSfDelivery() {
		return isSfDelivery;
	}
	public void setIsSfDelivery(String isSfDelivery) {
		this.isSfDelivery = isSfDelivery;
	}
	public String getStackingArea() {
		return stackingArea;
	}
	public void setStackingArea(String stackingArea) {
		this.stackingArea = stackingArea;
	}
	public String getStorageId() {
		return storageId;
	}
	public void setStorageId(String storageId) {
		this.storageId = storageId;
	}
	public String getInWhId() {
		return inWhId;
	}
	public void setInWhId(String inWhId) {
		this.inWhId = inWhId;
	}
	public String getDeliveryWhId() {
		return deliveryWhId;
	}
	public void setDeliveryWhId(String deliveryWhId) {
		this.deliveryWhId = deliveryWhId;
	}
	public String getFloor() {
		return floor;
	}
	public void setFloor(String floor) {
		this.floor = floor;
	}
	public BigDecimal getStackingAreaVolume() {
		return stackingAreaVolume;
	}
	public void setStackingAreaVolume(BigDecimal stackingAreaVolume) {
		this.stackingAreaVolume = stackingAreaVolume;
	}
	public String getThreeStorageType() {
		return threeStorageType;
	}

	public void setThreeStorageType(String threeStorageType) {
		this.threeStorageType = threeStorageType;
	}

	public String getFourStorageType() {
		return fourStorageType;
	}

	public void setFourStorageType(String fourStorageType) {
		this.fourStorageType = fourStorageType;
	}

	public String getFiveStorageType() {
		return fiveStorageType;
	}

	public void setFiveStorageType(String fiveStorageType) {
		this.fiveStorageType = fiveStorageType;
	}

	public String getSixStorageType() {
		return sixStorageType;
	}

	public void setSixStorageType(String sixStorageType) {
		this.sixStorageType = sixStorageType;
	}

	public String getSevenStorageType() {
		return sevenStorageType;
	}

	public void setSevenStorageType(String sevenStorageType) {
		this.sevenStorageType = sevenStorageType;
	}

	public String getEightStorageType() {
		return eightStorageType;
	}

	public void setEightStorageType(String eightStorageType) {
		this.eightStorageType = eightStorageType;
	}

	public String getNineStorageType() {
		return nineStorageType;
	}

	public void setNineStorageType(String nineStorageType) {
		this.nineStorageType = nineStorageType;
	}

	public String getSecondInWh() {
		return secondInWh;
	}

	public void setSecondInWh(String secondInWh) {
		this.secondInWh = secondInWh;
	}
}
