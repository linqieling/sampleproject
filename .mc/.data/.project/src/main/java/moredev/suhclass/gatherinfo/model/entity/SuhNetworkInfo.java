package moredev.suhclass.gatherinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：网络分析数据表模型
 * @author suh
 * 2025-02-14
 */
@Table("T_SUH_NETWORK_INFO")
@DataVersion
public class SuhNetworkInfo implements BaseDomain {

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
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 条码
	*/
	@Column(name = "SN")
	@JsonProperty("sn")
	private String sn;
	/**
	* 检测类型
	*/
	@Column(name = "DETECTION_TYPE")
	@JsonProperty("detectionType")
	private String detectionType;
	/**
	* marker1
	*/
	@Column(name = "MARKER1")
	@JsonProperty("marker1")
	private String marker1;
	/**
	* marker2
	*/
	@Column(name = "MARKER2")
	@JsonProperty("marker2")
	private String marker2;
	/**
	* marker3
	*/
	@Column(name = "MARKER3")
	@JsonProperty("marker3")
	private String marker3;
	/**
	* marker4
	*/
	@Column(name = "MARKER4")
	@JsonProperty("marker4")
	private String marker4;
	/**
	* 检测状态
	*/
	@Column(name = "DETECTION_STATUS")
	@JsonProperty("detectionStatus")
	private String detectionStatus;
	/**
	* 检测时间
	*/
	@Column(name = "DETECTION_TIME")
	@JsonProperty("detectionTime")
	private Date detectionTime;
	/**
	* 检测图片
	*/
	@Column(name = "DETECTION_IMG")
	@JsonProperty("detectionImg")
	private String detectionImg;
	/**
	* 设备品牌
	*/
	@Column(name = "EQUIPMENT_BRAND")
	@JsonProperty("equipmentBrand")
	private String equipmentBrand;
	/**
	* 工位
	*/
	@Column(name = "STATION")
	@JsonProperty("station")
	private String station;
	/**
	* 条码规则
	*/
	@Column(name = "BAR_CODE_RULE")
	@JsonProperty("barCodeRule")
	private String barCodeRule;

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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getSn() {
		return this.sn;
	}

	public void setSn(String sn) {
		this.sn = sn;
	}

	public String getDetectionType() {
		return this.detectionType;
	}

	public void setDetectionType(String detectionType) {
		this.detectionType = detectionType;
	}

	public String getMarker1() {
		return this.marker1;
	}

	public void setMarker1(String marker1) {
		this.marker1 = marker1;
	}

	public String getMarker2() {
		return this.marker2;
	}

	public void setMarker2(String marker2) {
		this.marker2 = marker2;
	}

	public String getMarker3() {
		return this.marker3;
	}

	public void setMarker3(String marker3) {
		this.marker3 = marker3;
	}

	public String getMarker4() {
		return this.marker4;
	}

	public void setMarker4(String marker4) {
		this.marker4 = marker4;
	}

	public String getDetectionStatus() {
		return this.detectionStatus;
	}

	public void setDetectionStatus(String detectionStatus) {
		this.detectionStatus = detectionStatus;
	}

	public Date getDetectionTime() {
		return this.detectionTime;
	}

	public void setDetectionTime(Date detectionTime) {
		this.detectionTime = detectionTime;
	}

	public String getDetectionImg() {
		return this.detectionImg;
	}

	public void setDetectionImg(String detectionImg) {
		this.detectionImg = detectionImg;
	}

	public String getEquipmentBrand() {
		return this.equipmentBrand;
	}

	public void setEquipmentBrand(String equipmentBrand) {
		this.equipmentBrand = equipmentBrand;
	}

	public String getStation() {
		return this.station;
	}

	public void setStation(String station) {
		this.station = station;
	}

	public String getBarCodeRule() {
		return this.barCodeRule;
	}

	public void setBarCodeRule(String barCodeRule) {
		this.barCodeRule = barCodeRule;
	}


}