package moredev.devicemanagementsystem.equipmentmaintenance.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_设备项目信息模型
 * @author ztf
 * 2023-11-30
 */
@Table("T_CO_DEVICE_ITEM")
@DataVersion
public class CoDeviceItem implements BaseDomain {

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
	* 实际值
	*/
	@Column(name = "CDI_ACTUAL_VALUE")
	@JsonProperty("cdiActualValue")
	private String cdiActualValue;
	/**
	* 周期天
	*/
	@Column(name = "CDI_CYCLE")
	@JsonProperty("cdiCycle")
	private BigDecimal cdiCycle;
	/**
	* 周期类型
	*/
	@Column(name = "CDI_CYCLE_TYPE")
	@JsonProperty("cdiCycleType")
	private String cdiCycleType;
	/**
	* 所属部件
	*/
	@Column(name = "CDI_DEVICEPART")
	@JsonProperty("cdiDevicepart")
	private String cdiDevicepart;
	/**
	* 设备类型
	*/
	@Column(name = "CDI_DEVICE_TYPE")
	@JsonProperty("cdiDeviceType")
	private String cdiDeviceType;
	/**
	* 值域0范围值，1固定值，2状态值
	*/
	@Column(name = "CDI_ITEM_CLASS")
	@JsonProperty("cdiItemClass")
	private String cdiItemClass;
	/**
	* 项目代码
	*/
	@Column(name = "CDI_ITEM_CODE")
	@JsonProperty("cdiItemCode")
	private String cdiItemCode;
	/**
	* 项目描述
	*/
	@Column(name = "CDI_ITEM_DES")
	@JsonProperty("cdiItemDes")
	private String cdiItemDes;
	/**
	* 上限值
	*/
	@Column(name = "CDI_ITEM_MAXVALUE")
	@JsonProperty("cdiItemMaxvalue")
	private BigDecimal cdiItemMaxvalue;
	/**
	* 维护方法
	*/
	@Column(name = "CDI_ITEM_METHOD")
	@JsonProperty("cdiItemMethod")
	private String cdiItemMethod;
	/**
	* 下限值
	*/
	@Column(name = "CDI_ITEM_MINVALUE")
	@JsonProperty("cdiItemMinvalue")
	private BigDecimal cdiItemMinvalue;
	/**
	* 项目名称
	*/
	@Column(name = "CDI_ITEM_NAME")
	@JsonProperty("cdiItemName")
	private String cdiItemName;
	/**
	* 项目类型0参数项目，1保养项目，2点检项目，3校验项目
	*/
	@Column(name = "CDI_ITEM_TYPE")
	@JsonProperty("cdiItemType")
	private String cdiItemType;
	/**
	* 单位
	*/
	@Column(name = "CDI_ITEM_UNIT")
	@JsonProperty("cdiItemUnit")
	private String cdiItemUnit;
	/**
	* 备注
	*/
	@Column(name = "CDI_MEMO")
	@JsonProperty("cdiMemo")
	private String cdiMemo;
	/**
	* 次数
	*/
	@Column(name = "CDI_NUMBER")
	@JsonProperty("cdiNumber")
	private String cdiNumber;
	/**
	* 计划工时
	*/
	@Column(name = "CDI_PLAN_TIME")
	@JsonProperty("cdiPlanTime")
	private String cdiPlanTime;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 设备ID
	*/
	@Column(name = "CDI_DEVICE_ID")
	@JsonProperty("cdiDeviceId")
	private String cdiDeviceId;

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

	public String getCdiActualValue() {
		return this.cdiActualValue;
	}

	public void setCdiActualValue(String cdiActualValue) {
		this.cdiActualValue = cdiActualValue;
	}

	public BigDecimal getCdiCycle() {
		return this.cdiCycle;
	}

	public void setCdiCycle(BigDecimal cdiCycle) {
		this.cdiCycle = cdiCycle;
	}

	public String getCdiCycleType() {
		return this.cdiCycleType;
	}

	public void setCdiCycleType(String cdiCycleType) {
		this.cdiCycleType = cdiCycleType;
	}

	public String getCdiDevicepart() {
		return this.cdiDevicepart;
	}

	public void setCdiDevicepart(String cdiDevicepart) {
		this.cdiDevicepart = cdiDevicepart;
	}

	public String getCdiDeviceType() {
		return this.cdiDeviceType;
	}

	public void setCdiDeviceType(String cdiDeviceType) {
		this.cdiDeviceType = cdiDeviceType;
	}

	public String getCdiItemClass() {
		return this.cdiItemClass;
	}

	public void setCdiItemClass(String cdiItemClass) {
		this.cdiItemClass = cdiItemClass;
	}

	public String getCdiItemCode() {
		return this.cdiItemCode;
	}

	public void setCdiItemCode(String cdiItemCode) {
		this.cdiItemCode = cdiItemCode;
	}

	public String getCdiItemDes() {
		return this.cdiItemDes;
	}

	public void setCdiItemDes(String cdiItemDes) {
		this.cdiItemDes = cdiItemDes;
	}

	public BigDecimal getCdiItemMaxvalue() {
		return this.cdiItemMaxvalue;
	}

	public void setCdiItemMaxvalue(BigDecimal cdiItemMaxvalue) {
		this.cdiItemMaxvalue = cdiItemMaxvalue;
	}

	public String getCdiItemMethod() {
		return this.cdiItemMethod;
	}

	public void setCdiItemMethod(String cdiItemMethod) {
		this.cdiItemMethod = cdiItemMethod;
	}

	public BigDecimal getCdiItemMinvalue() {
		return this.cdiItemMinvalue;
	}

	public void setCdiItemMinvalue(BigDecimal cdiItemMinvalue) {
		this.cdiItemMinvalue = cdiItemMinvalue;
	}

	public String getCdiItemName() {
		return this.cdiItemName;
	}

	public void setCdiItemName(String cdiItemName) {
		this.cdiItemName = cdiItemName;
	}

	public String getCdiItemType() {
		return this.cdiItemType;
	}

	public void setCdiItemType(String cdiItemType) {
		this.cdiItemType = cdiItemType;
	}

	public String getCdiItemUnit() {
		return this.cdiItemUnit;
	}

	public void setCdiItemUnit(String cdiItemUnit) {
		this.cdiItemUnit = cdiItemUnit;
	}

	public String getCdiMemo() {
		return this.cdiMemo;
	}

	public void setCdiMemo(String cdiMemo) {
		this.cdiMemo = cdiMemo;
	}

	public String getCdiNumber() {
		return this.cdiNumber;
	}

	public void setCdiNumber(String cdiNumber) {
		this.cdiNumber = cdiNumber;
	}

	public String getCdiPlanTime() {
		return this.cdiPlanTime;
	}

	public void setCdiPlanTime(String cdiPlanTime) {
		this.cdiPlanTime = cdiPlanTime;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getCdiDeviceId() {
		return this.cdiDeviceId;
	}

	public void setCdiDeviceId(String cdiDeviceId) {
		this.cdiDeviceId = cdiDeviceId;
	}


}