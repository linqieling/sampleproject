package moredev.devicemanagementsystem.sparesmanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_备件入库记录模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_SPARE_STOCKIN")
@DataVersion
public class SpareStockin implements BaseDomain {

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
	* 入库时间
	*/
	@Column(name = "STOCKIN_TIME")
	@JsonProperty("stockinTime")
	private Date stockinTime;
	/**
	* 采购单
	*/
	@Column(name = "BUY_ORDER")
	@JsonProperty("buyOrder")
	private String buyOrder;
	/**
	* 生产日期
	*/
	@Column(name = "PRODUCE_DAY")
	@JsonProperty("produceDay")
	private Date produceDay;
	/**
	* 备件料号
	*/
	@Column(name = "SPARE_CODE")
	@JsonProperty("spareCode")
	private String spareCode;
	/**
	* 备件名称
	*/
	@Column(name = "SPARE_NAME")
	@JsonProperty("spareName")
	private String spareName;
	/**
	* 备件编号
	*/
	@Column(name = "SPARE_SN")
	@JsonProperty("spareSn")
	private String spareSn;
	/**
	* 备件规格
	*/
	@Column(name = "SPARE_SPEC")
	@JsonProperty("spareSpec")
	private String spareSpec;
	/**
	* 入库数量
	*/
	@Column(name = "STOCKIN_NUM")
	@JsonProperty("stockinNum")
	private String stockinNum;
	/**
	* 入库人员
	*/
	@Column(name = "STOCKIN_PEOPLE")
	@JsonProperty("stockinPeople")
	private String stockinPeople;
	/**
	* 入库类型
	*/
	@Column(name = "STOCKIN_TYPE")
	@JsonProperty("stockinType")
	private String stockinType;
	/**
	* 库区
	*/
	@Column(name = "STOCK_AREA")
	@JsonProperty("stockArea")
	private String stockArea;
	/**
	* 库位
	*/
	@Column(name = "STOCK_PLACE")
	@JsonProperty("stockPlace")
	private String stockPlace;
	/**
	* 仓库
	*/
	@Column(name = "STOCK_SN")
	@JsonProperty("stockSn")
	private String stockSn;
	/**
	* 供应商
	*/
	@Column(name = "SUPPLIER")
	@JsonProperty("supplier")
	private String supplier;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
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

	public Date getStockinTime() {
		return this.stockinTime;
	}

	public void setStockinTime(Date stockinTime) {
		this.stockinTime = stockinTime;
	}

	public String getBuyOrder() {
		return this.buyOrder;
	}

	public void setBuyOrder(String buyOrder) {
		this.buyOrder = buyOrder;
	}

	public Date getProduceDay() {
		return this.produceDay;
	}

	public void setProduceDay(Date produceDay) {
		this.produceDay = produceDay;
	}

	public String getSpareCode() {
		return this.spareCode;
	}

	public void setSpareCode(String spareCode) {
		this.spareCode = spareCode;
	}

	public String getSpareName() {
		return this.spareName;
	}

	public void setSpareName(String spareName) {
		this.spareName = spareName;
	}

	public String getSpareSn() {
		return this.spareSn;
	}

	public void setSpareSn(String spareSn) {
		this.spareSn = spareSn;
	}

	public String getSpareSpec() {
		return this.spareSpec;
	}

	public void setSpareSpec(String spareSpec) {
		this.spareSpec = spareSpec;
	}

	public String getStockinNum() {
		return this.stockinNum;
	}

	public void setStockinNum(String stockinNum) {
		this.stockinNum = stockinNum;
	}

	public String getStockinPeople() {
		return this.stockinPeople;
	}

	public void setStockinPeople(String stockinPeople) {
		this.stockinPeople = stockinPeople;
	}

	public String getStockinType() {
		return this.stockinType;
	}

	public void setStockinType(String stockinType) {
		this.stockinType = stockinType;
	}

	public String getStockArea() {
		return this.stockArea;
	}

	public void setStockArea(String stockArea) {
		this.stockArea = stockArea;
	}

	public String getStockPlace() {
		return this.stockPlace;
	}

	public void setStockPlace(String stockPlace) {
		this.stockPlace = stockPlace;
	}

	public String getStockSn() {
		return this.stockSn;
	}

	public void setStockSn(String stockSn) {
		this.stockSn = stockSn;
	}

	public String getSupplier() {
		return this.supplier;
	}

	public void setSupplier(String supplier) {
		this.supplier = supplier;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}