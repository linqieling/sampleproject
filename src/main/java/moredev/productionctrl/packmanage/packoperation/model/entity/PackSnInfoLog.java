package moredev.productionctrl.packmanage.packoperation.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：产品包装操作记录表模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_PACK_SN_INFO_LOG")
@DataVersion
public class PackSnInfoLog implements BaseDomain {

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
	* 实际重量
	*/
	@Column(name = "ACTUAL_WEIGHT")
	@JsonProperty("actualWeight")
	private BigDecimal actualWeight;
	/**
	* 线别ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 所属容器ID
	*/
	@Column(name = "CONTAINER_ID")
	@JsonProperty("containerId")
	private String containerId;
	/**
	* 所属容器SN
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
	* 操作员工
	*/
	@Column(name = "EMP_NO")
	@JsonProperty("empNo")
	private String empNo;
	/**
	* 校验批号
	*/
	@Column(name = "INSPECT_SN")
	@JsonProperty("inspectSn")
	private String inspectSn;
	/**
	* 生产批号
	*/
	@Column(name = "LOT_NO")
	@JsonProperty("lotNo")
	private String lotNo;
	/**
	* 机种代码/料号ID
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
	* 操作类型
	*/
	@Column(name = "OPERATION")
	@JsonProperty("operation")
	private String operation;
	/**
	* 加工面（0：单面，1正面，2反面，3阴阳面）
	*/
	@Column(name = "PROCESS_FACE")
	@JsonProperty("processFace")
	private String processFace;
	/**
	* 生产阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 工单ID
	*/
	@Column(name = "PROJECT_ID")
	@JsonProperty("projectId")
	private String projectId;
	/**
	* 产品数量
	*/
	@Column(name = "PRO_QTY")
	@JsonProperty("proQty")
	private BigDecimal proQty;
	/**
	* 产品SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 标准重量
	*/
	@Column(name = "STANDARD_WEIGHT")
	@JsonProperty("standardWeight")
	private BigDecimal standardWeight;
	/**
	* 占位SN
	*/
	@Column(name = "TAKEPLACE_SN")
	@JsonProperty("takeplaceSn")
	private String takeplaceSn;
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

	public BigDecimal getActualWeight() {
		return this.actualWeight;
	}

	public void setActualWeight(BigDecimal actualWeight) {
		this.actualWeight = actualWeight;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getContainerId() {
		return this.containerId;
	}

	public void setContainerId(String containerId) {
		this.containerId = containerId;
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

	public String getEmpNo() {
		return this.empNo;
	}

	public void setEmpNo(String empNo) {
		this.empNo = empNo;
	}

	public String getInspectSn() {
		return this.inspectSn;
	}

	public void setInspectSn(String inspectSn) {
		this.inspectSn = inspectSn;
	}

	public String getLotNo() {
		return this.lotNo;
	}

	public void setLotNo(String lotNo) {
		this.lotNo = lotNo;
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

	public String getOperation() {
		return this.operation;
	}

	public void setOperation(String operation) {
		this.operation = operation;
	}

	public String getProcessFace() {
		return this.processFace;
	}

	public void setProcessFace(String processFace) {
		this.processFace = processFace;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getProjectId() {
		return this.projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public BigDecimal getProQty() {
		return this.proQty;
	}

	public void setProQty(BigDecimal proQty) {
		this.proQty = proQty;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public BigDecimal getStandardWeight() {
		return this.standardWeight;
	}

	public void setStandardWeight(BigDecimal standardWeight) {
		this.standardWeight = standardWeight;
	}

	public String getTakeplaceSn() {
		return this.takeplaceSn;
	}

	public void setTakeplaceSn(String takeplaceSn) {
		this.takeplaceSn = takeplaceSn;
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


}