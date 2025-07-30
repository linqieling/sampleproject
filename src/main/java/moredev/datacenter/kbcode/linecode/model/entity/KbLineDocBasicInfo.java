package moredev.datacenter.kbcode.linecode.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：线体看板_基本信息展示区域模型
 * @author lgh
 * 2024-03-05
 */
@Table("T_KB_LINE_DOC_BASIC_INFO")
@DataVersion
public class KbLineDocBasicInfo implements BaseDomain {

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
	* 线体ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 人员照片
	*/
	@Column(name = "PEOPLE_IMG")
	@JsonProperty("peopleImg")
	private String peopleImg;
	/**
	* 人员名称
	*/
	@Column(name = "PEOPLE_NAME")
	@JsonProperty("peopleName")
	private String peopleName;
	/**
	* 实际UPH
	*/
	@Column(name = "UPH_VALUE")
	@JsonProperty("uphValue")
	private BigDecimal uphValue;
	/**
	* 生产状态
	*/
	@Column(name = "PRODUCTION_STATUS")
	@JsonProperty("productionStatus")
	private String productionStatus;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 加工面别
	*/
	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* 机种
	*/
	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 工单类型
	*/
	@Column(name = "PROJECT_TYPE")
	@JsonProperty("projectType")
	private String projectType;
	/**
	* 制令单达成率
	*/
	@Column(name = "MO_NUMBER_RATE")
	@JsonProperty("moNumberRate")
	private BigDecimal moNumberRate;
	/**
	* 工单达成率
	*/
	@Column(name = "PROJECT_RATE")
	@JsonProperty("projectRate")
	private BigDecimal projectRate;
	/**
	* 产出数量
	*/
	@Column(name = "OUT_PUT_NUM")
	@JsonProperty("outPutNum")
	private BigDecimal outPutNum;
	/**
	* 在制数量
	*/
	@Column(name = "WORK_PROCESS_NUM")
	@JsonProperty("workProcessNum")
	private BigDecimal workProcessNum;
	/**
	* 未产出数量
	*/
	@Column(name = "UN_PRODUCT_NUM")
	@JsonProperty("unProductNum")
	private BigDecimal unProductNum;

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

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getPeopleImg() {
		return this.peopleImg;
	}

	public void setPeopleImg(String peopleImg) {
		this.peopleImg = peopleImg;
	}

	public String getPeopleName() {
		return this.peopleName;
	}

	public void setPeopleName(String peopleName) {
		this.peopleName = peopleName;
	}

	public BigDecimal getUphValue() {
		return this.uphValue;
	}

	public void setUphValue(BigDecimal uphValue) {
		this.uphValue = uphValue;
	}

	public String getProductionStatus() {
		return this.productionStatus;
	}

	public void setProductionStatus(String productionStatus) {
		this.productionStatus = productionStatus;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getProjectType() {
		return this.projectType;
	}

	public void setProjectType(String projectType) {
		this.projectType = projectType;
	}

	public BigDecimal getMoNumberRate() {
		return this.moNumberRate;
	}

	public void setMoNumberRate(BigDecimal moNumberRate) {
		this.moNumberRate = moNumberRate;
	}

	public BigDecimal getProjectRate() {
		return this.projectRate;
	}

	public void setProjectRate(BigDecimal projectRate) {
		this.projectRate = projectRate;
	}

	public BigDecimal getOutPutNum() {
		return this.outPutNum;
	}

	public void setOutPutNum(BigDecimal outPutNum) {
		this.outPutNum = outPutNum;
	}

	public BigDecimal getWorkProcessNum() {
		return this.workProcessNum;
	}

	public void setWorkProcessNum(BigDecimal workProcessNum) {
		this.workProcessNum = workProcessNum;
	}

	public BigDecimal getUnProductNum() {
		return this.unProductNum;
	}

	public void setUnProductNum(BigDecimal unProductNum) {
		this.unProductNum = unProductNum;
	}


}