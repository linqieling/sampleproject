package com.more.mes.base.wms.outmoinfo.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * 
 * @Title 物料间隔VO
 * @description 物料间隔VO
 * @ClassName PrepareIntervalVo.java
 * @author mkc
 * @version 1.0 developer 2023年4月11日 上午11:20:41 created
 * @see PrepareIntervalVo.java
 * @since 2023年4月11日 上午11:20:41
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class PrepareIntervalVo {
	/**
	 * 当前备料数
	 */
	@Column(name = "CURRENT_QTY")
	@JsonProperty("currentQty")
	private BigDecimal currentQty;
	
	/**
	 * 下次备料数
	 */
	@Column(name = "NEXT_QTY")
	@JsonProperty("nextQty")
	private BigDecimal nextQty;
	
	/**
	 * 下次备料时间
	 */
	@Column(name = "NEXT_TIME")
	@JsonProperty("nextTime")
	private String nextTime;
	
	/**
	 * 当前备料时间
	 */
	@Column(name = "OPERATE_TIME")
	@JsonProperty("operateTime")
	private String operateTime;
	
	/**
	 * 备料间隔(H)
	 */
	@Column(name = "PREPARE_INTERVAL")
	@JsonProperty("prepareInterval")
	private BigDecimal prepareInterval;
	
	/**
	 *生产面别
	 */
	@Column(name = "PROCESS_FACE")
	@JsonProperty("processFace")
	private String processFace;
	
	/**
	 * 生产节拍(S)(标准工时)
	 */
	@Column(name = "STANDARD_HOURS")
	@JsonProperty("standardHours")
	private BigDecimal standardHours;
	
	/**
	 * 状态
	 */
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	
	/**
	 * 累计备料数
	 */
	@Column(name = "TOTAL_QTY")
	@JsonProperty("totalQty")
	private BigDecimal totalQty;

	public BigDecimal getCurrentQty() {
		return currentQty;
	}

	public void setCurrentQty(BigDecimal currentQty) {
		this.currentQty = currentQty;
	}

	public BigDecimal getNextQty() {
		return nextQty;
	}

	public void setNextQty(BigDecimal nextQty) {
		this.nextQty = nextQty;
	}

	public String getNextTime() {
		return nextTime;
	}

	public void setNextTime(String nextTime) {
		this.nextTime = nextTime;
	}

	public String getOperateTime() {
		return operateTime;
	}

	public void setOperateTime(String operateTime) {
		this.operateTime = operateTime;
	}

	public BigDecimal getPrepareInterval() {
		return prepareInterval;
	}

	public void setPrepareInterval(BigDecimal prepareInterval) {
		this.prepareInterval = prepareInterval;
	}

	public String getProcessFace() {
		return processFace;
	}

	public void setProcessFace(String processFace) {
		this.processFace = processFace;
	}

	public BigDecimal getStandardHours() {
		return standardHours;
	}

	public void setStandardHours(BigDecimal standardHours) {
		this.standardHours = standardHours;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getTotalQty() {
		return totalQty;
	}

	public void setTotalQty(BigDecimal totalQty) {
		this.totalQty = totalQty;
	}
}
