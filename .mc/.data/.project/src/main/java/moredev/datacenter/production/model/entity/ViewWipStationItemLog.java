package moredev.datacenter.production.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：物料作业信息虚拟表模型
 * @author lj
 * 2024-08-08
 */
@BussVirtualTable
@DataVersion
public class ViewWipStationItemLog {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 操作类型
	*/
	@BussVirtualColumn(alias = "ACTION_TYPE")
	@JsonProperty("actionType")
	private String actionType;
	/**
	* 物料类型
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 生产面别
	*/
	@BussVirtualColumn(alias = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* SMT轨道
	*/
	@BussVirtualColumn(alias = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
	/**
	* 线别
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 线别SN
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 工作中心ID
	*/
	@BussVirtualColumn(alias = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;
	/**
	* 是否在线
	*/
	@BussVirtualColumn(alias = "IS_ONLINE")
	@JsonProperty("isOnline")
	private String isOnline;
	/**
	* 物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 料站
	*/
	@BussVirtualColumn(alias = "LOADPOINT")
	@JsonProperty("loadpoint")
	private String loadpoint;
	/**
	* 物料批次
	*/
	@BussVirtualColumn(alias = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 物料初始数量
	*/
	@BussVirtualColumn(alias = "ITEM_INIT_QTY")
	@JsonProperty("itemInitQty")
	private BigDecimal itemInitQty;
	/**
	* 物料当前数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 点位
	*/
	@BussVirtualColumn(alias = "POINT_LOCATION")
	@JsonProperty("pointLocation")
	private String pointLocation;
	/**
	* 点数
	*/
	@BussVirtualColumn(alias = "POINT_QTY")
	@JsonProperty("pointQty")
	private BigDecimal pointQty;
	/**
	* 前物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN_OLD")
	@JsonProperty("itemSnOld")
	private String itemSnOld;
	/**
	* 前物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_OLD")
	@JsonProperty("itemCodeOld")
	private String itemCodeOld;
	/**
	* 前物料批次
	*/
	@BussVirtualColumn(alias = "ITEM_LOT_OLD")
	@JsonProperty("itemLotOld")
	private String itemLotOld;
	/**
	* 前物料数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY_OLD")
	@JsonProperty("itemQtyOld")
	private BigDecimal itemQtyOld;
	/**
	* 设备
	*/
	@BussVirtualColumn(alias = "DEVICE_SN")
	@JsonProperty("deviceSn")
	private String deviceSn;
	/**
	* 设备序号
	*/
	@BussVirtualColumn(alias = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private BigDecimal deviceSeq;
	/**
	* 料车SN
	*/
	@BussVirtualColumn(alias = "TRUCK_NO")
	@JsonProperty("truckNo")
	private String truckNo;
	/**
	* Table序号
	*/
	@BussVirtualColumn(alias = "TABLE_NO")
	@JsonProperty("tableNo")
	private String tableNo;
	/**
	* 料站料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_STATION")
	@JsonProperty("itemCodeStation")
	private String itemCodeStation;
	/**
	* 料枪SN
	*/
	@BussVirtualColumn(alias = "FEEDER_SN")
	@JsonProperty("feederSn")
	private String feederSn;
	/**
	* 料站通道
	*/
	@BussVirtualColumn(alias = "CHANEL_SN")
	@JsonProperty("chanelSn")
	private String chanelSn;
	/**
	* 料站通道编码
	*/
	@BussVirtualColumn(alias = "CHANEL_SN_CODE")
	@JsonProperty("chanelSnCode")
	private String chanelSnCode;
	/**
	* 是否Tray盘料
	*/
	@BussVirtualColumn(alias = "IS_TRAY")
	@JsonProperty("isTray")
	private String isTray;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 工作中心
	*/
	@BussVirtualColumn(alias = "WORK_NAME")
	@JsonProperty("workName")
	private String workName;
	/**
	* TVITEM_SN
	*/
	@BussVirtualColumn(alias = "TVITEM_SN")
	@JsonProperty("tvitemSn")
	private String tvitemSn;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getActionType() {
		return this.actionType;
	}

	public void setActionType(String actionType) {
		this.actionType = actionType;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getTrackType() {
		return this.trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getWorkstationId() {
		return this.workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getIsOnline() {
		return this.isOnline;
	}

	public void setIsOnline(String isOnline) {
		this.isOnline = isOnline;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getLoadpoint() {
		return this.loadpoint;
	}

	public void setLoadpoint(String loadpoint) {
		this.loadpoint = loadpoint;
	}

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}

	public BigDecimal getItemInitQty() {
		return this.itemInitQty;
	}

	public void setItemInitQty(BigDecimal itemInitQty) {
		this.itemInitQty = itemInitQty;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public String getPointLocation() {
		return this.pointLocation;
	}

	public void setPointLocation(String pointLocation) {
		this.pointLocation = pointLocation;
	}

	public BigDecimal getPointQty() {
		return this.pointQty;
	}

	public void setPointQty(BigDecimal pointQty) {
		this.pointQty = pointQty;
	}

	public String getItemSnOld() {
		return this.itemSnOld;
	}

	public void setItemSnOld(String itemSnOld) {
		this.itemSnOld = itemSnOld;
	}

	public String getItemCodeOld() {
		return this.itemCodeOld;
	}

	public void setItemCodeOld(String itemCodeOld) {
		this.itemCodeOld = itemCodeOld;
	}

	public String getItemLotOld() {
		return this.itemLotOld;
	}

	public void setItemLotOld(String itemLotOld) {
		this.itemLotOld = itemLotOld;
	}

	public BigDecimal getItemQtyOld() {
		return this.itemQtyOld;
	}

	public void setItemQtyOld(BigDecimal itemQtyOld) {
		this.itemQtyOld = itemQtyOld;
	}

	public String getDeviceSn() {
		return this.deviceSn;
	}

	public void setDeviceSn(String deviceSn) {
		this.deviceSn = deviceSn;
	}

	public BigDecimal getDeviceSeq() {
		return this.deviceSeq;
	}

	public void setDeviceSeq(BigDecimal deviceSeq) {
		this.deviceSeq = deviceSeq;
	}

	public String getTruckNo() {
		return this.truckNo;
	}

	public void setTruckNo(String truckNo) {
		this.truckNo = truckNo;
	}

	public String getTableNo() {
		return this.tableNo;
	}

	public void setTableNo(String tableNo) {
		this.tableNo = tableNo;
	}

	public String getItemCodeStation() {
		return this.itemCodeStation;
	}

	public void setItemCodeStation(String itemCodeStation) {
		this.itemCodeStation = itemCodeStation;
	}

	public String getFeederSn() {
		return this.feederSn;
	}

	public void setFeederSn(String feederSn) {
		this.feederSn = feederSn;
	}

	public String getChanelSn() {
		return this.chanelSn;
	}

	public void setChanelSn(String chanelSn) {
		this.chanelSn = chanelSn;
	}

	public String getChanelSnCode() {
		return this.chanelSnCode;
	}

	public void setChanelSnCode(String chanelSnCode) {
		this.chanelSnCode = chanelSnCode;
	}

	public String getIsTray() {
		return this.isTray;
	}

	public void setIsTray(String isTray) {
		this.isTray = isTray;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getWorkName() {
		return this.workName;
	}

	public void setWorkName(String workName) {
		this.workName = workName;
	}

	public String getTvitemSn() {
		return this.tvitemSn;
	}

	public void setTvitemSn(String tvitemSn) {
		this.tvitemSn = tvitemSn;
	}


}