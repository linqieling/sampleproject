package moredev.devicemanagementsystem.devicemanagement.devicekap.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_设备知识库模型
 * @author wzy1
 * 2024-02-25
 */
@Table("T_DEVICE_KAP")
@DataVersion
public class DeviceKap implements BaseDomain {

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
	* 设备类别
	*/
	@Column(name = "DEVICE_CATEGORY")
	@JsonProperty("deviceCategory")
	private String deviceCategory;
	/**
	* 设备ID
	*/
	@Column(name = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;
	/**
	* 设备型号
	*/
	@Column(name = "DEVICE_NO")
	@JsonProperty("deviceNo")
	private String deviceNo;
	/**
	* 设备类型
	*/
	@Column(name = "DEVICE_TYPE")
	@JsonProperty("deviceType")
	private String deviceType;
	/**
	* 经验代码
	*/
	@Column(name = "EC_CODE")
	@JsonProperty("ecCode")
	private String ecCode;
	/**
	* 经验类型
	*/
	@Column(name = "EC_TYPE")
	@JsonProperty("ecType")
	private String ecType;
	/**
	* 故障处理
	*/
	@Column(name = "FAULT_HANDLING")
	@JsonProperty("faultHandling")
	private String faultHandling;
	/**
	* 采用次数
	*/
	@Column(name = "USE_QTY")
	@JsonProperty("useQty")
	private BigDecimal useQty;
	/**
	* 故障图片
	*/
	@Column(name = "FAULT_IMG")
	@JsonProperty("faultImg")
	private String faultImg;
	/**
	* 故障部位
	*/
	@Column(name = "FAULT_PART")
	@JsonProperty("faultPart")
	private String faultPart;
	/**
	* 故障类型
	*/
	@Column(name = "FAULT_TYPE")
	@JsonProperty("faultType")
	private String faultType;
	/**
	* 图片
	*/
	@Column(name = "IMG")
	@JsonProperty("img")
	private String img;
	/**
	* 图片名称
	*/
	@Column(name = "IMG_NAME")
	@JsonProperty("imgName")
	private String imgName;
	/**
	* 图片地址
	*/
	@Column(name = "IMG_URL")
	@JsonProperty("imgUrl")
	private String imgUrl;
	/**
	* 是否维修导入
	*/
	@Column(name = "MAINTAIN")
	@JsonProperty("maintain")
	private String maintain;
	/**
	* 备注
	*/
	@Column(name = "REMARK")
	@JsonProperty("remark")
	private String remark;
	/**
	* 备件名称
	*/
	@Column(name = "RENEWALNAME_PART")
	@JsonProperty("renewalnamePart")
	private String renewalnamePart;
	/**
	* 更换备件
	*/
	@Column(name = "RENEWAL_PART")
	@JsonProperty("renewalPart")
	private String renewalPart;
	/**
	* 更换配件
	*/
	@Column(name = "RENEWAL_PARTS")
	@JsonProperty("renewalParts")
	private String renewalParts;
	/**
	* 报修图片
	*/
	@Column(name = "REPAIRS_IMG")
	@JsonProperty("repairsImg")
	private String repairsImg;
	/**
	* 浏览量
	*/
	@Column(name = "KAP_VIEW")
	@JsonProperty("kapView")
	private BigDecimal kapView;
	/**
	* 设备名称
	*/
	@Column(name = "DEVICE_NAME")
	@JsonProperty("deviceName")
	private String deviceName;
	/**
	* 故障原因
	*/
	@Column(name = "FAULT_CAUSE")
	@JsonProperty("faultCause")
	private String faultCause;
	/**
	* 故障现象
	*/
	@Column(name = "FAULT_PHENOMENON")
	@JsonProperty("faultPhenomenon")
	private String faultPhenomenon;
	/**
	* 故障编码
	*/
	@Column(name = "FAULT_SN")
	@JsonProperty("faultSn")
	private String faultSn;
	/**
	* 维修单号
	*/
	@Column(name = "REPAIR_DOC")
	@JsonProperty("repairDoc")
	private String repairDoc;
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

	public String getDeviceCategory() {
		return this.deviceCategory;
	}

	public void setDeviceCategory(String deviceCategory) {
		this.deviceCategory = deviceCategory;
	}

	public String getDeviceId() {
		return this.deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getDeviceNo() {
		return this.deviceNo;
	}

	public void setDeviceNo(String deviceNo) {
		this.deviceNo = deviceNo;
	}

	public String getDeviceType() {
		return this.deviceType;
	}

	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}

	public String getEcCode() {
		return this.ecCode;
	}

	public void setEcCode(String ecCode) {
		this.ecCode = ecCode;
	}

	public String getEcType() {
		return this.ecType;
	}

	public void setEcType(String ecType) {
		this.ecType = ecType;
	}

	public String getFaultHandling() {
		return this.faultHandling;
	}

	public void setFaultHandling(String faultHandling) {
		this.faultHandling = faultHandling;
	}

	public BigDecimal getUseQty() {
		return this.useQty;
	}

	public void setUseQty(BigDecimal useQty) {
		this.useQty = useQty;
	}

	public String getFaultImg() {
		return this.faultImg;
	}

	public void setFaultImg(String faultImg) {
		this.faultImg = faultImg;
	}

	public String getFaultPart() {
		return this.faultPart;
	}

	public void setFaultPart(String faultPart) {
		this.faultPart = faultPart;
	}

	public String getFaultType() {
		return this.faultType;
	}

	public void setFaultType(String faultType) {
		this.faultType = faultType;
	}

	public String getImg() {
		return this.img;
	}

	public void setImg(String img) {
		this.img = img;
	}

	public String getImgName() {
		return this.imgName;
	}

	public void setImgName(String imgName) {
		this.imgName = imgName;
	}

	public String getImgUrl() {
		return this.imgUrl;
	}

	public void setImgUrl(String imgUrl) {
		this.imgUrl = imgUrl;
	}

	public String getMaintain() {
		return this.maintain;
	}

	public void setMaintain(String maintain) {
		this.maintain = maintain;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getRenewalnamePart() {
		return this.renewalnamePart;
	}

	public void setRenewalnamePart(String renewalnamePart) {
		this.renewalnamePart = renewalnamePart;
	}

	public String getRenewalPart() {
		return this.renewalPart;
	}

	public void setRenewalPart(String renewalPart) {
		this.renewalPart = renewalPart;
	}

	public String getRenewalParts() {
		return this.renewalParts;
	}

	public void setRenewalParts(String renewalParts) {
		this.renewalParts = renewalParts;
	}

	public String getRepairsImg() {
		return this.repairsImg;
	}

	public void setRepairsImg(String repairsImg) {
		this.repairsImg = repairsImg;
	}

	public BigDecimal getKapView() {
		return this.kapView;
	}

	public void setKapView(BigDecimal kapView) {
		this.kapView = kapView;
	}

	public String getDeviceName() {
		return this.deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getFaultCause() {
		return this.faultCause;
	}

	public void setFaultCause(String faultCause) {
		this.faultCause = faultCause;
	}

	public String getFaultPhenomenon() {
		return this.faultPhenomenon;
	}

	public void setFaultPhenomenon(String faultPhenomenon) {
		this.faultPhenomenon = faultPhenomenon;
	}

	public String getFaultSn() {
		return this.faultSn;
	}

	public void setFaultSn(String faultSn) {
		this.faultSn = faultSn;
	}

	public String getRepairDoc() {
		return this.repairDoc;
	}

	public void setRepairDoc(String repairDoc) {
		this.repairDoc = repairDoc;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}