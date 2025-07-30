package moredev.mesinfo.productionplan.productiontasks.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

public class RapidOnLineVo {

	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	@Column(name = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private String deviceSeq;

	@Column(name = "TABLE_NO")
	@JsonProperty("tableNo")
	private String tableNo;

	@Column(name = "LOADPOINT")
	@JsonProperty("loadpoint")
	private String loadpoint;

	@Column(name = "CHANEL_SN")
	@JsonProperty("chanelSn")
	private String chanelSn;

	@Column(name = "CHANEL_SN_NAME")
	@JsonProperty("chanelSnName")
	private String chanelSnName;

	@Column(name = "IS_SKIP")
	@JsonProperty("isSkip")
	private String isSkip;

	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;

	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;

	@Column(name = "TRACK")
	@JsonProperty("track")
	private String track;

	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;

	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;

	@Column(name = "ITEM_SN_CODE_ID")
	@JsonProperty("itemSnCodeId")
	private String itemSnCodeId;
	
	@Column(name = "ITEM_SN_CODE")
	@JsonProperty("itemSnCode")
	private String itemSnCode;

	@Column(name = "RESULT")
	@JsonProperty("result")
	private String result;

	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;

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

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getDeviceSeq() {
		return deviceSeq;
	}

	public void setDeviceSeq(String deviceSeq) {
		this.deviceSeq = deviceSeq;
	}

	public String getTableNo() {
		return tableNo;
	}

	public void setTableNo(String tableNo) {
		this.tableNo = tableNo;
	}

	public String getLoadpoint() {
		return loadpoint;
	}

	public void setLoadpoint(String loadpoint) {
		this.loadpoint = loadpoint;
	}

	public String getChanelSn() {
		return chanelSn;
	}

	public void setChanelSn(String chanelSn) {
		this.chanelSn = chanelSn;
	}

	public String getChanelSnName() {
		return chanelSnName;
	}

	public void setChanelSnName(String chanelSnName) {
		this.chanelSnName = chanelSnName;
	}

	public String getIsSkip() {
		return isSkip;
	}

	public void setIsSkip(String isSkip) {
		this.isSkip = isSkip;
	}

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getTrackType() {
		return trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getTrack() {
		return track;
	}

	public void setTrack(String track) {
		this.track = track;
	}

	public String getItemSn() {
		return itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}



	public String getItemSnCodeId() {
		return itemSnCodeId;
	}

	public void setItemSnCodeId(String itemSnCodeId) {
		this.itemSnCodeId = itemSnCodeId;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public BigDecimal getItemQty() {
		return itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public BigDecimal getPlanQty() {
		return planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public String getItemSnCode() {
		return itemSnCode;
	}

	public void setItemSnCode(String itemSnCode) {
		this.itemSnCode = itemSnCode;
	}
	
	
}
