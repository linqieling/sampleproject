package moredev.agv.container.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * 
 * @Title AGV拣货配置VO
 * @description AGV拣货配置VO
 * @ClassName WmsPickVo.java
 * @author mkc
 * @version 1.0 developer 2023年6月9日 下午5:23:58 created
 * @see WmsPickVo.java
 * @since 2023年6月9日 下午5:23:58
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class WmsPickVo {
	/**
	 * 库位ID
	 */
	@Column(name = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;

	/**
	 * 策略代码
	 */
	@Column(name = "TACTICS_SN")
	@JsonProperty("tacticsSn")
	private String tacticsSn;
	/**
	 * 策略值
	 */
	@Column(name = "TACTICS_VALUE")
	@JsonProperty("tacticsValue")
	private String tacticsValue;

	/**
	 * FIFO放宽天数
	 */
	@Column(name = "FIFO_DAY")
	@JsonProperty("fifoDay")
	private BigDecimal fifoDay;
	/**
	 * 库位编码
	 */
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	 * 库位名称
	 */
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	public String getStorageId() {
		return storageId;
	}

	public void setStorageId(String storageId) {
		this.storageId = storageId;
	}

	public String getTacticsSn() {
		return tacticsSn;
	}

	public void setTacticsSn(String tacticsSn) {
		this.tacticsSn = tacticsSn;
	}

	public String getTacticsValue() {
		return tacticsValue;
	}

	public void setTacticsValue(String tacticsValue) {
		this.tacticsValue = tacticsValue;
	}

	public BigDecimal getFifoDay() {
		return fifoDay;
	}

	public void setFifoDay(BigDecimal fifoDay) {
		this.fifoDay = fifoDay;
	}

	public String getAreaSn() {
		return areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}
}

