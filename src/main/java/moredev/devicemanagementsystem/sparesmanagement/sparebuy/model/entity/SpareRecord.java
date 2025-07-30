package moredev.devicemanagementsystem.sparesmanagement.sparebuy.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.lang.Long;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
* 描述：PM_备件盘点_盘点记录模型
* @author cjf
* 2023-03-10
*/
@Table("T_SPARE_RECORD")
@DataVersion
public class SpareRecord   implements BaseDomain  {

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
	* 审核人
	*/
	@Column(name = "CHECK_MAN")
	@JsonProperty("checkMan")
	private String checkMan;
	/**
	* 审核时间
	*/
	@Column(name = "CHECK_TIME")
	@JsonProperty("checkTime")
	private Date checkTime;
	/**
	* 盘点编号
	*/
	@Column(name = "INVENTORY_ID")
	@JsonProperty("inventoryId")
	private String inventoryId;
	/**
	* 盘点数量
	*/
	@Column(name = "INVENTORY_NUM")
	@JsonProperty("inventoryNum")
	private String inventoryNum;
	/**
	* 盘点时间
	*/
	@Column(name = "INVENTORY_TIME")
	@JsonProperty("inventoryTime")
	private Date inventoryTime;
	/**
	* 计划名称
	*/
	@Column(name = "PLAN_NAME")
	@JsonProperty("planName")
	private String planName;
	/**
	* 盈亏数量
	*/
	@Column(name = "PROFIT_LOSS")
	@JsonProperty("profitLoss")
	private String profitLoss;
	/**
	* 库存数量
	*/
	@Column(name = "STOCK_NUM")
	@JsonProperty("stockNum")
	private String stockNum;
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

	public String getCheckMan() {
		return this.checkMan;
	}

	public void setCheckMan(String checkMan) {
		this.checkMan = checkMan;
	}

	public Date getCheckTime() {
		return this.checkTime;
	}

	public void setCheckTime(Date checkTime) {
		this.checkTime = checkTime;
	}

	public String getInventoryId() {
		return this.inventoryId;
	}

	public void setInventoryId(String inventoryId) {
		this.inventoryId = inventoryId;
	}

	public String getInventoryNum() {
		return this.inventoryNum;
	}

	public void setInventoryNum(String inventoryNum) {
		this.inventoryNum = inventoryNum;
	}

	public Date getInventoryTime() {
		return this.inventoryTime;
	}

	public void setInventoryTime(Date inventoryTime) {
		this.inventoryTime = inventoryTime;
	}

	public String getPlanName() {
		return this.planName;
	}

	public void setPlanName(String planName) {
		this.planName = planName;
	}

	public String getProfitLoss() {
		return this.profitLoss;
	}

	public void setProfitLoss(String profitLoss) {
		this.profitLoss = profitLoss;
	}

	public String getStockNum() {
		return this.stockNum;
	}

	public void setStockNum(String stockNum) {
		this.stockNum = stockNum;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}