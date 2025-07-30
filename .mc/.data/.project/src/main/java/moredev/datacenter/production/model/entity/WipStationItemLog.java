package moredev.datacenter.production.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：物料作业记录日志表模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_WIP_STATION_ITEM_LOG")
@DataVersion
public class WipStationItemLog implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 动作类型 0上料，1下料，2续料，3异常换料
	*/
	@Column(name = "ACTION_TYPE")
	@JsonProperty("actionType")
	private String actionType;
	/**
	* 线别ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 通道标识
	*/
	@Column(name = "CHANEL_SN")
	@JsonProperty("chanelSn")
	private String chanelSn;
	/**
	* 设备id
	*/
	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;
	/**
	* 机器序号
	*/
	@Column(name = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private BigDecimal deviceSeq;
	/**
	* 设备编码
	*/
	@Column(name = "DEVICE_SN")
	@JsonProperty("deviceSn")
	private String deviceSn;
	/**
	* 料枪SN
	*/
	@Column(name = "FEEDER_SN")
	@JsonProperty("feederSn")
	private String feederSn;
	/**
	* 初始数量
	*/
	@Column(name = "INIT_QTY")
	@JsonProperty("initQty")
	private BigDecimal initQty;
	/**
	* 在线标志 Y/N
	*/
	@Column(name = "IS_ONLINE")
	@JsonProperty("isOnline")
	private String isOnline;
	/**
	* 重用料标志Y/N
	*/
	@Column(name = "IS_REPEAT")
	@JsonProperty("isRepeat")
	private String isRepeat;
	/**
	* TRAY盘物料标志Y/N
	*/
	@Column(name = "IS_TRAY")
	@JsonProperty("isTray")
	private String isTray;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 前物料ID
	*/
	@Column(name = "ITEM_CODE_ID_OLD")
	@JsonProperty("itemCodeIdOld")
	private String itemCodeIdOld;
	/**
	* 料站料号
	*/
	@Column(name = "ITEM_CODE_ID_STATION")
	@JsonProperty("itemCodeIdStation")
	private String itemCodeIdStation;
	/**
	* 批次
	*/
	@Column(name = "ITEM_LOT")
	@JsonProperty("itemLot")
	private String itemLot;
	/**
	* 前批次
	*/
	@Column(name = "ITEM_LOT_OLD")
	@JsonProperty("itemLotOld")
	private String itemLotOld;
	/**
	* 数量
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 前数量
	*/
	@Column(name = "ITEM_QTY_OLD")
	@JsonProperty("itemQtyOld")
	private BigDecimal itemQtyOld;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 前物料SN
	*/
	@Column(name = "ITEM_SN_OLD")
	@JsonProperty("itemSnOld")
	private String itemSnOld;
	/**
	* 物料类型 0：物料，1：辅料
	*/
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 料站SN
	*/
	@Column(name = "LOADPOINT_SN")
	@JsonProperty("loadpointSn")
	private String loadpointSn;
	/**
	* 作业员
	*/
	@Column(name = "LOAD_EMP")
	@JsonProperty("loadEmp")
	private String loadEmp;
	/**
	* 作业时间
	*/
	@Column(name = "LOAD_TIME")
	@JsonProperty("loadTime")
	private Date loadTime;
	/**
	* 产品料号ID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 工单/制令单
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 点位
	*/
	@Column(name = "POINT_LOCATION")
	@JsonProperty("pointLocation")
	private String pointLocation;
	/**
	* 点数
	*/
	@Column(name = "POINT_QTY")
	@JsonProperty("pointQty")
	private BigDecimal pointQty;
	/**
	* 加工面
	*/
	@Column(name = "PROCESS_FACE")
	@JsonProperty("processFace")
	private String processFace;
	/**
	* 生产产品数量
	*/
	@Column(name = "PRODUCT_QTY")
	@JsonProperty("productQty")
	private BigDecimal productQty;
	/**
	* 供应商
	*/
	@Column(name = "SUPPLIERS")
	@JsonProperty("suppliers")
	private String suppliers;
	/**
	* TABLE
	*/
	@Column(name = "TABLE_NO")
	@JsonProperty("tableNo")
	private String tableNo;
	/**
	* 轨道
	*/
	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
	/**
	* 料车SN
	*/
	@Column(name = "TRUCK_NO")
	@JsonProperty("truckNo")
	private String truckNo;
	/**
	* 工作中心
	*/
	@Column(name = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 是否过站使用
	*/
	@Column(name = "IS_SC_USE")
	@JsonProperty("isScUse")
	private String isScUse;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	@Override
	public String getCreateUser() {
		return this.createUser;
	}

	@Override
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	@Override
	public Date getCreateTime() {
		return this.createTime;
	}

	@Override
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public String getEditUser() {
		return this.editUser;
	}

	@Override
	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	@Override
	public Date getEditTime() {
		return this.editTime;
	}

	@Override
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	@Override
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getActionType() {
		return this.actionType;
	}

	public void setActionType(String actionType) {
		this.actionType = actionType;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getChanelSn() {
		return this.chanelSn;
	}

	public void setChanelSn(String chanelSn) {
		this.chanelSn = chanelSn;
	}

	public String getDeviceId() {
		return this.deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public BigDecimal getDeviceSeq() {
		return this.deviceSeq;
	}

	public void setDeviceSeq(BigDecimal deviceSeq) {
		this.deviceSeq = deviceSeq;
	}

	public String getDeviceSn() {
		return this.deviceSn;
	}

	public void setDeviceSn(String deviceSn) {
		this.deviceSn = deviceSn;
	}

	public String getFeederSn() {
		return this.feederSn;
	}

	public void setFeederSn(String feederSn) {
		this.feederSn = feederSn;
	}

	public BigDecimal getInitQty() {
		return this.initQty;
	}

	public void setInitQty(BigDecimal initQty) {
		this.initQty = initQty;
	}

	public String getIsOnline() {
		return this.isOnline;
	}

	public void setIsOnline(String isOnline) {
		this.isOnline = isOnline;
	}

	public String getIsRepeat() {
		return this.isRepeat;
	}

	public void setIsRepeat(String isRepeat) {
		this.isRepeat = isRepeat;
	}

	public String getIsTray() {
		return this.isTray;
	}

	public void setIsTray(String isTray) {
		this.isTray = isTray;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemCodeIdOld() {
		return this.itemCodeIdOld;
	}

	public void setItemCodeIdOld(String itemCodeIdOld) {
		this.itemCodeIdOld = itemCodeIdOld;
	}

	public String getItemCodeIdStation() {
		return this.itemCodeIdStation;
	}

	public void setItemCodeIdStation(String itemCodeIdStation) {
		this.itemCodeIdStation = itemCodeIdStation;
	}

	public String getItemLot() {
		return this.itemLot;
	}

	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}

	public String getItemLotOld() {
		return this.itemLotOld;
	}

	public void setItemLotOld(String itemLotOld) {
		this.itemLotOld = itemLotOld;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public BigDecimal getItemQtyOld() {
		return this.itemQtyOld;
	}

	public void setItemQtyOld(BigDecimal itemQtyOld) {
		this.itemQtyOld = itemQtyOld;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemSnOld() {
		return this.itemSnOld;
	}

	public void setItemSnOld(String itemSnOld) {
		this.itemSnOld = itemSnOld;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getLoadpointSn() {
		return this.loadpointSn;
	}

	public void setLoadpointSn(String loadpointSn) {
		this.loadpointSn = loadpointSn;
	}

	public String getLoadEmp() {
		return this.loadEmp;
	}

	public void setLoadEmp(String loadEmp) {
		this.loadEmp = loadEmp;
	}

	public Date getLoadTime() {
		return this.loadTime;
	}

	public void setLoadTime(Date loadTime) {
		this.loadTime = loadTime;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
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

	public String getProcessFace() {
		return this.processFace;
	}

	public void setProcessFace(String processFace) {
		this.processFace = processFace;
	}

	public BigDecimal getProductQty() {
		return this.productQty;
	}

	public void setProductQty(BigDecimal productQty) {
		this.productQty = productQty;
	}

	public String getSuppliers() {
		return this.suppliers;
	}

	public void setSuppliers(String suppliers) {
		this.suppliers = suppliers;
	}

	public String getTableNo() {
		return this.tableNo;
	}

	public void setTableNo(String tableNo) {
		this.tableNo = tableNo;
	}

	public String getTrackType() {
		return this.trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getTruckNo() {
		return this.truckNo;
	}

	public void setTruckNo(String truckNo) {
		this.truckNo = truckNo;
	}

	public String getWorkstationId() {
		return this.workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getIsScUse() {
		return this.isScUse;
	}

	public void setIsScUse(String isScUse) {
		this.isScUse = isScUse;
	}


}