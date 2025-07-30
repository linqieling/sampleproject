package moredev.mesinfo.productionplan.productiontasks.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import java.math.BigDecimal;

/**
 * @Description:设备信息
 * @version 1.0
 * @author hqj
 * @date 2023年2月8日 下午10:41:03
 */
public class CoDeviceVo {

	@Column(name = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private BigDecimal deviceSeq;

	@Column(name = "ID")
	@JsonProperty("id")
	private String id;

	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;

	@Column(name = "DEVICE_SN")
	@JsonProperty("deviceSn")
	private String deviceSn;

	@Column(name = "DEVICE_NAME")
	@JsonProperty("deviceName")
	private String deviceName;

	@Column(name = "DEVICE_TYPE")
	@JsonProperty("deviceType")
	private String deviceType;

	@Column(name = "DEVICE_MODEL")
	@JsonProperty("deviceModel")
	private String deviceModel;

	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;

	@Column(name = "DEVICE_STATUS")
	@JsonProperty("deviceStatus")
	private String deviceStatus;

	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;

	@Column(name = "CHECK_THIS_TIME")
	@JsonProperty("checkThisTime")
	private String checkThisTime;
	
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	
	public BigDecimal getDeviceSeq() {
		return deviceSeq;
	}

	public void setDeviceSeq(BigDecimal deviceSeq) {
		this.deviceSeq = deviceSeq;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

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

	public String getDeviceModel() {
		return deviceModel;
	}

	public void setDeviceModel(String deviceModel) {
		this.deviceModel = deviceModel;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getDeviceStatus() {
		return deviceStatus;
	}

	public void setDeviceStatus(String deviceStatus) {
		this.deviceStatus = deviceStatus;
	}

	public String getTrackType() {
		return trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getCheckThisTime() {
		return checkThisTime;
	}

	public void setCheckThisTime(String checkThisTime) {
		this.checkThisTime = checkThisTime;
	}
	
	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getAreaId() {
		return areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}
	
}

