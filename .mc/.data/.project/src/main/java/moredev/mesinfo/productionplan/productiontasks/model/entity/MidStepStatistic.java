package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：段别统计信息模型
 * @author cjf
 * 2024-04-15
 */
@Table("T_MID_STEP_STATISTIC")
@DataVersion
public class MidStepStatistic implements BaseDomain {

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
	* 统计段别（数据字典  STATIC_STEP）
	*/
	@Column(name = "STATIC_STEP")
	@JsonProperty("staticStep")
	private String staticStep;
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
	* 线别编码
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 起始工序编码
	*/
	@Column(name = "GROUP_CODE_START")
	@JsonProperty("groupCodeStart")
	private String groupCodeStart;
	/**
	* 起始工序名称
	*/
	@Column(name = "GROUP_NAME_START")
	@JsonProperty("groupNameStart")
	private String groupNameStart;
	/**
	* 起始工序ID（T_CO_TECHNICS_ROUTE_GROUP）
	*/
	@Column(name = "GROUP_ID_START")
	@JsonProperty("groupIdStart")
	private String groupIdStart;
	/**
	* 结束工序编码
	*/
	@Column(name = "GROUP_CODE_END")
	@JsonProperty("groupCodeEnd")
	private String groupCodeEnd;
	/**
	* 结束工序名称
	*/
	@Column(name = "GROUP_NAME_END")
	@JsonProperty("groupNameEnd")
	private String groupNameEnd;
	/**
	* 结束工序ID（T_CO_TECHNICS_ROUTE_GROUP）
	*/
	@Column(name = "GROUP_ID_END")
	@JsonProperty("groupIdEnd")
	private String groupIdEnd;
	/**
	* 工作日期
	*/
	@Column(name = "WORK_DATE")
	@JsonProperty("workDate")
	private Date workDate;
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
	* 开始时间
	*/
	@Column(name = "BEGIN_TIME")
	@JsonProperty("beginTime")
	private Date beginTime;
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
	* 段别投入数
	*/
	@Column(name = "STEP_INPUT")
	@JsonProperty("stepInput")
	private BigDecimal stepInput;
	/**
	* 段别产出数
	*/
	@Column(name = "STEP_OUTPUT")
	@JsonProperty("stepOutput")
	private BigDecimal stepOutput;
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

	public String getStaticStep() {
		return this.staticStep;
	}

	public void setStaticStep(String staticStep) {
		this.staticStep = staticStep;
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

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getGroupCodeStart() {
		return this.groupCodeStart;
	}

	public void setGroupCodeStart(String groupCodeStart) {
		this.groupCodeStart = groupCodeStart;
	}

	public String getGroupNameStart() {
		return this.groupNameStart;
	}

	public void setGroupNameStart(String groupNameStart) {
		this.groupNameStart = groupNameStart;
	}

	public String getGroupIdStart() {
		return this.groupIdStart;
	}

	public void setGroupIdStart(String groupIdStart) {
		this.groupIdStart = groupIdStart;
	}

	public String getGroupCodeEnd() {
		return this.groupCodeEnd;
	}

	public void setGroupCodeEnd(String groupCodeEnd) {
		this.groupCodeEnd = groupCodeEnd;
	}

	public String getGroupNameEnd() {
		return this.groupNameEnd;
	}

	public void setGroupNameEnd(String groupNameEnd) {
		this.groupNameEnd = groupNameEnd;
	}

	public String getGroupIdEnd() {
		return this.groupIdEnd;
	}

	public void setGroupIdEnd(String groupIdEnd) {
		this.groupIdEnd = groupIdEnd;
	}

	public Date getWorkDate() {
		return this.workDate;
	}

	public void setWorkDate(Date workDate) {
		this.workDate = workDate;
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

	public Date getBeginTime() {
		return this.beginTime;
	}

	public void setBeginTime(Date beginTime) {
		this.beginTime = beginTime;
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

	public BigDecimal getStepInput() {
		return this.stepInput;
	}

	public void setStepInput(BigDecimal stepInput) {
		this.stepInput = stepInput;
	}

	public BigDecimal getStepOutput() {
		return this.stepOutput;
	}

	public void setStepOutput(BigDecimal stepOutput) {
		this.stepOutput = stepOutput;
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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}