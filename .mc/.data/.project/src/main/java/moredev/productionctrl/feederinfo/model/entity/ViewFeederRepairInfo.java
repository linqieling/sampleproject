package moredev.productionctrl.feederinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：FREEDER维保履历虚拟表模型
 * @author lgh
 * 2024-01-22
 */
@BussVirtualTable
@DataVersion
public class ViewFeederRepairInfo {

	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* FEEDER_SN
	*/
	@BussVirtualColumn(alias = "FEEDER_SN")
	@JsonProperty("feederSn")
	private String feederSn;
	/**
	* FEEDER_SPEC
	*/
	@BussVirtualColumn(alias = "FEEDER_SPEC")
	@JsonProperty("feederSpec")
	private String feederSpec;
	/**
	* FEEDER_TYPE
	*/
	@BussVirtualColumn(alias = "FEEDER_TYPE")
	@JsonProperty("feederType")
	private String feederType;
	/**
	* FEEDER_ID
	*/
	@BussVirtualColumn(alias = "FEEDER_ID")
	@JsonProperty("feederId")
	private String feederId;
	/**
	* 报修人
	*/
	@BussVirtualColumn(alias = "REPORT_USER")
	@JsonProperty("reportUser")
	private String reportUser;
	/**
	* 报修原因
	*/
	@BussVirtualColumn(alias = "REPORT_REASON")
	@JsonProperty("reportReason")
	private String reportReason;
	/**
	* 报修时间
	*/
	@BussVirtualColumn(alias = "REPORT_TIME")
	@JsonProperty("reportTime")
	private Date reportTime;
	/**
	* 维修人
	*/
	@BussVirtualColumn(alias = "REPAIR_USER")
	@JsonProperty("repairUser")
	private String repairUser;
	/**
	* 维修时间
	*/
	@BussVirtualColumn(alias = "REPAIR_TIME")
	@JsonProperty("repairTime")
	private Date repairTime;
	/**
	* 不良代码名称
	*/
	@BussVirtualColumn(alias = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;
	/**
	* 不良代码
	*/
	@BussVirtualColumn(alias = "ERROR_CODE_VALUE")
	@JsonProperty("errorCodeValue")
	private String errorCodeValue;
	/**
	* 维修方法
	*/
	@BussVirtualColumn(alias = "REPAIR_WAY")
	@JsonProperty("repairWay")
	private String repairWay;
	/**
	* 故障原因
	*/
	@BussVirtualColumn(alias = "ERROR_RESAON")
	@JsonProperty("errorResaon")
	private String errorResaon;
	/**
	* 维修确认
	*/
	@BussVirtualColumn(alias = "REPAIR_CHECK")
	@JsonProperty("repairCheck")
	private String repairCheck;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 文件
	*/
	@BussVirtualColumn(alias = "FILE_INFO")
	@JsonProperty("fileInfo")
	private String fileInfo;
	/**
	* 图片
	*/
	@BussVirtualColumn(alias = "IMAGE_INFO")
	@JsonProperty("imageInfo")
	private String imageInfo;

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getFeederSn() {
		return this.feederSn;
	}

	public void setFeederSn(String feederSn) {
		this.feederSn = feederSn;
	}

	public String getFeederSpec() {
		return this.feederSpec;
	}

	public void setFeederSpec(String feederSpec) {
		this.feederSpec = feederSpec;
	}

	public String getFeederType() {
		return this.feederType;
	}

	public void setFeederType(String feederType) {
		this.feederType = feederType;
	}

	public String getFeederId() {
		return this.feederId;
	}

	public void setFeederId(String feederId) {
		this.feederId = feederId;
	}

	public String getReportUser() {
		return this.reportUser;
	}

	public void setReportUser(String reportUser) {
		this.reportUser = reportUser;
	}

	public String getReportReason() {
		return this.reportReason;
	}

	public void setReportReason(String reportReason) {
		this.reportReason = reportReason;
	}

	public Date getReportTime() {
		return this.reportTime;
	}

	public void setReportTime(Date reportTime) {
		this.reportTime = reportTime;
	}

	public String getRepairUser() {
		return this.repairUser;
	}

	public void setRepairUser(String repairUser) {
		this.repairUser = repairUser;
	}

	public Date getRepairTime() {
		return this.repairTime;
	}

	public void setRepairTime(Date repairTime) {
		this.repairTime = repairTime;
	}

	public String getErrorCode() {
		return this.errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorCodeValue() {
		return this.errorCodeValue;
	}

	public void setErrorCodeValue(String errorCodeValue) {
		this.errorCodeValue = errorCodeValue;
	}

	public String getRepairWay() {
		return this.repairWay;
	}

	public void setRepairWay(String repairWay) {
		this.repairWay = repairWay;
	}

	public String getErrorResaon() {
		return this.errorResaon;
	}

	public void setErrorResaon(String errorResaon) {
		this.errorResaon = errorResaon;
	}

	public String getRepairCheck() {
		return this.repairCheck;
	}

	public void setRepairCheck(String repairCheck) {
		this.repairCheck = repairCheck;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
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


}