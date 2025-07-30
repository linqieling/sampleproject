package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：制令单在线料站表变更记录模型
 * @author wzy
 * 2023-11-28
 */
@Table("T_PM_MATERIAL_CHANGE_LOG")
@DataVersion
public class PmMaterialChangeLog implements BaseDomain {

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
	* 通道
	*/
	@Column(name = "CHANEL_SN")
	@JsonProperty("chanelSn")
	private String chanelSn;
	/**
	* 变更类型
	*/
	@Column(name = "CHANGE_TYPE")
	@JsonProperty("changeType")
	private String changeType;
	/**
	* 设备序号
	*/
	@Column(name = "DEVICE_SEQ")
	@JsonProperty("deviceSeq")
	private BigDecimal deviceSeq;
	/**
	* 是否跳过 Y N
	*/
	@Column(name = "IS_SKIP")
	@JsonProperty("isSkip")
	private String isSkip;
	/**
	* 是否TRAY盘料 Y N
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
	* 旧物料ID
	*/
	@Column(name = "ITEM_CODE_ID_OLD")
	@JsonProperty("itemCodeIdOld")
	private String itemCodeIdOld;
	/**
	* 料站
	*/
	@Column(name = "LOADPOINT")
	@JsonProperty("loadpoint")
	private String loadpoint;
	/**
	* 料站表主表ID
	*/
	@Column(name = "MT_ID")
	@JsonProperty("mtId")
	private String mtId;
	/**
	* 点位
	*/
	@Column(name = "POINT_LOCATION")
	@JsonProperty("pointLocation")
	private String pointLocation;
	/**
	* 旧点位
	*/
	@Column(name = "POINT_LOCATION_OLD")
	@JsonProperty("pointLocationOld")
	private String pointLocationOld;
	/**
	* 点数
	*/
	@Column(name = "POINT_QTY")
	@JsonProperty("pointQty")
	private BigDecimal pointQty;
	/**
	* 旧点数
	*/
	@Column(name = "POINT_QTY_OLD")
	@JsonProperty("pointQtyOld")
	private BigDecimal pointQtyOld;
	/**
	* TABLE序号
	*/
	@Column(name = "TABLE_NO")
	@JsonProperty("tableNo")
	private BigDecimal tableNo;
	/**
	* 制令单在线料站表id
	*/
	@Column(name = "TCMO_ID")
	@JsonProperty("tcmoId")
	private String tcmoId;
	/**
	* SMT轨道 数据字典 TRACK_TYPE
	*/
	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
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

	public String getChanelSn() {
		return this.chanelSn;
	}

	public void setChanelSn(String chanelSn) {
		this.chanelSn = chanelSn;
	}

	public String getChangeType() {
		return this.changeType;
	}

	public void setChangeType(String changeType) {
		this.changeType = changeType;
	}

	public BigDecimal getDeviceSeq() {
		return this.deviceSeq;
	}

	public void setDeviceSeq(BigDecimal deviceSeq) {
		this.deviceSeq = deviceSeq;
	}

	public String getIsSkip() {
		return this.isSkip;
	}

	public void setIsSkip(String isSkip) {
		this.isSkip = isSkip;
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

	public String getLoadpoint() {
		return this.loadpoint;
	}

	public void setLoadpoint(String loadpoint) {
		this.loadpoint = loadpoint;
	}

	public String getMtId() {
		return this.mtId;
	}

	public void setMtId(String mtId) {
		this.mtId = mtId;
	}

	public String getPointLocation() {
		return this.pointLocation;
	}

	public void setPointLocation(String pointLocation) {
		this.pointLocation = pointLocation;
	}

	public String getPointLocationOld() {
		return this.pointLocationOld;
	}

	public void setPointLocationOld(String pointLocationOld) {
		this.pointLocationOld = pointLocationOld;
	}

	public BigDecimal getPointQty() {
		return this.pointQty;
	}

	public void setPointQty(BigDecimal pointQty) {
		this.pointQty = pointQty;
	}

	public BigDecimal getPointQtyOld() {
		return this.pointQtyOld;
	}

	public void setPointQtyOld(BigDecimal pointQtyOld) {
		this.pointQtyOld = pointQtyOld;
	}

	public BigDecimal getTableNo() {
		return this.tableNo;
	}

	public void setTableNo(BigDecimal tableNo) {
		this.tableNo = tableNo;
	}

	public String getTcmoId() {
		return this.tcmoId;
	}

	public void setTcmoId(String tcmoId) {
		this.tcmoId = tcmoId;
	}

	public String getTrackType() {
		return this.trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}