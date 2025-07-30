package moredev.systemmodel.datacollection.model.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.Table;

@Table("T_FW_TASK_LOG")
public class FwTaskLog implements Serializable {

	/**
	 * 任务ID
	 */
	@Column(name = "TFTL_ID")
	@JsonProperty("tftlId")
	private String tftlId;

	/**
	 * MAC地址
	 */
	@Column(name = "TFP_MAC")
	@JsonProperty("tfpMac")
	private String tfpMac;

	/**
	 * 任务名称
	 */
	@Column(name = "TFTL_NAME")
	@JsonProperty("tftlName")
	private String tftlName;

	/**
	 * 任务进入时间
	 */
	@Column(name = "TFTL_IN_DATE")
	@JsonProperty("tftlInDate")
	private String tftlInDate;

	/**
	 * 任务开始处理时间
	 */
	@Column(name = "TFTL_PROCE_DATE")
	@JsonProperty("tftlProceDate")
	private String tftlProceDate;

	/**
	 * 任务处理结束时间
	 */
	@Column(name = "TFTL_PROCE_EN_DATE")
	@JsonProperty("tftlProceEnDate")
	private String tftlProceEnDate;

	/**
	 * 任务结果发送开始时间
	 */
	@Column(name = "TFTL_OUT_DATE")
	@JsonProperty("tftlOutDate")
	private String tftlOutDate;

	/**
	 * 任务结果发送结束时间
	 */
	@Column(name = "TFTL_OUT_EN_DATE")
	@JsonProperty("tftlOutEnDate")
	private String tftlOutEnDate;

	/**
	 * 处理等待时间
	 */
	@Column(name = "TFTL_WAIT")
	@JsonProperty("tftlWait")
	private BigDecimal tftlWait;

	/**
	 * 处理时间
	 */
	@Column(name = "TFTL_PROCE")
	@JsonProperty("tftlProce")
	private BigDecimal tftlProce;

	/**
	 * 发送等待时间
	 */
	@Column(name = "TFTL_RES_WAIT")
	@JsonProperty("tftlResWait")
	private BigDecimal tftlResWait;

	/**
	 * 发送时间
	 */
	@Column(name = "TFTL_RES")
	@JsonProperty("tftlRes")
	private BigDecimal tftlRes;

	/**
	 * DMP_ID
	 */
	@Column(name = "TFTL_DMP_ID")
	@JsonProperty("tftlDmpId")
	private String tftlDmpId;

	/**
	 * 创建人
	 */
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;

	/**
	 * 创建时间
	 */
	@Column(name = "CREATE_TIME")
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
	@Column(name = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;

	/**
	 * 部门
	 */
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;

	/**
	 * 组织机构
	 */
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	public FwTaskLog() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getTftlId() {
		return tftlId;
	}

	public void setTftlId(String tftlId) {
		this.tftlId = tftlId;
	}

	public String getTfpMac() {
		return tfpMac;
	}

	public void setTfpMac(String tfpMac) {
		this.tfpMac = tfpMac;
	}

	public String getTftlName() {
		return tftlName;
	}

	public void setTftlName(String tftlName) {
		this.tftlName = tftlName;
	}

	public String getTftlInDate() {
		return tftlInDate;
	}

	public void setTftlInDate(String tftlInDate) {
		this.tftlInDate = tftlInDate;
	}

	public String getTftlProceDate() {
		return tftlProceDate;
	}

	public void setTftlProceDate(String tftlProceDate) {
		this.tftlProceDate = tftlProceDate;
	}

	public String getTftlProceEnDate() {
		return tftlProceEnDate;
	}

	public void setTftlProceEnDate(String tftlProceEnDate) {
		this.tftlProceEnDate = tftlProceEnDate;
	}

	public String getTftlOutDate() {
		return tftlOutDate;
	}

	public void setTftlOutDate(String tftlOutDate) {
		this.tftlOutDate = tftlOutDate;
	}

	public String getTftlOutEnDate() {
		return tftlOutEnDate;
	}

	public void setTftlOutEnDate(String tftlOutEnDate) {
		this.tftlOutEnDate = tftlOutEnDate;
	}

	public BigDecimal getTftlWait() {
		return tftlWait;
	}

	public void setTftlWait(BigDecimal tftlWait) {
		this.tftlWait = tftlWait;
	}

	public BigDecimal getTftlProce() {
		return tftlProce;
	}

	public void setTftlProce(BigDecimal tftlProce) {
		this.tftlProce = tftlProce;
	}

	public BigDecimal getTftlResWait() {
		return tftlResWait;
	}

	public void setTftlResWait(BigDecimal tftlResWait) {
		this.tftlResWait = tftlResWait;
	}

	public BigDecimal getTftlRes() {
		return tftlRes;
	}

	public void setTftlRes(BigDecimal tftlRes) {
		this.tftlRes = tftlRes;
	}

	public String getTftlDmpId() {
		return tftlDmpId;
	}

	public void setTftlDmpId(String tftlDmpId) {
		this.tftlDmpId = tftlDmpId;
	}

	public String getCreateUser() {
		return createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUser() {
		return editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public Date getEditTime() {
		return editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getDeptId() {
		return deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

}
