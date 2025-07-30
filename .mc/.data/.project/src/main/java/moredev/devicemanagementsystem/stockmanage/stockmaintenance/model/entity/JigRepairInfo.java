package moredev.devicemanagementsystem.stockmanage.stockmaintenance.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_工装维修信息模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_JIG_REPAIR_INFO")
@DataVersion
public class JigRepairInfo implements BaseDomain {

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
	* 不良代码
	*/
	@Column(name = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;
	/**
	* 故障原因
	*/
	@Column(name = "ERROR_RESAON")
	@JsonProperty("errorResaon")
	private String errorResaon;
	/**
	* 相关文件
	*/
	@Column(name = "FILE_INFO")
	@JsonProperty("fileInfo")
	private String fileInfo;
	/**
	* 相关图片
	*/
	@Column(name = "IMAGE_INFO")
	@JsonProperty("imageInfo")
	private String imageInfo;
	/**
	* 工装料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 工装料号ID
	*/
	@Column(name = "ITEM_ID")
	@JsonProperty("itemId")
	private String itemId;
	/**
	* 工装名称
	*/
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 工装SN
	*/
	@Column(name = "SN")
	@JsonProperty("sn")
	private String sn;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 维修确认
	*/
	@Column(name = "REPAIR_CHECK")
	@JsonProperty("repairCheck")
	private String repairCheck;
	/**
	* 维修时间
	*/
	@Column(name = "REPAIR_TIME")
	@JsonProperty("repairTime")
	private Date repairTime;
	/**
	* 维修人
	*/
	@Column(name = "REPAIR_USER")
	@JsonProperty("repairUser")
	private String repairUser;
	/**
	* 维修方法
	*/
	@Column(name = "REPAIR_WAY")
	@JsonProperty("repairWay")
	private String repairWay;
	/**
	* 报修原因
	*/
	@Column(name = "REPORT_REASON")
	@JsonProperty("reportReason")
	private String reportReason;
	/**
	* 报修时间
	*/
	@Column(name = "REPORT_TIME")
	@JsonProperty("reportTime")
	private Date reportTime;
	/**
	* 报修人
	*/
	@Column(name = "REPORT_USER")
	@JsonProperty("reportUser")
	private String reportUser;
	/**
	* 确认结果
	*/
	@Column(name = "SURE_RESULT")
	@JsonProperty("sureResult")
	private String sureResult;
	/**
	* 供应商编码
	*/
	@Column(name = "SUPPLIER_CODE")
	@JsonProperty("supplierCode")
	private String supplierCode;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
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

	public String getErrorCode() {
		return this.errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorResaon() {
		return this.errorResaon;
	}

	public void setErrorResaon(String errorResaon) {
		this.errorResaon = errorResaon;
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

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemId() {
		return this.itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getSn() {
		return this.sn;
	}

	public void setSn(String sn) {
		this.sn = sn;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getRepairCheck() {
		return this.repairCheck;
	}

	public void setRepairCheck(String repairCheck) {
		this.repairCheck = repairCheck;
	}

	public Date getRepairTime() {
		return this.repairTime;
	}

	public void setRepairTime(Date repairTime) {
		this.repairTime = repairTime;
	}

	public String getRepairUser() {
		return this.repairUser;
	}

	public void setRepairUser(String repairUser) {
		this.repairUser = repairUser;
	}

	public String getRepairWay() {
		return this.repairWay;
	}

	public void setRepairWay(String repairWay) {
		this.repairWay = repairWay;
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

	public String getReportUser() {
		return this.reportUser;
	}

	public void setReportUser(String reportUser) {
		this.reportUser = reportUser;
	}

	public String getSureResult() {
		return this.sureResult;
	}

	public void setSureResult(String sureResult) {
		this.sureResult = sureResult;
	}

	public String getSupplierCode() {
		return this.supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}