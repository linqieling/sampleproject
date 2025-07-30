package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class MaterialTableVo {

	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;

	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	@BussVirtualColumn(alias = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private String deviceSeq;

	@BussVirtualColumn(alias = "TABLE_NO")
	@JsonProperty("tableNo")
	private String tableNo;

	@BussVirtualColumn(alias = "LOADPOINT")
	@JsonProperty("loadpoint")
	private String loadpoint;

	@BussVirtualColumn(alias = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;

	@BussVirtualColumn(alias = "TRACK_TYPE_NAME")
	@JsonProperty("trackTypeName")
	private String trackTypeName;

	@BussVirtualColumn(alias = "CHANEL_SN")
	@JsonProperty("chanelSn")
	private String chanelSn;

	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@BussVirtualColumn(alias = "POINT_QTY")
	@JsonProperty("pointQty")
	private String pointQty;

	@BussVirtualColumn(alias = "POINT_LOCATION")
	@JsonProperty("pointLocation")
	private String pointLocation;

	@BussVirtualColumn(alias = "IS_LOAD")
	@JsonProperty("isLoad")
	private String isLoad;

	@BussVirtualColumn(alias = "IS_LOAD_NAME")
	@JsonProperty("isLoadName")
	private String isLoadName;

	@BussVirtualColumn(alias = "IS_SKIP")
	@JsonProperty("isSkip")
	private String isSkip;

	@BussVirtualColumn(alias = "IS_SKIP_NAME")
	@JsonProperty("isSkipName")
	private String isSkipName;

	@BussVirtualColumn(alias = "IS_TRAY")
	@JsonProperty("isTray")
	private String isTray;

	@BussVirtualColumn(alias = "IS_TRAY_NAME")
	@JsonProperty("isTrayName")
	private String isTrayName;

	@BussVirtualColumn(alias = "GROUP_SN")
	@JsonProperty("groupSn")
	private String groupSn;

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

	public String getTrackType() {
		return trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getTrackTypeName() {
		return trackTypeName;
	}

	public void setTrackTypeName(String trackTypeName) {
		this.trackTypeName = trackTypeName;
	}

	public String getChanelSn() {
		return chanelSn;
	}

	public void setChanelSn(String chanelSn) {
		this.chanelSn = chanelSn;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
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

	public String getPointQty() {
		return pointQty;
	}

	public void setPointQty(String pointQty) {
		this.pointQty = pointQty;
	}

	public String getPointLocation() {
		return pointLocation;
	}

	public void setPointLocation(String pointLocation) {
		this.pointLocation = pointLocation;
	}

	public String getIsLoad() {
		return isLoad;
	}

	public void setIsLoad(String isLoad) {
		this.isLoad = isLoad;
	}

	public String getIsLoadName() {
		return isLoadName;
	}

	public void setIsLoadName(String isLoadName) {
		this.isLoadName = isLoadName;
	}

	public String getIsSkip() {
		return isSkip;
	}

	public void setIsSkip(String isSkip) {
		this.isSkip = isSkip;
	}

	public String getIsSkipName() {
		return isSkipName;
	}

	public void setIsSkipName(String isSkipName) {
		this.isSkipName = isSkipName;
	}

	public String getIsTray() {
		return isTray;
	}

	public void setIsTray(String isTray) {
		this.isTray = isTray;
	}

	public String getIsTrayName() {
		return isTrayName;
	}

	public void setIsTrayName(String isTrayName) {
		this.isTrayName = isTrayName;
	}

	public String getGroupSn() {
		return groupSn;
	}

	public void setGroupSn(String groupSn) {
		this.groupSn = groupSn;
	}

}
