package moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_设备租借模型
 * @author gyx
 * 2024-02-25
 */
@Table("T_CO_DEVICE_RENT")
@DataVersion
public class CoDeviceRent implements BaseDomain {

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
	* 押金
	*/
	@Column(name = "DEPOSIT")
	@JsonProperty("deposit")
	private BigDecimal deposit;
	/**
	* 预计租赁金额
	*/
	@Column(name = "EXPECT_MONEY")
	@JsonProperty("expectMoney")
	private BigDecimal expectMoney;
	/**
	* 计划归还时间
	*/
	@Column(name = "PLAN_RETURNTIME")
	@JsonProperty("planReturntime")
	private Date planReturntime;
	/**
	* 实际租赁金额
	*/
	@Column(name = "REALITY_RENTMONEY")
	@JsonProperty("realityRentmoney")
	private BigDecimal realityRentmoney;
	/**
	* 实际归还时间
	*/
	@Column(name = "REALITY_RETURNTIME")
	@JsonProperty("realityReturntime")
	private Date realityReturntime;
	/**
	* 备注
	*/
	@Column(name = "REMARK")
	@JsonProperty("remark")
	private String remark;
	/**
	* 租借单号
	*/
	@Column(name = "RENT_NUM")
	@JsonProperty("rentNum")
	private String rentNum;
	/**
	* 借出-租赁人
	*/
	@Column(name = "RENT_PEOPLE")
	@JsonProperty("rentPeople")
	private String rentPeople;
	/**
	* 单据类型
	*/
	@Column(name = "RENT_TYPE")
	@JsonProperty("rentType")
	private String rentType;
	/**
	* 借出-租赁单位
	*/
	@Column(name = "RENT_UNIT")
	@JsonProperty("rentUnit")
	private String rentUnit;
	/**
	* 归还人
	*/
	@Column(name = "RETURN_PEOPLE")
	@JsonProperty("returnPeople")
	private String returnPeople;
	/**
	* 归还备注
	*/
	@Column(name = "RETURN_REMARK")
	@JsonProperty("returnRemark")
	private String returnRemark;
	/**
	* 审核人
	*/
	@Column(name = "REVIEW_PEOPLE")
	@JsonProperty("reviewPeople")
	private String reviewPeople;
	/**
	* 审核时间
	*/
	@Column(name = "REVIEW_TIME")
	@JsonProperty("reviewTime")
	private Date reviewTime;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 使用地点
	*/
	@Column(name = "USEPLACE")
	@JsonProperty("useplace")
	private String useplace;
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

	public BigDecimal getDeposit() {
		return this.deposit;
	}

	public void setDeposit(BigDecimal deposit) {
		this.deposit = deposit;
	}

	public BigDecimal getExpectMoney() {
		return this.expectMoney;
	}

	public void setExpectMoney(BigDecimal expectMoney) {
		this.expectMoney = expectMoney;
	}

	public Date getPlanReturntime() {
		return this.planReturntime;
	}

	public void setPlanReturntime(Date planReturntime) {
		this.planReturntime = planReturntime;
	}

	public BigDecimal getRealityRentmoney() {
		return this.realityRentmoney;
	}

	public void setRealityRentmoney(BigDecimal realityRentmoney) {
		this.realityRentmoney = realityRentmoney;
	}

	public Date getRealityReturntime() {
		return this.realityReturntime;
	}

	public void setRealityReturntime(Date realityReturntime) {
		this.realityReturntime = realityReturntime;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getRentNum() {
		return this.rentNum;
	}

	public void setRentNum(String rentNum) {
		this.rentNum = rentNum;
	}

	public String getRentPeople() {
		return this.rentPeople;
	}

	public void setRentPeople(String rentPeople) {
		this.rentPeople = rentPeople;
	}

	public String getRentType() {
		return this.rentType;
	}

	public void setRentType(String rentType) {
		this.rentType = rentType;
	}

	public String getRentUnit() {
		return this.rentUnit;
	}

	public void setRentUnit(String rentUnit) {
		this.rentUnit = rentUnit;
	}

	public String getReturnPeople() {
		return this.returnPeople;
	}

	public void setReturnPeople(String returnPeople) {
		this.returnPeople = returnPeople;
	}

	public String getReturnRemark() {
		return this.returnRemark;
	}

	public void setReturnRemark(String returnRemark) {
		this.returnRemark = returnRemark;
	}

	public String getReviewPeople() {
		return this.reviewPeople;
	}

	public void setReviewPeople(String reviewPeople) {
		this.reviewPeople = reviewPeople;
	}

	public Date getReviewTime() {
		return this.reviewTime;
	}

	public void setReviewTime(Date reviewTime) {
		this.reviewTime = reviewTime;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getUseplace() {
		return this.useplace;
	}

	public void setUseplace(String useplace) {
		this.useplace = useplace;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}