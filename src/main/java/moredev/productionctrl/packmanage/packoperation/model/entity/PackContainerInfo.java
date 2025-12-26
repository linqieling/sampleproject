package moredev.productionctrl.packmanage.packoperation.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：包装容器信息表模型
 * @author suh
 * 2025-12-24
 */
@Table("T_PACK_CONTAINER_INFO")
@DataVersion
public class PackContainerInfo implements BaseDomain {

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
	* 生产线别ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 容量
	*/
	@Column(name = "CAPACITY")
	@JsonProperty("capacity")
	private BigDecimal capacity;
	/**
	* 状态（0--未关结，1--关结）
	*/
	@Column(name = "CONTAINER_FLAG")
	@JsonProperty("containerFlag")
	private String containerFlag;
	/**
	* 容器SN
	*/
	@Column(name = "CONTAINER_SN")
	@JsonProperty("containerSn")
	private String containerSn;
	/**
	* 单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 包装层级名称
	*/
	@Column(name = "LEVEL_NAME")
	@JsonProperty("levelName")
	private String levelName;
	/**
	* 产品料号ID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 包装层级
	*/
	@Column(name = "PACK_LEVEL")
	@JsonProperty("packLevel")
	private String packLevel;
	/**
	* 已包装数
	*/
	@Column(name = "PACK_QTY")
	@JsonProperty("packQty")
	private BigDecimal packQty;
	/**
	* 父级容器SN
	*/
	@Column(name = "PARENT_SN")
	@JsonProperty("parentSn")
	private String parentSn;
	/**
	* 工单ID
	*/
	@Column(name = "PROJECT_ID")
	@JsonProperty("projectId")
	private String projectId;
	/**
	* 移出层级
	*/
	@Column(name = "REMOVE_LEVEL")
	@JsonProperty("removeLevel")
	private String removeLevel;
	/**
	* 移出工作中心
	*/
	@Column(name = "REMOVE_WORK")
	@JsonProperty("removeWork")
	private String removeWork;
	/**
	* 总包装数
	*/
	@Column(name = "TOTAL_PACK")
	@JsonProperty("totalPack")
	private BigDecimal totalPack;
	/**
	* 工作中心SN
	*/
	@Column(name = "WORK_STATIONSN")
	@JsonProperty("workStationsn")
	private String workStationsn;
	/**
	* 工作中心ID
	*/
	@Column(name = "WORK_STATIONID")
	@JsonProperty("workStationid")
	private String workStationid;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 发货状态
	*/
	@Column(name = "SHIPMENT_FLAG")
	@JsonProperty("shipmentFlag")
	private String shipmentFlag;
	/**
	* 发货单号
	*/
	@Column(name = "SHIPMENT_NO")
	@JsonProperty("shipmentNo")
	private String shipmentNo;
	/**
	* 重量
	*/
	@Column(name = "PACK_WEIGHT")
	@JsonProperty("packWeight")
	private String packWeight;
	/**
	* 备注
	*/
	@Column(name = "REMARK")
	@JsonProperty("remark")
	private String remark;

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

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public BigDecimal getCapacity() {
		return this.capacity;
	}

	public void setCapacity(BigDecimal capacity) {
		this.capacity = capacity;
	}

	public String getContainerFlag() {
		return this.containerFlag;
	}

	public void setContainerFlag(String containerFlag) {
		this.containerFlag = containerFlag;
	}

	public String getContainerSn() {
		return this.containerSn;
	}

	public void setContainerSn(String containerSn) {
		this.containerSn = containerSn;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getLevelName() {
		return this.levelName;
	}

	public void setLevelName(String levelName) {
		this.levelName = levelName;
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

	public String getPackLevel() {
		return this.packLevel;
	}

	public void setPackLevel(String packLevel) {
		this.packLevel = packLevel;
	}

	public BigDecimal getPackQty() {
		return this.packQty;
	}

	public void setPackQty(BigDecimal packQty) {
		this.packQty = packQty;
	}

	public String getParentSn() {
		return this.parentSn;
	}

	public void setParentSn(String parentSn) {
		this.parentSn = parentSn;
	}

	public String getProjectId() {
		return this.projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getRemoveLevel() {
		return this.removeLevel;
	}

	public void setRemoveLevel(String removeLevel) {
		this.removeLevel = removeLevel;
	}

	public String getRemoveWork() {
		return this.removeWork;
	}

	public void setRemoveWork(String removeWork) {
		this.removeWork = removeWork;
	}

	public BigDecimal getTotalPack() {
		return this.totalPack;
	}

	public void setTotalPack(BigDecimal totalPack) {
		this.totalPack = totalPack;
	}

	public String getWorkStationsn() {
		return this.workStationsn;
	}

	public void setWorkStationsn(String workStationsn) {
		this.workStationsn = workStationsn;
	}

	public String getWorkStationid() {
		return this.workStationid;
	}

	public void setWorkStationid(String workStationid) {
		this.workStationid = workStationid;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getShipmentFlag() {
		return this.shipmentFlag;
	}

	public void setShipmentFlag(String shipmentFlag) {
		this.shipmentFlag = shipmentFlag;
	}

	public String getShipmentNo() {
		return this.shipmentNo;
	}

	public void setShipmentNo(String shipmentNo) {
		this.shipmentNo = shipmentNo;
	}

	public String getPackWeight() {
		return this.packWeight;
	}

	public void setPackWeight(String packWeight) {
		this.packWeight = packWeight;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}


}