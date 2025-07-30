package moredev.productionctrl.productioncontrol.reworkmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：返工信息主表模型
 * @author lj
 * 2024-04-25
 */
@Table("T_PM_REWORK_INFO")
@DataVersion
public class ReworkInfo implements BaseDomain {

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
	* 返工情况
	*/
	@Column(name = "REWORK_SITUATION")
	@JsonProperty("reworkSituation")
	private String reworkSituation;
	/**
	* 返工耗时
	*/
	@Column(name = "REWORK_TIME")
	@JsonProperty("reworkTime")
	private String reworkTime;
	/**
	* 返工单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 返工投入工序顺序
	*/
	@Column(name = "REWORK_GROUP_SEQ")
	@JsonProperty("reworkGroupSeq")
	private String reworkGroupSeq;
	/**
	* 工单号
	*/
	@Column(name = "PROJECT_NO")
	@JsonProperty("projectNo")
	private String projectNo;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 返工工艺
	*/
	@Column(name = "REWORK_PROCESS")
	@JsonProperty("reworkProcess")
	private String reworkProcess;
	/**
	* 返工投入工序
	*/
	@Column(name = "REWORK_GROUP")
	@JsonProperty("reworkGroup")
	private String reworkGroup;
	/**
	* 计划数量
	*/
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 返工数量
	*/
	@Column(name = "REWORK_QTY")
	@JsonProperty("reworkQty")
	private BigDecimal reworkQty;
	/**
	* 原单返工  Y/N
	*/
	@Column(name = "IS_NO_REWORK")
	@JsonProperty("isNoRework")
	private String isNoRework;
	/**
	* 相关图片
	*/
	@Column(name = "RELEVANT_PHOTO")
	@JsonProperty("relevantPhoto")
	private String relevantPhoto;
	/**
	* 相关文件
	*/
	@Column(name = "RELEVANT_FILE")
	@JsonProperty("relevantFile")
	private String relevantFile;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 返工类型
	*/
	@Column(name = "REWORK_TYPE")
	@JsonProperty("reworkType")
	private String reworkType;
	/**
	* 产品ID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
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

	public String getReworkSituation() {
		return this.reworkSituation;
	}

	public void setReworkSituation(String reworkSituation) {
		this.reworkSituation = reworkSituation;
	}

	public String getReworkTime() {
		return this.reworkTime;
	}

	public void setReworkTime(String reworkTime) {
		this.reworkTime = reworkTime;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getReworkGroupSeq() {
		return this.reworkGroupSeq;
	}

	public void setReworkGroupSeq(String reworkGroupSeq) {
		this.reworkGroupSeq = reworkGroupSeq;
	}

	public String getProjectNo() {
		return this.projectNo;
	}

	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getReworkProcess() {
		return this.reworkProcess;
	}

	public void setReworkProcess(String reworkProcess) {
		this.reworkProcess = reworkProcess;
	}

	public String getReworkGroup() {
		return this.reworkGroup;
	}

	public void setReworkGroup(String reworkGroup) {
		this.reworkGroup = reworkGroup;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public BigDecimal getReworkQty() {
		return this.reworkQty;
	}

	public void setReworkQty(BigDecimal reworkQty) {
		this.reworkQty = reworkQty;
	}

	public String getIsNoRework() {
		return this.isNoRework;
	}

	public void setIsNoRework(String isNoRework) {
		this.isNoRework = isNoRework;
	}

	public String getRelevantPhoto() {
		return this.relevantPhoto;
	}

	public void setRelevantPhoto(String relevantPhoto) {
		this.relevantPhoto = relevantPhoto;
	}

	public String getRelevantFile() {
		return this.relevantFile;
	}

	public void setRelevantFile(String relevantFile) {
		this.relevantFile = relevantFile;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getReworkType() {
		return this.reworkType;
	}

	public void setReworkType(String reworkType) {
		this.reworkType = reworkType;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}