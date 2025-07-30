package moredev.baseinfo.configurationcenter.production.workshop.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_区域车间线体工作中心信息表模型
 * @author lgh
 * 2024-05-11
 */
@Table("T_CO_AREA")
@DataVersion
public class CoArea implements BaseDomain {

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
	* 父区域ID
	*/
	@Column(name = "PARENT_ID")
	@JsonProperty("parentId")
	private String parentId;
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
	* 线体属性
	*/
	@Column(name = "AREA_ATTR")
	@JsonProperty("areaAttr")
	private String areaAttr;
	/**
	* 区域名称
	*/
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 区域编码
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 区域类型
	*/
	@Column(name = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;
	/**
	* 所属工序
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 是否管控Feeder
	*/
	@Column(name = "IS_FEEDER_CONTROL")
	@JsonProperty("isFeederControl")
	private String isFeederControl;
	/**
	* 是否停线统计
	*/
	@Column(name = "IS_STOP")
	@JsonProperty("isStop")
	private String isStop;
	/**
	* 是否双轨
	*/
	@Column(name = "IS_TWO_TRACK")
	@JsonProperty("isTwoTrack")
	private String isTwoTrack;
	/**
	* 是否有效
	*/
	@Column(name = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;
	/**
	* 父级区域编码
	*/
	@Column(name = "PARENT_SN")
	@JsonProperty("parentSn")
	private String parentSn;
	/**
	* 生产阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 所属工种
	*/
	@Column(name = "ROLE_ID")
	@JsonProperty("roleId")
	private String roleId;
	/**
	* 停线统计标准
	*/
	@Column(name = "STOP_TIME")
	@JsonProperty("stopTime")
	private BigDecimal stopTime;
	/**
	* 轨道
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

	public String getParentId() {
		return this.parentId;
	}

	public void setParentId(String parentId) {
		this.parentId = parentId;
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

	public String getAreaAttr() {
		return this.areaAttr;
	}

	public void setAreaAttr(String areaAttr) {
		this.areaAttr = areaAttr;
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

	public String getAreaType() {
		return this.areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getIsFeederControl() {
		return this.isFeederControl;
	}

	public void setIsFeederControl(String isFeederControl) {
		this.isFeederControl = isFeederControl;
	}

	public String getIsStop() {
		return this.isStop;
	}

	public void setIsStop(String isStop) {
		this.isStop = isStop;
	}

	public String getIsTwoTrack() {
		return this.isTwoTrack;
	}

	public void setIsTwoTrack(String isTwoTrack) {
		this.isTwoTrack = isTwoTrack;
	}

	public String getIsValid() {
		return this.isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}

	public String getParentSn() {
		return this.parentSn;
	}

	public void setParentSn(String parentSn) {
		this.parentSn = parentSn;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getRoleId() {
		return this.roleId;
	}

	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}

	public BigDecimal getStopTime() {
		return this.stopTime;
	}

	public void setStopTime(BigDecimal stopTime) {
		this.stopTime = stopTime;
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