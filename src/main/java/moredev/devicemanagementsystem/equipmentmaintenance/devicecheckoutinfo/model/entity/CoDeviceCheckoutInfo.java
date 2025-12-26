package moredev.devicemanagementsystem.equipmentmaintenance.devicecheckoutinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_设备检验信息表模型
 * @author wy
 * 2024-07-15
 */
@Table("T_CO_DEVICE_CHECKOUT_INFO")
@DataVersion
public class CoDeviceCheckoutInfo implements BaseDomain {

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
	* 点检开始时间
	*/
	@Column(name = "CDCI_CHECK_BEGINTIME")
	@JsonProperty("cdciCheckBegintime")
	private Date cdciCheckBegintime;
	/**
	* 点检结束时间
	*/
	@Column(name = "CDCI_CHECK_ENDTIME")
	@JsonProperty("cdciCheckEndtime")
	private Date cdciCheckEndtime;
	/**
	* 负责人
	*/
	@Column(name = "CDCI_CHECK_MAN")
	@JsonProperty("cdciCheckMan")
	private String cdciCheckMan;
	/**
	* 检验数量明细
	*/
	@Column(name = "CDCI_CHECK_NUM")
	@JsonProperty("cdciCheckNum")
	private String cdciCheckNum;
	/**
	* 设备型号
	*/
	@Column(name = "CDCI_DEVICE_CLASS")
	@JsonProperty("cdciDeviceClass")
	private String cdciDeviceClass;
	/**
	* 设备类别
	*/
	@Column(name = "CDCI_DEVICE_GENRE")
	@JsonProperty("cdciDeviceGenre")
	private String cdciDeviceGenre;
	/**
	* 设备ID
	*/
	@Column(name = "CDCI_DEVICE_ID")
	@JsonProperty("cdciDeviceId")
	private String cdciDeviceId;
	/**
	* 设备名称
	*/
	@Column(name = "CDCI_DEVICE_NAME")
	@JsonProperty("cdciDeviceName")
	private String cdciDeviceName;
	/**
	* 设备编号
	*/
	@Column(name = "CDCI_DEVICE_SN")
	@JsonProperty("cdciDeviceSn")
	private String cdciDeviceSn;
	/**
	* 设备类型
	*/
	@Column(name = "CDCI_DEVICE_TYPE")
	@JsonProperty("cdciDeviceType")
	private String cdciDeviceType;
	/**
	* 上一次检验时间
	*/
	@Column(name = "CDCI_LASTTIME")
	@JsonProperty("cdciLasttime")
	private Date cdciLasttime;
	/**
	* 下次检验时间
	*/
	@Column(name = "CDCI_NEXT_TIME")
	@JsonProperty("cdciNextTime")
	private Date cdciNextTime;
	/**
	* 计划检验时间
	*/
	@Column(name = "CDCI_PLAN_CHECKTIME")
	@JsonProperty("cdciPlanChecktime")
	private Date cdciPlanChecktime;
	/**
	* 计划代码
	*/
	@Column(name = "CDCI_PLAN_CO")
	@JsonProperty("cdciPlanCo")
	private String cdciPlanCo;
	/**
	* 计划名称
	*/
	@Column(name = "CDCI_PLAN_NAME")
	@JsonProperty("cdciPlanName")
	private String cdciPlanName;
	/**
	* 计划状态
	*/
	@Column(name = "CDCI_PLAN_STATUS")
	@JsonProperty("cdciPlanStatus")
	private String cdciPlanStatus;
	/**
	* 计划类型
	*/
	@Column(name = "CDCI_PLAN_TYPE")
	@JsonProperty("cdciPlanType")
	private String cdciPlanType;
	/**
	* 备注
	*/
	@Column(name = "CDCI_REMARK")
	@JsonProperty("cdciRemark")
	private String cdciRemark;
	/**
	* 撤销原因
	*/
	@Column(name = "CDCI_REPEAL_CAUSE")
	@JsonProperty("cdciRepealCause")
	private String cdciRepealCause;
	/**
	* 检验剩余时间
	*/
	@Column(name = "CDCI_SURPLUS_CHECKTIME")
	@JsonProperty("cdciSurplusChecktime")
	private BigDecimal cdciSurplusChecktime;
	/**
	* 使用部门
	*/
	@Column(name = "CDCI_USE_DEPT")
	@JsonProperty("cdciUseDept")
	private String cdciUseDept;
	/**
	* 本次检验计划时间
	*/
	@Column(name = "CDCI_THIS_TIME")
	@JsonProperty("cdciThisTime")
	private Date cdciThisTime;
	/**
	* 工时(H)
	*/
	@Column(name = "TIME")
	@JsonProperty("time")
	private BigDecimal time;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 检验单号
	*/
	@Column(name = "CDCI_DOC_NO")
	@JsonProperty("cdciDocNo")
	private String cdciDocNo;
	/**
	* 实际工时(H)
	*/
	@Column(name = "CDCI_ACTUAL_TIME")
	@JsonProperty("cdciActualTime")
	private BigDecimal cdciActualTime;
	/**
	* 防错样件编码
	*/
	@Column(name = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;
	/**
	* 检验结果
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 前一笔单号
	*/
	@Column(name = "FRONT_CDCI_DOC_NO")
	@JsonProperty("frontCdciDocNo")
	private String frontCdciDocNo;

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

	public Date getCdciCheckBegintime() {
		return this.cdciCheckBegintime;
	}

	public void setCdciCheckBegintime(Date cdciCheckBegintime) {
		this.cdciCheckBegintime = cdciCheckBegintime;
	}

	public Date getCdciCheckEndtime() {
		return this.cdciCheckEndtime;
	}

	public void setCdciCheckEndtime(Date cdciCheckEndtime) {
		this.cdciCheckEndtime = cdciCheckEndtime;
	}

	public String getCdciCheckMan() {
		return this.cdciCheckMan;
	}

	public void setCdciCheckMan(String cdciCheckMan) {
		this.cdciCheckMan = cdciCheckMan;
	}

	public String getCdciCheckNum() {
		return this.cdciCheckNum;
	}

	public void setCdciCheckNum(String cdciCheckNum) {
		this.cdciCheckNum = cdciCheckNum;
	}

	public String getCdciDeviceClass() {
		return this.cdciDeviceClass;
	}

	public void setCdciDeviceClass(String cdciDeviceClass) {
		this.cdciDeviceClass = cdciDeviceClass;
	}

	public String getCdciDeviceGenre() {
		return this.cdciDeviceGenre;
	}

	public void setCdciDeviceGenre(String cdciDeviceGenre) {
		this.cdciDeviceGenre = cdciDeviceGenre;
	}

	public String getCdciDeviceId() {
		return this.cdciDeviceId;
	}

	public void setCdciDeviceId(String cdciDeviceId) {
		this.cdciDeviceId = cdciDeviceId;
	}

	public String getCdciDeviceName() {
		return this.cdciDeviceName;
	}

	public void setCdciDeviceName(String cdciDeviceName) {
		this.cdciDeviceName = cdciDeviceName;
	}

	public String getCdciDeviceSn() {
		return this.cdciDeviceSn;
	}

	public void setCdciDeviceSn(String cdciDeviceSn) {
		this.cdciDeviceSn = cdciDeviceSn;
	}

	public String getCdciDeviceType() {
		return this.cdciDeviceType;
	}

	public void setCdciDeviceType(String cdciDeviceType) {
		this.cdciDeviceType = cdciDeviceType;
	}

	public Date getCdciLasttime() {
		return this.cdciLasttime;
	}

	public void setCdciLasttime(Date cdciLasttime) {
		this.cdciLasttime = cdciLasttime;
	}

	public Date getCdciNextTime() {
		return this.cdciNextTime;
	}

	public void setCdciNextTime(Date cdciNextTime) {
		this.cdciNextTime = cdciNextTime;
	}

	public Date getCdciPlanChecktime() {
		return this.cdciPlanChecktime;
	}

	public void setCdciPlanChecktime(Date cdciPlanChecktime) {
		this.cdciPlanChecktime = cdciPlanChecktime;
	}

	public String getCdciPlanCo() {
		return this.cdciPlanCo;
	}

	public void setCdciPlanCo(String cdciPlanCo) {
		this.cdciPlanCo = cdciPlanCo;
	}

	public String getCdciPlanName() {
		return this.cdciPlanName;
	}

	public void setCdciPlanName(String cdciPlanName) {
		this.cdciPlanName = cdciPlanName;
	}

	public String getCdciPlanStatus() {
		return this.cdciPlanStatus;
	}

	public void setCdciPlanStatus(String cdciPlanStatus) {
		this.cdciPlanStatus = cdciPlanStatus;
	}

	public String getCdciPlanType() {
		return this.cdciPlanType;
	}

	public void setCdciPlanType(String cdciPlanType) {
		this.cdciPlanType = cdciPlanType;
	}

	public String getCdciRemark() {
		return this.cdciRemark;
	}

	public void setCdciRemark(String cdciRemark) {
		this.cdciRemark = cdciRemark;
	}

	public String getCdciRepealCause() {
		return this.cdciRepealCause;
	}

	public void setCdciRepealCause(String cdciRepealCause) {
		this.cdciRepealCause = cdciRepealCause;
	}

	public BigDecimal getCdciSurplusChecktime() {
		return this.cdciSurplusChecktime;
	}

	public void setCdciSurplusChecktime(BigDecimal cdciSurplusChecktime) {
		this.cdciSurplusChecktime = cdciSurplusChecktime;
	}

	public String getCdciUseDept() {
		return this.cdciUseDept;
	}

	public void setCdciUseDept(String cdciUseDept) {
		this.cdciUseDept = cdciUseDept;
	}

	public Date getCdciThisTime() {
		return this.cdciThisTime;
	}

	public void setCdciThisTime(Date cdciThisTime) {
		this.cdciThisTime = cdciThisTime;
	}

	public BigDecimal getTime() {
		return this.time;
	}

	public void setTime(BigDecimal time) {
		this.time = time;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getCdciDocNo() {
		return this.cdciDocNo;
	}

	public void setCdciDocNo(String cdciDocNo) {
		this.cdciDocNo = cdciDocNo;
	}

	public BigDecimal getCdciActualTime() {
		return this.cdciActualTime;
	}

	public void setCdciActualTime(BigDecimal cdciActualTime) {
		this.cdciActualTime = cdciActualTime;
	}

	public String getErrorCode() {
		return this.errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getFrontCdciDocNo() {
		return this.frontCdciDocNo;
	}

	public void setFrontCdciDocNo(String frontCdciDocNo) {
		this.frontCdciDocNo = frontCdciDocNo;
	}


}