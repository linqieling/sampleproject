package moredev.mesinfo.productionplan.productiontasks.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

public class MaterialDetaiVo {

	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	
	@Column(name = "ID")
	@JsonProperty("ID")
	private String id;
	
	@Column(name = "TABLE_NAME")
	@JsonProperty("tableName")
	private String TABLE_NAME;
	
	@Column(name = "TABLE_TYPE")
	@JsonProperty("tableType")
	private String tableType;
	
	@Column(name = "DEVICE_TYPE_NAME")
	@JsonProperty("deviceTypeName")
	private String deviceTypeName;
	
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	
	@Column(name = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private BigDecimal deviceSeq;
	
	@Column(name = "TABLE_NO")
	@JsonProperty("tableNo")
	private String tableNo;
	
	@Column(name = "LOADPOINT")
	@JsonProperty("loadpoint")
	private String loadpoint;
	
	@Column(name = "CHANEL_SN")
	@JsonProperty("chanelSn")
	private String chanelSn;
	
	@Column(name = "POINT_QTY")
	@JsonProperty("pointQty")
	private BigDecimal pointQty;
	
	@Column(name = "POINT_LOCATION")
	@JsonProperty("pointLocation")
	private String pointLocation;
	
	@Column(name = "IS_TRAY")
	@JsonProperty("isTray")
	private String isTray;
	
	@Column(name = "IS_SKIP")
	@JsonProperty("isSkip")
	private String isSkip;
	
	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
	
	@Column(name = "GROUP_SN_NAME")
	@JsonProperty("groupSnName")
	private String groupSnName;
	
	@Column(name = "GROUP_SN")
	@JsonProperty("groupSn")
	private String groupSn;
	
	@Column(name = "FEEDER_SPEC")
	@JsonProperty("feederSpec")
	private String feederSpec;
	
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	
	@Column(name = "ITEM_GROUP")
	@JsonProperty("itemGroup")
	private String itemGroup;
	
	@Column(name = "MT_ID")
	@JsonProperty("mtId")
	private String mtId;
	
	@Column(name = "IS_BOM")
	@JsonProperty("isBom")
	private String isBom;

	public String getModelCodeId() {
		return modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTABLE_NAME() {
		return TABLE_NAME;
	}

	public void setTABLE_NAME(String tABLE_NAME) {
		TABLE_NAME = tABLE_NAME;
	}

	public String getTableType() {
		return tableType;
	}

	public void setTableType(String tableType) {
		this.tableType = tableType;
	}

	public String getDeviceTypeName() {
		return deviceTypeName;
	}

	public void setDeviceTypeName(String deviceTypeName) {
		this.deviceTypeName = deviceTypeName;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public BigDecimal getDeviceSeq() {
		return deviceSeq;
	}

	public void setDeviceSeq(BigDecimal deviceSeq) {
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

	public BigDecimal getPointQty() {
		return pointQty;
	}

	public void setPointQty(BigDecimal pointQty) {
		this.pointQty = pointQty;
	}

	public String getPointLocation() {
		return pointLocation;
	}

	public void setPointLocation(String pointLocation) {
		this.pointLocation = pointLocation;
	}

	public String getIsTray() {
		return isTray;
	}

	public void setIsTray(String isTray) {
		this.isTray = isTray;
	}

	public String getIsSkip() {
		return isSkip;
	}

	public void setIsSkip(String isSkip) {
		this.isSkip = isSkip;
	}

	public String getTrackType() {
		return trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getGroupSnName() {
		return groupSnName;
	}

	public void setGroupSnName(String groupSnName) {
		this.groupSnName = groupSnName;
	}

	public String getGroupSn() {
		return groupSn;
	}

	public void setGroupSn(String groupSn) {
		this.groupSn = groupSn;
	}

	public String getFeederSpec() {
		return feederSpec;
	}

	public void setFeederSpec(String feederSpec) {
		this.feederSpec = feederSpec;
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

	public String getItemGroup() {
		return itemGroup;
	}

	public void setItemGroup(String itemGroup) {
		this.itemGroup = itemGroup;
	}

	public String getMtId() {
		return mtId;
	}

	public void setMtId(String mtId) {
		this.mtId = mtId;
	}

	public String getIsBom() {
		return isBom;
	}

	public void setIsBom(String isBom) {
		this.isBom = isBom;
	}
	
	
	
	
	
	
	
	
}
