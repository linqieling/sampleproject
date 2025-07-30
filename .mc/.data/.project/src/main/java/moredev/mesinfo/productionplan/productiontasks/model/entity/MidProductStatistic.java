package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：制令单工单统计记录模型
 * @author cjf
 * 2024-02-25
 */
@Table("T_MID_PRODUCT_STATISTIC")
@DataVersion
public class MidProductStatistic implements BaseDomain {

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
	* 线别编码
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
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
	* 班别
	*/
	@Column(name = "WORK_CLASS")
	@JsonProperty("workClass")
	private String workClass;
	/**
	* 时段
	*/
	@Column(name = "WORK_TIME")
	@JsonProperty("workTime")
	private String workTime;
	/**
	* 结束时间
	*/
	@Column(name = "END_TIME")
	@JsonProperty("endTime")
	private Date endTime;
	/**
	* 休息时长（min）
	*/
	@Column(name = "REST_TIME")
	@JsonProperty("restTime")
	private BigDecimal restTime;
	/**
	* 制令单投入数量
	*/
	@Column(name = "MO_INPUT")
	@JsonProperty("moInput")
	private BigDecimal moInput;
	/**
	* 制令单产出数量
	*/
	@Column(name = "MO_OUTPUT")
	@JsonProperty("moOutput")
	private BigDecimal moOutput;
	/**
	* 工单投入数量
	*/
	@Column(name = "PM_INPUT")
	@JsonProperty("pmInput")
	private BigDecimal pmInput;
	/**
	* 工单产出数量
	*/
	@Column(name = "PM_OUTPUT")
	@JsonProperty("pmOutput")
	private BigDecimal pmOutput;
	/**
	* 一次良品数量
	*/
	@Column(name = "OK_QTY")
	@JsonProperty("okQty")
	private BigDecimal okQty;
	/**
	* 一次不良数量
	*/
	@Column(name = "NG_QTY")
	@JsonProperty("ngQty")
	private BigDecimal ngQty;
	/**
	* 一次良品点数
	*/
	@Column(name = "OK_POINTS")
	@JsonProperty("okPoints")
	private BigDecimal okPoints;
	/**
	* 一次不良点数
	*/
	@Column(name = "NG_POINTS")
	@JsonProperty("ngPoints")
	private BigDecimal ngPoints;
	/**
	* 二次良品数量
	*/
	@Column(name = "OK_QTY_2")
	@JsonProperty("okQty2")
	private BigDecimal okQty2;
	/**
	* 二次不良数量
	*/
	@Column(name = "NG_QTY_2")
	@JsonProperty("ngQty2")
	private BigDecimal ngQty2;
	/**
	* 二次良品点数
	*/
	@Column(name = "OK_POINTS_2")
	@JsonProperty("okPoints2")
	private BigDecimal okPoints2;
	/**
	* 二次不良点数
	*/
	@Column(name = "NG_POINTS_2")
	@JsonProperty("ngPoints2")
	private BigDecimal ngPoints2;
	/**
	* 报废数量
	*/
	@Column(name = "SCRAP_QTY")
	@JsonProperty("scrapQty")
	private BigDecimal scrapQty;
	/**
	* 工单号
	*/
	@Column(name = "PROJECT_NO")
	@JsonProperty("projectNo")
	private String projectNo;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 工作日期
	*/
	@Column(name = "WORK_DATE")
	@JsonProperty("workDate")
	private Date workDate;
	/**
	* 开始时间
	*/
	@Column(name = "BEGIN_TIME")
	@JsonProperty("beginTime")
	private Date beginTime;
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

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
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

	public String getWorkClass() {
		return this.workClass;
	}

	public void setWorkClass(String workClass) {
		this.workClass = workClass;
	}

	public String getWorkTime() {
		return this.workTime;
	}

	public void setWorkTime(String workTime) {
		this.workTime = workTime;
	}

	public Date getEndTime() {
		return this.endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public BigDecimal getRestTime() {
		return this.restTime;
	}

	public void setRestTime(BigDecimal restTime) {
		this.restTime = restTime;
	}

	public BigDecimal getMoInput() {
		return this.moInput;
	}

	public void setMoInput(BigDecimal moInput) {
		this.moInput = moInput;
	}

	public BigDecimal getMoOutput() {
		return this.moOutput;
	}

	public void setMoOutput(BigDecimal moOutput) {
		this.moOutput = moOutput;
	}

	public BigDecimal getPmInput() {
		return this.pmInput;
	}

	public void setPmInput(BigDecimal pmInput) {
		this.pmInput = pmInput;
	}

	public BigDecimal getPmOutput() {
		return this.pmOutput;
	}

	public void setPmOutput(BigDecimal pmOutput) {
		this.pmOutput = pmOutput;
	}

	public BigDecimal getOkQty() {
		return this.okQty;
	}

	public void setOkQty(BigDecimal okQty) {
		this.okQty = okQty;
	}

	public BigDecimal getNgQty() {
		return this.ngQty;
	}

	public void setNgQty(BigDecimal ngQty) {
		this.ngQty = ngQty;
	}

	public BigDecimal getOkPoints() {
		return this.okPoints;
	}

	public void setOkPoints(BigDecimal okPoints) {
		this.okPoints = okPoints;
	}

	public BigDecimal getNgPoints() {
		return this.ngPoints;
	}

	public void setNgPoints(BigDecimal ngPoints) {
		this.ngPoints = ngPoints;
	}

	public BigDecimal getOkQty2() {
		return this.okQty2;
	}

	public void setOkQty2(BigDecimal okQty2) {
		this.okQty2 = okQty2;
	}

	public BigDecimal getNgQty2() {
		return this.ngQty2;
	}

	public void setNgQty2(BigDecimal ngQty2) {
		this.ngQty2 = ngQty2;
	}

	public BigDecimal getOkPoints2() {
		return this.okPoints2;
	}

	public void setOkPoints2(BigDecimal okPoints2) {
		this.okPoints2 = okPoints2;
	}

	public BigDecimal getNgPoints2() {
		return this.ngPoints2;
	}

	public void setNgPoints2(BigDecimal ngPoints2) {
		this.ngPoints2 = ngPoints2;
	}

	public BigDecimal getScrapQty() {
		return this.scrapQty;
	}

	public void setScrapQty(BigDecimal scrapQty) {
		this.scrapQty = scrapQty;
	}

	public String getProjectNo() {
		return this.projectNo;
	}

	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public Date getWorkDate() {
		return this.workDate;
	}

	public void setWorkDate(Date workDate) {
		this.workDate = workDate;
	}

	public Date getBeginTime() {
		return this.beginTime;
	}

	public void setBeginTime(Date beginTime) {
		this.beginTime = beginTime;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}