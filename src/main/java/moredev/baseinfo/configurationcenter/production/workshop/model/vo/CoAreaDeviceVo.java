package moredev.baseinfo.configurationcenter.production.workshop.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年10月26日 下午7:45:35
 */
public class CoAreaDeviceVo {
	/**
	 * 主键
	 */
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	 * 区域ID
	 */
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	 * 设备ID
	 */
	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;
	/**
	 * 设备顺序
	 */
	@Column(name = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private BigDecimal deviceSeq;

	/**
	 * 设备编码
	 */
	@Column(name = "DEVICE_SN")
	@JsonProperty("coDevice#deviceSn")
	private String deviceSn;

	/**
	 * 设备名称
	 */
	@Column(name = "DEVICE_NAME")
	@JsonProperty("coDevice#deviceName")
	private String deviceName;

	/**
	 * 设备类型
	 */
	@Column(name = "DEVICE_TYPE")
	@JsonProperty("coDevice#deviceType")
	private String deviceType;

	public String getDeviceSn() {
		return deviceSn;
	}

	public void setDeviceSn(String deviceSn) {
		this.deviceSn = deviceSn;
	}

	public String getDeviceName() {
		return deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getDeviceType() {
		return deviceType;
	}

	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAreaId() {
		return areaId;
	}
	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}
	public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public BigDecimal getDeviceSeq() {
		return deviceSeq;
	}
	public void setDeviceSeq(BigDecimal deviceSeq) {
		this.deviceSeq = deviceSeq;
	}
	
	
}

