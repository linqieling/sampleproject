package moredev.configinfo.deviceconfiguration.deviceinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_设备信息模型
 * @author suh
 * 2025-02-20
 */
@Table("T_CO_DEVICE")
@DataVersion
public class CoDevice implements BaseDomain {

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
	* 保养计划代码
	*/
	@Column(name = "PLAN_SN")
	@JsonProperty("planSn")
	private String planSn;
	/**
	* 购买日期
	*/
	@Column(name = "BUY_DATE")
	@JsonProperty("buyDate")
	private Date buyDate;
	/**
	* 责任人
	*/
	@Column(name = "CHARGE_MAN")
	@JsonProperty("chargeMan")
	private String chargeMan;
	/**
	* 责任人3
	*/
	@Column(name = "CHARGE_MAN_THREE")
	@JsonProperty("chargeManThree")
	private String chargeManThree;
	/**
	* 责任人2
	*/
	@Column(name = "CHARGE_MAN_TWO")
	@JsonProperty("chargeManTwo")
	private String chargeManTwo;
	/**
	* 点检周期
	*/
	@Column(name = "CD_CYCLE")
	@JsonProperty("cdCycle")
	private BigDecimal cdCycle;
	/**
	* 白班负责人
	*/
	@Column(name = "DAY_LEADER")
	@JsonProperty("dayLeader")
	private String dayLeader;
	/**
	* 设备类别
	*/
	@Column(name = "DEVICE_GENRE")
	@JsonProperty("deviceGenre")
	private String deviceGenre;
	/**
	* 设备规格
	*/
	@Column(name = "DEVICE_SPEC")
	@JsonProperty("deviceSpec")
	private String deviceSpec;
	/**
	* 设备工序
	*/
	@Column(name = "EQP_OPERATION")
	@JsonProperty("eqpOperation")
	private String eqpOperation;
	/**
	* 设备文件
	*/
	@Column(name = "DEVICE_FILES")
	@JsonProperty("deviceFiles")
	private String deviceFiles;
	/**
	* 文件名称
	*/
	@Column(name = "DEVICE_FILENAME")
	@JsonProperty("deviceFilename")
	private String deviceFilename;
	/**
	* 设备位置
	*/
	@Column(name = "DEVICE_LOCATION")
	@JsonProperty("deviceLocation")
	private String deviceLocation;
	/**
	* 最后保养时间
	*/
	@Column(name = "MT_DATE")
	@JsonProperty("mtDate")
	private Date mtDate;
	/**
	* 夜班负责人
	*/
	@Column(name = "NIGHT_LEADER")
	@JsonProperty("nightLeader")
	private String nightLeader;
	/**
	* 投产时间
	*/
	@Column(name = "OPERATION_TIME")
	@JsonProperty("operationTime")
	private Date operationTime;
	/**
	* 设备原值
	*/
	@Column(name = "ORIGINAL_VALUE")
	@JsonProperty("originalValue")
	private String originalValue;
	/**
	* 出厂日期
	*/
	@Column(name = "PRODECT_DATE")
	@JsonProperty("prodectDate")
	private Date prodectDate;
	/**
	* 生产状态0 空闲,1上线,2转产,3就绪
	*/
	@Column(name = "PRODUCT_STATUS")
	@JsonProperty("productStatus")
	private String productStatus;
	/**
	* 保养剩余时间
	*/
	@Column(name = "REMAINING_TIME")
	@JsonProperty("remainingTime")
	private String remainingTime;
	/**
	* 替换
	*/
	@Column(name = "REPLACE_SN")
	@JsonProperty("replaceSn")
	private String replaceSn;
	/**
	* 供应商
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 总功率
	*/
	@Column(name = "TOTAL_POWER")
	@JsonProperty("totalPower")
	private String totalPower;
	/**
	* 有效标识
	*/
	@Column(name = "VALID_FLAG")
	@JsonProperty("validFlag")
	private String validFlag;
	/**
	* 是否验收
	*/
	@Column(name = "ISYNQC")
	@JsonProperty("isynqc")
	private String isynqc;
	/**
	* 出厂年月
	*/
	@Column(name = "DELIVERY_DATE")
	@JsonProperty("deliveryDate")
	private Date deliveryDate;
	/**
	* 出厂编号
	*/
	@Column(name = "DELIVERY_NO")
	@JsonProperty("deliveryNo")
	private String deliveryNo;
	/**
	* 设备型号
	*/
	@Column(name = "DEVICE_MODEL")
	@JsonProperty("deviceModel")
	private String deviceModel;
	/**
	* 设备名称
	*/
	@Column(name = "DEVICE_NAME")
	@JsonProperty("deviceName")
	private String deviceName;
	/**
	* 设备编码
	*/
	@Column(name = "DEVICE_SN")
	@JsonProperty("deviceSn")
	private String deviceSn;
	/**
	* 设备状态
	*/
	@Column(name = "DEVICE_STATUS")
	@JsonProperty("deviceStatus")
	private String deviceStatus;
	/**
	* 设备类型
	*/
	@Column(name = "DEVICE_TYPE")
	@JsonProperty("deviceType")
	private String deviceType;
	/**
	* 校准有效期
	*/
	@Column(name = "EXPIRE_DATE")
	@JsonProperty("expireDate")
	private Date expireDate;
	/**
	* 是否有效
	*/
	@Column(name = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;
	/**
	* 制造厂商
	*/
	@Column(name = "MANUFACTURER")
	@JsonProperty("manufacturer")
	private String manufacturer;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 图片路径
	*/
	@Column(name = "PHOTO_PATH")
	@JsonProperty("photoPath")
	private String photoPath;
	/**
	* 图片大小
	*/
	@Column(name = "PICTURE_SIZE")
	@JsonProperty("pictureSize")
	private String pictureSize;
	/**
	* 图片名称
	*/
	@Column(name = "POHTO_NAME")
	@JsonProperty("pohtoName")
	private String pohtoName;
	/**
	* 图片真实名称
	*/
	@Column(name = "REAL_NAME")
	@JsonProperty("realName")
	private String realName;
	/**
	* 安装地点
	*/
	@Column(name = "SETUP_LOCATION")
	@JsonProperty("setupLocation")
	private String setupLocation;
	/**
	* 使用次数
	*/
	@Column(name = "USED_TIMES")
	@JsonProperty("usedTimes")
	private BigDecimal usedTimes;
	/**
	* 使用部门
	*/
	@Column(name = "USE_DEPT")
	@JsonProperty("useDept")
	private String useDept;
	/**
	* 备件编号
	*/
	@Column(name = "CDR_REPLACE_SN")
	@JsonProperty("cdrReplaceSn")
	private String cdrReplaceSn;
	/**
	* 工装编号
	*/
	@Column(name = "CDT_TOOL_SN")
	@JsonProperty("cdtToolSn")
	private String cdtToolSn;
	/**
	* 料站前缀
	*/
	@Column(name = "DOC_PREFIX")
	@JsonProperty("docPrefix")
	private String docPrefix;
	/**
	* 数量
	*/
	@Column(name = "LOADPOINT")
	@JsonProperty("loadpoint")
	private BigDecimal loadpoint;
	/**
	* 起始流水
	*/
	@Column(name = "START_POS")
	@JsonProperty("startPos")
	private String startPos;
	/**
	* Table
	*/
	@Column(name = "TABLE_NO")
	@JsonProperty("tableNo")
	private String tableNo;
	/**
	* 轨道
	*/
	@Column(name = "TRACK_TYPE")
	@JsonProperty("trackType")
	private String trackType;
	/**
	* 设备图片
	*/
	@Column(name = "DEVICE_IMAGE")
	@JsonProperty("deviceImage")
	private String deviceImage;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 模具编码
	*/
	@Column(name = "MOULD_CODE")
	@JsonProperty("mouldCode")
	private String mouldCode;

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

	public String getPlanSn() {
		return this.planSn;
	}

	public void setPlanSn(String planSn) {
		this.planSn = planSn;
	}

	public Date getBuyDate() {
		return this.buyDate;
	}

	public void setBuyDate(Date buyDate) {
		this.buyDate = buyDate;
	}

	public String getChargeMan() {
		return this.chargeMan;
	}

	public void setChargeMan(String chargeMan) {
		this.chargeMan = chargeMan;
	}

	public String getChargeManThree() {
		return this.chargeManThree;
	}

	public void setChargeManThree(String chargeManThree) {
		this.chargeManThree = chargeManThree;
	}

	public String getChargeManTwo() {
		return this.chargeManTwo;
	}

	public void setChargeManTwo(String chargeManTwo) {
		this.chargeManTwo = chargeManTwo;
	}

	public BigDecimal getCdCycle() {
		return this.cdCycle;
	}

	public void setCdCycle(BigDecimal cdCycle) {
		this.cdCycle = cdCycle;
	}

	public String getDayLeader() {
		return this.dayLeader;
	}

	public void setDayLeader(String dayLeader) {
		this.dayLeader = dayLeader;
	}

	public String getDeviceGenre() {
		return this.deviceGenre;
	}

	public void setDeviceGenre(String deviceGenre) {
		this.deviceGenre = deviceGenre;
	}

	public String getDeviceSpec() {
		return this.deviceSpec;
	}

	public void setDeviceSpec(String deviceSpec) {
		this.deviceSpec = deviceSpec;
	}

	public String getEqpOperation() {
		return this.eqpOperation;
	}

	public void setEqpOperation(String eqpOperation) {
		this.eqpOperation = eqpOperation;
	}

	public String getDeviceFiles() {
		return this.deviceFiles;
	}

	public void setDeviceFiles(String deviceFiles) {
		this.deviceFiles = deviceFiles;
	}

	public String getDeviceFilename() {
		return this.deviceFilename;
	}

	public void setDeviceFilename(String deviceFilename) {
		this.deviceFilename = deviceFilename;
	}

	public String getDeviceLocation() {
		return this.deviceLocation;
	}

	public void setDeviceLocation(String deviceLocation) {
		this.deviceLocation = deviceLocation;
	}

	public Date getMtDate() {
		return this.mtDate;
	}

	public void setMtDate(Date mtDate) {
		this.mtDate = mtDate;
	}

	public String getNightLeader() {
		return this.nightLeader;
	}

	public void setNightLeader(String nightLeader) {
		this.nightLeader = nightLeader;
	}

	public Date getOperationTime() {
		return this.operationTime;
	}

	public void setOperationTime(Date operationTime) {
		this.operationTime = operationTime;
	}

	public String getOriginalValue() {
		return this.originalValue;
	}

	public void setOriginalValue(String originalValue) {
		this.originalValue = originalValue;
	}

	public Date getProdectDate() {
		return this.prodectDate;
	}

	public void setProdectDate(Date prodectDate) {
		this.prodectDate = prodectDate;
	}

	public String getProductStatus() {
		return this.productStatus;
	}

	public void setProductStatus(String productStatus) {
		this.productStatus = productStatus;
	}

	public String getRemainingTime() {
		return this.remainingTime;
	}

	public void setRemainingTime(String remainingTime) {
		this.remainingTime = remainingTime;
	}

	public String getReplaceSn() {
		return this.replaceSn;
	}

	public void setReplaceSn(String replaceSn) {
		this.replaceSn = replaceSn;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getTotalPower() {
		return this.totalPower;
	}

	public void setTotalPower(String totalPower) {
		this.totalPower = totalPower;
	}

	public String getValidFlag() {
		return this.validFlag;
	}

	public void setValidFlag(String validFlag) {
		this.validFlag = validFlag;
	}

	public String getIsynqc() {
		return this.isynqc;
	}

	public void setIsynqc(String isynqc) {
		this.isynqc = isynqc;
	}

	public Date getDeliveryDate() {
		return this.deliveryDate;
	}

	public void setDeliveryDate(Date deliveryDate) {
		this.deliveryDate = deliveryDate;
	}

	public String getDeliveryNo() {
		return this.deliveryNo;
	}

	public void setDeliveryNo(String deliveryNo) {
		this.deliveryNo = deliveryNo;
	}

	public String getDeviceModel() {
		return this.deviceModel;
	}

	public void setDeviceModel(String deviceModel) {
		this.deviceModel = deviceModel;
	}

	public String getDeviceName() {
		return this.deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getDeviceSn() {
		return this.deviceSn;
	}

	public void setDeviceSn(String deviceSn) {
		this.deviceSn = deviceSn;
	}

	public String getDeviceStatus() {
		return this.deviceStatus;
	}

	public void setDeviceStatus(String deviceStatus) {
		this.deviceStatus = deviceStatus;
	}

	public String getDeviceType() {
		return this.deviceType;
	}

	public void setDeviceType(String deviceType) {
		this.deviceType = deviceType;
	}

	public Date getExpireDate() {
		return this.expireDate;
	}

	public void setExpireDate(Date expireDate) {
		this.expireDate = expireDate;
	}

	public String getIsValid() {
		return this.isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}

	public String getManufacturer() {
		return this.manufacturer;
	}

	public void setManufacturer(String manufacturer) {
		this.manufacturer = manufacturer;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getPhotoPath() {
		return this.photoPath;
	}

	public void setPhotoPath(String photoPath) {
		this.photoPath = photoPath;
	}

	public String getPictureSize() {
		return this.pictureSize;
	}

	public void setPictureSize(String pictureSize) {
		this.pictureSize = pictureSize;
	}

	public String getPohtoName() {
		return this.pohtoName;
	}

	public void setPohtoName(String pohtoName) {
		this.pohtoName = pohtoName;
	}

	public String getRealName() {
		return this.realName;
	}

	public void setRealName(String realName) {
		this.realName = realName;
	}

	public String getSetupLocation() {
		return this.setupLocation;
	}

	public void setSetupLocation(String setupLocation) {
		this.setupLocation = setupLocation;
	}

	public BigDecimal getUsedTimes() {
		return this.usedTimes;
	}

	public void setUsedTimes(BigDecimal usedTimes) {
		this.usedTimes = usedTimes;
	}

	public String getUseDept() {
		return this.useDept;
	}

	public void setUseDept(String useDept) {
		this.useDept = useDept;
	}

	public String getCdrReplaceSn() {
		return this.cdrReplaceSn;
	}

	public void setCdrReplaceSn(String cdrReplaceSn) {
		this.cdrReplaceSn = cdrReplaceSn;
	}

	public String getCdtToolSn() {
		return this.cdtToolSn;
	}

	public void setCdtToolSn(String cdtToolSn) {
		this.cdtToolSn = cdtToolSn;
	}

	public String getDocPrefix() {
		return this.docPrefix;
	}

	public void setDocPrefix(String docPrefix) {
		this.docPrefix = docPrefix;
	}

	public BigDecimal getLoadpoint() {
		return this.loadpoint;
	}

	public void setLoadpoint(BigDecimal loadpoint) {
		this.loadpoint = loadpoint;
	}

	public String getStartPos() {
		return this.startPos;
	}

	public void setStartPos(String startPos) {
		this.startPos = startPos;
	}

	public String getTableNo() {
		return this.tableNo;
	}

	public void setTableNo(String tableNo) {
		this.tableNo = tableNo;
	}

	public String getTrackType() {
		return this.trackType;
	}

	public void setTrackType(String trackType) {
		this.trackType = trackType;
	}

	public String getDeviceImage() {
		return this.deviceImage;
	}

	public void setDeviceImage(String deviceImage) {
		this.deviceImage = deviceImage;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getMouldCode() {
		return this.mouldCode;
	}

	public void setMouldCode(String mouldCode) {
		this.mouldCode = mouldCode;
	}


}