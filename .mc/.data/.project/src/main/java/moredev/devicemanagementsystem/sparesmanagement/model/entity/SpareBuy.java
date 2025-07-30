package moredev.devicemanagementsystem.sparesmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_备件采购模型
 * @author gyx
 * 2023-11-13
 */
@Table("T_SPARE_BUY")
@DataVersion
public class SpareBuy implements BaseDomain {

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
	* 采购单号
	*/
	@Column(name = "BUY_SN")
	@JsonProperty("buySn")
	private String buySn;
	/**
	* 备件采购单
	*/
	@Column(name = "BUY_SN_FILE")
	@JsonProperty("buySnFile")
	private String buySnFile;
	/**
	* 采购类型
	*/
	@Column(name = "BUY_TYPE")
	@JsonProperty("buyType")
	private String buyType;
	/**
	* 申请部门
	*/
	@Column(name = "DECLARE_DEPT")
	@JsonProperty("declareDept")
	private String declareDept;
	/**
	* 申报人
	*/
	@Column(name = "DECLARE_PERSON")
	@JsonProperty("declarePerson")
	private String declarePerson;
	/**
	* 申请时间
	*/
	@Column(name = "DECLARE_TIME")
	@JsonProperty("declareTime")
	private Date declareTime;
	/**
	* 设备ID
	*/
	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;
	/**
	* 设备类型
	*/
	@Column(name = "DEVICE_TYPE")
	@JsonProperty("deviceType")
	private String deviceType;
	/**
	* 紧急标志
	*/
	@Column(name = "FLAG", defaultValue = "false")
	@JsonProperty("flag")
	private String flag;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 状态
	*/
	@Column(name = "STATUS", defaultValue = "1")
	@JsonProperty("status")
	private String status;
	/**
	* 文件路径
	*/
	@Column(name = "FILE_PATH")
	@JsonProperty("filePath")
	private String filePath;
	/**
	* 文件大小
	*/
	@Column(name = "FILE_SIZE")
	@JsonProperty("fileSize")
	private String fileSize;
	/**
	* 文件URL
	*/
	@Column(name = "FILE_URL")
	@JsonProperty("fileUrl")
	private String fileUrl;
	/**
	* 文件名称
	*/
	@Column(name = "FILE_NAME")
	@JsonProperty("fileName")
	private String fileName;
	/**
	* 附件
	*/
	@Column(name = "ANNEX")
	@JsonProperty("annex")
	private String annex;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 供应商名称
	*/
	@BussVirtualColumn(alias = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* 备件料号
	*/
	@BussVirtualColumn(alias = "SPARE_SN")
	@JsonProperty("spareSn")
	private String spareSn;
	/**
	* 采购计划数量
	*/
	@BussVirtualColumn(alias = "BUY_PLANNUM")
	@JsonProperty("buyPlannum")
	private String buyPlannum;
	/**
	* 已入库数量
	*/
	@BussVirtualColumn(alias = "ALREADY_STOCKNUM")
	@JsonProperty("alreadyStocknum")
	private String alreadyStocknum;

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

	public String getBuySn() {
		return this.buySn;
	}

	public void setBuySn(String buySn) {
		this.buySn = buySn;
	}

	public String getBuySnFile() {
		return this.buySnFile;
	}

	public void setBuySnFile(String buySnFile) {
		this.buySnFile = buySnFile;
	}

	public String getBuyType() {
		return this.buyType;
	}

	public void setBuyType(String buyType) {
		this.buyType = buyType;
	}

	public String getDeclareDept() {
		return this.declareDept;
	}

	public void setDeclareDept(String declareDept) {
		this.declareDept = declareDept;
	}

	public String getDeclarePerson() {
		return this.declarePerson;
	}

	public void setDeclarePerson(String declarePerson) {
		this.declarePerson = declarePerson;
	}

	public Date getDeclareTime() {
		return this.declareTime;
	}

	public void setDeclareTime(Date declareTime) {
		this.declareTime = declareTime;
	}

	public String getDeviceId() {
		return this.deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getDeviceType() {
		return this.deviceType;
	}

	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}

	public String getFlag() {
		return this.flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getFilePath() {
		return this.filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getFileSize() {
		return this.fileSize;
	}

	public void setFileSize(String fileSize) {
		this.fileSize = fileSize;
	}

	public String getFileUrl() {
		return this.fileUrl;
	}

	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}

	public String getFileName() {
		return this.fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getAnnex() {
		return this.annex;
	}

	public void setAnnex(String annex) {
		this.annex = annex;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getSupplierName() {
		return this.supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public String getSpareSn() {
		return this.spareSn;
	}

	public void setSpareSn(String spareSn) {
		this.spareSn = spareSn;
	}

	public String getBuyPlannum() {
		return this.buyPlannum;
	}

	public void setBuyPlannum(String buyPlannum) {
		this.buyPlannum = buyPlannum;
	}

	public String getAlreadyStocknum() {
		return this.alreadyStocknum;
	}

	public void setAlreadyStocknum(String alreadyStocknum) {
		this.alreadyStocknum = alreadyStocknum;
	}


}