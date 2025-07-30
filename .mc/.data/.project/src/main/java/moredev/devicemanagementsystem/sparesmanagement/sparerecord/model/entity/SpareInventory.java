package moredev.devicemanagementsystem.sparesmanagement.sparerecord.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.lang.Long;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
* 描述：PM_备件盘点模型
* @author cjf
* 2023-03-10
*/
@Table("T_SPARE_INVENTORY")
@DataVersion
public class SpareInventory   implements BaseDomain  {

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
	@Column(name = "CREATE_TIME")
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
	@Column(name = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 盘点周期
	*/
	@Column(name = "INVENTORY_CYCLE")
	@JsonProperty("inventoryCycle")
	private String inventoryCycle;
	/**
	* 盘点数量
	*/
	@Column(name = "INVENTORY_NUM")
	@JsonProperty("inventoryNum")
	private String inventoryNum;
	/**
	* 盘点人
	*/
	@Column(name = "INVENTORY_PEOPLE")
	@JsonProperty("inventoryPeople")
	private String inventoryPeople;
	/**
	* 盘点类型
	*/
	@Column(name = "INVENTORY_TYPE")
	@JsonProperty("inventoryType")
	private String inventoryType;
	/**
	* 上次盘点时间
	*/
	@Column(name = "LAST_TIME")
	@JsonProperty("lastTime")
	private Date lastTime;
	/**
	* 计划开始时间
	*/
	@Column(name = "PLAN_BEGINTIME")
	@JsonProperty("planBegintime")
	private Date planBegintime;
	/**
	* 计划结束时间
	*/
	@Column(name = "PLAN_ENDTIME")
	@JsonProperty("planEndtime")
	private Date planEndtime;
	/**
	* 计划名称
	*/
	@Column(name = "PLAN_NAME")
	@JsonProperty("planName")
	private String planName;
	/**
	* 计划盘点时间
	*/
	@Column(name = "PLAN_TIME")
	@JsonProperty("planTime")
	private Date planTime;
	/**
	* 料号
	*/
	@Column(name = "SPARE_CODE")
	@JsonProperty("spareCode")
	private String spareCode;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 盘点种数
	*/
	@Column(name = "STOCK_NUM")
	@JsonProperty("stockNum")
	private String stockNum;
	/**
	* 本次盘点时间
	*/
	@Column(name = "THIS_TIME")
	@JsonProperty("thisTime")
	private Date thisTime;
	/**
	* 已盘点料号数量
	*/
	@Column(name = "COUNTED_NUM")
	@JsonProperty("countedNum")
	private String countedNum;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION")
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

	public String getInventoryCycle() {
		return this.inventoryCycle;
	}

	public void setInventoryCycle(String inventoryCycle) {
		this.inventoryCycle = inventoryCycle;
	}

	public String getInventoryNum() {
		return this.inventoryNum;
	}

	public void setInventoryNum(String inventoryNum) {
		this.inventoryNum = inventoryNum;
	}

	public String getInventoryPeople() {
		return this.inventoryPeople;
	}

	public void setInventoryPeople(String inventoryPeople) {
		this.inventoryPeople = inventoryPeople;
	}

	public String getInventoryType() {
		return this.inventoryType;
	}

	public void setInventoryType(String inventoryType) {
		this.inventoryType = inventoryType;
	}

	public Date getLastTime() {
		return this.lastTime;
	}

	public void setLastTime(Date lastTime) {
		this.lastTime = lastTime;
	}

	public Date getPlanBegintime() {
		return this.planBegintime;
	}

	public void setPlanBegintime(Date planBegintime) {
		this.planBegintime = planBegintime;
	}

	public Date getPlanEndtime() {
		return this.planEndtime;
	}

	public void setPlanEndtime(Date planEndtime) {
		this.planEndtime = planEndtime;
	}

	public String getPlanName() {
		return this.planName;
	}

	public void setPlanName(String planName) {
		this.planName = planName;
	}

	public Date getPlanTime() {
		return this.planTime;
	}

	public void setPlanTime(Date planTime) {
		this.planTime = planTime;
	}

	public String getSpareCode() {
		return this.spareCode;
	}

	public void setSpareCode(String spareCode) {
		this.spareCode = spareCode;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getStockNum() {
		return this.stockNum;
	}

	public void setStockNum(String stockNum) {
		this.stockNum = stockNum;
	}

	public Date getThisTime() {
		return this.thisTime;
	}

	public void setThisTime(Date thisTime) {
		this.thisTime = thisTime;
	}

	public String getCountedNum() {
		return this.countedNum;
	}

	public void setCountedNum(String countedNum) {
		this.countedNum = countedNum;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}