package moredev.productionctrl.productioncontrol.repairmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：不良信息表模型
 * @author wy
 * 2024-02-25
 */
@Table("T_WIP_ERROR")
@DataVersion
public class WipError implements BaseDomain {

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
	* 产品SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 工作中心
	*/
	@Column(name = "WORK_STATIONID")
	@JsonProperty("workStationid")
	private String workStationid;
	/**
	* 工作中心SN
	*/
	@Column(name = "WORK_STATIONSN")
	@JsonProperty("workStationsn")
	private String workStationsn;
	/**
	* 不良代码
	*/
	@Column(name = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;
	/**
	* 不良点位
	*/
	@Column(name = "EC_POINT")
	@JsonProperty("ecPoint")
	private String ecPoint;
	/**
	* 不良点数
	*/
	@Column(name = "EC_POINT_QTY", defaultValue = "1")
	@JsonProperty("ecPointQty")
	private BigDecimal ecPointQty;
	/**
	* 维修状态0:未维修,1.已维修,2:完成维修
	*/
	@Column(name = "REPAIR_STATUS")
	@JsonProperty("repairStatus")
	private String repairStatus;
	/**
	* 测试工序编码
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 测试时间
	*/
	@Column(name = "TEST_TIME")
	@JsonProperty("testTime")
	private Date testTime;
	/**
	* 测试人
	*/
	@Column(name = "TEST_USER")
	@JsonProperty("testUser")
	private String testUser;
	/**
	* 不良来源   1.测试不良  2.维修录入
	*/
	@Column(name = "ERROR_SOURCE")
	@JsonProperty("errorSource")
	private String errorSource;
	/**
	* T_WIP_DETAIL表ID
	*/
	@Column(name = "WD_ID")
	@JsonProperty("wdId")
	private String wdId;
	/**
	* 数据状态    -1  无效
	*/
	@Column(name = "DATA_STATUS", defaultValue = "0")
	@JsonProperty("dataStatus")
	private BigDecimal dataStatus;
	/**
	* 不良产品数    默认1
	*/
	@Column(name = "NG_QTY", defaultValue = "1")
	@JsonProperty("ngQty")
	private BigDecimal ngQty;
	/**
	* 是否误判    Y/N
	*/
	@Column(name = "IS_MISTAKE")
	@JsonProperty("isMistake")
	private String isMistake;
	/**
	* 不良图片
	*/
	@Column(name = "ERROR_PHOTO")
	@JsonProperty("errorPhoto")
	private String errorPhoto;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 维修时间
	*/
	@Column(name = "REPAIR_TIME")
	@JsonProperty("repairTime")
	private Date repairTime;
	/**
	* 维修人
	*/
	@Column(name = "REPAIR_USER")
	@JsonProperty("repairUser")
	private String repairUser;
	/**
	* 组件SN
	*/
	@Column(name = "KEYP_SN")
	@JsonProperty("keypSn")
	private String keypSn;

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

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getWorkStationid() {
		return this.workStationid;
	}

	public void setWorkStationid(String workStationid) {
		this.workStationid = workStationid;
	}

	public String getWorkStationsn() {
		return this.workStationsn;
	}

	public void setWorkStationsn(String workStationsn) {
		this.workStationsn = workStationsn;
	}

	public String getErrorCode() {
		return this.errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getEcPoint() {
		return this.ecPoint;
	}

	public void setEcPoint(String ecPoint) {
		this.ecPoint = ecPoint;
	}

	public BigDecimal getEcPointQty() {
		return this.ecPointQty;
	}

	public void setEcPointQty(BigDecimal ecPointQty) {
		this.ecPointQty = ecPointQty;
	}

	public String getRepairStatus() {
		return this.repairStatus;
	}

	public void setRepairStatus(String repairStatus) {
		this.repairStatus = repairStatus;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public Date getTestTime() {
		return this.testTime;
	}

	public void setTestTime(Date testTime) {
		this.testTime = testTime;
	}

	public String getTestUser() {
		return this.testUser;
	}

	public void setTestUser(String testUser) {
		this.testUser = testUser;
	}

	public String getErrorSource() {
		return this.errorSource;
	}

	public void setErrorSource(String errorSource) {
		this.errorSource = errorSource;
	}

	public String getWdId() {
		return this.wdId;
	}

	public void setWdId(String wdId) {
		this.wdId = wdId;
	}

	public BigDecimal getDataStatus() {
		return this.dataStatus;
	}

	public void setDataStatus(BigDecimal dataStatus) {
		this.dataStatus = dataStatus;
	}

	public BigDecimal getNgQty() {
		return this.ngQty;
	}

	public void setNgQty(BigDecimal ngQty) {
		this.ngQty = ngQty;
	}

	public String getIsMistake() {
		return this.isMistake;
	}

	public void setIsMistake(String isMistake) {
		this.isMistake = isMistake;
	}

	public String getErrorPhoto() {
		return this.errorPhoto;
	}

	public void setErrorPhoto(String errorPhoto) {
		this.errorPhoto = errorPhoto;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public Date getRepairTime() {
		return this.repairTime;
	}

	public void setRepairTime(Date repairTime) {
		this.repairTime = repairTime;
	}

	public String getRepairUser() {
		return this.repairUser;
	}

	public void setRepairUser(String repairUser) {
		this.repairUser = repairUser;
	}

	public String getKeypSn() {
		return this.keypSn;
	}

	public void setKeypSn(String keypSn) {
		this.keypSn = keypSn;
	}


}