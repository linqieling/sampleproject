package moredev.qualitycenter.eightdreport.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_8D报告表模型
 * @author lj
 * 2024-05-30
 */
@Table("T_QM_PROBLEM_REPORT")
@DataVersion
public class QmProblemReport implements BaseDomain {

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
	* 原因分析处理时间
	*/
	@Column(name = "CAUSE_TIME")
	@JsonProperty("causeTime")
	private Date causeTime;
	/**
	* 原因分析责任人
	*/
	@Column(name = "CAUSE_USER")
	@JsonProperty("causeUser")
	private String causeUser;
	/**
	* 效果确认描述
	*/
	@Column(name = "CHECK_DESC")
	@JsonProperty("checkDesc")
	private String checkDesc;
	/**
	* 效果确认附件
	*/
	@Column(name = "CHECK_FILE")
	@JsonProperty("checkFile")
	private String checkFile;
	/**
	* 效果确认结果
	*/
	@Column(name = "CHECK_RESULT")
	@JsonProperty("checkResult")
	private String checkResult;
	/**
	* 效果确认处理时间
	*/
	@Column(name = "CHECK_TIME")
	@JsonProperty("checkTime")
	private Date checkTime;
	/**
	* 效果确认责任人
	*/
	@Column(name = "CHECK_USER")
	@JsonProperty("checkUser")
	private String checkUser;
	/**
	* 结案说明
	*/
	@Column(name = "CLOSE_DESC")
	@JsonProperty("closeDesc")
	private String closeDesc;
	/**
	* 结案时间
	*/
	@Column(name = "CLOSE_TIME")
	@JsonProperty("closeTime")
	private Date closeTime;
	/**
	* 结案责任人
	*/
	@Column(name = "CLOSE_USER")
	@JsonProperty("closeUser")
	private String closeUser;
	/**
	* 报告单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 报告主题
	*/
	@Column(name = "DOC_TITLE")
	@JsonProperty("docTitle")
	private String docTitle;
	/**
	* 文件附件
	*/
	@Column(name = "FILE_INFO")
	@JsonProperty("fileInfo")
	private String fileInfo;
	/**
	* 图片附件
	*/
	@Column(name = "IMAGE_INFO")
	@JsonProperty("imageInfo")
	private String imageInfo;
	/**
	* 改善措施
	*/
	@Column(name = "IMPROVE_DESC")
	@JsonProperty("improveDesc")
	private String improveDesc;
	/**
	* 改善措施处理时间
	*/
	@Column(name = "IMPROVE_TIME")
	@JsonProperty("improveTime")
	private Date improveTime;
	/**
	* 改善措施责任人
	*/
	@Column(name = "IMPROVE_USER")
	@JsonProperty("improveUser")
	private String improveUser;
	/**
	* 造成影响
	*/
	@Column(name = "INFLUENCE")
	@JsonProperty("influence")
	private String influence;
	/**
	* 产品料号
	*/
	@Column(name = "BOM_ID")
	@JsonProperty("bomId")
	private String bomId;
	/**
	* 问题描述
	*/
	@Column(name = "PROBLEM_DESC")
	@JsonProperty("problemDesc")
	private String problemDesc;
	/**
	* 发生地点
	*/
	@Column(name = "PROBLEM_LOC")
	@JsonProperty("problemLoc")
	private String problemLoc;
	/**
	* 发生时间
	*/
	@Column(name = "PROBLEM_TIME")
	@JsonProperty("problemTime")
	private Date problemTime;
	/**
	* 问题提出人
	*/
	@Column(name = "PROBLEM_USER")
	@JsonProperty("problemUser")
	private String problemUser;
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
	* 临时对策
	*/
	@Column(name = "TEMP_BASIS")
	@JsonProperty("tempBasis")
	private String tempBasis;
	/**
	* 临时对策处理时间
	*/
	@Column(name = "TEMP_TIME")
	@JsonProperty("tempTime")
	private Date tempTime;
	/**
	* 临时对策责任人
	*/
	@Column(name = "TEMP_USER")
	@JsonProperty("tempUser")
	private String tempUser;
	/**
	* 产品型号
	*/
	@Column(name = "ITEM_MODEL")
	@JsonProperty("itemModel")
	private String itemModel;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 客户ID
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;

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

	public Date getCauseTime() {
		return this.causeTime;
	}

	public void setCauseTime(Date causeTime) {
		this.causeTime = causeTime;
	}

	public String getCauseUser() {
		return this.causeUser;
	}

	public void setCauseUser(String causeUser) {
		this.causeUser = causeUser;
	}

	public String getCheckDesc() {
		return this.checkDesc;
	}

	public void setCheckDesc(String checkDesc) {
		this.checkDesc = checkDesc;
	}

	public String getCheckFile() {
		return this.checkFile;
	}

	public void setCheckFile(String checkFile) {
		this.checkFile = checkFile;
	}

	public String getCheckResult() {
		return this.checkResult;
	}

	public void setCheckResult(String checkResult) {
		this.checkResult = checkResult;
	}

	public Date getCheckTime() {
		return this.checkTime;
	}

	public void setCheckTime(Date checkTime) {
		this.checkTime = checkTime;
	}

	public String getCheckUser() {
		return this.checkUser;
	}

	public void setCheckUser(String checkUser) {
		this.checkUser = checkUser;
	}

	public String getCloseDesc() {
		return this.closeDesc;
	}

	public void setCloseDesc(String closeDesc) {
		this.closeDesc = closeDesc;
	}

	public Date getCloseTime() {
		return this.closeTime;
	}

	public void setCloseTime(Date closeTime) {
		this.closeTime = closeTime;
	}

	public String getCloseUser() {
		return this.closeUser;
	}

	public void setCloseUser(String closeUser) {
		this.closeUser = closeUser;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getDocTitle() {
		return this.docTitle;
	}

	public void setDocTitle(String docTitle) {
		this.docTitle = docTitle;
	}

	public String getFileInfo() {
		return this.fileInfo;
	}

	public void setFileInfo(String fileInfo) {
		this.fileInfo = fileInfo;
	}

	public String getImageInfo() {
		return this.imageInfo;
	}

	public void setImageInfo(String imageInfo) {
		this.imageInfo = imageInfo;
	}

	public String getImproveDesc() {
		return this.improveDesc;
	}

	public void setImproveDesc(String improveDesc) {
		this.improveDesc = improveDesc;
	}

	public Date getImproveTime() {
		return this.improveTime;
	}

	public void setImproveTime(Date improveTime) {
		this.improveTime = improveTime;
	}

	public String getImproveUser() {
		return this.improveUser;
	}

	public void setImproveUser(String improveUser) {
		this.improveUser = improveUser;
	}

	public String getInfluence() {
		return this.influence;
	}

	public void setInfluence(String influence) {
		this.influence = influence;
	}

	public String getBomId() {
		return this.bomId;
	}

	public void setBomId(String bomId) {
		this.bomId = bomId;
	}

	public String getProblemDesc() {
		return this.problemDesc;
	}

	public void setProblemDesc(String problemDesc) {
		this.problemDesc = problemDesc;
	}

	public String getProblemLoc() {
		return this.problemLoc;
	}

	public void setProblemLoc(String problemLoc) {
		this.problemLoc = problemLoc;
	}

	public Date getProblemTime() {
		return this.problemTime;
	}

	public void setProblemTime(Date problemTime) {
		this.problemTime = problemTime;
	}

	public String getProblemUser() {
		return this.problemUser;
	}

	public void setProblemUser(String problemUser) {
		this.problemUser = problemUser;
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

	public String getTempBasis() {
		return this.tempBasis;
	}

	public void setTempBasis(String tempBasis) {
		this.tempBasis = tempBasis;
	}

	public Date getTempTime() {
		return this.tempTime;
	}

	public void setTempTime(Date tempTime) {
		this.tempTime = tempTime;
	}

	public String getTempUser() {
		return this.tempUser;
	}

	public void setTempUser(String tempUser) {
		this.tempUser = tempUser;
	}

	public String getItemModel() {
		return this.itemModel;
	}

	public void setItemModel(String itemModel) {
		this.itemModel = itemModel;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}


}