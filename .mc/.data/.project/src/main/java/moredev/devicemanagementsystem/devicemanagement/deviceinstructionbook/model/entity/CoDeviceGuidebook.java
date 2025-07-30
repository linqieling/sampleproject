package moredev.devicemanagementsystem.devicemanagement.deviceinstructionbook.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_设备作业指导书模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_CO_DEVICE_GUIDEBOOK")
@DataVersion
public class CoDeviceGuidebook implements BaseDomain {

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
	* 文件下载
	*/
	@Column(name = "ANNEX")
	@JsonProperty("annex")
	private String annex;
	/**
	* 设备编号
	*/
	@Column(name = "DEVICE_CODE")
	@JsonProperty("deviceCode")
	private String deviceCode;
	/**
	* 版本
	*/
	@Column(name = "VERSION")
	@JsonProperty("version")
	private String version;
	/**
	* 文件原始名称
	*/
	@Column(name = "SYS_NAME")
	@JsonProperty("sysName")
	private String sysName;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 文件类型
	*/
	@Column(name = "FILE_SORTS")
	@JsonProperty("fileSorts")
	private String fileSorts;
	/**
	* 文件类别
	*/
	@Column(name = "FILE_CLASS")
	@JsonProperty("fileClass")
	private String fileClass;
	/**
	* 文件名称
	*/
	@Column(name = "FILENAME")
	@JsonProperty("filename")
	private String filename;
	/**
	* 文件编号
	*/
	@Column(name = "FILECNO")
	@JsonProperty("filecno")
	private String filecno;
	/**
	* 设备类型
	*/
	@Column(name = "DEVICE_SORTS")
	@JsonProperty("deviceSorts")
	private String deviceSorts;
	/**
	* 设备名称
	*/
	@Column(name = "DEVICE_NAME")
	@JsonProperty("deviceName")
	private String deviceName;
	/**
	* 设备型号
	*/
	@Column(name = "DEVICE_MODEL")
	@JsonProperty("deviceModel")
	private String deviceModel;
	/**
	* 设备id
	*/
	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;
	/**
	* 设备类别
	*/
	@Column(name = "DEVICE_TYPE")
	@JsonProperty("deviceType")
	private String deviceType;
	/**
	* 使用部门
	*/
	@Column(name = "USER_DEPT")
	@JsonProperty("userDept")
	private String userDept;
	/**
	* 默认标志
	*/
	@Column(name = "DEFAULT_FLAG")
	@JsonProperty("defaultFlag")
	private String defaultFlag;
	/**
	* 文件存放名称
	*/
	@Column(name = "ADDRESS_NAME")
	@JsonProperty("addressName")
	private String addressName;
	/**
	* 文件存放路径
	*/
	@Column(name = "FILEADDRESS")
	@JsonProperty("fileaddress")
	private String fileaddress;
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

	public String getAnnex() {
		return this.annex;
	}

	public void setAnnex(String annex) {
		this.annex = annex;
	}

	public String getDeviceCode() {
		return this.deviceCode;
	}

	public void setDeviceCode(String deviceCode) {
		this.deviceCode = deviceCode;
	}

	public String getVersion() {
		return this.version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getSysName() {
		return this.sysName;
	}

	public void setSysName(String sysName) {
		this.sysName = sysName;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getFileSorts() {
		return this.fileSorts;
	}

	public void setFileSorts(String fileSorts) {
		this.fileSorts = fileSorts;
	}

	public String getFileClass() {
		return this.fileClass;
	}

	public void setFileClass(String fileClass) {
		this.fileClass = fileClass;
	}

	public String getFilename() {
		return this.filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public String getFilecno() {
		return this.filecno;
	}

	public void setFilecno(String filecno) {
		this.filecno = filecno;
	}

	public String getDeviceSorts() {
		return this.deviceSorts;
	}

	public void setDeviceSorts(String deviceSorts) {
		this.deviceSorts = deviceSorts;
	}

	public String getDeviceName() {
		return this.deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getDeviceModel() {
		return this.deviceModel;
	}

	public void setDeviceModel(String deviceModel) {
		this.deviceModel = deviceModel;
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

	public String getUserDept() {
		return this.userDept;
	}

	public void setUserDept(String userDept) {
		this.userDept = userDept;
	}

	public String getDefaultFlag() {
		return this.defaultFlag;
	}

	public void setDefaultFlag(String defaultFlag) {
		this.defaultFlag = defaultFlag;
	}

	public String getAddressName() {
		return this.addressName;
	}

	public void setAddressName(String addressName) {
		this.addressName = addressName;
	}

	public String getFileaddress() {
		return this.fileaddress;
	}

	public void setFileaddress(String fileaddress) {
		this.fileaddress = fileaddress;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}