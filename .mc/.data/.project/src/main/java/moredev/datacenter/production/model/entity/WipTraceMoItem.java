package moredev.datacenter.production.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：物料作业制令单物料追溯信息表模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_WIP_TRACE_MO_ITEM")
@DataVersion
public class WipTraceMoItem implements BaseDomain {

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
	* 线别SN
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 线别ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 下料时间
	*/
	@Column(name = "BLANK_TIME")
	@JsonProperty("blankTime")
	private Date blankTime;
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
	* 料枪SN
	*/
	@Column(name = "FEEDER_SN")
	@JsonProperty("feederSn")
	private String feederSn;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 是否与制令单解绑
	*/
	@Column(name = "ITEM_FLAG")
	@JsonProperty("itemFlag")
	private String itemFlag;
	/**
	* 数量
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 料站SN
	*/
	@Column(name = "LOADPOINT_SN")
	@JsonProperty("loadpointSn")
	private String loadpointSn;
	/**
	* 上料时间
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
	* 工作中心
	*/
	@Column(name = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;
	/**
	* 制令单/工单
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;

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

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public Date getBlankTime() {
		return this.blankTime;
	}

	public void setBlankTime(Date blankTime) {
		this.blankTime = blankTime;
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

	public String getFeederSn() {
		return this.feederSn;
	}

	public void setFeederSn(String feederSn) {
		this.feederSn = feederSn;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemFlag() {
		return this.itemFlag;
	}

	public void setItemFlag(String itemFlag) {
		this.itemFlag = itemFlag;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getLoadpointSn() {
		return this.loadpointSn;
	}

	public void setLoadpointSn(String loadpointSn) {
		this.loadpointSn = loadpointSn;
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

	public String getWorkstationId() {
		return this.workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}