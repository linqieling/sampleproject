package moredev.mjlife.mjinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：模具信息表模型
 * @author ljl
 * 2025-12-10
 */
@Table("T_MJ_INFO")
@DataVersion
public class MjInfo implements BaseDomain {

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
	* 模具类别
	*/
	@Column(name = "DEVICE_GENRE")
	@JsonProperty("deviceGenre")
	private String deviceGenre;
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
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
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
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 出厂日期
	*/
	@Column(name = "FACTORY_DATE")
	@JsonProperty("factoryDate")
	private Date factoryDate;
	/**
	* 模具状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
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
	* 出厂编号
	*/
	@Column(name = "DELIVERY_NO")
	@JsonProperty("deliveryNo")
	private String deliveryNo;
	/**
	* 模具型号
	*/
	@Column(name = "MODEL")
	@JsonProperty("model")
	private String model;
	/**
	* 模具名称
	*/
	@Column(name = "NAME")
	@JsonProperty("name")
	private String name;
	/**
	* 模具编码
	*/
	@Column(name = "CODE")
	@JsonProperty("code")
	private String code;
	/**
	* 模具类型
	*/
	@Column(name = "TYPE")
	@JsonProperty("type")
	private String type;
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
	* 备件编号
	*/
	@Column(name = "CDR_REPLACE_SN")
	@JsonProperty("cdrReplaceSn")
	private String cdrReplaceSn;
	/**
	* 压铸次数
	*/
	@Column(name = "PRESSURE_NUM")
	@JsonProperty("pressureNum")
	private BigDecimal pressureNum;
	/**
	* 区域
	*/
	@Column(name = "AREA")
	@JsonProperty("area")
	private String area;
	/**
	* 模具寿命
	*/
	@Column(name = "LIFE_NUM")
	@JsonProperty("lifeNum")
	private BigDecimal lifeNum;
	/**
	* 模具剩余寿命
	*/
	@Column(name = "LAST_LIFE_NUM")
	@JsonProperty("lastLifeNum")
	private BigDecimal lastLifeNum;
	/**
	* 报警数量
	*/
	@Column(name = "WARN_NUM")
	@JsonProperty("warnNum")
	private BigDecimal warnNum;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_IDS")
	@JsonProperty("itemIds")
	private String itemIds;
	/**
	* 最后保养时间
	*/
	@Column(name = "MT_DATE")
	@JsonProperty("mtDate")
	private Date mtDate;
	/**
	* 投产日期
	*/
	@Column(name = "OPERATION_TIME")
	@JsonProperty("operationTime")
	private Date operationTime;
	/**
	* 使用次数
	*/
	@Column(name = "USAGE_FREQUENCY")
	@JsonProperty("usageFrequency")
	private BigDecimal usageFrequency;
	/**
	* 事业部类型:1线束，2连接器
	*/
	@Column(name = "BUSINESS_TYPE", defaultValue = "1")
	@JsonProperty("businessType")
	private String businessType;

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

	public String getDeviceGenre() {
		return this.deviceGenre;
	}

	public void setDeviceGenre(String deviceGenre) {
		this.deviceGenre = deviceGenre;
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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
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

	@Override
	public String getCreateUser() {
		return this.createUser;
	}

	@Override
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getFactoryDate() {
		return this.factoryDate;
	}

	public void setFactoryDate(Date factoryDate) {
		this.factoryDate = factoryDate;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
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

	public String getDeliveryNo() {
		return this.deliveryNo;
	}

	public void setDeliveryNo(String deliveryNo) {
		this.deliveryNo = deliveryNo;
	}

	public String getModel() {
		return this.model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCode() {
		return this.code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getType() {
		return this.type;
	}

	public void setType(String type) {
		this.type = type;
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

	public String getCdrReplaceSn() {
		return this.cdrReplaceSn;
	}

	public void setCdrReplaceSn(String cdrReplaceSn) {
		this.cdrReplaceSn = cdrReplaceSn;
	}

	public BigDecimal getPressureNum() {
		return this.pressureNum;
	}

	public void setPressureNum(BigDecimal pressureNum) {
		this.pressureNum = pressureNum;
	}

	public String getArea() {
		return this.area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public BigDecimal getLifeNum() {
		return this.lifeNum;
	}

	public void setLifeNum(BigDecimal lifeNum) {
		this.lifeNum = lifeNum;
	}

	public BigDecimal getLastLifeNum() {
		return this.lastLifeNum;
	}

	public void setLastLifeNum(BigDecimal lastLifeNum) {
		this.lastLifeNum = lastLifeNum;
	}

	public BigDecimal getWarnNum() {
		return this.warnNum;
	}

	public void setWarnNum(BigDecimal warnNum) {
		this.warnNum = warnNum;
	}

	public String getItemIds() {
		return this.itemIds;
	}

	public void setItemIds(String itemIds) {
		this.itemIds = itemIds;
	}

	public Date getMtDate() {
		return this.mtDate;
	}

	public void setMtDate(Date mtDate) {
		this.mtDate = mtDate;
	}

	public Date getOperationTime() {
		return this.operationTime;
	}

	public void setOperationTime(Date operationTime) {
		this.operationTime = operationTime;
	}

	public BigDecimal getUsageFrequency() {
		return this.usageFrequency;
	}

	public void setUsageFrequency(BigDecimal usageFrequency) {
		this.usageFrequency = usageFrequency;
	}

	public String getBusinessType() {
		return this.businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}


}