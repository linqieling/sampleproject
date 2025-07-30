package com.more.mes.base.wms.lockstock.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.util.Date;

/**
 * 
 * @Title 齐套分析列表VO
 * @description 齐套分析列表VO
 * @ClassName LockStockAnalysisVo.java
 * @author mkc
 * @version 1.0 developer 2023年4月3日 下午2:29:54 created
 * @see LockStockAnalysisVo.java
 * @since 2023年4月3日 下午2:29:54
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class LockStockAnalysisVo {
	
	/**
	 * 制令单号
	 */
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber; 
	
	/**
	 * 物料料号
	 */
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	
	/**
	 * 锁定状态
	 */
	@Column(name = "ITEM_STATUS")
	@JsonProperty("itemStatus")
	private String itemStatus;
	
	/**
	 * 仓库
	 */
	@Column(name = "WH_CODE")
	@JsonProperty("whCode")
	private String whCode;
	
	/**
	 * 库存数量
	 */
	@Column(name = "WSI_ITEM_NUM")
	@JsonProperty("wsiItemNum")
	private String wsiItemNum;
	
	/**
	 * 单个用量
	 */
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private String itemQty;
	
	/**
	 * 需求套数
	 */
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private String planQty;
	
	/**
	 * 需求用量
	 */
	@Column(name = "NEED_NUM")
	@JsonProperty("needNum")
	private String needNum;
	
	/**
	 * 可锁定数量
	 */
	@Column(name = "G_NUM")
	@JsonProperty("gNum")
	private String gNum;
	
	/**
	 * 齐套套数
	 */
	@Column(name = "COMPLETE_NUM")
	@JsonProperty("completeNum")
	private String completeNum;
	
	/**
	 * 物料品名
	 */
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	
	/**
	 * 物料规格
	 */
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	
	/**
	 * 仓库id
	 */
	@Column(name = "WH_ID")
	@JsonProperty("whId")
	private String whId;

	/**
	 * 实际开工时间
	 */
	@Column(name = "ACTUAL_START_TIME")
	@JsonProperty("actualStartTime")
	private Date actualStartTime;


	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemStatus() {
		return itemStatus;
	}

	public void setItemStatus(String itemStatus) {
		this.itemStatus = itemStatus;
	}

	public String getWhCode() {
		return whCode;
	}

	public void setWhCode(String whCode) {
		this.whCode = whCode;
	}

	public String getWsiItemNum() {
		return wsiItemNum;
	}

	public void setWsiItemNum(String wsiItemNum) {
		this.wsiItemNum = wsiItemNum;
	}

	public String getItemQty() {
		return itemQty;
	}

	public void setItemQty(String itemQty) {
		this.itemQty = itemQty;
	}

	public String getPlanQty() {
		return planQty;
	}

	public void setPlanQty(String planQty) {
		this.planQty = planQty;
	}

	public String getNeedNum() {
		return needNum;
	}

	public void setNeedNum(String needNum) {
		this.needNum = needNum;
	}

	public String getgNum() {
		return gNum;
	}

	public void setgNum(String gNum) {
		this.gNum = gNum;
	}

	public String getCompleteNum() {
		return completeNum;
	}

	public void setCompleteNum(String completeNum) {
		this.completeNum = completeNum;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getWhId() {
		return whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
	}

	public Date getActualStartTime() {
		return actualStartTime;
	}

	public void setActualStartTime(Date actualStartTime) {
		this.actualStartTime = actualStartTime;
	}
}
